#!/usr/bin/env python3
# -*- coding: utf-8 -*-

"""
My_Money 專案禪風風格簡報生成腳本

功能: 生成禪風設計風格的專案介紹和技術棧簡報
要求: pip install python-pptx pillow

使用方式:
    python generate_zen_presentation.py

輸出: My_Money_Zen_Presentation.pptx
"""

from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE

# ============================================================================
# 禪風色彩定義（基於專案配色）
# ============================================================================
COLOR_ZEN_GREEN = RGBColor(139, 157, 131)      # #8B9D83 禪綠
COLOR_ZEN_BROWN = RGBColor(168, 153, 104)     # #A89968 禪棕
COLOR_ZEN_GRAY = RGBColor(158, 139, 126)       # #9E8B7E 禪灰
COLOR_BEIGE = RGBColor(239, 220, 178)          # #EFDCB2 米色背景
COLOR_DARK_GRAY = RGBColor(111, 107, 97)       # #6F6B61 深灰文字
COLOR_WHITE = RGBColor(255, 255, 255)         # 白色
COLOR_LIGHT_BEIGE = RGBColor(250, 245, 235)    # 淺米色

# ============================================================================
# 工具函數
# ============================================================================

def set_background_gradient(slide, color1, color2):
    """設置漸變背景（禪風風格）"""
    try:
        background = slide.background
        fill = background.fill
        fill.gradient()
        fill.gradient_angle = 90.0
        fill.gradient_stops[0].color.rgb = color1
        fill.gradient_stops[1].color.rgb = color2
    except:
        # 如果漸變失敗，使用純色
        background = slide.background
        fill = background.fill
        fill.solid()
        fill.fore_color.rgb = color1

def add_zen_title_slide(prs, title, subtitle=""):
    """添加禪風標題頁"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])  # 空白佈局
    
    # 設置漸變背景（米色到淺米色）
    set_background_gradient(slide, COLOR_BEIGE, COLOR_LIGHT_BEIGE)
    
    # 添加裝飾性圓形（禪風元素）
    circle1 = slide.shapes.add_shape(MSO_SHAPE.OVAL, Inches(1), Inches(1), Inches(1.5), Inches(1.5))
    circle1.fill.solid()
    circle1.fill.fore_color.rgb = COLOR_ZEN_GREEN
    circle1.line.fill.background()
    circle1.transparency = 0.7
    
    circle2 = slide.shapes.add_shape(MSO_SHAPE.OVAL, Inches(8), Inches(5), Inches(1), Inches(1))
    circle2.fill.solid()
    circle2.fill.fore_color.rgb = COLOR_ZEN_BROWN
    circle2.line.fill.background()
    circle2.transparency = 0.6
    
    # 添加主標題
    title_box = slide.shapes.add_textbox(Inches(0.5), Inches(2.5), Inches(9), Inches(1.5))
    title_frame = title_box.text_frame
    title_frame.word_wrap = True
    p = title_frame.paragraphs[0]
    p.text = title
    p.font.name = "微軟雅黑"
    p.font.size = Pt(56)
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
        p.font.name = "微軟雅黑"
        p.font.size = Pt(22)
        p.font.color.rgb = COLOR_DARK_GRAY
        p.alignment = PP_ALIGN.CENTER
    
    # 添加日期（右下角）
    date_box = slide.shapes.add_textbox(Inches(7.5), Inches(6.8), Inches(2), Inches(0.5))
    date_frame = date_box.text_frame
    p = date_frame.paragraphs[0]
    p.text = "2025年12月"
    p.font.name = "微軟雅黑"
    p.font.size = Pt(12)
    p.font.color.rgb = COLOR_ZEN_GRAY
    p.alignment = PP_ALIGN.RIGHT
    
    return slide

def add_zen_content_slide(prs, title, content_list):
    """添加禪風內容頁"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    
    # 設置背景
    set_background_gradient(slide, COLOR_WHITE, COLOR_LIGHT_BEIGE)
    
    # 添加左側裝飾線條
    line = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), Inches(0.3), Inches(7.5))
    line.fill.solid()
    line.fill.fore_color.rgb = COLOR_ZEN_GREEN
    line.line.fill.background()
    
    # 添加標題背景（頂部橫條）
    title_bg = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0.3), Inches(0), Inches(9.7), Inches(1))
    title_bg.fill.solid()
    title_bg.fill.fore_color.rgb = COLOR_ZEN_GREEN
    title_bg.line.fill.background()
    title_bg.transparency = 0.15
    
    # 添加標題
    title_box = slide.shapes.add_textbox(Inches(0.8), Inches(0.2), Inches(8.4), Inches(0.6))
    title_frame = title_box.text_frame
    p = title_frame.paragraphs[0]
    p.text = title
    p.font.name = "微軟雅黑"
    p.font.size = Pt(36)
    p.font.bold = True
    p.font.color.rgb = COLOR_ZEN_GREEN
    
    # 添加內容
    content_box = slide.shapes.add_textbox(Inches(0.8), Inches(1.4), Inches(8.4), Inches(5.8))
    text_frame = content_box.text_frame
    text_frame.word_wrap = True
    
    for i, item in enumerate(content_list):
        if i > 0:
            text_frame.add_paragraph()
        p = text_frame.paragraphs[i]
        p.text = item
        p.font.name = "微軟雅黑"
        p.font.size = Pt(18)
        p.font.color.rgb = COLOR_DARK_GRAY
        p.space_before = Pt(8)
        p.space_after = Pt(4)
        p.level = 0
    
    return slide

