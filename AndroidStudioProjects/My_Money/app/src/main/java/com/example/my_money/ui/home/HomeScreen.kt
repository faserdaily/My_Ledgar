package com.example.my_money.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.my_money.R
import com.example.my_money.data.models.PaymentMethod
import com.example.my_money.data.models.Transaction
import com.example.my_money.data.models.TransactionStatus
import com.example.my_money.data.models.TransactionType
import com.example.my_money.ui.theme.My_MoneyTheme
import com.example.my_money.utils.DateUtils
import kotlinx.coroutines.launch

// ============================================================================
// HomeScreen
// ============================================================================
// 應用主頁面 UI 組件
// 設計原理：
// 1. 使用 zen_art 背景圖片營造禪風氛圍
// 2. Scaffold 提供頂部導航欄和底部導航欄
// 3. 頂部導航欄包含登出功能
// 4. 底部導航欄提供主要功能：帳戶、明細、新增交易
// 5. 中央顯示交易列表或歡迎訊息
// 6. 支援交易篩選功能（帳戶、類型、分類）
// 7. 支援長按刪除交易功能
// ============================================================================
// 主要 Composable：
//  - `HomeScreen()` - 主頁面 UI 組件
//  - `TransactionCard()` - 交易卡片組件
//  - `FilterDropdownBar()` - 篩選下拉選單欄組件（private）
//  - `FilterDropdown()` - 單個篩選下拉選單組件（private）
// ============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeTransactions: List<Transaction> = emptyList(),  // HomeViewModel 的交易列表
    snackbarHostState: SnackbarHostState,                // Snackbar 狀態管理
    getCategoryName: (String) -> String = { it },  // 根據 categoryId 取得分類名稱的函數
    accounts: List<com.example.my_money.data.models.Account> = emptyList(),  // 帳戶列表
    categories: List<com.example.my_money.data.models.Category> = emptyList(),  // 分類列表（已根據交易類型過濾）
    filterAccountId: String? = null,  // 當前篩選的帳戶 ID（null = 全部）
    filterCategoryId: String? = null,  // 當前篩選的分類 ID（null = 全部）
    filterType: TransactionType? = null,  // 當前篩選類型（null = 全部）
    onFilterAccountChanged: (String?) -> Unit = {},  // 帳戶篩選變更回呼
    onFilterCategoryChanged: (String?) -> Unit = {},  // 分類篩選變更回呼
    onFilterTypeChanged: (TransactionType?) -> Unit = {},  // 交易類型篩選變更回呼
    onNavigateToDetails: () -> Unit = {},
    onNavigateToAccount: () -> Unit = {},
    onNavigateToAddTransaction: () -> Unit = {},
    onNavigateToEditTransaction: (String) -> Unit = {},  // 導航到編輯交易頁面（參數：交易 ID）
    onNavigateToChart: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onDeleteTransaction: (String) -> Unit = {}  // 刪除交易回呼（參數：交易 ID）
) {
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var transactionToDelete: String? by remember { mutableStateOf(null) }
    var setMainTextColor = Color(0xFF6F6B61)
    var setMainColor = Color(0xFFEFDCB2)
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // 背景圖
        Image(
            painter = painterResource(id = R.drawable.zen_art),
            contentDescription = "背景圖",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "我的記帳本",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = setMainTextColor
                            )
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = setMainColor,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    actions = {
                        // 測試 Snackbar 按鈕（暫時註解掉）
                        // IconButton(
                        //     onClick = {
                        //         // 第一個協程：顯示 Snackbar
                        //         scope.launch {
                        //             snackbarHostState.showSnackbar(
                        //                 message = "✅ 這是成功訊息的 Snackbar 測試！",
                        //                 duration = SnackbarDuration.Indefinite
                        //             )
                        //         }
                        //         // 第二個協程：控制時間
                        //         scope.launch {
                        //             kotlinx.coroutines.delay(1500) // 等待 1.5 秒
                        //             snackbarHostState.currentSnackbarData?.dismiss()
                        //         }
                        //     }
                        // ) {
                        //     Icon(
                        //         imageVector = Icons.Filled.CheckCircle,
                        //         contentDescription = "測試成功 Snackbar",
                        //         tint = Color(0xFF4CAF50) // 綠色表示成功
                        //     )
                        // }
                        // IconButton(
                        //     onClick = {
                        //         // 第一個協程：顯示 Snackbar
                        //         scope.launch {
                        //             snackbarHostState.showSnackbar(
                        //                 message = "❌ 這是錯誤訊息的 Snackbar 測試！",
                        //                 duration = SnackbarDuration.Indefinite
                        //             )
                        //         }
                        //         // 第二個協程：控制時間
                        //         scope.launch {
                        //             kotlinx.coroutines.delay(2000) // 等待 2 秒
                        //             snackbarHostState.currentSnackbarData?.dismiss()
                        //         }
                        //     }
                        // ) {
                        //     Icon(
                        //         imageVector = Icons.Filled.Error,
                        //         contentDescription = "測試錯誤 Snackbar",
                        //         tint = Color(0xFFE53935) // 紅色表示錯誤
                        //     )
                        // }
                        IconButton(onClick = { showMenu = !showMenu }) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = "更多選項",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                        ) {
                            // 測試 Snackbar 選項（暫時註解掉）
                            // DropdownMenuItem(
                            //     text = {
                            //         Text(
                            //             "測試 Snackbar（成功）",
                            //             color = MaterialTheme.colorScheme.onSurface
                            //         )
                            //     },
                            //     onClick = {
                            //         showMenu = false
                            //         // 第一個協程：顯示 Snackbar
                            //         scope.launch {
                            //             snackbarHostState.showSnackbar(
                            //                 message = "✅ 測試成功！這是成功訊息的 Snackbar",
                            //                 duration = SnackbarDuration.Indefinite
                            //             )
                            //         }
                            //         // 第二個協程：控制時間
                            //         scope.launch {
                            //             kotlinx.coroutines.delay(1500) // 等待 1.5 秒
                            //             snackbarHostState.currentSnackbarData?.dismiss()
                            //         }
                            //     }
                            // )
                            // DropdownMenuItem(
                            //     text = {
                            //         Text(
                            //             "測試 Snackbar（錯誤）",
                            //             color = MaterialTheme.colorScheme.onSurface
                            //         )
                            //     },
                            //     onClick = {
                            //         showMenu = false
                            //         // 第一個協程：顯示 Snackbar
                            //         scope.launch {
                            //             snackbarHostState.showSnackbar(
                            //                 message = "❌ 測試錯誤！這是錯誤訊息的 Snackbar",
                            //                 duration = SnackbarDuration.Indefinite
                            //             )
                            //         }
                            //         // 第二個協程：控制時間
                            //         scope.launch {
                            //             kotlinx.coroutines.delay(2000) // 等待 2 秒
                            //             snackbarHostState.currentSnackbarData?.dismiss()
                            //         }
                            //     }
                            // )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "登出",
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onSignOut()
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Logout,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = setMainColor,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    val navigationBarItemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalance,
                                contentDescription = "帳戶"
                            )
                        },
                        label = { Text("帳戶", fontSize = 20.sp) },
                        selected = false,
                        onClick = onNavigateToAccount,
                        colors = navigationBarItemColors
                    )
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = "明細"
                            )
                        },
                        label = { Text("明細", fontSize = 20.sp) },
                        selected = true,
                        onClick = onNavigateToDetails,
                        colors = navigationBarItemColors
                    )
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "新增"
                            )
                        },
                        label = { Text("新增", fontSize = 20.sp) },
                        selected = false,
                        onClick = onNavigateToAddTransaction,
                        colors = navigationBarItemColors
                    )
                    // 圖表功能暫時註解掉
                    // NavigationBarItem(
                    //     icon = {
                    //         Icon(
                    //             imageVector = Icons.Outlined.BarChart,
                    //             contentDescription = "圖表"
                    //         )
                    //     },
                    //     label = { Text("圖表", fontSize = 20.sp) },
                    //     selected = false,
                    //     onClick = onNavigateToChart,
                    //     colors = navigationBarItemColors
                    // )
                }
            },
            containerColor = Color.Transparent
        ) { padding ->
            if (homeTransactions.isEmpty()) {
                // 沒有交易時顯示歡迎文字
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier.padding(bottom = 330.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "歡迎使用我的記帳本",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "點擊 + 按鈕新增您的第一筆交易",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            } else {
                // 有交易時顯示交易列表
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    // 篩選下拉選單欄（三個下拉選單）
                    FilterDropdownBar(
                        accounts = accounts,
                        categories = categories,
                        filterAccountId = filterAccountId,
                        filterCategoryId = filterCategoryId,
                        filterType = filterType,
                        onFilterAccountChanged = onFilterAccountChanged,
                        onFilterCategoryChanged = onFilterCategoryChanged,
                        onFilterTypeChanged = onFilterTypeChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    
                    // 交易列表
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(homeTransactions) { transaction ->
                        TransactionCard(
                            transaction = transaction,
                            getCategoryName = getCategoryName,
                            onClick = {
                                val transactionId: String = transaction.id ?: return@TransactionCard
                                onNavigateToEditTransaction(transactionId)
                            },
                            onLongClick = {
                                val transactionId: String = transaction.id ?: return@TransactionCard
                                transactionToDelete = transactionId
                                showDeleteDialog = true
                            }
                        )
                    }
                    }
                }
            }
        }
        
        // 刪除確認對話框
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = {
                    showDeleteDialog = false
                    transactionToDelete = null
                },
                title = {
                    Text("確認刪除")
                },
                text = {
                    Text("確定要刪除這筆交易嗎？此操作無法復原。")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val transactionId: String? = transactionToDelete
                            if (transactionId != null) {
                                onDeleteTransaction(transactionId)
                            }
                            showDeleteDialog = false
                            transactionToDelete = null
                        }
                    ) {
                        Text("刪除")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            transactionToDelete = null
                        }
                    ) {
                        Text("取消")
                    }
                }
            )
        }
    }
}

