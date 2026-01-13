package com.example.lab1

import android.graphics.Color
import android.os.Bundle
import android.view.MotionEvent
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var displayText: TextView
    private val calc = CalculatorLogic()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        displayText = findViewById(R.id.display)


        setupButtonListeners()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupButtonListeners() {


        val digitBtns = intArrayOf(
            R.id.btn_zero, R.id.btn_one,
             R.id.btn_two, R.id.btn_three,
            R.id.btn_four,
             R.id.btn_five, R.id.btn_six, R.id.btn_seven,
            R.id.btn_eight, R.id.btn_nine
        )



        for (id in digitBtns) {
            val button = findViewById<Button>(id)
            button.setOnClickListener {
                calc.onDigitPressed(button.text.toString())
                updateDisplay()
            }
            setupButtonTouchListener(button)
        }



        val operatorBtns = mapOf(
            R.id.plus to "+",
            R.id.minus to "-",
            R.id.btn_X to "*",
            R.id.btn_raz to "/"
        )

        for ((id, op) in operatorBtns) {
            val button = findViewById<Button>(id)
            button.setOnClickListener {
                calc.onOperatorPressed(op)
                updateDisplay()
            }
            setupButtonTouchListener(button)
        }


        val equalsBtn = findViewById<Button>(R.id.btn_equal)
        equalsBtn.setOnClickListener {
            val result = calc.onEqualsPressed()
            displayText.text = result
        }
        setupButtonTouchListener(equalsBtn)


        val clearBtn = findViewById<Button>(R.id.btn_clear)
        clearBtn.setOnClickListener {
            calc.onClearPressed()
            updateDisplay()
        }
        setupButtonTouchListener(clearBtn)

        val decimalBtn = findViewById<Button>(R.id.btn_decimal)
        decimalBtn.setOnClickListener {
            calc.onDecimalPressed()
            updateDisplay()
        }
        setupButtonTouchListener(decimalBtn)


        val sqrtBtn = findViewById<Button>(R.id.btn_sqrt)
        sqrtBtn.setOnClickListener {
            val result = calc.onSqrtPressed()
            displayText.text = result
        }
        setupButtonTouchListener(sqrtBtn)

        val powerBtn = findViewById<Button>(R.id.btn_power)
        powerBtn.setOnClickListener {
            val result = calc.onPowerPressed()
            displayText.text = result
        }
        setupButtonTouchListener(powerBtn)

        val plusMinusBtn = findViewById<Button>(R.id.btn_plus_minus)
        plusMinusBtn.setOnClickListener {
            val result = calc.onPlusMinusPressed()
            displayText.text = result
        }
        setupButtonTouchListener(plusMinusBtn)
    }

    private fun updateDisplay() {
        displayText.text = calc.getCurrentDisplay()
    }


    private fun setupButtonTouchListener(button: Button) {
        val originalColor = when (button.id) {
            R.id.btn_zero, R.id.btn_one, R.id.btn_two, R.id.btn_three,
            R.id.btn_four, R.id.btn_five, R.id.btn_six, R.id.btn_seven,
            R.id.btn_eight, R.id.btn_nine, R.id.btn_decimal -> getThemeColor(R.color.digit_button_color)
            R.id.plus, R.id.minus, R.id.btn_X, R.id.btn_raz -> getThemeColor(R.color.operator_button_color)
            R.id.btn_sqrt, R.id.btn_power -> getThemeColor(R.color.function_button_color)
            R.id.btn_equal -> getThemeColor(R.color.special_button_color)
            R.id.btn_clear -> getThemeColor(R.color.clear_button_color)
            R.id.btn_plus_minus -> getThemeColor(R.color.operator_button_color)
            else -> Color.LTGRAY
        }


        button.tag = originalColor
        val pressedColor = getPressedColor(originalColor)

        button.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    button.setBackgroundColor(pressedColor)
                }
                MotionEvent.ACTION_UP -> {
                    button.setBackgroundColor(originalColor)
                    view.performClick()
                }
                MotionEvent.ACTION_CANCEL -> {
                    button.setBackgroundColor(originalColor)
                }
            }

            true
        }
    }

    private fun getThemeColor(colorResId: Int): Int {
        val typedValue = android.util.TypedValue()
        val theme = this.theme
        theme.resolveAttribute(colorResId, typedValue, true)
        return typedValue.data
    }

    private fun getPressedColor(originalColor: Int): Int {

        val red = (Color.red(originalColor) * 0.8).toInt()
        val green = (Color.green(originalColor) * 0.8).toInt()
        val blue = (Color.blue(originalColor) * 0.8).toInt()
        return Color.rgb(red, green, blue)
    }
}