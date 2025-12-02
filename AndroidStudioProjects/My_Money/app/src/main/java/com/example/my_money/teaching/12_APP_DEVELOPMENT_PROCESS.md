# App 開發流程指南 - 以 My Money 專案為例

## 📋 目錄
1. [整體開發流程](#整體開發流程)
2. [階段一：需求分析](#階段一需求分析)
3. [階段二：架構設計](#階段二架構設計)
4. [階段三：開發實施](#階段三開發實施)
5. [階段四：測試驗證](#階段四測試驗證)
6. [My Money 專案案例](#my-money-專案案例)

---

## 整體開發流程

### 🎯 高層流程圖

```
【需求分析】
    ↓
【架構設計】
    ↓
【開發實施】
    ├─ 搭建框架（30-45 分鐘）
    ├─ 完善細節（1-2 小時）
    └─ 測試驗證（30-60 分鐘）
    ↓
【上線發布】
```

### ⏱️ 時間預估

| 階段 | 時間 | 說明 |
|------|------|------|
| 需求分析 | 30-60 分鐘 | 確定功能需求、用戶故事 |
| 架構設計 | 30-60 分鐘 | 設計 MVVM 結構、數據流 |
| 開發實施 | 2-4 小時 | 框架 + 細節 + 測試 |
| 測試驗證 | 1-2 小時 | 功能測試、邊界測試 |
| **總計** | **4-8 小時** | **一個完整功能** |

---

## 階段一：需求分析

### 1. 定義功能需求

**問題清單：**
- ❓ 這個功能要做什麼？
- ❓ 用戶在什麼場景下使用？
- ❓ 需要哪些輸入和輸出？
- ❓ 有哪些邊界情況？

**例子（交易功能）：**
```
功能：新增交易記錄
場景：用戶想記錄一筆支出
輸入：金額、分類、帳戶、備註、日期
輸出：交易保存到 Firestore，首頁自動更新
邊界：金額為 0、分類不存在、帳戶不存在
```

### 2. 確定用戶故事

**格式：** As a [用戶角色], I want [功能], so that [目的]

**例子：**
```
1. As a 記帳用戶, I want 快速新增交易, so that 不會忘記記錄
2. As a 記帳用戶, I want 選擇分類, so that 能分類管理支出
3. As a 記帳用戶, I want 看到成功提示, so that 知道交易已保存
```

### 3. 列出驗收標準

**例子：**
```
✅ 用戶能輸入金額
✅ 用戶能選擇分類
✅ 用戶能選擇帳戶
✅ 用戶能輸入備註
✅ 用戶能選擇日期
✅ 點擊「新增」後交易保存
✅ 返回首頁自動顯示新交易
✅ 金額為 0 時顯示錯誤
✅ 分類不存在時顯示錯誤
```

---

## 階段二：架構設計

### 1. 設計 MVVM 結構

**確定四層文件：**

```
【UI 層】TransactionScreen.kt
  ↓ 顯示 UI，接收用戶輸入
【連接層】TransactionRoute.kt
  ↓ 連接 ViewModel 和 Screen，處理 Android API
【ViewModel 層】TransactionViewModel.kt
  ↓ 管理狀態，實現業務邏輯
【數據層】TransactionRepository.kt
  ↓ 與 Firestore 交互
```

### 2. 設計 UiState

**確定所有必要的狀態：**

```kotlin
data class TransactionUiState(
    // 基本輸入
    val amount: String = "",
    val type: TransactionType = TransactionType.Expense,
    val selectedCategory: Category? = null,
    val selectedAccount: Account? = null,
    val paymentMethod: String = "",
    val notes: String = "",
    val date: LocalDate = LocalDate.now(),
    
    // 驗證錯誤
    val amountError: String? = null,
    val categoryError: String? = null,
    val accountError: String? = null,
    
    // 操作狀態
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null,
    
    // 列表數據
    val categories: List<Category> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val availablePaymentMethods: List<String> = emptyList()
)
```

### 3. 設計數據流

```
用戶輸入金額
    ↓
TransactionScreen.onAmountChanged(金額)
    ↓
TransactionRoute 傳遞給 ViewModel
    ↓
TransactionViewModel.onAmountChanged(金額)
    ↓
驗證金額 → 更新 UiState
    ↓
Compose 自動重組 → UI 更新
```

### 4. 設計 API 調用流程

```
用戶點擊「新增」
    ↓
TransactionViewModel.onAddClick()
    ↓
驗證所有字段
    ↓
調用 TransactionRepository.addTransaction()
    ↓
TransactionRepository 調用 Firestore
    ↓
Firestore 保存交易
    ↓
返回成功 → 更新 UiState
    ↓
Route 接收成功回調 → 導航回首頁
    ↓
HomeRoute 的 LaunchedEffect 自動刷新交易列表
```

---

## 階段三：開發實施

### 第 1 步：搭建框架（30-45 分鐘）

#### 1.1 創建 UiState 文件

```kotlin
// TransactionUiState.kt
data class TransactionUiState(
    val amount: String = "",
    val type: TransactionType = TransactionType.Expense,
    val selectedCategory: Category? = null,
    val selectedAccount: Account? = null,
    val paymentMethod: String = "",
    val notes: String = "",
    val date: LocalDate = LocalDate.now(),
    // ... 其他字段
)
```

#### 1.2 創建 ViewModel 框架

```kotlin
// TransactionViewModel.kt
class TransactionViewModel(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
    private val userId: String,
    private val userAccount: String
) : ViewModel() {
    
    private val _uiState = mutableStateOf(TransactionUiState())
    val uiState: State<TransactionUiState> = _uiState
    
    init {
        loadCategories()
        loadAccounts()
    }
    
    fun onAmountChanged(newAmount: String) {
        // TODO: 實現
    }
    
    fun onTypeChanged(newType: TransactionType) {
        // TODO: 實現
    }
    
    fun onCategorySelected(category: Category) {
        // TODO: 實現
    }
    
    fun onAccountSelected(account: Account) {
        // TODO: 實現
    }
    
    fun onAddClick(onSuccess: () -> Unit) {
        // TODO: 實現
    }
    
    private fun loadCategories() {
        // TODO: 實現
    }
    
    private fun loadAccounts() {
        // TODO: 實現
    }
}
```

#### 1.3 創建 Screen 框架

```kotlin
// TransactionScreen.kt
@Composable
fun TransactionScreen(
    uiState: TransactionUiState,
    onAmountChanged: (String) -> Unit,
    onTypeChanged: (TransactionType) -> Unit,
    onCategorySelected: (Category) -> Unit,
    onAccountSelected: (Account) -> Unit,
    onAddClick: (() -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO: 實現 UI
}
```

#### 1.4 創建 Route 框架

```kotlin
// TransactionRoute.kt
@Composable
fun TransactionRoute(
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val transactionViewModel: TransactionViewModel = viewModel(
        factory = TransactionViewModelFactory(userId, userAccount)
    )
    
    TransactionScreen(
        uiState = transactionViewModel.uiState,
        onAmountChanged = { transactionViewModel.onAmountChanged(it) },
        onTypeChanged = { transactionViewModel.onTypeChanged(it) },
        onCategorySelected = { transactionViewModel.onCategorySelected(it) },
        onAccountSelected = { transactionViewModel.onAccountSelected(it) },
        onAddClick = { transactionViewModel.onAddClick(it) },
        modifier = modifier
    )
}
```

**檢查清單：**
- ✅ 代碼能編譯
- ✅ UiState 有主要字段
- ✅ ViewModel 有所有方法簽名
- ✅ Screen 有所有回調參數
- ✅ Route 能正確連接

### 第 2 步：完善細節（1-2 小時）

#### 2.1 實現 ViewModel 邏輯

```kotlin
fun onAmountChanged(newAmount: String) {
    val error = when {
        newAmount.isEmpty() -> "請輸入金額"
        newAmount.toDoubleOrNull() == null -> "金額格式不正確"
        newAmount.toDouble() <= 0 -> "金額必須大於 0"
        else -> null
    }
    updateUiState { it.copy(amount = newAmount, amountError = error) }
}

fun onAddClick(onSuccess: () -> Unit) {
    // 驗證所有字段
    if (!validateForm()) return
    
    viewModelScope.launch {
        try {
            updateUiState { it.copy(isSaving = true) }
            
            val transaction = Transaction(
                userId = userId,
                amount = uiState.value.amount.toDouble(),
                type = uiState.value.type,
                categoryId = uiState.value.selectedCategory?.id ?: "",
                accountId = uiState.value.selectedAccount?.id ?: "",
                paymentMethod = uiState.value.paymentMethod,
                notes = uiState.value.notes,
                date = uiState.value.date
            )
            
            transactionRepository.addTransaction(transaction)
            updateUiState { it.copy(isSaving = false, successMessage = "新增成功") }
            onSuccess()
        } catch (e: Exception) {
            updateUiState { it.copy(isSaving = false, errorMessage = e.message) }
        }
    }
}

private fun validateForm(): Boolean {
    var isValid = true
    val errors = mutableMapOf<String, String?>()
    
    if (uiState.value.amount.isEmpty()) {
        errors["amountError"] = "請輸入金額"
        isValid = false
    }
    
    if (uiState.value.selectedCategory == null) {
        errors["categoryError"] = "請選擇分類"
        isValid = false
    }
    
    if (uiState.value.selectedAccount == null) {
        errors["accountError"] = "請選擇帳戶"
        isValid = false
    }
    
    if (!isValid) {
        updateUiState { 
            it.copy(
                amountError = errors["amountError"],
                categoryError = errors["categoryError"],
                accountError = errors["accountError"]
            )
        }
    }
    
    return isValid
}
```

#### 2.2 完善 Screen UI

```kotlin
@Composable
fun TransactionScreen(
    uiState: TransactionUiState,
    onAmountChanged: (String) -> Unit,
    onTypeChanged: (TransactionType) -> Unit,
    onCategorySelected: (Category) -> Unit,
    onAccountSelected: (Account) -> Unit,
    onAddClick: (() -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 金額輸入
        OutlinedTextField(
            value = uiState.amount,
            onValueChange = onAmountChanged,
            label = { Text("金額") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = uiState.amountError != null
        )
        if (uiState.amountError != null) {
            Text(uiState.amountError, color = Color.Red, fontSize = 12.sp)
        }
        
        // 類型選擇
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onTypeChanged(TransactionType.Expense) },
                modifier = Modifier.weight(1f)
            ) {
                Text("支出")
            }
            Button(
                onClick = { onTypeChanged(TransactionType.Income) },
                modifier = Modifier.weight(1f)
            ) {
                Text("收入")
            }
        }
        
        // 分類選擇
        DropdownMenu(
            expanded = false,
            onDismissRequest = {},
            modifier = Modifier.fillMaxWidth()
        ) {
            uiState.categories.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.name) },
                    onClick = { onCategorySelected(category) }
                )
            }
        }
        
        // 新增按鈕
        Button(
            onClick = { onAddClick { /* 導航回首頁 */ } },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = !uiState.isSaving
        ) {
            Text(if (uiState.isSaving) "新增中..." else "新增交易")
        }
    }
}
```

#### 2.3 完善 Route

```kotlin
@Composable
fun TransactionRoute(
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val transactionViewModel: TransactionViewModel = viewModel(
        factory = TransactionViewModelFactory(
            userId = UserSession.getCurrentUserId(),
            userAccount = UserSession.getCurrentUserAccount()
        )
    )
    
    TransactionScreen(
        uiState = transactionViewModel.uiState,
        onAmountChanged = { transactionViewModel.onAmountChanged(it) },
        onTypeChanged = { transactionViewModel.onTypeChanged(it) },
        onCategorySelected = { transactionViewModel.onCategorySelected(it) },
        onAccountSelected = { transactionViewModel.onAccountSelected(it) },
        onAddClick = { onSuccess ->
            transactionViewModel.onAddClick {
                scope.launch {
                    snackbarHostState.showSnackbar("交易新增成功！")
                    delay(500)
                    onNavigateBack?.invoke()
                }
                onNavigateBack?.invoke()
            }
        },
        modifier = modifier
    )
}
```

---

## 階段四：測試驗證

### 1. 單元測試

```kotlin
@Test
fun testAmountValidation() {
    val viewModel = TransactionViewModel(...)
    
    // 測試空金額
    viewModel.onAmountChanged("")
    assertEquals("請輸入金額", viewModel.uiState.value.amountError)
    
    // 測試無效格式
    viewModel.onAmountChanged("abc")
    assertEquals("金額格式不正確", viewModel.uiState.value.amountError)
    
    // 測試有效金額
    viewModel.onAmountChanged("100")
    assertNull(viewModel.uiState.value.amountError)
}
```

### 2. UI 測試

```kotlin
@Test
fun testTransactionScreenUI() {
    composeTestRule.setContent {
        TransactionScreen(
            uiState = TransactionUiState(amount = "100"),
            onAmountChanged = {},
            onTypeChanged = {},
            onCategorySelected = {},
            onAccountSelected = {},
            onAddClick = {}
        )
    }
    
    // 驗證金額輸入框顯示
    composeTestRule.onNodeWithText("100").assertExists()
    
    // 驗證新增按鈕顯示
    composeTestRule.onNodeWithText("新增交易").assertExists()
}
```

### 3. 功能測試

**測試清單：**
```
✅ 輸入金額 → 驗證錯誤消失
✅ 選擇分類 → 分類更新
✅ 選擇帳戶 → 帳戶更新
✅ 點擊新增 → 交易保存
✅ 返回首頁 → 新交易顯示
✅ 金額為 0 → 顯示錯誤
✅ 不選分類 → 顯示錯誤
✅ 網絡錯誤 → 顯示錯誤訊息
```

---

## My Money 專案案例

### 案例 1：登入功能開發

**需求：** 用戶能使用帳號密碼登入

**開發流程：**

```
1. 需求分析（30 分鐘）
   - 用戶輸入帳號和密碼
   - 系統驗證帳號密碼
   - 登入成功後導航到首頁
   - 登入失敗顯示錯誤訊息

2. 架構設計（30 分鐘）
   - 設計 LoginUiState（帳號、密碼、錯誤、加載狀態）
   - 設計 LoginViewModel（驗證、登入邏輯）
   - 設計 LoginScreen（UI 布局）
   - 設計 LoginRoute（連接層）

3. 開發實施（2 小時）
   - 搭建框架（45 分鐘）
   - 實現 ViewModel 邏輯（45 分鐘）
   - 完善 Screen UI（30 分鐘）

4. 測試驗證（1 小時）
   - 測試帳號驗證
   - 測試密碼驗證
   - 測試登入成功
   - 測試登入失敗
```

**文件清單：**
- ✅ LoginUiState.kt
- ✅ LoginViewModel.kt
- ✅ LoginScreen.kt
- ✅ LoginRoute.kt

### 案例 2：交易功能開發

**需求：** 用戶能新增交易記錄

**開發流程：**

```
1. 需求分析（30 分鐘）
   - 用戶輸入金額、分類、帳戶、備註、日期
   - 系統驗證輸入
   - 保存到 Firestore
   - 返回首頁自動顯示新交易

2. 架構設計（45 分鐘）
   - 設計 TransactionUiState（15 個字段）
   - 設計 TransactionViewModel（複雜驗證邏輯）
   - 設計 TransactionScreen（多個輸入框）
   - 設計 TransactionRoute（userId 注入）

3. 開發實施（3 小時）
   - 搭建框架（45 分鐘）
   - 實現 ViewModel 邏輯（1 小時）
   - 完善 Screen UI（1 小時 15 分鐘）

4. 測試驗證（1.5 小時）
   - 測試各個字段驗證
   - 測試交易保存
   - 測試首頁自動更新
```

**文件清單：**
- ✅ TransactionUiState.kt
- ✅ TransactionViewModel.kt
- ✅ TransactionScreen.kt
- ✅ TransactionRoute.kt
- ✅ TransactionViewModelFactory.kt

### 案例 3：首頁功能開發

**需求：** 顯示當前用戶的交易列表

**開發流程：**

```
1. 需求分析（20 分鐘）
   - 顯示交易列表
   - 按日期排序
   - 支持下拉刷新
   - 顯示空狀態

2. 架構設計（20 分鐘）
   - 設計 HomeUiState（交易列表、加載狀態）
   - 設計 HomeViewModel（加載交易、刷新）
   - 設計 HomeScreen（列表布局）
   - 設計 HomeRoute（自動刷新）

3. 開發實施（1.5 小時）
   - 搭建框架（30 分鐘）
   - 實現 ViewModel 邏輯（30 分鐘）
   - 完善 Screen UI（30 分鐘）

4. 測試驗證（1 小時）
   - 測試交易列表顯示
   - 測試用戶隔離
   - 測試自動刷新
```

**文件清單：**
- ✅ HomeScreen.kt
- ✅ HomeRoute.kt
- ✅ HomeViewModel.kt

---

## 最佳實踐總結

### ✅ 做這些事

1. **先設計 UiState** - 確定狀態結構後，其他文件會很穩定
2. **搭建框架** - 確保所有文件都能互相連結
3. **逐步完善** - 先做大框架，再完善細節
4. **邊開發邊測試** - 不要等到全部完成再測試
5. **寫清楚註解** - 幫助自己和他人理解代碼

### ❌ 避免這些事

1. **直接寫 Screen** - 容易導致後續反覆修改
2. **一次性完成** - 容易遺漏邊界情況
3. **忽視驗證** - 導致用戶體驗差
4. **沒有測試** - 導致線上 bug
5. **代碼沒有註解** - 難以維護

### 📊 開發效率對比

| 方法 | 時間 | 質量 | 可維護性 |
|------|------|------|---------|
| 先 UiState，再框架，再細節 | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| 直接寫代碼 | ⭐ | ⭐⭐ | ⭐ |
| 先寫 Screen，再設計 UiState | ⭐⭐ | ⭐⭐⭐ | ⭐⭐ |

---

**最後更新**：2025-11-27
