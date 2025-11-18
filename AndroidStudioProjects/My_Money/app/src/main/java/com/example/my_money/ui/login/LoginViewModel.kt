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

    init {
        Logger.log("【邏輯層】LoginViewModel 初始化完成 - Repository 已注入", tag = "LoginFlow_LoginViewModel")
    }

    var uiState by mutableStateOf(LoginUiState())
        private set

    // 處理帳號輸入變化
    fun onAccountChanged(newValue: String) {
        Logger.log("【邏輯層】ViewModel.onAccountChanged 被呼叫 - 新值: \"$newValue\" (舊值: \"${uiState.account}\")", tag = "LoginFlow_LoginViewModel")
        val oldState: LoginUiState = uiState
        uiState = uiState.copy(
            account = newValue,
            loginError = null
        )
        Logger.log("【邏輯層】狀態已更新 - 帳號: \"${uiState.account}\" (從 \"${oldState.account}\" 變更)", tag = "LoginFlow_LoginViewModel")
        Logger.log("【邏輯層】狀態變化已觸發 Compose 重新組合 - mutableStateOf 會通知 Compose 重新執行相關 Composable", tag = "LoginFlow_LoginViewModel")
    }

    // 處理密碼輸入變化
    fun onPasswordChanged(newValue: String) {
        Logger.log("【邏輯層】ViewModel.onPasswordChanged 被呼叫 - 新密碼長度: ${newValue.length} (舊密碼長度: ${uiState.password.length})", tag = "LoginFlow_LoginViewModel")
        val oldState: LoginUiState = uiState
        uiState = uiState.copy(
            password = newValue,
            loginError = null
        )
        Logger.log("【邏輯層】狀態已更新 - 密碼長度: ${uiState.password.length} (從 ${oldState.password.length} 變更)", tag = "LoginFlow_LoginViewModel")
        Logger.log("【邏輯層】狀態變化已觸發 Compose 重新組合 - mutableStateOf 會通知 Compose 重新執行相關 Composable", tag = "LoginFlow_LoginViewModel")
    }

    // 執行登入
    fun onLoginClick(onLoginSuccess: (String) -> Unit) {
        Logger.log("【邏輯層】ViewModel.onLoginClick 被呼叫", tag = "LoginFlow_LoginViewModel")
        Logger.log("【邏輯層】目前狀態 - 帳號: \"${uiState.account}\", 密碼長度: ${uiState.password.length}", tag = "LoginFlow_LoginViewModel")
        
        // 驗證輸入
        Logger.log("【邏輯層】開始驗證輸入...", tag = "LoginFlow_LoginViewModel")
        if (uiState.account.isBlank()) {
            Logger.log("【邏輯層】驗證失敗：帳號為空", tag = "LoginFlow_LoginViewModel")
            uiState = uiState.copy(loginError = "請輸入帳號")
            Logger.log("【邏輯層】狀態已更新 - 錯誤訊息: \"請輸入帳號\"", tag = "LoginFlow_LoginViewModel")
            return
        }
        
        if (uiState.password.isBlank()) {
            Logger.log("【邏輯層】驗證失敗：密碼為空", tag = "LoginFlow_LoginViewModel")
            uiState = uiState.copy(loginError = "請輸入密碼")
            Logger.log("【邏輯層】狀態已更新 - 錯誤訊息: \"請輸入密碼\"", tag = "LoginFlow_LoginViewModel")
            return
        }

        Logger.log("【邏輯層】輸入驗證通過，開始非同步登入流程", tag = "LoginFlow_LoginViewModel")
        viewModelScope.launch {
            Logger.log("【邏輯層】Coroutine 啟動，更新狀態為登入中...", tag = "LoginFlow_LoginViewModel")
            uiState = uiState.copy(isLoggingIn = true, loginError = null)
            Logger.log("【邏輯層】狀態已更新 - isLoggingIn: true", tag = "LoginFlow_LoginViewModel")

            try {
                Logger.log("【邏輯層】準備呼叫 Repository.loginUser - 帳號: \"${uiState.account}\", 密碼長度: ${uiState.password.length}", tag = "LoginFlow_LoginViewModel")
                val user: User? = userRepository.loginUser(uiState.account, uiState.password)
                Logger.log("【邏輯層】Repository.loginUser 返回結果: ${if (user != null) "成功 (User: ${user.account})" else "失敗 (null)"}", tag = "LoginFlow_LoginViewModel")

                if (user != null) {
                    Logger.log("【邏輯層】登入成功！帳號: \"${user.account}\", ID: \"${user.id}\"", tag = "LoginFlow_LoginViewModel")
                    uiState = uiState.copy(isLoggingIn = false)
                    Logger.log("【邏輯層】狀態已更新 - isLoggingIn: false", tag = "LoginFlow_LoginViewModel")
                    Logger.log("【邏輯層】準備呼叫 onLoginSuccess 回呼函數，參數: \"${user.account}\"", tag = "LoginFlow_LoginViewModel")
                    onLoginSuccess(user.account)
                    Logger.log("【邏輯層】onLoginSuccess 回呼函數執行完成", tag = "LoginFlow_LoginViewModel")
                } else {
                    Logger.log("【邏輯層】登入失敗：帳號或密碼錯誤", tag = "LoginFlow_LoginViewModel")
                    uiState = uiState.copy(
                        isLoggingIn = false,
                        loginError = "帳號或密碼錯誤"
                    )
                    Logger.log("【邏輯層】狀態已更新 - isLoggingIn: false, loginError: \"帳號或密碼錯誤\"", tag = "LoginFlow_LoginViewModel")
                }
            } catch (e: Exception) {
                Logger.log("【邏輯層】登入發生異常: ${e.javaClass.simpleName} - ${e.message}", tag = "LoginFlow_LoginViewModel")
                Logger.log("【邏輯層】異常堆疊: ${e.stackTraceToString()}", tag = "LoginFlow_LoginViewModel")
                uiState = uiState.copy(
                    isLoggingIn = false,
                    loginError = "登入時發生錯誤，請稍後再試"
                )
                Logger.log("【邏輯層】狀態已更新 - isLoggingIn: false, loginError: \"登入時發生錯誤，請稍後再試\"", tag = "LoginFlow_LoginViewModel")
            }
        }
        Logger.log("【邏輯層】ViewModel.onLoginClick 執行完成（非同步操作已啟動）", tag = "LoginFlow_LoginViewModel")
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
                    Logger.log("密碼重設成功 [帳號: ${uiState.forgotPasswordAccount}]", tag = "LoginFlow_LoginViewModel")
                    uiState = uiState.copy(
                        forgotPasswordSuccessMessage = "密碼已設為 1111 ，請儘快去帳號管理頁面修改",
                        forgotPasswordError = null,
                        isResettingPassword = false
                    )
                } else {
                    Logger.log("密碼重設失敗：帳號不存在 [帳號: ${uiState.forgotPasswordAccount}]", tag = "LoginFlow_LoginViewModel")
                    uiState = uiState.copy(
                        forgotPasswordError = "此帳號不存在",
                        forgotPasswordSuccessMessage = null,
                        isResettingPassword = false
                    )
                }
            } catch (e: Exception) {
                Logger.log("密碼重設發生異常 [帳號: ${uiState.forgotPasswordAccount}]: ${e.message}", tag = "LoginFlow_LoginViewModel")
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
        Logger.log("【邏輯層】ViewModel.showDeleteAllUsersDialog 被呼叫", tag = "LoginFlow_LoginViewModel")
        uiState = uiState.copy(showDeleteAllUsersDialog = true)
        Logger.log("【邏輯層】狀態已更新 - showDeleteAllUsersDialog: true", tag = "LoginFlow_LoginViewModel")
    }

    // 關閉刪除所有使用者對話框
    fun dismissDeleteAllUsersDialog() {
        Logger.log("【邏輯層】ViewModel.dismissDeleteAllUsersDialog 被呼叫", tag = "LoginFlow_LoginViewModel")
        uiState = uiState.copy(showDeleteAllUsersDialog = false)
        Logger.log("【邏輯層】狀態已更新 - showDeleteAllUsersDialog: false", tag = "LoginFlow_LoginViewModel")
    }

    // 執行刪除所有使用者
    fun onDeleteAllUsersClick(onDeleteSuccess: (Int) -> Unit) {
        Logger.log("【邏輯層】ViewModel.onDeleteAllUsersClick 被呼叫", tag = "LoginFlow_LoginViewModel")
        Logger.log("【邏輯層】準備執行刪除所有使用者操作", tag = "LoginFlow_LoginViewModel")
        
        viewModelScope.launch {
            Logger.log("【邏輯層】Coroutine 啟動，更新狀態為刪除中...", tag = "LoginFlow_LoginViewModel")
            uiState = uiState.copy(isDeletingAllUsers = true)
            Logger.log("【邏輯層】狀態已更新 - isDeletingAllUsers: true", tag = "LoginFlow_LoginViewModel")

            try {
                Logger.log("【邏輯層】準備呼叫 Repository.deleteAllUsers", tag = "LoginFlow_LoginViewModel")
                val deleteCount: Int = userRepository.deleteAllUsers()
                Logger.log("【邏輯層】Repository.deleteAllUsers 返回結果: 刪除數量 = $deleteCount", tag = "LoginFlow_LoginViewModel")

                if (deleteCount > 0) {
                    Logger.log("【邏輯層】成功刪除 $deleteCount 個使用者", tag = "LoginFlow_LoginViewModel")
                    uiState = uiState.copy(
                        isDeletingAllUsers = false,
                        showDeleteAllUsersDialog = false
                    )
                    Logger.log("【邏輯層】狀態已更新 - isDeletingAllUsers: false, showDeleteAllUsersDialog: false", tag = "LoginFlow_LoginViewModel")
                    Logger.log("【邏輯層】準備呼叫 onDeleteSuccess 回呼函數，參數: $deleteCount", tag = "LoginFlow_LoginViewModel")
                    onDeleteSuccess(deleteCount)
                    Logger.log("【邏輯層】onDeleteSuccess 回呼函數執行完成", tag = "LoginFlow_LoginViewModel")
                } else {
                    Logger.log("【邏輯層】沒有使用者被刪除", tag = "LoginFlow_LoginViewModel")
                    uiState = uiState.copy(
                        isDeletingAllUsers = false,
                        showDeleteAllUsersDialog = false
                    )
                    Logger.log("【邏輯層】狀態已更新 - isDeletingAllUsers: false, showDeleteAllUsersDialog: false", tag = "LoginFlow_LoginViewModel")
                    Logger.log("【邏輯層】準備呼叫 onDeleteSuccess 回呼函數，參數: 0", tag = "LoginFlow_LoginViewModel")
                    onDeleteSuccess(0)
                    Logger.log("【邏輯層】onDeleteSuccess 回呼函數執行完成", tag = "LoginFlow_LoginViewModel")
                }
            } catch (e: Exception) {
                Logger.log("【邏輯層】刪除所有使用者發生異常: ${e.javaClass.simpleName} - ${e.message}", tag = "LoginFlow_LoginViewModel")
                Logger.log("【邏輯層】異常堆疊: ${e.stackTraceToString()}", tag = "LoginFlow_LoginViewModel")
                uiState = uiState.copy(
                    isDeletingAllUsers = false,
                    showDeleteAllUsersDialog = false
                )
                Logger.log("【邏輯層】狀態已更新 - isDeletingAllUsers: false, showDeleteAllUsersDialog: false", tag = "LoginFlow_LoginViewModel")
            }
        }
        Logger.log("【邏輯層】ViewModel.onDeleteAllUsersClick 執行完成（非同步操作已啟動）", tag = "LoginFlow_LoginViewModel")
    }
}

