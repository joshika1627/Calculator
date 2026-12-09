package com.joshika.calci

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.math.BigDecimal

class MainActivity : Activity() {
    private lateinit var display: TextView
    private var storedValue: Double? = null
    private var pendingOperator: String? = null
    private var startNewNumber = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildCalculator()
    }

    private fun buildCalculator() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 28, 20, 20)
            setBackgroundColor(Color.rgb(18, 22, 32))
        }

        display = TextView(this).apply {
            text = "0"
            textSize = 42f
            setTextColor(Color.WHITE)
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            setPadding(12, 20, 12, 20)
            maxLines = 2
        }
        root.addView(display, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.2f
        ))

        val keys = arrayOf(
            arrayOf("AC", "⌫", "%", "÷"),
            arrayOf("7", "8", "9", "×"),
            arrayOf("4", "5", "6", "−"),
            arrayOf("1", "2", "3", "+"),
            arrayOf("±", "0", ".", "=")
        )

        val grid = GridLayout(this).apply {
            columnCount = 4
            rowCount = 5
            useDefaultMargins = true
        }

        keys.forEach { row ->
            row.forEach { key ->
                val button = Button(this).apply {
                    text = key
                    textSize = 21f
                    isAllCaps = false
                    setTextColor(Color.WHITE)
                    setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                        if (key in listOf("÷", "×", "−", "+", "="))
                            Color.rgb(58, 119, 235)
                        else if (key in listOf("AC", "⌫", "%", "±"))
                            Color.rgb(65, 75, 94)
                        else Color.rgb(39, 47, 63)
                    ))
                    setOnClickListener { onKey(key) }
                }
                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(5, 5, 5, 5)
                }
                grid.addView(button, params)
            }
        }
        root.addView(grid, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 2.8f
        ))
        setContentView(root)
    }

    private fun onKey(key: String) {
        val current = display.text.toString()
        when (key) {
            "AC" -> {
                display.text = "0"
                storedValue = null
                pendingOperator = null
                startNewNumber = true
            }
            "⌫" -> {
                display.text = if (current.length <= 1 || (current.length == 2 && current.startsWith("-"))) {
                    "0"
                } else current.dropLast(1)
                startNewNumber = false
            }
            "+", "−", "×", "÷" -> {
                val value = current.toDoubleOrNull() ?: return
                if (storedValue != null && pendingOperator != null && !startNewNumber) {
                    calculate()
                }
                storedValue = display.text.toString().toDoubleOrNull()
                pendingOperator = key
                startNewNumber = true
            }
            "=" -> calculate()
            "%" -> {
                val value = current.toDoubleOrNull() ?: return
                display.text = format(value / 100.0)
                startNewNumber = true
            }
            "±" -> {
                val value = current.toDoubleOrNull() ?: return
                display.text = format(-value)
            }
            "." -> {
                if (startNewNumber) {
                    display.text = "0."
                    startNewNumber = false
                } else if (!current.contains(".")) {
                    display.text = "$current."
                }
            }
            else -> {
                display.text = if (startNewNumber || current == "0") key else current + key
                startNewNumber = false
            }
        }
    }

    private fun calculate() {
        val first = storedValue ?: return
        val second = display.text.toString().toDoubleOrNull() ?: return
        val op = pendingOperator ?: return
        val result = when (op) {
            "+" -> first + second
            "−" -> first - second
            "×" -> first * second
            "÷" -> {
                if (second == 0.0) {
                    Toast.makeText(this, "Cannot divide by zero", Toast.LENGTH_SHORT).show()
                    return
                }
                first / second
            }
            else -> return
        }
        display.text = format(result)
        storedValue = null
        pendingOperator = null
        startNewNumber = true
    }

    private fun format(value: Double): String {
        if (!value.isFinite()) return "Error"
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
    }
}
