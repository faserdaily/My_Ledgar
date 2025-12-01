# MVVM Clean Architecture 比較指南

## 概述

本文檔比較 MVVM Clean Architecture 在小、中、大型專案中的應用方式，幫助開發者根據專案規模選擇合適的架構設計。

---

## 📊 三種專案規模對比表

| 維度 | 小型專案 | 中型專案 | 大型專案 |
|------|---------|---------|---------|
| **功能模塊** | 3-5 個 | 5-15 個 | 15+ 個 |
| **開發人員** | 1-2 人 | 3-5 人 | 5+ 人 |
| **代碼行數** | < 5,000 行 | 5,000-30,000 行 | > 30,000 行 |
| **複雜度** | 低 | 中 | 高 |
| **測試覆蓋率** | 50-70% | 70-85% | 85-95% |
| **維護難度** | 簡單 | 中等 | 複雜 |
| **層級數量** | 3-4 層 | 4-5 層 | 5-6 層 |

---

## 🏗️ 小型專案架構

### 專案特徵
- **規模**：功能簡單，3-5 個主要模塊
- **示例**：記帳應用、待辦事項應用、簡單計算器
- **開發周期**：1-3 個月
- **團隊規模**：1-2 人

### 架構層級結構

```
小型專案
├── UI 層（Presentation Layer）
│   ├── Screen（UI 組件）
│   ├── Route（導航連接）
│   └── ViewModel（狀態管理）
│
├── 數據層（Data Layer）
│   ├── Model（數據模型）
│   └── Repository（數據訪問）
│
└── 工具層（Utility Layer）
    ├── Logger
    ├── Constants
    └── Extensions
```

### 各層職責詳解

#### 1️⃣ UI 層（Presentation Layer）

**Screen 文件**
```kotlin
// 職責：
// - 構建 UI 界面
// - 接收用戶交互
// - 顯示 ViewModel 的狀態
// - 調用 ViewModel 的方法

// 特點：
// - 無業務邏輯
// - 只負責展示
// - 可組合和重用

@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel,
    onNavigateToHome: () -> Unit
) {
    val account by loginViewModel.account.collectAsState()
    val password by loginViewModel.password.collectAsState()
    val isLoading by loginViewModel.isLoading.collectAsState()
    
    // 只負責 UI 展示，不處理業務邏輯
    Column {
        TextField(value = account, onValueChange = { 
            loginViewModel.updateAccount(it) 
        })
        Button(onClick = { loginViewModel.login() })
    }
}
```

**Route 文件**
```kotlin
// 職責：
// - 創建 ViewModel
// - 連接 Screen 和導航
// - 處理導航邏輯

// 特點：
// - 簡單的連接層
// - 最小化代碼

@Composable
fun LoginRoute(onNavigateToHome: () -> Unit) {
    val loginViewModel: LoginViewModel = viewModel()
    
    LoginScreen(
        loginViewModel = loginViewModel,
        onNavigateToHome = onNavigateToHome
    )
}
```

**ViewModel 文件**
```kotlin
// 職責：
// - 管理 UI 狀態
// - 處理業務邏輯
// - 與 Repository 交互
// - 提供狀態流（StateFlow）

// 特點：
// - 無 UI 代碼
// - 可測試
// - 生命周期感知

class LoginViewModel(
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _account = MutableStateFlow("")
    val account: StateFlow<String> = _account.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    fun login() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                userRepository.login(_account.value, password)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
```

#### 2️⃣ 數據層（Data Layer）

**Model 文件**
```kotlin
// 職責：
// - 定義數據結構
// - 添加數據驗證
// - 提供默認值

// 特點：
// - 純數據類
// - 不包含業務邏輯
// - 可序列化

data class User(
    val id: String = "",           // 用戶唯一識別碼
    val account: String = "",      // 用戶帳號
    val password: String = "",     // 用戶密碼
    val createdAt: Long = 0L       // 創建時間
)
```

**Repository 文件**
```kotlin
// 職責：
// - 抽象數據來源（本地/遠程）
// - 提供統一的數據訪問接口
// - 處理數據轉換
// - 實現業務規則

// 特點：
// - 單一職責
// - 易於測試
// - 易於替換數據源

class UserRepository(
    private val firestore: FirebaseFirestore
) {
    
    // 登入用戶
    suspend fun login(account: String, password: String): User {
        return firestore.collection("users")
            .whereEqualTo("account", account)
            .whereEqualTo("password", password)
            .get()
            .await()
            .documents
            .firstOrNull()
            ?.toObject(User::class.java)
            ?: throw Exception("用戶不存在")
    }
    
    // 創建用戶
    suspend fun createUser(account: String, password: String): User {
        val user = User(
            id = UUID.randomUUID().toString(),
            account = account,
            password = password,
            createdAt = System.currentTimeMillis()
        )
        firestore.collection("users")
            .document(user.id)
            .set(user)
            .await()
        return user
    }
}
```

