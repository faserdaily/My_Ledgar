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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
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


val buttonList = listOf(
    "C", "(", ")", "/",
    "7", "8", "9", "*",
    "4", "5", "6", "+",
    "1", "2", "3", "-",
    "AC", "0", ".", "="
)

@Composable
fun Calculator(modifier: Modifier = Modifier, viewModel: CalculatorViewModel) {

    val equationText = viewModel.equationText.observeAsState()
    val resultText = viewModel.resultText.observeAsState()


    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5EEE4)),
            horizontalAlignment = Alignment.End,
        ) {
            Spacer(modifier = Modifier.height(50.dp))

            // 過程區（表達式顯示區）- 添加框線和圓角
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
//                    .background(
//                        color = Color.White,
//                        shape = RoundedCornerShape(12.dp)
//                    )
//                    .border(
//                        width = 2.dp,
//                        color = Color.Gray,
//                        shape = RoundedCornerShape(12.dp)
//                    )
                    .padding(16.dp)
            ) {
                Text(
                    text = equationText.value ?: "",
                    style = TextStyle(
                        fontSize = 30.sp,
                        textAlign = TextAlign.End
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Spacer(modifier = Modifier.weight(1f))

            // 結果區 - 添加框線和圓角
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(
                        width = 4.dp,
                        color = Color.Gray,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(16.dp)
            ) {
                Text(
                    text = resultText.value ?: "",
                    style = TextStyle(
                        fontSize = 60.sp,
                        textAlign = TextAlign.End
                    ),
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 按鈕區 - 添加框線和圓角
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(
                        width = 4.dp,
                        color = Color.Gray,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(8.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                ) {
                    items(buttonList) {
                        CalculatorButton(btn = it, onClick = {
                            viewModel.onButtonClick(it)
                        })
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun CalculatorButton(btn: String, onClick: () -> Unit) {
    Box(modifier = Modifier.padding(6.dp)) {
        FloatingActionButton(
            onClick = onClick,
            modifier = Modifier.size(72.dp),
            shape = RoundedCornerShape(24.dp), // 添加 12dp 圓角
            contentColor = Color.White,
            containerColor = getColor(btn)
        ) {
            Text(text = btn, fontSize = 36.sp, fontWeight = FontWeight.Bold)
        }
    }
}


fun getColor(btn: String): Color {
    if (btn == "C" || btn == "AC")
        return Color(0xFFA4AEAF)
    if (btn == "(" || btn == ")")
        return Color.Gray
    if (btn == "/" || btn == "*" || btn == "+" || btn == "-")
        return Color(0xFF606F72)
    if (btn == "=")
        return Color(0xFF000000)
    return Color(0xFF00C8C9)
}

/**
 * Preview 專用的計算機組件
 * 使用 remember 來管理狀態，不需要 ViewModel
 */
@Composable
private fun CalculatorPreviewContent(
    modifier: Modifier = Modifier
) {
    var equationText by remember { mutableStateOf("123+456") }
    var resultText by remember { mutableStateOf("579") }

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5EEE4)),
            horizontalAlignment = Alignment.End,
        ) {
            Spacer(modifier = Modifier.height(50.dp))

            // 過程區（表達式顯示區）- 添加框線和圓角
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
//                    .background(
//                        color = Color.White,
//                        shape = RoundedCornerShape(12.dp)
//                    )
//                    .border(
//                        width = 2.dp,
//                        color = Color.Gray,
//                        shape = RoundedCornerShape(12.dp)
//                    )
                    .padding(16.dp)
            ) {
                Text(
                    text = equationText,
                    style = TextStyle(
                        fontSize = 30.sp,
                        textAlign = TextAlign.End
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Spacer(modifier = Modifier.weight(1f))

            // 結果區 - 添加框線和圓角
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(
                        width = 4.dp,
                        color = Color.Gray,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(16.dp)
            ) {
                Text(
                    text = resultText,
                    style = TextStyle(
                        fontSize = 60.sp,
                        textAlign = TextAlign.End
                    ),
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 按鈕區 - 添加框線和圓角
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(
                        width = 4.dp,
                        color = Color.Gray,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(8.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                ) {
                    items(buttonList) { btn ->
                        CalculatorButton(btn = btn, onClick = {
                            // Preview 中按鈕點擊不做任何事，只顯示 UI
                        })
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Preview(showBackground = true, name = "計算機 UI Preview")
@Composable
fun CalculatorPreview() {
    CalculatorPreviewContent()
}

