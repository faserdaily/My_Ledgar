package com.example.my_money.ui.login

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
// ViewModel (LoginViewModel)
// ============================================================================
// 管理登入畫面的狀態和邏輯
// ============================================================================
class LoginViewModel(
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    // 處理帳號輸入變化
    fun onAccountChanged(newValue: String) {
        uiState = uiState.copy(
            account = newValue,
            loginError = null
        )
    }

    // 處理密碼輸入變化
    fun onPasswordChanged(newValue: String) {
        uiState = uiState.copy(
            password = newValue,
            loginError = null
        )
    }

    // 執行登入
    fun onLoginClick(onLoginSuccess: (String) -> Unit) {
        // 驗證輸入
        if (uiState.account.isBlank()) {
            uiState = uiState.copy(loginError = "請輸入帳號")
            return
        }
        
        if (uiState.password.isBlank()) {
            uiState = uiState.copy(loginError = "請輸入密碼")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoggingIn = true, loginError = null)

            try {
                val user: User? = userRepository.loginUser(uiState.account, uiState.password)

                if (user != null) {
                    Logger.log("登入成功 [帳號: ${uiState.account}]", tag = "LoginViewModel")
                    uiState = uiState.copy(isLoggingIn = false)
                    onLoginSuccess(user.account)
                } else {
                    Logger.log("登入失敗 [帳號: ${uiState.account}]", tag = "LoginViewModel")
                    uiState = uiState.copy(
                        isLoggingIn = false,
                        loginError = "帳號或密碼錯誤"
                    )
                }
            } catch (e: Exception) {
                Logger.log("登入發生異常 [帳號: ${uiState.account}]: ${e.message}", tag = "LoginViewModel")
                uiState = uiState.copy(
                    isLoggingIn = false,
                    loginError = "登入時發生錯誤，請稍後再試"
                )
            }
        }
    }

    // 重置重設密碼相關狀態
    private fun resetForgotPasswordState() {
        uiState = uiState.copy(
            forgotPasswordAccount = "",
            forgotPasswordError = null,
            forgotPasswordSuccessMessage = null,
            isResettingPassword = false
        )
    }

    // 顯示重設密碼對話框
    fun showForgotPasswordDialog() {
        resetForgotPasswordState()
        uiState = uiState.copy(showForgotPasswordDialog = true)
    }

    // 關閉重設密碼對話框
    fun dismissForgotPasswordDialog() {
        resetForgotPasswordState()
        uiState = uiState.copy(showForgotPasswordDialog = false)
    }

    // 更新重設密碼對話框中的帳號輸入
    fun onForgotPasswordAccountChanged(account: String) {
        uiState = uiState.copy(
            forgotPasswordAccount = account,
            forgotPasswordError = null
        )
    }

    // 執行密碼重設（將密碼設為 "1111"）
    fun onResetPasswordClick() {
        if (uiState.forgotPasswordAccount.isBlank()) {
            uiState = uiState.copy(forgotPasswordError = "請輸入帳號")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isResettingPassword = true, forgotPasswordError = null)

            try {
                val success: Boolean = userRepository.resetPassword(uiState.forgotPasswordAccount)

                if (success) {
                    Logger.log("密碼重設成功 [帳號: ${uiState.forgotPasswordAccount}]", tag = "LoginViewModel")
                    uiState = uiState.copy(
                        forgotPasswordSuccessMessage = "密碼已設為 1111 ，請儘快去帳號管理頁面修改",
                        forgotPasswordError = null,
                        isResettingPassword = false
                    )
                } else {
                    Logger.log("密碼重設失敗：帳號不存在 [帳號: ${uiState.forgotPasswordAccount}]", tag = "LoginViewModel")
                    uiState = uiState.copy(
                        forgotPasswordError = "此帳號不存在",
                        forgotPasswordSuccessMessage = null,
                        isResettingPassword = false
                    )
                }
            } catch (e: Exception) {
                Logger.log("密碼重設發生異常 [帳號: ${uiState.forgotPasswordAccount}]: ${e.message}", tag = "LoginViewModel")
                uiState = uiState.copy(
                    forgotPasswordError = "重設密碼時發生錯誤，請稍後再試",
                    forgotPasswordSuccessMessage = null,
                    isResettingPassword = false
                )
            }
        }
    }

    // 顯示刪除所有使用者對話框
    fun showDeleteAllUsersDialog() {
        uiState = uiState.copy(showDeleteAllUsersDialog = true)
    }

    // 關閉刪除所有使用者對話框
    fun dismissDeleteAllUsersDialog() {
        uiState = uiState.copy(showDeleteAllUsersDialog = false)
    }

    // 執行刪除所有使用者
    fun onDeleteAllUsersClick(onDeleteSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(isDeletingAllUsers = true)

            try {
                val deleteCount: Int = userRepository.deleteAllUsers()

                if (deleteCount > 0) {
                    Logger.log("成功刪除 $deleteCount 個使用者", tag = "LoginViewModel")
                    uiState = uiState.copy(
                        isDeletingAllUsers = false,
                        showDeleteAllUsersDialog = false
                    )
                    onDeleteSuccess(deleteCount)
                } else {
                    Logger.log("沒有使用者被刪除", tag = "LoginViewModel")
                    uiState = uiState.copy(
                        isDeletingAllUsers = false,
                        showDeleteAllUsersDialog = false
                    )
                    onDeleteSuccess(0)
                }
            } catch (e: Exception) {
                Logger.log("刪除所有使用者發生異常: ${e.message}", tag = "LoginViewModel")
                uiState = uiState.copy(
                    isDeletingAllUsers = false,
                    showDeleteAllUsersDialog = false
                )
            }
        }
    }
}