#### 3️⃣ 工具層（Utility Layer）

```kotlin
// Logger - 日誌工具
object Logger {
    fun d(tag: String, message: String) {
        Log.d(tag, message)
    }
}

// Constants - 常量定義
object Constants {
    const val FIRESTORE_USERS = "users"
    const val FIRESTORE_TRANSACTIONS = "transactions"
}

// Extensions - 擴展函數
fun String.isValidEmail(): Boolean {
    return this.contains("@")
}
```

### 小型專案的簡化策略

#### ✅ 可以簡化的部分

1. **無需 UiState 文件**
   ```kotlin
   // ❌ 不需要額外的 UiState 文件
   // 直接在 ViewModel 中管理狀態
   
   class LoginViewModel : ViewModel() {
       val account = MutableStateFlow("")
       val password = MutableStateFlow("")
       val isLoading = MutableStateFlow(false)
   }
   ```

2. **簡化的 Repository**
   ```kotlin
   // 可以直接使用 Firestore，不需要額外的抽象層
   class UserRepository(private val firestore: FirebaseFirestore) {
       // 直接實現業務邏輯
   }
   ```

3. **最小化的導航**
   ```kotlin
   // 簡單的路由管理
   @Composable
   fun AppNavHost() {
       NavHost(...) {
           composable("login") { LoginRoute(...) }
           composable("home") { HomeRoute(...) }
       }
   }
   ```

### 小型專案示例：My_Money 應用

```
My_Money/
├── ui/
│   ├── login/
│   │   ├── LoginScreen.kt
│   │   ├── LoginRoute.kt
│   │   └── LoginViewModel.kt
│   ├── home/
│   │   ├── HomeScreen.kt
│   │   ├── HomeRoute.kt
│   │   └── HomeViewModel.kt
│   └── transaction/
│       ├── TransactionScreen.kt
│       ├── TransactionRoute.kt
│       └── TransactionViewModel.kt
│
├── data/
│   ├── models/
│   │   ├── User.kt
│   │   ├── Transaction.kt
│   │   └── Account.kt
│   └── repositories/
│       ├── UserRepository.kt
│       ├── TransactionRepository.kt
│       └── AccountRepository.kt
│
└── utils/
    ├── Logger.kt
    └── Constants.kt
```

---

## 🏢 中型專案架構

### 專案特徵
- **規模**：功能較複雜，5-15 個模塊
- **示例**：社交應用、電商應用、內容管理應用
- **開發周期**：3-12 個月
- **團隊規模**：3-5 人

### 架構層級結構

```
中型專案
├── UI 層（Presentation Layer）
│   ├── Screen（UI 組件）
│   ├── Route（導航連接）
│   ├── ViewModel（狀態管理）
│   ├── UiState（狀態數據類）
│   └── Navigation（導航管理）
│
├── Domain 層（業務邏輯層）
│   ├── UseCase（業務用例）
│   └── Entity（業務實體）
│
├── 數據層（Data Layer）
│   ├── Model（數據模型）
│   ├── Repository（數據訪問）
│   ├── DataSource（數據源）
│   └── Mapper（數據轉換）
│
└── 工具層（Utility Layer）
    ├── Logger
    ├── Constants
    ├── Extensions
    └── Validators
```

### 各層職責詳解

#### 1️⃣ UI 層（Presentation Layer）

**UiState 文件**
```kotlin
// 職責：
// - 定義完整的 UI 狀態
// - 集中管理所有 UI 相關的狀態
// - 便於測試和狀態追蹤

// 特點：
// - 不可變數據類
// - 包含所有 UI 狀態
// - 易於序列化

data class TransactionUiState(
    val transactions: List<Transaction> = emptyList(),
    val amount: String = "",
    val category: String = "",
    val date: String = "",
    val notes: String = "",
    
    // 操作狀態
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    
    // 驗證狀態
    val amountError: String? = null,
    val categoryError: String? = null,
    val dateError: String? = null,
    
    // 消息狀態
    val successMessage: String? = null,
    val errorMessage: String? = null,
    
    // 編輯狀態
    val editingTransactionId: String? = null,
    val showDeleteConfirmDialog: Boolean = false
)
```

