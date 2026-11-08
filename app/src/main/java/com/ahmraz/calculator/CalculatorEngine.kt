package com.ahmraz.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Pure calculator logic (no Android code), so it can be unit-tested on any JVM.
 * Works like a simple pocket calculator: operations are applied left to right.
 * Uses BigDecimal so that 0.1 + 0.2 shows 0.3, not 0.30000000000000004.
 */
class CalculatorEngine {

    enum class Op(val symbol: String) {
        ADD("+"), SUBTRACT("−"), MULTIPLY("×"), DIVIDE("÷")
    }

    /** Big number shown on screen. */
    var display: String = "0"
        private set

    /** Small line above the display, e.g. "12 +" or "12 + 3 =". */
    var expression: String = ""
        private set

    private var accumulator: BigDecimal? = null
    private var pendingOp: Op? = null
    private var replaceOnInput = false   // next digit starts a new number
    private var operandEntered = false   // a second number was given after the operator
    private var hasError = false

    fun inputDigit(digit: Int) {
        require(digit in 0..9)
        if (hasError) clear()
        startNewEntryIfNeeded()
        if (display.count(Char::isDigit) >= MAX_DIGITS) return
        display = when (display) {
            "0" -> digit.toString()
            "-0" -> "-$digit"
            else -> display + digit
        }
        operandEntered = true
    }

    fun inputDecimal() {
        if (hasError) clear()
        startNewEntryIfNeeded()
        if ('.' !in display) display += "."
        operandEntered = true
    }

    fun inputOperator(op: Op) {
        if (hasError) return
        val current = currentValue()
        val acc = accumulator
        val pending = pendingOp
        if (acc != null && pending != null && operandEntered) {
            // e.g. "2 + 3 ×": finish 2 + 3 first
            val result = compute(acc, pending, current) ?: return showError()
            accumulator = result
            display = format(result)
        } else if (acc == null || pending == null) {
            accumulator = current
        }
        // otherwise an operator was pressed twice in a row: just swap it
        pendingOp = op
        replaceOnInput = true
        operandEntered = false
        expression = "${format(accumulator!!)} ${op.symbol}"
    }

    fun equals() {
        if (hasError) return
        val acc = accumulator ?: return
        val op = pendingOp ?: return
        val b = currentValue()
        val result = compute(acc, op, b) ?: return showError()
        expression = "${format(acc)} ${op.symbol} ${format(b)} ="
        display = format(result)
        accumulator = null
        pendingOp = null
        replaceOnInput = true
        operandEntered = false
    }

    /** "200 + 10 %" means 10% of 200 (= 20); otherwise x % = x / 100. */
    fun percent() {
        if (hasError) return
        val current = currentValue()
        val acc = accumulator
        val value = if (acc != null && (pendingOp == Op.ADD || pendingOp == Op.SUBTRACT)) {
            acc.multiply(current, MC).divide(HUNDRED, MC)
        } else {
            current.divide(HUNDRED, MC)
        }
        display = format(value)
        replaceOnInput = true
        operandEntered = true
    }

    fun toggleSign() {
        if (hasError) return
        if (replaceOnInput && pendingOp != null) {
            // "5 + ±" starts typing a negative number
            display = "-0"
            replaceOnInput = false
            operandEntered = true
            return
        }
        display = when {
            display.startsWith("-") -> display.substring(1)
            display == "0" -> display
            else -> "-$display"
        }
        if (pendingOp != null) operandEntered = true
    }

    fun backspace() {
        if (hasError) return clear()
        if (replaceOnInput) return   // don't edit a calculated result
        display = display.dropLast(1)
        if (display.isEmpty() || display == "-") display = "0"
    }

    fun clear() {
        display = "0"
        expression = ""
        accumulator = null
        pendingOp = null
        replaceOnInput = false
        operandEntered = false
        hasError = false
    }

    private fun startNewEntryIfNeeded() {
        if (replaceOnInput) {
            display = "0"
            replaceOnInput = false
            if (pendingOp == null) expression = ""
        }
    }

    private fun currentValue(): BigDecimal = BigDecimal(display)

    private fun compute(a: BigDecimal, op: Op, b: BigDecimal): BigDecimal? = when (op) {
        Op.ADD -> a.add(b, MC)
        Op.SUBTRACT -> a.subtract(b, MC)
        Op.MULTIPLY -> a.multiply(b, MC)
        Op.DIVIDE -> if (b.signum() == 0) null else a.divide(b, MC)
    }

    private fun showError() {
        clear()
        hasError = true
        display = ERROR
    }

    companion object {
        const val ERROR = "Error"
        private const val MAX_DIGITS = 15
        private val MC: MathContext = MathContext.DECIMAL64
        private val HUNDRED = BigDecimal(100)

        fun format(value: BigDecimal): String {
            val r = value.round(MathContext(12, RoundingMode.HALF_UP)).stripTrailingZeros()
            if (r.signum() == 0) return "0"
            val plain = r.toPlainString()
            // very large / very small numbers: use short scientific form like 1.5E+20
            return if (plain.count(Char::isDigit) <= MAX_DIGITS) plain else r.toString()
        }
    }
}
