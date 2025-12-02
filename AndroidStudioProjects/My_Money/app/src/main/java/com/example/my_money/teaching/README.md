# 📚 My Money 專案教學文檔索引

歡迎來到 My Money 專案的教學文檔資料夾！這裡包含了所有關於專案架構、開發流程和核心概念的詳細說明。

---

## 📖 文檔清單

### 🎯 入門必讀（新手必看）

1. **[03_LEARNING_GUIDE.md](./03_LEARNING_GUIDE.md)** - 📚 My Money 專案學習指南
   - 用「餐廳」比喻 MVVM 架構
   - 完整的流程追蹤（從使用者輸入到畫面更新）
   - 每個檔案的作用說明
   - 常見困惑解答

2. **[06_MVVM_ARCHITECTURE_EVOLUTION.md](./06_MVVM_ARCHITECTURE_EVOLUTION.md)** - MVVM 架構進化指南
   - 簡化版 vs 中級版 vs 高級版
   - 為什麼選擇中級架構
   - 複雜度對比

### 🔍 深入理解（進階）

3. **[02_FLOW_TRACKING_GUIDE.md](./02_FLOW_TRACKING_GUIDE.md)** - 🔍 登入流程追蹤指南
   - 完整的登入流程追蹤
   - 每個架構層級的 Logger 標記
   - 如何在 Logcat 中查看日誌

4. **[09_VIEWMODEL_TUTORIAL_PART1.md](./09_VIEWMODEL_TUTORIAL_PART1.md)** - ViewModel 運作原理詳細教學 - 第一部分
   - 什麼是 ViewModel
   - 為什麼需要 ViewModel
   - 四個文件的職責

5. **[10_VIEWMODEL_TUTORIAL_PART2.md](./10_VIEWMODEL_TUTORIAL_PART2.md)** - ViewModel 運作原理詳細教學 - 第二部分
   - 實際例子：用戶登入
   - 狀態管理的秘密
   - 常見問題解答

### 🛠️ 實務開發（開發指南）

6. **[12_APP_DEVELOPMENT_PROCESS.md](./12_APP_DEVELOPMENT_PROCESS.md)** - 🎯 App 開發流程指南 - 以 My Money 專案為例
   - 整體開發流程（需求分析 → 架構設計 → 開發實施 → 測試驗證）
   - 時間預估和最佳實踐
   - 三個實際案例（登入、交易、首頁）
   - 開發效率對比

7. **[11_DEVELOPMENT_WORKFLOW.md](./11_DEVELOPMENT_WORKFLOW.md)** - 功能開發流程指南
   - 實務開發流程（框架優先策略）
   - 核心原則
   - 第 1 階段：搭建框架
   - 第 2 階段：完善細節

8. **[05_LOGIN_SCREEN_DEVELOPMENT.md](./05_LOGIN_SCREEN_DEVELOPMENT.md)** - LoginScreen 開發流程與設計說明
   - 開發順序流程
   - 設計架構
   - 關鍵決策

### 📱 功能實作（參考資料）

9. **[01_FIRESTORE_SETUP.md](./01_FIRESTORE_SETUP.md)** - Firestore 整合完成 ✅
   - 已完成的設定
   - 使用範例
   - 資料結構

10. **[04_HOME_SCREEN_PROGRESS.md](./04_HOME_SCREEN_PROGRESS.md)** - HomeScreen 交易列表功能進度
   - 已完成的功能
   - 測試方式

11. **[08_GOOGLE_SIGNIN_GUIDE.md](./08_GOOGLE_SIGNIN_GUIDE.md)** - Google Sign-In 實作教學
    - 整體架構
    - 數據流程
    - 實作步驟

### 🔧 代碼規範

12. **[07_VIEWMODEL_NAMING_REFACTOR.md](./07_VIEWMODEL_NAMING_REFACTOR.md)** - ViewModel 命名規則
    - 命名規則
    - 優點

### 📚 架構和數據設計

13. **[13_NAVIGATION.md](./13_NAVIGATION.md)** - Navigation 架構說明文件
    - 整體架構設計
    - 核心組件說明
    - 導航模式和流程
    - 設計原則

14. **[14_VIEWMODEL_NAMING_REFACTOR.md](./14_VIEWMODEL_NAMING_REFACTOR.md)** - ViewModel 命名重構
    - 命名規則統一
    - 修改統計

15. **[15_DATA_MODELS.md](./15_DATA_MODELS.md)** - 數據模型設計指南
    - 所有 Model 類的詳細說明
    - 屬性和用途
    - 數據結構設計

16. **[16_Transaction_rule.md](./16_Transaction_rule.md)** - 💰 交易功能完整邏輯說明
    - 交易數據模型結構
    - 新增/編輯/刪除交易流程
    - 表單驗證邏輯
    - 帳戶與付款方式關聯
    - 分類與交易類型關聯
    - 狀態管理機制
    - 數據持久化
    - UI 交互流程

