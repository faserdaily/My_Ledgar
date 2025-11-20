package com.example.my_money.ui.login

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import android.content.Context
import android.widget.Toast
import com.example.my_money.Logger

// ============================================================================
// LoginRoute
// ============================================================================
// 提供給 Activity/NavHost 呼叫的進入點，負責取得 ViewModel 並繫結 UI。
// 設計原理：
// 1. 由上層傳入導航事件（onLogin/onRegister），維持層級分離
// 2. 重設密碼功能改為對話框，由 ViewModel 直接處理
// 3. 保留預設 viewModel()，方便 NavGraph 使用 Hilt 或其它 DI 時替換
// ============================================================================
// 職責：
//  - 橋接 Navigation 層與 UI 層
//  - 取得 ViewModel 實例並管理狀態
//  - 處理 Android 特定 API（如 Toast、Context）
//  - 連接 ViewModel 狀態與 Screen 組件
// ============================================================================
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onCalculator: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    Logger.log("【橋接層】LoginRoute 重新組合（Recomposition）", tag = "LoginFlow_LoginRoute")
    
    val uiState: LoginUiState = viewModel.uiState  // LoginUiState：登入畫面的 UI 狀態
    Logger.log("【橋接層】從 ViewModel 取得 uiState - 帳號: \"${uiState.account}\", 密碼長度: ${uiState.password.length}, 登入中: ${uiState.isLoggingIn}, 錯誤: ${uiState.loginError}", tag = "LoginFlow_LoginRoute")
    
    val context: Context = LocalContext.current  // Context：Android 上下文，用於顯示 Toast
    
    LoginScreen(
        uiState = uiState,
        onAccountChanged = { newValue: String ->
            Logger.log("【橋接層】接收帳號變化: \"$newValue\" → 傳遞給 ViewModel.onAccountChanged", tag = "LoginFlow_LoginRoute")
            viewModel.onAccountChanged(newValue)
        },
        onPasswordChanged = { newValue: String ->
            Logger.log("【橋接層】接收密碼變化: 長度=${newValue.length} → 傳遞給 ViewModel.onPasswordChanged", tag = "LoginFlow_LoginRoute")
            viewModel.onPasswordChanged(newValue)
        },
        onLoginClick = {
            Logger.log("【橋接層】接收登入點擊事件 → 準備呼叫 ViewModel.onLoginClick", tag = "LoginFlow_LoginRoute")
            Logger.log("【橋接層】目前狀態 - 帳號: \"${uiState.account}\", 密碼長度: ${uiState.password.length}", tag = "LoginFlow_LoginRoute")
            
            val onLoginSuccess: (String) -> Unit = { account: String ->
                Logger.log("【橋接層】登入成功回呼被觸發 - 帳號: \"$account\"", tag = "LoginFlow_LoginRoute")
                // 登入成功，顯示 Toast
                Toast.makeText(context, "登入成功！歡迎 $account", Toast.LENGTH_SHORT).show()
                Logger.log("【橋接層】顯示 Toast: \"登入成功！歡迎 $account\"", tag = "LoginFlow_LoginRoute")
                // 導航到主頁面
                Logger.log("【橋接層】準備呼叫 onLogin() 導航到主頁面", tag = "LoginFlow_LoginRoute")
                onLogin()
            }
            viewModel.onLoginClick(onLoginSuccess)
        },
        onRegisterClick = onRegister,
        onForgotPasswordClick = viewModel::showForgotPasswordDialog,
        onForgotPasswordAccountChanged = viewModel::onForgotPasswordAccountChanged,
        onResetPasswordClick = viewModel::onResetPasswordClick,
        onDismissForgotPasswordDialog = viewModel::dismissForgotPasswordDialog,
        onDeleteAllUsersClick = {
            Logger.log("【橋接層】接收「刪除所有帳號」點擊事件 → 準備呼叫 ViewModel.showDeleteAllUsersDialog", tag = "LoginFlow_LoginRoute")
            viewModel.showDeleteAllUsersDialog()
        },
        onConfirmDeleteAllUsers = {
            Logger.log("【橋接層】接收「確認刪除所有帳號」事件 → 準備呼叫 ViewModel.onDeleteAllUsersClick", tag = "LoginFlow_LoginRoute")
            val onDeleteSuccess: (Int) -> Unit = { deleteCount: Int ->
                Logger.log("【橋接層】刪除所有帳號成功回呼被觸發 - 刪除數量: $deleteCount", tag = "LoginFlow_LoginRoute")
                if (deleteCount > 0) {
                    Toast.makeText(context, "已刪除 $deleteCount 個帳號", Toast.LENGTH_SHORT).show()
                    Logger.log("【橋接層】顯示 Toast: \"已刪除 $deleteCount 個帳號\"", tag = "LoginFlow_LoginRoute")
                } else {
                    Toast.makeText(context, "沒有帳號需要刪除", Toast.LENGTH_SHORT).show()
                    Logger.log("【橋接層】顯示 Toast: \"沒有帳號需要刪除\"", tag = "LoginFlow_LoginRoute")
                }
            }
            viewModel.onDeleteAllUsersClick(onDeleteSuccess)
        },
        onDismissDeleteAllUsersDialog = {
            Logger.log("【橋接層】接收「關閉刪除所有帳號對話框」事件 → 準備呼叫 ViewModel.dismissDeleteAllUsersDialog", tag = "LoginFlow_LoginRoute")
            viewModel.dismissDeleteAllUsersDialog()
        },
        onCalculatorClick = {
            Logger.log("【橋接層】接收計算器點擊事件 → 準備導航到計算器頁面", tag = "LoginFlow_LoginRoute")
            onCalculator()
        }
    )
}

