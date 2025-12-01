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

## ✅ 已完成的設定

### 1. Firebase 依賴
- ✅ Firebase BOM 已添加
- ✅ Firestore KTX 已添加
- ✅ Firebase Auth KTX 已添加
- ✅ Google Services 插件已配置

### 2. google-services.json
- ✅ 已下載並放在 `app/` 目錄
- ✅ 專案已同步

### 3. Firestore 資料庫
- ✅ 已建立 Firestore 資料庫
- ✅ 已設定安全規則（開發階段）

### 4. 集合結構
- ✅ `users` - 使用者帳號
- ✅ `transactions` - 交易記錄
- ✅ `accounts` - 帳戶管理
- ✅ `categories` - 交易分類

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

---

**最後更新**：2025-11-27
