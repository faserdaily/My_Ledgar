package com.example.my_money.ui.register

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.example.my_money.data.models.PasswordType
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.my_money.R
import androidx.lifecycle.viewmodel.compose.viewModel

// ============================================================================
// RegisterRoute
// ============================================================================
// 註冊畫面入口，提供給 NavHost 使用。
// 設計原理：
// 1. 將導航事件透過 lambda 傳入，保持 UI 與導航解耦
// 2. 註冊成功後觸發 onRegistrationSuccess 用以返回登入或導向主畫面
// 3. resetSuccessFlag 讓 ViewModel 重置 success 旗標，避免重新組成後重複觸發
// ============================================================================
// 主要 Composable：
//  - `RegisterRoute()` - 註冊畫面入口，連接 ViewModel 和 UI
//  - `RegisterScreen()` - 註冊畫面 UI，包含輸入欄位和按鈕
// ============================================================================
@Composable
fun RegisterRoute(
    onNavigateBack: () -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    val uiState: RegisterUiState = viewModel.uiState  // RegisterUiState：註冊畫面的 UI 狀態

    LaunchedEffect(uiState.registrationSuccess) {
        if (uiState.registrationSuccess) {
            onNavigateBack()
            viewModel.resetSuccessFlag()
        }
    }

    RegisterScreen(
        uiState = uiState,
        onAccountChanged = viewModel::onAccountChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onConfirmPasswordChanged = viewModel::onConfirmPasswordChanged,
        onPasswordTypeChanged = viewModel::onPasswordTypeChanged,
        onRegisterClick = viewModel::onRegisterClick,
        onNavigateBack = onNavigateBack
    )
}

// ============================================================================
// RegisterScreen
// ============================================================================
// 註冊頁面 UI，負責顯示表單與錯誤訊息。
// 設計原理：
// 1. 集中處理輸入欄位與驗證訊息顯示
// 2. 保持無狀態 (stateless)，所有狀態由 ViewModel 傳入
// 3. 用 LocalFocusManager 在送出時收起鍵盤
// ============================================================================
@Composable
fun RegisterScreen(
    uiState: RegisterUiState,
    onAccountChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onPasswordTypeChanged: (PasswordType) -> Unit,
    onRegisterClick: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager: FocusManager = LocalFocusManager.current  // FocusManager：管理鍵盤焦點的物件

    // 使用 Box 來疊加背景圖和內容
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // 背景圖
        Image(
            painter = painterResource(id = R.drawable.zen_art),
            contentDescription = "背景圖",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop  // 填滿整個畫面，可能會裁切
        )
        
        // 內容層（註冊表單）
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "建立帳號",
                style = MaterialTheme.typography.headlineSmall
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = uiState.account,
                    onValueChange = onAccountChanged,
                    label = { Text("帳號") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChanged,
                    label = { Text("密碼") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                // 密碼類型選擇（明碼/暗碼）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "密碼類型：",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = uiState.passwordType == PasswordType.PLAIN,
                            onClick = { onPasswordTypeChanged(PasswordType.PLAIN) }
                        )
                        Text(
                            text = "明",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                        
                        RadioButton(
                            selected = uiState.passwordType == PasswordType.ENCRYPTED,
                            onClick = { onPasswordTypeChanged(PasswordType.ENCRYPTED) }
                        )
                        Text(
                            text = "暗",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedTextField(
                    value = uiState.confirmPassword,
                    onValueChange = onConfirmPasswordChanged,
                    label = { Text("確認密碼") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (uiState.error != null) {
                Text(
                    text = uiState.error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = {
                    focusManager.clearFocus()
                    onRegisterClick()
                },
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .height(20.dp)
                    )
                } else {
                    Text("註冊")
                }
            }

            TextButton(onClick = onNavigateBack) {
                Text("已有帳號？返回登入")
            }
        }
    }
}

