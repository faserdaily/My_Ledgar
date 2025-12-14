package com.example.my_money.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.my_money.R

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
// 主要 Composable：
//  - `LoginScreen()` -                 登入畫面 UI，包含輸入欄位和按鈕
//  - `ForgotPasswordDialog()` -        重設密碼對話框（private）
//  - `ForgotPasswordDialogContent()` - 重設密碼對話框內容（private）
//  - `DeleteAllUsersDialog()` -        刪除所有使用者確認對話框（private）
//  - `LoginScreenPreview()` -          預覽用的 Composable
// ============================================================================
@Composable
fun LoginScreen(
    loginUiState: LoginUiState,                         // LoginViewModel 的 UI 狀態，包含帳號、密碼、錯誤訊息、載入狀態等所有畫面需要的資料
    snackbarHostState: SnackbarHostState,              // Snackbar 狀態管理
    onAccountChanged: (String) -> Unit,                 // 當使用者在帳號欄位輸入時觸發，參數為新的帳號值
    onPasswordChanged: (String) -> Unit,                // 當使用者在密碼欄位輸入時觸發，參數為新的密碼值
    onTogglePasswordVisibility: () -> Unit,             // 當使用者點擊密碼顯示/隱藏按鈕時觸發
    onLoginClick: () -> Unit,                           // 當使用者點擊登入按鈕時觸發，執行登入驗證邏輯
    onRegisterClick: () -> Unit,                        // 當使用者點擊註冊按鈕時觸發，導航到註冊頁面
    onForgotPasswordClick: () -> Unit,                  // 當使用者點擊「重設密碼」按鈕時觸發，顯示重設密碼對話框
    onForgotPasswordAccountChanged: (String) -> Unit,   // 當使用者在重設密碼對話框中輸入帳號時觸發，參數為新的帳號值
    onResetPasswordClick: () -> Unit,                   // 當使用者在重設密碼對話框中點擊「重設密碼」按鈕時觸發，執行密碼重設邏輯
    onDismissForgotPasswordDialog: () -> Unit,          // 當使用者關閉重設密碼對話框時觸發（點擊外部、取消按鈕或確定按鈕）
    onDeleteAllUsersClick: () -> Unit,                  // 當使用者點擊「刪除所有帳號」按鈕時觸發，顯示確認刪除對話框
    onConfirmDeleteAllUsers: () -> Unit,                // 當使用者在確認對話框中點擊「確定刪除」時觸發，執行刪除所有使用者邏輯
    onDismissDeleteAllUsersDialog: () -> Unit,          // 當使用者關閉刪除所有使用者對話框時觸發（點擊外部或取消按鈕）
    onSoftDeleteClick: () -> Unit,                       // 當使用者點擊「軟刪除」按鈕時觸發，顯示軟刪除對話框
    onSoftDeleteAccountChanged: (String) -> Unit,      // 當使用者在軟刪除對話框中輸入帳號時觸發，參數為新的帳號值
    onSoftDeleteConfirm: () -> Unit,                    // 當使用者在軟刪除對話框中點擊「軟刪除」按鈕時觸發，執行軟刪除邏輯
    onRestoreClick: () -> Unit,                          // 當使用者在軟刪除對話框中點擊「復原」按鈕時觸發，執行復原邏輯
    onDismissSoftDeleteDialog: () -> Unit,               // 當使用者關閉軟刪除對話框時觸發（點擊外部或取消按鈕）
    onGoogleSignInClick: () -> Unit = {},               // 當使用者點擊 Google 登入按鈕時觸發
    onFacebookSignInClick: () -> Unit = {},             // 當使用者點擊 Facebook 登入按鈕時觸發
    onCalculatorClick: () -> Unit = {},                 // 當使用者點擊計算器按鈕時觸發，導航到計算器頁面
    modifier: Modifier = Modifier                       // Compose 修飾符，用於調整 UI 組件的樣式、大小、位置等屬性
) {

    val focusManager: FocusManager = LocalFocusManager.current  // FocusManager：管理鍵盤焦點的物件

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { paddingValues ->
        // 使用 Box 來疊加背景圖和內容
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
        Image(
            painter = painterResource(id = R.drawable.zen_art),
            contentDescription = "背景圖",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop            // 填滿整個畫面，可能會裁切
        )

        // 內容層（登入表單）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "記帳手札",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = (MaterialTheme.typography.headlineSmall.fontSize.value + 4).sp,
                                fontWeight = FontWeight.Bold
                            )
                        )

                        IconButton(
                            onClick = {
                                onCalculatorClick()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "計算機",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = loginUiState.account,
                            onValueChange = { newValue: String ->
                                onAccountChanged(newValue)
                            },
                            label = {
                                Text(
                                    "帳號",
                                    fontSize = (MaterialTheme.typography.bodyLarge.fontSize.value + 4).sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            textStyle = TextStyle(
                                fontSize = (MaterialTheme.typography.bodyLarge.fontSize.value + 4).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Text),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = loginUiState.password,
                            onValueChange = { newValue: String ->
                                onPasswordChanged(newValue)
                            },
                            label = {
                                Text(
                                    "密碼",
                                    fontSize = (MaterialTheme.typography.bodyLarge.fontSize.value + 4).sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            textStyle = TextStyle(
                                fontSize = (MaterialTheme.typography.bodyLarge.fontSize.value + 4).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            singleLine = true,

                            visualTransformation = if (loginUiState.isPasswordVisible) {
                                androidx.compose.ui.text.input.VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },

                            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = onTogglePasswordVisibility) {
                                    Icon(
                                        imageVector = if (loginUiState.isPasswordVisible) {
                                            Icons.Filled.Visibility
                                        } else {
                                            Icons.Filled.VisibilityOff
                                        },
                                        contentDescription = if (loginUiState.isPasswordVisible) "隱藏密碼" else "顯示密碼",
                                        tint = Color(0xFF8B9D83)
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // 顯示登入錯誤訊息
                        if (loginUiState.loginError != null) {
                            Text(
                                text = loginUiState.loginError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = (MaterialTheme.typography.bodySmall.fontSize.value + 4).sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            onLoginClick()
                        },
                        enabled = !loginUiState.isLoggingIn, // 登入中時禁用按鈕
                        modifier = Modifier
                            .width(320.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD4A574)
                        )
                    ) {
                        Text(
                            text = if (loginUiState.isLoggingIn) "登入中..." else "登入",
                            fontSize = (MaterialTheme.typography.labelLarge.fontSize.value + 8).sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            onRegisterClick()
                        },
                        modifier = Modifier
                            .width(320.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD4A574)
                        )
                    ) {
                        Text(
                            text = "沒有帳號嘛？點擊註冊",
                            fontSize = (MaterialTheme.typography.labelLarge.fontSize.value + 8).sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 分隔線 + 文字 + 分隔線
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        HorizontalDivider(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp),
                            thickness = 2.dp, color = Color(0xFF485248)
                        )
                        Text(
                            text = "使用社交帳號登入",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6F6B61)
                        )
                        HorizontalDivider(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp),
                            thickness = 2.dp, color = Color(0xFF485248)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 社交登入按鈕
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Google 登入按鈕
                        OutlinedButton(
                            onClick = {
                                focusManager.clearFocus()
                                onGoogleSignInClick()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF6F6B61)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.google_icon),
                                    contentDescription = "Google",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Google",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Facebook 登入按鈕
                        OutlinedButton(
                            onClick = {
                                focusManager.clearFocus()
                                onFacebookSignInClick()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF6F6B61)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.facebook_icon),
                                    contentDescription = "Facebook",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Facebook",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 按鈕區域
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = onForgotPasswordClick) {
                            Text(
                                "重設密碼",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        TextButton(onClick = onSoftDeleteClick) {
                            Text(
                                "軟刪除",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        TextButton(
                            onClick = {
                                onDeleteAllUsersClick()
                            }
                        ) {
                            Text(
                                "刪除所有帳號",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                    }


                }
            }
        }

        // 重設密碼對話框
        // 功能：根據狀態顯示重設密碼對話框
        if (loginUiState.showForgotPasswordDialog) {
            ForgotPasswordDialog(
                loginUiState = loginUiState,
                onForgotPasswordAccountChanged = onForgotPasswordAccountChanged,
                onResetPasswordClick = onResetPasswordClick,
                onDismissForgotPasswordDialog = onDismissForgotPasswordDialog
            )
        }

        // 刪除所有使用者對話框
        // 功能：顯示確認刪除所有使用者的對話框
        if (loginUiState.showDeleteAllUsersDialog) {
            DeleteAllUsersDialog(
                loginUiState = loginUiState,
                onConfirmDelete = {
                    onConfirmDeleteAllUsers()
                },
                onDismissDialog = {
                    onDismissDeleteAllUsersDialog()
                }
            )
        }

        // 軟刪除對話框
        // 功能：顯示軟刪除和復原帳號的對話框
        if (loginUiState.showSoftDeleteDialog) {
            SoftDeleteDialog(
                loginUiState = loginUiState,
                onSoftDeleteAccountChanged = onSoftDeleteAccountChanged,
                onSoftDeleteConfirm = onSoftDeleteConfirm,
                onRestoreClick = onRestoreClick,
                onDismissDialog = onDismissSoftDeleteDialog
            )
        }
        }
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
    loginUiState: LoginUiState,
    onForgotPasswordAccountChanged: (String) -> Unit,
    onResetPasswordClick: () -> Unit,
    onDismissForgotPasswordDialog: () -> Unit
) {
    val isSuccessState: Boolean = loginUiState.forgotPasswordSuccessMessage != null  // Boolean：是否為成功狀態

    AlertDialog(
        onDismissRequest = if (isSuccessState) {
            // 成功階段：不允許點擊外部關閉，只能點擊「確定」
            {}
        } else {
            // 輸入階段：允許點擊外部關閉
            onDismissForgotPasswordDialog
        },
        title = {
            Text(
                "重設密碼",
                fontSize = (MaterialTheme.typography.headlineSmall.fontSize.value + 4).sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            ForgotPasswordDialogContent(                // 輸入帳號作確認
                loginUiState = loginUiState,
                onForgotPasswordAccountChanged = onForgotPasswordAccountChanged
            )
        },
        confirmButton = {
            if (isSuccessState) {
                Button(onClick = onDismissForgotPasswordDialog) {
                    Text(
                        "確定",                   // 當修改密碼成功後的按鈕
                        fontSize = (MaterialTheme.typography.labelLarge.fontSize.value + 4).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = onResetPasswordClick,
                    enabled = !loginUiState.isResettingPassword         // 輸入帳號正確時，按鈕變灰(值為false)
                ) {
                    Text(
                        text = if (loginUiState.isResettingPassword) "處理中..." else "重設密碼",
                        fontSize = (MaterialTheme.typography.labelLarge.fontSize.value + 4).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            if (!isSuccessState) {
                OutlinedButton(
                    onClick = onDismissForgotPasswordDialog,
                    enabled = !loginUiState.isResettingPassword
                ) {
                    Text(
                        "取消",
                        fontSize = (MaterialTheme.typography.labelLarge.fontSize.value + 4).sp,
                        fontWeight = FontWeight.Bold
                    )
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
    loginUiState: LoginUiState,
    onForgotPasswordAccountChanged: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (loginUiState.forgotPasswordSuccessMessage != null) {
            // 成功階段：顯示成功訊息
            Text(
                text = loginUiState.forgotPasswordSuccessMessage,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = (MaterialTheme.typography.bodyMedium.fontSize.value + 4).sp,
                    fontWeight = FontWeight.Bold
                )
            )
        } else {
            // 輸入階段：顯示帳號輸入欄位和錯誤訊息
            OutlinedTextField(
                value = loginUiState.forgotPasswordAccount,
                onValueChange = onForgotPasswordAccountChanged,
                label = {
                    Text(
                        "帳號",
                        fontSize = (MaterialTheme.typography.bodyLarge.fontSize.value + 4).sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                textStyle = TextStyle(
                    fontSize = (MaterialTheme.typography.bodyLarge.fontSize.value + 4).sp,
                    fontWeight = FontWeight.Bold
                ),
                singleLine = true,
                enabled = !loginUiState.isResettingPassword,
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth()
            )

            if (loginUiState.forgotPasswordError != null) {
                Text(
                    text = loginUiState.forgotPasswordError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = (MaterialTheme.typography.bodySmall.fontSize.value + 4).sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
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
    loginUiState: LoginUiState,
    onConfirmDelete: () -> Unit,
    onDismissDialog: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            if (!loginUiState.isDeletingAllUsers) {
                onDismissDialog()
            }
        },
        title = {
            Text(
                "刪除所有帳號",
                fontSize = (MaterialTheme.typography.headlineSmall.fontSize.value + 4).sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = if (loginUiState.isDeletingAllUsers) {
                    "正在刪除所有帳號..."
                } else {
                    "確定要刪除所有帳號嗎？此操作無法復原！"
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = (MaterialTheme.typography.bodyMedium.fontSize.value + 4).sp,
                    fontWeight = FontWeight.Bold
                )
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                enabled = !loginUiState.isDeletingAllUsers
            ) {
                Text(
                    text = if (loginUiState.isDeletingAllUsers) "刪除中..." else "確定刪除",
                    fontSize = (MaterialTheme.typography.labelLarge.fontSize.value + 4).sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismissDialog,
                enabled = !loginUiState.isDeletingAllUsers
            ) {
                Text(
                    "取消",
                    fontSize = (MaterialTheme.typography.labelLarge.fontSize.value + 4).sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

// ============================================================================
// SoftDeleteDialog
// ============================================================================
// 軟刪除對話框 Composable
// 功能：顯示軟刪除和復原帳號的對話框
// 原理：
// 1. 提供帳號輸入框
// 2. 提供「軟刪除」和「復原」兩個按鈕
// 3. 根據狀態顯示不同內容（輸入階段或成功階段）
// 4. 成功階段只能點擊「確定」關閉，不允許點擊外部關閉
// ============================================================================
@Composable
private fun SoftDeleteDialog(
    loginUiState: LoginUiState,
    onSoftDeleteAccountChanged: (String) -> Unit,
    onSoftDeleteConfirm: () -> Unit,
    onRestoreClick: () -> Unit,
    onDismissDialog: () -> Unit
) {
    val isSuccessState: Boolean = loginUiState.softDeleteSuccessMessage != null  // Boolean：是否為成功狀態
    val isProcessing: Boolean = loginUiState.isSoftDeleting || loginUiState.isRestoring  // Boolean：是否正在處理

    AlertDialog(
        onDismissRequest = if (isSuccessState) {
            // 成功階段：不允許點擊外部關閉，只能點擊「確定」
            {}
        } else {
            // 輸入階段：允許點擊外部關閉
            onDismissDialog
        },
        title = {
            Text(
                "軟刪除 / 復原帳號",
                fontSize = (MaterialTheme.typography.headlineSmall.fontSize.value + 4).sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            SoftDeleteDialogContent(
                loginUiState = loginUiState,
                onSoftDeleteAccountChanged = onSoftDeleteAccountChanged,
                onSoftDeleteConfirm = onSoftDeleteConfirm,
                onRestoreClick = onRestoreClick,
                isProcessing = isProcessing
            )
        },
        confirmButton = {
            if (isSuccessState) {
                Button(onClick = onDismissDialog) {
                    Text(
                        "確定",
                        fontSize = (MaterialTheme.typography.labelLarge.fontSize.value + 4).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            if (!isSuccessState) {
                OutlinedButton(
                    onClick = onDismissDialog,
                    enabled = !isProcessing
                ) {
                    Text(
                        "取消",
                        fontSize = (MaterialTheme.typography.labelLarge.fontSize.value + 4).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    )
}

// ============================================================================
// SoftDeleteDialogContent
// ============================================================================
// 軟刪除對話框內容
// 功能：根據狀態顯示輸入欄位或成功訊息
// 原理：使用條件判斷切換顯示內容，保持 UI 一致性
// ============================================================================
@Composable
private fun SoftDeleteDialogContent(
    loginUiState: LoginUiState,
    onSoftDeleteAccountChanged: (String) -> Unit,
    onSoftDeleteConfirm: () -> Unit,
    onRestoreClick: () -> Unit,
    isProcessing: Boolean
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (loginUiState.softDeleteSuccessMessage != null) {
            // 成功階段：顯示成功訊息
            Text(
                text = loginUiState.softDeleteSuccessMessage,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = (MaterialTheme.typography.bodyMedium.fontSize.value + 4).sp,
                    fontWeight = FontWeight.Bold
                )
            )
        } else {
            // 輸入階段：顯示帳號輸入欄位和錯誤訊息
            OutlinedTextField(
                value = loginUiState.softDeleteAccount,
                onValueChange = onSoftDeleteAccountChanged,
                label = {
                    Text(
                        "帳號",
                        fontSize = (MaterialTheme.typography.bodyLarge.fontSize.value + 4).sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                textStyle = TextStyle(
                    fontSize = (MaterialTheme.typography.bodyLarge.fontSize.value + 4).sp,
                    fontWeight = FontWeight.Bold
                ),
                singleLine = true,
                enabled = !isProcessing,
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth()
            )

            if (loginUiState.softDeleteError != null) {
                Text(
                    text = loginUiState.softDeleteError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = (MaterialTheme.typography.bodySmall.fontSize.value + 4).sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // 操作按鈕區域
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSoftDeleteConfirm,
                    enabled = !isProcessing && loginUiState.softDeleteAccount.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (loginUiState.isSoftDeleting) "軟刪除中..." else "軟刪除",
                        fontSize = (MaterialTheme.typography.labelLarge.fontSize.value + 4).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = onRestoreClick,
                    enabled = !isProcessing && loginUiState.softDeleteAccount.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (loginUiState.isRestoring) "復原中..." else "復原",
                        fontSize = (MaterialTheme.typography.labelLarge.fontSize.value + 4).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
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
        loginUiState = LoginUiState(account = "demo@user.com", password = "123456"),
        snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() },
        onAccountChanged = { _: String -> },
        onPasswordChanged = { _: String -> },
        onTogglePasswordVisibility = {},
        onLoginClick = {},
        onRegisterClick = {},
        onForgotPasswordClick = {},
        onForgotPasswordAccountChanged = { _: String -> },
        onResetPasswordClick = {},
        onDismissForgotPasswordDialog = {},
        onDeleteAllUsersClick = {},
        onConfirmDeleteAllUsers = {},
        onDismissDeleteAllUsersDialog = {},
        onSoftDeleteClick = {},
        onSoftDeleteAccountChanged = { _: String -> },
        onSoftDeleteConfirm = {},
        onRestoreClick = {},
        onDismissSoftDeleteDialog = {},
        onGoogleSignInClick = {},
        onFacebookSignInClick = {},
        onCalculatorClick = {}
    )
}
// ===========================================================================

