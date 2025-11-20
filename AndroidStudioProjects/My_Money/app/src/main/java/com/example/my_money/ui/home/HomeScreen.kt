package com.example.my_money.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Logout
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.my_money.R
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
    onNavigateToDetails: () -> Unit = {},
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
                    icon = { Icon(imageVector = Icons.Outlined.Description, contentDescription = "明細") },
                    label = { Text("明細", fontSize = 20.sp) },
                    selected = true,
                    onClick = onNavigateToDetails,
                    colors = navigationBarItemColors
                )
                NavigationBarItem(
                    icon = { Icon(imageVector = Icons.Filled.Add, contentDescription = "新增") },
                    label = { Text("新增", fontSize = 20.sp) },
                    selected = false,
                    onClick = onNavigateToAddTransaction,
                    colors = navigationBarItemColors
                )
                NavigationBarItem(
                    icon = { Icon(imageVector = Icons.Outlined.BarChart, contentDescription = "圖表") },
                    label = { Text("圖表", fontSize = 20.sp) },
                    selected = false,
                    onClick = onNavigateToChart,
                    colors = navigationBarItemColors
                )
            }
        },
        containerColor = Color.Transparent
    ) { padding ->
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
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    My_MoneyTheme {
        HomeScreen()
    }
}
