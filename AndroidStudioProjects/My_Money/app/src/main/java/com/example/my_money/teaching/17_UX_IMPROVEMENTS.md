# 17. UX 改進指南 - Snackbar、錯誤訊息優化、長按視覺提示

## 📋 目錄
1. [Snackbar 統一使用](#snackbar-統一使用)
2. [錯誤訊息優化](#錯誤訊息優化)
3. [長按刪除視覺提示](#長按刪除視覺提示)
4. [實作範例](#實作範例)

---

## 🎯 Snackbar 統一使用

### 為什麼使用 Snackbar 而不是 Toast？

**Snackbar 的優勢：**
- ✅ 更明顯：出現在畫面底部，不會被忽略
- ✅ 可操作：可以添加操作按鈕（如「復原」）
- ✅ 可控制時長：Short（2-3秒）或 Long（4-5秒）
- ✅ Material Design 標準：符合現代 UI 設計規範
- ✅ 不會被頁面切換影響：可以延遲導航確保用戶看到訊息

**Toast 的問題：**
- ❌ 容易被忽略（出現在畫面中央，可能被遮擋）
- ❌ 無法控制時長（只有 SHORT 和 LONG）
- ❌ 頁面切換時會立即消失
- ❌ 不符合 Material Design 3 規範

### 實作方式

#### 1. 在 Route 層設置 SnackbarHostState

```kotlin
// TransactionRoute.kt
@Composable
fun TransactionRoute(...) {
    // 創建 Snackbar 狀態管理器
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // 將 snackbarHostState 傳給 Screen
    TransactionScreen(
        snackbarHostState = snackbarHostState,
        ...
    )
}
```

#### 2. 在 Screen 層添加 SnackbarHost

```kotlin
// TransactionScreen.kt
@Composable
fun TransactionScreen(
    snackbarHostState: SnackbarHostState,
    ...
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        ...
    ) { padding ->
        // UI 內容...
    }
}
```

#### 3. 顯示成功訊息

```kotlin
// TransactionRoute.kt
onSubmitClick = { onSuccess ->
    val onSubmitSuccess: () -> Unit = {
        scope.launch {
            snackbarHostState.showSnackbar(
                message = "交易新增成功！",
                duration = SnackbarDuration.Short
            )
            // 延遲 500ms 確保用戶看到訊息後再導航
            delay(500)
            onSuccess()
        }
    }
    transactionViewModel.onSubmitClick(onSubmitSuccess)
}
```

#### 4. 監聽錯誤訊息（自動顯示）

```kotlin
// TransactionRoute.kt
// 監聽 ViewModel 的錯誤狀態
LaunchedEffect(transactionViewModel.uiState.error) {
    val error: String? = transactionViewModel.uiState.error
    if (error != null) {
        scope.launch {
            snackbarHostState.showSnackbar(
                message = error,
                duration = SnackbarDuration.Long  // 錯誤訊息顯示較長時間
            )
            // 顯示後清除錯誤狀態
            transactionViewModel.clearError()
        }
    }
}
```

### 關鍵要點

1. **成功訊息**：直接調用 `showSnackbar()`，延遲後再導航
2. **錯誤訊息**：通過 `LaunchedEffect` 監聽 ViewModel 狀態，自動顯示
3. **導航延遲**：顯示 Snackbar 後延遲 500ms 再切換頁面，確保用戶看到訊息

---

## 📝 錯誤訊息優化

### 優化原則

**❌ 不好的錯誤訊息：**
```kotlin
error = "發生錯誤: ${e.message}"  // 技術性錯誤，用戶看不懂
error = "操作失敗，請重試"        // 太籠統，沒有解決建議
```

**✅ 好的錯誤訊息：**
```kotlin
error = "無法新增交易，請檢查網絡連接後重試"  // 明確說明問題和解決方法
error = "無法載入帳戶資料，請檢查網絡連接後重試"  // 具體說明失敗的操作
error = "操作失敗，請檢查網絡連接後重試"  // 提供解決建議
```

### 錯誤訊息分類

#### 1. 網絡錯誤
```kotlin
"無法連接到伺服器，請檢查網絡連接後重試"
"無法載入資料，請檢查網絡連接後重試"
"操作失敗，請檢查網絡連接後重試"
```

#### 2. 數據錯誤
```kotlin
"找不到該交易，可能已被刪除"
"無法載入交易列表，請檢查網絡連接後重試"
```

#### 3. 操作錯誤
```kotlin
"無法新增交易，請檢查網絡連接後重試"
"無法更新交易，請檢查網絡連接後重試"
"無法刪除交易，請檢查網絡連接後重試"
```

### 實作範例

```kotlin
// TransactionViewModel.kt
catch (e: Exception) {
    updateUiState { currentState ->
        currentState.copy(
            isSaving = false,
            error = "操作失敗，請檢查網絡連接後重試"  // ✅ 用戶友好的錯誤訊息
        )
    }
}
```

---

## 👆 長按刪除視覺提示

### 功能說明

長按交易卡片時，提供多種視覺和觸覺反饋，讓用戶清楚知道操作已觸發。

### 視覺效果

1. **震動反饋**：觸發設備震動
2. **縮放動畫**：卡片縮小到 95%
3. **邊框變化**：從黑色 2dp 變為紅色 3dp
4. **背景變化**：從米色變為淺紅色
5. **陰影提升**：從 0dp 提升到 8dp
6. **狀態持續**：視覺效果持續 1 秒後恢復

### 實作方式

#### 1. 添加必要的 Import

```kotlin
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.scale
```

#### 2. 狀態管理

```kotlin
@Composable
fun TransactionCard(...) {
    // 震動反饋
    val hapticFeedback = LocalHapticFeedback.current
    
    // 長按狀態管理
    var isLongPressed by remember { mutableStateOf(false) }
    
    // 長按時的縮放動畫
    val scale by animateFloatAsState(
        targetValue = if (isLongPressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "cardScale"
    )
    
    // 處理長按事件
    val scope = rememberCoroutineScope()
    val handleLongClick: () -> Unit = {
        isLongPressed = true
        // 觸發震動反饋
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
        onLongClick()
        // 延遲重置狀態，讓用戶看到視覺反饋
        scope.launch {
            delay(1000) // 1 秒後恢復視覺效果
            isLongPressed = false
        }
    }
}
```

#### 3. 應用視覺效果

```kotlin
Card(
    modifier = Modifier
        .fillMaxWidth()
        .scale(scale) // 長按時縮放效果
        .combinedClickable(
            onClick = {
                isLongPressed = false
                onClick()
            },
            onLongClick = handleLongClick
        )
        .border(
            width = if (isLongPressed) 3.dp else 2.dp, // 長按時邊框變粗
            color = if (isLongPressed) Color(0xFFE53935) else Color.Black, // 長按時邊框變紅色
            shape = RoundedCornerShape(8.dp)
        ),
    colors = CardDefaults.cardColors(
        containerColor = if (isLongPressed) 
            Color(0xFFFFEBEE).copy(alpha = 0.95f) // 長按時背景變淺紅色
        else 
            Color(0xFFEFDCB2).copy(alpha = 0.9f)
    ),
    elevation = CardDefaults.cardElevation(
        defaultElevation = if (isLongPressed) 8.dp else 0.dp // 長按時提升陰影
    )
) {
    // 卡片內容...
}
```

### 視覺效果對比

```
正常狀態：
┌─────────────────────────┐
│ 黑色邊框 (2dp)          │
│ 米色背景                │
│ 無陰影                  │
│ Scale: 1.0              │
└─────────────────────────┘

長按時：
┌─────────────────────────┐ ← 縮小 5%
│ 紅色邊框 (3dp) ⚠️       │
│ 淺紅色背景              │
│ 陰影提升 (8dp)          │
│ Scale: 0.95             │
│ + 震動反饋              │
└─────────────────────────┘
```

---

## 📚 實作範例

### 完整範例：TransactionRoute 中的 Snackbar 使用

```kotlin
@Composable
fun TransactionRoute(...) {
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // 監聽錯誤訊息並顯示 Snackbar
    LaunchedEffect(transactionViewModel.uiState.error) {
        val error: String? = transactionViewModel.uiState.error
        if (error != null) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = error,
                    duration = SnackbarDuration.Long
                )
                transactionViewModel.clearError()
            }
        }
    }
    
    TransactionScreen(
        snackbarHostState = snackbarHostState,
        onSubmitClick = { onSuccess ->
            val onSubmitSuccess: () -> Unit = {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = "交易新增成功！",
                        duration = SnackbarDuration.Short
                    )
                    delay(500) // 延遲確保用戶看到訊息
                    onSuccess()
                }
            }
            transactionViewModel.onSubmitClick(onSubmitSuccess)
        },
        ...
    )
}
```

### 完整範例：TransactionCard 中的長按視覺提示

```kotlin
@Composable
fun TransactionCard(
    transaction: Transaction,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {}
) {
    val hapticFeedback = LocalHapticFeedback.current
    var isLongPressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    val scale by animateFloatAsState(
        targetValue = if (isLongPressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 150)
    )
    
    val handleLongClick: () -> Unit = {
        isLongPressed = true
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
        onLongClick()
        scope.launch {
            delay(1000)
            isLongPressed = false
        }
    }
    
    Card(
        modifier = Modifier
            .scale(scale)
            .combinedClickable(
                onClick = { isLongPressed = false; onClick() },
                onLongClick = handleLongClick
            )
            .border(
                width = if (isLongPressed) 3.dp else 2.dp,
                color = if (isLongPressed) Color(0xFFE53935) else Color.Black
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isLongPressed) 
                Color(0xFFFFEBEE).copy(alpha = 0.95f)
            else 
                Color(0xFFEFDCB2).copy(alpha = 0.9f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isLongPressed) 8.dp else 0.dp
        )
    ) {
        // 卡片內容...
    }
}
```

---

## 🎯 最佳實踐

### 1. Snackbar 使用原則

- ✅ **成功訊息**：使用 `SnackbarDuration.Short`（2-3秒）
- ✅ **錯誤訊息**：使用 `SnackbarDuration.Long`（4-5秒）
- ✅ **導航前延遲**：顯示 Snackbar 後延遲 500ms 再導航
- ✅ **自動監聽**：錯誤訊息通過 `LaunchedEffect` 自動顯示

### 2. 錯誤訊息原則

- ✅ **用戶友好**：避免技術性錯誤訊息
- ✅ **明確說明**：說明失敗的操作和原因
- ✅ **提供建議**：告訴用戶如何解決問題
- ✅ **統一格式**：「無法 [操作]，請檢查網絡連接後重試」

### 3. 長按視覺提示原則

- ✅ **多重反饋**：震動 + 視覺 + 動畫
- ✅ **明顯變化**：顏色、大小、陰影都要有明顯變化
- ✅ **持續時間**：視覺效果持續 1 秒，讓用戶清楚看到
- ✅ **狀態重置**：確保狀態正確重置，避免卡在長按狀態

---

## 📝 更新日誌

### 2025-01-XX
- ✅ 統一使用 Snackbar 取代 Toast
- ✅ 優化所有錯誤訊息文字
- ✅ 實作長按刪除視覺提示（震動、高亮、動畫）
- ✅ 修正 Snackbar 顯示後立即切換頁面的問題

---

**最後更新**：2025-01-XX  
**版本**：1.0

