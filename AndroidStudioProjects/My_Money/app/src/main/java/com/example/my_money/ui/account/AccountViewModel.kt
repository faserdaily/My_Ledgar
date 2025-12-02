package com.example.my_money.ui.account

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.my_money.data.UserSession
import com.example.my_money.data.models.Account
import com.example.my_money.data.models.AccountType
import com.example.my_money.data.repositories.AccountRepository
import kotlinx.coroutines.launch

// ============================================================================
// AccountViewModel
// ============================================================================
// 帳戶管理頁面的業務邏輯和狀態管理
// 設計原理：
// 1. 管理帳戶列表和表單狀態
// 2. 與 AccountRepository 交互進行資料操作
// 3. 提供表單提交、驗證、刪除等邏輯
// ============================================================================
class AccountViewModel : ViewModel() {
    private val accountRepository: AccountRepository = AccountRepository()
    
    // 私有內部狀態
    private var _uiState: AccountUiState by mutableStateOf(AccountUiState())
    
    // 公開暴露給外部使用
    val uiState: AccountUiState
        get() = _uiState
    
    init {
        loadAccounts()
    }
    
    // 載入當前使用者的所有帳戶
    private fun loadAccounts(): Unit {
        val userId: String = UserSession.currentUserId
        if (userId.isEmpty()) return
        
        updateUiState { currentState: AccountUiState ->
            currentState.copy(isLoading = true, error = null)
        }
        
        viewModelScope.launch {
            try {
                val accounts: List<Account> = accountRepository.getAccountsByUserId(userId)
                updateUiState { currentState: AccountUiState ->
                    currentState.copy(
                        accounts = accounts,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                updateUiState { currentState: AccountUiState ->
                    currentState.copy(
                        isLoading = false,
                        error = "無法載入帳戶資料，請檢查網絡連接後重試"
                    )
                }
            }
        }
    }
    
    // 更新帳戶名稱
    fun onAccountNameChanged(newName: String): Unit {
        updateUiState { currentState: AccountUiState ->
            currentState.copy(
                accountName = newName,
                accountNameError = null
            )
        }
    }
    
    // 更新帳戶類型
    fun onAccountTypeChanged(newType: AccountType): Unit {
        updateUiState { currentState: AccountUiState ->
            // 如果不是信用卡帳戶，清除信用額度
            val newCreditLimit: String = if (newType == AccountType.CreditCard) {
                currentState.creditLimit
            } else {
                ""
            }
            
            currentState.copy(
                accountType = newType,
                creditLimit = newCreditLimit
            )
        }
    }
    
    // 更新餘額
    fun onBalanceChanged(newBalance: String): Unit {
        updateUiState { currentState: AccountUiState ->
            currentState.copy(
                balance = newBalance,
                balanceError = null
            )
        }
    }
    
    // 更新貨幣代碼
    fun onCurrencyChanged(newCurrency: String): Unit {
        updateUiState { currentState: AccountUiState ->
            currentState.copy(currency = newCurrency)
        }
    }
    
    // 更新信用額度
    fun onCreditLimitChanged(newLimit: String): Unit {
        updateUiState { currentState: AccountUiState ->
            currentState.copy(
                creditLimit = newLimit,
                creditLimitError = null
            )
        }
    }
    
    // 更新備註
    fun onNotesChanged(newNotes: String): Unit {
        updateUiState { currentState: AccountUiState ->
            currentState.copy(notes = newNotes)
        }
    }
    
    // 開始編輯帳戶
    fun onEditAccount(account: Account): Unit {
        updateUiState { currentState: AccountUiState ->
            currentState.copy(
                editingAccountId = account.id,
                accountName = account.name,
                accountType = account.type,
                balance = account.balance.toString(),
                currency = account.currency,
                creditLimit = account.creditLimit?.toString() ?: "",
                notes = account.notes ?: "",
                error = null,
                successMessage = null
            )
        }
    }
    
    // 重置表單（新增模式）
    fun onResetForm(): Unit {
        updateUiState { currentState: AccountUiState ->
            currentState.copy(
                editingAccountId = null,
                accountName = "",
                accountType = AccountType.Cash,
                balance = "0.0",
                currency = "TWD",
                creditLimit = "",
                notes = "",
                accountNameError = null,
                balanceError = null,
                creditLimitError = null,
                error = null,
                successMessage = null
            )
        }
    }
    
    // 驗證表單
    private fun validateForm(): Boolean {
        var isValid: Boolean = true
        var accountNameError: String? = null
        var balanceError: String? = null
        var creditLimitError: String? = null
        
        // 驗證帳戶名稱
        if (_uiState.accountName.isBlank()) {
            accountNameError = "帳戶名稱不能為空"
            isValid = false
        }
        
        // 驗證餘額
        val balance: Double = _uiState.balance.toDoubleOrNull() ?: -1.0
        if (balance < 0) {
            balanceError = "餘額必須是有效的數字"
            isValid = false
        }
        
        // 驗證信用額度（如果有填寫）
        if (_uiState.creditLimit.isNotEmpty()) {
            val creditLimit: Double = _uiState.creditLimit.toDoubleOrNull() ?: -1.0
            if (creditLimit < 0) {
                creditLimitError = "信用額度必須是有效的數字"
                isValid = false
            }
        }
        
        updateUiState { currentState: AccountUiState ->
            currentState.copy(
                accountNameError = accountNameError,
                balanceError = balanceError,
                creditLimitError = creditLimitError
            )
        }
        
        return isValid
    }
    
    // 提交表單（新增或更新）
    fun onSubmitClick(onSuccess: () -> Unit): Unit {
        if (!validateForm()) {
            return
        }
        
        updateUiState { currentState: AccountUiState ->
            currentState.copy(
                isSaving = true,
                error = null,
                successMessage = null
            )
        }
        
        viewModelScope.launch {
            try {
                val userId: String = UserSession.currentUserId
                if (userId.isEmpty()) throw Exception("使用者未登入")
                val balance: Double = _uiState.balance.toDouble()
                val creditLimit: Double? = if (_uiState.creditLimit.isNotEmpty()) {
                    _uiState.creditLimit.toDouble()
                } else {
                    null
                }
                
                val result: String? = if (_uiState.editingAccountId != null) {
                    // 編輯模式：先載入舊帳戶以保留 createdAt
                    val oldAccount: Account? = accountRepository.getAccount(_uiState.editingAccountId!!)
                    if (oldAccount == null) {
                        throw Exception("找不到要編輯的帳戶")
                    }
                    
                    // 使用舊帳戶的 createdAt，保留創建時間
                    val account: Account = Account(
                        id = _uiState.editingAccountId,
                        userId = userId,
                        name = _uiState.accountName,
                        type = _uiState.accountType,
                        balance = balance,
                        currency = _uiState.currency,
                        creditLimit = creditLimit,
                        notes = _uiState.notes.ifEmpty { null },
                        createdAt = oldAccount.createdAt  // 保留原有的創建時間
                    )
                    
                    // 更新帳戶
                    val success: Boolean = accountRepository.updateAccount(account)
                    if (success) account.id else null
                } else {
                    // 新增模式：創建新帳戶（使用默認的 createdAt）
                    val account: Account = Account(
                        id = null,
                        userId = userId,
                        name = _uiState.accountName,
                        type = _uiState.accountType,
                        balance = balance,
                        currency = _uiState.currency,
                        creditLimit = creditLimit,
                        notes = _uiState.notes.ifEmpty { null }
                    )
                    accountRepository.addAccount(account)
                }
                
                if (result != null) {
                    updateUiState { currentState: AccountUiState ->
                        currentState.copy(
                            isSaving = false,
                            successMessage = if (uiState.editingAccountId != null) "帳戶更新成功！" else "帳戶新增成功！"
                        )
                    }
                    // 重新加載帳戶列表
                    loadAccounts()
                    // 重置表單
                    onResetForm()
                    onSuccess()
                } else {
                    updateUiState { currentState: AccountUiState ->
                        currentState.copy(
                            isSaving = false,
                            error = "無法儲存帳戶，請檢查網絡連接後重試"
                        )
                    }
                }
            } catch (e: Exception) {
                updateUiState { currentState: AccountUiState ->
                    currentState.copy(
                        isSaving = false,
                        error = "操作失敗，請檢查網絡連接後重試"
                    )
                }
            }
        }
    }
    
    // 顯示刪除確認對話框
    fun onShowDeleteConfirm(accountId: String): Unit {
        updateUiState { currentState: AccountUiState ->
            currentState.copy(
                showDeleteConfirmDialog = true,
                accountToDelete = accountId
            )
        }
    }
    
    // 隱藏刪除確認對話框
    fun onHideDeleteConfirm(): Unit {
        updateUiState { currentState: AccountUiState ->
            currentState.copy(
                showDeleteConfirmDialog = false,
                accountToDelete = null
            )
        }
    }
    
    // 確認刪除帳戶
    fun onConfirmDelete(): Unit {
        val accountId: String = _uiState.accountToDelete ?: return
        
        updateUiState { currentState: AccountUiState ->
            currentState.copy(isDeleting = true)
        }
        
        viewModelScope.launch {
            try {
                val success: Boolean = accountRepository.deleteAccount(accountId)
                
                if (success) {
                    updateUiState { currentState: AccountUiState ->
                        currentState.copy(
                            isDeleting = false,
                            successMessage = "帳戶刪除成功！",
                            showDeleteConfirmDialog = false,
                            accountToDelete = null
                        )
                    }
                    // 重新加載帳戶列表
                    loadAccounts()
                } else {
                    updateUiState { currentState: AccountUiState ->
                        currentState.copy(
                            isDeleting = false,
                            error = "無法刪除帳戶，請檢查網絡連接後重試",
                            showDeleteConfirmDialog = false,
                            accountToDelete = null
                        )
                    }
                }
            } catch (e: Exception) {
                updateUiState { currentState: AccountUiState ->
                    currentState.copy(
                        isDeleting = false,
                        error = "無法刪除帳戶，請檢查網絡連接後重試",
                        showDeleteConfirmDialog = false,
                        accountToDelete = null
                    )
                }
            }
        }
    }
    
    /**
     * 清除錯誤訊息
     * 
     * 功能：清除 UI 狀態中的錯誤訊息
     */
    fun clearError(): Unit {
        updateUiState { currentState: AccountUiState ->
            currentState.copy(error = null)
        }
    }
    
    // 更新 UI 狀態的通用方法
    private fun updateUiState(update: (AccountUiState) -> AccountUiState): Unit {
        val currentState: AccountUiState = _uiState
        _uiState = update(currentState)
    }
}