// 交易卡片組件
@Composable
fun TransactionCard(
    transaction: Transaction,
    getCategoryName: (String) -> String = { it },  // 根據 categoryId 取得分類名稱的函數
    onClick: () -> Unit = {},  // 點擊事件回呼
    onLongClick: () -> Unit = {}  // 長按事件回呼
) {
    // 震動反饋
    val hapticFeedback = LocalHapticFeedback.current
    
    // 長按狀態管理
    var isLongPressed by remember { mutableStateOf(false) }
    
    // 長按時的縮放動畫
    val scale by animateFloatAsState(
        targetValue = if (isLongPressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "cardScale"
    )
    
    // 處理長按事件
    val scope = rememberCoroutineScope()
    val handleLongClick: () -> Unit = {
        isLongPressed = true
        // 觸發震動反饋（長按類型）
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
        onLongClick()
        // 延遲重置狀態，讓用戶看到視覺反饋
        scope.launch {
            kotlinx.coroutines.delay(1000) // 1 秒後恢復視覺效果
            isLongPressed = false
        }
    }
    // 格式化日期時間
    val transactionDate: Long = DateUtils.convertDateToLong(transaction.date)
    val date: java.util.Date = java.util.Date(transactionDate)
    
    // 星期幾（中文格式：週一、週二等）
    val calendar: java.util.Calendar = java.util.Calendar.getInstance()
    calendar.time = date
    val dayOfWeekNumber: Int = calendar.get(java.util.Calendar.DAY_OF_WEEK)
    val dayOfWeekChinese: String = when (dayOfWeekNumber) {
        java.util.Calendar.MONDAY -> "週一"
        java.util.Calendar.TUESDAY -> "週二"
        java.util.Calendar.WEDNESDAY -> "週三"
        java.util.Calendar.THURSDAY -> "週四"
        java.util.Calendar.FRIDAY -> "週五"
        java.util.Calendar.SATURDAY -> "週六"
        java.util.Calendar.SUNDAY -> "週日"
        else -> "週一"
    }
    
    // 幾月幾號
    val monthDay: String = java.text.SimpleDateFormat("MM月dd日", java.util.Locale("zh_TW")).format(date)
    // 時間(24H制)
    val time24H: String = java.text.SimpleDateFormat("HH:mm", java.util.Locale("zh_TW")).format(date)
    
    // 第一行：星期幾 幾月幾號 時間(24H制)
    val dateTimeText: String = "$dayOfWeekChinese $monthDay $time24H"
    
    // 交易類型文字
    val typeText: String = if (transaction.type == TransactionType.Income) "收入" else "支出"
    
    // 分類名稱
    val categoryName: String = getCategoryName(transaction.categoryId)
    
    // 金額文字
    val amountText: String = String.format("%.2f", transaction.amount)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .scale(scale) // 長按時縮放效果
            .combinedClickable(
                onClick = {
                    isLongPressed = false
                    onClick()
                },
                onLongClick = handleLongClick
            )
            .border(
                width = if (isLongPressed) 3.dp else 2.dp, // 長按時邊框變粗
                color = if (isLongPressed) Color(0xFFE53935) else Color.Black, // 長按時邊框變紅色
                shape = RoundedCornerShape(8.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isLongPressed) 
                Color(0xFFFFEBEE).copy(alpha = 0.95f) // 長按時背景變淺紅色
            else 
                Color(0xFFEFDCB2).copy(alpha = 0.9f)
        ),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isLongPressed) 8.dp else 0.dp // 長按時提升陰影
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 第一行：星期幾 幾月幾號 時間(24H制)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateTimeText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF6F6B61)
                    ),
                    modifier = Modifier.weight(1f)
                )
                
                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF6F6B61)
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 第二行：備註（靠左） 支出或收入:金額（靠右）
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 備註（靠左）
                Text(
                    text = transaction.notes?.ifEmpty { "無備註" } ?: "無備註",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF6F6B61)
                    ),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                // 支出或收入:金額（靠右）
                Text(
                    text = "$typeText:$amountText",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = if (transaction.type == TransactionType.Income) Color(0xFF4CAF50) else Color(0xFFE53935)
                    )
                )
            }
        }
    }
}

