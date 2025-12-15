# 資料模型說明文件

## 📁 檔案結構

所有資料模型和 Repository 都位於 `com.example.my_money.data` 套件中，並已分類到不同資料夾：

```
data/
├── models/                  # 資料模型
│   ├── TransactionModel.kt      - 交易資料模型
│   ├── CategoryModel.kt         - 類別資料模型
│   ├── AccountModel.kt          - 帳戶資料模型
│   ├── UserModel.kt             - 使用者資料模型（支援明碼/暗碼）
│   └── GoogleSignInResult.kt    - Google 登入結果
├── repositories/            # Repository
│   ├── FirestoreRepository.kt   - 通用 Firestore 操作
│   ├── TransactionRepository.kt - 交易 Repository
│   ├── CategoryRepository.kt    - 類別 Repository
│   ├── AccountRepository.kt     - 帳戶 Repository
│   ├── CategoryInitializer.kt   - 預設分類初始化
│   ├── GoogleAuthRepository.kt - Google 登入 Repository
│   └── UserRepository.kt        - 使用者 Repository（軟/硬刪除、復原）
└── UserSession.kt          # 用戶會話管理（單例模式）
```

**Package 結構：**
- 模型：`com.example.my_money.data.models`
- Repository：`com.example.my_money.data.repositories`
- 會話管理：`com.example.my_money.data.UserSession`

## 📊 資料模型

### 1. Transaction（交易）

**欄位：**
- `id: String?` - 主鍵（Firestore 文件 ID）
- `amount: Double` - 金額
- `type: TransactionType` - 類型（sealed class）
- `categoryId: String` - 類別參照
- `accountId: String?` - 帳戶參照（可選）
- `paymentMethod: PaymentMethod` - 付款方式（sealed class）
- `status: TransactionStatus` - 交易狀態（sealed class）
- `date: Any` - 日期時間（使用 serverTimestamp）
- `notes: String?` - 備註（可選）
- `createdAt: Any` - 建立時間
- `updatedAt: Any?` - 更新時間

**TransactionType（sealed class）**
- `Income` (value: "INCOME") - 收入
- `Expense` (value: "EXPENSE") - 支出

**PaymentMethod（sealed class）**
- `Cash` (value: "CASH") - 現金付款
- `CreditCard` (value: "CREDIT_CARD") - 信用卡付款
- `DigitalWallet` (value: "DIGITAL_WALLET") - 電子支付
- `BankTransfer` (value: "BANK_TRANSFER") - 銀行轉帳或匯款
- `Other` (value: "OTHER") - 其他付款方式

**TransactionStatus（sealed class）**
- `Pending` (value: "PENDING") - 待處理
- `Cleared` (value: "CLEARED") - 已結清
- `Overdue` (value: "OVERDUE") - 逾期
- `Cancelled` (value: "CANCELLED") - 已取消

**Firestore 集合：** `transactions`

### 2. Category（類別）

**欄位：**
- `id: String?` - 主鍵
- `name: String` - 類別名稱（如：餐飲、交通、薪資）
- `type: TransactionType` - 類型（sealed class，參見 Transaction 說明）
- `icon: String?` - 圖示名稱（可選）
- `color: String?` - 顏色代碼（可選，如 "#FF5722"）
- `sortOrder: Int` - 自訂排序權重（數值越小越優先）

**Firestore 集合：** `categories`

### 3. Account（帳戶）

**欄位：**
- `id: String?` - 主鍵
- `userId: String` - 所屬使用者 ID（參照 User 集合，必填）
- `name: String` - 帳戶名稱（如：現金、銀行帳戶）
- `type: AccountType` - 帳戶類型（sealed class）
- `balance: Double` - 目前餘額
- `currency: String` - 帳戶幣別（ISO 4217 代碼）
- `creditLimit: Double?` - 信用額度（信用卡/貸款帳戶）
- `billingCycle: BillingCycle?` - 帳單週期設定
- `isHidden: Boolean` - 是否於 UI 隱藏
- `isClosed: Boolean` - 是否已結清/停用
- `notes: String?` - 備註（可選）

