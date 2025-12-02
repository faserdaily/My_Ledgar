#!/usr/bin/env python3
# -*- coding: utf-8 -*-

"""
My_Money 專案簡報自動生成腳本

功能: 自動生成 10 頁的 PowerPoint 簡報
要求: pip install python-pptx pillow

使用方式:
    python generate_presentation.py

輸出: My_Money_Presentation.pptx
"""

from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.dml.color import RGBColor
from datetime import datetime

# ============================================================================
# 色彩定義 (禪風設計)
# ============================================================================
COLOR_BEIGE = RGBColor(239, 220, 178)        # 米色背景
COLOR_ZEN_GREEN = RGBColor(139, 157, 131)   # 禪風綠
COLOR_DARK_GRAY = RGBColor(111, 107, 97)    # 深灰文字
COLOR_DEEP_BEIGE = RGBColor(212, 165, 116)  # 深米色按鈕
COLOR_WHITE = RGBColor(255, 255, 255)       # 白色
COLOR_LIGHT_GRAY = RGBColor(240, 240, 240)  # 淺灰

# ============================================================================
# 工具函數
# ============================================================================

def set_background_color(slide, color):
    """設置幻燈片背景顏色"""
    background = slide.background
    fill = background.fill
    fill.solid()
    fill.fore_color.rgb = color

def add_title_slide(prs, title, subtitle=""):
    """添加標題幻燈片"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])  # 空白佈局
    set_background_color(slide, COLOR_BEIGE)
    
    # 添加標題
    title_box = slide.shapes.add_textbox(Inches(0.5), Inches(2.5), Inches(9), Inches(1.5))
    title_frame = title_box.text_frame
    title_frame.word_wrap = True
    p = title_frame.paragraphs[0]
    p.text = title
    p.font.size = Pt(54)
    p.font.bold = True
    p.font.color.rgb = COLOR_ZEN_GREEN
    p.alignment = PP_ALIGN.CENTER
    
    # 添加副標題
    if subtitle:
        subtitle_box = slide.shapes.add_textbox(Inches(0.5), Inches(4.2), Inches(9), Inches(2))
        subtitle_frame = subtitle_box.text_frame
        subtitle_frame.word_wrap = True
        p = subtitle_frame.paragraphs[0]
        p.text = subtitle
        p.font.size = Pt(24)
        p.font.color.rgb = COLOR_DARK_GRAY
        p.alignment = PP_ALIGN.CENTER
    
    # 添加日期
    date_box = slide.shapes.add_textbox(Inches(0.5), Inches(6.5), Inches(9), Inches(0.5))
    date_frame = date_box.text_frame
    p = date_frame.paragraphs[0]
    p.text = f"2025年12月"
    p.font.size = Pt(14)
    p.font.color.rgb = COLOR_DARK_GRAY
    p.alignment = PP_ALIGN.CENTER
    
    return slide

def add_content_slide(prs, title, content_list):
    """添加內容幻燈片"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])  # 空白佈局
    set_background_color(slide, COLOR_WHITE)
    
    # 添加標題背景
    title_bg = slide.shapes.add_shape(1, Inches(0), Inches(0), Inches(10), Inches(0.8))
    title_bg.fill.solid()
    title_bg.fill.fore_color.rgb = COLOR_BEIGE
    title_bg.line.color.rgb = COLOR_ZEN_GREEN
    title_bg.line.width = Pt(2)
    
    # 添加標題
    title_box = slide.shapes.add_textbox(Inches(0.5), Inches(0.15), Inches(9), Inches(0.5))
    title_frame = title_box.text_frame
    p = title_frame.paragraphs[0]
    p.text = title
    p.font.size = Pt(32)
    p.font.bold = True
    p.font.color.rgb = COLOR_ZEN_GREEN
    
    # 添加內容
    content_box = slide.shapes.add_textbox(Inches(0.8), Inches(1.2), Inches(8.4), Inches(5.5))
    text_frame = content_box.text_frame
    text_frame.word_wrap = True
    
    for i, item in enumerate(content_list):
        if i > 0:
            text_frame.add_paragraph()
        p = text_frame.paragraphs[i]
        p.text = item
        p.font.size = Pt(16)
        p.font.color.rgb = COLOR_DARK_GRAY
        p.space_before = Pt(6)
        p.space_after = Pt(6)
        p.level = 0
    
    return slide

