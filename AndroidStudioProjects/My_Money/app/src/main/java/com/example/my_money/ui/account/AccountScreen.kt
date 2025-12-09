package com.example.my_money.ui.account

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.my_money.R
import com.example.my_money.data.models.Account
import com.example.my_money.data.models.AccountType

// ============================================================================
// AccountScreen
// ============================================================================
// 帳戶管理頁面 UI 組件
// 設計原理：
// 1. 上方為帳戶列表
// 2. 下方為新增/編輯帳戶表單
// 3. 支持新增、編輯、刪除帳戶
// ============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    accountUiState: AccountUiState,                     // AccountViewModel 的 UI 狀態
    snackbarHostState: SnackbarHostState,               // Snackbar 狀態管理
    onNavigateBack: () -> Unit,
    onAccountNameChanged: (String) -> Unit,
    onAccountTypeChanged: (AccountType) -> Unit,
    onBalanceChanged: (String) -> Unit,
    onCurrencyChanged: (String) -> Unit,
    onCreditLimitChanged: (String) -> Unit,
    onNotesChanged: (String) -> Unit,
    onEditAccount: (Account) -> Unit,
    onResetForm: () -> Unit,
    onSubmitClick: (() -> Unit) -> Unit,
    onShowDeleteConfirm: (String) -> Unit,
    onHideDeleteConfirm: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAccountTypeDropdown by remember { mutableStateOf(false) }
    var showCurrencyDropdown by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // 背景圖
        Image(
            painter = painterResource(id = R.drawable.zen_art),
            contentDescription = "背景圖",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // 內容層
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("帳戶管理") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "返回"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFFEFDCB2),
                        titleContentColor = Color(0xFF6F6B61),
                        navigationIconContentColor = Color(0xFF6F6B61)
                    )
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // 帳戶列表
                if (accountUiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (accountUiState.accounts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "還沒有帳戶，點擊下方新增按鈕建立帳戶",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .background(
                                    color = Color(0xFFEFDCB2).copy(alpha = 0.8f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                } else {
                    LazyRow(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(accountUiState.accounts) { account ->
                            AccountCard(
                                account = account,
                                onEdit = { onEditAccount(account) },
                                onDelete = { onShowDeleteConfirm(account.id ?: "") },
                                modifier = Modifier.width(250.dp)
                            )
                        }
                    }
                }

                // 分隔線
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                // 新增/編輯表單
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = if (accountUiState.editingAccountId != null) "編輯帳戶" else "新增帳戶",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    // 帳戶名稱
                    item {
                        OutlinedTextField(
                            value = accountUiState.accountName,
                            onValueChange = onAccountNameChanged,
                            label = { Text("帳戶名稱") },
                            modifier = Modifier.fillMaxWidth(),
                            isError = accountUiState.accountNameError != null,
                            supportingText = {
                                if (accountUiState.accountNameError != null) {
                                    Text(
                                        text = accountUiState.accountNameError,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            },
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.5f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.5f),
                                disabledContainerColor = Color.White.copy(alpha = 0.5f)
                            )
                        )
                    }

                    // 帳戶類型
                    item {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = accountUiState.accountType.displayName,
                                onValueChange = {},
                                label = { Text("帳戶類型") },
                                modifier = Modifier.fillMaxWidth(),
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(onClick = {
                                        showAccountTypeDropdown = !showAccountTypeDropdown
                                    }) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "選擇類型"
                                        )
                                    }
                                },
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White.copy(alpha = 0.5f),
                                    unfocusedContainerColor = Color.White.copy(alpha = 0.5f),
                                    disabledContainerColor = Color.White.copy(alpha = 0.5f)
                                )
                            )

                            DropdownMenu(
                                expanded = showAccountTypeDropdown,
                                onDismissRequest = { showAccountTypeDropdown = false },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                AccountType.values().forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(type.displayName) },
                                        onClick = {
                                            onAccountTypeChanged(type)
                                            showAccountTypeDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 餘額
                    item {
                        OutlinedTextField(
                            value = accountUiState.balance,
                            onValueChange = onBalanceChanged,
                            label = { Text("餘額") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = accountUiState.balanceError != null,
                            supportingText = {
                                if (accountUiState.balanceError != null) {
                                    Text(
                                        text = accountUiState.balanceError,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            },
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.5f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.5f),
                                disabledContainerColor = Color.White.copy(alpha = 0.5f)
                            )
                        )
                    }

                    // 貨幣代碼
                    item {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = accountUiState.currency,
                                onValueChange = {},
                                label = { Text("貨幣") },
                                modifier = Modifier.fillMaxWidth(),
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(onClick = {
                                        showCurrencyDropdown = !showCurrencyDropdown
                                    }) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "選擇貨幣"
                                        )
                                    }
                                },
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White.copy(alpha = 0.5f),
                                    unfocusedContainerColor = Color.White.copy(alpha = 0.5f),
                                    disabledContainerColor = Color.White.copy(alpha = 0.5f)
                                )
                            )

                            DropdownMenu(
                                expanded = showCurrencyDropdown,
                                onDismissRequest = { showCurrencyDropdown = false },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                listOf("TWD", "USD", "JPY", "EUR", "GBP").forEach { currency ->
                                    DropdownMenuItem(
                                        text = { Text(currency) },
                                        onClick = {
                                            onCurrencyChanged(currency)
                                            showCurrencyDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 信用額度（僅信用卡帳戶顯示）
                    if (accountUiState.accountType == AccountType.CreditCard) {
                        item {
                            OutlinedTextField(
                                value = accountUiState.creditLimit,
                                onValueChange = onCreditLimitChanged,
                                label = { Text("信用額度（可選）") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = accountUiState.creditLimitError != null,
                                supportingText = {
                                    if (accountUiState.creditLimitError != null) {
                                        Text(
                                            text = accountUiState.creditLimitError,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                },
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White.copy(alpha = 0.5f),
                                    unfocusedContainerColor = Color.White.copy(alpha = 0.5f),
                                    disabledContainerColor = Color.White.copy(alpha = 0.5f)
                                )
                            )
                        }
                    }

                    // 備註
                    item {
                        OutlinedTextField(
                            value = accountUiState.notes,
                            onValueChange = onNotesChanged,
                            label = { Text("備註") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            maxLines = 4,
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.5f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.5f),
                                disabledContainerColor = Color.White.copy(alpha = 0.5f)
                            )
                        )
                    }

                    // 按鈕
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSubmitClick {
                                        // 成功後的回調
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                enabled = !accountUiState.isSaving,
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFD4A574)
                                )
                            ) {
                                if (accountUiState.isSaving) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.width(20.dp),
                                        color = Color.White
                                    )
                                } else {
                                    Text(
                                        if (accountUiState.editingAccountId != null) "更新" else "新增",
                                        color = Color.White
                                    )
                                }
                            }

                            if (accountUiState.editingAccountId != null) {
                                TextButton(
                                    onClick = onResetForm,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text("取消編輯")
                                }
                            }
                        }
                    }

                    // 錯誤消息
                    if (accountUiState.error != null) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Text(
                                    text = accountUiState.error,
                                    modifier = Modifier.padding(12.dp),
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    // 成功消息
                    if (accountUiState.successMessage != null) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                                )
                            ) {
                                Text(
                                    text = accountUiState.successMessage,
                                    modifier = Modifier.padding(12.dp),
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }

        // 刪除確認對話框
        if (accountUiState.showDeleteConfirmDialog) {
            AlertDialog(
                onDismissRequest = onHideDeleteConfirm,
                title = { Text("確認刪除") },
                text = { Text("確定要刪除此帳戶嗎？此操作無法撤銷。") },
                confirmButton = {
                    Button(
                        onClick = onConfirmDelete,
                        enabled = !accountUiState.isDeleting
                    ) {
                        if (accountUiState.isDeleting) {
                            CircularProgressIndicator(
                                modifier = Modifier.width(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("刪除")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = onHideDeleteConfirm) {
                        Text("取消")
                    }
                }
            )
        }
    }
}

// 帳戶卡片組件
@Composable
private fun AccountCard(
    account: Account,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 4.dp,
                color = Color(0xFF8B9D83),
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFEFDCB2).copy(alpha = 0.9f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = account.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = account.type.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "編輯",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "刪除",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "餘額",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${account.currency} ${String.format("%.2f", account.balance)}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            if (account.creditLimit != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "信用額度",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format("%.2f", account.creditLimit),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (!account.notes.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "備註：${account.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// AccountType 的顯示名稱擴展
private val AccountType.displayName: String
    get() = when (this) {
        is AccountType.Cash -> "現金"
        is AccountType.Bank -> "銀行帳戶"
        is AccountType.CreditCard -> "信用卡"
        is AccountType.EWallet -> "電子支付"
        is AccountType.Other -> "其他"
    }
