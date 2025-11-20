package com.example.my_money.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import androidx.compose.ui.graphics.Color

private val DarkColorScheme: ColorScheme = darkColorScheme(  // ColorScheme：深色主題配色方案
    primary = ZenPrimaryDark,
    secondary = ZenSecondaryDark,
    tertiary = ZenTertiaryDark
)

private val LightColorScheme: ColorScheme = lightColorScheme(  // ColorScheme：淺色主題配色方案（禪風）
    primary = ZenPrimary,
    secondary = ZenSecondary,
    tertiary = ZenTertiary,
    background = Color(0xFFFAF8F3),  // 禪風背景 - 米色
    surface = Color(0xFFF5F3ED),  // 禪風表面 - 淡米色
    onPrimary = Color(0xFFFFFFFF),  // 白色文字
    onSecondary = Color(0xFFFFFFFF),  // 白色文字
    onTertiary = Color(0xFFFFFFFF),  // 白色文字
    onBackground = Color(0xFF3E3E3E),  // 深灰色文字
    onSurface = Color(0xFF3E3E3E)  // 深灰色文字
)

@Composable
fun My_MoneyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    // 無論 dark 或 light 模式，都使用 light 色彩設定
    val colorScheme: ColorScheme = when {  // ColorScheme：統一使用淺色主題配色方案
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context: Context = LocalContext.current  // Context：Android 上下文，用於動態顏色
            // 強制使用 light 動態顏色
            dynamicLightColorScheme(context)
        }

        else -> LightColorScheme  // 統一使用 LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}



