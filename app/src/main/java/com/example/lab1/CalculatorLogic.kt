package com.example.lab1

import kotlin.math.*

class CalculatorLogic {

    private var currentDigit = ""

    private var displayOutput = ""


    private var newOperation = true
    private var negativeNumber = false

    fun getCurrentDisplay(): String {
        return if (displayOutput.isNotEmpty()) displayOutput else "0"
    }

    fun onDigitPressed(digit: String) {
        if (newOperation) {
            if (digit == "0" && currentDigit.isEmpty()) {
                currentDigit = digit
                displayOutput += digit
                newOperation = false
            } else {
                currentDigit = digit
                displayOutput += digit
                newOperation = false
            }


        } else
         {
            if (currentDigit.startsWith("0") && !currentDigit.contains(".") && currentDigit.length == 1) {
                return
            }

            currentDigit += digit
            if (displayOutput.isNotEmpty() &&
                (displayOutput.last() == '+' || displayOutput.last() == '-' ||
                 displayOutput.last() == '*' || displayOutput.last() == '/')) {
                displayOutput += digit
            } else {
                val lastDigit = getLastDigitFromOutput(displayOutput)
                if (lastDigit != null) {
                    displayOutput = displayOutput.dropLast(lastDigit.length) + currentDigit
                } else {
                    displayOutput = currentDigit
                }
            }
        }
    }

    fun onDecimalPressed() {

        if (newOperation) {
            currentDigit = "0."
            displayOutput += "0."
            newOperation = false
        } else if (!currentDigit.contains(".")) {
            if (currentDigit.startsWith("0") && currentDigit.length == 1) {
                currentDigit += "."
                val lastDigit = getLastDigitFromOutput(displayOutput)
                if (lastDigit != null) {
                    displayOutput = displayOutput.dropLast(lastDigit.length) + currentDigit
                }
                else {
                    displayOutput = currentDigit
                }


            }
            else if (!(currentDigit.startsWith("0") && currentDigit.length > 1)) {
                currentDigit += "."
                val lastDigit = getLastDigitFromOutput(displayOutput)
                if (lastDigit != null) {
                    displayOutput = displayOutput.dropLast(lastDigit.length) + currentDigit
                } else {
                    displayOutput = currentDigit
                }
            }
        }
    }


    fun onOperatorPressed(op: String) {
        if (currentDigit.isNotEmpty() || displayOutput.isNotEmpty()) {
            if (displayOutput.isNotEmpty() &&
                (displayOutput.last() == '+' || displayOutput.last() == '-' ||
                 displayOutput.last() == '*' || displayOutput.last() == '/')) {
                displayOutput = displayOutput.dropLast(1) + op
            }
            else
             {
                displayOutput += op
            }
            currentDigit = ""
            newOperation = true
            negativeNumber = false
        }
    }


    fun onEqualsPressed(): String {
        if (displayOutput.isNotEmpty()) {
            val result = evaluateOutput(displayOutput)
            displayOutput = result
            currentDigit = result
            newOperation = true
            return displayOutput
        }

        return "0"
    }

    private fun evaluateOutput(output: String): String {
        try {
            val tokens = parseOutput(output)
            val result = calculateResult(tokens)
            return if (result == result.toLong().toDouble()) {
                result.toLong().toString()
            }
            else
             {
                result.toString()
            }
        }
        catch (e: Exception) {
            return "Error"
        }
    }

    private fun parseOutput(output: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0


        var lastTokenWasOperator = true

        while (i < output.length) {
            val char = output[i]

            when (char) {
                '+', '*', '/' -> {
                    tokens.add(char.toString())
                    lastTokenWasOperator = true
                    i++
                }
                '-' -> {
                    if (lastTokenWasOperator) {
                        var number = "-"
                        i++

                        while (i < output.length && (output[i].isDigit() || output[i] == '.')) {
                            number += output[i]
                            i++
                        }

                        tokens.add(number)
                    } else {
                        tokens.add(char.toString())
                        i++
                    }
                    lastTokenWasOperator =  true
                }
                '.' -> {
                    if (i > 0 && output[i-1].isDigit()) {
                        if (tokens.isNotEmpty()) {
                            var lastDigit = tokens.removeAt(tokens.size - 1)
                            lastDigit += "."

                            i++
                            while (i < output.length && output[i].isDigit()) {
                                lastDigit += output[i]
                                i++
                            }

                            tokens.add(lastDigit)
                            lastTokenWasOperator = false
                        }
                    } else {
                        var number = "0."
                        i++

                        while (i < output.length && output[i].isDigit()) {
                            number += output[i]
                            i++
                        }

                        tokens.add(number)
                        lastTokenWasOperator = false
                    }
                }
                else -> {
                    if (char.isDigit()) {
                        var number = ""

                        while (i < output.length && (output[i].isDigit() || output[i] == '.')) {
                            number += output[i]
                            i++
                        }

                        tokens.add(number)
                        lastTokenWasOperator = false
                    }
                    else {
                        i++
                    }
                }
            }
        }

        return tokens
    }


