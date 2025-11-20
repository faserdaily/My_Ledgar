package com.example.my_money.ui.transaction

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import android.content.Context
import android.widget.Toast
import com.example.my_money.Logger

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
// 新增交易路由入口
// 功能：連接導航層與 TransactionScreen UI，管理 ViewModel
// 原理：
// 1. 取得 TransactionViewModel 實例
// 2. 連接 ViewModel 狀態與 Screen 組件
// 3. 處理 Toast 通知和成功回呼
// 4. 保持 UI 層純淨
@Composable
fun TransactionRoute(
    onNavigateBack: (() -> Unit)? = null,
    viewModel: TransactionViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    Logger.log("【橋接層】TransactionRoute 重新組合（Recomposition）", tag = "TransactionFlow_TransactionRoute")
    
    val uiState: TransactionUiState = viewModel.uiState
    val context: Context = LocalContext.current
    
    TransactionScreen(
        uiState = uiState,
        onAmountChanged = { newValue: String ->
            Logger.log("【橋接層】接收金額變化: \"$newValue\" → 傳遞給 ViewModel", tag = "TransactionFlow_TransactionRoute")
            viewModel.onAmountChanged(newValue)
        },
        onTypeChanged = { newType ->
            Logger.log("【橋接層】接收交易類型變化 → 傳遞給 ViewModel", tag = "TransactionFlow_TransactionRoute")
            viewModel.onTypeChanged(newType)
        },
        onCategorySelected = { category ->
            Logger.log("【橋接層】接收類別選擇: ${category.name} → 傳遞給 ViewModel", tag = "TransactionFlow_TransactionRoute")
            viewModel.onCategorySelected(category)
        },
        onPaymentMethodChanged = { newMethod ->
            Logger.log("【橋接層】接收付款方式變化 → 傳遞給 ViewModel", tag = "TransactionFlow_TransactionRoute")
            viewModel.onPaymentMethodChanged(newMethod)
        },
        onStatusChanged = { newStatus ->
            Logger.log("【橋接層】接收交易狀態變化 → 傳遞給 ViewModel", tag = "TransactionFlow_TransactionRoute")
            viewModel.onStatusChanged(newStatus)
        },
        onNotesChanged = { newNotes: String ->
            Logger.log("【橋接層】接收備註變化 → 傳遞給 ViewModel", tag = "TransactionFlow_TransactionRoute")
            viewModel.onNotesChanged(newNotes)
        },
        onDateChanged = { newDate: Long ->
            Logger.log("【橋接層】接收日期變化 → 傳遞給 ViewModel", tag = "TransactionFlow_TransactionRoute")
            viewModel.onDateChanged(newDate)
        },
        onSubmitClick = { onSuccess: () -> Unit ->
            Logger.log("【橋接層】接收提交點擊事件 → 準備呼叫 ViewModel.onSubmitClick", tag = "TransactionFlow_TransactionRoute")
            
            val onSubmitSuccess: () -> Unit = {
                Logger.log("【橋接層】交易新增成功回呼被觸發", tag = "TransactionFlow_TransactionRoute")
                Toast.makeText(context, "交易新增成功！", Toast.LENGTH_SHORT).show()
                Logger.log("【橋接層】顯示 Toast: \"交易新增成功！\"", tag = "TransactionFlow_TransactionRoute")
                onSuccess()
            }
            
            viewModel.onSubmitClick(onSubmitSuccess)
        },
        onNavigateBack = onNavigateBack,
        modifier = modifier
    )
}
