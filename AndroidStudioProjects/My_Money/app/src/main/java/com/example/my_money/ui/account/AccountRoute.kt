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
    val viewModel: AccountViewModel = viewModel()
    
    AccountScreen(
        uiState = viewModel.uiState,
        onNavigateBack = onNavigateBack,
        onAccountNameChanged = viewModel::onAccountNameChanged,
        onAccountTypeChanged = viewModel::onAccountTypeChanged,
        onBalanceChanged = viewModel::onBalanceChanged,
        onCurrencyChanged = viewModel::onCurrencyChanged,
        onCreditLimitChanged = viewModel::onCreditLimitChanged,
        onNotesChanged = viewModel::onNotesChanged,
        onEditAccount = viewModel::onEditAccount,
        onResetForm = viewModel::onResetForm,
        onSubmitClick = viewModel::onSubmitClick,
        onShowDeleteConfirm = viewModel::onShowDeleteConfirm,
        onHideDeleteConfirm = viewModel::onHideDeleteConfirm,
        onConfirmDelete = viewModel::onConfirmDelete,
        modifier = modifier
    )
}
