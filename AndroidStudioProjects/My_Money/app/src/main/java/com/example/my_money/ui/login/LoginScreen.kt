package com.example.my_money.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.tooling.preview.Preview

// ============================================================================
// LoginRoute
// ============================================================================
// 提供給 Activity/NavHost 呼叫的進入點，負責取得 ViewModel 並繫結 UI。
// 設計原理：
// 1. 由上層傳入導航事件（onLogin/onRegister/onForgotPassword），維持層級分離
// 2. ViewModel 單純負責管理輸入狀態，不直接控制導航
// 3. 保留預設 viewModel()，方便 NavGraph 使用 Hilt 或其它 DI 時替換
// ============================================================================
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState = viewModel.uiState
    LoginScreen(
        uiState = uiState,
        onAccountChanged = viewModel::onAccountChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onLoginClick = onLogin,
        onRegisterClick = onRegister,
        onForgotPasswordClick = onForgotPassword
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
// ============================================================================
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onAccountChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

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
        }

        Button(
            onClick = {
                focusManager.clearFocus()
                onLoginClick()
            },
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text("登入")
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
            Text("忘記密碼")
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
        onForgotPasswordClick = {}
    )
}

