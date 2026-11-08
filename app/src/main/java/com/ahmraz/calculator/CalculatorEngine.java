package com.ahmraz.calculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Pure calculator logic (no Android code), so it can be unit-tested on any JVM.
 * Works like a simple pocket calculator: operations are applied left to right.
 * Uses BigDecimal so that 0.1 + 0.2 shows 0.3, not 0.30000000000000004.
 */
public class CalculatorEngine {

    public enum Op {
        ADD("+"), SUBTRACT("−"), MULTIPLY("×"), DIVIDE("÷");

        public final String symbol;

        Op(String symbol) {
            this.symbol = symbol;
        }
    }

    public static final String ERROR = "Error";
    private static final int MAX_DIGITS = 15;
    private static final MathContext MC = MathContext.DECIMAL64;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private String display = "0";        // big number shown on screen
    private String expression = "";      // small line above, e.g. "12 +" or "12 + 3 ="
    private BigDecimal accumulator = null;
    private Op pendingOp = null;
    private boolean replaceOnInput = false;  // next digit starts a new number
    private boolean operandEntered = false;  // a second number was given after the operator
    private boolean hasError = false;

    public String getDisplay() {
        return display;
    }

    public String getExpression() {
        return expression;
    }

    public void inputDigit(int digit) {
        if (digit < 0 || digit > 9) throw new IllegalArgumentException("digit " + digit);
        if (hasError) clear();
        startNewEntryIfNeeded();
        if (countDigits(display) >= MAX_DIGITS) return;
        if (display.equals("0")) display = String.valueOf(digit);
        else if (display.equals("-0")) display = "-" + digit;
        else display = display + digit;
        operandEntered = true;
    }

    public void inputDecimal() {
        if (hasError) clear();
        startNewEntryIfNeeded();
        if (display.indexOf('.') < 0) display += ".";
        operandEntered = true;
    }

    public void inputOperator(Op op) {
        if (hasError) return;
        BigDecimal current = currentValue();
        if (accumulator != null && pendingOp != null && operandEntered) {
            // e.g. "2 + 3 ×": finish 2 + 3 first
            BigDecimal result = compute(accumulator, pendingOp, current);
            if (result == null) {
                showError();
                return;
            }
            accumulator = result;
            display = format(result);
        } else if (accumulator == null || pendingOp == null) {
            accumulator = current;
        }
        // otherwise an operator was pressed twice in a row: just swap it
        pendingOp = op;
        replaceOnInput = true;
        operandEntered = false;
        expression = format(accumulator) + " " + op.symbol;
    }

    public void equals() {
        if (hasError || accumulator == null || pendingOp == null) return;
        BigDecimal b = currentValue();
        BigDecimal result = compute(accumulator, pendingOp, b);
        if (result == null) {
            showError();
            return;
        }
        expression = format(accumulator) + " " + pendingOp.symbol + " " + format(b) + " =";
        display = format(result);
        accumulator = null;
        pendingOp = null;
        replaceOnInput = true;
        operandEntered = false;
    }

    /** "200 + 10 %" means 10% of 200 (= 20); otherwise x % = x / 100. */
    public void percent() {
        if (hasError) return;
        BigDecimal current = currentValue();
        BigDecimal value;
        if (accumulator != null && (pendingOp == Op.ADD || pendingOp == Op.SUBTRACT)) {
            value = accumulator.multiply(current, MC).divide(HUNDRED, MC);
        } else {
            value = current.divide(HUNDRED, MC);
        }
        display = format(value);
        replaceOnInput = true;
        operandEntered = true;
    }

    public void toggleSign() {
        if (hasError) return;
        if (replaceOnInput && pendingOp != null) {
            // "5 + ±" starts typing a negative number
            display = "-0";
            replaceOnInput = false;
            operandEntered = true;
            return;
        }
        if (display.startsWith("-")) display = display.substring(1);
        else if (!display.equals("0")) display = "-" + display;
        if (pendingOp != null) operandEntered = true;
    }

    public void backspace() {
        if (hasError) {
            clear();
            return;
        }
        if (replaceOnInput) return;   // don't edit a calculated result
        display = display.substring(0, display.length() - 1);
        if (display.isEmpty() || display.equals("-")) display = "0";
    }

    public void clear() {
        display = "0";
        expression = "";
        accumulator = null;
        pendingOp = null;
        replaceOnInput = false;
        operandEntered = false;
        hasError = false;
    }

    private void startNewEntryIfNeeded() {
        if (replaceOnInput) {
            display = "0";
            replaceOnInput = false;
            if (pendingOp == null) expression = "";
        }
    }

    private BigDecimal currentValue() {
        return new BigDecimal(display);
    }

    private static BigDecimal compute(BigDecimal a, Op op, BigDecimal b) {
        switch (op) {
            case ADD: return a.add(b, MC);
            case SUBTRACT: return a.subtract(b, MC);
            case MULTIPLY: return a.multiply(b, MC);
            case DIVIDE: return b.signum() == 0 ? null : a.divide(b, MC);
            default: throw new IllegalStateException();
        }
    }

    private void showError() {
        clear();
        hasError = true;
        display = ERROR;
    }

    private static int countDigits(String s) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) if (Character.isDigit(s.charAt(i))) n++;
        return n;
    }

    static String format(BigDecimal value) {
        BigDecimal r = value.round(new MathContext(12, RoundingMode.HALF_UP)).stripTrailingZeros();
        if (r.signum() == 0) return "0";
        String plain = r.toPlainString();
        // very large / very small numbers: use short scientific form like 1E+30
        return countDigits(plain) <= MAX_DIGITS ? plain : r.toString();
    }
}
