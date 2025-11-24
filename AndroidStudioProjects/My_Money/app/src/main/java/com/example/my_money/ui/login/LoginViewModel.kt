package com.example.my_money.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.my_money.data.UserSession
import com.example.my_money.data.models.GoogleSignInResult
import com.example.my_money.data.models.User
import com.example.my_money.data.repositories.GoogleAuthRepository
import com.example.my_money.data.repositories.UserRepository
import kotlinx.coroutines.launch

// ============================================================================
// ViewModel (LoginViewModel)
// ============================================================================
// 管理登入畫面的狀態和邏輯
// ============================================================================
class LoginViewModel(
    private val userRepository: UserRepository = UserRepository(),
    private val googleAuthRepository: GoogleAuthRepository = GoogleAuthRepository()
) : ViewModel() {

    init {
    }

    var uiState by mutableStateOf(LoginUiState())
        private set

    // 處理帳號輸入變化
    fun onAccountChanged(newValue: String) {
        val oldState: LoginUiState = uiState
        uiState = uiState.copy(
            account = newValue,
            loginError = null
        )
    }

    // 處理密碼輸入變化
    fun onPasswordChanged(newValue: String) {
        val oldState: LoginUiState = uiState
        uiState = uiState.copy(
            password = newValue,
            loginError = null
        )
    }

    // 執行登入
    fun onLoginClick(onLoginSuccess: (String) -> Unit) {
        android.util.Log.d("LoginViewModel", "onLoginClick 被調用")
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
            android.util.Log.d("LoginViewModel", "開始登入 - account: ${uiState.account}")
            uiState = uiState.copy(isLoggingIn = true, loginError = null)

            try {
                val user: User? = userRepository.loginUser(uiState.account, uiState.password)
                android.util.Log.d("LoginViewModel", "登入查詢結果 - user: $user")
    
                if (user != null) {
                    // 設置當前用戶會話
                    android.util.Log.d("LoginViewModel", "user.id: ${user.id}, user.account: ${user.account}")
                    UserSession.setCurrentUser(user.id ?: "", user.account)
                    android.util.Log.d("LoginViewModel", "登入成功 - userId: ${user.id}, account: ${user.account}")
                    uiState = uiState.copy(isLoggingIn = false)
                    onLoginSuccess(user.account)
                } else {
                    uiState = uiState.copy(
                        isLoggingIn = false,
                        loginError = "帳號或密碼錯誤"
                    )
                }
            } catch (e: Exception) {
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
                    uiState = uiState.copy(
                        forgotPasswordSuccessMessage = "密碼已設為 1111 ，請儘快去帳號管理頁面修改",
                        forgotPasswordError = null,
                        isResettingPassword = false
                    )
                } else {
                    uiState = uiState.copy(
                        forgotPasswordError = "此帳號不存在",
                        forgotPasswordSuccessMessage = null,
                        isResettingPassword = false
                    )
                }
            } catch (e: Exception) {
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
                val deleteCount: Int = userRepository.hardDeleteAllUsers()

                if (deleteCount > 0) {
                    // 清除當前用戶會話
                    UserSession.clearCurrentUser()
                    uiState = uiState.copy(
                        isDeletingAllUsers = false,
                        showDeleteAllUsersDialog = false
                    )
                    onDeleteSuccess(deleteCount)
                } else {
                    uiState = uiState.copy(
                        isDeletingAllUsers = false,
                        showDeleteAllUsersDialog = false
                    )
                    onDeleteSuccess(0)
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isDeletingAllUsers = false,
                    showDeleteAllUsersDialog = false
                )
            }
        }
    }

    // 執行登出
    fun onSignOut() {
        // 清除當前用戶會話
        UserSession.clearCurrentUser()
    }

    // ========================================================================
    // Google Sign-In 邏輯
    // ========================================================================
    // 執行 Google Sign-In
    // 參數：idToken - Google Sign-In 返回的 ID Token
    // 原理：
    // 1. 調用 GoogleAuthRepository 進行 Firebase 認證
    // 2. 根據結果設置 UI 狀態和會話
    // 3. 調用回調函數通知上層
    // ========================================================================
    fun onGoogleSignInClick(idToken: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoggingIn = true, loginError = null)

            try {
                val result = googleAuthRepository.signInWithGoogle(idToken)
                
                when (result) {
                    is GoogleSignInResult.Success -> {
                        // 設置當前用戶會話
                        UserSession.setCurrentUser(result.userId, result.email)
                        uiState = uiState.copy(isLoggingIn = false)
                        onSuccess(result.displayName)
                    }
                    is GoogleSignInResult.Error -> {
                        uiState = uiState.copy(
                            isLoggingIn = false,
                            loginError = result.message
                        )
                        onError(result.message)
                    }
                    else -> {
                        uiState = uiState.copy(isLoggingIn = false)
                    }
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoggingIn = false,
                    loginError = "Google 登入時發生錯誤"
                )
                onError("Google 登入時發生錯誤")
            }
        }
    }
}

