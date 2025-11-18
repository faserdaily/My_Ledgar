package com.example.my_money.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
val Typography: Typography = Typography(  // Typography：Material 3 字型樣式設定
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,  // 使用內建的 SansSerif 字型
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    // 若需要覆寫更多字型樣式，可參考以下範例：
    // titleLarge = TextStyle(
    //     fontFamily = FontFamily.Default,
    //     fontWeight = FontWeight.Normal,
    //     fontSize = 22.sp,
    //     lineHeight = 28.sp,
    //     letterSpacing = 0.sp
    // ),
    // labelSmall = TextStyle(
    //     fontFamily = FontFamily.Default,
    //     fontWeight = FontWeight.Medium,
    //     fontSize = 11.sp,
    //     lineHeight = 16.sp,
    //     letterSpacing = 0.5.sp
    // )
)