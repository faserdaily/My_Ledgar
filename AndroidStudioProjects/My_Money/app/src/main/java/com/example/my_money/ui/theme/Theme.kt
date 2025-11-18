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

private val DarkColorScheme: ColorScheme = darkColorScheme(  // ColorScheme：深色主題配色方案
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme: ColorScheme = lightColorScheme(  // ColorScheme：淺色主題配色方案
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    // 若需要客製更多顏色，可參考下列預設屬性：
    // background = Color(0xFFFFFBFE),
    // surface = Color(0xFFFFFBFE),
    // onPrimary = Color.White,
    // onSecondary = Color.White,
    // onTertiary = Color.White,
    // onBackground = Color(0xFF1C1B1F),
    // onSurface = Color(0xFF1C1B1F),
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