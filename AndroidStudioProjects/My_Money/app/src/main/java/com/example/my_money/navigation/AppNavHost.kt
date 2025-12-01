package com.example.my_money.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.my_money.data.UserSession
import com.example.my_money.ui.account.AccountRoute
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
            val onLogin: () -> Unit = {
                navController.navigate(AppDestination.Home.route) {
                    // 清除登入畫面，避免使用者按返回鍵回到登入頁
                    popUpTo(AppDestination.Login.route) {
                        inclusive = true
                    }
                }
            }
            val onRegister: () -> Unit = {
                navController.navigate(AppDestination.Register.route)
            }
            val onCalculator: () -> Unit = {
                navController.navigate(AppDestination.Calculator.route)
            }
            
            LoginRoute(
                onLogin = onLogin,
                onRegister = onRegister,
                onCalculator = onCalculator
            )
        }

        composable(AppDestination.Register.route) {
            val onNavigateBack: () -> Unit = {
                // 註冊成功後導航到首頁（已自動登入）
                navController.navigate(AppDestination.Home.route) {
                    popUpTo(AppDestination.Login.route) {
                        inclusive = false
                    }
                }
            }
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
            val onNavigateToDetails: () -> Unit = {
                // TODO: 導航到明細頁面
            }
            val onNavigateToAccount: () -> Unit = {
                navController.navigate(AppDestination.Account.route)
            }
            val onNavigateToAddTransaction: () -> Unit = {
                navController.navigate(AppDestination.Transaction.route)
            }
            val onNavigateToEditTransaction: (String) -> Unit = { transactionId: String ->
                navController.navigate(AppDestination.Transaction.routeWithTransactionId(transactionId))
            }
            val onNavigateToChart: () -> Unit = {
                // TODO: 導航到圖表頁面
            }
            val onSignOut: () -> Unit = {
                // 清除當前用戶會話
                UserSession.clearCurrentUser()
                navController.navigate(AppDestination.Login.route) {
                    // 清除所有畫面，回到登入頁
                    popUpTo(0) {
                        inclusive = true
                    }
                }
            }
            
            HomeRoute(
                onNavigateToDetails = onNavigateToDetails,
                onNavigateToAccount = onNavigateToAccount,
                onNavigateToAddTransaction = onNavigateToAddTransaction,
                onNavigateToEditTransaction = onNavigateToEditTransaction,
                onNavigateToChart = onNavigateToChart,
                onSignOut = onSignOut
            )
        }

        composable(AppDestination.Transaction.route) {
            val onNavigateBack: () -> Unit = {
                navController.popBackStack()
            }
            
            val onCalculator: () -> Unit = {
                navController.navigate(AppDestination.Calculator.route)
            }
            
            TransactionRoute(
                transactionId = null,
                onNavigateBack = onNavigateBack,
                onCalculator = onCalculator
            )
        }
        
        // 帶參數的交易路由（編輯模式）
        composable(
            route = "${AppDestination.Transaction.route}/{transactionId}",
            arguments = listOf(
                navArgument("transactionId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val transactionId: String? = backStackEntry.arguments?.getString("transactionId")
            
            val onNavigateBack: () -> Unit = {
                navController.popBackStack()
            }
            
            val onCalculator: () -> Unit = {
                navController.navigate(AppDestination.Calculator.route)
            }
            
            TransactionRoute(
                transactionId = transactionId,
                onNavigateBack = onNavigateBack,
                onCalculator = onCalculator
            )
        }

        composable(AppDestination.Account.route) {
            val onNavigateBack: () -> Unit = {
                navController.popBackStack()
            }
            
            AccountRoute(
                onNavigateBack = onNavigateBack
            )
        }
    }
}

