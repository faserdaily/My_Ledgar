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

class LoginViewModel(
    private val userRepository: UserRepository = UserRepository(),
    private val googleAuthRepository: GoogleAuthRepository = GoogleAuthRepository()
) : ViewModel() {

    init {
    }

    private var _uiState by mutableStateOf(LoginUiState())

    val uiState: LoginUiState
        get() = _uiState

    fun onAccountChanged(newValue: String) {
        val oldState: LoginUiState = _uiState
        _uiState = _uiState.copy(
            account = newValue,
            loginError = null
        )
        if (oldState.account != newValue) {

            Logger.log("oldState 與 newValue 不相同", tag = "LoginViewModel")
        }
    }

    fun onPasswordChanged(newValue: String) {

        _uiState = _uiState.copy(
            password = newValue,
            loginError = null
        )
    }

    fun togglePasswordVisibility() {
        _uiState = _uiState.copy(
            isPasswordVisible = !_uiState.isPasswordVisible
        )
    }

    fun onLoginClick(onLoginSuccess: (String) -> Unit) {
        android.util.Log.d("LoginViewModel", "onLoginClick 被調用")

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

    private fun resetForgotPasswordState() {
        _uiState = _uiState.copy(
            forgotPasswordAccount = "",
            forgotPasswordError = null,
            forgotPasswordSuccessMessage = null,
            isResettingPassword = false
        )
    }

    fun showForgotPasswordDialog() {
        resetForgotPasswordState()
        _uiState = _uiState.copy(showForgotPasswordDialog = true)
    }

    fun dismissForgotPasswordDialog() {
        resetForgotPasswordState()
        _uiState = _uiState.copy(showForgotPasswordDialog = false)
    }

    fun onForgotPasswordAccountChanged(account: String) {
        _uiState = _uiState.copy(
            forgotPasswordAccount = account,
            forgotPasswordError = null
        )
    }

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

    fun showDeleteAllUsersDialog() {
        _uiState = _uiState.copy(showDeleteAllUsersDialog = true)
    }

    fun dismissDeleteAllUsersDialog() {
        _uiState = _uiState.copy(showDeleteAllUsersDialog = false)
    }

    fun onDeleteAllUsersClick(onDeleteSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            _uiState = _uiState.copy(isDeletingAllUsers = true)

            try {
                val deleteCount: Int = userRepository.hardDeleteAllUsers()

                if (deleteCount > 0) {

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

    private fun resetSoftDeleteState() {
        _uiState = _uiState.copy(
            softDeleteAccount = "",
            softDeleteError = null,
            softDeleteSuccessMessage = null,
            isSoftDeleting = false,
            isRestoring = false
        )
    }

    fun showSoftDeleteDialog() {
        resetSoftDeleteState()
        _uiState = _uiState.copy(showSoftDeleteDialog = true)
    }

    fun dismissSoftDeleteDialog() {
        resetSoftDeleteState()
        _uiState = _uiState.copy(showSoftDeleteDialog = false)
    }

    fun onSoftDeleteAccountChanged(account: String) {
        _uiState = _uiState.copy(
            softDeleteAccount = account,
            softDeleteError = null
        )
    }

    fun onSoftDeleteClick() {
        if (_uiState.softDeleteAccount.isBlank()) {
            _uiState = _uiState.copy(softDeleteError = "帳號不能為空，請輸入帳號")
            return
        }

        viewModelScope.launch {
            _uiState = _uiState.copy(isSoftDeleting = true, softDeleteError = null)

            try {

                val success: Boolean = userRepository.softDeleteUser(_uiState.softDeleteAccount)

                if (success) {
                    _uiState = _uiState.copy(
                        softDeleteSuccessMessage = "帳號已軟刪除，可透過復原功能恢復",
                        softDeleteError = null,
                        isSoftDeleting = false
                    )
                } else {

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

    fun onRestoreClick() {
        if (_uiState.softDeleteAccount.isBlank()) {
            _uiState = _uiState.copy(softDeleteError = "帳號不能為空，請輸入帳號")
            return
        }

        viewModelScope.launch {
            _uiState = _uiState.copy(isRestoring = true, softDeleteError = null)

            try {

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

    fun onSignOut() {

        UserSession.clearCurrentUser()
    }

    fun onGoogleSignInClick(idToken: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _uiState = _uiState.copy(isLoggingIn = true, loginError = null)

            try {
                val result = googleAuthRepository.signInWithGoogle(idToken)

                when (result) {
                    is GoogleSignInResult.Success -> {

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
