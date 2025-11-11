# Firestore 整合完成 ✅

專案已成功整合 Firestore！以下是已完成的工作和後續步驟。

## ✅ 已完成的設定

1. **依賴配置**
   - 已添加 Firebase BOM 和 Firestore KTX
   - 已添加 Google Services 插件
   - 已添加 Kotlin Coroutines 支援

2. **程式碼結構**
   - `FirestoreRepository.kt` - 通用的 Firestore CRUD 操作
   - `TransactionModel.kt` - 記帳交易資料模型
   - `TransactionRepository.kt` - 記帳專用的 Repository

## 📋 後續步驟

### 1. 下載 google-services.json

1. 前往 [Firebase Console](https://console.firebase.google.com/)
2. 選擇你的專案
3. 點擊專案設定（⚙️ 齒輪圖示）
4. 在「您的應用程式」區塊，選擇或新增 Android 應用程式
5. 輸入套件名稱：`com.example.my_money`
6. 下載 `google-services.json`
7. **將檔案放到 `app/` 目錄**（與 `app/build.gradle.kts` 同一層）

### 2. 同步專案

在 Android Studio 中：
- 點擊 "Sync Now" 或 "Sync Project with Gradle Files"
- 等待依賴下載完成

### 3. 設定 Firestore 資料庫規則（可選）

在 Firebase Console 中設定 Firestore 安全規則。開發階段可以使用：

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.time < timestamp.date(2025, 12, 31);
    }
  }
}
```

⚠️ **注意**：上述規則僅供開發測試，生產環境請設定適當的權限規則。

## 💡 使用範例

### 在 ViewModel 或 Composable 中使用

```kotlin
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope

// 建立 Repository 實例
val transactionRepo = TransactionRepository()

// 新增一筆支出
viewModelScope.launch {
    val transaction = Transaction(
        amount = 100.0,
        type = TransactionType.EXPENSE,
        category = "餐飲",
        notes = "午餐"
    )
    val id = transactionRepo.addTransaction(transaction)
    if (id != null) {
        println("交易已新增，ID: $id")
    }
}

// 讀取所有交易
viewModelScope.launch {
    val transactions = transactionRepo.getAllTransactions()
    transactions.forEach { transaction ->
        println("${transaction.category}: ${transaction.amount}")
    }
}
```

### 在 Compose 中使用

```kotlin
@Composable
fun TransactionScreen() {
    val transactionRepo = remember { TransactionRepository() }
    var transactions by remember { mutableStateOf<List<Transaction>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        transactions = transactionRepo.getAllTransactions()
    }
    
    // 顯示交易列表...
}
```

## 📚 資料結構

### Transaction 模型

```kotlin
data class Transaction(
    val id: String? = null,           // 文件 ID（自動產生）
    val amount: Double,                // 金額
    val type: TransactionType,         // INCOME 或 EXPENSE
    val category: String,              // 類別（如：餐飲、交通）
    val date: Any,                     // 日期（使用 serverTimestamp）
    val notes: String? = null          // 備註
)
```

### Firestore 集合結構

- **集合名稱**：`transactions`
- **文件結構**：
  ```json
  {
    "amount": 100.0,
    "type": "EXPENSE",
    "category": "餐飲",
    "date": "2024-01-15T10:30:00Z",
    "notes": "午餐"
  }
  ```

## 🔧 疑難排解

### 問題：找不到 google-services.json
- 確認檔案放在 `app/` 目錄
- 確認檔案名稱正確（包含連字號）
- 重新同步專案

### 問題：Firestore 連線失敗
- 檢查網路連線
- 確認 Firebase 專案設定正確
- 檢查 Firestore 安全規則

### 問題：編譯錯誤
- 確認已同步 Gradle
- 檢查 `build.gradle.kts` 中的依賴是否正確
- 清理並重建專案（Build > Clean Project）

## 📖 更多資源

- [Firestore 官方文件](https://firebase.google.com/docs/firestore)
- [Firebase Android 設定指南](https://firebase.google.com/docs/android/setup)
- [Kotlin Coroutines 文件](https://kotlinlang.org/docs/coroutines-overview.html)

