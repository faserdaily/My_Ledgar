package com.example.my_money.ui.transaction

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import android.content.Context
import android.widget.Toast
import com.example.my_money.data.UserSession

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
 * 新增交易路由入口
 * 
 * 功能：連接導航層與 TransactionScreen UI，管理 ViewModel
 * 設計原理：
 * 1. 取得 TransactionViewModel 實例（使用自定義 Factory）
 * 2. 連接 ViewModel 狀態與 Screen 組件
 * 3. 處理 Android 特定 API（Toast、Context）
 * 4. 保持 UI 層純淨，所有邏輯委託給 ViewModel
 * 
 * @param onNavigateBack 返回首頁的回呼函式（可選）
 * @param onCalculator 打開計算機的回呼函式（可選）
 * @param modifier Compose 修飾符，用於自定義佈局
 */
@Composable
fun TransactionRoute(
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
    
    /** UI 狀態（包含表單數據、驗證錯誤、加載狀態等） */
    val uiState: TransactionUiState = transactionViewModel.uiState
    
    /** Android Context，用於顯示 Toast 通知 */
    val context: Context = LocalContext.current
    
    TransactionScreen(
        uiState = uiState,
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
            val onSubmitSuccess: () -> Unit = {
                Toast.makeText(context, "交易新增成功！", Toast.LENGTH_SHORT).show()
                onSuccess()
            }
            
            transactionViewModel.onSubmitClick(onSubmitSuccess)
        },
        onNavigateBack = onNavigateBack,
        onCalculator = onCalculator,
        modifier = modifier
    )
}
