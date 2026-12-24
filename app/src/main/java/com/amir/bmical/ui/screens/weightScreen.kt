package com.amir.bmical.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.amir.bmical.R

@Composable
fun WeightScreen(navController: NavHostController? = null, age: Int = 20) {

    var weightValue by remember { mutableIntStateOf(70) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "وزن خود را انتخاب کنید",
                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2B2B2B),
            )

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = "$weightValue",
                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2B2B2B),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .background(Color(0xFFEFEFEF), shape = RoundedCornerShape(16.dp))
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "کیلوگرم (kg)",
                    fontFamily = FontFamily(Font(R.font.peyda_reg)),
                    fontSize = 14.sp,
                    color = Color(0xFF666666),
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            HorizontalRulerPicker(
                value = weightValue,
                onValueChange = { weightValue = it },
                range = 30..150,
                modifier = Modifier.fillMaxWidth(0.9f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 40.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        navController?.popBackStack()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFFC8D93),
                    ),
                    border = BorderStroke(2.dp, Color(0xFFFC8D93)),
                    shape = RoundedCornerShape(
                        topEnd = 15.dp,
                        topStart = 48.dp,
                        bottomEnd = 48.dp,
                        bottomStart = 15.dp,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                ) {
                    Text(
                        "قبلی",
                        fontFamily = FontFamily(Font(R.font.peyda_reg)),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Button(
                    onClick = {
                        navController?.navigate("heightScreen/$age/$weightValue")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFC8D93),
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(
                        topStart = 15.dp,
                        topEnd = 48.dp,
                        bottomStart = 48.dp,
                        bottomEnd = 15.dp,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                ) {
                    Text(
                        "بعدی",
                        fontFamily = FontFamily(Font(R.font.peyda_reg)),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
fun HorizontalRulerPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: IntRange = 30..150,
) {
    val density = LocalDensity.current
    val stepPx = with(density) { 16.dp.toPx() }

    var dragOffset by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(value) {
        dragOffset = 0f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .background(Color(0xFFF2F3F7), shape = RoundedCornerShape(24.dp))
            .pointerInput(value) {
                detectDragGestures(
                    onDragEnd = {
                        val unitsDragged = Math.round(-dragOffset / stepPx)
                        val newValue = (value + unitsDragged).coerceIn(range.first, range.last)
                        onValueChange(newValue)
                        dragOffset = 0f
                    },
                ) { change, dragAmount ->
                    change.consume()
                    dragOffset += dragAmount.x
                    val unitsDragged = Math.round(-dragOffset / stepPx)
                    val candidateValue = (value + unitsDragged).coerceIn(range.first, range.last)
                    if (candidateValue != value) {
                        onValueChange(candidateValue)
                        dragOffset += unitsDragged * stepPx
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerX = width / 2f
            val centerY = height * 0.45f

            val visibleRange = (width / stepPx).toInt() / 2 + 2
            val startVal = (value - visibleRange).coerceAtLeast(range.first)
            val endVal = (value + visibleRange).coerceAtMost(range.last)

            for (i in startVal..endVal) {
                val tickX = centerX + (i - value) * stepPx + dragOffset

                if (tickX in 0f..width) {
                    val isMajor = i % 10 == 0
                    val isMedium = i % 5 == 0

                    val tickHeight = when {
                        isMajor -> height * 0.42f
                        isMedium -> height * 0.28f
                        else -> height * 0.18f
                    }

                    val strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx()
                    val tickColor = if (i == value) Color(0xFFFC8D93) else Color(0xFFB0B0B0)

                    drawLine(
                        color = tickColor,
                        start = Offset(tickX, centerY - tickHeight / 2f),
                        end = Offset(tickX, centerY + tickHeight / 2f),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                }
            }

            val pointerWidth = 16.dp.toPx()
            val pointerHeight = 12.dp.toPx()
            val pointerBottomY = height - 10.dp.toPx()
            val pointerTopY = pointerBottomY - pointerHeight

            val trianglePath = Path().apply {
                moveTo(centerX, pointerTopY)
                lineTo(centerX - pointerWidth / 2f, pointerBottomY)
                lineTo(centerX + pointerWidth / 2f, pointerBottomY)
                close()
            }

            drawPath(path = trianglePath, color = Color(0xFFFC8D93))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WeightScreenPreview() {
    WeightScreen()
}