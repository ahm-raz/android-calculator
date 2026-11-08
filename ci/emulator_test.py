#!/usr/bin/env python3
"""Installs the APK on an emulator, taps the real buttons and checks the display."""
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PKG = "com.ahmraz.calculator"
APK = sys.argv[1]
OUT = "screenshots"

# (name, keys to tap, expected display)
CASES = [
    ("addition", ["1", "2", "+", "3", "="], "15"),
    ("multiplication", ["9", "×", "6", "="], "54"),
    ("division", ["1", "0", "÷", "4", "="], "2.5"),
    ("decimals", ["0", ".", "1", "+", "0", ".", "2", "="], "0.3"),
    ("subtraction-negative", ["9", "−", "1", "2", "="], "-3"),
    ("percent", ["2", "0", "0", "+", "1", "0", "%", "="], "220"),
    ("sign", ["4", "±"], "-4"),
    ("backspace", ["1", "2", "3", "⌫"], "12"),
    ("chain", ["2", "+", "3", "×", "4", "="], "20"),
    ("divide-by-zero", ["5", "÷", "0", "="], "Error"),
]


def adb(*args):
    return subprocess.run(["adb", *args], check=True, capture_output=True,
                          encoding="utf-8").stdout


def dump():
    last = None
    for _ in range(5):
        try:
            adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
            xml = adb("shell", "cat", "/sdcard/ui.xml")
            return ET.fromstring(xml[xml.find("<hierarchy"):])
        except (subprocess.CalledProcessError, ET.ParseError) as e:
            last = e
            time.sleep(1)
    raise RuntimeError(f"uiautomator dump failed: {last}")


def center(node):
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
    return (x1 + x2) // 2, (y1 + y2) // 2


def screenshot(name):
    with open(os.path.join(OUT, name), "wb") as f:
        subprocess.run(["adb", "exec-out", "screencap", "-p"], stdout=f, check=True)


def display_text():
    for n in dump().iter("node"):
        if n.get("resource-id") == f"{PKG}:id/display":
            return n.get("text")
    return None


def main():
    os.makedirs(OUT, exist_ok=True)
    print(adb("install", "-r", APK).strip())
    adb("shell", "am", "start", "-W", "-n", f"{PKG}/.MainActivity")
    time.sleep(3)

    keys = {n.get("text"): center(n) for n in dump().iter("node")
            if n.get("package") == PKG and n.get("clickable") == "true" and n.get("text")}
    print("Buttons found:", " ".join(sorted(keys)))
    needed = {k for _, seq, _ in CASES for k in seq} | {"C"}
    missing = needed - keys.keys()
    if missing:
        screenshot("00-missing-buttons.png")
        sys.exit(f"Buttons not found on screen: {missing}")

    screenshot("00-start.png")
    failures = 0
    for i, (name, seq, want) in enumerate(CASES, 1):
        for k in ["C", *seq]:
            x, y = keys[k]
            adb("shell", "input", "tap", str(x), str(y))
            time.sleep(0.15)
        time.sleep(0.5)
        got = display_text()
        ok = got == want
        failures += not ok
        print(f"{'PASS' if ok else 'FAIL'}  {name:<22} {' '.join(seq):<22} expected {want!r:<9} got {got!r}")
        screenshot(f"{i:02d}-{name}.png")

    print(f"\n{len(CASES) - failures}/{len(CASES)} emulator checks passed")
    sys.exit(1 if failures else 0)


if __name__ == "__main__":
    main()