**ViewModel 文件（中型）**
```kotlin
// 職責：
// - 管理 UiState
// - 調用 UseCase 處理業務邏輯
// - 處理用戶交互
// - 管理狀態轉換

// 特點：
// - 使用 UiState 集中管理狀態
// - 調用 UseCase 而不是直接調用 Repository
// - 複雜的狀態轉換邏輯

class TransactionViewModel(
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TransactionUiState())
    val uiState: StateFlow<TransactionUiState> = _uiState.asStateFlow()
    
    fun addTransaction() {
        viewModelScope.launch {
            updateUiState { it.copy(isSaving = true) }
            try {
                val transaction = Transaction(
                    amount = _uiState.value.amount.toDouble(),
                    category = _uiState.value.category,
                    date = _uiState.value.date,
                    notes = _uiState.value.notes
                )
                createTransactionUseCase(transaction)
                updateUiState { 
                    it.copy(
                        isSaving = false,
                        successMessage = "交易添加成功",
                        amount = "",
                        category = "",
                        date = "",
                        notes = ""
                    )
                }
            } catch (e: Exception) {
                updateUiState { 
                    it.copy(
                        isSaving = false,
                        errorMessage = e.message
                    )
                }
            }
        }
    }
    
    private fun updateUiState(block: (TransactionUiState) -> TransactionUiState) {
        _uiState.value = block(_uiState.value)
    }
}
```

#### 2️⃣ Domain 層（業務邏輯層）

**UseCase 文件**
```kotlin
// 職責：
// - 實現單一的業務用例
// - 協調多個 Repository
// - 實現業務規則和驗證
// - 與 ViewModel 交互

// 特點：
// - 單一職責
// - 可測試
// - 易於複用

// 創建交易 UseCase
class CreateTransactionUseCase(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository
) {
    suspend operator fun invoke(transaction: Transaction) {
        // 驗證交易
        validateTransaction(transaction)
        
        // 保存交易
        transactionRepository.createTransaction(transaction)
        
        // 更新帳戶餘額
        val account = accountRepository.getAccount(transaction.accountId)
        val newBalance = when (transaction.type) {
            TransactionType.EXPENSE -> account.balance - transaction.amount
            TransactionType.INCOME -> account.balance + transaction.amount
        }
        accountRepository.updateBalance(account.id, newBalance)
    }
    
    private fun validateTransaction(transaction: Transaction) {
        if (transaction.amount <= 0) {
            throw IllegalArgumentException("金額必須大於 0")
        }
        if (transaction.category.isEmpty()) {
            throw IllegalArgumentException("分類不能為空")
        }
    }
}

// 獲取交易列表 UseCase
class GetTransactionsUseCase(
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(userId: String): List<Transaction> {
        return transactionRepository.getTransactionsByUserId(userId)
    }
}

// 刪除交易 UseCase
class DeleteTransactionUseCase(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository
) {
    suspend operator fun invoke(transactionId: String) {
        val transaction = transactionRepository.getTransaction(transactionId)
        
        // 恢復帳戶餘額
        val account = accountRepository.getAccount(transaction.accountId)
        val newBalance = when (transaction.type) {
            TransactionType.EXPENSE -> account.balance + transaction.amount
            TransactionType.INCOME -> account.balance - transaction.amount
        }
        accountRepository.updateBalance(account.id, newBalance)
        
        // 刪除交易
        transactionRepository.deleteTransaction(transactionId)
    }
}
```

**Entity 文件**
```kotlin
// 職責：
// - 定義業務實體
// - 包含業務邏輯
// - 與 Model 不同（Model 是數據結構）

// 特點：
// - 包含業務方法
// - 不可變
// - 獨立於數據源

data class TransactionEntity(
    val id: String,
    val amount: Double,
    val category: String,
    val type: TransactionType,
    val date: Long,
    val notes: String
) {
    // 業務方法
    fun isExpense(): Boolean = type == TransactionType.EXPENSE
    
    fun isIncome(): Boolean = type == TransactionType.INCOME
    
    fun getDisplayAmount(): String {
        return if (isExpense()) "-$amount" else "+$amount"
    }
}
```

#### 3️⃣ 數據層（Data Layer）

**DataSource 文件**
```kotlin
// 職責：
// - 定義數據源接口
// - 實現具體的數據訪問邏輯
// - 處理本地/遠程數據源

// 特點：
// - 分離本地和遠程數據源
// - 易於測試
// - 易於切換數據源

// 遠程數據源
class RemoteTransactionDataSource(
    private val firestore: FirebaseFirestore
) {
    suspend fun getTransactions(userId: String): List<TransactionModel> {
        return firestore.collection("transactions")
            .whereEqualTo("userId", userId)
            .get()
            .await()
            .toObjects(TransactionModel::class.java)
    }
    
    suspend fun createTransaction(transaction: TransactionModel) {
        firestore.collection("transactions")
            .add(transaction)
            .await()
    }
}

// 本地數據源
class LocalTransactionDataSource(
    private val database: AppDatabase
) {
    suspend fun getTransactions(userId: String): List<TransactionModel> {
        return database.transactionDao().getByUserId(userId)
    }
    
    suspend fun createTransaction(transaction: TransactionModel) {
        database.transactionDao().insert(transaction)
    }
}
```

