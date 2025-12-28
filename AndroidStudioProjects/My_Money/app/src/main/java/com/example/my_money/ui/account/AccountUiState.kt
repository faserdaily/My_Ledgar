package com.example.my_money.ui.account

import com.example.my_money.data.models.Account
import com.example.my_money.data.models.AccountType

data class AccountUiState(

    val accounts: List<Account> = emptyList(),

    val accountName: String = "",
    val accountType: AccountType = AccountType.Cash,
    val balance: String = "0.0",
    val currency: String = "TWD",
    val creditLimit: String = "",
    val notes: String = "",

    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,

    val error: String? = null,
    val successMessage: String? = null,

    val accountNameError: String? = null,
    val balanceError: String? = null,
    val creditLimitError: String? = null,

    val editingAccountId: String? = null,
    val showDeleteConfirmDialog: Boolean = false,
    val accountToDelete: String? = null
)
