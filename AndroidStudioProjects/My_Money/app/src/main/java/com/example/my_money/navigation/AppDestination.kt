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
// ============================================================================
sealed class AppDestination(val route: String) {
    data object Login : AppDestination("login")
    data object Register : AppDestination("register")
    data object ForgotPassword : AppDestination("forgot_password")
    data object Calculator : AppDestination("calculator")
    // 未來可在此新增主畫面、報表等頁面
}

