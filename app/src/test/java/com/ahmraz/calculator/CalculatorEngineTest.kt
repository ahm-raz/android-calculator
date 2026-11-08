package com.ahmraz.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculatorEngineTest {

    /** Keys: 0-9 . + - * / = %  n = ±  < = backspace  C = clear */
    private fun calc(keys: String): CalculatorEngine {
        val e = CalculatorEngine()
        for (k in keys.replace(" ", "")) when (k) {
            in '0'..'9' -> e.inputDigit(k - '0')
            '.' -> e.inputDecimal()
            '+' -> e.inputOperator(CalculatorEngine.Op.ADD)
            '-' -> e.inputOperator(CalculatorEngine.Op.SUBTRACT)
            '*' -> e.inputOperator(CalculatorEngine.Op.MULTIPLY)
            '/' -> e.inputOperator(CalculatorEngine.Op.DIVIDE)
            '=' -> e.equals()
            '%' -> e.percent()
            'n' -> e.toggleSign()
            '<' -> e.backspace()
            'C' -> e.clear()
            else -> error("bad key $k")
        }
        return e
    }

    private fun check(keys: String, expected: String) =
        assertEquals("keys: $keys", expected, calc(keys).display)

    @Test fun startsAtZero() = check("", "0")
    @Test fun addition() = check("7+8=", "15")
    @Test fun subtraction() = check("9-12=", "-3")
    @Test fun multiplication() = check("9*6=", "54")
    @Test fun division() = check("10/4=", "2.5")
    @Test fun decimalsAreExact() = check("0.1+0.2=", "0.3")
    @Test fun repeatingDecimal() = check("2/3=", "0.666666666667")
    @Test fun divideByZero() = check("5/0=", "Error")
    @Test fun digitAfterErrorStartsFresh() = check("5/0=7", "7")
    @Test fun chainedLeftToRight() = check("2+3*4=", "20")
    @Test fun intermediateResultShown() = check("2+3*", "5")
    @Test fun operatorPressedTwiceIsReplaced() = check("6+*2=", "12")
    @Test fun percentOfNumber() = check("50%", "0.5")
    @Test fun percentAddsShare() = check("200+10%=", "220")
    @Test fun percentThenOperatorKeepsValue() = check("200+10%*2=", "440")
    @Test fun toggleSign() = check("4n", "-4")
    @Test fun toggleSignTwice() = check("4nn", "4")
    @Test fun negativeSecondOperand() = check("5+n3=", "2")
    @Test fun backspace() = check("123<", "12")
    @Test fun backspaceToZero() = check("7<", "0")
    @Test fun backspaceDoesNotEditResult() = check("2+3=<", "5")
    @Test fun onlyOneDecimalPoint() = check("1..5", "1.5")
    @Test fun leadingDecimal() = check(".5+.5=", "1")
    @Test fun noLeadingZeros() = check("0007", "7")
    @Test fun clearResets() = check("12+3C", "0")
    @Test fun newNumberAfterEquals() = check("2+3=9", "9")
    @Test fun continueFromResult() = check("2+3=*2=", "10")
    @Test fun equalsWithoutSecondOperandUsesSame() = check("5+=", "10")
    @Test fun hugeNumberUsesScientific() = check("999999999999999*999999999999999=", "1E+30")
    @Test fun inputLimitedTo15Digits() = check("1234567890123456789", "123456789012345")

    @Test fun expressionLine() {
        val e = calc("12+3")
        assertEquals("12 +", e.expression)
        e.equals()
        assertEquals("12 + 3 =", e.expression)
        assertEquals("15", e.display)
    }
}
