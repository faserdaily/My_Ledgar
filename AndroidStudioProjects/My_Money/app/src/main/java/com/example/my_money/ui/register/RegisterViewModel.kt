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

class RegisterViewModel(
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private var _uiState by mutableStateOf(RegisterUiState())

    val uiState: RegisterUiState
        get() = _uiState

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
        val account: String = uiState.account.trim()
        val password: String = uiState.password
        val confirmPassword: String = uiState.confirmPassword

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
                )
                android.util.Log.d("RegisterViewModel", "註冊成功 - user.id: ${user.id}, user.account: ${user.account}")

                UserSession.setCurrentUser(user.id ?: "", user.account)
                android.util.Log.d("RegisterViewModel", "UserSession 已設置 - currentUserId: ${com.example.my_money.data.UserSession.currentUserId}")
                updateState { copy(isLoading = false, registrationSuccess = true) }
            } catch (e: IllegalStateException) {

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
