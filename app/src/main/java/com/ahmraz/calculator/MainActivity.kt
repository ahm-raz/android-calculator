package com.ahmraz.calculator

import android.app.Activity
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.TextView

class MainActivity : Activity() {

    private val engine = CalculatorEngine()
    private lateinit var display: TextView
    private lateinit var expression: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        display = findViewById(R.id.display)
        expression = findViewById(R.id.expression)

        val digitIds = intArrayOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
        digitIds.forEachIndexed { digit, id -> onKey(id) { engine.inputDigit(digit) } }

        onKey(R.id.btnAdd) { engine.inputOperator(CalculatorEngine.Op.ADD) }
        onKey(R.id.btnSubtract) { engine.inputOperator(CalculatorEngine.Op.SUBTRACT) }
        onKey(R.id.btnMultiply) { engine.inputOperator(CalculatorEngine.Op.MULTIPLY) }
        onKey(R.id.btnDivide) { engine.inputOperator(CalculatorEngine.Op.DIVIDE) }
        onKey(R.id.btnEquals) { engine.equals() }
        onKey(R.id.btnDecimal) { engine.inputDecimal() }
        onKey(R.id.btnPercent) { engine.percent() }
        onKey(R.id.btnSign) { engine.toggleSign() }
        onKey(R.id.btnClear) { engine.clear() }
        onKey(R.id.btnBackspace) { engine.backspace() }

        render()
    }

    private fun onKey(id: Int, action: () -> Unit) {
        findViewById<View>(id).setOnClickListener { v ->
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            action()
            render()
        }
    }

    private fun render() {
        display.text = engine.display
        expression.text = engine.expression
    }
}
