package com.example.my_money.navigation

// ============================================================================
// AppDestination
// ============================================================================
// 以 sealed class 定義所有畫面 Route，集中管理路由字串並保留擴充彈性。
// ============================================================================
sealed class AppDestination(val route: String) {
    data object Login : AppDestination("login")
    data object Register : AppDestination("register")
    data object ForgotPassword : AppDestination("forgot_password")
    // 未來可在此新增主畫面、報表等頁面
}

