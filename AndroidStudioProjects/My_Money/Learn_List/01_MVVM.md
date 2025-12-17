# 01｜本專案的 MVVM：架構解說 + 實例追蹤

本篇只講 **你這個專案目前已經存在的做法**，用最短路徑說清楚：

- **UI（Compose）**             ：`*Screen.kt`
- **Route（UI/導航橋接層）**     ：`*Route.kt`
- **ViewModel（狀態 + 邏輯）**   ：`*ViewModel.kt`
- **Repository（資料存取）**     ：`data/repositories/*`
- **資料來源（Firestore）**      ：`FirestoreRepository.kt`
                                或直接用`FirebaseFirestore`

---

## 1. 專案裡的 MVVM 分層長什麼樣子

### UI（View）：`*Screen.kt`

特徵：**純 UI + 回呼**，不直接碰 Repository、不做導航、不開協程。

- 例：`app/src/main/java/com/example/my_money/ui/login/LoginScreen.kt`
  - 參數是 `LoginUiState` + 一堆 `onXxx` callbacks
  - UI 只讀 state、把事件往上丟（例如 `onLoginClick()`）

### Route（橋接層）：`*Route.kt`

特徵：把「Android/導航/副作用」集中在這層，讓 Screen 保持乾淨。

- 例：`app/src/main/java/com/example/my_money/ui/login/LoginRoute.kt`
  - 取得 `LoginViewModel`（`viewModel()`）
  - 管 Google Sign-In（`GoogleSignInClient`、Activity Result）
  - 管 Snackbar（`SnackbarHostState` + coroutine 延遲關閉）
  - 最後把 `loginViewModel.uiState` 和 `loginViewModel::onXxx` 接到 `LoginScreen`

### ViewModel：`*ViewModel.kt`

特徵：**UI 狀態（State）+ 業務邏輯（Logic）**。

你的專案目前多數是：

- 用 `mutableStateOf(...)` 持有 state（Compose 會因為 state 改變而重組）
- 用 `viewModelScope.launch { ... }` 跑非同步任務
- 直接 new Repository（目前未導入 DI/Hilt）

例：`app/src/main/java/com/example/my_money/ui/login/LoginViewModel.kt`

- `private var _uiState by mutableStateOf(LoginUiState())`
- 暴露 `val uiState get() = _uiState`
- `onLoginClick()`：驗證輸入 → 呼叫 `UserRepository.loginUser(...)` → 成功就寫 `UserSession` + 回呼上層導航

### Repository：`data/repositories/*`

特徵：封裝資料操作（Firestore 讀寫、資料轉換），讓 ViewModel 不需要知道資料庫細節。

你的專案同時存在兩種風格：

- **專用 Repo 直接用 FirebaseFirestore**：例 `UserRepository`
- **專用 Repo 包一層底層 Repo（FirestoreRepository）**：例 `TransactionRepository`（內部用 `FirestoreRepository` 做 CRUD）

底層 Firestore 操作集中在：

- `app/src/main/java/com/example/my_money/data/repositories/FirestoreRepository.kt`

---

## 2. 專案入口：從 Activity 到第一個畫面

### 2.1 `MainActivity` 啟動 Compose + NavHost

檔案：`app/src/main/java/com/example/my_money/MainActivity.kt`

- `setContent { My_MoneyTheme { MyMoneyApp() } }`
- `MyMoneyApp()` 內 `rememberNavController()`，再呼叫 `AppNavHost(...)`

### 2.2 `AppNavHost` 集中管理路由（Navigation Graph）

檔案：`app/src/main/java/com/example/my_money/navigation/AppNavHost.kt`

- `NavHost(startDestination = AppDestination.Login.route)`
- 在 `Login` 目的地建立 `onLogin/onRegister/onCalculator`，再交給 `LoginRoute(...)`
- 登出時呼叫 `UserSession.clearCurrentUser()`，再 `navigate(AppDestination.Login.route)` 並 `popUpTo(0)` 清空堆疊

---

## 3. 實例 A：Login（UI ↔ ViewModel ↔ Repository）

### 3.1 UI State 長相：`LoginUiState`

檔案：`app/src/main/java/com/example/my_money/ui/login/LoginUiState.kt`

- 用不可變 `data class` 存 UI 需要的所有欄位
- ViewModel 用 `.copy(...)` 更新欄位，Compose 會重組

重點欄位：

- `account/password/isPasswordVisible`
- `loginError/isLoggingIn`
- 對話框狀態：`showForgotPasswordDialog`、`forgotPasswordAccount`、`isResettingPassword`

### 3.2 Screen：純 UI（不碰 ViewModel/Repository）

檔案：`app/src/main/java/com/example/my_money/ui/login/LoginScreen.kt`

做法：`LoginScreen(loginUiState, onAccountChanged, onLoginClick, ...)`

- UI 只做顯示、與把事件丟回去
- 例如按登入：
  - `focusManager.clearFocus()`
  - 呼叫 `onLoginClick()`

