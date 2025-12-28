package com.example.my_money.ui.transaction

import com.example.my_money.data.models.Account
import com.example.my_money.data.models.Category
import com.example.my_money.data.models.PaymentMethod
import com.example.my_money.data.models.TransactionStatus
import com.example.my_money.data.models.TransactionType

data class TransactionUiState(

    val amount: String = "",

    val type: TransactionType = TransactionType.Expense,

    val selectedCategory: Category? = null,

    val accountId: String = "",

    val selectedAccount: Account? = null,

    val paymentMethod: PaymentMethod = PaymentMethod.Cash,

    val status: TransactionStatus = TransactionStatus.Cleared,

    val notes: String = "",

    val selectedDate: Long = System.currentTimeMillis(),

    val categories: List<Category> = emptyList(),

    val accounts: List<Account> = emptyList(),

    val availableAccounts: List<Account> = emptyList(),

    val availablePaymentMethods: List<PaymentMethod> = PaymentMethod.values(),

    val editingTransactionId: String? = null,

    val isLoading: Boolean = false,

    val isSaving: Boolean = false,

    val error: String? = null,

    val successMessage: String? = null,

    val amountError: String? = null,

    val categoryError: String? = null,

    val paymentMethodError: String? = null,

    val accountError: String? = null
) {
    companion object {

        fun getAvailableStatusesByPaymentMethod(paymentMethod: PaymentMethod): List<TransactionStatus> {
            return when (paymentMethod) {

                PaymentMethod.Cash -> listOf(TransactionStatus.Cleared)

                PaymentMethod.CreditCard -> listOf(
                    TransactionStatus.Pending,
                    TransactionStatus.Cleared,
                    TransactionStatus.Overdue,
                    TransactionStatus.Cancelled
                )

                PaymentMethod.DigitalWallet -> listOf(
                    TransactionStatus.Pending,
                    TransactionStatus.Cleared,
                    TransactionStatus.Cancelled
                )

                PaymentMethod.BankTransfer -> listOf(
                    TransactionStatus.Pending,
                    TransactionStatus.Cleared,
                    TransactionStatus.Cancelled
                )

                PaymentMethod.Other -> listOf(
                    TransactionStatus.Pending,
                    TransactionStatus.Cleared,
                    TransactionStatus.Overdue,
                    TransactionStatus.Cancelled
                )
            }
        }
    }
}
