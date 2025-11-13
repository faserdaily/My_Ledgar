package com.example.my_money.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.my_money.ui.login.LoginRoute
import com.example.my_money.ui.register.RegisterRoute

// ============================================================================
// AppNavHost
// ============================================================================
// 應用程式的主要 NavHost，集中管理各頁面的 navigation graph。
// 透過 startDestination 參數可彈性指定起始畫面，方便未來支援登入狀態判斷。
// ============================================================================
// 主要 Composable：
//  - `AppNavHost()` - 應用程式的主要導航主機，定義所有路由
//  - 路由定義：Login（登入）、Register（註冊）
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
                    navController.navigate(AppDestination.Register.route)
                }
            )
        }

        composable(AppDestination.Register.route) {
            RegisterRoute(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