### 3.3 Route：把「副作用/平台 API」放這裡

檔案：`app/src/main/java/com/example/my_money/ui/login/LoginRoute.kt`

你目前在這層做了幾件事：

- **取 ViewModel**：`loginViewModel: LoginViewModel = viewModel()`
- **平台 API**：`Context`、Google Sign-In、ActivityResult
- **一次性效果**：顯示 Snackbar、delay、再導航
- **狀態繫結**：`LoginScreen(loginUiState = loginViewModel.uiState, onAccountChanged = { loginViewModel.onAccountChanged(it) }, ...)`

這樣的好處：

- `LoginScreen` 變成可重用/可 Preview 的純 UI
- 任何「要用 Android 的東西」集中在 Route，ViewModel 相對乾淨

### 3.4 ViewModel：狀態與流程控制中心

檔案：`app/src/main/java/com/example/my_money/ui/login/LoginViewModel.kt`

流程（以帳密登入為例）：

1. UI 點擊 → Route 呼叫 `loginViewModel.onLoginClick(onLoginSuccess)`
2. ViewModel 先驗證 state（帳號/密碼是否空）
3. `viewModelScope.launch { ... }` 開協程
4. 呼叫 Repository：
   - `val user = userRepository.loginUser(account, password)`
5. 成功：
   - `UserSession.setCurrentUser(user.id ?: "", user.account)`
   - 更新 `_uiState`（關閉 loading）
   - 呼叫 `onLoginSuccess(...)`（讓 Route 做 snackbar/導航）
6. 失敗：
   - 更新 `_uiState.loginError`

### 3.5 Repository：資料存取（Firestore）

檔案：`app/src/main/java/com/example/my_money/data/repositories/UserRepository.kt`

重點：

- 直接使用 `FirebaseFirestore.getInstance()` 對 `users` 集合做查詢/更新
- `loginUser()`：查 `account`，若找不到再查 `del_$account`（軟刪除帳號）
- 密碼驗證用 `PasswordUtils.verifyPassword(...)`（依 `PasswordType`）

---

## 4. 實例 B：Home（Route 用 Factory 注入 userId → ViewModel → Repo）

### 4.1 Session：跨畫面共用目前登入者

檔案：`app/src/main/java/com/example/my_money/data/UserSession.kt`

- `UserSession.currentUserId/currentUserAccount`：登入後由 `LoginViewModel` 設定
- `HomeRoute` 會讀 `UserSession` 來建立 ViewModel

### 4.2 HomeRoute：用 `ViewModelProvider.Factory` 帶參數建 ViewModel

檔案：`app/src/main/java/com/example/my_money/ui/home/HomeRoute.kt`

你目前沒有 DI，所以採用自訂 Factory：

- `viewModel(factory = object : ViewModelProvider.Factory { ... return HomeViewModel(userId = UserSession.currentUserId, ...) })`
- 進入頁面時 `LaunchedEffect(Unit) { homeViewModel.refreshTransactions() }`
- 監聽錯誤訊息 `LaunchedEffect(homeViewModel.errorMessage) { ... }` 顯示 Snackbar，然後呼叫 `homeViewModel.clearError()`

### 4.3 HomeViewModel：持有資料 + 產生可直接給 UI 的狀態

檔案：`app/src/main/java/com/example/my_money/ui/home/HomeViewModel.kt`

結構：

- Repo：`TransactionRepository()`、`AccountRepository()`
- 狀態：
  - `var transactions by mutableStateOf(emptyList())`
  - `var accounts by mutableStateOf(emptyList())`
  - `var errorMessage by mutableStateOf(null)`
- 初始化：`init { loadTransactions(); loadCategories(); loadAccounts() }`

### 4.4 TransactionRepository：專用 Repo 使用底層 `FirestoreRepository`

檔案：`app/src/main/java/com/example/my_money/data/repositories/TransactionRepository.kt`

- `addTransaction()` / `getAllTransactions()` / `getTransaction()` / `updateTransaction()` / `deleteTransaction()`
- `getTransactionsByUserId(userId)`：目前做法是 **先取全部交易再客戶端篩選**，並用 `DateUtils` 排序

底層 CRUD 在：

- `app/src/main/java/com/example/my_money/data/repositories/FirestoreRepository.kt`

---

## 5. 本專案 MVVM 實作的「可直接照抄規則」

- **Screen 只做 UI**：輸入是 `UiState + callbacks`，不直接碰 ViewModel/Repository
- **Route 管副作用**：導航、Snackbar、Context/ActivityResult 等平台物件放 Route
- **ViewModel 管狀態 + 業務邏輯**：用 `mutableStateOf` + `.copy()`，非同步用 `viewModelScope.launch`
- **Repository 封裝資料存取**：Firestore/轉換/排序/查詢集中在 Repo

---

## 6. 後續文件（先預留方向）

下一步如果要擴充教學檔，建議接著做：

- ViewModel 狀態建模（`UiState`、一次性事件、錯誤/Loading）


