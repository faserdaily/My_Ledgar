package com.example.my_money.ui.calculator

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import org.mozilla.javascript.Context
import org.mozilla.javascript.Scriptable

class CalculatorViewModel  : ViewModel(){

    private val _equationText = MutableLiveData("")
    val equationText : LiveData<String> = _equationText

    private val _resultText = MutableLiveData("0")
    val resultText : LiveData<String> = _resultText

    fun onButtonClick(btn : String){
        Log.i("Clicked Button", btn)

        _equationText.value?.let {
            if(btn=="AC"){
                _equationText.value = ""
                _resultText.value = "0"
                return
            }

            if(btn=="C"){
                if(it.isNotEmpty()){
                    val newValue = it.substring(0,it.length-1)
                    _equationText.value = newValue
                    // 重新計算結果
                    if(newValue.isNotEmpty()) {
                        try {
                            _resultText.value = calculateResult(newValue)
                        } catch (e: Exception) {
                            // 如果計算失敗，嘗試提取最後一個數字
                            _resultText.value = extractLastNumber(newValue) ?: "0"
                        }
                    } else {
                        _resultText.value = "0"
                    }
                }
                return
            }

            if(btn == "="){
                _equationText.value = _resultText.value
                return
            }

            _equationText.value = it+btn

            // 如果輸入的是運算符，且表達式以運算符結尾，計算運算符之前的部分
            val isOperator = btn in listOf("+", "-", "*", "/", "(", ")")
            if (isOperator && _equationText.value?.let { expr -> 
                val trimmed = expr.trim()
                trimmed.endsWith("+") || 
                trimmed.endsWith("-") || 
                trimmed.endsWith("*") || 
                trimmed.endsWith("/")
            } == true) {
                // 表達式以運算符結尾，計算運算符之前的部分
                val expressionWithoutLastOperator = removeLastOperator(_equationText.value.toString())
                if (expressionWithoutLastOperator.isNotEmpty()) {
                    try {
                        _resultText.value = calculateResult(expressionWithoutLastOperator)
                    } catch (e: Exception) {
                        // 如果計算失敗，嘗試提取最後一個數字
                        val lastNumber = extractLastNumber(expressionWithoutLastOperator)
                        _resultText.value = lastNumber ?: "錯誤"
                    }
                } else {
                    // 如果移除運算符後為空，顯示最後一個數字
                    val lastNumber = extractLastNumber(_equationText.value.toString())
                    _resultText.value = lastNumber ?: "0"
                }
                return
            }

            //Calculate Result
            try {
               _resultText.value =  calculateResult(_equationText.value.toString())
            }catch (e: Exception){
                // 計算失敗時，嘗試提取最後一個有效數字
                val lastNumber = extractLastNumber(_equationText.value.toString())
                _resultText.value = lastNumber ?: "錯誤"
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