**Mapper 文件**
```kotlin
// 職責：
// - 轉換 Model 和 Entity
// - 數據格式轉換
// - 隱藏數據層實現細節

// 特點：
// - 單一職責
// - 易於維護
// - 易於測試

class TransactionMapper {
    fun modelToEntity(model: TransactionModel): TransactionEntity {
        return TransactionEntity(
            id = model.id,
            amount = model.amount,
            category = model.category,
            type = TransactionType.valueOf(model.type),
            date = model.date,
            notes = model.notes
        )
    }
    
    fun entityToModel(entity: TransactionEntity): TransactionModel {
        return TransactionModel(
            id = entity.id,
            amount = entity.amount,
            category = entity.category,
            type = entity.type.name,
            date = entity.date,
            notes = entity.notes
        )
    }
}
```

**Repository 文件（中型）**
```kotlin
// 職責：
// - 協調多個數據源
// - 實現緩存策略
// - 提供統一的數據訪問接口

// 特點：
// - 使用 DataSource
// - 實現緩存邏輯
// - 處理數據轉換

class TransactionRepository(
    private val remoteDataSource: RemoteTransactionDataSource,
    private val localDataSource: LocalTransactionDataSource,
    private val mapper: TransactionMapper
) {
    private val cache = mutableMapOf<String, List<TransactionEntity>>()
    
    suspend fun getTransactions(userId: String): List<TransactionEntity> {
        // 先檢查緩存
        cache[userId]?.let { return it }
        
        // 從遠程獲取
        val remoteData = remoteDataSource.getTransactions(userId)
        val entities = remoteData.map { mapper.modelToEntity(it) }
        
        // 保存到本地和緩存
        remoteData.forEach { localDataSource.createTransaction(it) }
        cache[userId] = entities
        
        return entities
    }
    
    suspend fun createTransaction(entity: TransactionEntity) {
        val model = mapper.entityToModel(entity)
        remoteDataSource.createTransaction(model)
        localDataSource.createTransaction(model)
        
        // 清除緩存
        cache.clear()
    }
}
```

### 中型專案示例結構

```
MyApp/
├── ui/
│   ├── login/
│   │   ├── LoginScreen.kt
│   │   ├── LoginRoute.kt
│   │   ├── LoginViewModel.kt
│   │   └── LoginUiState.kt
│   ├── transaction/
│   │   ├── TransactionScreen.kt
│   │   ├── TransactionRoute.kt
│   │   ├── TransactionViewModel.kt
│   │   └── TransactionUiState.kt
│   └── navigation/
│       ├── AppNavHost.kt
│       └── AppDestination.kt
│
├── domain/
│   ├── usecase/
│   │   ├── CreateTransactionUseCase.kt
│   │   ├── GetTransactionsUseCase.kt
│   │   └── DeleteTransactionUseCase.kt
│   └── entity/
│       ├── TransactionEntity.kt
│       └── AccountEntity.kt
│
├── data/
│   ├── models/
│   │   ├── TransactionModel.kt
│   │   └── AccountModel.kt
│   ├── repositories/
│   │   ├── TransactionRepository.kt
│   │   └── AccountRepository.kt
│   ├── datasource/
│   │   ├── RemoteTransactionDataSource.kt
│   │   └── LocalTransactionDataSource.kt
│   └── mapper/
│       └── TransactionMapper.kt
│
└── utils/
    ├── Logger.kt
    ├── Constants.kt
    └── Validators.kt
```

---

## 🏛️ 大型專案架構

### 專案特徵
- **規模**：功能複雜，15+ 個模塊
- **示例**：銀行應用、企業管理系統、大型社交平台
- **開發周期**：12+ 個月
- **團隊規模**：5+ 人

### 架構層級結構

```
大型專案
├── UI 層（Presentation Layer）
│   ├── Feature 模塊
│   │   ├── Screen
│   │   ├── Route
│   │   ├── ViewModel
│   │   ├── UiState
│   │   └── Components
│   ├── Navigation
│   ├── Theme
│   └── Common Components
│
├── Domain 層（業務邏輯層）
│   ├── Feature 模塊
│   │   ├── UseCase
│   │   ├── Entity
│   │   ├── Repository Interface
│   │   └── Exception
│   └── Common UseCase
│
├── 數據層（Data Layer）
│   ├── Feature 模塊
│   │   ├── Repository Implementation
│   │   ├── DataSource
│   │   ├── Model
│   │   └── Mapper
│   ├── Local（Room Database）
│   ├── Remote（API/Firebase）
│   └── Cache
│
├── 基礎設施層（Infrastructure Layer）
│   ├── Network（Retrofit/OkHttp）
│   ├── Database（Room）
│   ├── Preferences（DataStore）
│   ├── Firebase
│   └── Analytics
│
└── 工具層（Utility Layer）
    ├── Logger
    ├── Constants
    ├── Extensions
    ├── Validators
    ├── Formatters
    └── Interceptors
```

