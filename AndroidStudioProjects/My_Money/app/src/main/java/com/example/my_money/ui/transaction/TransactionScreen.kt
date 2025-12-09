package com.example.my_money.ui.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.my_money.data.models.Account
import com.example.my_money.data.models.Category
import com.example.my_money.data.models.PaymentMethod
import com.example.my_money.data.models.TransactionStatus
import com.example.my_money.data.models.TransactionType
import com.example.my_money.ui.theme.My_MoneyTheme

// ============================================================================
// TransactionScreen
// ============================================================================
// 新增/編輯交易頁面 UI 組件
// 設計原理：
// 1. 使用 Scaffold 提供頂部導航欄和 Snackbar 支援
// 2. LazyColumn 管理表單欄位，支援滾動
// 3. 分離必填和選填欄位，提升 UX
// 4. 所有事件透過回呼傳遞，保持組件純淨
// 5. 支援新增和編輯兩種模式
// ============================================================================
// 主要 Composable：
//  - `TransactionScreen()` - 交易表單主組件
//  - `TransactionFormField()` - 表單欄位組件（private）
//  - `TransactionDropdownField()` - 下拉選單欄位組件（private）
// ============================================================================

// 樣式常數
private val TransactionBackgroundColor: Color = Color(0xFFECDABF)
private val FormPadding: Int = 16
private val SectionSpacing: Int = 16
private val FieldSpacing: Int = 12
private val LabelFontSize: Int = 16  // 標籤字體大小（適合老年用戶）
private val ButtonFontSize: Int = 16  // 按鈕字體大小

@OptIn(ExperimentalMaterial3Api::class)
/**
 * 新增/編輯交易的主要 UI 組件
 * 
 * @param transactionUiState TransactionViewModel 的 UI 狀態（包含表單數據、驗證錯誤、加載狀態等）
 * @param snackbarHostState Snackbar 狀態管理
 * @param onAmountChanged 金額變更回呼（參數：新金額字符串）
 * @param onTypeChanged 交易類型變更回呼（參數：新交易類型）
 * @param onCategorySelected 分類選擇回呼（參數：選中的分類）
 * @param onAccountSelected 帳戶選擇回呼（參數：選中的帳戶）
 * @param onPaymentMethodChanged 付款方式變更回呼（參數：新付款方式）
 * @param onStatusChanged 交易狀態變更回呼（參數：新交易狀態）
 * @param onNotesChanged 備註變更回呼（參數：新備註文本）
 * @param onDateChanged 日期變更回呼（參數：新日期時間戳）
 * @param onSubmitClick 提交按鈕點擊回呼（參數：成功回呼函式）
 * @param onNavigateBack 返回按鈕點擊回呼（可選）
 * @param onCalculator 計算機按鈕點擊回呼（可選）
 * @param modifier Compose 修飾符，用於自定義佈局
 */
