package com.example.my_money.ui.transaction

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import com.example.my_money.data.UserSession
import kotlinx.coroutines.launch

@Composable
fun TransactionRoute(
    transactionId: String? = null,
    onNavigateBack: (() -> Unit)? = null,
    onCalculator: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {

    android.util.Log.d("TransactionRoute", "TransactionRoute 被調用 - UserSession.currentUserId: ${UserSession.currentUserId}")

    val transactionViewModel: TransactionViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                android.util.Log.d("TransactionRoute", "創建 ViewModel - userId: ${UserSession.currentUserId}")

                return TransactionViewModel(userId = UserSession.currentUserId, userAccount = UserSession.currentUserAccount) as T
            }
        }
    )

    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(transactionId) {
        if (transactionId != null) {
            transactionViewModel.loadTransaction(transactionId)
        }
    }

    LaunchedEffect(transactionViewModel.uiState.error) {
        val error: String? = transactionViewModel.uiState.error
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

                transactionViewModel.clearError()
            }
        }
    }

    TransactionScreen(
        transactionUiState = transactionViewModel.uiState,
        snackbarHostState = snackbarHostState,
        onAmountChanged = { newValue: String ->
            transactionViewModel.onAmountChanged(newValue)
        },
        onTypeChanged = { newType ->
            transactionViewModel.onTypeChanged(newType)
        },
        onCategorySelected = { category ->
            transactionViewModel.onCategorySelected(category)
        },
        onAccountSelected = { account ->
            transactionViewModel.onAccountSelected(account)
        },
        onPaymentMethodChanged = { newMethod ->
            transactionViewModel.onPaymentMethodChanged(newMethod)
        },
        onStatusChanged = { newStatus ->
            transactionViewModel.onStatusChanged(newStatus)
        },
        onNotesChanged = { newNotes: String ->
            transactionViewModel.onNotesChanged(newNotes)
        },
        onDateChanged = { newDate: Long ->
            transactionViewModel.onDateChanged(newDate)
        },
        onSubmitClick = { onSuccess: () -> Unit ->
            val isEditing: Boolean = transactionId != null
            val successMessage: String = if (isEditing) "交易更新成功！" else "交易新增成功！"

            val onSubmitSuccess: () -> Unit = {

                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = successMessage,
                        duration = SnackbarDuration.Indefinite
                    )
                }

                scope.launch {
                    kotlinx.coroutines.delay(1500)
                    snackbarHostState.currentSnackbarData?.dismiss()
                    kotlinx.coroutines.delay(500)
                    onSuccess()
                }
            }

            transactionViewModel.onSubmitClick(onSubmitSuccess)
        },
        onNavigateBack = onNavigateBack,
        onCalculator = onCalculator,
        modifier = modifier
    )
}