// 篩選下拉選單欄組件（三個下拉選單）
@Composable
private fun FilterDropdownBar(
    accounts: List<com.example.my_money.data.models.Account>,
    categories: List<com.example.my_money.data.models.Category>,
    filterAccountId: String?,
    filterCategoryId: String?,
    filterType: TransactionType?,
    onFilterAccountChanged: (String?) -> Unit,
    onFilterCategoryChanged: (String?) -> Unit,
    onFilterTypeChanged: (TransactionType?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(
                color = Color.White.copy(alpha = 0.8f),  // 白色，透明度 50%
                shape = RoundedCornerShape(8.dp)  // 圓角
            )
            .padding(8.dp),  // 內邊距
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 帳戶下拉選單
        FilterDropdown(
            label = "帳戶",
            selectedText = if (filterAccountId == null) "全部" else accounts.find { it.id == filterAccountId }?.name ?: "全部",
            items = listOf("全部") + accounts.map { it.name },
            onItemSelected = { index ->
                if (index == 0) {
                    onFilterAccountChanged(null)
                } else {
                    val account: com.example.my_money.data.models.Account? = accounts.getOrNull(index - 1)
                    onFilterAccountChanged(account?.id)
                }
            },
            modifier = Modifier.weight(1f)
        )
        
        // 交易類型下拉選單
        FilterDropdown(
            label = "類型",
            selectedText = when (filterType) {
                null -> "全部"
                TransactionType.Income -> "收入"
                TransactionType.Expense -> "支出"
            },
            items = listOf("全部", "收入", "支出"),
            onItemSelected = { index ->
                val type: TransactionType? = when (index) {
                    0 -> null
                    1 -> TransactionType.Income
                    2 -> TransactionType.Expense
                    else -> null
                }
                onFilterTypeChanged(type)
            },
            modifier = Modifier.weight(1f)
        )
        
        // 分類下拉選單
        FilterDropdown(
            label = "類別",
            selectedText = if (filterCategoryId == null) "全部" else categories.find { it.id == filterCategoryId }?.name ?: "全部",
            items = listOf("全部") + categories.map { it.name },
            onItemSelected = { index ->
                if (index == 0) {
                    onFilterCategoryChanged(null)
                } else {
                    val category: com.example.my_money.data.models.Category? = categories.getOrNull(index - 1)
                    // 檢查類別是否存在於交易列表中，如果不存在會顯示錯誤提示
                    onFilterCategoryChanged(category?.id)
                }
            },
            modifier = Modifier.weight(1f)
        )
    }
}

