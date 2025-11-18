# 導航設計說明：為什麼要這樣做？

## 📁 檔案資訊

**位置：** `app/src/main/java/com/example/my_money/navigation/NAVIGATION_DESIGN.md`

**目的：** 說明專案中導航（頁面切換）的設計原因和架構決策

**相關檔案：**
- `AppDestination.kt` - 路由定義（sealed class）
- `AppNavHost.kt` - 導航主機（NavHost 實作）
- `NAVIGATION.md` - 完整的導航架構說明文件

**相關類別：**
- `AppDestination` - 路由定義類別（sealed class）
- `AppNavHost` - 導航主機 Composable 函數
- `LoginRoute` - 登入畫面路由 Composable 函數（位於 `ui/login/LoginScreen.kt`）
- `RegisterRoute` - 註冊畫面路由 Composable 函數（位於 `ui/register/RegisterScreen.kt`）
- `LoginScreen` - 登入畫面 UI 組件（位於 `ui/login/LoginScreen.kt`）
- `RegisterScreen` - 註冊畫面 UI 組件（位於 `ui/register/RegisterScreen.kt`）

**設計模式：**
- 分層架構（Layered Architecture）
- 依賴注入（Dependency Injection）
- 單一職責原則（Single Responsibility Principle）

---

## 📋 目錄

