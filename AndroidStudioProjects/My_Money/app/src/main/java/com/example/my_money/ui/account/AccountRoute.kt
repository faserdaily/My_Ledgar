package com.example.my_money.ui.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import kotlinx.coroutines.launch

// ============================================================================
// AccountRoute
// ============================================================================
// 帳戶管理頁面的路由入口
// 功能：連接導航層與 AccountScreen UI
// 原理：
// 1. 接收導航回呼，傳遞給 AccountScreen
// 2. 作為 NavHost 的進入點
// 3. 保持 UI 層純淨，所有導航邏輯在此處理
// ============================================================================
@Composable
fun AccountRoute(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accountViewModel: AccountViewModel = viewModel()
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // 監聽錯誤訊息並顯示 Snackbar
    LaunchedEffect(accountViewModel.uiState.error) {
        val error: String? = accountViewModel.uiState.error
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
                accountViewModel.clearError()
            }
        }
    }
    
    AccountScreen(
        accountUiState = accountViewModel.uiState,
        snackbarHostState = snackbarHostState,
        onNavigateBack = onNavigateBack,
        onAccountNameChanged = accountViewModel::onAccountNameChanged,
        onAccountTypeChanged = accountViewModel::onAccountTypeChanged,
        onBalanceChanged = accountViewModel::onBalanceChanged,
        onCurrencyChanged = accountViewModel::onCurrencyChanged,
        onCreditLimitChanged = accountViewModel::onCreditLimitChanged,
        onNotesChanged = accountViewModel::onNotesChanged,
        onEditAccount = accountViewModel::onEditAccount,
        onResetForm = accountViewModel::onResetForm,
        onSubmitClick = accountViewModel::onSubmitClick,
        onShowDeleteConfirm = accountViewModel::onShowDeleteConfirm,
        onHideDeleteConfirm = accountViewModel::onHideDeleteConfirm,
        onConfirmDelete = accountViewModel::onConfirmDelete,
        modifier = modifier
    )
}