// 單個篩選下拉選單組件
@Composable
private fun FilterDropdown(
    label: String,
    selectedText: String,
    items: List<String>,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded: Boolean by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier
    ) {
        // 標籤
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF6F6B61),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold  // 粗體
            ),
            modifier = Modifier.padding(bottom = 4.dp)
        )
        
        Box {
            OutlinedButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selectedText,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold  // 粗體
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                items.forEachIndexed { index, item ->
                    DropdownMenuItem(
                        text = { 
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold  // 粗體
                                )
                            )
                        },
                        onClick = {
                            onItemSelected(index)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreviewEmpty() {
    My_MoneyTheme {
        HomeScreen(
            snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreviewWithTransactions() {
    My_MoneyTheme {
        val sampleTransactions = listOf(
            Transaction(
                id = "1",
                userId = "user1",
                accountId = "acc1",
                categoryId = "cat1",
                amount = 150.50,
                type = TransactionType.Expense,
                paymentMethod = PaymentMethod.Cash,
                status = TransactionStatus.Cleared,
                notes = "午餐",
                date = System.currentTimeMillis()
            ),
            Transaction(
                id = "2",
                userId = "user1",
                accountId = "acc1",
                categoryId = "cat2",
                amount = 2500.00,
                type = TransactionType.Expense,
                paymentMethod = PaymentMethod.CreditCard,
                status = TransactionStatus.Pending,
                notes = "電費帳單",
                date = System.currentTimeMillis() - 86400000
            ),
            Transaction(
                id = "3",
                userId = "user1",
                accountId = "acc1",
                categoryId = "cat3",
                amount = 5000.00,
                type = TransactionType.Income,
                paymentMethod = PaymentMethod.BankTransfer,
                status = TransactionStatus.Cleared,
                notes = "月薪",
                date = System.currentTimeMillis() - 172800000
            )
        )
        HomeScreen(
            homeTransactions = sampleTransactions,
            snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }
        )
    }
}
