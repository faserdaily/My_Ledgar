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

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: AppDestination = AppDestination.Login,
    modifier: Modifier = Modifier
) {

    val startDestinationRoute: String = startDestination.route

    NavHost(
        navController = navController,
        startDestination = startDestinationRoute,
        modifier = modifier
    ) {
        composable(AppDestination.Login.route) {
            val onLogin: () -> Unit = {
                navController.navigate(AppDestination.Home.route) {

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

            }
            val onSignOut: () -> Unit = {

                UserSession.clearCurrentUser()
                navController.navigate(AppDestination.Login.route) {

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
