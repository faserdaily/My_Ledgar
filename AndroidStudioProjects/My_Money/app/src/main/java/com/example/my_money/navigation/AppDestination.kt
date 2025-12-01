package com.example.my_money.navigation

// ============================================================================
// AppDestination
// ============================================================================
// 以 sealed class 定義所有畫面 Route，集中管理路由字串並保留擴充彈性。
// ============================================================================
// 主要路由：
//  - `Login` - 登入畫面路由（"login"）
//  - `Register` - 註冊畫面路由（"register"）
//  - `ForgotPassword` - 重設密碼畫面路由（"forgot_password"）
//  - `Calculator` - 計算器畫面路由（"calculator"）
//  - `Home` - 主頁面路由（"home"）
//  - `Statistics` - 統計頁面路由（"statistics"）
//  - `Budget` - 預算頁面路由（"budget"）
//  - `Settings` - 設定頁面路由（"settings"）
//  - `Transaction` - 交易頁面路由（"transaction"）
// ===========================================================================
sealed class AppDestination(val route: String) {
    // 認證相關
    data object Login : AppDestination("login")
    data object Register : AppDestination("register")
    data object ForgotPassword : AppDestination("forgot_password")
    
    // 主功能
    data object Home : AppDestination("home") {
        val routeWithArgs = route
    }
    data object Statistics : AppDestination("statistics")
    data object Budget : AppDestination("budget")
    data object Settings : AppDestination("settings")
    
    // 工具
    data object Calculator : AppDestination("calculator")
    
    // 帳戶相關
    data object Account : AppDestination("account")
    
    // 交易相關
    data object Transaction : AppDestination("transaction") {
        // 帶參數的路由（用於編輯交易）
        fun routeWithTransactionId(transactionId: String): String {
            return "$route/$transactionId"
        }
    }
    
    companion object {
        // 定義需要登入才能訪問的頁面
        val authenticatedRoutes = listOf(
            Home.route,
            Statistics.route,
            Budget.route,
            Settings.route,
            Account.route,
            Transaction.route,
            Calculator.route
        )
    }
}

