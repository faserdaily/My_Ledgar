# 💰 交易功能完整邏輯說明

本文檔詳細說明 My Money 專案中交易功能的完整邏輯，包括數據模型、業務流程、驗證規則、狀態管理等所有細節。

---

## 📋 目錄

1. [交易數據模型](#1-交易數據模型)
2. [交易流程總Ｈ覽](#2-交易流程總覽)
3. [新增交易流程](#3-新增交易流程)
4. [編輯交易流程](#4-編輯交易流程)
5. [表單驗證邏輯](#5-表單驗證邏輯)
6. [帳戶與付款方式關聯](#6-帳戶與付款方式關聯)
7. [分類與交易類型關聯](#7-分類與交易類型關聯)
8. [狀態管理機制](#8-狀態管理機制)
9. [數據持久化](#9-數據持久化)
10. [UI 交互流程](#10-ui-交互流程)

---

## 1. 交易數據模型

### 1.1 Transaction 模型結構

```kotlin
data class Transaction(
    val id: String? = null,                    // Firestore 文件 ID
    val userId: String = "",                   // 使用者 ID（多用戶隔離）
    val userAccount: String = "",              // 使用者帳號（顯示用）
    val amount: Double,                       // 交易金額（正數）
    val type: TransactionType,                // 交易類型（收入/支出）
    val categoryId: String,                   // 分類 ID
    val accountId: String? = null,            // 帳戶 ID（可選）
    val paymentMethod: PaymentMethod,         // 付款方式
    val status: TransactionStatus,            // 交易狀態
    val date: Any,                            // 交易日期（時間戳）
    val notes: String? = null,                // 備註（可選）
    val createdAt: Any,                       // 建立時間
    val updatedAt: Any? = null                // 更新時間（編輯時更新）
)
```

### 1.2 核心枚舉類型

#### TransactionType（交易類型）
- **Income（收入）**：增加資產的交易，如薪資、獎金、投資收益
- **Expense（支出）**：減少資產的交易，如餐飲、交通、購物

#### PaymentMethod（付款方式）
- **Cash（現金）**：現金付款
- **CreditCard（信用卡）**：信用卡付款
- **DigitalWallet（電子支付）**：Line Pay、Apple Pay 等
- **BankTransfer（銀行轉帳）**：銀行轉帳或匯款
- **Other（其他）**：其他付款方式

#### TransactionStatus（交易狀態）
- **Pending（待處理）**：尚未結清或確認
- **Cleared（已結清）**：已確認完成
- **Overdue（逾期）**：已超過應付款日
- **Cancelled（已取消）**：交易作廢或撤銷

### 1.3 數據關聯

```
Transaction
├── userId → User.id（多用戶隔離）
├── categoryId → Category.id（分類關聯）
└── accountId → Account.id（帳戶關聯，可選）
```

---

## 2. 交易流程總覽

### 2.1 主要操作

1. **新增交易**：用戶填寫表單 → 驗證 → 保存到 Firestore → 返回首頁
2. **編輯交易**：載入現有交易 → 填充表單 → 修改 → 驗證 → 更新 Firestore → 返回首頁
3. **刪除交易**：長按交易卡片 → 確認對話框 → 刪除 Firestore 記錄 → 刷新列表

### 2.2 架構層級

```
UI 層（TransactionScreen）
    ↓ 事件回呼
ViewModel 層（TransactionViewModel）
    ↓ 業務邏輯處理
Repository 層（TransactionRepository）
    ↓ 數據操作
Firestore 數據庫
```

---

## 3. 新增交易流程

### 3.1 初始化階段

**觸發時機**：用戶點擊「新增交易」按鈕

**流程步驟**：

1. **TransactionRoute 創建 ViewModel**
   ```kotlin
   val transactionViewModel = viewModel(
       factory = object : ViewModelProvider.Factory {
           override fun <T : ViewModel> create(modelClass: Class<T>): T {
               return TransactionViewModel(
                   userId = UserSession.currentUserId,
                   userAccount = UserSession.currentUserAccount
               ) as T
           }
       }
   )
   ```

2. **ViewModel init 階段**
   - 載入分類列表（`loadCategories()`）
   - 載入帳戶列表（`loadAccounts()`）
   - 初始化 UI 狀態（預設值）

3. **UI 渲染**
   - TransactionScreen 接收 `transactionUiState`
   - 顯示表單欄位（必填欄位 + 選填欄位）

### 3.2 表單填寫階段

**必填欄位**：
1. **金額**：用戶輸入數字字符串
2. **交易類型**：選擇「收入」或「支出」
3. **類別**：根據交易類型顯示對應分類列表
4. **付款方式**：選擇付款方式（現金、信用卡等）
5. **帳戶**：根據付款方式過濾可用帳戶

**選填欄位**：
- 交易狀態（根據付款方式動態過濾）
- 備註
- 日期（預設當前時間）

### 3.3 表單驗證階段

**觸發時機**：用戶點擊「提交」按鈕

**驗證規則**：

1. **金額驗證**
   ```kotlin
   val amount: Double = uiState.amount.toDoubleOrNull() ?: 0.0
   if (amount <= 0) {
       amountError = "金額必須大於 0"
       isValid = false
   }
   ```

2. **分類驗證**
   ```kotlin
   if (uiState.selectedCategory == null) {
       categoryError = "請選擇類別"
       isValid = false
   }
   ```

3. **付款方式驗證**
   ```kotlin
   if (uiState.availableAccounts.isEmpty()) {
       paymentMethodError = "請先創建 [帳戶類型] 帳戶"
       isValid = false
   }
   ```

### 3.4 保存階段

**流程步驟**：

1. **驗證通過後，設置保存狀態**
   ```kotlin
   updateUiState { currentState ->
       currentState.copy(isSaving = true, error = null)
   }
   ```

2. **創建 Transaction 對象**
   ```kotlin
   val transaction = Transaction(
       userId = userId,
       userAccount = userAccount,
       amount = amount,
       type = uiState.type,
       categoryId = uiState.selectedCategory?.id ?: "",
       accountId = uiState.accountId.ifEmpty { null },
       paymentMethod = uiState.paymentMethod,
       status = uiState.status,
       notes = uiState.notes.ifEmpty { null },
       date = uiState.selectedDate
   )
   ```

3. **調用 Repository 保存**
   ```kotlin
   val result: String? = transactionRepository.addTransaction(transaction)
   ```

4. **處理結果**
   - 成功：顯示 Snackbar → 延遲 500ms → 調用 `onSuccess()` 返回首頁
   - 失敗：更新 `error` 狀態 → LaunchedEffect 監聽並顯示 Snackbar 錯誤訊息

---

## 4. 編輯交易流程

### 4.1 載入階段

**觸發時機**：用戶點擊交易卡片，傳入 `transactionId`

**流程步驟**：

1. **TransactionRoute 檢測編輯模式**
   ```kotlin
   LaunchedEffect(transactionId) {
       if (transactionId != null) {
           transactionViewModel.loadTransaction(transactionId)
       }
   }
   ```

2. **ViewModel 載入交易數據**
   ```kotlin
   fun loadTransaction(transactionId: String) {
       viewModelScope.launch {
           val transaction = transactionRepository.getTransaction(transactionId)
           // 填充表單狀態
       }
   }
   ```

3. **填充表單狀態**
   - 金額：`transaction.amount` → `String.format("%.2f", amount)`
   - 交易類型：`transaction.type`
   - 分類：根據 `categoryId` 查找對應分類
   - 帳戶：根據 `accountId` 查找對應帳戶
   - 付款方式：`transaction.paymentMethod`
   - 狀態：`transaction.status`
   - 備註：`transaction.notes`
   - 日期：轉換時間戳

4. **過濾可用帳戶**
   - 根據付款方式過濾可用帳戶列表
   - 如果沒有可用帳戶，顯示錯誤訊息

### 4.2 修改階段

與新增流程相同，用戶可以修改任何欄位。

### 4.3 更新階段

**流程步驟**：

1. **驗證表單**（與新增相同）

2. **創建 Transaction 對象（包含 id）**
   ```kotlin
   val transaction = Transaction(
       id = uiState.editingTransactionId,  // 關鍵：包含 id
       // ... 其他欄位
   )
   ```

3. **調用 Repository 更新**
   ```kotlin
   val result: Boolean = transactionRepository.updateTransaction(transaction)
   ```

4. **自動更新時間戳**
   ```kotlin
   val updatedTransaction = transaction.copy(
       updatedAt = firestoreRepoTransaction.serverTimestamp()
   )
   ```

---

## 5. 表單驗證邏輯

### 5.1 驗證時機

- **即時驗證**：用戶輸入時清除錯誤（如金額輸入時清除 `amountError`）
- **提交驗證**：點擊提交按鈕時執行完整驗證

### 5.2 驗證規則詳解

#### 金額驗證
- **規則**：必須是有效的數字，且大於 0
- **錯誤訊息**：「金額必須大於 0」
- **實現**：`amount.toDoubleOrNull() ?: 0.0`

#### 分類驗證
- **規則**：必須選擇一個分類
- **錯誤訊息**：「請選擇類別」
- **實現**：檢查 `selectedCategory != null`

#### 付款方式驗證
- **規則**：選擇的付款方式必須有對應類型的帳戶可用
- **錯誤訊息**：「請先創建 [帳戶類型] 帳戶」
- **實現**：檢查 `availableAccounts.isEmpty()`

### 5.3 驗證錯誤顯示

```kotlin
// UI 狀態中的錯誤欄位
data class TransactionUiState(
    val amountError: String? = null,
    val categoryError: String? = null,
    val paymentMethodError: String? = null,
    val accountError: String? = null
)

// UI 顯示錯誤
if (transactionUiState.amountError != null) {
    Text(
        text = transactionUiState.amountError,
        color = MaterialTheme.colorScheme.error
    )
}
```

---

## 6. 帳戶與付款方式關聯

### 6.1 關聯規則

**設計原理**：不同的付款方式需要對應類型的帳戶

| 付款方式 | 對應帳戶類型 |
|---------|------------|
| 現金（Cash） | 現金帳戶（Cash） |
| 信用卡（CreditCard） | 信用卡帳戶（CreditCard） |
| 電子支付（DigitalWallet） | 電子支付帳戶（EWallet） |
| 銀行轉帳（BankTransfer） | 銀行帳戶（Bank） |
| 其他（Other） | 所有帳戶類型 |

### 6.2 實現邏輯

**在 PaymentMethod 中定義映射**：

```kotlin
companion object {
    // 根據付款方式取得對應的帳戶類型列表
    fun getAccountTypesByPaymentMethod(paymentMethod: PaymentMethod): List<AccountType> {
        return when (paymentMethod) {
            Cash -> listOf(AccountType.Cash)
            CreditCard -> listOf(AccountType.CreditCard)
            DigitalWallet -> listOf(AccountType.EWallet)
            BankTransfer -> listOf(AccountType.Bank)
            Other -> AccountType.values()  // 所有類型
        }
    }
}
```

**在 ViewModel 中過濾帳戶**：

```kotlin
fun onPaymentMethodChanged(newMethod: PaymentMethod) {
    // 取得對應的帳戶類型
    val accountTypes = PaymentMethod.getAccountTypesByPaymentMethod(newMethod)
    
    // 過濾可用帳戶
    val filteredAccounts = currentState.accounts.filter { account ->
        accountTypes.contains(account.type)
    }
    
    // 更新狀態
    updateUiState { currentState ->
        currentState.copy(
            paymentMethod = newMethod,
            availableAccounts = filteredAccounts,
            accountError = if (filteredAccounts.isEmpty()) {
                "請先創建 ${getAccountTypeName(newMethod)} 帳戶"
            } else null
        )
    }
}
```

### 6.3 動態過濾流程

1. **用戶選擇付款方式**
2. **ViewModel 根據付款方式取得對應帳戶類型**
3. **過濾用戶的所有帳戶，只顯示匹配的帳戶**
4. **如果沒有可用帳戶，顯示錯誤訊息並禁用帳戶選擇**

---

## 7. 分類與交易類型關聯

### 7.1 關聯規則

**設計原理**：分類必須與交易類型匹配

- **收入分類**：只能用於收入交易
- **支出分類**：只能用於支出交易

### 7.2 實現邏輯

**載入分類時過濾**：

```kotlin
fun onTypeChanged(newType: TransactionType) {
    updateUiState { currentState ->
        currentState.copy(
            type = newType,
            selectedCategory = null  // 清除之前選擇的分類
        )
    }
    loadCategoriesByType(newType)
}

private fun loadCategoriesByType(type: TransactionType) {
    viewModelScope.launch {
        val allCategories = categoryRepository.getAllCategories()
        val filteredCategories = allCategories.filter { it.type == type }
        
        updateUiState { currentState ->
            currentState.copy(categories = filteredCategories)
        }
    }
}
```

### 7.3 切換交易類型流程

1. **用戶切換交易類型（收入 ↔ 支出）**
2. **清除已選擇的分類**
3. **重新載入對應類型的分類列表**
4. **更新 UI 顯示新的分類選項**

---

## 8. 狀態管理機制

### 8.1 UI 狀態結構

```kotlin
data class TransactionUiState(
    // 表單輸入
    val amount: String = "",
    val type: TransactionType = TransactionType.Expense,
    val selectedCategory: Category? = null,
    val accountId: String = "",
    val selectedAccount: Account? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.Cash,
    val status: TransactionStatus = TransactionStatus.Cleared,
    val notes: String = "",
    val selectedDate: Long = System.currentTimeMillis(),
    
    // 下拉選單數據
    val categories: List<Category> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val availableAccounts: List<Account> = emptyList(),
    val availablePaymentMethods: List<PaymentMethod> = PaymentMethod.values(),
    
    // 編輯模式
    val editingTransactionId: String? = null,
    
    // 加載狀態
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    
    // 錯誤和成功訊息
    val error: String? = null,
    val successMessage: String? = null,
    
    // 表單驗證錯誤
    val amountError: String? = null,
    val categoryError: String? = null,
    val paymentMethodError: String? = null,
    val accountError: String? = null
)
```

### 8.2 狀態更新模式

**使用 `copy()` 創建新狀態**：

```kotlin
private fun updateUiState(update: (TransactionUiState) -> TransactionUiState) {
    _uiState = update(_uiState)
}

// 使用範例
updateUiState { currentState ->
    currentState.copy(
        amount = newAmount,
        amountError = null  // 清除錯誤
    )
}
```

### 8.3 狀態不可變性

- **原則**：始終創建新狀態實例，不修改現有狀態
- **好處**：易於追蹤狀態變化、支持 Compose 重組、避免並發問題

---

## 9. 數據持久化

### 9.1 Firestore 數據結構

**Collection：`transactions`**

**Document 結構**：
```json
{
  "userId": "user123",
  "userAccount": "test@example.com",
  "amount": 1000.0,
  "type": "EXPENSE",
  "categoryId": "cat123",
  "accountId": "acc456",
  "paymentMethod": "CASH",
  "status": "CLEARED",
  "date": Timestamp,
  "notes": "午餐",
  "createdAt": Timestamp,
  "updatedAt": Timestamp
}
```

### 9.2 Repository 操作

#### 新增交易
```kotlin
suspend fun addTransaction(transaction: Transaction): String? {
    val data: Map<String, Any> = transaction.toMap()
    return firestoreRepoTransaction.addDocument(collectionName, data)
}
```

#### 更新交易
```kotlin
suspend fun updateTransaction(transaction: Transaction): Boolean {
    if (transaction.id != null) {
        val updatedTransaction = transaction.copy(
            updatedAt = firestoreRepoTransaction.serverTimestamp()
        )
        val data: Map<String, Any> = updatedTransaction.toMap()
        return firestoreRepoTransaction.updateDocument(
            collectionName, 
            transaction.id, 
            data
        )
    }
    return false
}
```

#### 查詢交易
```kotlin
// 根據用戶 ID 查詢（按日期倒序）
suspend fun getTransactionsByUserId(userId: String): List<Transaction> {
    val allTransactions = getAllTransactions()
    val userTransactions = allTransactions.filter { it.userId == userId }
    
    // 按日期倒序排列
    return userTransactions.sortedByDescending { transaction ->
        val transactionDate: Long = when (val dateValue = transaction.date) {
            is Long -> dateValue
            is Timestamp -> dateValue.toDate().time
            else -> 0L
        }
        transactionDate
    }
}
```

### 9.3 時間戳處理

**建立時間**：使用 `FieldValue.serverTimestamp()`（Firestore 自動設置）

**更新時間**：
- 新增時：不設置 `updatedAt`（保持 `null`）
- 更新時：設置為 `FieldValue.serverTimestamp()`

**交易日期**：
- 預設：當前時間
- 用戶可修改：選擇特定日期和時間

---

## 10. UI 交互流程

### 10.1 表單欄位順序

**必填欄位區域**：
1. 金額 *
2. 交易類型 *
3. 類別 *
4. 付款方式 *
5. 帳戶 *

**選填欄位區域**：
1. 交易狀態
2. 備註
3. 日期

### 10.2 事件處理流程

```
用戶操作
    ↓
UI 組件觸發回呼
    ↓
TransactionRoute 轉發
    ↓
ViewModel 處理邏輯
    ↓
更新 UI 狀態
    ↓
Compose 重組 UI
```

### 10.3 關鍵交互點

#### 金額輸入
```kotlin
OutlinedTextField(
    value = transactionUiState.amount,
    onValueChange = { newValue ->
        onAmountChanged(newValue)  // 清除錯誤
    },
    isError = transactionUiState.amountError != null
)
```

#### 交易類型切換
```kotlin
TransactionTypeSelector(
    selectedType = transactionUiState.type,
    onTypeChanged = { newType ->
        onTypeChanged(newType)  // 重新載入分類
    }
)
```

#### 付款方式選擇
```kotlin
PaymentMethodSelector(
    selectedMethod = transactionUiState.paymentMethod,
    onMethodChanged = { newMethod ->
        onPaymentMethodChanged(newMethod)  // 過濾帳戶
    }
)
```

#### 帳戶選擇
```kotlin
AccountSelector(
    selectedAccount = transactionUiState.selectedAccount,
    accounts = transactionUiState.availableAccounts,  // 已過濾的列表
    onAccountSelected = { account ->
        onAccountSelected(account)  // 更新帳戶和付款方式
    }
)
```

### 10.4 交易狀態過濾

**根據付款方式動態顯示可用狀態**：

```kotlin
companion object {
    fun getAvailableStatusesByPaymentMethod(
        paymentMethod: PaymentMethod
    ): List<TransactionStatus> {
        return when (paymentMethod) {
            PaymentMethod.Cash -> listOf(TransactionStatus.Cleared)
            PaymentMethod.CreditCard -> listOf(
                TransactionStatus.Pending,
                TransactionStatus.Cleared,
                TransactionStatus.Overdue,
                TransactionStatus.Cancelled
            )
            // ... 其他付款方式
        }
    }
}
```

**設計原理**：
- **現金**：立即完成，只有「已結清」
- **信用卡**：有帳單週期，支持所有狀態
- **電子支付/銀行轉帳**：需要確認時間，支持「待處理」和「已結清」

---

## 11. 特殊邏輯說明

### 11.1 帳戶選擇的雙向關聯

**場景**：用戶先選擇帳戶，再選擇付款方式

**處理邏輯**：

```kotlin
fun onAccountSelected(account: Account) {
    // 根據帳戶類型取得對應的付款方式列表
    val availablePaymentMethods = 
        PaymentMethod.getPaymentMethodsByAccountType(account.type)
    
    // 如果當前付款方式不在可用列表中，選擇第一個可用的
    val newPaymentMethod = if (availablePaymentMethods.contains(
        currentState.paymentMethod
    )) {
        currentState.paymentMethod
    } else {
        availablePaymentMethods.firstOrNull() ?: PaymentMethod.Cash
    }
    
    // 根據新的付款方式重新過濾帳戶
    // ...
}
```

### 11.2 編輯模式的數據載入

**關鍵點**：
1. 載入交易數據時，同時載入分類和帳戶列表
2. 根據交易的付款方式過濾可用帳戶
3. 如果沒有可用帳戶，顯示錯誤訊息（但不阻止編輯）

### 11.3 錯誤訊息的清除時機

- **輸入時清除**：用戶開始輸入時清除對應欄位的錯誤
- **選擇時清除**：用戶選擇選項時清除對應欄位的錯誤
- **提交時設置**：驗證失敗時設置錯誤訊息

---

## 12. 最佳實踐總結

### 12.1 狀態管理
- ✅ 使用 `copy()` 創建新狀態
- ✅ 集中管理所有 UI 狀態
- ✅ 分離表單狀態和業務邏輯狀態

### 12.2 驗證邏輯
- ✅ 即時驗證 + 提交驗證
- ✅ 清晰的錯誤訊息
- ✅ 驗證失敗時阻止提交

### 12.3 數據關聯
- ✅ 付款方式與帳戶類型關聯
- ✅ 交易類型與分類關聯
- ✅ 付款方式與交易狀態關聯

### 12.4 用戶體驗
- ✅ 必填欄位明確標記（*）
- ✅ 動態過濾可用選項
- ✅ 清晰的錯誤提示
- ✅ 載入狀態提示

---

## 13. 常見問題解答

### Q1: 為什麼付款方式是必填欄位？
**A**: 付款方式決定了可用帳戶的類型，是交易記錄的重要屬性。如果沒有對應類型的帳戶，會提示用戶先創建帳戶。

### Q2: 編輯交易時，如果付款方式沒有對應帳戶怎麼辦？
**A**: 系統會顯示錯誤訊息，但不阻止編輯。用戶可以修改付款方式或先創建對應類型的帳戶。

### Q3: 為什麼交易金額是正數？
**A**: 金額本身是正數，交易類型（收入/支出）決定金額的意義。這樣設計可以統一處理，避免負數計算的複雜性。

### Q4: 交易狀態如何與付款方式關聯？
**A**: 不同的付款方式有不同的交易生命週期。例如現金交易立即完成，只有「已結清」狀態；信用卡交易有帳單週期，支持所有狀態。

### Q5: 為什麼要按日期倒序排列交易？
**A**: 用戶通常最關心最近的交易記錄，倒序排列可以讓最新交易顯示在最上方，提升用戶體驗。

---

## 14. 相關文件

- **[15_DATA_MODELS.md](./15_DATA_MODELS.md)** - 數據模型設計指南
- **[13_NAVIGATION.md](./13_NAVIGATION.md)** - Navigation 架構說明
- **[12_APP_DEVELOPMENT_PROCESS.md](./12_APP_DEVELOPMENT_PROCESS.md)** - App 開發流程

---

**最後更新**：2025-01-XX  
**版本**：1.0  
**作者**：My Money 開發團隊

