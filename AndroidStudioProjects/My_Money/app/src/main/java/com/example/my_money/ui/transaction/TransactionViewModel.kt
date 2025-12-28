package com.example.my_money.ui.transaction

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.my_money.data.models.Account
import com.example.my_money.data.models.Category
import com.example.my_money.data.models.PaymentMethod
import com.example.my_money.data.models.Transaction
import com.example.my_money.data.models.TransactionStatus
import com.example.my_money.data.models.TransactionType
import com.example.my_money.data.repositories.AccountRepository
import com.example.my_money.data.repositories.DefaultCategories
import com.example.my_money.data.repositories.TransactionRepository
import com.example.my_money.utils.DateUtils
import kotlinx.coroutines.launch

class TransactionViewModel(
    private val userId: String = "",
    private val userAccount: String = ""
) : ViewModel() {

    private val transactionRepository: TransactionRepository = TransactionRepository()

    private val accountRepository: AccountRepository = AccountRepository()

    private var _uiState: TransactionUiState by mutableStateOf(TransactionUiState())

    val uiState: TransactionUiState
        get() = _uiState

    init {
        android.util.Log.d("TransactionViewModel", "ViewModel 初始化 - userId: $userId, userAccount: $userAccount")
        loadCategories()
        loadAccounts()
    }

    fun loadTransaction(transactionId: String): Unit {
        viewModelScope.launch {
            try {
                updateUiState { currentState: TransactionUiState ->
                    currentState.copy(
                        isLoading = true,
                        error = null
                    )
                }

                val transaction: Transaction? = transactionRepository.getTransaction(transactionId)

                if (transaction != null) {

                    val allCategories: List<Category> = DefaultCategories.getAllCategories()
                    val userAccounts: List<Account> = accountRepository.getAccountsByUserId(userId)

                    val category: Category? = allCategories.find { it.id == transaction.categoryId }
                    val account: Account? = if (transaction.accountId != null) {
                        userAccounts.find { it.id == transaction.accountId }
                    } else {
                        null
                    }

                    val transactionDate: Long = DateUtils.convertDateToLong(transaction.date)

                    val (filteredAccounts: List<Account>, accountError: String?) =
                        filterAccountsByPaymentMethod(transaction.paymentMethod, userAccounts)

                    updateUiState { currentState: TransactionUiState ->
                        currentState.copy(
                            editingTransactionId = transactionId,
                            amount = String.format("%.2f", transaction.amount),
                            type = transaction.type,
                            selectedCategory = category,
                            accountId = transaction.accountId ?: "",
                            selectedAccount = account,
                            paymentMethod = transaction.paymentMethod,
                            status = transaction.status,
                            notes = transaction.notes ?: "",
                            selectedDate = transactionDate,
                            categories = allCategories.filter { it.type == transaction.type },
                            accounts = userAccounts,
                            availableAccounts = filteredAccounts,
                            accountError = accountError,
                            paymentMethodError = if (filteredAccounts.isNotEmpty()) null else accountError,
                            isLoading = false
                        )
                    }
                } else {
                    updateUiState { currentState: TransactionUiState ->
                        currentState.copy(
                            isLoading = false,
                            error = "找不到該交易，可能已被刪除"
                        )
                    }
                }
            } catch (e: Exception) {
                updateUiState { currentState: TransactionUiState ->
                    currentState.copy(
                        isLoading = false,
                        error = "無法載入交易資料，請檢查網絡連接後重試"
                    )
                }
            }
        }
    }

    private fun loadCategories(): Unit {
        val expenseCategories: List<Category> = DefaultCategories.EXPENSE_CATEGORIES

        updateUiState { currentState: TransactionUiState ->
            currentState.copy(categories = expenseCategories)
        }
    }

    private fun loadAccounts(): Unit {
        viewModelScope.launch {
            val userAccounts: List<Account> = accountRepository.getAccountsByUserId(userId)

            updateUiState { currentState: TransactionUiState ->

                currentState.copy(
                    accounts = userAccounts,
                    availableAccounts = userAccounts,
                    accountError = if (userAccounts.isEmpty()) "請先創建帳戶" else null,
                    paymentMethodError = null
                )
            }
        }
    }

    fun onAccountSelected(account: Account): Unit {
        updateUiState { currentState: TransactionUiState ->

            val availablePaymentMethods: List<com.example.my_money.data.models.PaymentMethod> =
                com.example.my_money.data.models.PaymentMethod.getPaymentMethodsByAccountType(account.type)

            val newPaymentMethod: com.example.my_money.data.models.PaymentMethod =
                if (availablePaymentMethods.contains(currentState.paymentMethod)) {
                    currentState.paymentMethod
                } else {
                    availablePaymentMethods.firstOrNull() ?: com.example.my_money.data.models.PaymentMethod.Cash
                }

            val (filteredAccounts: List<Account>, accountError: String?) =
                filterAccountsByPaymentMethod(newPaymentMethod, currentState.accounts)

            currentState.copy(
                selectedAccount = account,
                accountId = account.id ?: "",
                paymentMethod = newPaymentMethod,
                availablePaymentMethods = availablePaymentMethods,
                availableAccounts = filteredAccounts,
                accountError = accountError,
                paymentMethodError = if (filteredAccounts.isNotEmpty()) null else accountError
            )
        }
    }

    fun onAmountChanged(newAmount: String): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(
                amount = newAmount,
                amountError = null
            )
        }
    }

    fun onTypeChanged(newType: TransactionType): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(
                type = newType,
                selectedCategory = null
            )
        }
        loadCategoriesByType(newType)
    }

    private fun loadCategoriesByType(type: TransactionType): Unit {
        val filteredCategories: List<Category> = DefaultCategories.getCategoriesByType(type)

        updateUiState { currentState: TransactionUiState ->
            currentState.copy(categories = filteredCategories)
        }
    }

    fun onCategorySelected(category: Category): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(
                selectedCategory = category,
                categoryError = null
            )
        }
    }

    fun onPaymentMethodChanged(newMethod: PaymentMethod): Unit {
        updateUiState { currentState: TransactionUiState ->

            val (filteredAccounts: List<Account>, accountError: String?) =
                filterAccountsByPaymentMethod(newMethod, currentState.accounts)

            val newSelectedAccount: Account? = if (currentState.selectedAccount != null &&
                filteredAccounts.contains(currentState.selectedAccount)) {
                currentState.selectedAccount
            } else {
                null
            }

            currentState.copy(
                paymentMethod = newMethod,
                availableAccounts = filteredAccounts,
                selectedAccount = newSelectedAccount,
                accountId = newSelectedAccount?.id ?: "",
                accountError = accountError,
                paymentMethodError = if (filteredAccounts.isNotEmpty()) null else accountError
            )
        }
    }

    fun onStatusChanged(newStatus: TransactionStatus): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(status = newStatus)
        }
    }

    fun onNotesChanged(newNotes: String): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(notes = newNotes)
        }
    }

    fun onDateChanged(newDate: Long): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(selectedDate = newDate)
        }
    }

    private fun getAccountTypeName(paymentMethod: PaymentMethod): String {
        return when (paymentMethod) {
            PaymentMethod.Cash -> "現金"
            PaymentMethod.CreditCard -> "信用卡"
            PaymentMethod.DigitalWallet -> "電子支付"
            PaymentMethod.BankTransfer -> "銀行帳戶"
            PaymentMethod.Other -> ""
        }
    }

    private fun getAccountErrorMessage(paymentMethod: PaymentMethod): String? {
        val accountTypeName: String = getAccountTypeName(paymentMethod)
        return if (accountTypeName.isNotEmpty()) {
            "請先創建 $accountTypeName 帳戶"
        } else {
            null
        }
    }

    private fun validateForm(): Boolean {
        var isValid: Boolean = true
        var amountError: String? = null
        var categoryError: String? = null
        var paymentMethodError: String? = null

        val amount: Double = uiState.amount.toDoubleOrNull() ?: 0.0
        if (amount <= 0) {
            amountError = "金額必須大於 0"
            isValid = false
        }

        if (uiState.selectedCategory == null) {
            categoryError = "請選擇類別"
            isValid = false
        }

        if (uiState.availableAccounts.isEmpty()) {
            paymentMethodError = getAccountErrorMessage(uiState.paymentMethod)
            if (paymentMethodError != null) {
                isValid = false
            }
        }

        updateUiState { currentState: TransactionUiState ->
            currentState.copy(
                amountError = amountError,
                categoryError = categoryError,
                paymentMethodError = paymentMethodError
            )
        }

        return isValid
    }

    fun onSubmitClick(onSuccess: () -> Unit): Unit {

        if (!validateForm()) {
            return
        }

        updateUiState { currentState: TransactionUiState ->
            currentState.copy(
                isSaving = true,
                error = null
            )
        }

        viewModelScope.launch {
            try {
                val amount: Double = uiState.amount.toDouble()
                val isEditing: Boolean = uiState.editingTransactionId != null

                if (isEditing) {

                    android.util.Log.d("TransactionViewModel", "更新交易 - transactionId: ${uiState.editingTransactionId}")

                    val oldTransaction: Transaction? = transactionRepository.getTransaction(uiState.editingTransactionId!!)

                    val transaction: Transaction = Transaction(
                        id = uiState.editingTransactionId,
                        userId = userId,
                        userAccount = userAccount,
                        amount = amount,
                        type = uiState.type,
                        categoryId = uiState.selectedCategory?.id ?: "",
                        accountId = uiState.accountId.ifEmpty { null },
                        paymentMethod = uiState.paymentMethod,
                        status = uiState.status,
                        notes = uiState.notes.ifEmpty { null },
                        date = uiState.selectedDate
                    )

                    val result: Boolean = transactionRepository.updateTransaction(transaction)

                    if (result) {

                        if (oldTransaction != null &&
                            oldTransaction.status == TransactionStatus.Cleared &&
                            oldTransaction.accountId != null) {
                            val oldTransactionDate: Long = DateUtils.convertDateToLong(oldTransaction.date)
                            updateAccountBalance(
                                accountId = oldTransaction.accountId,
                                transactionType = oldTransaction.type,
                                amount = oldTransaction.amount,
                                transactionDate = oldTransactionDate,
                                isAdd = false
                            )
                        }

                        if (transaction.status == TransactionStatus.Cleared && transaction.accountId != null) {
                            val newTransactionDate: Long = DateUtils.convertDateToLong(transaction.date)
                            updateAccountBalance(
                                accountId = transaction.accountId,
                                transactionType = transaction.type,
                                amount = transaction.amount,
                                transactionDate = newTransactionDate,
                                isAdd = true
                            )
                        }

                        updateUiState { currentState: TransactionUiState ->
                            currentState.copy(
                                isSaving = false,
                                successMessage = "交易更新成功！"
                            )
                        }
                        onSuccess()
                    } else {
                        updateUiState { currentState: TransactionUiState ->
                            currentState.copy(
                                isSaving = false,
                                error = "無法更新交易，請檢查網絡連接後重試"
                            )
                        }
                    }
                } else {

                    android.util.Log.d("TransactionViewModel", "新增交易 - userId: $userId, userAccount: $userAccount")
                    val transaction: Transaction = Transaction(
                        userId = userId,
                        userAccount = userAccount,
                        amount = amount,
                        type = uiState.type,
                        categoryId = uiState.selectedCategory?.id ?: "",
                        accountId = uiState.accountId.ifEmpty { null },
                        paymentMethod = uiState.paymentMethod,
                        status = uiState.status,
                        notes = uiState.notes.ifEmpty { null },
                        date = uiState.selectedDate
                    )

                    val result: String? = transactionRepository.addTransaction(transaction)

                    if (result != null) {

                        if (transaction.status == TransactionStatus.Cleared && transaction.accountId != null) {
                            val transactionDate: Long = DateUtils.convertDateToLong(transaction.date)
                            updateAccountBalance(
                                accountId = transaction.accountId,
                                transactionType = transaction.type,
                                amount = transaction.amount,
                                transactionDate = transactionDate,
                                isAdd = true
                            )
                        }

                        updateUiState { currentState: TransactionUiState ->
                            currentState.copy(
                                isSaving = false,
                                successMessage = "交易新增成功！"
                            )
                        }
                        onSuccess()
                    } else {
                        updateUiState { currentState: TransactionUiState ->
                            currentState.copy(
                                isSaving = false,
                                error = "無法新增交易，請檢查網絡連接後重試"
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                updateUiState { currentState: TransactionUiState ->
                    currentState.copy(
                        isSaving = false,
                        error = "操作失敗，請檢查網絡連接後重試"
                    )
                }
            }
        }
    }

    fun clearError(): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(error = null)
        }
    }

    private fun filterAccountsByPaymentMethod(
        paymentMethod: PaymentMethod,
        accounts: List<Account>
    ): Pair<List<Account>, String?> {
        val accountTypes: List<com.example.my_money.data.models.AccountType> =
            com.example.my_money.data.models.PaymentMethod.getAccountTypesByPaymentMethod(paymentMethod)
        val filteredAccounts: List<Account> = accounts.filter { account: Account ->
            accountTypes.contains(account.type)
        }
        val accountError: String? = if (filteredAccounts.isEmpty()) {
            getAccountErrorMessage(paymentMethod)
        } else {
            null
        }
        return Pair(filteredAccounts, accountError)
    }

    private suspend fun updateAccountBalance(
        accountId: String?,
        transactionType: TransactionType,
        amount: Double,
        transactionDate: Long,
        isAdd: Boolean
    ) {
        if (accountId == null || accountId.isEmpty()) {
            return
        }

        val account: Account? = accountRepository.getAccount(accountId)
        if (account == null) {
            android.util.Log.w("TransactionViewModel", "帳戶不存在: $accountId")
            return
        }

        val accountCreatedAt: Long = DateUtils.convertDateToLong(account.createdAt)
        if (transactionDate < accountCreatedAt) {

            android.util.Log.d("TransactionViewModel", "交易日期 ($transactionDate) 早於帳戶創建時間 ($accountCreatedAt)，不影響餘額")
            return
        }

        val balanceChange: Double = when (transactionType) {
            TransactionType.Income -> if (isAdd) amount else -amount
            TransactionType.Expense -> if (isAdd) -amount else amount
        }

        val newBalance: Double = account.balance + balanceChange
        android.util.Log.d("TransactionViewModel", "更新帳戶餘額: ${account.name} ($accountId) - 舊餘額: ${account.balance}, 變化: $balanceChange, 新餘額: $newBalance")

        val success: Boolean = accountRepository.updateAccountBalance(accountId, newBalance)
        if (!success) {
            android.util.Log.e("TransactionViewModel", "更新帳戶餘額失敗: $accountId")
        }
    }

    private fun updateUiState(update: (TransactionUiState) -> TransactionUiState): Unit {
        _uiState = update(_uiState)
    }
}
