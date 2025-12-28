package com.example.my_money

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.my_money.navigation.AppDestination
import com.example.my_money.navigation.AppNavHost
import com.example.my_money.ui.login.LoginScreen
import com.example.my_money.ui.login.LoginUiState
import com.example.my_money.ui.theme.My_MoneyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        hideSystemNavigationBar()

        setContent {
            My_MoneyTheme {
                MyMoneyApp()
            }
        }
    }

    private fun hideSystemNavigationBar() {
        val window: android.view.Window = window
        WindowCompat.setDecorFitsSystemWindows(window, false)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {

            val controller: WindowInsetsController? = window.insetsController
            if (controller != null) {
                controller.hide(WindowInsetsCompat.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {

            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            )
        }
    }
}

@Composable
fun MyMoneyApp() {
    val navController: NavHostController = rememberNavController()
    AppNavHost(
        navController = navController,
        startDestination = AppDestination.Login
    )
}

@Preview(showBackground = true)
@Composable
private fun MyMoneyAppPreview() {
    My_MoneyTheme {

        val uiState: LoginUiState = LoginUiState(
            account = "demo@user.com",
            password = "123456"
        )

        val onAccountChanged: (String) -> Unit = { _: String -> }
        val onPasswordChanged: (String) -> Unit = { _: String -> }
        val onLoginClick: () -> Unit = {}
        val onRegisterClick: () -> Unit = {}
        val onForgotPasswordClick: () -> Unit = {}
        val onForgotPasswordAccountChanged: (String) -> Unit = { _: String -> }
        val onResetPasswordClick: () -> Unit = {}
        val onDismissForgotPasswordDialog: () -> Unit = {}
        val onDeleteAllUsersClick: () -> Unit = {}
        val onConfirmDeleteAllUsers: () -> Unit = {}
        val onDismissDeleteAllUsersDialog: () -> Unit = {}
        val onSoftDeleteClick: () -> Unit = {}
        val onSoftDeleteAccountChanged: (String) -> Unit = { _: String -> }
        val onSoftDeleteConfirm: () -> Unit = {}
        val onRestoreClick: () -> Unit = {}
        val onDismissSoftDeleteDialog: () -> Unit = {}

        LoginScreen(
            loginUiState = uiState,
            snackbarHostState = remember { SnackbarHostState() },
            onAccountChanged = onAccountChanged,
            onPasswordChanged = onPasswordChanged,
            onTogglePasswordVisibility = {},
            onLoginClick = onLoginClick,
            onRegisterClick = onRegisterClick,
            onForgotPasswordClick = onForgotPasswordClick,
            onForgotPasswordAccountChanged = onForgotPasswordAccountChanged,
            onResetPasswordClick = onResetPasswordClick,
            onDismissForgotPasswordDialog = onDismissForgotPasswordDialog,
            onDeleteAllUsersClick = onDeleteAllUsersClick,
            onConfirmDeleteAllUsers = onConfirmDeleteAllUsers,
            onDismissDeleteAllUsersDialog = onDismissDeleteAllUsersDialog,
            onSoftDeleteClick = onSoftDeleteClick,
            onSoftDeleteAccountChanged = onSoftDeleteAccountChanged,
            onSoftDeleteConfirm = onSoftDeleteConfirm,
            onRestoreClick = onRestoreClick,
            onDismissSoftDeleteDialog = onDismissSoftDeleteDialog
        )
    }
}
