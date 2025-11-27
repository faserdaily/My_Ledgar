package com.example.my_money.ui.home

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Logout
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
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.layout.ContentScale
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

// ============================================================================
// HomeScreen
// ============================================================================
// 應用主頁面 UI 組件
// 設計原理：
// 1. 使用 zen_art 背景圖片營造禪風氛圍
// 2. Scaffold 提供頂部導航欄和底部導航欄
// 3. 頂部導航欄包含登出功能
// 4. 底部導航欄提供三個主要功能：明細、新增交易、圖表
// 5. 中央顯示歡迎訊息和提示文字
// ============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeTransactions: List<Transaction> = emptyList(),  // HomeViewModel 的交易列表
    onNavigateToDetails: () -> Unit = {},
    onNavigateToAccount: () -> Unit = {},
    onNavigateToAddTransaction: () -> Unit = {},
    onNavigateToChart: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    var showMenu by remember { mutableStateOf(false) }
    var setMainTextColor = Color(0xFF6F6B61)
    var setMainColor = Color(0xFFEFDCB2)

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
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.BarChart,
                                contentDescription = "圖表"
                            )
                        },
                        label = { Text("圖表", fontSize = 20.sp) },
                        selected = false,
                        onClick = onNavigateToChart,
                        colors = navigationBarItemColors
                    )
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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(homeTransactions) { transaction ->
                        TransactionCard(transaction = transaction)
                    }
                }
            }
        }
    }
}

// 交易卡片組件
@Composable
fun TransactionCard(transaction: Transaction) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFEFDCB2).copy(alpha = 0.9f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 第一行：類別名稱和金額
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = transaction.categoryId,  // 暫時顯示類別 ID，後續可改為類別名稱
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6F6B61)
                    ),
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "NT$ ${String.format("%.2f", transaction.amount)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (transaction.type == TransactionType.Income) Color(0xFF4CAF50) else Color(
                            0xFFE53935
                        )
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 第二行：備註和日期
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = transaction.notes?.ifEmpty { "無備註" } ?: "無備註",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF6F6B61)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = java.text.SimpleDateFormat("MM/dd", java.util.Locale.getDefault())
                        .format(
                            java.util.Date(transaction.date as? Long ?: System.currentTimeMillis())
                        ),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF6F6B61)
                    )
                )
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun HomeScreenPreviewEmpty() {
    My_MoneyTheme {
        HomeScreen()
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
        HomeScreen(homeTransactions = sampleTransactions)
    }
}
