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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
fun ageScreen(navController: NavHostController? = null) {

    var ageValue by remember { mutableIntStateOf(25) }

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
                text = "سن خود را انتخاب کنید",
                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2B2B2B)
            )

            Spacer(modifier = Modifier.height(60.dp))


            Card(
                modifier = Modifier.fillMaxWidth(0.9f),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                AgeNumberWheelPicker(
                    value = ageValue,
                    onValueChange = { ageValue = it },
                    range = 1..100
                )
            }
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
                        navController?.navigate("weightScreen/$ageValue")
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
                        "بعدی",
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
fun AgeNumberWheelPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: IntRange = 1..100
) {
    val density = LocalDensity.current
    val stepPx = with(density) { 52.dp.toPx() }

    var dragOffset by remember { mutableFloatStateOf(0f) }
    val textMeasurer = rememberTextMeasurer()

    LaunchedEffect(value) {
        dragOffset = 0f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .pointerInput(value) {
                detectDragGestures(
                    onDragEnd = {
                        val unitsDragged = Math.round(-dragOffset / stepPx)
                        val newValue = (value + unitsDragged).coerceIn(range.first, range.last)
                        onValueChange(newValue)
                        dragOffset = 0f
                    }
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
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 20.dp)
        ) {
            Text(
                text = "Age",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2B2B2B)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
            ) {
                val width = size.width
                val height = size.height
                val centerX = width / 2f
                val centerY = height * 0.35f

                val visibleRange = 3

                for (i in (value - visibleRange)..(value + visibleRange)) {
                    if (i in range) {
                        val numberX = centerX + (i - value) * stepPx + dragOffset
                        val distanceFromCenter = Math.abs(numberX - centerX) / (stepPx * (visibleRange + 1))
                        val clampedDist = distanceFromCenter.coerceIn(0f, 1f)

                        val fontSizeSp = (32.sp.value * (1f - clampedDist * 0.35f)).sp
                        val alpha = (1f - clampedDist * 0.70f).coerceIn(0.2f, 1f)
                        val color = if (i == value) Color(0xFF231F20) else Color(0xFF9E9E9E).copy(alpha = alpha)
                        val fontWeight = if (i == value) FontWeight.Bold else FontWeight.Medium

                        val textResult = textMeasurer.measure(
                            text = AnnotatedString("$i"),
                            style = TextStyle(
                                color = color,
                                fontSize = fontSizeSp,
                                fontWeight = fontWeight
                            )
                        )

                        drawText(
                            textLayoutResult = textResult,
                            topLeft = Offset(
                                x = numberX - textResult.size.width / 2f,
                                y = centerY - textResult.size.height / 2f
                            )
                        )
                    }
                }

                // Draw Triangle Pointer at bottom center
                val pointerWidth = 16.dp.toPx()
                val pointerHeight = 12.dp.toPx()
                val pointerBottomY = height - 4.dp.toPx()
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
}

@Preview(showBackground = true)
@Composable
fun AgeScreenPreview() {
    ageScreen()
}
