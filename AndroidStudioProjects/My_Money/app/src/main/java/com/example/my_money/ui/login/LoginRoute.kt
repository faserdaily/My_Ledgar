package com.example.my_money.ui.login

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import android.content.Context
import android.widget.Toast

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
    val uiState: LoginUiState = viewModel.uiState  // LoginUiState：登入畫面的 UI 狀態
    
    val context: Context = LocalContext.current  // Context：Android 上下文，用於顯示 Toast
    
    LoginScreen(
        uiState = uiState,
        onAccountChanged = { newValue: String ->
            viewModel.onAccountChanged(newValue)
        },
        onPasswordChanged = { newValue: String ->
            viewModel.onPasswordChanged(newValue)
        },
        onLoginClick = {
            val onLoginSuccess: (String) -> Unit = { account: String ->
                // 登入成功，顯示 Toast
                Toast.makeText(context, "登入成功！歡迎 $account", Toast.LENGTH_SHORT).show()
                // 導航到主頁面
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
            viewModel.showDeleteAllUsersDialog()
        },
        onConfirmDeleteAllUsers = {
            val onDeleteSuccess: (Int) -> Unit = { deleteCount: Int ->
                if (deleteCount > 0) {
                    Toast.makeText(context, "已刪除 $deleteCount 個帳號", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "沒有帳號需要刪除", Toast.LENGTH_SHORT).show()
                }
            }
            viewModel.onDeleteAllUsersClick(onDeleteSuccess)
        },
        onDismissDeleteAllUsersDialog = {
            viewModel.dismissDeleteAllUsersDialog()
        },
        onCalculatorClick = {
            onCalculator()
        }
    )
}

