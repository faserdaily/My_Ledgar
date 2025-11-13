package com.example.my_money.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.tooling.preview.Preview
import android.content.Context
import android.widget.Toast
import androidx.compose.ui.focus.FocusManager

// ============================================================================
// LoginRoute
// ============================================================================
// 提供給 Activity/NavHost 呼叫的進入點，負責取得 ViewModel 並繫結 UI。
// 設計原理：
// 1. 由上層傳入導航事件（onLogin/onRegister），維持層級分離
// 2. 重設密碼功能改為對話框，由 ViewModel 直接處理
// 3. 保留預設 viewModel()，方便 NavGraph 使用 Hilt 或其它 DI 時替換
// ============================================================================
// 主要 Composable：
//  - `LoginRoute()` - 登入畫面入口，連接 ViewModel 和 UI
//  - `LoginScreen()` - 登入畫面 UI，包含輸入欄位和按鈕
//  - `ForgotPasswordDialog()` - 重設密碼對話框（private）
//  - `ForgotPasswordDialogContent()` - 重設密碼對話框內容（private）
//  - `DeleteAllUsersDialog()` - 刪除所有使用者確認對話框（private）
//  - `LoginScreenPreview()` - 預覽用的 Composable
// ============================================================================
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState: LoginUiState = viewModel.uiState  // LoginUiState：登入畫面的 UI 狀態
    val context: Context = LocalContext.current  // Context：Android 上下文，用於顯示 Toast
    
    LoginScreen(
        uiState = uiState,
        onAccountChanged = viewModel::onAccountChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onLoginClick = { 
            viewModel.onLoginClick { account: String ->  // String：登入成功的帳號
                // 登入成功，顯示 Toast
                Toast.makeText(context, "登入成功！歡迎 $account", Toast.LENGTH_SHORT).show()
                // 如果未來有主頁面，可以在這裡呼叫 onLogin()
            }
        },
        onRegisterClick = onRegister,
        onForgotPasswordClick = viewModel::showForgotPasswordDialog,
        onForgotPasswordAccountChanged = viewModel::onForgotPasswordAccountChanged,
        onResetPasswordClick = viewModel::onResetPasswordClick,
        onDismissForgotPasswordDialog = viewModel::dismissForgotPasswordDialog,
        onDeleteAllUsersClick = viewModel::showDeleteAllUsersDialog,
        onConfirmDeleteAllUsers = {
            viewModel.onDeleteAllUsersClick { deleteCount: Int ->  // Int：刪除的使用者數量
                if (deleteCount > 0) {
                    Toast.makeText(context, "已刪除 $deleteCount 個帳號", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "沒有帳號需要刪除", Toast.LENGTH_SHORT).show()
                }
            }
        },
        onDismissDeleteAllUsersDialog = viewModel::dismissDeleteAllUsersDialog
    )
}

