# Navigation 架構說明文件

## 📋 目錄

1. [整體架構](#整體架構)
2. [核心組件](#核心組件)
3. [導航模式](#導航模式)
4. [分層架構](#分層架構)
5. [設計原則](#設計原則)
6. [當前導航流程](#當前導航流程)
7. [使用範例](#使用範例)
8. [擴充指南](#擴充指南)
9. [待實作功能](#待實作功能)

---

## 🏗️ 整體架構

專案採用 **Jetpack Navigation Compose**，採用三層架構設計：

```
MainActivity (應用程式入口)
    ↓
MyMoneyApp (Composable 根組件)
    ↓
AppNavHost (導航主機，管理所有路由)
    ↓
各 Route 組件 (LoginRoute, RegisterRoute...)
    ↓
各 Screen 組件 (LoginScreen, RegisterScreen...)
```

### 檔案結構

```
navigation/
├── AppDestination.kt    # 路由定義（sealed class）
├── AppNavHost.kt        # 導航主機（NavHost 實作）
└── NAVIGATION.md        # 本文件
```

---

## 🔧 核心組件

### 1. AppDestination.kt - 路由定義層

**位置：** `navigation/AppDestination.kt`

**功能：** 使用 `sealed class` 定義所有應用程式的路由

**設計特點：**
- ✅ **類型安全**：使用 sealed class，編譯時期檢查路由正確性
- ✅ **集中管理**：所有路由字串集中在此，避免硬編碼
- ✅ **易於擴充**：新增路由只需在此加入新的 data object
- ✅ **記憶體優化**：使用 `data object` 單例模式

**當前路由：**
```kotlin
sealed class AppDestination(val route: String) {
    data object Login : AppDestination("login")
    data object Register : AppDestination("register")
    data object ForgotPassword : AppDestination("forgot_password")
    // 未來可在此新增主畫面、報表等頁面
}
```

**使用方式：**
```kotlin
// 取得路由字串
val loginRoute = AppDestination.Login.route  // "login"

// 在 NavHost 中使用
composable(AppDestination.Login.route) { ... }
```

---

### 2. AppNavHost.kt - 導航主機層

**位置：** `navigation/AppNavHost.kt`

**功能：** 應用程式的主要 NavHost，集中管理所有頁面的 navigation graph

**設計特點：**
- ✅ **集中管理**：所有路由定義都在此
- ✅ **彈性起始畫面**：可透過 `startDestination` 參數指定
- ✅ **導航邏輯封裝**：`NavHostController` 的操作集中在此
- ✅ **解耦設計**：透過 Lambda 回呼函數傳遞導航事件

**函數簽名：**
```kotlin
@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: AppDestination = AppDestination.Login,
    modifier: Modifier = Modifier
)
```

**參數說明：**
- `navController: NavHostController` - 導航控制器，由 `rememberNavController()` 建立
- `startDestination: AppDestination` - 起始畫面，預設為 `Login`
- `modifier: Modifier` - Compose 修飾符

**當前實作的路由：**
- ✅ `Login` - 登入畫面
- ✅ `Register` - 註冊畫面
- ❌ `ForgotPassword` - 已定義但未實作（目前使用 Dialog）

---

### 3. MainActivity.kt - 應用程式入口

**位置：** `MainActivity.kt`

**初始化流程：**
```kotlin
@Composable
fun MyMoneyApp() {
    val navController: NavHostController = rememberNavController()
    AppNavHost(
        navController = navController,
        startDestination = AppDestination.Login
    )
}
```

**說明：**
1. `rememberNavController()` - 建立並記住 NavController 實例
2. 傳入 `AppNavHost` - 作為應用程式的導航主機
3. 指定起始畫面 - 預設為 `Login` 畫面

---

## 🧭 導航模式

### 模式 1：前進導航（Forward Navigation）

**用途：** 從當前畫面導向新畫面

**實作方式：**
```kotlin
navController.navigate(AppDestination.Register.route)
```

**特點：**
- ✅ 新畫面會加入返回堆疊（Back Stack）
- ✅ 使用者可以透過返回鍵返回上一頁
- ✅ 適用於：登入 → 註冊、主畫面 → 詳細頁面

**範例：**
```kotlin
composable(AppDestination.Login.route) {
    LoginRoute(
        onRegister = {
            navController.navigate(AppDestination.Register.route)
        }
    )
}
```

---

### 模式 2：返回導航（Back Navigation）

**用途：** 返回上一頁

**實作方式：**
```kotlin
navController.popBackStack()
```

**特點：**
- ✅ 移除當前畫面，返回上一頁
- ✅ 自動處理返回堆疊
- ✅ 適用於：註冊 → 返回登入、詳細頁面 → 返回列表

**範例：**
```kotlin
composable(AppDestination.Register.route) {
    RegisterRoute(
        onNavigateBack = { navController.popBackStack() }
    )
}
```

---

### 模式 3：狀態驅動導航（State-Driven Navigation）

**用途：** 根據狀態變化自動觸發導航

**實作方式：**
```kotlin
LaunchedEffect(uiState.registrationSuccess) {
    if (uiState.registrationSuccess) {
        onNavigateBack()
        viewModel.resetSuccessFlag()
    }
}
```

**特點：**
- ✅ 使用 `LaunchedEffect` 監聽狀態變化
- ✅ 狀態改變時自動執行導航
- ✅ 需要重置狀態，避免重複觸發
- ✅ 適用於：註冊成功 → 自動返回登入、登入成功 → 自動導向主畫面

**範例：**
```kotlin
@Composable
fun RegisterRoute(
    onNavigateBack: () -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    val uiState = viewModel.uiState

    LaunchedEffect(uiState.registrationSuccess) {
        if (uiState.registrationSuccess) {
            onNavigateBack()
            viewModel.resetSuccessFlag()
        }
    }
    // ... UI 組件
}
```

---

## 📐 分層架構

專案採用 **三層架構**，每層職責明確：

### 層級 1：Navigation 層（AppNavHost）

**職責：** 管理路由定義與導航邏輯

**位置：** `navigation/AppNavHost.kt`

**特點：**
- 不包含 UI 邏輯
- 只負責導航
- 透過 Lambda 回呼傳遞導航事件

**範例：**
```kotlin
composable(AppDestination.Login.route) {
    LoginRoute(
        onLogin = { /* 登入成功後的導航邏輯 */ },
        onRegister = { navController.navigate(AppDestination.Register.route) }
    )
}
```

---

### 層級 2：Route 層（LoginRoute, RegisterRoute）

**職責：** 連接 Navigation 與 UI，處理 ViewModel 與狀態

**位置：** `ui/{feature}/{Feature}Screen.kt`（Route 函數）

**特點：**
- ✅ 取得 ViewModel 實例
- ✅ 處理導航回呼
- ✅ 處理 Android 特定 API（如 Toast、Context）
- ✅ 連接 ViewModel 狀態與 Screen 組件

**範例：**
```kotlin
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState = viewModel.uiState
    val context = LocalContext.current
    
    LoginScreen(
        uiState = uiState,
        onAccountChanged = viewModel::onAccountChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onLoginClick = { 
            viewModel.onLoginClick { account ->
                Toast.makeText(context, "登入成功！", Toast.LENGTH_SHORT).show()
                onLogin()  // 觸發導航
            }
        },
        onRegisterClick = onRegister
    )
}
```

---

### 層級 3：Screen 層（LoginScreen, RegisterScreen）

**職責：** 純 UI 組件，負責顯示與布局

**位置：** `ui/{feature}/{Feature}Screen.kt`（Screen 函數）

**特點：**
- ✅ **無狀態（Stateless）**：不直接持有狀態
- ✅ **透過參數接收**：狀態和回呼函數都透過參數傳入
- ✅ **可測試**：易於進行單元測試
- ✅ **可重用**：可在不同場景重複使用

**範例：**
```kotlin
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onAccountChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    // 純 UI 組件，不包含業務邏輯
    Column {
        OutlinedTextField(
            value = uiState.account,
            onValueChange = onAccountChanged
        )
        Button(onClick = onLoginClick) {
            Text("登入")
        }
        TextButton(onClick = onRegisterClick) {
            Text("註冊")
        }
    }
}
```

---

## 🎯 設計原則

### 1. 關注點分離（Separation of Concerns）

- **Navigation 層**：只負責導航
- **Route 層**：連接導航與 UI，處理 ViewModel
- **Screen 層**：純 UI 展示

### 2. 依賴注入（Dependency Injection）

ViewModel 透過預設參數注入：
```kotlin
fun LoginRoute(
    viewModel: LoginViewModel = viewModel()
)
```

**優點：**
- ✅ 方便測試時替換
- ✅ 未來可整合 Hilt 等 DI 框架

### 3. 單向資料流（Unidirectional Data Flow）

```
User Action 
    ↓
Screen (觸發回呼)
    ↓
Route (處理事件)
    ↓
ViewModel (更新狀態)
    ↓
Repository (資料操作)
    ↓
Data (資料來源)
    ↓
UI Update (狀態更新)
```

### 4. 解耦設計（Decoupling）

- ✅ ViewModel **不直接操作** Navigation
- ✅ 透過 **Lambda 回呼** 傳遞導航事件
- ✅ Screen 組件**不依賴** Navigation

---

## 🔄 當前導航流程

### 啟動流程

```
啟動應用程式
    ↓
MainActivity.onCreate()
    ↓
MyMoneyApp() [建立 NavController]
    ↓
AppNavHost(startDestination = Login)
    ↓
顯示 LoginRoute
```

### 註冊流程

```
LoginRoute 顯示
    ↓
使用者點擊「註冊」按鈕
    ↓
觸發 onRegisterClick()
    ↓
navController.navigate(Register.route)
    ↓
顯示 RegisterRoute
    ↓
使用者填寫表單並註冊
    ↓
註冊成功 (registrationSuccess = true)
    ↓
LaunchedEffect 監聽到狀態變化
    ↓
navController.popBackStack()
    ↓
返回 LoginRoute
```

### 登入流程（待實作）

```
LoginRoute 顯示
    ↓
使用者輸入帳號密碼
    ↓
點擊「登入」按鈕
    ↓
ViewModel 驗證登入
    ↓
登入成功
    ↓
觸發 onLogin() 回呼
    ↓
[TODO] 導向主畫面
```

---

## 💡 使用範例

### 範例 1：基本導航設定

```kotlin
// MainActivity.kt
@Composable
fun MyMoneyApp() {
    val navController = rememberNavController()
    AppNavHost(
        navController = navController,
        startDestination = AppDestination.Login
    )
}
```

### 範例 2：前進導航

```kotlin
// AppNavHost.kt
composable(AppDestination.Login.route) {
    LoginRoute(
        onRegister = {
            navController.navigate(AppDestination.Register.route)
        }
    )
}
```

### 範例 3：返回導航

```kotlin
// AppNavHost.kt
composable(AppDestination.Register.route) {
    RegisterRoute(
        onNavigateBack = { navController.popBackStack() }
    )
}
```

### 範例 4：狀態驅動導航

```kotlin
// RegisterRoute.kt
@Composable
fun RegisterRoute(
    onNavigateBack: () -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    val uiState = viewModel.uiState

    LaunchedEffect(uiState.registrationSuccess) {
        if (uiState.registrationSuccess) {
            onNavigateBack()
            viewModel.resetSuccessFlag()
        }
    }
    // ... UI
}
```

---

## 🚀 擴充指南

### 步驟 1：在 AppDestination 新增路由

```kotlin
// AppDestination.kt
sealed class AppDestination(val route: String) {
    data object Login : AppDestination("login")
    data object Register : AppDestination("register")
    data object Home : AppDestination("home")  // 新增
    data object Transactions : AppDestination("transactions")  // 新增
}
```

### 步驟 2：在 AppNavHost 新增 composable

```kotlin
// AppNavHost.kt
NavHost(...) {
    // ... 現有路由
    
    composable(AppDestination.Home.route) {
        HomeRoute(
            onNavigateToTransactions = {
                navController.navigate(AppDestination.Transactions.route)
            }
        )
    }
    
    composable(AppDestination.Transactions.route) {
        TransactionsRoute(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
```

### 步驟 3：建立 Route 組件

```kotlin
// ui/home/HomeScreen.kt
@Composable
fun HomeRoute(
    onNavigateToTransactions: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState = viewModel.uiState
    
    HomeScreen(
        uiState = uiState,
        onNavigateToTransactions = onNavigateToTransactions,
        onRefresh = viewModel::refresh
    )
}
```

### 步驟 4：建立 Screen 組件

```kotlin
// ui/home/HomeScreen.kt
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onNavigateToTransactions: () -> Unit,
    onRefresh: () -> Unit
) {
    Column {
        Text("主畫面")
        Button(onClick = onNavigateToTransactions) {
            Text("查看交易")
        }
    }
}
```

---

## 📝 待實作功能

### 1. 登入後導向主畫面

**當前狀態：**
```kotlin
onLogin = {
    // TODO: 登入後導向主畫面
}
```

**建議實作：**
```kotlin
onLogin = {
    navController.navigate(AppDestination.Home.route) {
        // 清除登入相關的返回堆疊
        popUpTo(AppDestination.Login.route) { inclusive = true }
    }
}
```

### 2. ForgotPassword 路由實作

**當前狀態：**
- ✅ 已在 `AppDestination` 定義
- ❌ 未在 `AppNavHost` 實作
- ✅ 目前使用 Dialog 實作

**建議方案：**

**選項 A：實作獨立畫面**
```kotlin
composable(AppDestination.ForgotPassword.route) {
    ForgotPasswordRoute(
        onNavigateBack = { navController.popBackStack() }
    )
}
```

**選項 B：移除路由定義（維持 Dialog）**
```kotlin
// 從 AppDestination 移除 ForgotPassword
// 維持目前的 Dialog 實作方式
```

### 3. 主功能頁面路由

**建議新增的路由：**
- `Home` - 主畫面（儀表板）
- `Transactions` - 交易列表/管理
- `TransactionDetail` - 交易詳細（帶參數）
- `Categories` - 類別管理
- `Accounts` - 帳戶管理
- `Budgets` - 預算管理
- `Reports` - 報表/統計

**範例：**
```kotlin
sealed class AppDestination(val route: String) {
    // 認證相關
    data object Login : AppDestination("login")
    data object Register : AppDestination("register")
    
    // 主功能
    data object Home : AppDestination("home")
    data object Transactions : AppDestination("transactions")
    data object TransactionDetail : AppDestination("transaction_detail/{id}") {
        fun createRoute(id: String) = "transaction_detail/$id"
    }
    data object Categories : AppDestination("categories")
    data object Accounts : AppDestination("accounts")
    data object Budgets : AppDestination("budgets")
    data object Reports : AppDestination("reports")
}
```

---

## 🔍 常見問題

### Q1: 如何傳遞參數到目標畫面？

**A:** 使用路由參數或導航參數

**方式 1：路由參數（Route Arguments）**
```kotlin
// AppDestination.kt
data object TransactionDetail : AppDestination("transaction_detail/{id}") {
    fun createRoute(id: String) = "transaction_detail/$id"
}

// AppNavHost.kt
composable(
    route = "transaction_detail/{id}",
    arguments = listOf(navArgument("id") { type = NavType.StringType })
) { backStackEntry ->
    val id = backStackEntry.arguments?.getString("id") ?: ""
    TransactionDetailRoute(id = id)
}

// 導航時
navController.navigate(AppDestination.TransactionDetail.createRoute("123"))
```

**方式 2：導航參數（Navigation Arguments）**
```kotlin
// 使用 Safe Args（需要額外設定）
// 或使用自訂參數類別
```

### Q2: 如何清除返回堆疊？

**A:** 使用 `popUpTo` 和 `inclusive`

```kotlin
navController.navigate(AppDestination.Home.route) {
    popUpTo(AppDestination.Login.route) { inclusive = true }
}
```

### Q3: 如何處理深層連結（Deep Link）？

**A:** 在 composable 中定義 `deepLinks`

```kotlin
composable(
    route = AppDestination.Home.route,
    deepLinks = listOf(
        navDeepLink { uriPattern = "myapp://home" }
    )
) { ... }
```

---

## 📚 參考資源

- [Jetpack Navigation Compose 官方文件](https://developer.android.com/jetpack/compose/navigation)
- [Navigation Compose 範例](https://github.com/android/compose-samples)

---

## 📌 更新記錄

- **2024-XX-XX** - 初始版本，包含 Login 和 Register 路由
- 待更新：新增主功能頁面路由

