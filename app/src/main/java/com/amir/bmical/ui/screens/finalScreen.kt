package com.amir.bmical.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.amir.bmical.R
import com.amir.bmical.model.BmiModel
import com.amir.bmical.utils.ApiRepository
import com.amir.bmical.utils.RetrofitInstance
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun finalScreen(age: Int, weight: Int, height: Int) {

    var bmiResult by remember {
        mutableStateOf<BmiModel?>(null)
    }
    var isLoading by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "سن: $age | وزن: $weight | قد: $height",
                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                fontSize = 18.sp,
                color = Color(0xFF666666)
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                CircularProgressIndicator(color = Color(0xFFFC8D93))
            }

            bmiResult?.data?.let { data ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BmiGaugeMeter(
                            bmi = data.bmi,
                            status = data.status
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(data.risk)


                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 40.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = {
                    isLoading = true
                    scope.launch {
                        ApiRepository.safeGetBmi {
                            RetrofitInstance.api.getBmi(
                                age = age, weight = weight, height = height
                            )
                        }
                            .onSuccess { response ->
                                bmiResult = response
                                isLoading = false
                            }
                            .onFailure {
                                bmiResult = null
                                isLoading = false
                            }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFC8D93)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(25.dp))
                    .fillMaxWidth()
            ) {
                Text(
                    "دریافت نتیجه BMI",
                    fontFamily = FontFamily(Font(R.font.peyda_reg)),
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
fun BmiGaugeMeter(
    bmi: Float,
    status: String,
    modifier: Modifier = Modifier
) {
    val statusColor = when {
        bmi < 18.5f -> Color(0xFF007AFF)
        bmi <= 25.5f -> Color(0xFF00B050)
        else -> Color(0xFFFF3B30)
    }

    val targetAngle = remember(bmi) {
        when {
            bmi <= 15.0f -> 180f
            bmi <= 18.5f -> 180f + ((bmi - 15.0f) / (18.5f - 15.0f)) * 53f
            bmi <= 25.5f -> 240f + ((bmi - 18.5f) / (25.5f - 18.5f)) * 60f
            bmi <= 40.0f -> 307f + ((bmi - 25.5f) / (40.0f - 25.5f)) * 53f
            else -> 360f
        }
    }

    val animatedAngle by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "NeedleAngle"
    )

    val textMeasurer = rememberTextMeasurer()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            val width = size.width
            val height = size.height
            val centerX = width / 2f
            val centerY = height * 0.82f
            val radius = minOf(width / 2f, height) * 0.62f
            val strokeWidth = radius * 0.32f

            val arcBounds = Rect(
                left = centerX - radius,
                top = centerY - radius,
                right = centerX + radius,
                bottom = centerY + radius
            )


            drawArc(
                color = Color(0xFF007AFF),
                startAngle = 180f,
                sweepAngle = 53f,
                useCenter = false,
                topLeft = Offset(arcBounds.left, arcBounds.top),
                size = Size(arcBounds.width, arcBounds.height),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )


            drawArc(
                color = Color(0xFF00B050),
                startAngle = 240f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(arcBounds.left, arcBounds.top),
                size = Size(arcBounds.width, arcBounds.height),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )


            drawArc(
                color = Color(0xFFFF3B30),
                startAngle = 307f,
                sweepAngle = 53f,
                useCenter = false,
                topLeft = Offset(arcBounds.left, arcBounds.top),
                size = Size(arcBounds.width, arcBounds.height),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )


            val outerLabelRadius = radius + strokeWidth * 1.18f


            val uwRad = Math.toRadians(195.0).toFloat()
            val uwX = centerX + outerLabelRadius * cos(uwRad)
            val uwY = centerY + outerLabelRadius * sin(uwRad)
            val uwText = textMeasurer.measure(
                text = AnnotatedString("Underweight"),
                style = TextStyle(color = Color(0xFF757575), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            )
            drawText(uwText, topLeft = Offset(uwX - uwText.size.width / 2f, uwY - uwText.size.height / 2f))


            val normRad = Math.toRadians(270.0).toFloat()
            val normX = centerX + outerLabelRadius * cos(normRad)
            val normY = centerY + outerLabelRadius * sin(normRad)
            val normText = textMeasurer.measure(
                text = AnnotatedString("Normal"),
                style = TextStyle(color = Color(0xFF00B050), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            )
            drawText(normText, topLeft = Offset(normX - normText.size.width / 2f, normY - normText.size.height * 1.1f))


            val owRad = Math.toRadians(345.0).toFloat()
            val owX = centerX + outerLabelRadius * cos(owRad)
            val owY = centerY + outerLabelRadius * sin(owRad)
            val owText = textMeasurer.measure(
                text = AnnotatedString("Overweight"),
                style = TextStyle(color = Color(0xFF757575), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            )
            drawText(owText, topLeft = Offset(owX - owText.size.width / 2f, owY - owText.size.height / 2f))

            val tickRadius = radius - strokeWidth * 0.95f
            val tickStyle = TextStyle(color = Color(0xFF8E8E93), fontSize = 10.sp, fontWeight = FontWeight.Medium)


            val rad17 = Math.toRadians(182.0).toFloat()
            val t17 = textMeasurer.measure("17", style = tickStyle)
            drawText(t17, topLeft = Offset(centerX + tickRadius * cos(rad17) - t17.size.width / 2f, centerY + tickRadius * sin(rad17) - t17.size.height / 2f))


            val rad18 = Math.toRadians(236.5).toFloat()
            val t18 = textMeasurer.measure("18.5", style = tickStyle)
            drawText(t18, topLeft = Offset(centerX + tickRadius * cos(rad18) - t18.size.width / 2f, centerY + tickRadius * sin(rad18) - t18.size.height / 2f))


            val rad25 = Math.toRadians(303.5).toFloat()
            val t25 = textMeasurer.measure("25.5", style = tickStyle)
            drawText(t25, topLeft = Offset(centerX + tickRadius * cos(rad25) - t25.size.width / 2f, centerY + tickRadius * sin(rad25) - t25.size.height / 2f))


            val rad40 = Math.toRadians(358.0).toFloat()
            val t40 = textMeasurer.measure("40", style = tickStyle)
            drawText(t40, topLeft = Offset(centerX + tickRadius * cos(rad40) - t40.size.width / 2f, centerY + tickRadius * sin(rad40) - t40.size.height / 2f))


            val hubRadius = radius * 0.36f
            drawArc(
                color = Color(0xFFE0E0E0),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(centerX - hubRadius, centerY - hubRadius),
                size = Size(hubRadius * 2, hubRadius * 2)
            )


            val needleRad = Math.toRadians(animatedAngle.toDouble()).toFloat()
            val needleLength = radius * 0.88f
            val tipX = centerX + needleLength * cos(needleRad)
            val tipY = centerY + needleLength * sin(needleRad)

            val baseWidth = 16f
            val perpAngle = needleRad + Math.PI.toFloat() / 2f
            val leftBaseX = centerX + (baseWidth / 2f) * cos(perpAngle)
            val leftBaseY = centerY + (baseWidth / 2f) * sin(perpAngle)
            val rightBaseX = centerX - (baseWidth / 2f) * cos(perpAngle)
            val rightBaseY = centerY - (baseWidth / 2f) * sin(perpAngle)

            val needlePath = Path().apply {
                moveTo(tipX, tipY)
                lineTo(leftBaseX, leftBaseY)
                lineTo(rightBaseX, rightBaseY)
                close()
            }

            drawPath(path = needlePath, color = Color(0xFF2B2B2B))
            drawCircle(color = Color(0xFF2B2B2B), radius = baseWidth * 0.75f, center = Offset(centerX, centerY))
            drawCircle(color = Color.White, radius = baseWidth * 0.35f, center = Offset(centerX, centerY))
        }

        Spacer(modifier = Modifier.height(14.dp))


        Text(
            text = status,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2B2B2B)
        )

        Spacer(modifier = Modifier.height(10.dp))


        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .background(statusColor, shape = CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = String.format(Locale.US, "%.1f", bmi),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "BMI",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FinalScreenPreview() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF7F8FC)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BmiGaugeMeter(
                        bmi = 21.0f,
                        status = "Normal"
                    )
                }
            }
        }
    }
}

