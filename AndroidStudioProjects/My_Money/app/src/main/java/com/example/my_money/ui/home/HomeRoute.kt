package com.example.my_money.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// ============================================================================
// HomeRoute
// ============================================================================
// 提供給 NavHost 呼叫的進入點，負責連接導航與 HomeScreen UI。
// 設計原理：
// 1. 由上層傳入導航事件，維持層級分離
// 2. 作為導航層與 UI 層的橋接
// ============================================================================
// 職責：
//  - 橋接 Navigation 層與 UI 層
//  - 處理導航事件回呼
//  - 連接 HomeScreen 組件
// ============================================================================
// 主頁面路由入口
// 功能：連接導航層與 HomeScreen UI
// 原理：
// 1. 接收導航回呼，傳遞給 HomeScreen
// 2. 作為 NavHost 的進入點
// 3. 保持 UI 層純淨，所有導航邏輯在此處理
@Composable
fun HomeRoute(
    onNavigateToDetails: () -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    onNavigateToChart: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    HomeScreen(
        onNavigateToDetails = onNavigateToDetails,
        onNavigateToAddTransaction = onNavigateToAddTransaction,
        onNavigateToChart = onNavigateToChart,
        onSignOut = onSignOut
    )
}
