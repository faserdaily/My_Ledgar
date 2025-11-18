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
    startDestination: AppDestination = AppDestination.Login,  // AppDestination：類型安全的導航目標對象
    modifier: Modifier = Modifier
) {
    // 將 AppDestination 對象轉換為 NavHost 需要的 String 路由字串
    val startDestinationRoute: String = startDestination.route  // String：NavHost 需要的路由字串（如 "login"）
    
    NavHost(
        navController = navController,
        startDestination = startDestinationRoute,  // String：NavHost 的 startDestination 參數需要 String 類型
        modifier = modifier
    ) {
        composable(AppDestination.Login.route) {
            val onLogin: () -> Unit = {
                // TODO: 登入後導向主畫面
            }
            val onRegister: () -> Unit = {
                navController.navigate(AppDestination.Register.route)
            }
            LoginRoute(
                onLogin = onLogin,
                onRegister = onRegister
            )
        }

        composable(AppDestination.Register.route) {
            val onNavigateBack: () -> Unit = { navController.popBackStack() }
            RegisterRoute(
                onNavigateBack = onNavigateBack
            )
        }
    }
}

