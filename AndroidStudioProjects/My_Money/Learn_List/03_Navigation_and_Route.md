# 03｜Navigation and Route：為什麼拆三層？

本篇用本專案現況說明：為什麼 Navigation 會拆成 **三層**，以及每層各自負責什麼。

本專案實際對應：

- **Navigation（NavHost/Graph）**：`AppNavHost.kt`
- **Route（橋接層）**：`*Route.kt`（例如 `LoginRoute`、`HomeRoute`）
- **Screen（純 UI）**：`*Screen.kt`（例如 `LoginScreen`、`HomeScreen`）

---

## 1. 三層各自負責什麼

### 1.1 Navigation（`AppNavHost`）：定義「有哪些畫面」與「怎麼走」

檔案：`app/src/main/java/com/example/my_money/navigation/AppNavHost.kt`

職責：

- 定義路由（`NavHost { composable(...) { ... } }`）
- 決定起始畫面（`startDestination`）
- 實作「畫面切換」策略（例如登入後 `popUpTo(Login)` 避免返回鍵回登入）
- 封裝路由參數（例如交易編輯：`${Transaction.route}/{transactionId}`）

它不該做的事：

- 不處理 UI 狀態
- 不直接做資料查詢
- 不碰 UI 細節

### 1.2 Route（`*Route`）：橋接「Navigation ↔ ViewModel ↔ Screen」

檔案例子：

- `app/src/main/java/com/example/my_money/ui/login/LoginRoute.kt`
- `app/src/main/java/com/example/my_money/ui/home/HomeRoute.kt`

職責：

- 取得/建立 ViewModel（`viewModel()` 或 Factory）
- 管理 Android/平台物件（`Context`、ActivityResult、權限、第三方 SDK）
- 管理一次性副作用（Snackbar、delay、導頁、回呼組裝）
- 把 ViewModel state 與事件，組裝成 Screen 需要的參數

它不該做的事：

- 不直接寫一堆 UI Layout（那是 Screen 的工作）
- 不把 Repository 直接塞進 UI（避免 UI 層知道資料層）

### 1.3 Screen（`*Screen`）：純 UI + 回呼

檔案例子：

- `app/src/main/java/com/example/my_money/ui/login/LoginScreen.kt`

職責：

- 顯示 UI（layout、樣式、元件組合）
- 讀取 `UiState` 決定顯示內容
- 把使用者操作轉成 callback（例如 `onLoginClick()`）

它不該做的事：

- 不拿 `NavController`
- 不呼叫 Repository
- 不開協程做流程控制（例如 delay 後導頁）

---

## 2. 為什麼要拆三層（核心原因）

### 2.1 讓 UI 變「可重用、可 Preview、可測」

像 `LoginScreen` 只吃 `LoginUiState + callbacks`：

- Preview 時可以直接塞假資料（你專案也有 `LoginScreenPreview()`）
- Screen 不依賴 Navigation/Context，所以更容易重用（例如之後換成不同 Nav 架構也不影響）

### 2.2 把「平台/副作用」集中，避免污染 ViewModel 或 Screen

你專案的 `LoginRoute` 負責：

- Google Sign-In 客戶端初始化
- ActivityResult 回傳處理
- 顯示 Snackbar、delay、再導頁

如果把這些塞進 Screen：

- Screen 會綁死 Android API，變得難 Preview/難測

如果把這些塞進 ViewModel：

- ViewModel 會被迫知道 `Context/ActivityResult`，變得不乾淨（也更難測）

拆出 Route 後：

- Screen 保持純 UI
- ViewModel 保持「狀態 + 業務邏輯」
- Route 變成「專門處理 Android/流程副作用」的地方

### 2.3 Navigation 可維持「單一入口」管理路由策略

把所有 `navigate/popUpTo/帶參數`集中在 `AppNavHost`：

- 很快能看懂整個 app 有哪些頁、如何進出
- 修改路由規則（例如登入後是否可返回）只動一處
- 帶參數的路由（例如編輯交易）統一管理，避免散落各處拼字串

---

## 3. 本專案的「資料與事件」流向（照這個寫就不會亂）

### 3.1 事件流（使用者操作）

- `Screen`：使用者點擊 → 呼叫 callback
- `Route`：把 callback 轉成 `viewModel.onXxx(...)`，或先做平台/副作用再呼叫 ViewModel
- `ViewModel`：更新 state、呼叫 Repository
- `Route`：必要時根據結果顯示 Snackbar/導頁

### 3.2 狀態流（UI 顯示）

- `ViewModel`：用 `mutableStateOf`/`UiState.copy(...)` 更新
- `Route`：讀 `viewModel.uiState`，傳給 `Screen`
- `Screen`：根據 `UiState` 渲染

---

## 4. 本專案的兩個具體例子

### 4.1 Login：Route 集中 Google Sign-In 與 Snackbar 導頁

- Navigation：`AppNavHost` 定義 `Login` composable，組 `onLogin/onRegister/onCalculator`
- Route：`LoginRoute`
  - `viewModel()` 拿 `LoginViewModel`
  - 管 Google Sign-In + ActivityResult
  - 成功時顯示 Snackbar、delay、再呼叫 `onLogin()` 讓 Navigation 導到 Home
- Screen：`LoginScreen` 只顯示 UI、把點擊事件丟回去

### 4.2 Home：Route 用 Factory 把 `UserSession` 帶進 ViewModel

- Route：`HomeRoute`
  - 用 `ViewModelProvider.Factory` 建 `HomeViewModel(userId = UserSession.currentUserId, ...)`
  - `LaunchedEffect(Unit)` 進頁刷新資料
  - 監聽 `homeViewModel.errorMessage` 顯示 Snackbar

---

## 5. 寫新畫面時的落地規則（本專案版本）

- 新增一個畫面，通常會有三個檔：
  - `XxxScreen.kt`：純 UI（UiState + callbacks）
  - `XxxRoute.kt`：拿 ViewModel、管副作用、組裝參數給 Screen
  - `XxxViewModel.kt`：狀態與業務邏輯
- 把 `navigate(...)` 這類事情留在：
  - `AppNavHost`（組回呼）
  - 或 Route（接收回呼後觸發）
  - 但不要放在 Screen


