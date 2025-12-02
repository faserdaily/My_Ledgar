# 💰 My Money - 智能記帳應用

一個基於 **Kotlin + Jetpack Compose + Firebase** 開發的現代化記帳應用，採用 **MVVM 架構**，支持多用戶隔離，提供完整的交易、帳戶、分類管理功能。

---

## ✨ 主要功能

- 🔐 **用戶認證**：登入、註冊、密碼重設、Google 登入
- 💰 **交易管理**：新增、編輯、刪除交易記錄，支持多種交易類型和狀態
- 🏦 **帳戶管理**：現金、銀行、信用卡等多種帳戶類型，自動計算餘額
- 📊 **分類管理**：預設分類系統，支持支出/收入分類
- 🧮 **計算機功能**：內建計算機，方便快速計算金額
- 🎨 **禪風設計**：統一的 UI 設計風格，優雅的用戶體驗
- 👥 **多用戶支持**：完整的用戶隔離機制，確保數據安全

---

## 🏗️ 技術架構

### 架構模式
- **MVVM (Model-View-ViewModel)**：清晰的分層架構
- **Repository Pattern**：數據層抽象化
- **單一職責原則**：每個類別職責明確

### 技術棧

| 技術 | 版本 | 用途 |
|------|------|------|
| Kotlin | 1.9+ | 主要開發語言 |
| Jetpack Compose | 1.5+ | 現代化 UI 框架 |
| Material Design 3 | 1.1+ | UI 組件庫 |
| Firebase Firestore | 最新 | 雲端數據庫 |
| Firebase Auth | 最新 | 用戶認證 |
| Navigation Compose | 2.7+ | 導航管理 |
| Coroutines | 1.7+ | 異步編程 |
| ViewModel | 2.6+ | 狀態管理 |

### 專案結構

```
My_Money/
├── app/
│   └── src/
│       └── main/
│           └── java/com/example/my_money/
│               ├── data/                    # 數據層
│               │   ├── models/              # 數據模型
│               │   ├── repositories/        # 數據倉庫
│               │   └── UserSession.kt       # 會話管理
│               ├── ui/                      # 表現層
│               │   ├── login/               # 登入模塊
│               │   ├── home/                # 首頁模塊
│               │   ├── transaction/         # 交易模塊
│               │   ├── account/             # 帳戶模塊
│               │   ├── calculator/          # 計算機模塊
│               │   └── register/            # 註冊模塊
│               ├── navigation/              # 導航層
│               └── utils/                   # 工具層
└── teaching/                                # 📚 教學文檔
    └── README.md                            # 教學文檔索引
```

---

## 🚀 快速開始

### 環境要求

- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17 或更高版本
- Android SDK API 33 或更高版本
- Firebase 專案設定（需要 `google-services.json`）

### 安裝步驟

1. **克隆專案**
   ```bash
   git clone [repository-url]
   cd My_Money
   ```

2. **設定 Firebase**
   - 在 Firebase Console 建立專案
   - 下載 `google-services.json` 並放置到 `app/` 目錄
   - 啟用 Firestore Database 和 Authentication

3. **同步專案**
   - 開啟 Android Studio
   - 點擊 "Sync Project with Gradle Files"
   - 等待依賴下載完成

4. **執行應用**
   - 連接 Android 設備或啟動模擬器
   - 點擊 "Run" 按鈕

---

## 📚 教學文檔

專案包含完整的教學文檔系統，位於 `app/src/main/java/com/example/my_money/teaching/` 目錄。

### 推薦學習順序