### 各層職責詳解

#### 1️⃣ UI 層（Presentation Layer）

**Feature 模塊結構**
```
transaction/
├── presentation/
│   ├── screen/
│   │   ├── TransactionScreen.kt
│   │   ├── TransactionListScreen.kt
│   │   └── TransactionDetailScreen.kt
│   ├── route/
│   │   ├── TransactionRoute.kt
│   │   └── TransactionNavigation.kt
│   ├── viewmodel/
│   │   ├── TransactionViewModel.kt
│   │   ├── TransactionListViewModel.kt
│   │   └── TransactionDetailViewModel.kt
│   ├── state/
│   │   ├── TransactionUiState.kt
│   │   ├── TransactionListUiState.kt
│   │   └── TransactionDetailUiState.kt
│   └── components/
│       ├── TransactionCard.kt
│       ├── TransactionForm.kt
│       └── TransactionFilter.kt
```

**ViewModel 文件（大型）**
```kotlin
// 職責：
// - 管理複雜的 UiState
// - 調用多個 UseCase
// - 處理複雜的用戶交互
// - 管理狀態轉換和副作用

// 特點：
// - 複雜的狀態管理
// - 多個 UseCase 協調
// - 詳細的錯誤處理
// - 事件驅動架構

class TransactionViewModel(
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val getTransactionDetailUseCase: GetTransactionDetailUseCase,
    private val validateTransactionUseCase: ValidateTransactionUseCase,
    private val analyticsService: AnalyticsService
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TransactionUiState())
    val uiState: StateFlow<TransactionUiState> = _uiState.asStateFlow()
    
    private val _uiEvent = MutableSharedFlow<TransactionUiEvent>()
    val uiEvent: SharedFlow<TransactionUiEvent> = _uiEvent.asSharedFlow()
    
    // 事件驅動的用戶交互
    fun onAmountChanged(amount: String) {
        updateUiState { it.copy(amount = amount) }
        validateAmount()
    }
    
    fun onCategoryChanged(category: String) {
        updateUiState { it.copy(category = category) }
        validateCategory()
    }
    
    fun onAddTransaction() {
        viewModelScope.launch {
            // 驗證
            val validationResult = validateTransactionUseCase(
                amount = _uiState.value.amount,
                category = _uiState.value.category,
                date = _uiState.value.date
            )
            
            if (!validationResult.isValid) {
                updateUiState { 
                    it.copy(
                        amountError = validationResult.amountError,
                        categoryError = validationResult.categoryError,
                        dateError = validationResult.dateError
                    )
                }
                return@launch
            }
            
            // 保存
            updateUiState { it.copy(isSaving = true) }
            try {
                val transaction = TransactionEntity(
                    amount = _uiState.value.amount.toDouble(),
                    category = _uiState.value.category,
                    date = _uiState.value.date,
                    notes = _uiState.value.notes
                )
                createTransactionUseCase(transaction)
                
                // 發送事件
                _uiEvent.emit(TransactionUiEvent.TransactionAdded)
                
                // 記錄分析
                analyticsService.logEvent("transaction_added", mapOf(
                    "category" to transaction.category,
                    "amount" to transaction.amount
                ))
                
                // 重置表單
                updateUiState { 
                    it.copy(
                        isSaving = false,
                        amount = "",
                        category = "",
                        date = "",
                        notes = ""
                    )
                }
            } catch (e: Exception) {
                updateUiState { 
                    it.copy(
                        isSaving = false,
                        errorMessage = e.message
                    )
                }
            }
        }
    }
    
    private fun validateAmount() {
        viewModelScope.launch {
            val error = try {
                _uiState.value.amount.toDouble()
                null
            } catch (e: Exception) {
                "金額格式不正確"
            }
            updateUiState { it.copy(amountError = error) }
        }
    }
    
    private fun updateUiState(block: (TransactionUiState) -> TransactionUiState) {
        _uiState.value = block(_uiState.value)
    }
}

// UI 事件
sealed class TransactionUiEvent {
    object TransactionAdded : TransactionUiEvent()
    object TransactionUpdated : TransactionUiEvent()
    object TransactionDeleted : TransactionUiEvent()
    data class NavigateToDetail(val transactionId: String) : TransactionUiEvent()
}
```

#### 2️⃣ Domain 層（業務邏輯層）

