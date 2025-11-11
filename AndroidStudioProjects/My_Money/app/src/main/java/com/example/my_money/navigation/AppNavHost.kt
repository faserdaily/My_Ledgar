package com.example.my_money.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.my_money.ui.login.LoginRoute

// ============================================================================
// AppNavHost
// ============================================================================
// 應用程式的主要 NavHost，集中管理各頁面的 navigation graph。
// 透過 startDestination 參數可彈性指定起始畫面，方便未來支援登入狀態判斷。
// ============================================================================
@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: AppDestination = AppDestination.Login,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination.route,
        modifier = modifier
    ) {
        composable(AppDestination.Login.route) {
            LoginRoute(
                onLogin = {
                    // TODO: 登入後導向主畫面
                },
                onRegister = {
                    // TODO: 導向註冊畫面
                },
                onForgotPassword = {
                    // TODO: 導向忘記密碼畫面
                }
            )
        }

        // Note: Register / ForgotPassword 目前尚未實作畫面，預留 Route 以便未來擴充。
        // TODO: composable(AppDestination.Register.route) { ... }
        // TODO: composable(AppDestination.ForgotPassword.route) { ... }
    }
}

