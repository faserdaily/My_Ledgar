package com.example.my_money

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.SnackbarHostState
import com.example.my_money.navigation.AppDestination
import com.example.my_money.navigation.AppNavHost
import com.example.my_money.ui.login.LoginScreen
import com.example.my_money.ui.login.LoginUiState
import com.example.my_money.ui.theme.My_MoneyTheme
import androidx.lifecycle.lifecycleScope
import com.example.my_money.data.repositories.CategoryInitializer
import kotlinx.coroutines.launch

// ============================================================================
// MainActivity
// ============================================================================
// 應用程式的主活動，負責初始化 Compose UI
// ============================================================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // 隱藏系統導航欄
        hideSystemNavigationBar()

        // 初始化類別資料
        lifecycleScope.launch {
            CategoryInitializer.initializeCategories()
        }
        
        setContent {
            My_MoneyTheme {
                MyMoneyApp()
            }
        }
    }
    
    // 隱藏系統導航欄
    private fun hideSystemNavigationBar() {
        val window: android.view.Window = window
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ (API 30+)
            val controller: WindowInsetsController? = window.insetsController
            if (controller != null) {
                controller.hide(WindowInsetsCompat.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            // Android 10 及以下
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
        // 等同 MyMoneyApp() 進入點：startDestination = AppDestination.Login
        
        // ============================================================================
        // 注意：以下變數類型標註方式僅適用於 Preview 函數
        // ============================================================================
        // 一般功能函數不適用這種方式標註，因為：
        // 1. 如果有外部參數，先定義同名區域變數會造成變數遮蔽（Variable Shadowing）
        // 2. 外部參數會被遮蔽，導致無法使用，造成邏輯錯誤
        // 3. Preview 函數通常沒有外部參數，所以可以安全地全部標註類型
        // 4. 此處的標註是為了學習和理解每個變數的類型，提升可讀性
        // ============================================================================
        
        // UI 狀態變數
        val uiState: LoginUiState = LoginUiState(
            account = "demo@user.com",
            password = "123456"
        )
        
        // Lambda 回呼函數變數（明確標註類型，便於學習）
        val onAccountChanged: (String) -> Unit = { _: String -> }  // (String) -> Unit：接收一個 String 參數，無返回值
        val onPasswordChanged: (String) -> Unit = { _: String -> }  // (String) -> Unit：接收一個 String 參數，無返回值
        val onLoginClick: () -> Unit = {}  // () -> Unit：無參數，無返回值
        val onRegisterClick: () -> Unit = {}  // () -> Unit：無參數，無返回值
        val onForgotPasswordClick: () -> Unit = {}  // () -> Unit：無參數，無返回值
        val onForgotPasswordAccountChanged: (String) -> Unit = { _: String -> }  // (String) -> Unit：接收一個 String 參數，無返回值
        val onResetPasswordClick: () -> Unit = {}  // () -> Unit：無參數，無返回值
        val onDismissForgotPasswordDialog: () -> Unit = {}  // () -> Unit：無參數，無返回值
        val onDeleteAllUsersClick: () -> Unit = {}  // () -> Unit：無參數，無返回值
        val onConfirmDeleteAllUsers: () -> Unit = {}  // () -> Unit：無參數，無返回值
        val onDismissDeleteAllUsersDialog: () -> Unit = {}  // () -> Unit：無參數，無返回值
        val onSoftDeleteClick: () -> Unit = {}  // () -> Unit：無參數，無返回值
        val onSoftDeleteAccountChanged: (String) -> Unit = { _: String -> }  // (String) -> Unit：接收一個 String 參數，無返回值
        val onSoftDeleteConfirm: () -> Unit = {}  // () -> Unit：無參數，無返回值
        val onRestoreClick: () -> Unit = {}  // () -> Unit：無參數，無返回值
        val onDismissSoftDeleteDialog: () -> Unit = {}  // () -> Unit：無參數，無返回值
        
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
