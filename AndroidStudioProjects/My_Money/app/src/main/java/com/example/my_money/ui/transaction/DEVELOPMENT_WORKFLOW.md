# 功能開發流程指南

## 目錄
1. [實務開發流程](#實務開發流程)
2. [核心原則](#核心原則)
3. [框架優先策略](#框架優先策略)
4. [漸進式開發](#漸進式開發)
5. [為什麼要先設計 UiState](#為什麼要先設計-uistate)

---

## 實務開發流程

在實際開發中，最高效的做法是**先搭框架，再逐步完善細節**：

```
第 1 階段：搭建框架（30-45 分鐘）
  需求分析 → UiState 框架 → Screen 框架 → ViewModel 框架 → Route 框架
  ↓
  目標：所有文件都能互相連結，但細節還不完整

第 2 階段：完善細節（1-2 小時）
  補充 UiState 字段 → 完善 Screen UI → 實現 ViewModel 邏輯 → 測試
  ↓
  目標：功能完整可用
```

**關鍵點：**
- ✅ 先做每個文件的大框架
- ✅ 確保彼此之間的連結關係正確
- ✅ 然後由大至小，逐步完善細節
- ✅ 避免陷入某一個文件的細節，導致其他文件無法進行

---

## 核心原則

### 原則 1：UiState 是穩定的

一旦確定了 UiState 的主要字段，後續很少改變。這是為什麼要先設計 UiState 的原因。

**對比：**
- ✅ 先設計 UiState → 後續只是添加新字段
- ❌ 先寫 Screen → 後續要修改 Screen、Route、ViewModel

### 原則 2：ViewModel 方法可以逐步添加

不需要一開始就完整實現所有方法。可以先用 Toast 或空 lambda，後來再補充。

**實務做法：**
```kotlin
// 第 1 步：Route 中先用 Toast
onAmountChanged = { Toast.makeText(context, "金額改變", Toast.LENGTH_SHORT).show() }

// 第 2 步：後來補寫 ViewModel 方法
fun onAmountChanged(newAmount: String) {
    updateUiState { it.copy(amount = newAmount) }
}

// 第 3 步：Route 中連接真實的 ViewModel 方法
onAmountChanged = { transactionViewModel.onAmountChanged(it) }
```

### 原則 3：Screen 的回調簽名不變

即使 ViewModel 方法實現改變，Screen 的回調簽名不變。這樣 Screen 不需要修改。

**例如：**
```kotlin
// Screen 的回調簽名固定
onAmountChanged: (String) -> Unit

// ViewModel 的實現可以改變
fun onAmountChanged(newAmount: String) {
    // 第 1 版：簡單更新
    updateUiState { it.copy(amount = newAmount) }
    
    // 第 2 版：添加驗證
    if (newAmount.isNotEmpty()) {
        updateUiState { it.copy(amount = newAmount, amountError = null) }
    }
    
    // 第 3 版：添加更複雜的邏輯
    // ...
}

// Screen 不需要改變
```

---

## 為什麼要先設計 UiState？

### 主要原因

**如果先寫 Screen，後設計 UiState：**

```
1. 寫 Screen（假設需要 amount、type、category）
2. 寫 Route（連接 Screen 和 ViewModel）
3. 設計 UiState（發現還需要 amountError、categoryError）
4. 回頭修改 Screen（添加錯誤顯示）
5. 回頭修改 Route（連接新的狀態）
6. 寫 ViewModel（實現業務邏輯）
7. 發現 ViewModel 需要更多狀態
8. 再次修改 UiState、Screen、Route...

結果：反覆修改 3-5 次
```

**如果先設計 UiState，再寫 Screen：**

```
1. 設計 UiState（確定所有必要的狀態）
2. 寫 Screen（根據 UiState 寫回調）
3. 寫 Route（連接 Screen 和 ViewModel）
4. 實現 ViewModel（根據 UiState 實現方法）

結果：基本不需要修改
```

### 實務做法

**你的想法是對的！** 實務上確實是這樣做的：

```kotlin
// 第 1 步：快速設計 UiState（主要字段）
data class TransactionUiState(
    val amount: String = "",
    val type: TransactionType = TransactionType.Expense,
    val selectedCategory: Category? = null,
    // ... 其他主要字段
)

// 第 2 步：寫 Screen 雛形，回調先用 Toast
TransactionScreen(
    uiState = uiState,
    onAmountChanged = { Toast.makeText(context, "金額改變", Toast.LENGTH_SHORT).show() },
    onTypeChanged = { Toast.makeText(context, "類型改變", Toast.LENGTH_SHORT).show() },
    ...
)

// 第 3 步：補充遺漏的狀態（例如驗證錯誤）
data class TransactionUiState(
    val amount: String = "",
    val amountError: String? = null,  // ← 補充
    val type: TransactionType = TransactionType.Expense,
    val selectedCategory: Category? = null,
    val categoryError: String? = null,  // ← 補充
    // ...
)

// 第 4 步：實現 ViewModel
class TransactionViewModel {
    fun onAmountChanged(newAmount: String) {
        updateUiState { it.copy(amount = newAmount) }
    }
    // ...
}

// 第 5 步：Route 中連接真實的 ViewModel 方法
TransactionScreen(
    uiState = uiState,
    onAmountChanged = { transactionViewModel.onAmountChanged(it) },
    ...
)
```

**這樣做的好處：**
- ✅ 快速看到 UI 效果
- ✅ 邊開發邊補充功能
- ✅ 避免大量重複修改
- ✅ 最後 UiState 是穩定的

---

## 漸進式開發

### 實務做法

不需要一開始就完整設計所有功能。可以分功能開發：

```
功能 1：需求分析 → 快速設計 UiState → 寫 Screen 雛形 → 實現 ViewModel → 完善 Screen
功能 2：需求分析 → 更新 UiState → 修改 Screen → 更新 ViewModel
功能 3：...
```

**關鍵點：**
- ✅ 每個功能都要先設計 UiState（確定狀態結構）
- ✅ 不要直接寫代碼（先看 UI）
- ✅ ViewModel 方法可以逐步添加
- ✅ 避免大量重複修改

---

## 框架優先策略

### 第 1 階段：搭建框架（30-45 分鐘）

**目標：** 所有文件都能互相連結，但細節還不完整

#### 1. UiState 框架
```kotlin
// TransactionUiState.kt - 只寫主要字段
data class TransactionUiState(
    val amount: String = "",
    val type: TransactionType = TransactionType.Expense,
    val selectedCategory: Category? = null,
    // ... 其他主要字段
)
```

#### 2. ViewModel 框架
```kotlin
// TransactionViewModel.kt - 只寫方法簽名
class TransactionViewModel : ViewModel() {
    var uiState by mutableStateOf(TransactionUiState())
        private set
    
    fun onAmountChanged(newAmount: String) {
        // TODO: 實現
    }
    
    fun onTypeChanged(newType: TransactionType) {
        // TODO: 實現
    }
    
    fun onCategorySelected(category: Category) {
        // TODO: 實現
    }
    
    fun onSubmitClick(onSuccess: () -> Unit) {
        // TODO: 實現
    }
}
```

#### 3. Screen 框架
```kotlin
// TransactionScreen.kt - 只寫回調連接
@Composable
fun TransactionScreen(
    uiState: TransactionUiState,
    onAmountChanged: (String) -> Unit,
    onTypeChanged: (TransactionType) -> Unit,
    onCategorySelected: (Category) -> Unit,
    onSubmitClick: (() -> Unit) -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // TODO: 實現 UI
}
```

#### 4. Route 框架
```kotlin
// TransactionRoute.kt - 連接 ViewModel 和 Screen
@Composable
fun TransactionRoute(
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val transactionViewModel: TransactionViewModel = viewModel()
    val uiState: TransactionUiState = transactionViewModel.uiState
    
    TransactionScreen(
        uiState = uiState,
        onAmountChanged = { transactionViewModel.onAmountChanged(it) },
        onTypeChanged = { transactionViewModel.onTypeChanged(it) },
        onCategorySelected = { transactionViewModel.onCategorySelected(it) },
        onSubmitClick = { transactionViewModel.onSubmitClick(it) },
        onNavigateBack = onNavigateBack,
        modifier = modifier
    )
}
```

**檢查清單：**
- ✅ UiState 有主要字段
- ✅ ViewModel 有所有方法簽名
- ✅ Screen 有所有回調參數
- ✅ Route 能正確連接 ViewModel 和 Screen
- ✅ 代碼能編譯（沒有編譯錯誤）

---

### 第 2 階段：完善細節（1-2 小時）

**目標：** 功能完整可用

#### 1. 完善 UiState
```kotlin
// 添加驗證錯誤、加載狀態等
data class TransactionUiState(
    val amount: String = "",
    val amountError: String? = null,
    val type: TransactionType = TransactionType.Expense,
    val selectedCategory: Category? = null,
    val categoryError: String? = null,
    val categories: List<Category> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    // ... 其他字段
)
```

#### 2. 實現 ViewModel 邏輯
```kotlin
// 實現每個方法的具體邏輯
fun onAmountChanged(newAmount: String) {
    updateUiState { it.copy(amount = newAmount, amountError = null) }
}

fun onSubmitClick(onSuccess: () -> Unit) {
    updateUiState { it.copy(isSaving = true) }
    viewModelScope.launch {
        try {
            transactionRepository.addTransaction(...)
            onSuccess()
        } catch (e: Exception) {
            updateUiState { it.copy(error = e.message) }
        } finally {
            updateUiState { it.copy(isSaving = false) }
        }
    }
}
```

#### 3. 完善 Screen UI
```kotlin
// 根據 UiState 顯示完整的 UI
@Composable
fun TransactionScreen(...) {
    Scaffold(...) { paddingValues ->
        LazyColumn(...) {
            // 金額欄位
            item {
                OutlinedTextField(
                    value = uiState.amount,
                    onValueChange = onAmountChanged,
                    isError = uiState.amountError != null,
                    ...
                )
                if (uiState.amountError != null) {
                    Text(uiState.amountError, color = Color.Red)
                }
            }
            
            // 其他欄位...
        }
    }
}
```

#### 4. 測試
- 功能測試：所有操作是否正常
- 驗證測試：表單驗證是否正確
- 錯誤測試：錯誤處理是否正確

---

## UI 草稿 vs Screen 的區別

### 什麼是 UI 草稿？

**UI 草稿是設計文檔，用來：**
- 確定 UI 的布局和欄位
- 列出需要的狀態
- **不涉及業務邏輯**
- **不連接 ViewModel**
- **不需要完整的代碼**

**格式：** 可以是文字描述、ASCII 圖、或簡單的 Composable（只有布局，沒有邏輯）

### 什麼是 Screen？

**Screen 是完整的 UI 組件，用來：**
- 根據 UiState 顯示 UI
- 通過回調連接 ViewModel
- **包含完整的業務邏輯連接**
- **可以直接使用**
- **需要完整的代碼**

**格式：** 完整的 Composable 函數，有參數、回調、Preview

### 對比表

| 方面 | UI 草稿 | Screen |
|------|--------|--------|
| **目的** | 設計和規劃 | 實現和使用 |
| **內容** | 布局 + 欄位 | 布局 + 邏輯 + 回調 |
| **是否有 UiState 參數** | ❌ 沒有 | ✅ 有 |
| **是否有回調** | ❌ 沒有 | ✅ 有 |
| **是否連接 ViewModel** | ❌ 不連接 | ✅ 連接 |
| **代碼量** | 少（30-50 行） | 多（200+ 行） |
| **修改頻率** | 低（設計階段） | 高（開發階段） |
| **何時寫** | 開發前 | 開發中 |

### 具體例子

#### UI 草稿版本（設計階段）

```kotlin
// TransactionScreen.kt - UI 草稿
// 目的：確定 UI 布局和需要的狀態
// 特點：沒有 UiState、沒有回調、沒有業務邏輯

@Composable
fun TransactionScreen(
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("新增交易") })
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 金額欄位
            item {
                OutlinedTextField(
                    value = "",  // 暫時用空字符串
                    onValueChange = {},  // 暫時不處理
                    label = { Text("金額 *") }
                )
            }
            
            // 交易類型選擇
            item {
                Row {
                    Button(onClick = {}) { Text("支出") }
                    OutlinedButton(onClick = {}) { Text("收入") }
                }
            }
            
            // 類別選擇
            item {
                OutlinedButton(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("請選擇類別")
                }
            }
            
            // 按鈕
            item {
                Row {
                    OutlinedButton(onClick = {}) { Text("取消") }
                    Button(onClick = {}) { Text("保存") }
                }
            }
        }
    }
}

// 在 Preview 中查看
@Preview
@Composable
private fun TransactionScreenPreview() {
    TransactionScreen()
}
```

**特點：**
- ✅ 快速完成（5-10 分鐘）
- ✅ 可以在 Preview 中看到 UI
- ✅ 不需要考慮狀態管理
- ✅ 容易修改布局
- ❌ 不能交互（因為沒有邏輯）

---

#### Screen 完整版本（開發階段）

```kotlin
// TransactionScreen.kt - 完整版本
// 目的：根據 UiState 顯示 UI，通過回調連接 ViewModel
// 特點：有 UiState、有回調、有完整的業務邏輯連接

@Composable
fun TransactionScreen(
    uiState: TransactionUiState,  // ← 接收狀態
    onAmountChanged: (String) -> Unit,  // ← 回調
    onTypeChanged: (TransactionType) -> Unit,  // ← 回調
    onCategorySelected: (Category) -> Unit,  // ← 回調
    onSubmitClick: (() -> Unit) -> Unit,  // ← 回調
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("新增交易") },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 金額欄位
            item {
                Column {
                    OutlinedTextField(
                        value = uiState.amount,  // ← 使用狀態
                        onValueChange = onAmountChanged,  // ← 調用回調
                        label = { Text("金額 *") },
                        isError = uiState.amountError != null  // ← 顯示錯誤狀態
                    )
                    if (uiState.amountError != null) {
                        Text(
                            text = uiState.amountError,
                            color = Color.Red,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            
            // 交易類型選擇
            item {
                Row {
                    TransactionType.values().forEach { type ->
                        if (uiState.type == type) {  // ← 根據狀態顯示
                            Button(onClick = { onTypeChanged(type) }) {
                                Text(type.description)
                            }
                        } else {
                            OutlinedButton(onClick = { onTypeChanged(type) }) {
                                Text(type.description)
                            }
                        }
                    }
                }
            }
            
            // 類別選擇
            item {
                var expanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(uiState.selectedCategory?.name ?: "請選擇類別")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        uiState.categories.forEach { category ->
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
                if (uiState.categoryError != null) {
                    Text(
                        text = uiState.categoryError,
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            
            // 錯誤信息
            if (uiState.error != null) {
                item {
                    Text(
                        text = uiState.error,
                        color = Color.Red,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFEBEE), RoundedCornerShape(4.dp))
                            .padding(12.dp)
                    )
                }
            }
            
            // 按鈕
            item {
                Row {
                    OutlinedButton(
                        onClick = onNavigateBack ?: {},
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("取消")
                    }
                    Button(
                        onClick = { onSubmitClick { onNavigateBack?.invoke() } },
                        enabled = !uiState.isSaving,  // ← 根據狀態禁用按鈕
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(if (uiState.isSaving) "保存中..." else "保存")
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun TransactionScreenPreview() {
    My_MoneyTheme {
        TransactionScreen(
            uiState = TransactionUiState(),
            onAmountChanged = {},
            onTypeChanged = {},
            onCategorySelected = {},
            onSubmitClick = {}
        )
    }
}
```

**特點：**
- ✅ 完整的業務邏輯連接
- ✅ 可以直接使用
- ✅ 根據狀態顯示 UI
- ✅ 通過回調連接 ViewModel
- ❌ 代碼量多（需要時間寫）
- ❌ 修改布局時需要修改很多地方


---

## 第五步：實現 Route

### 什麼是 Route？

**Route 是橋接層，負責：**
- 創建 ViewModel 實例
- 連接 ViewModel 和 Screen
- 處理 Android 特定 API（Toast、Context 等）
- 處理導航回調

### 實現 Route 的步驟

```kotlin
@Composable
fun TransactionRoute(
    userId: String,
    userAccount: String,
    onNavigateBack: () -> Unit,
    onCalculator: (() -> Unit)? = null,
    transactionViewModel: TransactionViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TransactionViewModel(userId, userAccount) as T
            }
        }
    )
) {
    val uiState = transactionViewModel.uiState
    val context = LocalContext.current
    
    TransactionScreen(
        uiState = uiState,
        onAmountChanged = { transactionViewModel.onAmountChanged(it) },
        onTypeChanged = { transactionViewModel.onTypeChanged(it) },
        onCategorySelected = { transactionViewModel.onCategorySelected(it) },
        onAccountSelected = { transactionViewModel.onAccountSelected(it) },
        onPaymentMethodChanged = { transactionViewModel.onPaymentMethodChanged(it) },
        onStatusChanged = { transactionViewModel.onStatusChanged(it) },
        onNotesChanged = { transactionViewModel.onNotesChanged(it) },
        onDateChanged = { transactionViewModel.onDateChanged(it) },
        onSubmitClick = { onSuccess ->
            transactionViewModel.onSubmitClick {
                Toast.makeText(context, "交易新增成功！", Toast.LENGTH_SHORT).show()
                onSuccess()
            }
        },
        onNavigateBack = onNavigateBack,
        onCalculator = onCalculator
    )
}
```

**關鍵點：**
- 創建 ViewModel 實例（傳入必要參數）
- 連接 ViewModel 方法和 Screen 回調
- 處理 Toast 等 Android API
- 處理導航回調

**文件位置：** `ui/transaction/TransactionRoute.kt`

---

## 第六步：集成到導航

### 在 AppNavHost 中添加路由

```kotlin
// AppNavHost.kt
composable(
    route = AppDestination.Transaction.route,
    arguments = listOf(
        navArgument("userId") { type = NavType.StringType },
        navArgument("userAccount") { type = NavType.StringType }
    )
) { backStackEntry ->
    val userId = backStackEntry.arguments?.getString("userId") ?: ""
    val userAccount = backStackEntry.arguments?.getString("userAccount") ?: ""
    
    TransactionRoute(
        userId = userId,
        userAccount = userAccount,
        onNavigateBack = { navController.popBackStack() },
        onCalculator = { navController.navigate(AppDestination.Calculator.route) }
    )
}
```

### 在 AppDestination 中定義路由

```kotlin
// AppDestination.kt
sealed class AppDestination(val route: String) {
    object Transaction : AppDestination("transaction/{userId}/{userAccount}")
}
```

### 從其他頁面導航到 Transaction

```kotlin
// HomeRoute.kt
navController.navigate("transaction/$userId/$userAccount")
```

---

## 完整檢查清單

### 開發前
- [ ] 理解功能需求
- [ ] 確定需要的數據和操作
- [ ] 確定需要調用的 Repository

### UiState 設計
- [ ] 列出所有 UI 狀態
- [ ] 創建 UiState data class
- [ ] 添加默認值
- [ ] 添加輔助方法（如需要）

### ViewModel 實現
- [ ] 定義 Repository 依賴
- [ ] 創建 uiState 變量
- [ ] 實現 init 方法（加載初始數據）
- [ ] 實現事件處理方法（on[操作名]）
- [ ] 實現驗證方法
- [ ] 實現提交方法
- [ ] 實現 updateUiState 方法
- [ ] 添加詳細註解

### Screen 實現
- [ ] 定義 Composable 函數簽名
- [ ] 設計 UI 布局
- [ ] 根據 uiState 顯示 UI
- [ ] 通過回調處理用戶操作
- [ ] 創建輔助 Composable（如需要）
- [ ] 添加 Preview

### Route 實現
- [ ] 創建 ViewModel 實例
- [ ] 連接 ViewModel 和 Screen
- [ ] 處理 Android API（Toast 等）
- [ ] 處理導航回調

### 導航集成
- [ ] 在 AppDestination 中定義路由
- [ ] 在 AppNavHost 中添加 composable
- [ ] 從其他頁面添加導航鏈接

### 測試
- [ ] 功能測試：所有操作是否正常
- [ ] 驗證測試：表單驗證是否正確
- [ ] 錯誤測試：錯誤處理是否正確
- [ ] UI 測試：UI 是否正確顯示

---

## 總結

**實務開發的最佳做法：**

```
第 1 階段：搭建框架（30-45 分鐘）
  每個文件都寫大框架，確保彼此連結正確
  ↓
第 2 階段：完善細節（1-2 小時）
  由大至小，逐步完善每個文件的細節
```

**好處：**
- ✅ 快速看到整體結構
- ✅ 避免某一個文件的細節阻擋其他文件
- ✅ 容易發現連結問題
- ✅ 高效率的開發流程

**記住：**
- 先搭框架，再完善細節
- 確保彼此之間的連結關係正確
- 由大至小，逐步完善
- 不要陷入某一個文件的細節