17. **[17_UX_IMPROVEMENTS.md](./17_UX_IMPROVEMENTS.md)** - 🎨 UX 改進指南
    - Snackbar 統一使用（取代 Toast）
    - 錯誤訊息優化原則
    - 長按刪除視覺提示（震動、高亮、動畫）
    - 實作範例和最佳實踐

---

## 🎓 推薦學習順序

### 快速上手（1-2 小時）
1. 📚 [03_LEARNING_GUIDE.md](./03_LEARNING_GUIDE.md) - 理解 MVVM 基本概念
2. 🏗️ [06_MVVM_ARCHITECTURE_EVOLUTION.md](./06_MVVM_ARCHITECTURE_EVOLUTION.md) - 理解架構選擇

### 深入理解（2-3 小時）
3. 🔍 [02_FLOW_TRACKING_GUIDE.md](./02_FLOW_TRACKING_GUIDE.md) - 追蹤完整流程
4. 📖 [09_VIEWMODEL_TUTORIAL_PART1.md](./09_VIEWMODEL_TUTORIAL_PART1.md) - ViewModel 第一部分
5. 📖 [10_VIEWMODEL_TUTORIAL_PART2.md](./10_VIEWMODEL_TUTORIAL_PART2.md) - ViewModel 第二部分

### 開發實踐（2-3 小時）
6. 🎯 [12_APP_DEVELOPMENT_PROCESS.md](./12_APP_DEVELOPMENT_PROCESS.md) - App 開發流程（推薦！以實際案例為例）
7. 🛠️ [11_DEVELOPMENT_WORKFLOW.md](./11_DEVELOPMENT_WORKFLOW.md) - 功能開發流程
8. 📱 [05_LOGIN_SCREEN_DEVELOPMENT.md](./05_LOGIN_SCREEN_DEVELOPMENT.md) - 登入功能開發

### 參考資料（按需查閱）
- [01_FIRESTORE_SETUP.md](./01_FIRESTORE_SETUP.md) - Firestore 整合
- [04_HOME_SCREEN_PROGRESS.md](./04_HOME_SCREEN_PROGRESS.md) - 首頁功能
- [08_GOOGLE_SIGNIN_GUIDE.md](./08_GOOGLE_SIGNIN_GUIDE.md) - Google 登入
- [07_VIEWMODEL_NAMING_REFACTOR.md](./07_VIEWMODEL_NAMING_REFACTOR.md) - 命名規則

---

## 🎯 按主題查找

### MVVM 架構
- [03_LEARNING_GUIDE.md](./03_LEARNING_GUIDE.md) - 基本概念
- [06_MVVM_ARCHITECTURE_EVOLUTION.md](./06_MVVM_ARCHITECTURE_EVOLUTION.md) - 架構進化
- [09_VIEWMODEL_TUTORIAL_PART1.md](./09_VIEWMODEL_TUTORIAL_PART1.md) - ViewModel 原理

### 數據流和狀態管理
- [02_FLOW_TRACKING_GUIDE.md](./02_FLOW_TRACKING_GUIDE.md) - 流程追蹤
- [10_VIEWMODEL_TUTORIAL_PART2.md](./10_VIEWMODEL_TUTORIAL_PART2.md) - 狀態管理

### 開發流程
- [12_APP_DEVELOPMENT_PROCESS.md](./12_APP_DEVELOPMENT_PROCESS.md) - App 開發流程（整體流程）
- [11_DEVELOPMENT_WORKFLOW.md](./11_DEVELOPMENT_WORKFLOW.md) - 功能開發流程（框架優先策略）
- [05_LOGIN_SCREEN_DEVELOPMENT.md](./05_LOGIN_SCREEN_DEVELOPMENT.md) - 登入開發

### 功能實作
- [01_FIRESTORE_SETUP.md](./01_FIRESTORE_SETUP.md) - Firestore
- [04_HOME_SCREEN_PROGRESS.md](./04_HOME_SCREEN_PROGRESS.md) - 首頁
- [08_GOOGLE_SIGNIN_GUIDE.md](./08_GOOGLE_SIGNIN_GUIDE.md) - Google 登入
- [16_Transaction_rule.md](./16_Transaction_rule.md) - 💰 交易功能完整邏輯
- [17_UX_IMPROVEMENTS.md](./17_UX_IMPROVEMENTS.md) - 🎨 UX 改進指南

### 代碼規範
- [07_VIEWMODEL_NAMING_REFACTOR.md](./07_VIEWMODEL_NAMING_REFACTOR.md) - 命名規則

---

## 💡 快速參考

### 常見問題

**Q: 我是新手，應該從哪裡開始？**
A: 從 [03_LEARNING_GUIDE.md](./03_LEARNING_GUIDE.md) 開始，用「餐廳」比喻理解 MVVM。

