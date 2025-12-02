package com.example.my_money.ui.calculator

// ============================================================================
// CalculatorUiState
// ============================================================================
// 計算器頁面的 UI 狀態管理
// 設計原理：
// 1. 管理計算器的顯示和計算狀態
// 2. 追蹤當前操作和之前的值
// 3. 提供完整的計算過程狀態
// ============================================================================
data class CalculatorUiState(
    // 顯示狀態
    val equation: String = "",                          // 計算過程（顯示在上方）
    val result: String = "0",                          // 計算結果（顯示在白色底框）
    
    // 計算狀態
    val previousValue: Double? = null,                  // 上一個輸入的數值
    val currentOperation: String? = null,               // 當前操作（+、-、×、÷）
    
    // 輸入狀態
    val isNewNumber: Boolean = true,                    // 是否開始輸入新數字
    val hasDecimal: Boolean = false                     // 是否已輸入小數點
)
