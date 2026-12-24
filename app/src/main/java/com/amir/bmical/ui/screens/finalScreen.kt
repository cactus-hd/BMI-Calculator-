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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.amir.bmical.R
import com.amir.bmical.model.BmiModel
import com.amir.bmical.model.Data
import com.amir.bmical.utils.ApiRepository
import com.amir.bmical.utils.RetrofitInstance
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun finalScreen(age: Int = 34, weight: Int = 90, height: Int = 175, navController: NavHostController? = null) {

    var bmiResult by remember {
        mutableStateOf<BmiModel?>(
            null
        )
    }
    var isLoading by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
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

                    isLoading = false
                }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(24.dp))

            // Title Header
            Text(
                text = "Your BMI",
                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF666666)
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                Spacer(modifier = Modifier.height(100.dp))
                CircularProgressIndicator(color = Color(0xFFFC8D93))
            }

            bmiResult?.data?.let { data ->
                val statusColor = when {
                    data.bmi < 18.5f -> Color(0xFF007AFF) // Blue
                    data.bmi <= 25.0f -> Color(0xFF00B050) // Green
                    data.bmi <= 30.0f -> Color(0xFFFFCC00) // Yellow/Orange
                    else -> Color(0xFFFF3B30) // Red
                }

                // Main Result Card
                Card(
                    modifier = Modifier.fillMaxWidth(0.92f),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Big BMI Value
                        Text(
                            text = String.format(Locale.US, "%.1f", data.bmi),
                            fontFamily = FontFamily(Font(R.font.peyda_reg)),
                            fontSize = 60.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF332255)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // User Info Subtitle
                        Text(
                            text = "${weight}kg | ${height}cm | ${age}yr old",
                            fontFamily = FontFamily(Font(R.font.peyda_reg)),
                            fontSize = 14.sp,
                            color = Color(0xFF8E8E93)
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Linear BMI Bar Indicator with Slider Thumb
                        BmiLinearBarIndicator(bmi = data.bmi)

                        Spacer(modifier = Modifier.height(32.dp))

                        // Status Text
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "You are ",
                                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF2B2B2B)
                            )
                            Text(
                                text = data.status,
                                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                        }

                        if (data.risk.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Risk: ${data.risk}",
                                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                                fontSize = 13.sp,
                                color = Color(0xFF8E8E93)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Ideal Weight Calculation Text
                val heightM = height / 100.0
                val idealWeight = 21.75 * heightM * heightM
                Text(
                    text = "Your ideal weight is ${String.format(Locale.US, "%.0f", idealWeight)}kg",
                    fontFamily = FontFamily(Font(R.font.peyda_reg)),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2B2B2B)
                )
            }
        }

        // Bottom Navigation Bar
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
                // Prev Button
                OutlinedButton(
                    onClick = {
                        navController?.popBackStack()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFFC8D93)
                    ),
                    border = BorderStroke(2.dp, Color(0xFFFC8D93)),
                    shape = RoundedCornerShape(25.dp),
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

                // Restart Button
                Button(
                    onClick = {
                        navController?.navigate("genderScreen") {
                            popUpTo(0)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFC8D93),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(25.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                ) {
                    Text(
                        "شروع مجدد",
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
fun BmiLinearBarIndicator(
    bmi: Float,
    modifier: Modifier = Modifier
) {
    val targetFraction = remember(bmi) {
        ((bmi - 15f) / (40f - 15f)).coerceIn(0.02f, 0.98f)
    }

    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "BmiBarFraction"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        ) {
            val width = size.width
            val height = size.height

            val w1 = width * 0.22f // Blue
            val w2 = width * 0.35f // Green
            val w3 = width * 0.25f // Yellow
            val w4 = width - w1 - w2 - w3 // Red

            // Draw rounded segmented track
            drawRect(color = Color(0xFF007AFF), topLeft = Offset(0f, 0f), size = Size(w1, height))
            drawRect(color = Color(0xFF00B050), topLeft = Offset(w1, 0f), size = Size(w2, height))
            drawRect(color = Color(0xFFFFCC00), topLeft = Offset(w1 + w2, 0f), size = Size(w3, height))
            drawRect(color = Color(0xFFFF3B30), topLeft = Offset(w1 + w2 + w3, 0f), size = Size(w4, height))
        }

        // Slider Thumb / Indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .padding(start = (animatedFraction * 300).dp)
                    .size(width = 6.dp, height = 24.dp)
                    .background(Color(0xFFFF9500), shape = RoundedCornerShape(3.dp))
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
        finalScreen(age = 34, weight = 90, height = 175)
    }
}
