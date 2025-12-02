# ViewModel 運作原理詳細教學 - 第二部分

## 目錄
1. [實際例子：用戶登入](#實際例子用戶登入)
2. [狀態管理的秘密](#狀態管理的秘密)
3. [常見問題](#常見問題)

---

## 實際例子：用戶登入

### 代碼執行順序

```kotlin
// ========== 第 1 步：用戶點擊登入按鈕 ==========
Button(onClick = onLoginClick) { Text("登入") }

// ========== 第 2 步：LoginRoute 中的 onLoginClick 被調用 ==========
onLoginClick = {
    loginViewModel.onLoginClick { account ->
        scope.launch {
            snackbarHostState.showSnackbar("登入成功！歡迎 $account")
            delay(500)
            onLogin()
        }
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
scope.launch {
    snackbarHostState.showSnackbar("登入成功！歡迎 $account")
    delay(500)
    onLogin()
}
onLogin()  // 導航到首頁

// ========== 第 7 步：AppNavHost 中的導航被執行 ==========
navController.navigate("home")  // 導航到首頁

// ========== 第 8 步：HomeRoute 被調用，創建新的 ViewModel ==========
@Composable
fun HomeRoute(...) { ... }
```

---

## Route 層深度解析

### Route 層的四個核心職責

#### 1️⃣ 創建和管理 ViewModel

```kotlin
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()  // ← 由 Route 層創建
) {
    // ViewModel 由系統管理，屏幕旋轉時不會重新創建
    // 這是 Route 層的核心職責
}
```

**為什麼 Route 層要創建 ViewModel？**
- ✅ ViewModel 需要在 Compose 的生命週期中創建
- ✅ `viewModel()` 函數會自動處理生命週期
- ✅ Screen 層應該保持純 UI，不涉及 ViewModel 創建
- ✅ 便於測試時注入不同的 ViewModel

#### 2️⃣ 獲取 UI 狀態並傳遞給 Screen

```kotlin
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    // 第 1 步：從 ViewModel 獲取狀態
    val uiState = loginViewModel.uiState
    // ↑ 當 uiState 變化時，Compose 會自動重新執行這個函數
    
    // 第 2 步：傳遞給 Screen
    LoginScreen(
        loginUiState = uiState,  // ← 狀態流向 Screen
        onAccountChanged = { ... },
        // ...
    )
}
```

**狀態流向圖：**
```
ViewModel.uiState 變化
    ↓
Compose 檢測到變化
    ↓
重新執行 LoginRoute 函數
    ↓
重新調用 LoginScreen（傳入新狀態）
    ↓
LoginScreen 重新繪製
```

#### 3️⃣ 創建回調橋樑（連接 Screen 和 ViewModel）

```kotlin
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    val uiState = loginViewModel.uiState
    
    LoginScreen(
        loginUiState = uiState,
        
        // ========== 回調橋樑 ==========
        onAccountChanged = { newValue ->
            // Screen 調用這個回調 ↓
            // Route 層轉發給 ViewModel ↓
            loginViewModel.onAccountChanged(newValue)
        },
        
        onLoginClick = {
            // Screen 調用這個回調 ↓
            // Route 層轉發給 ViewModel ↓
            loginViewModel.onLoginClick { account ->
                // ViewModel 調用這個回調 ↓
                // Route 層處理結果 ↓
                scope.launch {
                    snackbarHostState.showSnackbar("登入成功！")
                    delay(500)
                    onLogin()
                }
                onLogin()  // 導航
            }
        },
        
        onRegisterClick = onRegister,
        // 直接傳遞導航回調，不需要轉發
    )
}
```

**回調流向圖：**
```
用戶操作（Screen）
    ↓
Screen 調用回調
    ↓
Route 層回調被執行
    ↓
Route 層調用 ViewModel 方法
    ↓
ViewModel 更新狀態
    ↓
Compose 檢測到狀態變化
    ↓
重新執行 Route 層函數
    ↓
Screen 重新繪製
```

#### 4️⃣ 處理 Android 特定 API

```kotlin
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    val uiState = loginViewModel.uiState
    
    // ========== Android API 1：Context ==========
    val context = LocalContext.current
    // LocalContext 只能在 Composable 中使用
    // Screen 層不應該使用 Context
    
    // ========== Android API 2：Google Sign-In ==========
    val googleSignInClient = remember {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("...")
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, gso)
    }
    // Google Sign-In 是 Android 特定 API
    // 應該在 Route 層初始化，不應該在 Screen 層
    
    // ========== Android API 3：Snackbar ==========
    LoginScreen(
        loginUiState = uiState,
        onLoginClick = {
            loginViewModel.onLoginClick { account ->
                // Snackbar 是 Android 特定 API
                // 應該在 Route 層顯示，不應該在 Screen 層
                scope.launch {
                    snackbarHostState.showSnackbar("登入成功！")
                    delay(500)
                    onLogin()
                }
            }
        },
        // ...
    )
}
```

**為什麼 Android API 要在 Route 層處理？**
- ✅ Screen 層應該是純 UI，不涉及 Android 框架
- ✅ Screen 層可以獨立測試和預覽
- ✅ Route 層是連接 Android 框架和 Compose UI 的橋樑
- ✅ 便於在不同平台上重用 Screen 層

### Route 層的完整工作流程

```
1. Navigation 系統調用 Route
   ↓
2. Route 層執行
   ├─ 創建 ViewModel（如果還沒創建）
   ├─ 獲取 ViewModel 的 uiState
   ├─ 初始化 Android API
   └─ 調用 Screen，傳入狀態和回調
   ↓
3. Screen 層顯示 UI
   ↓
4. 用戶操作
   ↓
5. Screen 調用回調
   ↓
6. Route 層回調被執行
   ├─ 可能調用 ViewModel 方法
   ├─ 可能顯示 Snackbar
   ├─ 可能導航到其他頁面
   └─ 可能初始化 Android API
   ↓
7. ViewModel 更新狀態
   ↓
8. Compose 檢測到狀態變化
   ↓
9. Compose 重新執行 Route 層函數
   ↓
10. Route 層重新獲取新的 uiState
    ↓
11. Route 層重新調用 Screen，傳入新狀態
    ↓
12. Screen 重新繪製
    ↓
13. 循環回到第 4 步...
```

### Route 層 vs Screen 層 vs ViewModel 層的職責

```
┌─────────────────────────────────────────────────────────────┐
│                    Navigation 層                             │
│              (AppNavHost - 管理導航)                         │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ↓
┌─────────────────────────────────────────────────────────────┐
│                    Route 層                                  │
│  ✅ 創建 ViewModel                                           │
│  ✅ 獲取 UI 狀態                                             │
│  ✅ 創建回調橋樑                                             │
│  ✅ 處理 Android API（Context、Snackbar、Google Sign-In）      │
│  ✅ 管理導航回調                                             │
│  ❌ 定義 UI 佈局                                             │
│  ❌ 處理用戶輸入                                             │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ↓
┌─────────────────────────────────────────────────────────────┐
│                    Screen 層                                 │
│  ✅ 定義 UI 佈局                                             │
│  ✅ 接收狀態並顯示                                           │
│  ✅ 處理用戶輸入                                             │
│  ✅ 調用回調                                                 │
│  ❌ 創建 ViewModel                                           │
│  ❌ 獲取 Context                                             │
│  ❌ 初始化 Android API                                       │
│  ❌ 顯示 Snackbar                                               │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ↓
┌─────────────────────────────────────────────────────────────┐
│                  ViewModel 層                                │
│  ✅ 管理 UI 狀態                                             │
│  ✅ 處理業務邏輯                                             │
│  ✅ 調用 Repository                                          │
│  ✅ 更新狀態                                                 │
│  ❌ 顯示 UI                                                  │
│  ❌ 獲取 Context                                             │
│  ❌ 初始化 Android API                                       │
└─────────────────────────────────────────────────────────────┘
```

### Route 層的設計模式

**模式 1：簡單的 Route（無參數 ViewModel）**
```kotlin
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()  // 無參數
) {
    val uiState = loginViewModel.uiState
    LoginScreen(
        loginUiState = uiState,
        onLoginClick = {
            loginViewModel.onLoginClick { account ->
                onLogin()
            }
        }
    )
}
```

**模式 2：複雜的 Route（帶參數 ViewModel）**
```kotlin
@Composable
fun HomeRoute(
    onNavigateToDetails: () -> Unit,
    homeViewModel: HomeViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return HomeViewModel(
                    userId = UserSession.currentUserId,
                    userAccount = UserSession.currentUserAccount
                ) as T
            }
        }
    )
) {
    LaunchedEffect(Unit) {
        homeViewModel.refreshTransactions()
    }
    
    val transactions = homeViewModel.transactions
    HomeScreen(
        homeTransactions = transactions,
        onNavigateToDetails = onNavigateToDetails
    )
}
```

**模式 3：Route 層的測試**
```kotlin
// 在測試中，可以注入假的 ViewModel
@Test
fun testLoginRoute() {
    val mockViewModel = mockk<LoginViewModel>()
    every { mockViewModel.uiState } returns LoginUiState(account = "test")
    
    composeTestRule.setContent {
        LoginRoute(
            onLogin = {},
            loginViewModel = mockViewModel  // 注入假的 ViewModel
        )
    }
    
    // 驗證 UI 是否正確顯示狀態
    composeTestRule.onNodeWithText("test").assertExists()
}
```

---

### 為什麼 Route 層這麼重要？

```
沒有 Route 層的問題：
❌ Screen 層變得複雜，混合了 UI 和業務邏輯
❌ Screen 層難以測試和預覽
❌ Screen 層依賴 Android 框架，難以重用
❌ 導航邏輯分散在各個地方
❌ ViewModel 創建邏輯混亂

有 Route 層的優點：
✅ Screen 層保持純 UI，易於測試和預覽
✅ Route 層集中管理 ViewModel 和 Android API
✅ 導航邏輯集中在 Route 層，易於維護
✅ Screen 層可以獨立重用
✅ 代碼結構清晰，職責明確
```

---

@Composable
fun HomeRoute(
    onNavigateToDetails: () -> Unit,
    onNavigateToAccount: () -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    onNavigateToChart: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 使用 UserSession 中的 userId 創建 ViewModel
    val homeViewModel: HomeViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return HomeViewModel(userId = UserSession.currentUserId, userAccount = UserSession.currentUserAccount) as T
            }
        }
    )
    
    // 每次進入首頁時刷新交易列表（確保顯示最新的交易）
    LaunchedEffect(Unit) {
        homeViewModel.refreshTransactions()
    }
    
    // HomeViewModel 會自動獲取當前用戶的交易
    val transactions = homeViewModel.transactions
    HomeScreen(
        homeTransactions = transactions,
        onNavigateToDetails = onNavigateToDetails,
        onNavigateToAccount = onNavigateToAccount,
        onNavigateToAddTransaction = onNavigateToAddTransaction,
        onNavigateToChart = onNavigateToChart,
        onSignOut = onSignOut
    )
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
        loginUiState = uiState,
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

## 常見問題

### Q1：ViewModel 和 State 有什麼區別？

```kotlin
// State（狀態）：用於 Composable 內部
@Composable
fun MyScreen() {
    var count by remember { mutableStateOf(0) }  // 只在這個 Composable 中使用
    
    Button(onClick = { count++ }) {
        Text("Count: $count")
    }
}

// ViewModel（狀態）：用於多個 Composable 之間共享
class MyViewModel : ViewModel() {
    var count by mutableStateOf(0)  // 在多個 Composable 中使用
        private set
    
    fun increment() {
        count++
    }
}

@Composable
fun MyScreen(viewModel: MyViewModel = viewModel()) {
    Button(onClick = { viewModel.increment() }) {
        Text("Count: ${viewModel.count}")
    }
}
```

### Q2：為什麼 ViewModel 要繼承 ViewModel 類？

```kotlin
// ViewModel 類提供了：
// 1. viewModelScope - 生命週期感知的 Coroutine Scope
// 2. 自動清理 - 當 Composable 離開時，ViewModel 會被清理
// 3. 狀態保存 - 屏幕旋轉時，ViewModel 不會重新創建

class LoginViewModel : ViewModel() {
    // viewModelScope 是 ViewModel 提供的
    fun onLoginClick() {
        viewModelScope.launch {
            // 這個 Coroutine 會在 ViewModel 被清理時自動取消
        }
    }
}
```

### Q3：如何在 ViewModel 中進行異步操作？

```kotlin
// 使用 viewModelScope.launch
fun onLoginClick(onLoginSuccess: (String) -> Unit) {
    viewModelScope.launch {
        try {
            // 調用 suspend 函數
            val user = userRepository.loginUser(account, password)
            
            if (user != null) {
                onLoginSuccess(user.account)
            }
        } catch (e: Exception) {
            // 處理異常
        }
    }
}

// 為什麼要使用 viewModelScope？
// 1. 自動管理 Coroutine 生命週期
// 2. 當 ViewModel 被清理時，所有 Coroutine 都會被取消
// 3. 避免內存洩漏
```

---

## 總結

### 四層架構

| 層級 | 文件 | 職責 | 例子 |
|------|------|------|------|
| **UI 層** | LoginScreen.kt | 純 UI，無業務邏輯 | 顯示輸入框、按鈕 |
| **橋接層** | LoginRoute.kt | 連接 Navigation 和 UI | 創建 ViewModel、處理 Snackbar |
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

**最後更新**：2025-11-27