    private fun calculateResult(tokens: List<String>): Double {
         var resultTokens = mutableListOf<String>()

        var i = 0

        while (i < tokens.size) {
            if (tokens[i] == "*") {
                val left = resultTokens.removeAt(resultTokens.size - 1).toDouble()
                val right = tokens[++i].toDouble()
                val result = left * right
                resultTokens.add(result.toString())
            } else if (tokens[i] == "/") {
                val left = resultTokens.removeAt(resultTokens.size - 1).toDouble()
                val right = tokens[++i].toDouble()
                if (right == 0.0) throw ArithmeticException("Division by zero")
                val result = left / right
                resultTokens.add(result.toString())
            } else {
                resultTokens.add(tokens[i])
            }
            i++
        }

        var result = resultTokens[0].toDoubleOrNull() ?: 0.0
        i = 1


        while (i < resultTokens.size) {
            val operation = resultTokens[i]
            val nextNumber = resultTokens[i + 1].toDoubleOrNull() ?: 0.0

            when (operation) {
                "+" -> result += nextNumber
                "-" -> result -= nextNumber
            }
            i += 2
        }

        return result
    }

    fun onClearPressed()
    {
        currentDigit = ""
        displayOutput = ""
        newOperation = true

    }

    fun onSqrtPressed(): String {

        if (currentDigit.isNotEmpty()) {
            val num = currentDigit.toDoubleOrNull() ?: return "Error"
            if (num < 0) {
                return "Error"
            }

            val result = sqrt(num)
            val resultString = if (result == result.toLong().toDouble()) {
                result.toLong().toString()
            } else {
                result.toString()
            }

             currentDigit = resultString
            displayOutput = displayOutput.dropLast(getLastDigitFromOutput(displayOutput)?.length ?: 0) + resultString
            newOperation = true
            return displayOutput
        } else {
            val lastDigit = getLastDigitFromOutput(displayOutput)
            if (lastDigit != null) {
                val num = lastDigit.toDoubleOrNull() ?: return "Error"
                if (num < 0) {
                    return "Error"
                }

                val result = sqrt(num)
                val resultString = if (result == result.toLong().toDouble()) {
                    result.toLong().toString()
                } else {
                    result.toString()
                }

                displayOutput = replaceLastDigit(displayOutput, resultString)
                return displayOutput
            }
        }
        return "Error"
    }

    fun onPowerPressed(): String {
        if (currentDigit.isNotEmpty()) {
            val num = currentDigit.toDoubleOrNull() ?: return "Error"
            val result = num.pow(2.0)

            val resultString = if (result == result.toLong().toDouble()) {
                result.toLong().toString()
            } else {
                result.toString()
            }

            currentDigit = resultString
            displayOutput = displayOutput.dropLast(getLastDigitFromOutput(displayOutput)?.length ?: 0) + resultString
            newOperation = true
            return displayOutput
        } else {
            val lastDigit = getLastDigitFromOutput(displayOutput)
            if (lastDigit != null) {
                val num = lastDigit.toDoubleOrNull() ?: return "Error"
                val result = num.pow(2.0)

                val resultString = if (result == result.toLong().toDouble()) {
                    result.toLong().toString()
                } else {
                    result.toString()
                }

                displayOutput = replaceLastDigit(displayOutput, resultString)
                return displayOutput
            }
        }

        return "Error"
    }

    fun onPlusMinusPressed(): String {
        if (currentDigit.isNotEmpty()) {
            val numValue = currentDigit.toDoubleOrNull() ?: return "Error"
            if (numValue == 0.0) {
                return displayOutput
            }

            if (currentDigit.startsWith("-"))
             {
                currentDigit = currentDigit.substring(1)
                negativeNumber = false
            } else {
                currentDigit = "-$currentDigit"
                negativeNumber = true
            }

            val lastDigit = getLastDigitFromOutput(displayOutput)
            if (lastDigit != null) {
                displayOutput = displayOutput.dropLast(lastDigit.length) + currentDigit
            }
            return displayOutput
        } else {
            val lastDigit = getLastDigitFromOutput(displayOutput)
            if (lastDigit != null)
             {
                val num = lastDigit.toDoubleOrNull() ?: return "Error"

                if (num == 0.0) {
                    return displayOutput
                }

                val newNum = -num

                val resultString = if (newNum == newNum.toLong().toDouble()) {
                    newNum.toLong().toString()
                }
                else
                {
                    newNum.toString()
                }

                displayOutput = replaceLastDigit(displayOutput, resultString)
                return displayOutput
            }
        }
        return displayOutput
    }

    private fun getLastDigitFromOutput(output: String): String?
     {
        if (output.isEmpty()) return null

        var lastDigit = ""
        var i = output.length - 1

        while (i >= 0 && output[i] == ' ') {
            i--
        }

        if (i >= 0 && output[i] in "+*/") {
            return null
        }

        if (i >= 0 && output[i] == '-') {
            if (i == 0 || output[i-1] in "+-*/") {
                lastDigit = output[i--] + lastDigit
            }
            else
             {
                return null
            }
        }

        while (i >= 0 && (output[i].isDigit() || output[i] == '.'))
        {
            lastDigit = output[i] + lastDigit
            i--
        }

        if (i >= 0 && output[i] == '-' && (i == 0 || output[i-1] in "+-*/"))
         {
            lastDigit = '-' + lastDigit
        }

        return if (lastDigit.isNotEmpty()) lastDigit else null
    }

    private fun replaceLastDigit(output: String, newDigit: String): String {
        if (output.isEmpty()) return newDigit

        var i = output.length - 1

        while (i >= 0 && output[i] == ' ')
        {
            i--
        }

        while (i >= 0 && (output[i].isDigit() || output[i] == '.')) {
            i--

        }

        if (i >= 0 && output[i] == '-' && (i == 0 || output[i-1] in "+*/"))
        {
            i--
        }

        val lastDigitStart = i + 1
        return output.substring(0, lastDigitStart) + newDigit
    }

    fun getCurrentNumber(): String = currentDigit

    fun setCurrentNumber(number: String) {
        currentDigit = number
        displayOutput = number
        newOperation = true
    }
}