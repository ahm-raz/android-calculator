package com.ahmraz.calculator;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CalculatorEngineTest {

    /** Keys: 0-9 . + - * / = %  n = ±  < = backspace  C = clear */
    private static CalculatorEngine calc(String keys) {
        CalculatorEngine e = new CalculatorEngine();
        for (char k : keys.replace(" ", "").toCharArray()) {
            if (k >= '0' && k <= '9') e.inputDigit(k - '0');
            else switch (k) {
                case '.': e.inputDecimal(); break;
                case '+': e.inputOperator(CalculatorEngine.Op.ADD); break;
                case '-': e.inputOperator(CalculatorEngine.Op.SUBTRACT); break;
                case '*': e.inputOperator(CalculatorEngine.Op.MULTIPLY); break;
                case '/': e.inputOperator(CalculatorEngine.Op.DIVIDE); break;
                case '=': e.equals(); break;
                case '%': e.percent(); break;
                case 'n': e.toggleSign(); break;
                case '<': e.backspace(); break;
                case 'C': e.clear(); break;
                default: throw new IllegalArgumentException("bad key " + k);
            }
        }
        return e;
    }

    private static void check(String keys, String expected) {
        assertEquals("keys: " + keys, expected, calc(keys).getDisplay());
    }

    @Test public void startsAtZero() { check("", "0"); }
    @Test public void addition() { check("7+8=", "15"); }
    @Test public void subtraction() { check("9-12=", "-3"); }
    @Test public void multiplication() { check("9*6=", "54"); }
    @Test public void division() { check("10/4=", "2.5"); }
    @Test public void decimalsAreExact() { check("0.1+0.2=", "0.3"); }
    @Test public void repeatingDecimal() { check("2/3=", "0.666666666667"); }
    @Test public void divideByZero() { check("5/0=", "Error"); }
    @Test public void digitAfterErrorStartsFresh() { check("5/0=7", "7"); }
    @Test public void chainedLeftToRight() { check("2+3*4=", "20"); }
    @Test public void intermediateResultShown() { check("2+3*", "5"); }
    @Test public void operatorPressedTwiceIsReplaced() { check("6+*2=", "12"); }
    @Test public void percentOfNumber() { check("50%", "0.5"); }
    @Test public void percentAddsShare() { check("200+10%=", "220"); }
    @Test public void percentThenOperatorKeepsValue() { check("200+10%*2=", "440"); }
    @Test public void toggleSign() { check("4n", "-4"); }
    @Test public void toggleSignTwice() { check("4nn", "4"); }
    @Test public void negativeSecondOperand() { check("5+n3=", "2"); }
    @Test public void backspace() { check("123<", "12"); }
    @Test public void backspaceToZero() { check("7<", "0"); }
    @Test public void backspaceDoesNotEditResult() { check("2+3=<", "5"); }
    @Test public void onlyOneDecimalPoint() { check("1..5", "1.5"); }
    @Test public void leadingDecimal() { check(".5+.5=", "1"); }
    @Test public void noLeadingZeros() { check("0007", "7"); }
    @Test public void clearResets() { check("12+3C", "0"); }
    @Test public void newNumberAfterEquals() { check("2+3=9", "9"); }
    @Test public void continueFromResult() { check("2+3=*2=", "10"); }
    @Test public void equalsWithoutSecondOperandUsesSame() { check("5+=", "10"); }
    @Test public void hugeNumberUsesScientific() { check("999999999999999*999999999999999=", "1E+30"); }
    @Test public void inputLimitedTo15Digits() { check("1234567890123456789", "123456789012345"); }

    @Test public void expressionLine() {
        CalculatorEngine e = calc("12+3");
        assertEquals("12 +", e.getExpression());
        e.equals();
        assertEquals("12 + 3 =", e.getExpression());
        assertEquals("15", e.getDisplay());
    }
}
