package com.example.my_money.ui.calculator

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.mozilla.javascript.Context
import org.mozilla.javascript.Scriptable

class CalculatorViewModel : ViewModel() {

    private var _uiState: CalculatorUiState by mutableStateOf(CalculatorUiState())

    val uiState: CalculatorUiState
        get() = _uiState

    private fun updateUiState(block: (CalculatorUiState) -> CalculatorUiState) {
        val newState: CalculatorUiState = block(_uiState)
        _uiState = newState

        updateResult(newState.equation)
    }

    private fun updateResult(equation: String) {
        if (equation.isEmpty() || equation == "0") {
            _uiState = _uiState.copy(result = "0")
            return
        }

        val cleanedEquation: String = removeTrailingOperator(equation)
        if (cleanedEquation.isEmpty()) {
            _uiState = _uiState.copy(result = "0")
            return
        }

        try {
            val calculatedResult: String = calculateResult(cleanedEquation)
            _uiState = _uiState.copy(result = calculatedResult)
        } catch (e: Exception) {

            val lastNumber: String? = getLastNumber(cleanedEquation)
            if (lastNumber != null) {
                _uiState = _uiState.copy(result = lastNumber)
            }
        }
    }

    fun onButtonClick(btn: String) {
        Log.i("CalculatorViewModel", "按鈕點擊: $btn, 當前表達式: ${uiState.equation}, 當前結果: ${uiState.result}")

        when (btn) {
            "AC" -> {

                _uiState = CalculatorUiState()
            }
            "C" -> {

                val currentEquation: String = uiState.equation
                if (currentEquation.isNotEmpty() && currentEquation != "0") {
                    val newEquation: String = currentEquation.substring(0, currentEquation.length - 1)
                    val finalEquation: String = if (newEquation.isEmpty()) "" else newEquation
                    updateUiState {
                        it.copy(
                            equation = finalEquation,
                            hasDecimal = finalEquation.contains("."),
                            isNewNumber = false
                        )
                    }
                }
            }
            "=" -> {

                val currentEquation: String = uiState.equation
                val cleanedEquation: String = removeTrailingOperator(currentEquation)

                if (cleanedEquation.isEmpty()) {
                    return
                }

                try {
                    val result: String = calculateResult(cleanedEquation)
                    _uiState = CalculatorUiState(
                        equation = "",
                        result = result,
                        isNewNumber = true,
                        hasDecimal = result.contains(".")
                    )
                } catch (e: Exception) {
                    Log.e("CalculatorViewModel", "計算錯誤", e)
                    updateUiState { it.copy(result = "錯誤") }
                }
            }
            in listOf("+", "-", "*", "/") -> {

                handleOperator(btn)
            }
            "(" -> {

                val currentEquation: String = uiState.equation
                val newEquation: String = if (uiState.isNewNumber || currentEquation.isEmpty()) {
                    "("
                } else {
                    currentEquation + "("
                }
                updateUiState {
                    it.copy(
                        equation = newEquation,
                        isNewNumber = false,
                        hasDecimal = false
                    )
                }
            }
            ")" -> {

                val currentEquation: String = uiState.equation
                val openCount: Int = currentEquation.count { it == '(' }
                val closeCount: Int = currentEquation.count { it == ')' }

                if (openCount > closeCount && !endsWithOperator(currentEquation)) {
                    updateUiState {
                        it.copy(
                            equation = currentEquation + ")",
                            isNewNumber = false
                        )
                    }
                }
            }
            "." -> {

                handleDecimalPoint()
            }
            else -> {

                handleNumber(btn)
            }
        }
    }

    private fun handleOperator(operator: String) {
        val currentEquation: String = uiState.equation

        if (endsWithOperator(currentEquation)) {

            val newEquation: String = currentEquation.substring(0, currentEquation.length - 1) + operator
            updateUiState {
                it.copy(
                    equation = newEquation,
                    currentOperation = operator,
                    isNewNumber = true,
                    hasDecimal = false
                )
            }
        } else if (uiState.isNewNumber && uiState.result != "0") {

            updateUiState {
                it.copy(
                    equation = uiState.result + operator,
                    currentOperation = operator,
                    isNewNumber = true,
                    hasDecimal = false
                )
            }
        } else {

            val newEquation: String = if (currentEquation.isEmpty()) {
                "0$operator"
            } else {
                currentEquation + operator
            }
            updateUiState {
                it.copy(
                    equation = newEquation,
                    currentOperation = operator,
                    isNewNumber = true,
                    hasDecimal = false
                )
            }
        }
    }

    private fun handleDecimalPoint() {
        val currentEquation: String = uiState.equation

        if (uiState.isNewNumber) {

            updateUiState {
                it.copy(
                    equation = "0.",
                    isNewNumber = false,
                    hasDecimal = true
                )
            }
        } else {

            val lastNumber: String? = getLastNumber(currentEquation)
            if (lastNumber != null && !lastNumber.contains(".")) {

                updateUiState {
                    it.copy(
                        equation = currentEquation + ".",
                        hasDecimal = true,
                        isNewNumber = false
                    )
                }
            }
        }
    }

    private fun handleNumber(number: String) {
        val currentEquation: String = uiState.equation

        if (uiState.isNewNumber) {

            if (endsWithOperator(currentEquation)) {

                updateUiState {
                    it.copy(
                        equation = currentEquation + number,
                        isNewNumber = false,
                        hasDecimal = false
                    )
                }
            } else {

                updateUiState {
                    it.copy(
                        equation = number,
                        isNewNumber = false,
                        hasDecimal = false
                    )
                }
            }
        } else {

            updateUiState {
                it.copy(
                    equation = currentEquation + number,
                    isNewNumber = false
                )
            }
        }
    }

    private fun endsWithOperator(str: String): Boolean {
        if (str.isEmpty()) return false
        val lastChar: Char = str[str.length - 1]
        return lastChar == '+' || lastChar == '-' || lastChar == '*' || lastChar == '/'
    }

    private fun removeTrailingOperator(str: String): String {
        if (endsWithOperator(str)) {
            return str.substring(0, str.length - 1).trim()
        }
        return str.trim()
    }

    private fun getLastNumber(expression: String): String? {

        val regex: Regex = Regex("""\d+\.?\d*""")
        val matches: Sequence<MatchResult> = regex.findAll(expression)
        val lastMatch: MatchResult? = matches.lastOrNull()
        return lastMatch?.value
    }

    fun calculateResult(equation: String): String {
        val context: Context = Context.enter()
        try {
            context.optimizationLevel = -1
            val scriptable: Scriptable = context.initStandardObjects()
            var finalResult: String = context.evaluateString(scriptable, equation, "Javascript", 1, null).toString()

            if (finalResult.endsWith(".0")) {
                finalResult = finalResult.replace(".0", "")
            }

            return finalResult
        } finally {
            Context.exit()
        }
    }
}
