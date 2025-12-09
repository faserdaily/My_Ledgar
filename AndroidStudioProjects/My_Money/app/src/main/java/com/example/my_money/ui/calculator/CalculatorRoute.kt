package com.example.my_money.ui.calculator

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import kotlinx.coroutines.launch

// ============================================================================
// CalculatorRoute
// ============================================================================
// 計算機路由入口
// 功能：連接導航層與 Calculator UI，管理 ViewModel
// 原理：
// 1. 取得 CalculatorViewModel 實例
// 2. 連接 ViewModel 狀態與 Calculator 組件
// 3. 提供返回導航功能
// ============================================================================
@Composable
fun CalculatorRoute(
    onNavigateBack: () -> Unit,
    calculatorViewModel: CalculatorViewModel = viewModel()
) {
    val context = LocalContext.current
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // 建立返回回呼，將結果存入剪貼簿
    val onNavigateBackWithResult: () -> Unit = {
        val resultText: String = calculatorViewModel.uiState.result
        // 將結果存入剪貼簿（使用 Android 原生 ClipboardManager）
        val clipboardManager: ClipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData: ClipData = ClipData.newPlainText("計算結果", resultText)
        clipboardManager.setPrimaryClip(clipData)
        // 第一個協程：顯示 Snackbar
        scope.launch {
            snackbarHostState.showSnackbar(
                message = "已複製計算結果：$resultText",
                duration = SnackbarDuration.Indefinite
            )
        }
        // 第二個協程：控制時間和導航
        scope.launch {
            kotlinx.coroutines.delay(1500) // 等待 1.5 秒
            snackbarHostState.currentSnackbarData?.dismiss()
            kotlinx.coroutines.delay(500) // 等待 0.5 秒確保關閉動畫完成
            onNavigateBack()
        }
    }
    
    Calculator(
        modifier = Modifier.fillMaxSize(),
        calculatorViewModel = calculatorViewModel,
        snackbarHostState = snackbarHostState,
        onNavigateBack = onNavigateBackWithResult
    )
}