**UseCase 文件（大型）**
```kotlin
// 職責：
// - 實現單一的業務用例
// - 協調多個 Repository
// - 實現複雜的業務規則
// - 處理業務異常

// 特點：
// - 單一職責
// - 高度可測試
// - 易於複用
// - 包含業務驗證

class CreateTransactionUseCase(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val budgetRepository: BudgetRepository,
    private val notificationService: NotificationService
) {
    suspend operator fun invoke(transaction: TransactionEntity): Result<TransactionEntity> {
        return try {
            // 1. 驗證交易
            validateTransaction(transaction)
            
            // 2. 檢查帳戶
            val account = accountRepository.getAccount(transaction.accountId)
            if (transaction.isExpense() && account.balance < transaction.amount) {
                throw InsufficientFundsException("帳戶餘額不足")
            }
            
            // 3. 保存交易
            val savedTransaction = transactionRepository.createTransaction(transaction)
            
            // 4. 更新帳戶餘額
            val newBalance = if (transaction.isExpense()) {
                account.balance - transaction.amount
            } else {
                account.balance + transaction.amount
            }
            accountRepository.updateBalance(account.id, newBalance)
            
            // 5. 檢查預算
            checkBudgetAlert(transaction)
            
            // 6. 發送通知
            if (transaction.isExpense() && transaction.amount > 1000) {
                notificationService.sendNotification(
                    title = "大額支出",
                    message = "您剛才支出 ${transaction.amount} 元"
                )
            }
            
            Result.success(savedTransaction)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private suspend fun checkBudgetAlert(transaction: TransactionEntity) {
        if (!transaction.isExpense()) return
        
        val budget = budgetRepository.getBudgetByCategory(transaction.category)
        if (budget != null) {
            val spent = budget.spentAmount + transaction.amount
            val percentage = (spent / budget.amount) * 100
            
            if (percentage >= budget.alertThreshold) {
                notificationService.sendNotification(
                    title = "預算警告",
                    message = "${transaction.category} 已花費 $percentage%"
                )
            }
        }
    }
    
    private fun validateTransaction(transaction: TransactionEntity) {
        if (transaction.amount <= 0) {
            throw ValidationException("金額必須大於 0")
        }
        if (transaction.category.isEmpty()) {
            throw ValidationException("分類不能為空")
        }
        if (transaction.date <= 0) {
            throw ValidationException("日期不能為空")
        }
    }
}

// 驗證 UseCase
class ValidateTransactionUseCase {
    suspend operator fun invoke(
        amount: String,
        category: String,
        date: String
    ): ValidationResult {
        val errors = mutableMapOf<String, String>()
        
        // 驗證金額
        if (amount.isEmpty()) {
            errors["amount"] = "金額不能為空"
        } else if (amount.toDoubleOrNull() == null) {
            errors["amount"] = "金額格式不正確"
        } else if (amount.toDouble() <= 0) {
            errors["amount"] = "金額必須大於 0"
        }
        
        // 驗證分類
        if (category.isEmpty()) {
            errors["category"] = "分類不能為空"
        }
        
        // 驗證日期
        if (date.isEmpty()) {
            errors["date"] = "日期不能為空"
        }
        
        return ValidationResult(
            isValid = errors.isEmpty(),
            amountError = errors["amount"],
            categoryError = errors["category"],
            dateError = errors["date"]
        )
    }
}
```

**Repository Interface**
```kotlin
// 職責：
// - 定義 Repository 接口
// - 隱藏數據層實現細節
// - 便於測試和替換實現

// 特點：
// - 面向接口編程
// - 易於測試
// - 易於替換實現

interface TransactionRepository {
    suspend fun getTransactions(userId: String): List<TransactionEntity>
    suspend fun getTransaction(id: String): TransactionEntity
    suspend fun createTransaction(transaction: TransactionEntity): TransactionEntity
    suspend fun updateTransaction(transaction: TransactionEntity): TransactionEntity
    suspend fun deleteTransaction(id: String)
    suspend fun searchTransactions(query: String): List<TransactionEntity>
}
```

#### 3️⃣ 數據層（Data Layer）

**Feature 模塊結構**
```
transaction/
├── data/
│   ├── repository/
│   │   └── TransactionRepositoryImpl.kt
│   ├── datasource/
│   │   ├── RemoteTransactionDataSource.kt
│   │   ├── LocalTransactionDataSource.kt
│   │   └── CacheTransactionDataSource.kt
│   ├── model/
│   │   ├── TransactionModel.kt
│   │   └── TransactionResponse.kt
│   └── mapper/
│       ├── TransactionMapper.kt
│       └── TransactionResponseMapper.kt
```