**AccountType（sealed class）**
- `Cash` (value: "CASH") - 現金
- `Bank` (value: "BANK") - 銀行帳戶
- `CreditCard` (value: "CREDIT_CARD") - 信用卡
- `EWallet` (value: "E_WALLET") - 電子支付
- `Other` (value: "OTHER") - 其他

**BillingCycle**
- `statementDay`、`paymentDueDay`、`cycleLengthInDays`

**Firestore 集合：** `accounts`

### 4. Budget（預算）

**欄位：**
- `id: String?` - 主鍵
- `categoryId: String` - 目標類別
- `period: BudgetPeriod` - 期間類型（sealed class）
- `amount: Double` - 預算金額
- `spentAmount: Double` - 已花費金額
- `remainingAmount: Double` - 剩餘金額
- `alertThreshold: Double?` - 提醒閾值（接近時通知）
- `startDate: Any` - 開始日期
- `endDate: Any?` - 結束日期（可選）
- `notes: String?` - 備註（可選）

**BudgetPeriod（sealed class）**
- `Daily` (value: "DAILY") - 每日
- `Weekly` (value: "WEEKLY") - 每週
- `Monthly` (value: "MONTHLY") - 每月
- `Yearly` (value: "YEARLY") - 每年

**Firestore 集合：** `budgets`

### 5. Reminder（提醒）

**欄位：**
- `id: String?` - 主鍵
- `title: String` - 提醒標題
- `message: String?` - 補充訊息
- `transactionId: String?` - 關聯交易（可選）
- `accountId: String?` - 關聯帳戶（可選）
- `remindAt: Any` - 提醒時間
- `status: ReminderStatus` - 狀態（sealed class）
- `createdAt: Any` - 建立時間
- `completedAt: Any?` - 完成時間

**ReminderStatus（sealed class）**
- `Open` (value: "OPEN") - 待處理
- `Completed` (value: "COMPLETED") - 已完成
- `Overdue` (value: "OVERDUE") - 逾期

**Firestore 集合：** `reminders`

### 6. User（使用者）

**欄位：**
- `id: String?` - 主鍵
- `account: String` - 使用者帳號（軟刪除時會改為 "del_" + 原帳號）
- `password: String` - 密碼（可能是明碼或暗碼，取決於 passwordType）
- `passwordType: PasswordType` - 密碼類型（PLAIN 或 ENCRYPTED）

**PasswordType（enum）**
- `PLAIN` - 明碼：直接儲存原始密碼（用於開發/展示）
- `ENCRYPTED` - 暗碼：使用 SHA-256 雜湊後儲存（提高安全性）

**注意事項：**
- 支援明碼和暗碼並存，不同使用者可以使用不同的密碼類型
- 預設為明碼（向後相容舊資料）
- 暗碼使用 SHA-256 雜湊，無法還原原始密碼

**Firestore 集合：** `users`

### 7. UserSession（用戶會話管理）

**設計原理：**
- 單例模式（`object`），應用全局只有一個實例
- 存儲當前登入用戶的 ID 和帳號
- 在登入時設置，在登出時清除

**屬性：**
- `currentUserId: String` - 當前登入用戶的 ID
- `currentUserAccount: String` - 當前登入用戶的帳號

**方法：**
- `setCurrentUser(userId: String, account: String)` - 設置當前用戶
- `clearCurrentUser()` - 清除當前用戶
- `isUserLoggedIn(): Boolean` - 檢查是否有用戶登入

**使用場景：**
- 登入成功後設置用戶會話
- ViewModel 創建時獲取當前用戶 ID
- 登出時清除用戶會話

## 🔧 Repository 使用方式

### TransactionRepository

