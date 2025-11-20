package com.example.my_money.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.my_money.Logger
import com.example.my_money.ui.calculator.CalculatorRoute
import com.example.my_money.ui.home.HomeRoute
import com.example.my_money.ui.login.LoginRoute
import com.example.my_money.ui.register.RegisterRoute
import com.example.my_money.ui.transaction.TransactionRoute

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
                Logger.log("【導航層】onLogin 回呼被觸發 - 準備導航到主畫面", tag = "LoginFlow_AppNavHost")
                Logger.log("【導航層】執行 navController.navigate(\"${AppDestination.Home.route}\")", tag = "LoginFlow_AppNavHost")
                navController.navigate(AppDestination.Home.route) {
                    // 清除登入畫面，避免使用者按返回鍵回到登入頁
                    popUpTo(AppDestination.Login.route) {
                        inclusive = true
                    }
                }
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

        composable(AppDestination.Home.route) {
            Logger.log("【導航層】AppNavHost composable(Home) 被呼叫 - 路由: \"${AppDestination.Home.route}\"", tag = "HomeFlow_AppNavHost")
            
            val onNavigateToDetails: () -> Unit = {
                Logger.log("【導航層】onNavigateToDetails 回呼被觸發（目前為 TODO）", tag = "HomeFlow_AppNavHost")
                // TODO: 導航到明細頁面
            }
            val onNavigateToAddTransaction: () -> Unit = {
                Logger.log("【導航層】onNavigateToAddTransaction 回呼被觸發 - 準備導航到新增交易頁面", tag = "HomeFlow_AppNavHost")
                Logger.log("【導航層】執行 navController.navigate(\"${AppDestination.Transaction.route}\")", tag = "HomeFlow_AppNavHost")
                navController.navigate(AppDestination.Transaction.route)
            }
            val onNavigateToChart: () -> Unit = {
                Logger.log("【導航層】onNavigateToChart 回呼被觸發（目前為 TODO）", tag = "HomeFlow_AppNavHost")
                // TODO: 導航到圖表頁面
            }
            val onSignOut: () -> Unit = {
                Logger.log("【導航層】onSignOut 回呼被觸發 - 準備導航回登入畫面", tag = "HomeFlow_AppNavHost")
                navController.navigate(AppDestination.Login.route) {
                    // 清除所有畫面，回到登入頁
                    popUpTo(0) {
                        inclusive = true
                    }
                }
            }
            
            HomeRoute(
                onNavigateToDetails = onNavigateToDetails,
                onNavigateToAddTransaction = onNavigateToAddTransaction,
                onNavigateToChart = onNavigateToChart,
                onSignOut = onSignOut
            )
        }

        composable(AppDestination.Transaction.route) {
            Logger.log("【導航層】AppNavHost composable(Transaction) 被呼叫 - 路由: \"${AppDestination.Transaction.route}\"", tag = "TransactionFlow_AppNavHost")
            
            val onNavigateBack: () -> Unit = {
                Logger.log("【導航層】onNavigateBack 回呼被觸發 - 返回主頁面", tag = "TransactionFlow_AppNavHost")
                navController.popBackStack()
            }
            
            TransactionRoute(
                onNavigateBack = onNavigateBack
            )
        }
    }
}

