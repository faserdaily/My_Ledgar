# ViewModel 運作原理詳細教學 - 第二部分

## 目錄
1. [實際例子：用戶登入](#實際例子用戶登入)
2. [狀態管理的秘密](#狀態管理的秘密)
3. [總結](#總結)
4. [常見問題](#常見問題)

---

## 實際例子：用戶登入

### 代碼執行順序

```kotlin
// ========== 第 1 步：用戶點擊登入按鈕 ==========
Button(onClick = onLoginClick) { Text("登入") }

// ========== 第 2 步：LoginRoute 中的 onLoginClick 被調用 ==========
onLoginClick = {
    loginViewModel.onLoginClick { account ->
        Toast.makeText(context, "登入成功！歡迎 $account", Toast.LENGTH_SHORT).show()
        onLogin()  // 導航到首頁
    }
}

// ========== 第 3 步：LoginViewModel 中的 onLoginClick 被調用 ==========
fun onLoginClick(onLoginSuccess: (String) -> Unit) {
    // 3.1 驗證輸入
    if (uiState.account.isBlank()) {
        uiState = uiState.copy(loginError = "請輸入帳號")
        return  // 驗證失敗，直接返回
    }
    
    // 3.2 在協程中進行異步操作
    viewModelScope.launch {
        // 3.3 更新狀態：開始登入（顯示加載動畫）
        uiState = uiState.copy(isLoggingIn = true, loginError = null)
        
        try {
            // 3.4 調用 Repository 進行數據操作
            val user = userRepository.loginUser(uiState.account, uiState.password)
            
            // 3.5 根據結果更新狀態
            if (user != null) {
                // 3.5.1 設置當前用戶會話
                UserSession.setCurrentUser(user.id ?: "", user.account)
                
                // 3.5.2 更新狀態：登入成功
                uiState = uiState.copy(isLoggingIn = false)
                
                // 3.5.3 調用回調函數，通知上層
                onLoginSuccess(user.account)
            } else {
                // 3.5.4 更新狀態：登入失敗
                uiState = uiState.copy(
                    isLoggingIn = false,
                    loginError = "帳號或密碼錯誤"
                )
            }
        } catch (e: Exception) {
            // 3.5.5 更新狀態：發生錯誤
            uiState = uiState.copy(
                isLoggingIn = false,
                loginError = "登入時發生錯誤，請稍後再試"
            )
        }
    }
}

// ========== 第 4 步：Repository 中的 loginUser 被調用 ==========
fun loginUser(account: String, password: String): User? {
    // 4.1 查詢 Firestore
    val user = firestore.collection("users")
        .whereEqualTo("account", account)
        .get()
        .await()
        .documents
        .firstOrNull()
        ?.toObject(User::class.java)
    
    // 4.2 驗證密碼
    if (user != null && user.password == password) {
        return user  // 返回用戶信息
    }
    
    return null  // 返回 null（帳號或密碼錯誤）
}

// ========== 第 5 步：回到 ViewModel，調用 onLoginSuccess ==========
onLoginSuccess(user.account)  // 調用 LoginRoute 傳入的回調

// ========== 第 6 步：LoginRoute 中的回調被調用 ==========
Toast.makeText(context, "登入成功！歡迎 $account", Toast.LENGTH_SHORT).show()
onLogin()  // 導航到首頁

// ========== 第 7 步：AppNavHost 中的導航被執行 ==========
navController.navigate("home")  // 導航到首頁

// ========== 第 8 步：HomeRoute 被調用，創建新的 ViewModel ==========
@Composable
fun HomeRoute(viewModel: HomeViewModel = viewModel()) {
    // HomeViewModel 會自動獲取當前用戶的交易
    val transactions = viewModel.transactions
    HomeScreen(transactions = transactions)
}
```

### 時間線

```
時間 → 

用戶點擊登入按鈕
    ↓ (立即)
ViewModel 更新狀態：isLoggingIn = true
    ↓ (立即)
UI 重新繪製，顯示加載動畫
    ↓ (異步，等待網絡)
Repository 查詢 Firestore
    ↓ (網絡延遲，可能 1-3 秒)
Firestore 返回用戶信息
    ↓ (立即)
ViewModel 更新狀態：isLoggingIn = false，調用 onLoginSuccess()
    ↓ (立即)
UI 重新繪製，隱藏加載動畫
    ↓ (立即)
LoginRoute 調用 onLogin()，導航到首頁
    ↓ (立即)
HomeRoute 被調用，創建 HomeViewModel
    ↓ (立即)
HomeScreen 顯示首頁
```

---

## 狀態管理的秘密

### 為什麼要使用 `copy()` 而不是直接修改？

```kotlin
// ❌ 不好的做法
uiState.account = "new account"

// 問題：
// 1. Compose 可能檢測不到變化（因為對象引用沒變）
// 2. 違反不可變性原則
// 3. 難以追蹤狀態變化

// ✅ 好的做法
uiState = uiState.copy(account = "new account")

// 優點：
// 1. 創建新對象，Compose 能檢測到變化
// 2. 遵循不可變性原則
// 3. 易於追蹤狀態變化
// 4. 便於實現撤銷/重做功能
```

### Compose 如何檢測狀態變化？

```kotlin
// 1. ViewModel 中定義狀態
var uiState by mutableStateOf(LoginUiState())

// 2. Compose 監聽 mutableStateOf 的變化
// 當 uiState 被重新賦值時，Compose 會自動重新繪製

// 3. 例子
uiState = uiState.copy(account = "john")
// ↑ 這一行會觸發 Compose 重新繪製

// 4. LoginScreen 會自動更新
OutlinedTextField(
    value = uiState.account,  // 自動更新為 "john"
    onValueChange = onAccountChanged
)

// 5. 在 LoginRoute 中
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    val uiState = loginViewModel.uiState  // 自動監聽 uiState 變化
    
    LoginScreen(
        uiState = uiState,
        onAccountChanged = { loginViewModel.onAccountChanged(it) }
    )
}
```

### 狀態流向圖

```
用戶輸入
    ↓
UI 層回調
    ↓
ViewModel 更新狀態（使用 copy()）
    ↓
Compose 檢測到狀態變化
    ↓
Compose 重新繪製 UI
    ↓
UI 顯示新的狀態
```

### 為什麼 ViewModel 在屏幕旋轉時不會重新創建？

```kotlin
// 1. 在 LoginRoute 中
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()  // 這個函數很特殊
) {
    // ...
}

// 2. viewModel() 是什麼？
// viewModel() 是 Compose 提供的函數，它：
// - 在第一次調用時創建 ViewModel 實例
// - 將實例存儲在 SavedStateHandle 中
// - 屏幕旋轉時，系統會恢復 SavedStateHandle
// - 所以 ViewModel 不會重新創建

// 3. 對比：remember { ViewModel() } 的問題
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    loginViewModel: LoginViewModel = remember { LoginViewModel() }  // ❌ 不好
) {
    // 問題：
    // - remember 只在 Compose 重組時保留狀態
    // - 屏幕旋轉時，Compose 會重新組合
    // - 所以 ViewModel 會重新創建
    // - 之前的狀態會丟失
}

// 4. 正確的做法
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()  // ✅ 好
) {
    // viewModel() 由系統管理，屏幕旋轉時不會重新創建
}
```

---

## 總結

### 四層架構

| 層級 | 文件 | 職責 | 例子 |
|------|------|------|------|
| **UI 層** | LoginScreen.kt | 純 UI，無業務邏輯 | 顯示輸入框、按鈕 |
| **橋接層** | LoginRoute.kt | 連接 Navigation 和 UI | 創建 ViewModel、處理 Toast |
| **業務邏輯層** | LoginViewModel.kt | 管理狀態、處理邏輯 | 驗證輸入、調用 Repository |
| **狀態容器** | LoginUiState.kt | 定義 UI 狀態 | 帳號、密碼、錯誤訊息 |

### 數據流向

```
用戶操作 → LoginScreen → LoginRoute → LoginViewModel → UserRepository → Firestore
    ↑                                                                        ↓
    └────────────────────────── 狀態更新 ←──────────────────────────────────┘
```

### 關鍵概念

1. **ViewModel 是中間人** - 連接 UI 層和數據層
2. **狀態集中管理** - 所有 UI 狀態都在 UiState 中
3. **不可變性** - 使用 `copy()` 創建新狀態
4. **異步操作** - 使用 `viewModelScope.launch` 進行協程操作
5. **回調模式** - UI 層通過回調將操作傳遞給 ViewModel
6. **系統管理** - ViewModel 由系統管理，屏幕旋轉時不會重新創建

### 為什麼這樣設計？

1. **易於測試** - 可以單獨測試 ViewModel 的邏輯
2. **易於維護** - 代碼結構清晰，職責明確
3. **易於重用** - 多個 UI 可以共享同一個 ViewModel
4. **易於擴展** - 添加新功能時，只需修改 ViewModel
5. **屏幕旋轉** - ViewModel 不會重新創建，狀態保留
6. **性能優化** - Repository 只創建一次，不會隨著 Compose 重組而重複創建

---

## 常見問題

### Q1：ViewModel 和 State 有什麼區別？

```kotlin
// State（狀態）：用於 Composable 內部
@Composable
fun MyScreen() {
    var count by remember { mutableStateOf(0) }  // 只在 Composable 內部使用
    
    Button(onClick = { count++ }) {
        Text("Count: $count")
    }
}

// ViewModel（視圖模型）：用於跨 Composable 共享狀態
@Composable
fun LoginRoute(viewModel: LoginViewModel = viewModel()) {
    val uiState = viewModel.uiState  // 在多個 Composable 中共享
    
    LoginScreen(uiState = uiState, ...)
}
```

**區別：**
- **State** - 短期狀態，只在 Composable 內部使用，屏幕旋轉時丟失
- **ViewModel** - 長期狀態，跨 Composable 共享，屏幕旋轉時保留

### Q2：為什麼要在 LoginRoute 中創建 ViewModel，而不是在 LoginScreen 中？

```kotlin
// ❌ 不好的做法：在 LoginScreen 中創建 ViewModel
@Composable
fun LoginScreen() {
    val viewModel = viewModel<LoginViewModel>()  // 每次重組都會重新創建
    // ...
}

// ✅ 好的做法：在 LoginRoute 中創建 ViewModel
@Composable
fun LoginRoute(viewModel: LoginViewModel = viewModel()) {
    LoginScreen(uiState = viewModel.uiState, ...)
}

// 原因：
// 1. LoginRoute 是導航層，只會創建一次
// 2. LoginScreen 是 UI 層，可能會多次重組
// 3. 在 LoginRoute 中創建 ViewModel，確保只創建一次
```

### Q3：ViewModel 中的 `viewModelScope.launch` 是什麼？

```kotlin
// viewModelScope.launch 是什麼？
// - 在 ViewModel 的生命週期內啟動協程
// - ViewModel 銷毀時，協程會自動取消
// - 避免內存洩漏

fun onLoginClick(onLoginSuccess: (String) -> Unit) {
    viewModelScope.launch {  // 啟動協程
        // 異步操作
        val user = userRepository.loginUser(...)
        
        // 更新狀態
        uiState = uiState.copy(isLoggingIn = false)
    }
    // 協程在後台運行，不會阻塞 UI
}

// 對比：GlobalScope.launch（❌ 不好）
fun onLoginClick(onLoginSuccess: (String) -> Unit) {
    GlobalScope.launch {  // ❌ 不好，可能導致內存洩漏
        // ...
    }
}
```

### Q4：如何在 ViewModel 中訪問當前用戶信息？

```kotlin
// 方法 1：通過 UserSession（全局會話管理）
class LoginViewModel : ViewModel() {
    fun getCurrentUserId(): String {
        return UserSession.getCurrentUserId()
    }
}

// 方法 2：通過構造函數注入
class HomeViewModel(
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {
    init {
        val userId = UserSession.getCurrentUserId()
        loadTransactions(userId)
    }
}

// 方法 3：通過 SavedStateHandle（推薦）
class HomeViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val transactionRepository: TransactionRepository = TransactionRepository()
) : ViewModel() {
    init {
        val userId = savedStateHandle.get<String>("userId")
        loadTransactions(userId)
    }
}
```

### Q5：ViewModel 中的狀態會在哪些情況下丟失？

```kotlin
// 情況 1：屏幕旋轉 - 狀態保留 ✅
// - ViewModel 不會重新創建
// - 狀態保留

// 情況 2：應用進入後台 - 狀態保留 ✅
// - ViewModel 不會銷毀
// - 狀態保留

// 情況 3：應用被殺死 - 狀態丟失 ❌
// - ViewModel 會銷毀
// - 狀態丟失
// - 解決方案：使用 SavedStateHandle 保存狀態

// 情況 4：用戶導航到其他頁面 - 狀態丟失 ❌
// - 舊的 ViewModel 會銷毀
// - 創建新的 ViewModel
// - 解決方案：使用 Repository 或數據庫保存狀態

// 情況 5：用戶關閉應用 - 狀態丟失 ❌
// - ViewModel 會銷毀
// - 狀態丟失
// - 解決方案：使用 SharedPreferences 或數據庫保存狀態
```

### Q6：如何在 ViewModel 中進行單元測試？

```kotlin
// 單元測試例子
@Test
fun testLoginSuccess() {
    // 1. 創建 ViewModel（使用 mock Repository）
    val mockRepository = mock<UserRepository>()
    val viewModel = LoginViewModel(mockRepository)
    
    // 2. 設置 mock 返回值
    val user = User(id = "123", account = "john", password = "1234")
    whenever(mockRepository.loginUser("john", "1234")).thenReturn(user)
    
    // 3. 執行操作
    viewModel.onAccountChanged("john")
    viewModel.onPasswordChanged("1234")
    viewModel.onLoginClick { account ->
        assertEquals("john", account)
    }
    
    // 4. 驗證狀態
    assertEquals(false, viewModel.uiState.isLoggingIn)
    assertEquals(null, viewModel.uiState.loginError)
}

@Test
fun testLoginFailure() {
    // 1. 創建 ViewModel（使用 mock Repository）
    val mockRepository = mock<UserRepository>()
    val viewModel = LoginViewModel(mockRepository)
    
    // 2. 設置 mock 返回值
    whenever(mockRepository.loginUser("john", "wrong")).thenReturn(null)
    
    // 3. 執行操作
    viewModel.onAccountChanged("john")
    viewModel.onPasswordChanged("wrong")
    viewModel.onLoginClick { account ->
        fail("Should not call onLoginSuccess")
    }
    
    // 4. 驗證狀態
    assertEquals(false, viewModel.uiState.isLoggingIn)
    assertEquals("帳號或密碼錯誤", viewModel.uiState.loginError)
}
```

---

## 進階：多個 ViewModel 交互

### 場景：登入成功後導航到首頁

```
LoginRoute (LoginViewModel)
    ↓ onLogin() 回調
AppNavHost (導航層)
    ↓ 導航到首頁
HomeRoute (HomeViewModel)
    ↓ 創建新的 ViewModel
HomeScreen (顯示首頁)
```

### 代碼

```kotlin
// 1. LoginRoute 中
LoginRoute(
    onLogin = {
        // 導航到首頁
        navController.navigate("home")
    }
)

// 2. AppNavHost 中
composable("home") {
    HomeRoute()  // 創建新的 HomeViewModel
}

// 3. HomeRoute 中
@Composable
fun HomeRoute(
    homeViewModel: HomeViewModel = viewModel()
) {
    // HomeViewModel 會自動獲取當前用戶的交易
    val transactions = homeViewModel.transactions
    HomeScreen(transactions = transactions)
}

// 4. HomeViewModel 中
class HomeViewModel : ViewModel() {
    var transactions by mutableStateOf<List<Transaction>>(emptyList())
        private set
    
    init {
        // 獲取當前用戶 ID
        val userId = UserSession.getCurrentUserId()
        
        // 加載交易
        viewModelScope.launch {
            val txns = transactionRepository.getTransactionsByUserId(userId)
            transactions = txns
        }
    }
}
```

---

## 最後的話

ViewModel 的核心思想是：
- **分離關注點** - UI 層只負責展示，ViewModel 負責邏輯
- **狀態集中管理** - 所有狀態都在 UiState 中
- **異步操作** - 使用協程進行網絡請求
- **系統管理** - ViewModel 由系統管理，無需手動銷毀

掌握 ViewModel 後，你就能寫出清晰、可維護、易於測試的 Android 代碼！

**推薦閱讀：**
- [Android 官方文檔 - ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [Compose 官方文檔 - State Management](https://developer.android.com/jetpack/compose/state)
- [Kotlin 協程官方文檔](https://kotlinlang.org/docs/coroutines-overview.html)