def add_zen_two_column_slide(prs, title, left_title, left_items, right_title, right_items):
    """添加禪風兩列頁"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    
    # 設置背景
    set_background_gradient(slide, COLOR_WHITE, COLOR_LIGHT_BEIGE)
    
    # 添加左側裝飾線條
    line = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), Inches(0.3), Inches(7.5))
    line.fill.solid()
    line.fill.fore_color.rgb = COLOR_ZEN_GREEN
    line.line.fill.background()
    
    # 添加標題背景
    title_bg = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0.3), Inches(0), Inches(9.7), Inches(1))
    title_bg.fill.solid()
    title_bg.fill.fore_color.rgb = COLOR_ZEN_GREEN
    title_bg.line.fill.background()
    title_bg.transparency = 0.15
    
    # 添加標題
    title_box = slide.shapes.add_textbox(Inches(0.8), Inches(0.2), Inches(8.4), Inches(0.6))
    title_frame = title_box.text_frame
    p = title_frame.paragraphs[0]
    p.text = title
    p.font.name = "微軟雅黑"
    p.font.size = Pt(36)
    p.font.bold = True
    p.font.color.rgb = COLOR_ZEN_GREEN
    
    # 左列
    left_box = slide.shapes.add_textbox(Inches(0.8), Inches(1.4), Inches(4.2), Inches(5.8))
    left_frame = left_box.text_frame
    left_frame.word_wrap = True
    
    # 左列標題
    p = left_frame.paragraphs[0]
    p.text = left_title
    p.font.name = "微軟雅黑"
    p.font.size = Pt(22)
    p.font.bold = True
    p.font.color.rgb = COLOR_ZEN_BROWN
    p.space_after = Pt(8)
    
    # 左列內容
    for i, item in enumerate(left_items):
        left_frame.add_paragraph()
        p = left_frame.paragraphs[i + 1]
        p.text = "• " + item
        p.font.name = "微軟雅黑"
        p.font.size = Pt(16)
        p.font.color.rgb = COLOR_DARK_GRAY
        p.space_before = Pt(6)
        p.space_after = Pt(4)
    
    # 右列
    right_box = slide.shapes.add_textbox(Inches(5.3), Inches(1.4), Inches(4.2), Inches(5.8))
    right_frame = right_box.text_frame
    right_frame.word_wrap = True
    
    # 右列標題
    p = right_frame.paragraphs[0]
    p.text = right_title
    p.font.name = "微軟雅黑"
    p.font.size = Pt(22)
    p.font.bold = True
    p.font.color.rgb = COLOR_ZEN_BROWN
    p.space_after = Pt(8)
    
    # 右列內容
    for i, item in enumerate(right_items):
        right_frame.add_paragraph()
        p = right_frame.paragraphs[i + 1]
        p.text = "• " + item
        p.font.name = "微軟雅黑"
        p.font.size = Pt(16)
        p.font.color.rgb = COLOR_DARK_GRAY
        p.space_before = Pt(6)
        p.space_after = Pt(4)
    
    return slide

# ============================================================================
# 生成簡報
# ============================================================================

def create_zen_presentation():
    """創建禪風風格 PowerPoint 簡報"""
    
    prs = Presentation()
    prs.slide_width = Inches(10)
    prs.slide_height = Inches(7.5)
    
    print("🎬 開始生成禪風風格 PowerPoint 簡報...")
    
    # ========================================================================
    # 第 1 頁：標題頁
    # ========================================================================
    print("📄 第 1 頁：標題頁")
    add_zen_title_slide(
        prs,
        "My_Money",
        "智能記帳應用\n基於 Kotlin + Jetpack Compose + Firebase"
    )
    
    # ========================================================================
    # 第 2 頁：專案概述
    # ========================================================================
    print("📄 第 2 頁：專案概述")
    add_zen_content_slide(
        prs,
        "專案概述",
        [
            "💰 My_Money 是一個現代化的個人記帳應用",
            "",
            "✨ 核心特色",
            "   • 基於 Android 平台開發",
            "   • 採用 Jetpack Compose 構建 UI",
            "   • 使用 Firebase 作為後端服務",
            "   • 支持多用戶隔離機制",
            "",
            "🎯 設計理念",
            "   • 禪風設計語言，簡約優雅",
            "   • 用戶體驗優先",
            "   • 數據安全可靠"
        ]
    )
    
    # ========================================================================
    # 第 3 頁：技術棧 - 核心技術
    # ========================================================================
    print("📄 第 3 頁：核心技術")
    add_zen_two_column_slide(
        prs,
        "技術棧 - 核心技術",
        "開發語言與平台",
        [
            "Kotlin 2.0.21",
            "   • 主要開發語言",
            "   • 現代化語法特性",
            "",
            "Android SDK",
            "   • compileSdk: 36",
            "   • minSdk: 28",
            "   • targetSdk: 36",
            "",
            "Java 11 兼容"
        ],
        "UI 框架",
        [
            "Jetpack Compose",
            "   • BOM 2024.09.00",
            "   • 聲明式 UI",
            "",
            "Material Design 3",
            "   • 現代化組件庫",
            "   • Material Icons Extended",
            "",
            "Activity Compose 1.11.0"
        ]
    )
    
    # ========================================================================
    # 第 4 頁：技術棧 - 架構與後端
    # ========================================================================
    print("📄 第 4 頁：架構與後端")
    add_zen_two_column_slide(
        prs,
        "技術棧 - 架構與後端",
        "架構組件",
        [
            "MVVM 架構模式",
            "   • Screen ↔ Route ↔ ViewModel",
            "   • Repository Pattern",
            "",
            "Lifecycle Runtime 2.9.4",
            "   • 生命週期管理",
            "",
            "Navigation Compose 2.8.2",
            "   • 類型安全導航"
        ],
        "後端服務",
        [
            "Firebase BOM 33.7.0",
            "   • Firestore (雲端數據庫)",
            "   • Firebase Auth (用戶認證)",
            "",
            "Google Play Services",
            "   • Auth 21.0.0",
            "   • Google Sign-In 支持"
        ]
    )
    
    # ========================================================================
    # 第 5 頁：技術棧 - 異步與工具
    # ========================================================================
    print("📄 第 5 頁：異步與工具")
    add_zen_two_column_slide(
        prs,
        "技術棧 - 異步與工具",
        "異步處理",
        [
            "Kotlin Coroutines 1.9.0",
            "   • kotlinx-coroutines-android",
            "   • kotlinx-coroutines-play-services",
            "",
            "viewModelScope",
            "   • 自動取消協程",
            "   • 生命週期感知"
        ],
        "工具與計算",
        [
            "Mozilla Rhino 1.7R4",
            "   • JavaScript 引擎",
            "   • 計算機表達式計算",
            "",
            "Compose Runtime LiveData",
            "   • 狀態管理",
            "   • 響應式 UI"
        ]
    )
    
    # ========================================================================
    # 第 6 頁：MVVM 架構詳解
    # ========================================================================
    print("📄 第 6 頁：MVVM 架構")
    add_zen_content_slide(
        prs,
        "MVVM 多層架構設計",
        [
            "📊 表現層 (Presentation Layer)",
            "   • Screen: 純 UI 組件，不包含業務邏輯",
            "   • Route: 橋接層，處理 Android API 和導航",
            "   • ViewModel: 狀態管理 + 業務邏輯",
            "   • UiState: 狀態數據類，集中管理 UI 狀態",
            "",
            "📦 數據層 (Data Layer)",
            "   • Repository: 數據訪問抽象，封裝 CRUD 操作",
            "   • Model: 數據模型，定義數據結構",
            "   • UserSession: 全局會話管理（單例模式）",
            "",
            "☁️ 外部服務層",
            "   • Firebase Firestore: 雲端數據庫",
            "   • Firebase Auth: 用戶認證",
            "   • Google Sign-In: 第三方登入"
        ]
    )
    
    # ========================================================================
    # 第 7 頁：專案特色
    # ========================================================================
    print("📄 第 7 頁：專案特色")
    add_zen_content_slide(
        prs,
        "專案核心特色",
        [
            "🔐 多用戶隔離系統",
            "   • UserSession 全局會話管理",
            "   • 基於 userId 的數據過濾",
            "   • 完整的用戶數據隔離機制",
            "",
            "💰 完整的交易管理",
            "   • 支持收入/支出兩種類型",
            "   • 多種交易狀態（待處理、已結清、逾期、已取消）",
            "   • 多種付款方式（現金、信用卡、電子支付等）",
            "",
            "🏦 靈活的帳戶管理",
            "   • 支持多種帳戶類型（現金、銀行、信用卡等）",
            "   • 自動計算帳戶餘額",
            "   • 信用卡帳單週期管理",
            "",
            "🎨 禪風設計系統",
            "   • 統一的色彩系統（禪綠、禪棕、米色）",
            "   • 簡約優雅的 UI 設計",
            "   • 良好的用戶體驗"
        ]
    )
    
    # ========================================================================
    # 第 8 頁：專案規模
    # ========================================================================
    print("📄 第 8 頁：專案規模")
    add_zen_two_column_slide(
        prs,
        "專案規模與成果",
        "代碼統計",
        [
            "總文件數: 35+ 個",
            "總代碼行數: 3000+ 行",
            "註解行數: 500+ 行",
            "",
            "層級分佈:",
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
            "✅ 生產級別質量"
        ]
    )
    
    # 保存簡報
    output_path = "My_Money_Zen_Presentation.pptx"
    prs.save(output_path)
    print(f"\n✅ 禪風簡報已生成: {output_path}")
    print(f"📊 總頁數: {len(prs.slides)}")
    
    return output_path

# ============================================================================
# 主程序
# ============================================================================

if __name__ == "__main__":
    try:
        create_zen_presentation()
        print("\n🎉 禪風風格 PowerPoint 簡報生成成功！")
        print("📂 請在當前目錄查找 My_Money_Zen_Presentation.pptx 文件")
    except ImportError:
        print("❌ 錯誤: 缺少必要的庫")
        print("請先安裝: pip install python-pptx pillow")
    except Exception as e:
        print(f"❌ 錯誤: {e}")
        import traceback
        traceback.print_exc()

