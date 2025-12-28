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

@Composable
fun LoginScreen(
    loginUiState: LoginUiState,
    snackbarHostState: SnackbarHostState,
    onAccountChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onForgotPasswordAccountChanged: (String) -> Unit,
    onResetPasswordClick: () -> Unit,
    onDismissForgotPasswordDialog: () -> Unit,
    onDeleteAllUsersClick: () -> Unit,
    onConfirmDeleteAllUsers: () -> Unit,
    onDismissDeleteAllUsersDialog: () -> Unit,
    onSoftDeleteClick: () -> Unit,
    onSoftDeleteAccountChanged: (String) -> Unit,
    onSoftDeleteConfirm: () -> Unit,
    onRestoreClick: () -> Unit,
    onDismissSoftDeleteDialog: () -> Unit,
    onGoogleSignInClick: () -> Unit = {},
    onFacebookSignInClick: () -> Unit = {},
    onCalculatorClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {

    val focusManager: FocusManager = LocalFocusManager.current

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { paddingValues ->

        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
        Image(
            painter = painterResource(id = R.drawable.zen_art),
            contentDescription = "背景圖",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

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
                        enabled = !loginUiState.isLoggingIn,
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

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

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

        if (loginUiState.showForgotPasswordDialog) {
            ForgotPasswordDialog(
                loginUiState = loginUiState,
                onForgotPasswordAccountChanged = onForgotPasswordAccountChanged,
                onResetPasswordClick = onResetPasswordClick,
                onDismissForgotPasswordDialog = onDismissForgotPasswordDialog
            )
        }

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

@Composable
private fun ForgotPasswordDialog(
    loginUiState: LoginUiState,
    onForgotPasswordAccountChanged: (String) -> Unit,
    onResetPasswordClick: () -> Unit,
    onDismissForgotPasswordDialog: () -> Unit
) {
    val isSuccessState: Boolean = loginUiState.forgotPasswordSuccessMessage != null

    AlertDialog(
        onDismissRequest = if (isSuccessState) {

            {}
        } else {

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
            ForgotPasswordDialogContent(
                loginUiState = loginUiState,
                onForgotPasswordAccountChanged = onForgotPasswordAccountChanged
            )
        },
        confirmButton = {
            if (isSuccessState) {
                Button(onClick = onDismissForgotPasswordDialog) {
                    Text(
                        "確定",
                        fontSize = (MaterialTheme.typography.labelLarge.fontSize.value + 4).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = onResetPasswordClick,
                    enabled = !loginUiState.isResettingPassword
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

@Composable
private fun ForgotPasswordDialogContent(
    loginUiState: LoginUiState,
    onForgotPasswordAccountChanged: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (loginUiState.forgotPasswordSuccessMessage != null) {

            Text(
                text = loginUiState.forgotPasswordSuccessMessage,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = (MaterialTheme.typography.bodyMedium.fontSize.value + 4).sp,
                    fontWeight = FontWeight.Bold
                )
            )
        } else {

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

@Composable
private fun SoftDeleteDialog(
    loginUiState: LoginUiState,
    onSoftDeleteAccountChanged: (String) -> Unit,
    onSoftDeleteConfirm: () -> Unit,
    onRestoreClick: () -> Unit,
    onDismissDialog: () -> Unit
) {
    val isSuccessState: Boolean = loginUiState.softDeleteSuccessMessage != null
    val isProcessing: Boolean = loginUiState.isSoftDeleting || loginUiState.isRestoring

    AlertDialog(
        onDismissRequest = if (isSuccessState) {

            {}
        } else {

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

            Text(
                text = loginUiState.softDeleteSuccessMessage,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = (MaterialTheme.typography.bodyMedium.fontSize.value + 4).sp,
                    fontWeight = FontWeight.Bold
                )
            )
        } else {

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