1. [設計困惑點](#設計困惑點)
2. [為什麼要分層？](#為什麼要分層)
3. [為什麼要用 Lambda 傳遞？](#為什麼要用-lambda-傳遞)
4. [完整流程解析](#完整流程解析)
5. [設計優點](#設計優點)
6. [如果不用這種設計會怎樣？](#如果不用這種設計會怎樣)
7. [實際範例對比](#實際範例對比)

---

## 🤔 設計困惑點

### 常見疑問

```kotlin
// AppNavHost.kt
composable(AppDestination.Login.route) {
    val onLogin: () -> Unit = {
        // TODO: 登入後導向主畫面
    }
    val onRegister: () -> Unit = {
        navController.navigate(AppDestination.Register.route)
    }
    LoginRoute(
        onLogin = onLogin,      // 為什麼要這樣傳？
        onRegister = onRegister // 為什麼不直接在 LoginRoute 裡導航？
    )
}
```

**疑問：**
- 為什麼不直接在 `LoginRoute` 裡面使用 `navController`？
- 為什麼要定義 lambda 再傳給 `LoginRoute`？
- 這樣做有什麼好處？

---

## 🏗️ 為什麼要分層？

### 三層架構設計

```
AppNavHost（導航層）
    ↓ 定義導航邏輯，傳入 lambda
LoginRoute（橋接層）
    ↓ 處理 UI 和 ViewModel，接收 lambda
LoginScreen（UI 層）
    ↓ 純 UI 組件，觸發回呼
```

### 各層職責

#### 1. AppNavHost（導航層）

**職責：**
- ✅ 管理所有路由定義
- ✅ 控制頁面之間的導航邏輯
- ✅ 決定「從哪裡導航到哪裡」

**為什麼要這樣做？**
- 集中管理：所有導航邏輯在一個地方，容易維護
- 統一控制：可以統一處理導航邏輯（如清除返回堆疊）
- 彈性：可以根據不同情況傳入不同的導航邏輯

#### 2. LoginRoute（橋接層）

**職責：**
- ✅ 連接 Navigation 和 UI
- ✅ 處理 ViewModel 和狀態管理
- ✅ 處理 Android 特定 API（Toast、Context）
- ✅ **不直接控制導航**，而是接收導航邏輯

**為什麼要這樣做？**
- 解耦：`LoginRoute` 不需要知道 `NavController` 的存在
- 可測試：可以傳入假的 lambda 進行測試
- 可重用：`LoginRoute` 可以在不同場景使用（測試、預覽）

#### 3. LoginScreen（UI 層）

**職責：**
- ✅ 純 UI 組件
- ✅ 顯示畫面
- ✅ 觸發回呼函數

**為什麼要這樣做？**
- 純 UI：不包含業務邏輯，只負責顯示
- 可重用：可以在不同場景使用（測試、預覽、實際運行）

---

## 🔄 為什麼要用 Lambda 傳遞？

### 設計模式：依賴注入（Dependency Injection）

```kotlin
// ❌ 不好的設計：直接依賴 NavController
@Composable
fun LoginRoute() {
    val navController = rememberNavController()  // ❌ 直接建立 NavController
    // 問題：LoginRoute 和 AppNavHost 各自有 NavController，無法協調
}

// ✅ 好的設計：透過 Lambda 注入導航邏輯
@Composable
fun LoginRoute(
    onRegister: () -> Unit  // ✅ 接收導航邏輯
) {
    // LoginRoute 不需要知道 NavController 的存在
    // 只需要知道「當使用者點擊註冊時，呼叫 onRegister()」
}
```

### 為什麼這樣設計？

#### 1. 解耦（Decoupling）

```kotlin
// LoginRoute 不需要知道 NavController
// 只需要知道「當使用者點擊註冊時，呼叫 onRegister()」
LoginRoute(
    onRegister = { navController.navigate(...) }  // 導航邏輯由外部提供
)
```

**優點：**
- `LoginRoute` 不依賴 `NavController`
- 可以輕鬆替換導航邏輯
- 更容易測試

#### 2. 單一職責原則（Single Responsibility Principle）

```kotlin
// AppNavHost：負責導航
val onRegister: () -> Unit = {
    navController.navigate(AppDestination.Register.route)
}

// LoginRoute：負責 UI 和 ViewModel
LoginRoute(
    onRegister = onRegister  // 只負責「呼叫」導航邏輯
)
```

**優點：**
- 每個組件只負責一件事
- 更容易理解和維護

#### 3. 可測試性（Testability）

```kotlin
// 測試時可以傳入假的 lambda
LoginRoute(
    onRegister = { 
        // 測試用的假導航邏輯
        println("測試：應該導航到註冊畫面")
    }
)
```

**優點：**
- 不需要實際的 `NavController` 就可以測試
- 可以驗證「是否正確呼叫了導航邏輯」

---

## 🔍 完整流程解析

### 當使用者點擊「註冊」按鈕時

```
1. LoginScreen 顯示「註冊」按鈕
   ↓
2. 使用者點擊按鈕
   ↓
3. LoginScreen 觸發 onRegisterClick 回呼
   ↓
4. LoginRoute 接收到 onRegisterClick
   ↓
5. LoginRoute 呼叫傳入的 onRegister lambda
   ↓
6. 執行 AppNavHost 中定義的導航邏輯：
   navController.navigate(AppDestination.Register.route)
   ↓
7. NavHost 切換到註冊畫面
```

### 代碼追蹤

```kotlin
// 1. AppNavHost.kt - 定義導航邏輯
val onRegister: () -> Unit = {
    navController.navigate(AppDestination.Register.route)
}

// 2. AppNavHost.kt - 傳給 LoginRoute
LoginRoute(
    onRegister = onRegister
)

// 3. LoginScreen.kt - LoginRoute 接收並傳給 LoginScreen
LoginRoute(
    onRegister: () -> Unit  // 接收 lambda
) {
    LoginScreen(
        onRegisterClick = onRegister  // 傳給 LoginScreen
    )
}

// 4. LoginScreen.kt - LoginScreen 觸發回呼
Button(onClick = onRegisterClick) {  // 使用者點擊
    Text("註冊")
}

// 5. 執行導航邏輯
onRegisterClick()  // → onRegister() → navController.navigate(...)
```

---

## ✅ 設計優點

### 1. 集中管理導航邏輯

```kotlin
// 所有導航邏輯都在 AppNavHost 中
composable(AppDestination.Login.route) {
    val onRegister: () -> Unit = {
        navController.navigate(AppDestination.Register.route)
    }
    LoginRoute(onRegister = onRegister)
}

composable(AppDestination.Register.route) {
    val onNavigateBack: () -> Unit = {
        navController.popBackStack()
    }
    RegisterRoute(onNavigateBack = onNavigateBack)
}
```

**優點：**
- 容易找到所有導航邏輯
- 修改導航邏輯時只需要改一個地方

### 2. 組件解耦

```kotlin
// LoginRoute 不需要知道 NavController
// 只需要知道「當使用者點擊註冊時，呼叫 onRegister()」
LoginRoute(
    onRegister: () -> Unit  // 不依賴 NavController
)
```

**優點：**
- `LoginRoute` 可以在不同場景使用（測試、預覽）
- 更容易替換導航邏輯

### 3. 可測試性

```kotlin
// 測試時可以傳入假的 lambda
@Test
fun testLoginRoute() {
    var navigationCalled = false
    LoginRoute(
        onRegister = { navigationCalled = true }
    )
    // 驗證是否正確呼叫了導航邏輯
    assertTrue(navigationCalled)
}
```

**優點：**
- 不需要實際的 `NavController` 就可以測試
- 可以驗證導航邏輯是否正確執行

### 4. 彈性擴展

```kotlin
// 未來可以根據不同情況傳入不同的導航邏輯
if (isLoggedIn) {
    val onLogin: () -> Unit = {
        navController.navigate(AppDestination.Home.route)
    }
} else {
    val onLogin: () -> Unit = {
        navController.navigate(AppDestination.Login.route)
    }
}
LoginRoute(onLogin = onLogin)
```

**優點：**
- 可以根據不同情況傳入不同的導航邏輯
- 不需要修改 `LoginRoute` 的代碼

---

## ❌ 如果不用這種設計會怎樣？

### 方式 1：直接在 LoginRoute 中使用 NavController

```kotlin
// ❌ 不好的設計
@Composable
fun LoginRoute() {
    val navController = rememberNavController()  // ❌ 問題：每個 Route 都有自己的 NavController
    
    LoginScreen(
        onRegisterClick = {
            navController.navigate("register")  // ❌ 問題：無法與 AppNavHost 協調
        }
    )
}
```

**問題：**
- ❌ `LoginRoute` 和 `AppNavHost` 各自有 `NavController`，無法協調
- ❌ 導航邏輯散落在各處，難以維護
- ❌ 無法統一管理導航邏輯

### 方式 2：直接傳入 NavController

```kotlin
// ⚠️ 可以，但不是最佳實踐
@Composable
fun LoginRoute(
    navController: NavHostController  // ⚠️ 直接傳入 NavController
) {
    LoginScreen(
        onRegisterClick = {
            navController.navigate("register")
        }
    )
}
```

**問題：**
- ⚠️ `LoginRoute` 直接依賴 `NavController`，耦合度高
- ⚠️ 測試時需要實際的 `NavController`
- ⚠️ `LoginRoute` 需要知道如何導航，違反單一職責原則

### 方式 3：使用 Lambda（目前的方式）✅

```kotlin
// ✅ 最佳實踐
@Composable
fun LoginRoute(
    onRegister: () -> Unit  // ✅ 只接收導航邏輯，不依賴 NavController
) {
    LoginScreen(
        onRegisterClick = onRegister  // ✅ 只負責呼叫
    )
}
```

**優點：**
- ✅ 解耦：`LoginRoute` 不依賴 `NavController`
- ✅ 可測試：可以傳入假的 lambda
- ✅ 可重用：可以在不同場景使用
- ✅ 單一職責：`LoginRoute` 只負責 UI 和 ViewModel

---

## 📊 實際範例對比

### 範例：從登入畫面導航到註冊畫面

#### ❌ 不好的設計

```kotlin
// LoginRoute.kt
@Composable
fun LoginRoute() {
    val navController = rememberNavController()  // ❌ 問題：無法與 AppNavHost 協調
    
    LoginScreen(
        onRegisterClick = {
            navController.navigate("register")  // ❌ 問題：硬編碼路由字串
        }
    )
}
```

**問題：**
- 無法與 `AppNavHost` 協調
- 路由字串硬編碼，容易打錯字
- 導航邏輯散落在各處

#### ✅ 好的設計（目前的方式）

```kotlin
// AppNavHost.kt
composable(AppDestination.Login.route) {
    val onRegister: () -> Unit = {
        navController.navigate(AppDestination.Register.route)  // ✅ 集中管理
    }
    LoginRoute(onRegister = onRegister)  // ✅ 傳入導航邏輯
}

// LoginRoute.kt
@Composable
fun LoginRoute(
    onRegister: () -> Unit  // ✅ 接收導航邏輯
) {
    LoginScreen(
        onRegisterClick = onRegister  // ✅ 只負責呼叫
    )
}
```

**優點：**
- 導航邏輯集中在 `AppNavHost`
- 使用類型安全的 `AppDestination`
- `LoginRoute` 不依賴 `NavController`

---

## 🎯 總結

### 為什麼要這樣設計？

1. **分層架構**：每層只負責自己的職責
   - `AppNavHost`：導航邏輯
   - `LoginRoute`：UI 和 ViewModel
   - `LoginScreen`：純 UI

2. **Lambda 傳遞**：解耦和可測試性
   - `LoginRoute` 不依賴 `NavController`
   - 可以傳入假的 lambda 進行測試
   - 可以根據不同情況傳入不同的導航邏輯

3. **集中管理**：所有導航邏輯在 `AppNavHost` 中
   - 容易找到和修改
   - 統一控制導航行為

### 核心概念

```
導航邏輯（AppNavHost）
    ↓ 透過 Lambda 傳遞
橋接層（LoginRoute）
    ↓ 接收並傳遞
UI 層（LoginScreen）
    ↓ 觸發回呼
執行導航
```

### 記住這個原則

> **「導航邏輯應該集中在導航層（AppNavHost），而不是散落在各個 Route 中」**

這樣設計讓代碼更清晰、更容易維護、更容易測試！

---

## 📚 相關文件

- [NAVIGATION.md](./NAVIGATION.md) - 完整的導航架構說明
- [AppDestination.kt](./AppDestination.kt) - 路由定義
- [AppNavHost.kt](./AppNavHost.kt) - 導航主機實作