@Composable
fun TransactionScreen(
    transactionUiState: TransactionUiState,
    snackbarHostState: SnackbarHostState,
    onAmountChanged: (String) -> Unit,
    onTypeChanged: (TransactionType) -> Unit,
    onCategorySelected: (Category) -> Unit,
    onAccountSelected: (Account) -> Unit,
    onPaymentMethodChanged: (PaymentMethod) -> Unit,
    onStatusChanged: (TransactionStatus) -> Unit,
    onNotesChanged: (String) -> Unit,
    onDateChanged: (Long) -> Unit,
    onSubmitClick: (() -> Unit) -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    onCalculator: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            if (onNavigateBack != null) {
                TopAppBar(
                    title = { Text(if (transactionUiState.editingTransactionId != null) "編輯交易" else "新增交易") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "返回"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = TransactionBackgroundColor
                    )
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = TransactionBackgroundColor
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(TransactionBackgroundColor)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(FormPadding.dp),
                verticalArrangement = Arrangement.spacedBy(SectionSpacing.dp)
            ) {
                // 必填欄位區域
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "必填欄位",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        )
                        
                        if (onCalculator != null) {
                            IconButton(
                                onClick = onCalculator
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "計算機",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                
                // 金額欄位
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(FieldSpacing.dp)
                    ) {
                        OutlinedTextField(
                            value = transactionUiState.amount,
                            onValueChange = onAmountChanged,
                            label = { Text("金額 *", fontSize = LabelFontSize.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            isError = transactionUiState.amountError != null,
                            singleLine = true,
                            textStyle = androidx.compose.material3.LocalTextStyle.current.copy(fontSize = 16.sp)
                        )
                        if (transactionUiState.amountError != null) {
                            Text(
                                text = transactionUiState.amountError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                
                // 交易類型選擇
                item {
                    TransactionTypeSelector(
                        selectedType = transactionUiState.type,
                        onTypeChanged = onTypeChanged
                    )
                }
                
                // 類別選擇
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(FieldSpacing.dp)
                    ) {
                        CategorySelector(
                            selectedCategory = transactionUiState.selectedCategory,
                            categories = transactionUiState.categories,
                            onCategorySelected = onCategorySelected
                        )
                        if (transactionUiState.categoryError != null) {
                            Text(
                                text = transactionUiState.categoryError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                
                // 帳戶選擇（必填欄位）
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(FieldSpacing.dp)
                    ) {
                        AccountSelector(
                            selectedAccount = transactionUiState.selectedAccount,
                            accounts = transactionUiState.availableAccounts,
                            onAccountSelected = onAccountSelected
                        )
                        if (transactionUiState.accountError != null) {
                            Text(
                                text = transactionUiState.accountError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                
                // 支出方式（必填欄位）
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(FieldSpacing.dp)
                    ) {
                        PaymentMethodSelector(
                            selectedMethod = transactionUiState.paymentMethod,
                            transactionType = transactionUiState.type,
                            availableMethods = transactionUiState.availablePaymentMethods,
                            onMethodChanged = onPaymentMethodChanged
                        )
                        if (transactionUiState.paymentMethodError != null) {
                            Text(
                                text = transactionUiState.paymentMethodError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                
                // 選填欄位區域
                item {
                    Spacer(modifier = Modifier.height(SectionSpacing.dp))
                    Text(
                        text = "選填欄位",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    )
                }
                
                // 交易狀態
                item {
                    TransactionStatusSelector(
                        selectedStatus = transactionUiState.status,
                        paymentMethod = transactionUiState.paymentMethod,
                        onStatusChanged = onStatusChanged
                    )
                }
                
                // 備註
                item {
                    OutlinedTextField(
                        value = transactionUiState.notes,
                        onValueChange = onNotesChanged,
                        label = { Text("備註", fontSize = LabelFontSize.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        maxLines = 4,
                        textStyle = androidx.compose.material3.LocalTextStyle.current.copy(fontSize = 16.sp)
                    )
                }
                
                // 錯誤訊息
                if (transactionUiState.error != null) {
                    item {
                        Text(
                            text = transactionUiState.error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(12.dp)
                        )
                    }
                }
                
                // 提交按鈕
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onNavigateBack ?: {},
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("取消", fontSize = ButtonFontSize.sp)
                        }
                        
                        Button(
                            onClick = { onSubmitClick { onNavigateBack?.invoke() } },
                            enabled = !transactionUiState.isSaving,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD4A574)
                            )
                        ) {
                            Text(
                                text = if (transactionUiState.isSaving) "保存中..." else "保存",
                                fontWeight = FontWeight.Bold,
                                fontSize = ButtonFontSize.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 交易類型選擇器子組件
 * 
 * 功能：顯示交易類型的按鈕組（收入/支出），用戶可點擊切換
 * 
 * @param selectedType 當前選中的交易類型
 * @param onTypeChanged 類型變更回呼（參數：新交易類型）
 * @param modifier Compose 修飾符，用於自定義佈局
 */
@Composable
private fun TransactionTypeSelector(
    selectedType: TransactionType,
    onTypeChanged: (TransactionType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FieldSpacing.dp)
    ) {
        Text(
            text = "交易類型 *",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TransactionType.values().forEach { type: TransactionType ->
                val isSelected: Boolean = selectedType == type
                
                if (isSelected) {
                    Button(
                        onClick = { onTypeChanged(type) },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD4A574)
                        )
                    ) {
                        Text(
                            text = type.description.split("：")[0],
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = { onTypeChanged(type) },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = type.description.split("：")[0],
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * 分類選擇器子組件
 * 
 * 功能：顯示分類下拉菜單，用戶可選擇交易分類
 * 
 * @param selectedCategory 當前選中的分類（null 表示未選擇）
 * @param categories 可用的分類列表
 * @param onCategorySelected 分類選擇回呼（參數：選中的分類）
 * @param modifier Compose 修飾符，用於自定義佈局
 */
@Composable
private fun CategorySelector(
    selectedCategory: Category?,
    categories: List<Category>,
    onCategorySelected: (Category) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded: Boolean by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FieldSpacing.dp)
    ) {
        Text(
            text = "類別 *",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = LabelFontSize.sp
            )
        )
        
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selectedCategory?.name ?: "請選擇類別",
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Start
                )
            }
            
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                categories.forEach { category: Category ->
                    DropdownMenuItem(
                        text = { Text(category.name) },
                        onClick = {
                            onCategorySelected(category)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

/**
 * 付款方式選擇器子組件
 * 
 * 功能：顯示付款方式下拉菜單，根據交易類型動態調整標籤文字
 * 
 * @param selectedMethod 當前選中的付款方式
 * @param transactionType 交易類型（用於調整標籤文字：支出方式/收入方式）
 * @param availableMethods 可用的付款方式列表
 * @param onMethodChanged 付款方式變更回呼（參數：新付款方式）
 * @param modifier Compose 修飾符，用於自定義佈局
 */
@Composable
private fun PaymentMethodSelector(
    selectedMethod: PaymentMethod,
    transactionType: TransactionType,
    availableMethods: List<PaymentMethod> = PaymentMethod.values(),
    onMethodChanged: (PaymentMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded: Boolean by remember { mutableStateOf(false) }
    
    // 根據交易類型返回動態顯示文字
    fun getMethodLabel(method: PaymentMethod): String {
        val baseLabel: String = method.description.split("（")[0]
        return when (transactionType) {
            TransactionType.Expense -> baseLabel.replace("付款", "")
            TransactionType.Income -> baseLabel.replace("付款", "")
        }
    }
    
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FieldSpacing.dp)
    ) {
        val methodLabel: String = when (transactionType) {
            TransactionType.Expense -> "支出方式"
            TransactionType.Income -> "收入方式"
        }
        
        Text(
            text = "$methodLabel *",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = LabelFontSize.sp
            )
        )
        
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = getMethodLabel(selectedMethod),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Start
                )
            }
            
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                availableMethods.forEach { method: PaymentMethod ->
                    DropdownMenuItem(
                        text = { Text(getMethodLabel(method)) },
                        onClick = {
                            onMethodChanged(method)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

/**
 * 交易狀態選擇器子組件
 * 
 * 功能：顯示交易狀態下拉菜單，根據付款方式動態過濾可用狀態
 * 
 * @param selectedStatus 當前選中的交易狀態
 * @param paymentMethod 付款方式（用於過濾可用狀態）
 * @param onStatusChanged 交易狀態變更回呼（參數：新交易狀態）
 * @param modifier Compose 修飾符，用於自定義佈局
 */
@Composable
private fun TransactionStatusSelector(
    selectedStatus: TransactionStatus,
    paymentMethod: PaymentMethod,
    onStatusChanged: (TransactionStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded: Boolean by remember { mutableStateOf(false) }
    
    // 根據付款方式取得可用的交易狀態
    val availableStatuses: List<TransactionStatus> = TransactionUiState.getAvailableStatusesByPaymentMethod(paymentMethod)
    
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FieldSpacing.dp)
    ) {
        Text(
            text = "交易狀態",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = LabelFontSize.sp
            )
        )
        
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selectedStatus.description.split("：")[0],
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Start
                )
            }
            
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                availableStatuses.forEach { status: TransactionStatus ->
                    DropdownMenuItem(
                        text = { Text(status.description) },
                        onClick = {
                            onStatusChanged(status)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

/**
 * 帳戶選擇器子組件
 * 
 * 功能：顯示帳戶下拉菜單，用戶可選擇交易所屬帳戶
 * 
 * @param selectedAccount 當前選中的帳戶（null 表示未選擇）
 * @param accounts 可用的帳戶列表
 * @param onAccountSelected 帳戶選擇回呼（參數：選中的帳戶）
 * @param modifier Compose 修飾符，用於自定義佈局
 */
@Composable
private fun AccountSelector(
    selectedAccount: Account?,
    accounts: List<Account>,
    onAccountSelected: (Account) -> Unit,
    modifier: Modifier = Modifier
) {
    val hasAccounts: Boolean = accounts.isNotEmpty()
    var expanded: Boolean by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FieldSpacing.dp)
    ) {
        Text(
            text = "帳戶 *",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = LabelFontSize.sp
            )
        )
        
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = { 
                    if (hasAccounts) {
                        expanded = !expanded
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = hasAccounts
            ) {
                Text(
                    text = if (hasAccounts) {
                        selectedAccount?.name ?: "請選擇帳戶"
                    } else {
                        "無可用帳戶"
                    },
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Start
                )
            }
            
            if (hasAccounts) {
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    accounts.forEach { account: Account ->
                        DropdownMenuItem(
                            text = { Text(account.name) },
                            onClick = {
                                onAccountSelected(account)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "交易新增畫面")
// ============================================================================
// TransactionScreen
// ============================================================================
// 新增交易的主要 UI 組件
// 設計原理：
// 1. 使用 Scaffold 提供頂部導航欄
// 2. LazyColumn 管理表單欄位，支援滾動
// 3. 分離必填和選填欄位，提升 UX
// 4. 所有事件透過回呼傳遞，保持組件純淨
// ============================================================================
@Composable
private fun TransactionScreenPreview() {
    My_MoneyTheme {
        TransactionScreen(
            transactionUiState = TransactionUiState(),
            snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() },
            onAmountChanged = {},
            onTypeChanged = {},
            onCategorySelected = {},
            onAccountSelected = {},
            onPaymentMethodChanged = {},
            onStatusChanged = {},
            onNotesChanged = {},
            onDateChanged = {},
            onSubmitClick = {}
        )
    }
}
