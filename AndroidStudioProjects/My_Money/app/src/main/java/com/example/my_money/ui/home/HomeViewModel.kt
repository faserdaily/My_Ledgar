package com.example.my_money.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.my_money.data.models.Account
import com.example.my_money.data.models.Category
import com.example.my_money.data.models.Transaction
import com.example.my_money.data.models.TransactionStatus
import com.example.my_money.data.models.TransactionType
import com.example.my_money.data.repositories.AccountRepository
import com.example.my_money.data.repositories.DefaultCategories
import com.example.my_money.data.repositories.TransactionRepository
import com.example.my_money.utils.DateUtils
import kotlinx.coroutines.launch

class HomeViewModel(
    private val userId: String = "",
    private val userAccount: String = ""
) : ViewModel() {
    private val transactionRepository: TransactionRepository = TransactionRepository()
    private val accountRepository: AccountRepository = AccountRepository()

    private var allTransactions: List<Transaction> = emptyList()

    var transactions: List<Transaction> by mutableStateOf(emptyList())
        private set

    private val _filterAccountId = mutableStateOf<String?>(null)
    val filterAccountId: String?
        get() = _filterAccountId.value

    private val _filterCategoryId = mutableStateOf<String?>(null)
    val filterCategoryId: String?
        get() = _filterCategoryId.value

    private val _filterType = mutableStateOf<TransactionType?>(null)
    val filterType: TransactionType?
        get() = _filterType.value

    var accounts: List<Account> by mutableStateOf(emptyList())
        private set

    var categories: List<Category> by mutableStateOf(emptyList())
        private set

    private var categoryIdMapping: Map<String, String> = emptyMap()

    var isLoading: Boolean by mutableStateOf(false)
        private set

    var errorMessage: String? by mutableStateOf(null)
        private set

    init {
        loadTransactions()
        loadCategories()
        loadAccounts()
    }

    fun loadTransactions(): Unit {
        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            try {

                val userTransactions: List<Transaction> = if (userId.isNotEmpty()) {
                    transactionRepository.getTransactionsByUserId(userId)
                } else {
                    emptyList()
                }
                allTransactions = userTransactions

                applyFilter()
            } catch (e: Exception) {
                errorMessage = "無法載入交易列表，請檢查網絡連接後重試"
            } finally {
                isLoading = false
            }
        }
    }

    fun loadCategories(): Unit {

        val allCategories: List<Category> = DefaultCategories.getAllCategories()
        categories = allCategories
    }

    fun loadAccounts(): Unit {
        viewModelScope.launch {
            try {
                val userAccounts: List<Account> = if (userId.isNotEmpty()) {
                    accountRepository.getAccountsByUserId(userId)
                } else {
                    emptyList()
                }
                accounts = userAccounts
            } catch (e: Exception) {

            }
        }
    }

    fun getCategoryName(categoryId: String): String {

        var category: Category? = categories.find { it.id == categoryId }

        if (category == null) {
            val mappedId: String? = categoryIdMapping[categoryId]
            if (mappedId != null) {
                category = categories.find { it.id == mappedId }
            }
        }

        val result: String = if (category != null) {
            category.name
        } else {
            categoryId
        }
        return result
    }

    fun refreshTransactions(): Unit {
        loadTransactions()
    }

    fun deleteTransaction(transactionId: String): Unit {
        viewModelScope.launch {
            try {
                val accountRepository: AccountRepository = AccountRepository()

                val transaction: Transaction? = transactionRepository.getTransaction(transactionId)

                val success: Boolean = transactionRepository.deleteTransaction(transactionId)

                if (success) {

                    if (transaction != null &&
                        transaction.status == TransactionStatus.Cleared &&
                        transaction.accountId != null) {

                        val account: com.example.my_money.data.models.Account? = accountRepository.getAccount(transaction.accountId)

                        if (account != null) {

                            val accountCreatedAt: Long = DateUtils.convertDateToLong(account.createdAt)
                            val transactionDate: Long = DateUtils.convertDateToLong(transaction.date)

                            if (transactionDate >= accountCreatedAt) {

                                val balanceChange: Double = when (transaction.type) {
                                    TransactionType.Income -> -transaction.amount
                                    TransactionType.Expense -> transaction.amount
                                }
                                val newBalance: Double = account.balance + balanceChange
                                accountRepository.updateAccountBalance(transaction.accountId, newBalance)
                            }
                        }
                    }

                    loadTransactions()
                } else {
                    errorMessage = "無法刪除交易，請檢查網絡連接後重試"
                }
            } catch (e: Exception) {
                errorMessage = "無法刪除交易，請檢查網絡連接後重試"
            }
        }
    }

    fun clearError(): Unit {
        errorMessage = null
    }

    fun setFilterAccount(accountId: String?): Unit {
        _filterAccountId.value = accountId
        applyFilter()
    }

    fun setFilterCategory(categoryId: String?): Boolean {

        if (categoryId == null) {
            _filterCategoryId.value = null
            applyFilter()
            return true
        }

        val categoryExists: Boolean = checkCategoryExistsInTransactions(categoryId)

        if (!categoryExists) {

            val categoryName: String = categories.find { it.id == categoryId }?.name ?: "該分類"
            errorMessage = "「$categoryName」在當前交易列表中不存在，無法選取"
            return false
        }

        _filterCategoryId.value = categoryId
        applyFilter()
        return true
    }

    private fun checkCategoryExistsInTransactions(categoryId: String): Boolean {
        var filtered = allTransactions

        if (filterAccountId != null) {
            filtered = filtered.filter { it.accountId == filterAccountId }
        }

        if (filterType != null) {
            filtered = filtered.filter { it.type == filterType }
        }

        return filtered.any { it.categoryId == categoryId }
    }

    fun setFilterType(type: TransactionType?): Unit {
        _filterType.value = type

        if (type != null && filterCategoryId != null) {

            val category: Category? = categories.find { it.id == filterCategoryId }
            if (category == null || category.type != type) {
                _filterCategoryId.value = null
            }
        }
        applyFilter()
    }

    fun getAvailableCategories(): List<Category> {
        return if (filterType == null) {

            categories
        } else {

            categories.filter { it.type == filterType }
        }
    }

    fun getAccountName(accountId: String?): String {
        if (accountId == null) return "全部"
        val account: Account? = accounts.find { it.id == accountId }
        return account?.name ?: accountId
    }

    private fun applyFilter(): Unit {
        var filtered = allTransactions

        if (filterAccountId != null) {
            filtered = filtered.filter { it.accountId == filterAccountId }
        }

        if (filterCategoryId != null) {
            filtered = filtered.filter { it.categoryId == filterCategoryId }
        }

        if (filterType != null) {
            filtered = filtered.filter { it.type == filterType }
        }

        transactions = filtered
    }
}