```kotlin
import com.example.my_money.data.repositories.TransactionRepository
import com.example.my_money.data.models.Transaction
import com.example.my_money.data.models.TransactionType
import com.example.my_money.data.models.TransactionStatus
import com.example.my_money.data.models.PaymentMethod

val repo = TransactionRepository()

// 新增交易
val transaction = Transaction(
    amount = 100.0,
    type = TransactionType.Expense,
    categoryId = "category_id_here",
    accountId = "account_id_here",
    paymentMethod = PaymentMethod.CreditCard,
    status = TransactionStatus.Pending,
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
val expenses = repo.getTransactionsByType(TransactionType.Expense)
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
    type = TransactionType.Expense,
    icon = "restaurant",
    color = "#FF5722",
    sortOrder = 10
)
val id = repo.addCategory(category)

// 取得所有類別
val categories = repo.getAllCategories()

// 取得支出類別
val expenseCategories = repo.getCategoriesByType(TransactionType.Expense)
```

### AccountRepository

```kotlin
import com.example.my_money.data.repositories.AccountRepository
import com.example.my_money.data.models.Account
import com.example.my_money.data.models.AccountType
import com.example.my_money.data.models.BillingCycle

val repo = AccountRepository()

// 新增帳戶
val account = Account(
    userId = "user_id_here",  // 所屬使用者 ID
    name = "現金",
    type = AccountType.Cash,
    balance = 1000.0,
    currency = "TWD",
    creditLimit = null,
    billingCycle = BillingCycle(statementDay = 5, paymentDueDay = 25)
)
val id = repo.addAccount(account)

// 取得所有帳戶
val accounts = repo.getAllAccounts()

// 根據使用者 ID 取得帳戶
val userAccounts = repo.getAccountsByUserId("user_id_here")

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
    period = BudgetPeriod.Monthly,
    amount = 5000.0,
    alertThreshold = 4500.0
)
val id = repo.addBudget(budget)

// 取得所有預算
val budgets = repo.getAllBudgets()

// 取得特定類別的預算
val categoryBudgets = repo.getBudgetsByCategory("category_id")

### ReminderRepository

```kotlin
import com.example.my_money.data.repositories.ReminderRepository
import com.example.my_money.data.models.Reminder
import com.example.my_money.data.models.ReminderStatus
import com.google.firebase.firestore.FieldValue

val repo = ReminderRepository()

// 建立提醒
val reminder = Reminder(
    title = "信用卡帳單",
    message = "11/25 前繳款",
    transactionId = "txn_id",
    remindAt = FieldValue.serverTimestamp()
)
val reminderId = repo.addReminder(reminder)

// 取得待處理提醒
val openReminders = repo.getRemindersByStatus(ReminderStatus.Open)

### UserRepository

```kotlin
import com.example.my_money.data.repositories.UserRepository

val repo = UserRepository()

// 註冊使用者
val user = repo.registerUser(
    account = "demo@user.com",
    password = "123456"
)
println("新使用者 ID = ${user.id}")
```

### UserSession

```kotlin
import com.example.my_money.data.UserSession

// 登入成功後設置用戶會話
UserSession.setCurrentUser(
    userId = user.id ?: "",
    account = user.account
)

// 獲取當前用戶 ID（用於創建 ViewModel）
val currentUserId: String = UserSession.currentUserId

// 獲取當前用戶帳號
val currentUserAccount: String = UserSession.currentUserAccount

// 檢查是否有用戶登入
if (UserSession.isUserLoggedIn()) {
    // 執行需要登入的操作
}

// 登出時清除用戶會話
UserSession.clearCurrentUser()
```

## 🔗 資料關聯

- **User** → **Account**：透過 `userId` 參照（一對多）
  - 一個使用者可以有多個帳戶
  - 每個帳戶屬於一個使用者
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
- **UserSession** 是全局單例，應用重啟後會重置，不持久化存儲
- 登入成功後必須調用 `UserSession.setCurrentUser()` 設置會話
- 登出時必須調用 `UserSession.clearCurrentUser()` 清除會話

---

**最後更新**：2025-11-27
