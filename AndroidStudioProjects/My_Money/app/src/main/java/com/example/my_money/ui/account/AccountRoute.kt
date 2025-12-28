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

@Composable
fun AccountRoute(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accountViewModel: AccountViewModel = viewModel()
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(accountViewModel.uiState.error) {
        val error: String? = accountViewModel.uiState.error
        if (error != null) {

            scope.launch {
                snackbarHostState.showSnackbar(
                    message = error,
                    duration = SnackbarDuration.Indefinite
                )
            }

            scope.launch {
                kotlinx.coroutines.delay(2000)
                snackbarHostState.currentSnackbarData?.dismiss()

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