// ============================================================================
// LoginScreen
// ============================================================================
// 純 UI Composer，僅負責布局與狀態回傳。
// 設計原理：
// 1. 使用 Column + spacing 建構簡潔排版，適合日後插入 logo 或版權資訊
// 2. FocusManager 在按下登入時自動收起鍵盤
// 3. 所有行為透過回呼傳遞，保持組件可測試與可重用
// 4. 包含重設密碼對話框 UI
// ============================================================================
@Composable
fun LoginScreen(
    uiState: LoginUiState, // UI 狀態，包含帳號、密碼、錯誤訊息、載入狀態等所有畫面需要的資料
    onAccountChanged: (String) -> Unit, // 當使用者在帳號欄位輸入時觸發，參數為新的帳號值
    onPasswordChanged: (String) -> Unit, // 當使用者在密碼欄位輸入時觸發，參數為新的密碼值
    onLoginClick: () -> Unit, // 當使用者點擊登入按鈕時觸發，執行登入驗證邏輯
    onRegisterClick: () -> Unit, // 當使用者點擊註冊按鈕時觸發，導航到註冊頁面
    onForgotPasswordClick: () -> Unit, // 當使用者點擊「重設密碼」按鈕時觸發，顯示重設密碼對話框
    onForgotPasswordAccountChanged: (String) -> Unit, // 當使用者在重設密碼對話框中輸入帳號時觸發，參數為新的帳號值
    onResetPasswordClick: () -> Unit, // 當使用者在重設密碼對話框中點擊「重設密碼」按鈕時觸發，執行密碼重設邏輯
    onDismissForgotPasswordDialog: () -> Unit, // 當使用者關閉重設密碼對話框時觸發（點擊外部、取消按鈕或確定按鈕）
    onDeleteAllUsersClick: () -> Unit, // 當使用者點擊「刪除所有帳號」按鈕時觸發，顯示確認刪除對話框
    onConfirmDeleteAllUsers: () -> Unit, // 當使用者在確認對話框中點擊「確定刪除」時觸發，執行刪除所有使用者邏輯
    onDismissDeleteAllUsersDialog: () -> Unit, // 當使用者關閉刪除所有使用者對話框時觸發（點擊外部或取消按鈕）
    modifier: Modifier = Modifier // Compose 修飾符，用於調整 UI 組件的樣式、大小、位置等屬性
) {
    val focusManager: FocusManager = LocalFocusManager.current  // FocusManager：管理鍵盤焦點的物件

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "歡迎使用 My Ledger",
            style = MaterialTheme.typography.headlineSmall
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = uiState.account,
                onValueChange = onAccountChanged,
                label = { Text("帳號") },
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.password,
                onValueChange = onPasswordChanged,
                label = { Text("密碼") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            
            // 顯示登入錯誤訊息
            if (uiState.loginError != null) {
                Text(
                    text = uiState.loginError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Button(
            onClick = {
                focusManager.clearFocus()
                onLoginClick()
            },
            enabled = !uiState.isLoggingIn, // 登入中時禁用按鈕
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(if (uiState.isLoggingIn) "登入中..." else "登入")
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextButton(onClick = onRegisterClick) {
                Text("註冊")
            }
            TextButton(onClick = onForgotPasswordClick) {
                Text("重設密碼")
            }
            TextButton(onClick = onDeleteAllUsersClick) {
                Text("刪除所有帳號")
            }
        }
    }

    // 重設密碼對話框
    // 功能：根據狀態顯示重設密碼對話框
    if (uiState.showForgotPasswordDialog) {
        ForgotPasswordDialog(
            uiState = uiState,
            onForgotPasswordAccountChanged = onForgotPasswordAccountChanged,
            onResetPasswordClick = onResetPasswordClick,
            onDismissForgotPasswordDialog = onDismissForgotPasswordDialog
        )
    }

    // 刪除所有使用者對話框
    // 功能：顯示確認刪除所有使用者的對話框
    if (uiState.showDeleteAllUsersDialog) {
        DeleteAllUsersDialog(
            uiState = uiState,
            onConfirmDelete = onConfirmDeleteAllUsers,
            onDismissDialog = onDismissDeleteAllUsersDialog
        )
    }
}

// ============================================================================
// ForgotPasswordDialog
// ============================================================================
// 重設密碼對話框 Composable
// 功能：顯示重設密碼對話框，讓使用者輸入帳號並重設密碼
// 原理：
// 1. 根據 uiState 顯示不同內容（輸入階段或成功階段）
// 2. 成功階段只能點擊「確定」關閉，不允許點擊外部關閉
// 3. 輸入階段可以點擊外部或「取消」關閉
// ============================================================================
@Composable
private fun ForgotPasswordDialog(
    uiState: LoginUiState,
    onForgotPasswordAccountChanged: (String) -> Unit,
    onResetPasswordClick: () -> Unit,
    onDismissForgotPasswordDialog: () -> Unit
) {
    val isSuccessState: Boolean = uiState.forgotPasswordSuccessMessage != null  // Boolean：是否為成功狀態

    AlertDialog(
        onDismissRequest = if (isSuccessState) {
            // 成功階段：不允許點擊外部關閉，只能點擊「確定」
            {}
        } else {
            // 輸入階段：允許點擊外部關閉
            onDismissForgotPasswordDialog
        },
        title = {
            Text("重設密碼")
        },
        text = {
            ForgotPasswordDialogContent(
                uiState = uiState,
                onForgotPasswordAccountChanged = onForgotPasswordAccountChanged
            )
        },
        confirmButton = {
            if (isSuccessState) {
                Button(onClick = onDismissForgotPasswordDialog) {
                    Text("確定")
                }
            } else {
                Button(
                    onClick = onResetPasswordClick,
                    enabled = !uiState.isResettingPassword
                ) {
                    Text(if (uiState.isResettingPassword) "處理中..." else "重設密碼")
                }
            }
        },
        dismissButton = {
            if (!isSuccessState) {
                OutlinedButton(
                    onClick = onDismissForgotPasswordDialog,
                    enabled = !uiState.isResettingPassword
                ) {
                    Text("取消")
                }
            }
        }
    )
}

// ============================================================================
// ForgotPasswordDialogContent
// ============================================================================
// 重設密碼對話框內容
// 功能：根據狀態顯示輸入欄位或成功訊息
// 原理：使用條件判斷切換顯示內容，保持 UI 一致性
// ============================================================================
@Composable
private fun ForgotPasswordDialogContent(
    uiState: LoginUiState,
    onForgotPasswordAccountChanged: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (uiState.forgotPasswordSuccessMessage != null) {
            // 成功階段：顯示成功訊息
            Text(
                text = uiState.forgotPasswordSuccessMessage,
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            // 輸入階段：顯示帳號輸入欄位和錯誤訊息
            OutlinedTextField(
                value = uiState.forgotPasswordAccount,
                onValueChange = onForgotPasswordAccountChanged,
                label = { Text("帳號") },
                singleLine = true,
                enabled = !uiState.isResettingPassword,
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.forgotPasswordError != null) {
                Text(
                    text = uiState.forgotPasswordError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// ============================================================================
// Preview
// ============================================================================
@Preview(showBackground = true, name = "Login Screen")
@Composable
private fun LoginScreenPreview() {
    LoginScreen(
        uiState = LoginUiState(account = "demo@user.com", password = "123456"),
        onAccountChanged = {},
        onPasswordChanged = {},
        onLoginClick = {},
        onRegisterClick = {},
        onForgotPasswordClick = {},
        onForgotPasswordAccountChanged = {},
        onResetPasswordClick = {},
        onDismissForgotPasswordDialog = {},
        onDeleteAllUsersClick = {},
        onConfirmDeleteAllUsers = {},
        onDismissDeleteAllUsersDialog = {}
    )
}

// ============================================================================
// DeleteAllUsersDialog
// ============================================================================
// 刪除所有使用者確認對話框
// 功能：顯示確認刪除所有使用者的對話框
// 原理：
// 1. 警告使用者這是危險操作
// 2. 顯示刪除中的狀態
// 3. 確認後執行刪除操作
// ============================================================================
@Composable
private fun DeleteAllUsersDialog(
    uiState: LoginUiState,
    onConfirmDelete: () -> Unit,
    onDismissDialog: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            if (!uiState.isDeletingAllUsers) {
                onDismissDialog()
            }
        },
        title = {
            Text("刪除所有帳號")
        },
        text = {
            Text(
                text = if (uiState.isDeletingAllUsers) {
                    "正在刪除所有帳號..."
                } else {
                    "確定要刪除所有帳號嗎？此操作無法復原！"
                },
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                enabled = !uiState.isDeletingAllUsers
            ) {
                Text(if (uiState.isDeletingAllUsers) "刪除中..." else "確定刪除")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismissDialog,
                enabled = !uiState.isDeletingAllUsers
            ) {
                Text("取消")
            }
        }
    )
}

