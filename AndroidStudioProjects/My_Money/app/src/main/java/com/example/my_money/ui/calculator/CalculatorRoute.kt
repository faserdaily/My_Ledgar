package com.example.my_money.ui.calculator

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import kotlinx.coroutines.launch

@Composable
fun CalculatorRoute(
    onNavigateBack: () -> Unit,
    calculatorViewModel: CalculatorViewModel = viewModel()
) {
    val context = LocalContext.current
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val onNavigateBackWithResult: () -> Unit = {
        val resultText: String = calculatorViewModel.uiState.result

        val clipboardManager: ClipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData: ClipData = ClipData.newPlainText("計算結果", resultText)
        clipboardManager.setPrimaryClip(clipData)

        scope.launch {
            snackbarHostState.showSnackbar(
                message = "已複製計算結果：$resultText",
                duration = SnackbarDuration.Indefinite
            )
        }

        scope.launch {
            kotlinx.coroutines.delay(1500)
            snackbarHostState.currentSnackbarData?.dismiss()
            kotlinx.coroutines.delay(500)
            onNavigateBack()
        }
    }

    Calculator(
        modifier = Modifier.fillMaxSize(),
        calculatorViewModel = calculatorViewModel,
        snackbarHostState = snackbarHostState,
        onNavigateBack = onNavigateBackWithResult
    )
}
