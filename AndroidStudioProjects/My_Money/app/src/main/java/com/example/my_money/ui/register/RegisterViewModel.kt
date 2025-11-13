package com.example.my_money.ui.register

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.my_money.Logger
import com.example.my_money.data.models.User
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

    var uiState by mutableStateOf(RegisterUiState())
        private set

    // Compose 不會自動追蹤一般屬性，需要手動通知
    private fun updateState(update: RegisterUiState.() -> RegisterUiState) {
        uiState = uiState.update()
    }

    fun onAccountChanged(newValue: String) {
        updateState { copy(account = newValue, errorMessage = null) }
    }

    fun onPasswordChanged(newValue: String) {
        updateState { copy(password = newValue, errorMessage = null) }
    }

    fun onConfirmPasswordChanged(newValue: String) {
        updateState { copy(confirmPassword = newValue, errorMessage = null) }
    }

    fun onRegisterClick() {
        val account: String = uiState.account.trim()  // String：處理後的帳號（去除前後空白）
        val password: String = uiState.password  // String：密碼
        val confirmPassword: String = uiState.confirmPassword  // String：確認密碼

        if (account.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            updateState { copy(errorMessage = "請完整輸入帳號與密碼") }
            return
        }

        if (password != confirmPassword) {
            updateState { copy(errorMessage = "兩次輸入的密碼不一致") }
            return
        }

        updateState { copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val user: User = userRepository.registerUser(account, password)  // User：註冊成功的使用者物件
                Logger.log("使用者註冊成功 [帳號: $account, ID: ${user.id}]", tag = "RegisterViewModel")
                updateState { copy(isLoading = false, registrationSuccess = true) }
            } catch (e: IllegalStateException) {
                // 帳號已存在的業務邏輯異常
                Logger.log("註冊失敗：帳號已存在 [帳號: $account]", tag = "RegisterViewModel")
                updateState {
                    copy(
                        isLoading = false,
                        errorMessage = e.message ?: "此帳號已被使用",
                        registrationSuccess = false
                    )
                }
            } catch (e: Exception) {
                Logger.log("註冊發生異常 [帳號: $account]: ${e.message}", tag = "RegisterViewModel")
                updateState {
                    copy(
                        isLoading = false,
                        errorMessage = e.message ?: "註冊失敗，請稍後再試",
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

