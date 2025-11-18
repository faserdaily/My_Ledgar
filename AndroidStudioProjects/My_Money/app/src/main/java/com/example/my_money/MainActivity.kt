package com.example.my_money

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.my_money.navigation.AppDestination
import com.example.my_money.navigation.AppNavHost
import com.example.my_money.ui.login.LoginScreen
import com.example.my_money.ui.login.LoginUiState
import com.example.my_money.ui.theme.My_MoneyTheme

// ============================================================================
// MainActivity
// ============================================================================
// 應用程式的主活動，負責初始化 Compose UI
// ============================================================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            My_MoneyTheme {
                MyMoneyApp()
            }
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
        
        LoginScreen(
            uiState = uiState,
            onAccountChanged = onAccountChanged,
            onPasswordChanged = onPasswordChanged,
            onLoginClick = onLoginClick,
            onRegisterClick = onRegisterClick,
            onForgotPasswordClick = onForgotPasswordClick,
            onForgotPasswordAccountChanged = onForgotPasswordAccountChanged,
            onResetPasswordClick = onResetPasswordClick,
            onDismissForgotPasswordDialog = onDismissForgotPasswordDialog,
            onDeleteAllUsersClick = onDeleteAllUsersClick,
            onConfirmDeleteAllUsers = onConfirmDeleteAllUsers,
            onDismissDeleteAllUsersDialog = onDismissDeleteAllUsersDialog
        )
    }
}