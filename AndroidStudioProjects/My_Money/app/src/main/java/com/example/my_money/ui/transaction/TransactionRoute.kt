package com.example.my_money.ui.transaction

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import com.example.my_money.data.UserSession
import kotlinx.coroutines.launch

// ============================================================================
// TransactionRoute
// ============================================================================
// 提供給 NavHost 呼叫的進入點，負責取得 ViewModel 並繫結 UI。
// 設計原理：
// 1. 由上層傳入導航事件，維持層級分離
// 2. 取得 ViewModel 實例並管理狀態
// 3. 處理 Android 特定 API（如 Toast、Context）
// ============================================================================
// 職責：
//  - 橋接 Navigation 層與 UI 層
//  - 取得 ViewModel 實例並管理狀態
//  - 處理 Android 特定 API
//  - 連接 ViewModel 狀態與 Screen 組件
// ============================================================================
/**
 * 新增/編輯交易路由入口
 * 
 * 功能：連接導航層與 TransactionScreen UI，管理 ViewModel
 * 設計原理：
 * 1. 取得 TransactionViewModel 實例（使用自定義 Factory）
 * 2. 連接 ViewModel 狀態與 Screen 組件
 * 3. 處理 Android 特定 API（Toast、Context）
 * 4. 保持 UI 層純淨，所有邏輯委託給 ViewModel
 * 
 * @param transactionId 要編輯的交易 ID（null 表示新增模式）
 * @param onNavigateBack 返回首頁的回呼函式（可選）
 * @param onCalculator 打開計算機的回呼函式（可選）
 * @param modifier Compose 修飾符，用於自定義佈局
 */
@Composable
fun TransactionRoute(
    transactionId: String? = null,
    onNavigateBack: (() -> Unit)? = null,
    onCalculator: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // 使用 UserSession 中的 userId 創建 ViewModel
    android.util.Log.d("TransactionRoute", "TransactionRoute 被調用 - UserSession.currentUserId: ${UserSession.currentUserId}")
    
    /** ViewModel 實例，使用自定義 Factory 傳入 userId 和 userAccount */
    val transactionViewModel: TransactionViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                android.util.Log.d("TransactionRoute", "創建 ViewModel - userId: ${UserSession.currentUserId}")
                // 傳入 userId（用於數據過濾），但在 ViewModel 中可以同時存儲帳號用於顯示
                return TransactionViewModel(userId = UserSession.currentUserId, userAccount = UserSession.currentUserAccount) as T
            }
        }
    )
    
    // Snackbar 狀態管理
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // 如果是編輯模式，載入交易資料
    LaunchedEffect(transactionId) {
        if (transactionId != null) {
            transactionViewModel.loadTransaction(transactionId)
        }
    }
    
    // 監聽錯誤訊息並顯示 Snackbar
    LaunchedEffect(transactionViewModel.uiState.error) {
        val error: String? = transactionViewModel.uiState.error
        if (error != null) {
            // 第一個協程：顯示 Snackbar
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = error,
                    duration = SnackbarDuration.Indefinite
                )
            }
            // 第二個協程：控制時間和清除錯誤
            scope.launch {
                kotlinx.coroutines.delay(2000) // 等待 2 秒
                snackbarHostState.currentSnackbarData?.dismiss()
                // 顯示後清除錯誤狀態
                transactionViewModel.clearError()
            }
        }
    }
    
    TransactionScreen(
        transactionUiState = transactionViewModel.uiState,
        snackbarHostState = snackbarHostState,
        onAmountChanged = { newValue: String ->
            transactionViewModel.onAmountChanged(newValue)
        },
        onTypeChanged = { newType ->
            transactionViewModel.onTypeChanged(newType)
        },
        onCategorySelected = { category ->
            transactionViewModel.onCategorySelected(category)
        },
        onAccountSelected = { account ->
            transactionViewModel.onAccountSelected(account)
        },
        onPaymentMethodChanged = { newMethod ->
            transactionViewModel.onPaymentMethodChanged(newMethod)
        },
        onStatusChanged = { newStatus ->
            transactionViewModel.onStatusChanged(newStatus)
        },
        onNotesChanged = { newNotes: String ->
            transactionViewModel.onNotesChanged(newNotes)
        },
        onDateChanged = { newDate: Long ->
            transactionViewModel.onDateChanged(newDate)
        },
        onSubmitClick = { onSuccess: () -> Unit ->
            val isEditing: Boolean = transactionId != null
            val successMessage: String = if (isEditing) "交易更新成功！" else "交易新增成功！"
            
            val onSubmitSuccess: () -> Unit = {
                // 第一個協程：顯示 Snackbar
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = successMessage,
                        duration = SnackbarDuration.Indefinite
                    )
                }
                // 第二個協程：控制時間和導航
                scope.launch {
                    kotlinx.coroutines.delay(1500) // 等待 1.5 秒
                    snackbarHostState.currentSnackbarData?.dismiss()
                    kotlinx.coroutines.delay(500) // 等待 0.5 秒確保關閉動畫完成
                    onSuccess()
                }
            }
            
            transactionViewModel.onSubmitClick(onSubmitSuccess)
        },
        onNavigateBack = onNavigateBack,
        onCalculator = onCalculator,
        modifier = modifier
    )
}
