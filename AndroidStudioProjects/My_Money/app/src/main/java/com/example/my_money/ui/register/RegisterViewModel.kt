package com.example.my_money.ui.register

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.my_money.data.UserSession
import com.example.my_money.data.models.User
import com.example.my_money.data.models.PasswordType
import com.example.my_money.data.repositories.UserRepository
import kotlinx.coroutines.launch

// ============================================================================
// ViewModel (RegisterViewModel)
// ============================================================================
// 處理註冊流程的商業邏輯。
// 設計原理：
// 1. ViewModel 負責狀態管理與 Repository 互動
// 2. 所有耗時工作透過 viewModelScope.launch 執行，避免阻塞 UI thread
// 3. 註冊結果透過 RegisterUiState 傳回 UI 顯示訊息
// ============================================================================
// 主要方法：
//  - `onAccountChanged()` - 處理帳號輸入變化
//  - `onPasswordChanged()` - 處理密碼輸入變化
//  - `onConfirmPasswordChanged()` - 處理確認密碼輸入變化
//  - `onRegisterClick()` - 執行註冊流程（驗證並呼叫 Repository）
//  - `resetSuccessFlag()` - 重置註冊成功旗標
// ============================================================================
class RegisterViewModel(
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    // 私有內部狀態
    private var _uiState by mutableStateOf(RegisterUiState())
    
    // 公開暴露給外部使用
    val uiState: RegisterUiState
        get() = _uiState

    // Compose 不會自動追蹤一般屬性，需要手動通知
    private fun updateState(update: RegisterUiState.() -> RegisterUiState) {
        _uiState = _uiState.update()
    }

    fun onAccountChanged(newValue: String) {
        updateState { copy(account = newValue, error = null, accountError = null) }
    }

    fun onPasswordChanged(newValue: String) {
        updateState { copy(password = newValue, error = null, passwordError = null) }
    }

    fun onConfirmPasswordChanged(newValue: String) {
        updateState { copy(confirmPassword = newValue, error = null, confirmPasswordError = null) }
    }

    fun onPasswordTypeChanged(passwordType: PasswordType) {
        updateState { copy(passwordType = passwordType) }
    }

    fun onRegisterClick() {
        val account: String = uiState.account.trim()  // String：處理後的帳號（去除前後空白）
        val password: String = uiState.password  // String：密碼
        val confirmPassword: String = uiState.confirmPassword  // String：確認密碼

        // 驗證各個字段
        var hasError = false
        var accountErr: String? = null
        var passwordErr: String? = null
        var confirmPasswordErr: String? = null

        if (account.isEmpty()) {
            accountErr = "帳號不能為空"
            hasError = true
        }

        if (password.isEmpty()) {
            passwordErr = "密碼不能為空"
            hasError = true
        }

        if (confirmPassword.isEmpty()) {
            confirmPasswordErr = "確認密碼不能為空"
            hasError = true
        }

        if (password.isNotEmpty() && confirmPassword.isNotEmpty() && password != confirmPassword) {
            confirmPasswordErr = "兩次輸入的密碼不一致"
            hasError = true
        }

        if (hasError) {
            updateState {
                copy(
                    accountError = accountErr,
                    passwordError = passwordErr,
                    confirmPasswordError = confirmPasswordErr
                )
            }
            return
        }

        updateState { copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                val user: User = userRepository.registerUser(
                    account = account,
                    password = password,
                    passwordType = uiState.passwordType
                )  // User：註冊成功的使用者物件
                android.util.Log.d("RegisterViewModel", "註冊成功 - user.id: ${user.id}, user.account: ${user.account}")
                // 設置當前用戶會話（註冊後自動登入）
                UserSession.setCurrentUser(user.id ?: "", user.account)
                android.util.Log.d("RegisterViewModel", "UserSession 已設置 - currentUserId: ${com.example.my_money.data.UserSession.currentUserId}")
                updateState { copy(isLoading = false, registrationSuccess = true) }
            } catch (e: IllegalStateException) {
                // 帳號已存在的業務邏輯異常
                updateState {
                    copy(
                        isLoading = false,
                        error = e.message ?: "此帳號已被使用",
                        registrationSuccess = false
                    )
                }
            } catch (e: Exception) {
                updateState {
                    copy(
                        isLoading = false,
                        error = e.message ?: "註冊失敗，請稍後再試",
                        registrationSuccess = false
                    )
                }
            }
        }
    }

    fun resetSuccessFlag() {
        updateState { copy(registrationSuccess = false) }
    }
}