def add_two_column_slide(prs, title, left_title, left_items, right_title, right_items):
    """添加兩列內容幻燈片"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_background_color(slide, COLOR_WHITE)
    
    # 添加標題背景
    title_bg = slide.shapes.add_shape(1, Inches(0), Inches(0), Inches(10), Inches(0.8))
    title_bg.fill.solid()
    title_bg.fill.fore_color.rgb = COLOR_BEIGE
    title_bg.line.color.rgb = COLOR_ZEN_GREEN
    title_bg.line.width = Pt(2)
    
    # 添加標題
    title_box = slide.shapes.add_textbox(Inches(0.5), Inches(0.15), Inches(9), Inches(0.5))
    title_frame = title_box.text_frame
    p = title_frame.paragraphs[0]
    p.text = title
    p.font.size = Pt(32)
    p.font.bold = True
    p.font.color.rgb = COLOR_ZEN_GREEN
    
    # 左列
    left_box = slide.shapes.add_textbox(Inches(0.5), Inches(1.2), Inches(4.5), Inches(5.5))
    left_frame = left_box.text_frame
    left_frame.word_wrap = True
    
    # 左列標題
    p = left_frame.paragraphs[0]
    p.text = left_title
    p.font.size = Pt(18)
    p.font.bold = True
    p.font.color.rgb = COLOR_ZEN_GREEN
    
    # 左列內容
    for i, item in enumerate(left_items):
        left_frame.add_paragraph()
        p = left_frame.paragraphs[i + 1]
        p.text = "• " + item
        p.font.size = Pt(14)
        p.font.color.rgb = COLOR_DARK_GRAY
        p.space_before = Pt(4)
    
    # 右列
    right_box = slide.shapes.add_textbox(Inches(5.2), Inches(1.2), Inches(4.3), Inches(5.5))
    right_frame = right_box.text_frame
    right_frame.word_wrap = True
    
    # 右列標題
    p = right_frame.paragraphs[0]
    p.text = right_title
    p.font.size = Pt(18)
    p.font.bold = True
    p.font.color.rgb = COLOR_ZEN_GREEN
    
    # 右列內容
    for i, item in enumerate(right_items):
        right_frame.add_paragraph()
        p = right_frame.paragraphs[i + 1]
        p.text = "• " + item
        p.font.size = Pt(14)
        p.font.color.rgb = COLOR_DARK_GRAY
        p.space_before = Pt(4)
    
    return slide

# ============================================================================
# 生成簡報
# ============================================================================

def create_presentation():
    """創建 PowerPoint 簡報"""
    
    prs = Presentation()
    prs.slide_width = Inches(10)
    prs.slide_height = Inches(7.5)
    
    print("🎬 開始生成 PowerPoint 簡報...")
    
    # ========================================================================
    # 第 1 頁：標題頁
    # ========================================================================
    print("📄 第 1 頁：標題頁")
    add_title_slide(
        prs,
        "My_Money",
        "智能記帳應用\n基於 Kotlin + Jetpack Compose + Firebase"
    )
    
    # ========================================================================
    # 第 2 頁：項目概述
    # ========================================================================
    print("📄 第 2 頁：項目概述")
    add_two_column_slide(
        prs,
        "項目概述 & 核心價值",
        "項目信息",
        [
            "名稱: My_Money",
            "類型: 個人記帳應用",
            "平台: Android (Jetpack Compose)",
            "用戶: 支持多用戶隔離",
            "狀態: ✅ 生產級別"
        ],
        "核心價值",
        [
            "💰 智能記帳",
            "👥 多用戶隔離",
            "📊 數據統計",
            "🎨 禪風設計"
        ]
    )
    
    # ========================================================================
    # 第 3 頁：技術架構
    # ========================================================================
    print("📄 第 3 頁：技術架構")
    add_content_slide(
        prs,
        "MVVM 架構設計",
        [
            "📊 數據層 (Data Layer)",
            "   • 7 個數據模型 (User, Transaction, Account, Category...)",
            "   • 9 個數據倉庫 (Repository)",
            "   • 全局會話管理 (UserSession)",
            "",
            "🎯 業務邏輯層 (ViewModel Layer)",
            "   • LoginViewModel, HomeViewModel, AccountViewModel...",
            "   • 狀態管理 (UiState)",
            "",
            "🎨 表現層 (UI Layer)",
            "   • 6 個完整模塊 (Login, Home, Account, Transaction...)",
            "   • 禪風設計系統",
            "",
            "🧭 導航層 (Navigation Layer)",
            "   • 類型安全的路由定義",
            "   • 支持帶參數的路由"
        ]
    )
    
    # ========================================================================
    # 第 4 頁：多用戶隔離
    # ========================================================================
    print("📄 第 4 頁：多用戶隔離")
    add_content_slide(
        prs,
        "多用戶隔離系統",
        [
            "🔐 全局會話管理 (UserSession)",
            "   • currentUserId: 當前登入用戶 ID",
            "   • currentUserAccount: 當前登入用戶帳號",
            "",
            "✅ 實現方式",
            "   • 登入時設置 UserSession",
            "   • 進入首頁時獲取 userId",
            "   • 加載交易時按 userId 過濾",
            "   • 新增交易時自動關聯 userId",
            "",
            "✅ 驗證結果",
            "   • 帳號 A 只看到自己的交易",
            "   • 帳號 B 只看到自己的交易",
            "   • 登出時清除會話信息",
            "   • 完全隔離不同用戶的數據"
        ]
    )
    
    # ========================================================================
    # 第 5 頁：交易管理
    # ========================================================================
    print("📄 第 5 頁：交易管理")
    add_two_column_slide(
        prs,
        "完整的交易管理系統",
        "交易類型 & 狀態",
        [
            "交易類型:",
            "  • 💰 收入 (Income)",
            "  • 💸 支出 (Expense)",
            "",
            "交易狀態:",
            "  • ⏳ 待處理 (Pending)",
            "  • ✅ 已結清 (Cleared)",
            "  • ⚠️  逾期 (Overdue)",
            "  • ❌ 已取消 (Cancelled)"
        ],
        "付款方式 & 功能",
        [
            "付款方式:",
            "  • 💵 現金",
            "  • 💳 信用卡",
            "  • 📱 電子支付",
            "  • 🏦 銀行轉帳",
            "",
            "支持功能:",
            "  • 新增/編輯/刪除",
            "  • 按分類查詢",
            "  • 按帳戶查詢"
        ]
    )
    
    # ========================================================================
    # 第 6 頁：帳戶管理
    # ========================================================================
    print("📄 第 6 頁：帳戶管理")
    add_two_column_slide(
        prs,
        "靈活的帳戶管理系統",
        "帳戶類型",
        [
            "💵 現金 (Cash)",
            "🏦 銀行帳戶 (Bank)",
            "💳 信用卡 (CreditCard)",
            "   • 支持信用額度",
            "   • 支持帳單週期",
            "📱 電子支付 (EWallet)",
            "⚙️  其他 (Other)"
        ],
        "帳戶功能",
        [
            "✅ 創建帳戶",
            "✅ 編輯帳戶",
            "✅ 刪除帳戶",
            "✅ 更新餘額",
            "✅ 帳單週期管理",
            "✅ 名稱唯一性檢查",
            "✅ 自動關聯 userId"
        ]
    )
    
    # ========================================================================
    # 第 7 頁：禪風設計
    # ========================================================================
    print("📄 第 7 頁：禪風設計")
    add_content_slide(
        prs,
        "統一的禪風設計語言",
        [
            "🎨 色彩系統",
            "   • 米色背景: #EFEDCB2 (TopAppBar, 卡片)",
            "   • 禪風綠: #8B9D83 (框線, 圖標)",
            "   • 深灰文字: #6F6B61 (標題, 文字)",
            "   • 深米色按鈕: #D4A574 (主要操作)",
            "",
            "🎨 設計元素",
            "   • 背景圖: zen_art (禪風藝術)",
            "   • 圓角: 12dp (柔和視覺)",
            "   • 框線: 4dp 禪風綠 (層次感)",
            "   • 陰影: 4dp elevation (深度感)",
            "",
            "✅ 應用於所有頁面",
            "   • LoginScreen, HomeScreen, AccountScreen, TransactionScreen"
        ]
    )
    
    # ========================================================================
    # 第 8 頁：技術亮點
    # ========================================================================
    print("📄 第 8 頁：技術亮點")
    add_content_slide(
        prs,
        "5 個關鍵技術設計",
        [
            "1️⃣  HomeRoute 自動刷新機制",
            "   • LaunchedEffect 在每次進入首頁時刷新交易",
            "   • 新增交易後立即顯示",
            "",
            "2️⃣  ViewModel 工廠模式",
            "   • 自定義 Factory 傳遞 userId",
            "   • 自動關聯當前用戶",
            "",
            "3️⃣  交易刪除時的餘額撤銷",
            "   • 刪除交易時同時更新帳戶餘額",
            "   • 確保數據一致性",
            "",
            "4️⃣  ViewModel 命名規範",
            "   • loginViewModel, homeViewModel, accountViewModel...",
            "   • 提升代碼可讀性",
            "",
            "5️⃣  UiState 設計決策",
            "   • 複雜模塊 (Account, Transaction) 使用 UiState",
            "   • 簡單模塊 (Home) 直接在 ViewModel 中管理"
        ]
    )
    
    # ========================================================================
    # 第 9 頁：項目統計
    # ========================================================================
    print("📄 第 9 頁：項目統計")
    add_two_column_slide(
        prs,
        "項目規模與成果",
        "代碼統計",
        [
            "📊 總文件數: 35+ 個",
            "📊 總代碼行數: 3000+ 行",
            "📊 註解行數: 500+ 行",
            "📊 業務邏輯: 2000+ 行",
            "📊 UI 代碼: 1000+ 行",
            "",
            "📁 層級分佈:",
            "   • 數據層: 14 個文件",
            "   • 表現層: 16+ 個文件",
            "   • 導航層: 2 個文件",
            "   • 工具層: 2 個文件"
        ],
        "功能完成度",
        [
            "✅ 多用戶隔離",
            "✅ 交易管理系統",
            "✅ 帳戶管理系統",
            "✅ 分類管理系統",
            "✅ 用戶認證系統",
            "✅ 禪風 UI 設計",
            "✅ MVVM 架構",
            "✅ 狀態管理",
            "✅ 導航系統",
            "✅ 代碼註解",
            "✅ 生產級別質量"
        ]
    )
    
    # ========================================================================
    # 第 10 頁：未來展望
    # ========================================================================
    print("📄 第 10 頁：未來展望")
    add_content_slide(
        prs,
        "未來展望 & 下一步計劃",
        [
            "🚀 短期改進 (1-2 週)",
            "   • Register UiState 完善",
            "   • 單元測試編寫",
            "   • 代碼優化",
            "",
            "📈 中期改進 (1-2 月)",
            "   • 預算管理 UI 實現",
            "   • 提醒功能 UI 實現",
            "   • 圖表統計功能",
            "",
            "🎯 長期改進 (2-3 月)",
            "   • Google Sign-In 完整實現",
            "   • 數據備份功能",
            "   • 多語言支持",
            "",
            "✨ 結論",
            "   • 專案已達生產級別質量",
            "   • 架構完整、功能完善",
            "   • 易於擴展和維護"
        ]
    )
    
    # 保存簡報
    output_path = "My_Money_Presentation.pptx"
    prs.save(output_path)
    print(f"\n✅ 簡報已生成: {output_path}")
    print(f"📊 總頁數: {len(prs.slides)}")
    
    return output_path

# ============================================================================
# 主程序
# ============================================================================

if __name__ == "__main__":
    try:
        create_presentation()
        print("\n🎉 PowerPoint 簡報生成成功！")
        print("📂 請在當前目錄查找 My_Money_Presentation.pptx 文件")
    except ImportError:
        print("❌ 錯誤: 缺少必要的庫")
        print("請先安裝: pip install python-pptx pillow")
    except Exception as e:
        print(f"❌ 錯誤: {e}")
