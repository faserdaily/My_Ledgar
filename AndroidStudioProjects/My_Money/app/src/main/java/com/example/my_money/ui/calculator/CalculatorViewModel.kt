package com.example.my_money.ui.calculator

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.mozilla.javascript.Context
import org.mozilla.javascript.Scriptable

// ============================================================================
// CalculatorViewModel
// ============================================================================
// 計算器頁面的業務邏輯和狀態管理
// 設計原理：
// 1. 使用 UiState 管理計算器狀態
// 2. 提供按鈕點擊處理和計算邏輯
// 3. 支持基本的四則運算
// ============================================================================
class CalculatorViewModel : ViewModel() {

    // 私有內部狀態
    private var _uiState: CalculatorUiState by mutableStateOf(CalculatorUiState())
    
    // 公開暴露給外部使用
    val uiState: CalculatorUiState
        get() = _uiState

    private fun updateUiState(block: (CalculatorUiState) -> CalculatorUiState) {
        _uiState = block(_uiState)
    }

    fun onButtonClick(btn: String) {
        Log.i("Clicked Button", btn)

        when (btn) {
            "AC" -> updateUiState { CalculatorUiState() }
            "C" -> {
                if (uiState.display.isNotEmpty() && uiState.display != "0") {
                    val newDisplay = uiState.display.substring(0, uiState.display.length - 1)
                    updateUiState { it.copy(display = if (newDisplay.isEmpty()) "0" else newDisplay, hasDecimal = newDisplay.contains(".")) }
                }
            }
            "=" -> {
                try {
                    val result = calculateResult(uiState.display)
                    updateUiState { it.copy(display = result, previousValue = null, currentOperation = null, isNewNumber = true, hasDecimal = result.contains(".")) }
                } catch (e: Exception) {
                    updateUiState { it.copy(display = "錯誤") }
                }
            }
            in listOf("+", "-", "*", "/") -> {
                updateUiState { it.copy(previousValue = uiState.display.toDoubleOrNull(), currentOperation = btn, isNewNumber = true, hasDecimal = false) }
            }
            "." -> {
                if (!uiState.hasDecimal && !uiState.isNewNumber) {
                    updateUiState { it.copy(display = uiState.display + ".", hasDecimal = true, isNewNumber = false) }
                } else if (uiState.isNewNumber) {
                    updateUiState { it.copy(display = "0.", hasDecimal = true, isNewNumber = false) }
                }
            }
            else -> {
                val newDisplay = if (uiState.isNewNumber) btn else uiState.display + btn
                updateUiState { it.copy(display = newDisplay, isNewNumber = false) }
            }
        }
    }

    fun calculateResult(equation : String) : String{
        val context : Context = Context.enter()
        try {
            context.optimizationLevel = -1
            val scriptable : Scriptable = context.initStandardObjects()
            var finalResult = context.evaluateString(scriptable,equation,"Javascript",1,null).toString()
            if(finalResult.endsWith(".0")){
                finalResult = finalResult.replace(".0","")
            }
            return finalResult
        } finally {
            Context.exit()
        }
    }
    
    // 提取表達式中最後一個有效的數字
    private fun extractLastNumber(equation: String): String? {
        // 移除末尾的運算符和空格
        val cleaned = equation.trim()
        if (cleaned.isEmpty()) return null
        
        // 從後往前查找最後一個數字（支援小數）
        val regex = Regex("""(\d+\.?\d*)""")
        val matches = regex.findAll(cleaned)
        val lastMatch = matches.lastOrNull()
        
        return lastMatch?.value
    }
    
    // 移除表達式末尾的運算符
    private fun removeLastOperator(equation: String): String {
        val trimmed = equation.trim()
        return when {
            trimmed.endsWith("+") -> trimmed.substring(0, trimmed.length - 1).trim()
            trimmed.endsWith("-") -> trimmed.substring(0, trimmed.length - 1).trim()
            trimmed.endsWith("*") -> trimmed.substring(0, trimmed.length - 1).trim()
            trimmed.endsWith("/") -> trimmed.substring(0, trimmed.length - 1).trim()
            else -> trimmed
        }
    }

}

