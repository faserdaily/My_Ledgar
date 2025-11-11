# 資料模型說明文件

## 📁 檔案結構

所有資料模型和 Repository 都位於 `com.example.my_money.data` 套件中，並已分類到不同資料夾：

```
data/
├── models/                  # 資料模型
│   ├── TransactionModel.kt      - 交易資料模型
│   ├── CategoryModel.kt         - 類別資料模型
│   ├── AccountModel.kt          - 帳戶資料模型
│   └── BudgetModel.kt           - 預算資料模型
└── repositories/            # Repository
    ├── FirestoreRepository.kt   - 通用 Firestore 操作
    ├── TransactionRepository.kt - 交易 Repository
    ├── CategoryRepository.kt    - 類別 Repository
    ├── AccountRepository.kt     - 帳戶 Repository
    └── BudgetRepository.kt      - 預算 Repository
```

**Package 結構：**
- 模型：`com.example.my_money.data.models`
- Repository：`com.example.my_money.data.repositories`

## 📊 資料模型

### 1. Transaction（交易）

**欄位：**
- `id: String?` - 主鍵（Firestore 文件 ID）
- `amount: Double` - 金額
- `type: TransactionType` - 類型（INCOME 或 EXPENSE）
- `categoryId: String` - 類別參照
- `accountId: String?` - 帳戶參照（可選）
- `date: Any` - 日期時間（使用 serverTimestamp）
- `notes: String?` - 備註（可選）
- `createdAt: Any` - 建立時間
- `updatedAt: Any?` - 更新時間

**Firestore 集合：** `transactions`

### 2. Category（類別）

**欄位：**
- `id: String?` - 主鍵
- `name: String` - 類別名稱（如：餐飲、交通、薪資）
- `type: TransactionType` - 類型（INCOME 或 EXPENSE）
- `icon: String?` - 圖示名稱（可選）
- `color: String?` - 顏色代碼（可選，如 "#FF5722"）

**Firestore 集合：** `categories`

### 3. Account（帳戶）

**欄位：**
- `id: String?` - 主鍵
- `name: String` - 帳戶名稱（如：現金、銀行帳戶）
- `type: AccountType` - 帳戶類型
- `balance: Double` - 目前餘額
- `notes: String?` - 備註（可選）

**AccountType 枚舉：**
- `CASH` - 現金
- `BANK` - 銀行帳戶
- `CREDIT_CARD` - 信用卡
- `E_WALLET` - 電子支付
- `OTHER` - 其他

**Firestore 集合：** `accounts`

### 4. Budget（預算）

**欄位：**
- `id: String?` - 主鍵
- `categoryId: String` - 目標類別
- `period: BudgetPeriod` - 期間類型
- `amount: Double` - 預算金額
- `startDate: Any` - 開始日期
- `endDate: Any?` - 結束日期（可選）
- `notes: String?` - 備註（可選）

**BudgetPeriod 枚舉：**
- `DAILY` - 每日
- `WEEKLY` - 每週
- `MONTHLY` - 每月
- `YEARLY` - 每年

**Firestore 集合：** `budgets`

## 🔧 Repository 使用方式

### TransactionRepository

```kotlin
import com.example.my_money.data.repositories.TransactionRepository
import com.example.my_money.data.models.Transaction
import com.example.my_money.data.models.TransactionType

val repo = TransactionRepository()

// 新增交易
val transaction = Transaction(
    amount = 100.0,
    type = TransactionType.EXPENSE,
    categoryId = "category_id_here",
    accountId = "account_id_here",
    notes = "午餐"
)
val id = repo.addTransaction(transaction)

// 取得所有交易
val transactions = repo.getAllTransactions()

// 根據類別取得交易
val categoryTransactions = repo.getTransactionsByCategory("category_id")

// 根據帳戶取得交易
val accountTransactions = repo.getTransactionsByAccount("account_id")

// 根據類型取得交易
val expenses = repo.getTransactionsByType(TransactionType.EXPENSE)
```

### CategoryRepository

```kotlin
import com.example.my_money.data.repositories.CategoryRepository
import com.example.my_money.data.models.Category
import com.example.my_money.data.models.TransactionType

val repo = CategoryRepository()

// 新增類別
val category = Category(
    name = "餐飲",
    type = TransactionType.EXPENSE,
    icon = "restaurant",
    color = "#FF5722"
)
val id = repo.addCategory(category)

// 取得所有類別
val categories = repo.getAllCategories()

// 取得支出類別
val expenseCategories = repo.getCategoriesByType(TransactionType.EXPENSE)
```

### AccountRepository

```kotlin
import com.example.my_money.data.repositories.AccountRepository
import com.example.my_money.data.models.Account
import com.example.my_money.data.models.AccountType

val repo = AccountRepository()

// 新增帳戶
val account = Account(
    name = "現金",
    type = AccountType.CASH,
    balance = 1000.0
)
val id = repo.addAccount(account)

// 取得所有帳戶
val accounts = repo.getAllAccounts()

// 更新帳戶餘額
repo.updateAccountBalance("account_id", 1500.0)
```

### BudgetRepository

```kotlin
import com.example.my_money.data.repositories.BudgetRepository
import com.example.my_money.data.models.Budget
import com.example.my_money.data.models.BudgetPeriod

val repo = BudgetRepository()

// 新增預算
val budget = Budget(
    categoryId = "category_id",
    period = BudgetPeriod.MONTHLY,
    amount = 5000.0
)
val id = repo.addBudget(budget)

// 取得所有預算
val budgets = repo.getAllBudgets()

// 取得特定類別的預算
val categoryBudgets = repo.getBudgetsByCategory("category_id")
```

## 🔗 資料關聯

- **Transaction** → **Category**：透過 `categoryId` 參照
- **Transaction** → **Account**：透過 `accountId` 參照（可選）
- **Budget** → **Category**：透過 `categoryId` 參照

## 💡 使用建議

1. **初始化資料**：建議先建立預設的類別和帳戶
2. **資料驗證**：在新增交易前，確認 `categoryId` 和 `accountId` 存在
3. **餘額更新**：當新增交易時，記得更新對應帳戶的餘額
4. **時間戳記**：`createdAt` 和 `updatedAt` 會自動使用伺服器時間

## 📝 注意事項

- 所有 Repository 方法都是 `suspend` 函數，需要在 Coroutine 中呼叫
- 文件 ID 由 Firestore 自動產生
- 更新交易時會自動更新 `updatedAt` 時間戳記
- 刪除類別或帳戶前，請確認沒有相關的交易記錄