1. **[03_LEARNING_GUIDE.md](app/src/main/java/com/example/my_money/teaching/03_LEARNING_GUIDE.md)** - MVVM 基本概念（新手必讀）
2. **[06_MVVM_ARCHITECTURE_EVOLUTION.md](app/src/main/java/com/example/my_money/teaching/06_MVVM_ARCHITECTURE_EVOLUTION.md)** - 架構設計說明
3. **[12_APP_DEVELOPMENT_PROCESS.md](app/src/main/java/com/example/my_money/teaching/12_APP_DEVELOPMENT_PROCESS.md)** - 完整開發流程
4. **[11_DEVELOPMENT_WORKFLOW.md](app/src/main/java/com/example/my_money/teaching/11_DEVELOPMENT_WORKFLOW.md)** - 功能開發指南

### 完整文檔索引

請參閱 [teaching/README.md](app/src/main/java/com/example/my_money/teaching/README.md) 查看所有 17 個教學文檔的完整索引。

---

## 🎨 UX 改進

專案持續優化用戶體驗，最新改進包括：

- ✅ **Snackbar 統一使用**：取代 Toast，提供更好的用戶反饋
- ✅ **錯誤訊息優化**：用戶友好的錯誤提示，提供明確的解決建議
- ✅ **長按視覺提示**：交易卡片長按刪除時提供震動、高亮、動畫反饋

詳細說明請參閱 [17_UX_IMPROVEMENTS.md](app/src/main/java/com/example/my_money/teaching/17_UX_IMPROVEMENTS.md)

---

## 📱 核心功能說明

### 交易管理

- 支持支出和收入兩種交易類型
- 完整的表單驗證（金額、分類、帳戶、付款方式）
- 自動關聯帳戶餘額和信用額度
- 長按刪除功能，帶視覺和觸覺反饋

詳細邏輯請參閱 [16_Transaction_rule.md](app/src/main/java/com/example/my_money/teaching/16_Transaction_rule.md)

### 帳戶管理

- 支持現金、銀行、信用卡等多種帳戶類型
- 自動計算帳戶餘額（僅計算帳戶創建後的交易）
- 支持帳戶編輯，創建時間不會被更新

### 用戶認證

- 電子郵件/密碼登入
- Google 登入整合
- 密碼重設功能
- 多用戶數據隔離

---

## 🔧 開發規範

### MVVM 架構原則

- **Screen**：純 UI 組件，不包含業務邏輯
- **Route**：橋接層，處理 ViewModel 取得、導航、Android API
- **ViewModel**：業務邏輯和狀態管理
- **Repository**：數據層操作，與 Firestore 交互

### 命名規範

- ViewModel：`[功能]ViewModel`（如 `TransactionViewModel`）
- UiState：`[功能]UiState`（如 `TransactionUiState`）
- Repository：`[實體]Repository`（如 `TransactionRepository`）

詳細規範請參閱 [07_VIEWMODEL_NAMING_REFACTOR.md](app/src/main/java/com/example/my_money/teaching/07_VIEWMODEL_NAMING_REFACTOR.md)

---

## 🐛 已知問題與限制

- 計算機功能：基本運算功能已實現，進階功能待開發
- 預算功能：數據模型已定義，UI 尚未實現
- 提醒功能：數據模型已定義，UI 尚未實現

---

## 📝 更新日誌

### 2025-01-XX（最新）
- ✅ 統一使用 Snackbar 取代 Toast
- ✅ 優化所有錯誤訊息文字
- ✅ 實作長按刪除視覺提示（震動、高亮、動畫）
- ✅ 新增 UX 改進教學文檔

### 2025-01-XX
- ✅ 新增交易功能完整邏輯文檔
- ✅ 帳戶餘額自動計算功能
- ✅ 修正帳戶編輯時創建時間被更新的問題

---

## 🤝 貢獻指南

歡迎提交 Issue 和 Pull Request！

### 提交規範

- 使用繁體中文撰寫提交訊息
- 遵循現有的代碼風格和架構模式
- 更新相關教學文檔（如有變動）

---

## 📄 授權

本專案僅供學習和教育用途。

---

## 📞 聯絡資訊

如有問題或建議，歡迎提出 Issue。

---

**最後更新**：2025-01-XX  
**版本**：1.0

