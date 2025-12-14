package com.example.my_money.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.my_money.Logger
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

    // 私有內部狀態
    private var _uiState by mutableStateOf(LoginUiState())
    
    // 公開暴露給外部使用
    val uiState: LoginUiState
        get() = _uiState

    // 處理帳號輸入變化
    fun onAccountChanged(newValue: String) {
        val oldState: LoginUiState = _uiState
        _uiState = _uiState.copy(
            account = newValue,
            loginError = null
        )
        if (oldState.account != newValue) {
            // 做一些 side effect
            Logger.log("oldState 與 newValue 不相同", tag = "LoginViewModel")
        }
    }

    // 處理密碼輸入變化
    fun onPasswordChanged(newValue: String) {
        //val oldState: LoginUiState = _uiState
        _uiState = _uiState.copy(
            password = newValue,
            loginError = null
        )
    }

    // 切換密碼顯示/隱藏
    fun togglePasswordVisibility() {
        _uiState = _uiState.copy(
            isPasswordVisible = !_uiState.isPasswordVisible
        )
    }

    // 執行登入
    fun onLoginClick(onLoginSuccess: (String) -> Unit) {
        android.util.Log.d("LoginViewModel", "onLoginClick 被調用")
        // 驗證輸入
        if (_uiState.account.isBlank()) {
            _uiState = _uiState.copy(loginError = "請輸入帳號")
            return
        }
        
        if (_uiState.password.isBlank()) {
            _uiState = _uiState.copy(loginError = "請輸入密碼")
            return
        }

        viewModelScope.launch {
            android.util.Log.d("LoginViewModel", "開始登入 - account: ${_uiState.account}")
            _uiState = _uiState.copy(isLoggingIn = true, loginError = null)

            try {
                val user: User? = userRepository.loginUser(_uiState.account, _uiState.password)
                android.util.Log.d("LoginViewModel", "登入查詢結果 - user: $user")
    
                if (user != null) {
                    // 設置當前用戶會話
                    android.util.Log.d("LoginViewModel", "user.id: ${user.id}, user.account: ${user.account}")
                    UserSession.setCurrentUser(user.id ?: "", user.account)
                    android.util.Log.d("LoginViewModel", "登入成功 - userId: ${user.id}, account: ${user.account}")
                    _uiState = _uiState.copy(isLoggingIn = false)
                    onLoginSuccess(user.account)
                } else {
                    _uiState = _uiState.copy(
                        isLoggingIn = false,
                        loginError = "帳號或密碼錯誤"
                    )
                }
            } catch (e: Exception) {
                _uiState = _uiState.copy(
                    isLoggingIn = false,
                    loginError = "登入失敗，請檢查網絡連接後重試"
                )
            }
        }
    }

    // 重置重設密碼相關狀態
    private fun resetForgotPasswordState() {
        _uiState = _uiState.copy(
            forgotPasswordAccount = "",
            forgotPasswordError = null,
            forgotPasswordSuccessMessage = null,
            isResettingPassword = false
        )
    }

    // 顯示重設密碼對話框
    fun showForgotPasswordDialog() {
        resetForgotPasswordState()
        _uiState = _uiState.copy(showForgotPasswordDialog = true)
    }

    // 關閉重設密碼對話框
    fun dismissForgotPasswordDialog() {
        resetForgotPasswordState()
        _uiState = _uiState.copy(showForgotPasswordDialog = false)
    }

    // 更新重設密碼對話框中的帳號輸入
    fun onForgotPasswordAccountChanged(account: String) {
        _uiState = _uiState.copy(
            forgotPasswordAccount = account,
            forgotPasswordError = null
        )
    }

    // 執行密碼重設（將密碼設為 "1111"）
    fun onResetPasswordClick() {
        if (_uiState.forgotPasswordAccount.isBlank()) {
            _uiState = _uiState.copy(forgotPasswordError = "帳號不能為空，請輸入帳號")
            return
        }

        viewModelScope.launch {
            _uiState = _uiState.copy(isResettingPassword = true, forgotPasswordError = null)

            try {
                val success: Boolean = userRepository.resetPassword(_uiState.forgotPasswordAccount)

                if (success) {
                    _uiState = _uiState.copy(
                        forgotPasswordSuccessMessage = "密碼已設為 1111 ，請儘快去帳號管理頁面修改",
                        forgotPasswordError = null,
                        isResettingPassword = false
                    )
                } else {
                    _uiState = _uiState.copy(
                        forgotPasswordError = "此帳號不存在",
                        forgotPasswordSuccessMessage = null,
                        isResettingPassword = false
                    )
                }
            } catch (e: Exception) {
                _uiState = _uiState.copy(
                    forgotPasswordError = "重設密碼失敗，請檢查網絡連接後重試",
                    forgotPasswordSuccessMessage = null,
                    isResettingPassword = false
                )
            }
        }
    }

    // 顯示刪除所有使用者對話框
    fun showDeleteAllUsersDialog() {
        _uiState = _uiState.copy(showDeleteAllUsersDialog = true)
    }

    // 關閉刪除所有使用者對話框
    fun dismissDeleteAllUsersDialog() {
        _uiState = _uiState.copy(showDeleteAllUsersDialog = false)
    }

    // 執行刪除所有使用者
    fun onDeleteAllUsersClick(onDeleteSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            _uiState = _uiState.copy(isDeletingAllUsers = true)

            try {
                val deleteCount: Int = userRepository.hardDeleteAllUsers()

                if (deleteCount > 0) {
                    // 清除當前用戶會話
                    UserSession.clearCurrentUser()
                    _uiState = _uiState.copy(
                        isDeletingAllUsers = false,
                        showDeleteAllUsersDialog = false
                    )
                    onDeleteSuccess(deleteCount)
                } else {
                    _uiState = _uiState.copy(
                        isDeletingAllUsers = false,
                        showDeleteAllUsersDialog = false
                    )
                    onDeleteSuccess(0)
                }
            } catch (e: Exception) {
                _uiState = _uiState.copy(
                    isDeletingAllUsers = false,
                    showDeleteAllUsersDialog = false
                )
            }
        }
    }

    // ========================================================================
    // 軟刪除功能
    // ========================================================================
    
    // 重置軟刪除相關狀態
    private fun resetSoftDeleteState() {
        _uiState = _uiState.copy(
            softDeleteAccount = "",
            softDeleteError = null,
            softDeleteSuccessMessage = null,
            isSoftDeleting = false,
            isRestoring = false
        )
    }

    // 顯示軟刪除對話框
    fun showSoftDeleteDialog() {
        resetSoftDeleteState()
        _uiState = _uiState.copy(showSoftDeleteDialog = true)
    }

    // 關閉軟刪除對話框
    fun dismissSoftDeleteDialog() {
        resetSoftDeleteState()
        _uiState = _uiState.copy(showSoftDeleteDialog = false)
    }

    // 更新軟刪除對話框中的帳號輸入
    fun onSoftDeleteAccountChanged(account: String) {
        _uiState = _uiState.copy(
            softDeleteAccount = account,
            softDeleteError = null
        )
    }

    // 執行軟刪除（將帳號名稱改為 "del_" + 原帳號）
    fun onSoftDeleteClick() {
        if (_uiState.softDeleteAccount.isBlank()) {
            _uiState = _uiState.copy(softDeleteError = "帳號不能為空，請輸入帳號")
            return
        }

        viewModelScope.launch {
            _uiState = _uiState.copy(isSoftDeleting = true, softDeleteError = null)

            try {
                // 使用 UserRepository 的軟刪除方法
                val success: Boolean = userRepository.softDeleteUser(_uiState.softDeleteAccount)

                if (success) {
                    _uiState = _uiState.copy(
                        softDeleteSuccessMessage = "帳號已軟刪除，可透過復原功能恢復",
                        softDeleteError = null,
                        isSoftDeleting = false
                    )
                } else {
                    // 檢查是否已被軟刪除或不存在
                    val deletedAccount: String = "del_${_uiState.softDeleteAccount}"
                    val deletedUser: User? = userRepository.loginUser(deletedAccount, "dummy")
                    
                    if (deletedUser != null) {
                        _uiState = _uiState.copy(
                            softDeleteError = "此帳號已被軟刪除",
                            softDeleteSuccessMessage = null,
                            isSoftDeleting = false
                        )
                    } else {
                        _uiState = _uiState.copy(
                            softDeleteError = "此帳號不存在",
                            softDeleteSuccessMessage = null,
                            isSoftDeleting = false
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState = _uiState.copy(
                    softDeleteError = "軟刪除失敗：${e.message}",
                    softDeleteSuccessMessage = null,
                    isSoftDeleting = false
                )
            }
        }
    }

    // 執行復原帳號（移除 "del_" 前綴）
    fun onRestoreClick() {
        if (_uiState.softDeleteAccount.isBlank()) {
            _uiState = _uiState.copy(softDeleteError = "帳號不能為空，請輸入帳號")
            return
        }

        viewModelScope.launch {
            _uiState = _uiState.copy(isRestoring = true, softDeleteError = null)

            try {
                // restoreUser 方法會自動處理帶或不帶 "del_" 前綴的情況
                val success: Boolean = userRepository.restoreUser(_uiState.softDeleteAccount)

                if (success) {
                    _uiState = _uiState.copy(
                        softDeleteSuccessMessage = "帳號已復原成功",
                        softDeleteError = null,
                        isRestoring = false
                    )
                } else {
                    _uiState = _uiState.copy(
                        softDeleteError = "復原失敗，請確認帳號是否已被軟刪除",
                        softDeleteSuccessMessage = null,
                        isRestoring = false
                    )
                }
            } catch (e: Exception) {
                _uiState = _uiState.copy(
                    softDeleteError = "復原失敗：${e.message}",
                    softDeleteSuccessMessage = null,
                    isRestoring = false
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
            _uiState = _uiState.copy(isLoggingIn = true, loginError = null)

            try {
                val result = googleAuthRepository.signInWithGoogle(idToken)
                
                when (result) {
                    is GoogleSignInResult.Success -> {
                        // 設置當前用戶會話
                        UserSession.setCurrentUser(result.userId, result.email)
                        _uiState = _uiState.copy(isLoggingIn = false)
                        onSuccess(result.displayName)
                    }
                    is GoogleSignInResult.Error -> {
                        _uiState = _uiState.copy(
                            isLoggingIn = false,
                            loginError = result.message
                        )
                        onError(result.message)
                    }
                    else -> {
                        _uiState = _uiState.copy(isLoggingIn = false)
                    }
                }
            } catch (e: Exception) {
                _uiState = _uiState.copy(
                    isLoggingIn = false,
                    loginError = "Google 登入失敗，請檢查網絡連接後重試"
                )
                onError("Google 登入時發生錯誤")
            }
        }
    }
}

