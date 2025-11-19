package com.example.my_money.ui.calculator

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * 使用範例：如何在任何頁面中添加計算機浮動按鈕
 * 
 * 使用方法：
 * 1. 在您的 Composable 函數中，使用 Box 包裹內容
 * 2. 添加 CalculatorFloatingButton，並使用 Alignment 定位
 * 
 * 範例代碼：
 * ```
 * @Composable
 * fun YourScreen() {
 *     Box(modifier = Modifier.fillMaxSize()) {
 *         // 您的頁面內容
 *         YourContent()
 *         
 *         // 添加計算機浮動按鈕（右下角）
 *         CalculatorFloatingButton(
 *             modifier = Modifier
 *                 .align(Alignment.BottomEnd)
 *                 .padding(16.dp)
 *         )
 *     }
 * }
 * ```
 */

// 範例：在一個簡單頁面中使用
@Composable
fun CalculatorFloatingButtonExample() {
    Box(modifier = Modifier.fillMaxSize()) {
        // 頁面內容
        Text(
            text = "這是您的頁面內容",
            modifier = Modifier.align(Alignment.Center)
        )
        
        // 添加計算機浮動按鈕（右下角）
        CalculatorFloatingButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

