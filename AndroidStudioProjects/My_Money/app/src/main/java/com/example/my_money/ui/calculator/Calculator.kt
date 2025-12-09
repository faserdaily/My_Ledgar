package com.example.my_money.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 樣式常數
private val CalculatorBackgroundColor = Color(0xFFECDABF)
private val BoxBorderWidth = 4.dp
private val BoxBorderColor = Color.Gray
private val BoxCornerRadius = 24.dp
private val BoxBackgroundColor = Color.White
private val BoxPadding = 16.dp
private val BoxHorizontalPadding = 16.dp
private val ButtonAreaPadding = 8.dp

val buttonList = listOf(
    "C", "(", ")", "/",
    "7", "8", "9", "*",
    "4", "5", "6", "+",
    "1", "2", "3", "-",
    "AC", "0", ".", "="
)

// ============================================================================
// Calculator
// ============================================================================
// 計算機 UI 組件
// 設計原理：
// 1. 使用 Scaffold 提供頂部導航欄和 Snackbar 支援
// 2. 分離顯示區域（表達式和結果）與按鈕區域
// 3. 使用 LazyVerticalGrid 實現按鈕網格佈局
// 4. 支援禪風配色方案，提升視覺體驗
// ============================================================================
// 主要 Composable：
//  - `Calculator()` - 計算機主組件，包含 Scaffold 和導航欄
//  - `CalculatorLayout()` - 計算機布局組件（可重用）
//  - `CalculatorDisplayBox()` - 顯示框組件（表達式和結果）
//  - `CalculatorButtonsArea()` - 按鈕區域組件
//  - `CalculatorButton()` - 單個按鈕組件
// ============================================================================
//TopAppBar	  實驗性	   Material Design 3 的新 API，仍在演進中
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Calculator(
    modifier: Modifier = Modifier,
    calculatorViewModel: CalculatorViewModel,           // CalculatorViewModel 實例，包含 uiState
    snackbarHostState: SnackbarHostState,               // Snackbar 狀態管理
    onNavigateBack: (() -> Unit)? = null,
    backgroundColor: Color = CalculatorBackgroundColor
) {
    val calculatorUiState = calculatorViewModel.uiState

    Scaffold(
        topBar = {
            if (onNavigateBack != null) {
                TopAppBar(
                    title = { Text("計算機") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "返回"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = CalculatorBackgroundColor
                    )
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = backgroundColor
    ) { paddingValues ->
        CalculatorLayout(
            modifier = modifier.padding(paddingValues),
            backgroundColor = backgroundColor,
            equationText = calculatorUiState.equation,
            resultText = calculatorUiState.result,
            onButtonClick = { calculatorViewModel.onButtonClick(it) }
        )
    }
}

/**
 * 計算機布局組件（可重用）
 */
@Composable
internal fun CalculatorLayout(
    modifier: Modifier = Modifier,
    backgroundColor: Color = CalculatorBackgroundColor,
    equationText: String,
    resultText: String,
    onButtonClick: (String) -> Unit,
    showEquationBorder: Boolean = false,
    equationFontSize: Int = 30,
    resultFontSize: Int = 60,
    resultMaxLines: Int = 1
) {
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor),
            horizontalAlignment = Alignment.End,
        ) {
            Spacer(modifier = Modifier.height(50.dp))

            // 過程區（表達式顯示區）
            CalculatorDisplayBox(
                text = equationText,
                fontSize = equationFontSize,
                maxLines = 3,
                showBorder = showEquationBorder
            )

            Spacer(modifier = Modifier.height(16.dp))
            Spacer(modifier = Modifier.weight(1f))

            // 結果區
            CalculatorDisplayBox(
                text = resultText,
                fontSize = resultFontSize,
                maxLines = resultMaxLines,
                showBorder = true,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 按鈕區
            CalculatorButtonsArea(
                onButtonClick = onButtonClick
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * 計算機顯示框組件（可重用）
 */
@Composable
private fun CalculatorDisplayBox(
    text: String,
    fontSize: Int,
    maxLines: Int,
    modifier: Modifier = Modifier,
    showBorder: Boolean = true,
    fontWeight: FontWeight? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = BoxHorizontalPadding)
            .then(
                if (showBorder) {
                    Modifier
                        .background(
                            color = BoxBackgroundColor,
                            shape = RoundedCornerShape(BoxCornerRadius)
                        )
                        .border(
                            width = BoxBorderWidth,
                            color = BoxBorderColor,
                            shape = RoundedCornerShape(BoxCornerRadius)
                        )
                } else {
                    Modifier
                }
            )
            .padding(BoxPadding)
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontSize = fontSize.sp,
                textAlign = TextAlign.End,
                fontWeight = fontWeight
            ),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * 計算機按鈕區域組件（可重用）
 */
@Composable
private fun CalculatorButtonsArea(
    onButtonClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = BoxHorizontalPadding)
            .background(
                color = BoxBackgroundColor,
                shape = RoundedCornerShape(BoxCornerRadius)
            )
            .border(
                width = BoxBorderWidth,
                color = BoxBorderColor,
                shape = RoundedCornerShape(BoxCornerRadius)
            )
            .padding(ButtonAreaPadding)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
        ) {
            items(buttonList) {
                CalculatorButton(btn = it, onClick = { onButtonClick(it) })
            }
        }
    }
}

@Composable
fun CalculatorButton(btn: String, onClick: () -> Unit) {
    Box(modifier = Modifier.padding(6.dp)) {
        FloatingActionButton(
            onClick = onClick,
            modifier = Modifier.size(72.dp),
            shape = RoundedCornerShape(24.dp),
            contentColor = Color(0xFFE6ECC1),
            containerColor = getColorZen(btn)
        ) {
            Text(text = btn, fontSize = 36.sp, fontWeight = FontWeight.Bold)
        }
    }
}

fun getColorZen(btn: String): Color {
    return when (btn) {
        "C", "AC" -> Color(0xFF948B76) // 柔和灰褐，重設等功能
        "(", ")" -> Color(0xFF7C9C94) // 輕卡其，特殊符號
        "/", "*", "+", "-" -> Color(0xFF725F35) // 主色 深藍灰，運算子
        "=" -> Color(0xCE211C1C) // 主深色，等號特別凸顯
        else -> Color(0xFFB18F5B) // 主要背景米色
    }
}

/**
 * Preview 專用的計算機組件
 */
@Composable
private fun CalculatorPreviewContent(
    modifier: Modifier = Modifier
) {
    var equationText by remember { mutableStateOf("123+456") }
    var resultText by remember { mutableStateOf("579") }

    CalculatorLayout(
        modifier = modifier,
        backgroundColor = CalculatorBackgroundColor,
        equationText = equationText,
        resultText = resultText,
        onButtonClick = { },
        showEquationBorder = false,
        equationFontSize = 30,
        resultFontSize = 60,
        resultMaxLines = 1
    )
}

@Preview(showBackground = true, name = "計算機 UI Preview")
@Composable
fun CalculatorPreview() {
    CalculatorPreviewContent()
}
