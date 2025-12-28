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

private val TransactionBackgroundColor: Color = Color(0xFFECDABF)
private val FormPadding: Int = 16
private val SectionSpacing: Int = 16
private val FieldSpacing: Int = 12
private val LabelFontSize: Int = 16
private val ButtonFontSize: Int = 16

@OptIn(ExperimentalMaterial3Api::class)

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

                item {
                    TransactionTypeSelector(
                        selectedType = transactionUiState.type,
                        onTypeChanged = onTypeChanged
                    )
                }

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

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(FieldSpacing.dp)
                    ) {
                        AccountSelector(
                            selectedAccount = transactionUiState.selectedAccount,
                            accounts = transactionUiState.accounts,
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

                item {
                    TransactionStatusSelector(
                        selectedStatus = transactionUiState.status,
                        paymentMethod = transactionUiState.paymentMethod,
                        onStatusChanged = onStatusChanged
                    )
                }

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

@Composable
private fun PaymentMethodSelector(
    selectedMethod: PaymentMethod,
    transactionType: TransactionType,
    availableMethods: List<PaymentMethod> = PaymentMethod.values(),
    onMethodChanged: (PaymentMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded: Boolean by remember { mutableStateOf(false) }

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

@Composable
private fun TransactionStatusSelector(
    selectedStatus: TransactionStatus,
    paymentMethod: PaymentMethod,
    onStatusChanged: (TransactionStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded: Boolean by remember { mutableStateOf(false) }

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