**Repository 實現（大型）**
```kotlin
// 職責：
// - 協調多個數據源
// - 實現複雜的緩存策略
// - 實現數據同步邏輯
// - 處理離線場景

// 特點：
// - 複雜的數據流管理
// - 多層緩存策略
// - 離線支持
// - 數據同步

class TransactionRepositoryImpl(
    private val remoteDataSource: RemoteTransactionDataSource,
    private val localDataSource: LocalTransactionDataSource,
    private val cacheDataSource: CacheTransactionDataSource,
    private val mapper: TransactionMapper,
    private val networkMonitor: NetworkMonitor
) : TransactionRepository {
    
    override suspend fun getTransactions(userId: String): List<TransactionEntity> {
        return if (networkMonitor.isOnline()) {
            // 在線：先從遠程獲取，再保存到本地和緩存
            try {
                val remoteData = remoteDataSource.getTransactions(userId)
                val entities = remoteData.map { mapper.modelToEntity(it) }
                
                // 保存到本地
                localDataSource.saveTransactions(remoteData)
                
                // 保存到緩存
                cacheDataSource.saveTransactions(entities)
                
                entities
            } catch (e: Exception) {
                // 網絡錯誤，從本地獲取
                localDataSource.getTransactions(userId)
                    .map { mapper.modelToEntity(it) }
            }
        } else {
            // 離線：從本地獲取
            localDataSource.getTransactions(userId)
                .map { mapper.modelToEntity(it) }
        }
    }
    
    override suspend fun createTransaction(transaction: TransactionEntity): TransactionEntity {
        // 先保存到本地
        val model = mapper.entityToModel(transaction)
        localDataSource.createTransaction(model)
        
        // 如果在線，同步到遠程
        if (networkMonitor.isOnline()) {
            try {
                remoteDataSource.createTransaction(model)
            } catch (e: Exception) {
                // 標記為待同步
                localDataSource.markForSync(model.id)
            }
        } else {
            // 標記為待同步
            localDataSource.markForSync(model.id)
        }
        
        // 清除緩存
        cacheDataSource.clear()
        
        return transaction
    }
    
    // 同步待同步的交易
    suspend fun syncPendingTransactions() {
        val pendingTransactions = localDataSource.getPendingTransactions()
        for (transaction in pendingTransactions) {
            try {
                remoteDataSource.createTransaction(transaction)
                localDataSource.markAsSynced(transaction.id)
            } catch (e: Exception) {
                // 重試邏輯
            }
        }
    }
}
```

#### 4️⃣ 基礎設施層（Infrastructure Layer）

```kotlin
// 網絡層
class ApiService(
    private val retrofit: Retrofit
) {
    private val transactionApi = retrofit.create(TransactionApi::class.java)
    
    suspend fun getTransactions(userId: String): List<TransactionResponse> {
        return transactionApi.getTransactions(userId)
    }
}

// 數據庫層
@Database(
    entities = [TransactionModel::class, AccountModel::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun accountDao(): AccountDao
}

// 偏好設置層
class PreferencesManager(
    private val dataStore: DataStore<Preferences>
) {
    suspend fun saveUserId(userId: String) {
        dataStore.edit { preferences ->
            preferences[USER_ID_KEY] = userId
        }
    }
    
    fun getUserId(): Flow<String> {
        return dataStore.data.map { preferences ->
            preferences[USER_ID_KEY] ?: ""
        }
    }
}

// 網絡監控
class NetworkMonitor(
    private val connectivityManager: ConnectivityManager
) {
    fun isOnline(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

// 分析服務
class AnalyticsService(
    private val firebaseAnalytics: FirebaseAnalytics
) {
    fun logEvent(eventName: String, params: Map<String, Any>) {
        val bundle = Bundle().apply {
            params.forEach { (key, value) ->
                when (value) {
                    is String -> putString(key, value)
                    is Int -> putInt(key, value)
                    is Double -> putDouble(key, value)
                    is Boolean -> putBoolean(key, value)
                }
            }
        }
        firebaseAnalytics.logEvent(eventName, bundle)
    }
}
```

### 大型專案示例結構

```
EnterpriseApp/
├── ui/
│   ├── transaction/
│   │   ├── presentation/
│   │   │   ├── screen/
│   │   │   ├── route/
│   │   │   ├── viewmodel/
│   │   │   ├── state/
│   │   │   └── components/
│   │   └── domain/
│   │       ├── usecase/
│   │       ├── entity/
│   │       ├── repository/
│   │       └── exception/
│   ├── account/
│   ├── budget/
│   ├── report/
│   ├── navigation/
│   ├── theme/
│   └── common/
│
├── data/
│   ├── transaction/
│   │   ├── repository/
│   │   ├── datasource/
│   │   ├── model/
│   │   └── mapper/
│   ├── account/
│   ├── budget/
│   ├── local/
│   ├── remote/
│   └── cache/
│
├── infrastructure/
│   ├── network/
│   ├── database/
│   ├── preferences/
│   ├── firebase/
│   └── analytics/
│
└── utils/
    ├── logger/
    ├── constants/
    ├── extensions/
    ├── validators/
    ├── formatters/
    └── interceptors/
```

---

## 📈 三種專案的關鍵差異

### 1. 層級數量

