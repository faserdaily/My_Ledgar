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

@Composable
fun HomeRoute(
    onNavigateToDetails: () -> Unit,
    onNavigateToAccount: () -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    onNavigateToEditTransaction: (String) -> Unit,
    onNavigateToChart: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {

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

    LaunchedEffect(Unit) {
        homeViewModel.refreshTransactions()
    }

    LaunchedEffect(homeViewModel.errorMessage) {
        val error: String? = homeViewModel.errorMessage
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
