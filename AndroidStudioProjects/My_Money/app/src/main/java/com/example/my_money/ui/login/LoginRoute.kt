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

@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onCalculator: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    val context: Context = LocalContext.current as Context
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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

                loginViewModel.onGoogleSignInClick(
                    idToken = account.idToken!!,
                    onSuccess = { displayName ->

                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = "Google 登入成功！歡迎 $displayName",
                                duration = SnackbarDuration.Indefinite
                            )
                        }

                        scope.launch {
                            kotlinx.coroutines.delay(1500)
                            snackbarHostState.currentSnackbarData?.dismiss()
                            kotlinx.coroutines.delay(500)
                            onLogin()
                        }
                    },
                    onError = { error ->

                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = error,
                                duration = SnackbarDuration.Indefinite
                            )
                        }

                        scope.launch {
                            kotlinx.coroutines.delay(2000)
                            snackbarHostState.currentSnackbarData?.dismiss()
                        }
                    }
                )
            }
        } catch (e: ApiException) {

            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Google 登入失敗，請檢查網絡連接後重試",
                    duration = SnackbarDuration.Indefinite
                )
            }

            scope.launch {
                kotlinx.coroutines.delay(2000)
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

                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = "登入成功！歡迎 $account",
                        duration = SnackbarDuration.Indefinite
                    )
                }

                scope.launch {
                    kotlinx.coroutines.delay(1500)
                    snackbarHostState.currentSnackbarData?.dismiss()
                    kotlinx.coroutines.delay(500)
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

                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = message,
                        duration = SnackbarDuration.Indefinite
                    )
                }

                scope.launch {
                    kotlinx.coroutines.delay(1500)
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

            val signInIntent = googleSignInClient.signInIntent
            googleSignInLauncher.launch(signInIntent)
        },
        onFacebookSignInClick = {

            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Facebook 登入功能開發中...",
                    duration = SnackbarDuration.Indefinite
                )
            }

            scope.launch {
                kotlinx.coroutines.delay(1500)
                snackbarHostState.currentSnackbarData?.dismiss()
            }
        },
        onCalculatorClick = { onCalculator() }
    )
}
