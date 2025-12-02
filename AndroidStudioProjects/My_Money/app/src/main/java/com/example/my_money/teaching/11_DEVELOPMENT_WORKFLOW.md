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

不需要一開始就完整實現所有方法。可以先用 Snackbar 或空 lambda，後來再補充。

**實務做法：**
```kotlin
// 第 1 步：Route 中先用 Snackbar（或空 lambda）
onAmountChanged = { 
    scope.launch {
        snackbarHostState.showSnackbar("金額改變")
    }
}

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
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    // ...
)
```

#### 2. 完善 Screen UI
```kotlin
// 添加實際的 UI 組件
@Composable
fun TransactionScreen(
    uiState: TransactionUiState,
    // ... 其他參數
) {
    Column {
        // 金額輸入框
        OutlinedTextField(
            value = uiState.amount,
            onValueChange = onAmountChanged,
            label = { Text("金額") }
        )
        
        // 錯誤訊息
        if (uiState.amountError != null) {
            Text(uiState.amountError, color = Color.Red)
        }
        
        // ... 其他 UI
    }
}
```

#### 3. 實現 ViewModel 邏輯
```kotlin
// 實現所有方法
class TransactionViewModel : ViewModel() {
    fun onAmountChanged(newAmount: String) {
        // 驗證金額
        val error = if (newAmount.isEmpty()) "請輸入金額" else null
        updateUiState { it.copy(amount = newAmount, amountError = error) }
    }
    
    fun onSubmitClick(onSuccess: () -> Unit) {
        // 驗證所有字段
        if (uiState.amount.isEmpty()) {
            updateUiState { it.copy(amountError = "請輸入金額") }
            return
        }
        
        // 提交交易
        viewModelScope.launch {
            updateUiState { it.copy(isLoading = true) }
            try {
                transactionRepository.addTransaction(...)
                updateUiState { it.copy(isLoading = false, successMessage = "新增成功") }
                onSuccess()
            } catch (e: Exception) {
                updateUiState { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
}
```

#### 4. 測試
```kotlin
// 測試各個功能
// 1. 輸入金額，驗證錯誤訊息
// 2. 選擇類別，驗證狀態更新
// 3. 提交交易，驗證成功訊息
// ...
```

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

---

## 實務建議

### 快速開發流程

```
第 1 步：快速設計 UiState（主要字段）
    ↓
第 2 步：寫 Screen 雛形，回調先用 Snackbar（或空 lambda）
    ↓
第 3 步：補充遺漏的狀態（例如驗證錯誤）
    ↓
第 4 步：實現 ViewModel
    ↓
第 5 步：Route 中連接真實的 ViewModel 方法
    ↓
第 6 步：完善 Screen UI
    ↓
第 7 步：測試
```

**這樣做的好處：**
- ✅ 快速看到 UI 效果
- ✅ 邊開發邊補充功能
- ✅ 避免大量重複修改
- ✅ 最後 UiState 是穩定的

---

## 總結

### 核心原則

1. **先搭框架** - 確保所有文件都能互相連結
2. **UiState 優先** - 確定狀態結構後，其他文件會很穩定
3. **逐步完善** - 先做大框架，再完善細節
4. **避免返工** - 好的設計可以避免大量修改

### 最佳實踐

| 階段 | 做什麼 | 時間 |
|------|--------|------|
| 1 | 需求分析 + UiState 設計 | 10-15 分鐘 |
| 2 | Screen 框架 + ViewModel 框架 + Route 框架 | 20-30 分鐘 |
| 3 | 完善 UiState 字段 | 5-10 分鐘 |
| 4 | 實現 ViewModel 邏輯 | 30-45 分鐘 |
| 5 | 完善 Screen UI | 20-30 分鐘 |
| 6 | 測試 | 15-20 分鐘 |

**總計：2-3 小時完成一個功能**

---

**最後更新**：2025-11-27
