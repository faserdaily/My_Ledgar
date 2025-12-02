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
// 2. equation 顯示計算過程（上方小顯示區）
// 3. result 顯示計算結果（下方白色底框），實時更新
// 4. 支持基本的四則運算和括號
// ============================================================================
class CalculatorViewModel : ViewModel() {

    // 私有內部狀態
    private var _uiState: CalculatorUiState by mutableStateOf(CalculatorUiState())
    
    // 公開暴露給外部使用
    val uiState: CalculatorUiState
        get() = _uiState

    private fun updateUiState(block: (CalculatorUiState) -> CalculatorUiState) {
        val newState: CalculatorUiState = block(_uiState)
        _uiState = newState
        // 每次更新後，嘗試計算結果
        updateResult(newState.equation)
    }
    
    /**
     * 更新計算結果（實時計算）
     */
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
            // 如果計算失敗（例如表達式不完整），顯示最後一個數字或保持當前結果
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
                // 全部清除
                _uiState = CalculatorUiState()
            }
            "C" -> {
                // 清除最後一個字符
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
                // 計算結果並將結果設為新的表達式起點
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
                // 運算符處理
                handleOperator(btn)
            }
            "(" -> {
                // 左括號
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
                // 右括號
                val currentEquation: String = uiState.equation
                val openCount: Int = currentEquation.count { it == '(' }
                val closeCount: Int = currentEquation.count { it == ')' }
                
                // 只有當左括號多於右括號時才允許添加右括號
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
                // 小數點處理
                handleDecimalPoint()
            }
            else -> {
                // 數字處理
                handleNumber(btn)
            }
        }
    }
    
    /**
     * 處理運算符按鈕
     */
    private fun handleOperator(operator: String) {
        val currentEquation: String = uiState.equation
        
        if (endsWithOperator(currentEquation)) {
            // 如果末尾已經是運算符，替換為新運算符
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
            // 如果剛計算完結果，從結果開始新的計算
            updateUiState { 
                it.copy(
                    equation = uiState.result + operator,
                    currentOperation = operator,
                    isNewNumber = true,
                    hasDecimal = false
                )
            }
        } else {
            // 正常情況：添加運算符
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
    
    /**
     * 處理小數點按鈕
     */
    private fun handleDecimalPoint() {
        val currentEquation: String = uiState.equation
        
        if (uiState.isNewNumber) {
            // 如果是新數字，顯示 "0."
            updateUiState { 
                it.copy(
                    equation = "0.",
                    isNewNumber = false,
                    hasDecimal = true
                )
            }
        } else {
            // 檢查當前數字是否已有小數點
            val lastNumber: String? = getLastNumber(currentEquation)
            if (lastNumber != null && !lastNumber.contains(".")) {
                // 當前數字沒有小數點，可以添加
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
    
    /**
     * 處理數字按鈕
     */
    private fun handleNumber(number: String) {
        val currentEquation: String = uiState.equation
        
        if (uiState.isNewNumber) {
            // 如果是新數字，替換顯示（但保留運算符）
            if (endsWithOperator(currentEquation)) {
                // 如果末尾是運算符，追加數字
                updateUiState { 
                    it.copy(
                        equation = currentEquation + number,
                        isNewNumber = false,
                        hasDecimal = false
                    )
                }
            } else {
                // 否則替換顯示
                updateUiState { 
                    it.copy(
                        equation = number,
                        isNewNumber = false,
                        hasDecimal = false
                    )
                }
            }
        } else {
            // 追加數字
            updateUiState { 
                it.copy(
                    equation = currentEquation + number,
                    isNewNumber = false
                )
            }
        }
    }
    
    /**
     * 檢查字符串是否以運算符結尾
     */
    private fun endsWithOperator(str: String): Boolean {
        if (str.isEmpty()) return false
        val lastChar: Char = str[str.length - 1]
        return lastChar == '+' || lastChar == '-' || lastChar == '*' || lastChar == '/'
    }
    
    /**
     * 移除末尾的運算符
     */
    private fun removeTrailingOperator(str: String): String {
        if (endsWithOperator(str)) {
            return str.substring(0, str.length - 1).trim()
        }
        return str.trim()
    }
    
    /**
     * 獲取表達式中最後一個數字（用於檢查小數點或顯示結果）
     */
    private fun getLastNumber(expression: String): String? {
        // 從後往前查找最後一個數字序列（可能包含小數點）
        val regex: Regex = Regex("""\d+\.?\d*""")
        val matches: Sequence<MatchResult> = regex.findAll(expression)
        val lastMatch: MatchResult? = matches.lastOrNull()
        return lastMatch?.value
    }

    /**
     * 計算表達式結果
     */
    fun calculateResult(equation: String): String {
        val context: Context = Context.enter()
        try {
            context.optimizationLevel = -1
            val scriptable: Scriptable = context.initStandardObjects()
            var finalResult: String = context.evaluateString(scriptable, equation, "Javascript", 1, null).toString()
            
            // 移除末尾的 ".0"
            if (finalResult.endsWith(".0")) {
                finalResult = finalResult.replace(".0", "")
            }
            
            return finalResult
        } finally {
            Context.exit()
        }
    }
}
