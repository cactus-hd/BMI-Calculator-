package com.amir.bmical.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.amir.bmical.R
import com.amir.bmical.model.BmiModel
import com.amir.bmical.utils.ApiRepository
import com.amir.bmical.utils.RetrofitInstance
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun finalScreen(age: Int, weight: Int, height: Int, navController: NavHostController) {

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

                        if (data.risk.isNotBlank()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "ریسک: ${data.risk}",
                                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                                fontSize = 15.sp,
                                color = Color(0xFF757575)
                            )
                        }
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
                    containerColor = Color(0xFFFC8D93),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(25.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    "دریافت نتیجه BMI",
                    fontFamily = FontFamily(Font(R.font.peyda_reg)),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    navController.navigate("genderScreen")
                },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFFC8D93)
                ),
                border = BorderStroke(2.dp, Color(0xFFFC8D93)),
                shape = RoundedCornerShape(25.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    "بازگشت",
                    fontFamily = FontFamily(Font(R.font.peyda_reg)),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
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


    val rotationAngle = remember(bmi) {
        when {
            bmi <= 15.0f -> 0f
            bmi <= 18.5f -> ((bmi - 15.0f) / 3.5f) * 54f
            bmi <= 25.5f -> 60f + ((bmi - 18.5f) / 7.0f) * 60f
            bmi <= 40.0f -> 126f + ((bmi - 25.5f) / 14.5f) * 54f
            else -> 180f
        }
    }

    val animatedRotation by animateFloatAsState(
        targetValue = rotationAngle,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "NeedleRotation"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Underweight",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF757575)
            )
            Text(
                text = "Normal",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00B050)
            )
            Text(
                text = "Overweight",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF757575)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))


        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .height(140.dp)
        ) {
            val width = size.width
            val height = size.height
            val centerX = width / 2f
            val centerY = height * 0.96f
            val radius = minOf(width / 2f, height) * 0.88f
            val strokeWidth = radius * 0.28f

            val arcBounds = Rect(
                left = centerX - radius,
                top = centerY - radius,
                right = centerX + radius,
                bottom = centerY + radius
            )


            drawArc(
                color = Color(0xFF007AFF),
                startAngle = 180f,
                sweepAngle = 54f,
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
                startAngle = 306f,
                sweepAngle = 54f,
                useCenter = false,
                topLeft = Offset(arcBounds.left, arcBounds.top),
                size = Size(arcBounds.width, arcBounds.height),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )


            val hubRadius = radius * 0.35f
            drawArc(
                color = Color(0xFFE0E0E0),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(centerX - hubRadius, centerY - hubRadius),
                size = Size(hubRadius * 2, hubRadius * 2)
            )


            rotate(degrees = animatedRotation, pivot = Offset(centerX, centerY)) {
                val needleLength = radius * 0.85f
                val baseWidth = 14f

                val needlePath = Path().apply {
                    moveTo(centerX - needleLength, centerY)
                    lineTo(centerX, centerY - baseWidth / 2f)
                    lineTo(centerX, centerY + baseWidth / 2f)
                    close()
                }

                drawPath(path = needlePath, color = Color(0xFF2B2B2B))
                drawCircle(color = Color(0xFF2B2B2B), radius = baseWidth * 0.75f, center = Offset(centerX, centerY))
                drawCircle(color = Color.White, radius = baseWidth * 0.35f, center = Offset(centerX, centerY))
            }
        }


        Row(
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("17", fontSize = 10.sp, color = Color(0xFF8E8E93))
            Text("18.5", fontSize = 10.sp, color = Color(0xFF8E8E93))
            Text("25.5", fontSize = 10.sp, color = Color(0xFF8E8E93))
            Text("40", fontSize = 10.sp, color = Color(0xFF8E8E93))
        }

        Spacer(modifier = Modifier.height(16.dp))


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

