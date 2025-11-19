package com.example.my_money.ui.calculator

import androidx.compose.foundation.border
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.my_money.ui.theme.My_MoneyTheme
import kotlinx.coroutines.launch

/**
 * 計算機浮動按鈕組件
 * 可以在任何頁面使用，點擊後會彈出底部計算機界面
 * 
 * @param modifier 修飾符
 * @param viewModel 計算機 ViewModel（可選，如果不提供會自動創建）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorFloatingButton(
    modifier: Modifier = Modifier,
    viewModel: CalculatorViewModel = viewModel()
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showCalculator by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // 浮動按鈕
    FloatingActionButton(
        onClick = {
            showCalculator = true
        },
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "計算機",
            modifier = Modifier.size(24.dp)
        )
    }

    // 底部彈出式計算機
    if (showCalculator) {
        ModalBottomSheet(
            onDismissRequest = {
                showCalculator = false
            },
            sheetState = sheetState
        ) {
            CalculatorContent(
                viewModel = viewModel,
                onDismiss = {
                    scope.launch {
                        sheetState.hide()
                    }.invokeOnCompletion {
                        showCalculator = false
                    }
                }
            )
        }
    }
}

/**
 * 計算機內容（用於底部彈出式）
 */
@Composable
private fun CalculatorContent(
    viewModel: CalculatorViewModel,
    onDismiss: () -> Unit
) {
    val equationText by viewModel.equationText.observeAsState()
    val resultText by viewModel.resultText.observeAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // 過程區（表達式顯示區）- 添加框線和圓角
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 2.dp,
                    color = Color.Gray,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(16.dp)
        ) {
            Text(
                text = equationText ?: "",
                style = TextStyle(
                    fontSize = 24.sp,
                    textAlign = TextAlign.End
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 結果區 - 添加框線和圓角
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 2.dp,
                    color = Color.Gray,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(16.dp)
        ) {
            Text(
                text = resultText ?: "0",
                style = TextStyle(
                    fontSize = 48.sp,
                    textAlign = TextAlign.End,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 按鈕區 - 添加框線和圓角
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 2.dp,
                    color = Color.Gray,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(8.dp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.height(400.dp)
            ) {
                items(buttonList) { btn ->
                    CalculatorButton(btn = btn, onClick = {
                        viewModel.onButtonClick(btn)
                    })
                }
            }
        }
    }
}

/**
 * Preview 函數：預覽計算機浮動按鈕
 * 
 * 注意：Preview 中無法使用 viewModel()，所以這裡只顯示浮動按鈕本身
 * 實際使用時，組件會自動創建 ViewModel
 */
@Preview(showBackground = true)
@Composable
fun CalculatorFloatingButtonPreview() {
    My_MoneyTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "這是您的頁面內容\n點擊右下角按鈕打開計算機",
                modifier = Modifier.align(Alignment.Center)
            )
            
            // Preview 中只顯示浮動按鈕，不顯示底部彈出式計算機
            FloatingActionButton(
                onClick = { },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "計算機",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

