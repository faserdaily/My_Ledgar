package com.example.my_money.ui.calculator

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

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
    viewModel: CalculatorViewModel = viewModel()
) {
    Calculator(
        modifier = Modifier.fillMaxSize(),
        viewModel = viewModel,
        onNavigateBack = onNavigateBack
    )
}

