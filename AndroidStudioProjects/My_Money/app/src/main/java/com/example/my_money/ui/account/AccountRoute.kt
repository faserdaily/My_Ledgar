package com.example.my_money.ui.account

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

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
    
    AccountScreen(
        accountUiState = accountViewModel.uiState,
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
