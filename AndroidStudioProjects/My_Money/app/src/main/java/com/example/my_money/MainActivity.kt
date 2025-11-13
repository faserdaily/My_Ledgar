package com.example.my_money

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.my_money.navigation.AppDestination
import com.example.my_money.navigation.AppNavHost
import com.example.my_money.ui.theme.My_MoneyTheme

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

@Composable
fun MyMoneyApp() {
    val navController: NavController = rememberNavController()  // NavController：導航控制器，管理畫面導航
    AppNavHost(
        navController = navController,
        startDestination = AppDestination.Login
    )
}

@Preview(showBackground = true)
@Composable
fun MyMoneyAppPreview() {
    My_MoneyTheme {
        MyMoneyApp()
    }
}