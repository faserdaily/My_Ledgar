package com.example.my_money

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.my_money.navigation.AppDestination
import com.example.my_money.navigation.AppNavHost
import com.example.my_money.ui.theme.My_MoneyTheme

// ============================================================================
// MainActivity
// ============================================================================
// 應用程式的進入點，負責建立 Compose 界面與導航容器。
// 設計原理：
// 1. enableEdgeToEdge() 讓內容延伸至狀態列，符合現代 Material Design
// 2. setContent 內使用 My_MoneyTheme + MyMoneyApp()，將樣式與結構分離
// 3. 未在此處保留任何業務邏輯，維持 Activity 只負責生命周期與設定主 UI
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

// ============================================================================
// MyMoneyApp
// ============================================================================
// 主要的 Compose 結構，建立 NavController 後交由 AppNavHost 管理各頁面。
// 設計原理：
// 1. NavController 為 rememberNavController()，確保配置變更時狀態保留
// 2. startDestination 交由參數指定，未來可依登入狀態切換至不同頁面
// ============================================================================
@Composable
fun MyMoneyApp() {
    val navController = rememberNavController()
    AppNavHost(
        navController = navController,
        startDestination = AppDestination.Login
    )
}

// ============================================================================
// 預覽 (MyMoneyAppPreview)
// ============================================================================
// 於 Android Studio Preview 顯示主畫面，方便設計時快速檢視 UI。
// ============================================================================
@Preview(showBackground = true)
@Composable
fun MyMoneyAppPreview() {
    My_MoneyTheme {
        MyMoneyApp()
    }
}