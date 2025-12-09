package com.example.my_money.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import com.example.my_money.data.UserSession
import com.example.my_money.data.models.Transaction
import kotlinx.coroutines.launch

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
    onNavigateToAccount: () -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    onNavigateToEditTransaction: (String) -> Unit,  // 導航到編輯交易頁面（參數：交易 ID）
    onNavigateToChart: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 使用 UserSession 中的 userId 創建 ViewModel
    val homeViewModel: HomeViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return HomeViewModel(userId = UserSession.currentUserId, userAccount = UserSession.currentUserAccount) as T
            }
        }
    )
    
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // 每次進入首頁時刷新交易列表（確保顯示最新的交易）
    LaunchedEffect(Unit) {
        homeViewModel.refreshTransactions()
    }
    
    // 監聽錯誤訊息並顯示 Snackbar
    LaunchedEffect(homeViewModel.errorMessage) {
        val error: String? = homeViewModel.errorMessage
        if (error != null) {
            // 第一個協程：顯示 Snackbar
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = error,
                    duration = SnackbarDuration.Indefinite
                )
            }
            // 第二個協程：控制時間和清除錯誤
            scope.launch {
                kotlinx.coroutines.delay(2000) // 等待 2 秒
                snackbarHostState.currentSnackbarData?.dismiss()
                // 顯示後清除錯誤狀態
                homeViewModel.clearError()
            }
        }
    }
    
    HomeScreen(
        homeTransactions = homeViewModel.transactions,
        snackbarHostState = snackbarHostState,
        getCategoryName = { categoryId: String -> homeViewModel.getCategoryName(categoryId) },
        accounts = homeViewModel.accounts,
        categories = homeViewModel.getAvailableCategories(),
        filterAccountId = homeViewModel.filterAccountId,
        filterCategoryId = homeViewModel.filterCategoryId,
        filterType = homeViewModel.filterType,
        onFilterAccountChanged = { accountId: String? -> 
            homeViewModel.setFilterAccount(accountId) 
        },
        onFilterCategoryChanged = { categoryId: String? -> 
            homeViewModel.setFilterCategory(categoryId) 
        },
        onFilterTypeChanged = { type: com.example.my_money.data.models.TransactionType? -> 
            homeViewModel.setFilterType(type) 
        },
        onNavigateToDetails = onNavigateToDetails,
        onNavigateToAccount = onNavigateToAccount,
        onNavigateToAddTransaction = onNavigateToAddTransaction,
        onNavigateToEditTransaction = onNavigateToEditTransaction,
        onNavigateToChart = onNavigateToChart,
        onSignOut = onSignOut,
        onDeleteTransaction = { transactionId: String -> homeViewModel.deleteTransaction(transactionId) }
    )
}
