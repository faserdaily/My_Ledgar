package com.example.my_money.ui.calculator

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CalculatorRoute(
    onNavigateBack: () -> Unit,
    viewModel: CalculatorViewModel = viewModel()
) {
    Calculator(
        modifier = Modifier.fillMaxSize(),
        viewModel = viewModel
    )
}

