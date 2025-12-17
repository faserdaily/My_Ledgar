# 05｜ViewModel：狀態建模（UiState）、一次性事件、錯誤/Loading

本篇以 **本專案現況**整理 ViewModel 的「狀態建模」：

- 如何用 `UiState` 表達畫面狀態
- `Loading / Error / SuccessMessage` 放哪裡、怎麼清
- 一次性事件（Snackbar/導航/Toast）在本專案目前怎麼做、以及為何會遇到重播問題

範例來源（實際專案檔案）：

- `LoginViewModel` + `LoginUiState`
- `RegisterViewModel` + `RegisterUiState`
- `AccountViewModel` + `AccountUiState`
- `TransactionViewModel` + `TransactionUiState`
- `HomeViewModel`（沒有 UiState，改用多個 state 欄位）

---

## 1. 什麼是「狀態建模」？

對 Compose + ViewModel 來說，核心目標是：

- UI 只根據「狀態」渲染（state → UI）
- 使用者操作只觸發「事件」回到 ViewModel（UI event → VM）
- ViewModel 更新狀態後，Compose 自動重組

所以「狀態建模」就是：把畫面會用到的資料，用一個穩定的結構表達出來（通常是 `UiState`）。

---

## 2. 本專案的兩種狀態風格

### 2.1 `UiState` data class（多數畫面）

特徵：

- `data class XxxUiState(...)`
- ViewModel 內 `private var _uiState by mutableStateOf(XxxUiState())`
- 更新用 `.copy(...)`

本專案例子：

- `LoginUiState`（登入/對話框/軟刪除等狀態都放在同一個 state）
- `RegisterUiState`（表單 + 欄位級錯誤 + isLoading）
- `AccountUiState`（表單 + 列表 + isLoading/isSaving/isDeleting）
- `TransactionUiState`（表單 + 下拉資料 + isLoading/isSaving）
- `CalculatorUiState`（純計算器狀態，無 error/loading）

優點：

- Screen 只要吃一個 state 參數，Preview / 測試更容易
- 狀態集中，新增欄位不容易漏接

### 2.2 ViewModel 直接暴露多個 state 欄位（Home）

特徵：

- `var transactions by mutableStateOf(...)`
- `var isLoading by mutableStateOf(...)`
- `var errorMessage by mutableStateOf(...)`
- 還有一些 filter 狀態用 `mutableStateOf(...)` 包起來

本專案例子：

- `HomeViewModel`

優點：

- 小畫面/簡單狀態時寫起來快

缺點：

- Screen 會吃很多參數（或 Route 要搬更多東西）
- 狀態分散，維護成本上升

---

## 3. Loading / Error / Success：建議的最小集合（以本專案為準）

### 3.1 Loading（兩種常見）

你專案已經出現兩類 loading：

- **頁面資料載入**：`isLoading`
  - 例：`AccountUiState.isLoading`、`TransactionUiState.isLoading`
- **提交/儲存動作**：`isSaving` / `isLoggingIn` / `isDeleting...`
  - 例：`TransactionUiState.isSaving`
  - 例：`LoginUiState.isLoggingIn`
  - 例：`AccountUiState.isSaving/isDeleting`

原則：

- 「載入頁面資料」跟「提交表單」分開，UI 才能做出正確禁用/Loading 的顯示。

### 3.2 Error（全域 + 欄位級）

你專案的表單狀態普遍同時有：

- **全域錯誤**：`error: String?`（或 `loginError`、`errorMessage`）
- **欄位錯誤**：`accountError/passwordError/...`

原則：

- 欄位錯誤用來貼近輸入欄位顯示
- 全域錯誤用來顯示「操作失敗」類型（例如網路錯誤）

### 3.3 SuccessMessage（可有可無，但要注意一次性）

你專案有：

- `successMessage: String?`（Account/Transaction）
- 或 boolean flag（Register 用 `registrationSuccess`）

重點：`successMessage` 通常是「一次性事件」，如果把它當 state 長期留著，UI 可能會重複顯示。

---

## 4. 一次性事件：本專案目前怎麼做？

在你專案現況，常見一次性事件有：

- 顯示 Snackbar
- 導航（成功後跳轉）

你目前主要用兩種方式處理：

### 4.1 把一次性事件放在 Route（目前最常見）

例：`LoginRoute`

- Route 拿 `SnackbarHostState`
- 成功回呼時：
  - 顯示 Snackbar
  - delay
  - 呼叫 `onLogin()` 導頁

好處：

- Screen 不碰 Snackbar/導航
- ViewModel 不需要知道 NavController

注意點：

- 這種做法通常需要 ViewModel 提供「結果回呼」或「狀態旗標」，讓 Route 決定何時觸發一次性事件

### 4.2 把錯誤字串放在 ViewModel state，Route 用 `LaunchedEffect` 監聽後顯示（Home）

例：`HomeRoute`

- 監聽 `homeViewModel.errorMessage`
- 有錯誤就 showSnackbar，延遲後再 `homeViewModel.clearError()`

好處：

- 不需要 ViewModel 回呼參數

風險（一次性事件常見問題）：

- 如果忘記清除（clear），會重播
- 如果 configuration change 或重組邏輯處理不當，也可能重播

---

## 5. 建模規則（你照著寫，新畫面會很穩）

### 5.1 `UiState` 建議分區（本專案已大量使用）

- **表單輸入**：account/password/notes...
- **衍生狀態**：例如 selectedCategory/availableAccounts
- **操作狀態**：isLoading/isSaving/isDeleting...
- **錯誤/成功**：error/successMessage + 欄位錯誤
- **模式狀態**：editingId / showDialog flags

### 5.2 ViewModel 更新 state 的固定寫法

你專案常見兩種：

- 直接 `_uiState = _uiState.copy(...)`
- 包一層 helper（`updateState { copy(...) }` / `updateUiState { it.copy(...) }`）

原則：

- 盡量讓所有狀態更新都走同一條路（統一好追）

---

## 6.（進階）如果你要「更標準」的一次性事件做法

目前專案幾乎沒有用 `Flow/Channel` 來處理一次性事件。

如果之後要引入，方向通常是：

- ViewModel 提供 `UiEvent`（例如 `ShowSnackbar(text)`、`Navigate(route)`）
- Route 收集事件並執行副作用

這可以避免把一次性事件硬塞在 `UiState` 裡造成重播，但會引入更多結構與樣板碼。


