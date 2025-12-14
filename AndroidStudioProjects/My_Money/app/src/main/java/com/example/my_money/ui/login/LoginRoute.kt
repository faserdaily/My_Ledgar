package com.example.my_money.ui.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch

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
    loginViewModel: LoginViewModel = viewModel()
) {
    val context: Context = LocalContext.current as Context  // Context：Android 上下文，用於 Google Sign-In
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // ========================================================================
    // Google Sign-In SDK 初始化和調用
    // ========================================================================
    // 職責：
    // 1. 初始化 Google Sign-In 客戶端
    // 2. 處理 Google Sign-In 結果
    // 3. 調用 ViewModel 進行 Firebase 認證
    // ========================================================================
    val googleSignInClient: GoogleSignInClient = remember {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("406059923871-t2vq6hq5h6ekjmlnfkhlg1cp1iqn1v71.apps.googleusercontent.com")
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, gso)
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            val account = task.getResult(ApiException::class.java)
            
            if (account != null && account.idToken != null) {
                // 獲取 ID Token 並調用 ViewModel
                loginViewModel.onGoogleSignInClick(
                    idToken = account.idToken!!,
                    onSuccess = { displayName ->
                        // 第一個協程：顯示 Snackbar
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = "Google 登入成功！歡迎 $displayName",
                                duration = SnackbarDuration.Indefinite
                            )
                        }
                        // 第二個協程：控制時間和導航
                        scope.launch {
                            kotlinx.coroutines.delay(1500) // 等待 1.5 秒
                            snackbarHostState.currentSnackbarData?.dismiss()
                            kotlinx.coroutines.delay(500) // 等待 0.5 秒確保關閉動畫完成
                            onLogin()
                        }
                    },
                    onError = { error ->
                        // 第一個協程：顯示 Snackbar
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = error,
                                duration = SnackbarDuration.Indefinite
                            )
                        }
                        // 第二個協程：控制時間
                        scope.launch {
                            kotlinx.coroutines.delay(2000) // 等待 2 秒
                            snackbarHostState.currentSnackbarData?.dismiss()
                        }
                    }
                )
            }
        } catch (e: ApiException) {
            // 第一個協程：顯示 Snackbar
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Google 登入失敗，請檢查網絡連接後重試",
                    duration = SnackbarDuration.Indefinite
                )
            }
            // 第二個協程：控制時間
            scope.launch {
                kotlinx.coroutines.delay(2000) // 等待 2 秒
                snackbarHostState.currentSnackbarData?.dismiss()
            }
        }
    }
    
    LoginScreen(
        loginUiState = loginViewModel.uiState,
        snackbarHostState = snackbarHostState,
        onAccountChanged = { newValue: String -> loginViewModel.onAccountChanged(newValue) },
        onPasswordChanged = { newValue: String -> loginViewModel.onPasswordChanged(newValue) },
        onTogglePasswordVisibility = { loginViewModel.togglePasswordVisibility() },
        onLoginClick = {
            val onLoginSuccess: (String) -> Unit = { account: String ->
                // 第一個協程：顯示 Snackbar
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = "登入成功！歡迎 $account",
                        duration = SnackbarDuration.Indefinite
                    )
                }
                // 第二個協程：控制時間和導航
                scope.launch {
                    kotlinx.coroutines.delay(1500) // 等待 1.5 秒
                    snackbarHostState.currentSnackbarData?.dismiss()
                    kotlinx.coroutines.delay(500) // 等待 0.5 秒確保關閉動畫完成
                    onLogin()
                }
            }
            loginViewModel.onLoginClick(onLoginSuccess)
        },
        onRegisterClick = onRegister,
        onForgotPasswordClick = loginViewModel::showForgotPasswordDialog,
        onForgotPasswordAccountChanged = loginViewModel::onForgotPasswordAccountChanged,
        onResetPasswordClick = loginViewModel::onResetPasswordClick,
        onDismissForgotPasswordDialog = loginViewModel::dismissForgotPasswordDialog,
        onDeleteAllUsersClick = { loginViewModel.showDeleteAllUsersDialog() },
        onConfirmDeleteAllUsers = {
            val onDeleteSuccess: (Int) -> Unit = { deleteCount: Int ->
                val message: String = if (deleteCount > 0) {
                    "已刪除 $deleteCount 個帳號"
                } else {
                    "沒有帳號需要刪除"
                }
                // 第一個協程：顯示 Snackbar
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = message,
                        duration = SnackbarDuration.Indefinite
                    )
                }
                // 第二個協程：控制時間
                scope.launch {
                    kotlinx.coroutines.delay(1500) // 等待 1.5 秒
                    snackbarHostState.currentSnackbarData?.dismiss()
                }
            }
            loginViewModel.onDeleteAllUsersClick(onDeleteSuccess)
        },
        onDismissDeleteAllUsersDialog = { loginViewModel.dismissDeleteAllUsersDialog() },
        onSoftDeleteClick = { loginViewModel.showSoftDeleteDialog() },
        onSoftDeleteAccountChanged = loginViewModel::onSoftDeleteAccountChanged,
        onSoftDeleteConfirm = loginViewModel::onSoftDeleteClick,
        onRestoreClick = loginViewModel::onRestoreClick,
        onDismissSoftDeleteDialog = loginViewModel::dismissSoftDeleteDialog,
        onGoogleSignInClick = {
            // 啟動 Google Sign-In 流程
            val signInIntent = googleSignInClient.signInIntent
            googleSignInLauncher.launch(signInIntent)
        },
        onFacebookSignInClick = {
            // TODO: 實現 Facebook Sign-In 邏輯
            // 第一個協程：顯示 Snackbar
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Facebook 登入功能開發中...",
                    duration = SnackbarDuration.Indefinite
                )
            }
            // 第二個協程：控制時間
            scope.launch {
                kotlinx.coroutines.delay(1500) // 等待 1.5 秒
                snackbarHostState.currentSnackbarData?.dismiss()
            }
        },
        onCalculatorClick = { onCalculator() }
    )
}

