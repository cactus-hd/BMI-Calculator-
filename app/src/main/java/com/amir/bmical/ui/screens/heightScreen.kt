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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.amir.bmical.R

@Composable
fun heightScreen(navController: NavHostController? = null, age: Int = 20, weight: Int = 70) {

    var heightValue by remember { mutableIntStateOf(175) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(30.dp))


            Text(
                text = "قد خود را انتخاب کنید",
                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2B2B2B)
            )

            Spacer(modifier = Modifier.height(40.dp))


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$heightValue",
                        fontFamily = FontFamily(Font(R.font.peyda_reg)),
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2B2B2B)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .background(Color(0xFFEFEFEF), shape = RoundedCornerShape(16.dp))
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "سانتی‌متر (cm)",
                            fontFamily = FontFamily(Font(R.font.peyda_reg)),
                            fontSize = 14.sp,
                            color = Color(0xFF666666)
                        )
                    }
                }


                VerticalRulerPicker(
                    value = heightValue,
                    onValueChange = { heightValue = it },
                    range = 100..220,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }


        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 40.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedButton(
                    onClick = {
                        navController?.popBackStack()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFFC8D93)
                    ),
                    border = BorderStroke(2.dp, Color(0xFFFC8D93)),
                    shape = RoundedCornerShape(
                        topEnd = 15.dp,
                        topStart = 48.dp,
                        bottomEnd = 48.dp,
                        bottomStart = 15.dp
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                ) {
                    Text(
                        "قبلی",
                        fontFamily = FontFamily(Font(R.font.peyda_reg)),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }


                Button(
                    onClick = {
                        navController?.navigate("finalScreen/$age/$weight/$heightValue")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFC8D93),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(
                        topStart = 15.dp,
                        topEnd = 48.dp,
                        bottomStart = 48.dp,
                        bottomEnd = 15.dp
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                ) {
                    Text(
                        "محاسبه",
                        fontFamily = FontFamily(Font(R.font.peyda_reg)),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun VerticalRulerPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: IntRange = 100..220
) {
    val density = LocalDensity.current
    val stepPx = with(density) { 14.dp.toPx() }

    var dragOffset by remember { mutableFloatStateOf(0f) }
    val textMeasurer = rememberTextMeasurer()

    LaunchedEffect(value) {
        dragOffset = 0f
    }

    Box(
        modifier = modifier
            .width(100.dp)
            .height(340.dp)
            .background(Color(0xFFF2F3F7), shape = RoundedCornerShape(28.dp))
            .pointerInput(value) {
                detectDragGestures(
                    onDragEnd = {
                        val unitsDragged = Math.round(dragOffset / stepPx)
                        val newValue = (value + unitsDragged).coerceIn(range.first, range.last)
                        onValueChange(newValue)
                        dragOffset = 0f
                    }
                ) { change, dragAmount ->
                    change.consume()
                    dragOffset += dragAmount.y
                    val unitsDragged = Math.round(dragOffset / stepPx)
                    val candidateValue = (value + unitsDragged).coerceIn(range.first, range.last)
                    if (candidateValue != value) {
                        onValueChange(candidateValue)
                        dragOffset -= unitsDragged * stepPx
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerY = height / 2f

            val visibleRange = (height / stepPx).toInt() / 2 + 2
            val startVal = (value - visibleRange).coerceAtLeast(range.first)
            val endVal = (value + visibleRange).coerceAtMost(range.last)

            for (i in startVal..endVal) {
                val tickY = centerY - (i - value) * stepPx + dragOffset

                if (tickY in 0f..height) {
                    val isMajor = i % 10 == 0
                    val isMedium = i % 5 == 0

                    val tickWidth = when {
                        isMajor -> width * 0.38f
                        isMedium -> width * 0.25f
                        else -> width * 0.15f
                    }

                    val strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx()
                    val tickColor = if (i == value) Color(0xFFFC8D93) else Color(0xFFB0B0B0)

                    // Draw tick mark
                    val tickEndX = width - 12.dp.toPx()
                    val tickStartX = tickEndX - tickWidth

                    drawLine(
                        color = tickColor,
                        start = Offset(tickEndX, tickY),
                        end = Offset(tickStartX, tickY),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )


                    if (isMajor) {
                        val textResult = textMeasurer.measure(
                            text = AnnotatedString("$i"),
                            style = TextStyle(color = Color(0xFF757575), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        )
                        drawText(
                            textLayoutResult = textResult,
                            topLeft = Offset(tickStartX - textResult.size.width - 6.dp.toPx(), tickY - textResult.size.height / 2f)
                        )
                    }
                }
            }


            val pointerWidth = 14.dp.toPx()
            val pointerHeight = 16.dp.toPx()
            val pointerRightX = width - 4.dp.toPx()
            val pointerLeftX = pointerRightX - pointerWidth

            val trianglePath = Path().apply {
                moveTo(pointerLeftX, centerY)
                lineTo(pointerRightX, centerY - pointerHeight / 2f)
                lineTo(pointerRightX, centerY + pointerHeight / 2f)
                close()
            }

            drawPath(path = trianglePath, color = Color(0xFFFC8D93))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HeightScreenPreview() {
    heightScreen()
}
