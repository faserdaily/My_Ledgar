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
// 以 MVVM 管理首頁登入畫面的狀態。後續若要接入驗證 API，可在此進一步擴充。
// 設計原理：
// 1. 使用 mutableStateOf 搭配 compose-snapshot，讓 UI 自動追蹤狀態變化
// 2. 提供 onAccountChanged/onPasswordChanged 回呼，集中處理驗證或格式化邏輯
// 3. 將導頁/登入結果交回上層（LoginRoute），維持 ViewModel 的單一責任
// 4. 處理重設密碼對話框的狀態和邏輯
// ============================================================================
class LoginViewModel(
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    // 處理帳號輸入變化
    // 功能：更新 UI 狀態中的帳號欄位
    // 參數：
    //   - newValue: 新的帳號值
    fun onAccountChanged(newValue: String) {
        uiState = uiState.copy(
            account = newValue,
            loginError = null // 輸入時清除錯誤訊息
        )
    }

    // 處理密碼輸入變化
    // 功能：更新 UI 狀態中的密碼欄位
    // 參數：
    //   - newValue: 新的密碼值
    fun onPasswordChanged(newValue: String) {
        uiState = uiState.copy(
            password = newValue,
            loginError = null // 輸入時清除錯誤訊息
        )
    }

    // 執行登入
    // 功能：驗證帳號和密碼，登入成功時呼叫 onLoginSuccess
    // 參數：
    //   - onLoginSuccess: 登入成功時的回呼函數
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
                val user: User? = userRepository.loginUser(uiState.account, uiState.password)  // User?：登入結果，可能為 null

                if (user != null) {
                    // 登入成功
                    Logger.log("登入成功 [帳號: ${uiState.account}]", tag = "LoginViewModel")
                    uiState = uiState.copy(isLoggingIn = false)
                    onLoginSuccess(user.account) // 傳遞帳號給回呼
                } else {
                    // 登入失敗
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
    // 功能：清除所有重設密碼相關的狀態欄位
    // 原理：統一管理重設密碼狀態的重置，避免重複程式碼
    private fun resetForgotPasswordState() {
        uiState = uiState.copy(
            forgotPasswordAccount = "",
            forgotPasswordError = null,
            forgotPasswordSuccessMessage = null,
            isResettingPassword = false
        )
    }

    // 顯示重設密碼對話框
    // 功能：開啟重設密碼對話框，並重置相關狀態
    fun showForgotPasswordDialog() {
        resetForgotPasswordState()
        uiState = uiState.copy(showForgotPasswordDialog = true)
    }

    // 關閉重設密碼對話框
    // 功能：關閉對話框並清除相關狀態
    fun dismissForgotPasswordDialog() {
        resetForgotPasswordState()
        uiState = uiState.copy(showForgotPasswordDialog = false)
    }

    // 更新重設密碼對話框中的帳號輸入
    // 功能：當使用者在對話框中輸入帳號時更新狀態
    // 原理：輸入時自動清除錯誤訊息，提供更好的使用者體驗
    // 參數：
    //   - account: 使用者輸入的帳號
    fun onForgotPasswordAccountChanged(account: String) {
        uiState = uiState.copy(
            forgotPasswordAccount = account,
            forgotPasswordError = null
        )
    }

    // 執行密碼重設
    // 功能：檢查帳號是否存在，如果存在則將密碼重設為 "1111"
    // 原理：
    // 1. 驗證帳號是否為空
    // 2. 呼叫 UserRepository.resetPassword() 進行重設
    // 3. 根據結果更新 UI 狀態（成功顯示成功訊息，失敗顯示錯誤訊息）
    // 4. 成功後不關閉對話框，讓使用者看到成功訊息
    fun onResetPasswordClick() {
        if (uiState.forgotPasswordAccount.isBlank()) {
            uiState = uiState.copy(forgotPasswordError = "請輸入帳號")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isResettingPassword = true, forgotPasswordError = null)

            try {
                val success: Boolean = userRepository.resetPassword(uiState.forgotPasswordAccount)  // Boolean：重設密碼是否成功

                if (success) {
                    // 重設成功，顯示成功訊息（不關閉對話框）
                    Logger.log("密碼重設成功 [帳號: ${uiState.forgotPasswordAccount}]", tag = "LoginViewModel")
                    uiState = uiState.copy(
                        forgotPasswordSuccessMessage = "密碼已設為 1111 ，請儘快去帳號管理頁面修改",
                        forgotPasswordError = null,
                        isResettingPassword = false
                    )
                } else {
                    // 帳號不存在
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
    // 功能：開啟刪除所有使用者的確認對話框
    fun showDeleteAllUsersDialog() {
        uiState = uiState.copy(showDeleteAllUsersDialog = true)
    }

    // 關閉刪除所有使用者對話框
    // 功能：關閉對話框
    fun dismissDeleteAllUsersDialog() {
        uiState = uiState.copy(showDeleteAllUsersDialog = false)
    }

    // 執行刪除所有使用者
    // 功能：刪除 Firestore 中所有使用者資料
    // 參數：
    //   - onDeleteSuccess: 刪除成功時的回呼函數，傳遞刪除的數量
    fun onDeleteAllUsersClick(onDeleteSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(isDeletingAllUsers = true)

            try {
                val deleteCount: Int = userRepository.deleteAllUsers()  // Int：刪除的使用者數量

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