**Q: 我想理解登入流程是如何工作的？**
A: 閱讀 [02_FLOW_TRACKING_GUIDE.md](./02_FLOW_TRACKING_GUIDE.md) 和 [09_VIEWMODEL_TUTORIAL_PART1.md](./09_VIEWMODEL_TUTORIAL_PART1.md)。

**Q: 我想開發新功能，應該怎麼做？**
A: 先看 [12_APP_DEVELOPMENT_PROCESS.md](./12_APP_DEVELOPMENT_PROCESS.md) 了解整體流程，再按照 [11_DEVELOPMENT_WORKFLOW.md](./11_DEVELOPMENT_WORKFLOW.md) 的框架優先策略進行。

**Q: 我想理解狀態管理？**
A: 閱讀 [10_VIEWMODEL_TUTORIAL_PART2.md](./10_VIEWMODEL_TUTORIAL_PART2.md)。

**Q: 我想整合 Firestore？**
A: 參考 [01_FIRESTORE_SETUP.md](./01_FIRESTORE_SETUP.md)。

**Q: 我想實作 Google 登入？**
A: 參考 [08_GOOGLE_SIGNIN_GUIDE.md](./08_GOOGLE_SIGNIN_GUIDE.md)。

---

## 📊 文檔統計

| 類別 | 文檔數 | 說明 |
|------|--------|------|
| 入門必讀 | 2 | MVVM 基本概念、架構進化 |
| 深入理解 | 3 | 流程追蹤、ViewModel 教學 |
| 實務開發 | 3 | **App 開發流程、功能開發、登入開發** |
| 功能實作 | 4 | Firestore、首頁、Google 登入、UX 改進 |
| 代碼規範 | 1 | ViewModel 命名規則 |
| 架構和數據設計 | 3 | Navigation、ViewModel 命名重構、數據模型 |
| 功能邏輯說明 | 1 | 交易功能完整邏輯 |
| **總計** | **17** | **完整的教學文檔體系** |

---

## 🔗 相關資源

### 官方文檔
- [Jetpack Compose 官方文檔](https://developer.android.com/jetpack/compose)
- [ViewModel 官方文檔](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [Firestore 官方文檔](https://firebase.google.com/docs/firestore)
- [Kotlin Coroutines 文檔](https://kotlinlang.org/docs/coroutines-overview.html)

### 專案文件
- `app/src/main/java/com/example/my_money/ui/login/LoginScreen.kt`
- `app/src/main/java/com/example/my_money/ui/login/LoginViewModel.kt`
- `app/src/main/java/com/example/my_money/ui/login/LoginUiState.kt`
- `app/src/main/java/com/example/my_money/data/repositories/UserRepository.kt`

---

## 📝 更新日誌

### 2025-01-XX（最新）
- ✅ 添加 **17_UX_IMPROVEMENTS.md** - UX 改進指南
- ✅ 統一使用 Snackbar 取代 Toast
- ✅ 優化所有錯誤訊息文字
- ✅ 實作長按刪除視覺提示（震動、高亮、動畫）
- ✅ 更新相關教學檔中的 Toast 說明改為 Snackbar
- ✅ 更新 README.md 索引和文檔統計

### 2025-01-XX
- ✅ 添加 **16_Transaction_rule.md** - 交易功能完整邏輯說明
- ✅ 包含交易數據模型、業務流程、驗證規則、狀態管理等完整說明
- ✅ 更新 README.md 索引和文檔統計

### 2025-11-27
- ✅ 完成 **teaching 資料夾 MD 檔案審核** - 確保所有代碼示例與實際專案一致
- ✅ 修正 **09_VIEWMODEL_TUTORIAL_PART1.md** - 更新 LoginRoute 和 LoginScreen 參數名稱
- ✅ 修正 **10_VIEWMODEL_TUTORIAL_PART2.md** - 更新 HomeRoute 完整代碼示例
- ✅ 修正 **03_LEARNING_GUIDE.md** - 更新所有代碼示例中的變數名稱
- ✅ 添加 **TEACHING_DOCS_AUDIT_REPORT.md** - 審核報告和修正詳情
- ✅ 所有 MD 檔案現已與實際代碼完全同步 ✨

### 2025-11-27
- ✅ 添加 **12_APP_DEVELOPMENT_PROCESS.md** - 以 My Money 專案為例的完整開發流程指南
- ✅ 包含 4 個階段（需求分析、架構設計、開發實施、測試驗證）
- ✅ 包含 3 個實際案例（登入、交易、首頁）
- ✅ 更新 README.md 索引和推薦學習順序

### 2024-11-13
- ✅ 建立完整的教學文檔資料夾
- ✅ 建立 11 個詳細的 MD 檔案
- ✅ 建立索引和快速參考

---

## 💬 反饋和改進

如果你有任何建議或發現文檔中有錯誤，歡迎提出！

---

**最後更新**：2025-01-XX  
**版本**：1.4  
**文檔總數**：17 個
