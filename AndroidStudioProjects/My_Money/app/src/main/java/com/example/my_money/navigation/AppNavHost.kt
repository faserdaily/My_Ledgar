package com.example.my_money.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.my_money.Logger
import com.example.my_money.ui.calculator.CalculatorRoute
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
            Logger.log("【導航層】AppNavHost composable(Login) 被呼叫 - 路由: \"${AppDestination.Login.route}\"", tag = "LoginFlow_AppNavHost")
            Logger.log("【導航層】準備建立 LoginRoute，傳入導航回呼函數", tag = "LoginFlow_AppNavHost")
            
            val onLogin: () -> Unit = {
                Logger.log("【導航層】onLogin 回呼被觸發（目前為 TODO：登入後導向主畫面）", tag = "LoginFlow_AppNavHost")
                // TODO: 登入後導向主畫面
            }
            val onRegister: () -> Unit = {
                Logger.log("【導航層】onRegister 回呼被觸發 - 準備導航到註冊畫面", tag = "LoginFlow_AppNavHost")
                Logger.log("【導航層】執行 navController.navigate(\"${AppDestination.Register.route}\")", tag = "LoginFlow_AppNavHost")
                navController.navigate(AppDestination.Register.route)
            }
            val onCalculator: () -> Unit = {
                Logger.log("【導航層】onCalculator 回呼被觸發 - 準備導航到計算器畫面", tag = "LoginFlow_AppNavHost")
                Logger.log("【導航層】執行 navController.navigate(\"${AppDestination.Calculator.route}\")", tag = "LoginFlow_AppNavHost")
                navController.navigate(AppDestination.Calculator.route)
            }
            
            LoginRoute(
                onLogin = onLogin,
                onRegister = onRegister,
                onCalculator = onCalculator
            )
            Logger.log("【導航層】LoginRoute 已建立並傳入導航回呼", tag = "LoginFlow_AppNavHost")
        }

        composable(AppDestination.Register.route) {
            val onNavigateBack: () -> Unit = { navController.popBackStack() }
            RegisterRoute(
                onNavigateBack = onNavigateBack
            )
        }

        composable(AppDestination.Calculator.route) {
            val onNavigateBack: () -> Unit = { navController.popBackStack() }
            CalculatorRoute(
                onNavigateBack = onNavigateBack
            )
        }
    }
}