| 層級 | 小型 | 中型 | 大型 |
|------|------|------|------|
| UI 層 | ✓ | ✓ | ✓ |
| Domain 層 | ✗ | ✓ | ✓ |
| 數據層 | ✓ | ✓ | ✓ |
| 基礎設施層 | ✗ | ✗ | ✓ |
| 工具層 | ✓ | ✓ | ✓ |

### 2. 代碼組織

| 方面 | 小型 | 中型 | 大型 |
|------|------|------|------|
| 文件結構 | 簡單 | 模塊化 | Feature 模塊 |
| 命名規則 | 基本 | 標準化 | 嚴格規範 |
| 文件數量 | 20-30 | 50-100 | 200+ |

### 3. 狀態管理

| 方面 | 小型 | 中型 | 大型 |
|------|------|------|------|
| UiState | 可選 | 推薦 | 必須 |
| 事件驅動 | 否 | 否 | 是 |
| 複雜度 | 低 | 中 | 高 |

### 4. 測試策略

| 方面 | 小型 | 中型 | 大型 |
|------|------|------|------|
| 單元測試 | 基本 | 完整 | 完整 |
| 集成測試 | 否 | 部分 | 完整 |
| UI 測試 | 否 | 部分 | 完整 |
| 覆蓋率 | 50-70% | 70-85% | 85-95% |

### 5. 數據管理

| 方面 | 小型 | 中型 | 大型 |
|------|------|------|------|
| 本地緩存 | 無 | 可選 | 必須 |
| 遠程數據源 | 直接 | DataSource | DataSource |
| 數據同步 | 無 | 無 | 有 |
| 離線支持 | 無 | 無 | 有 |

---

## 🎯 選擇建議

### 選擇小型架構的條件
- ✅ 功能簡單（3-5 個模塊）
- ✅ 開發時間短（1-3 個月）
- ✅ 團隊規模小（1-2 人）
- ✅ 不需要複雜的狀態管理
- ✅ 不需要離線支持

### 選擇中型架構的條件
- ✅ 功能較複雜（5-15 個模塊）
- ✅ 開發時間中等（3-12 個月）
- ✅ 團隊規模中等（3-5 人）
- ✅ 需要複雜的狀態管理
- ✅ 需要良好的可測試性

### 選擇大型架構的條件
- ✅ 功能複雜（15+ 個模塊）
- ✅ 開發時間長（12+ 個月）
- ✅ 團隊規模大（5+ 人）
- ✅ 需要複雜的業務邏輯
- ✅ 需要離線支持和數據同步
- ✅ 需要高度的可測試性和可維護性

---

## 💡 最佳實踐總結

### 所有規模都應該遵循

1. **單一職責原則**
   - 每個類只負責一件事
   - 易於測試和維護

2. **依賴注入**
   - 使用 Hilt 或 Koin
   - 便於測試和替換實現

3. **不可變性**
   - 使用 data class
   - 避免副作用

4. **錯誤處理**
   - 使用 Result 或 Either
   - 清晰的異常信息

5. **命名規範**
   - 清晰的命名
   - 遵循 Kotlin 命名規則

### 根據規模調整

| 實踐 | 小型 | 中型 | 大型 |
|------|------|------|------|
| UiState | 可選 | 推薦 | 必須 |
| UseCase | 否 | 推薦 | 必須 |
| DataSource | 否 | 可選 | 必須 |
| Mapper | 否 | 可選 | 必須 |
| 事件驅動 | 否 | 否 | 推薦 |
| 離線支持 | 否 | 否 | 推薦 |
| 分析服務 | 否 | 可選 | 推薦 |

---

## 📚 相關資源

- [MVVM 架構教程 Part 1](./VIEWMODEL_TUTORIAL_PART1.md)
- [MVVM 架構教程 Part 2](./VIEWMODEL_TUTORIAL_PART2.md)
- [Clean Architecture 官方文檔](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [Android 官方架構指南](https://developer.android.com/topic/architecture)

---

## 🔄 遷移指南

### 從小型升級到中型

1. **添加 Domain 層**
   - 創建 UseCase 文件
   - 實現業務邏輯

2. **添加 UiState**
   - 為複雜 ViewModel 創建 UiState
   - 使用 copy() 管理狀態

3. **添加 DataSource**
   - 分離本地和遠程數據源
   - 實現緩存策略

### 從中型升級到大型

1. **添加基礎設施層**
   - 創建 Network 層
   - 創建 Database 層
   - 創建 Preferences 層

2. **Feature 模塊化**
   - 按功能分組
   - 獨立的 presentation、domain、data

3. **事件驅動**
   - 使用 SharedFlow 發送事件
   - 實現事件監聽

4. **離線支持**
   - 實現本地緩存
   - 實現數據同步

---

**最後更新**：2025 年 12 月
**作者**：Android 開發團隊
