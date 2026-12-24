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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.amir.bmical.R
import com.amir.bmical.viewmodel.BmiUiState
import com.amir.bmical.viewmodel.BmiViewModel
import java.util.Locale

@Composable
fun FinalScreen(
    age: Int = 34,
    weight: Int = 90,
    height: Int = 175,
    navController: NavHostController? = null,
    viewModel: BmiViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(key1 = age, key2 = weight, key3 = height) {
        viewModel.getBmi(age = age, weight = weight, height = height)
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "شاخص توده بدنی (BMI)",
                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF666666),
            )

            Spacer(modifier = Modifier.height(24.dp))

            when (val state = uiState) {
                is BmiUiState.Loading -> {
                    Spacer(modifier = Modifier.height(100.dp))
                    CircularProgressIndicator(color = Color(0xFFFC8D93))
                }

                is BmiUiState.Success -> {
                    val data = state.bmiModel.data
                    val statusColor = when {
                        data.bmi < 18.5f -> Color(0xFF007AFF)
                        data.bmi <= 25.0f -> Color(0xFF00B050)
                        data.bmi <= 30.0f -> Color(0xFFFFCC00)
                        else -> Color(0xFFFF3B30)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(0.92f),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1f", data.bmi),
                                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                                fontSize = 60.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF332255),
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "$weight کیلوگرم | $height سانتی‌متر | سن $age سال",
                                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                                fontSize = 14.sp,
                                color = Color(0xFF8E8E93),
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            BmiLinearBarIndicator(bmi = data.bmi)

                            Spacer(modifier = Modifier.height(32.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "وضعیت شما: ",
                                    fontFamily = FontFamily(Font(R.font.peyda_reg)),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF2B2B2B),
                                )
                                Text(
                                    text = data.status,
                                    fontFamily = FontFamily(Font(R.font.peyda_reg)),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor,
                                )
                            }

                            if (data.risk.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "ریسک: ${data.risk}",
                                    fontFamily = FontFamily(Font(R.font.peyda_reg)),
                                    fontSize = 13.sp,
                                    color = Color(0xFF8E8E93),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    val heightM = height / 100.0
                    val idealWeight = 21.75 * heightM * heightM
                    Text(
                        text = "وزن ایده‌آل شما حدود ${String.format(Locale.US, "%.0f", idealWeight)} کیلوگرم است",
                        fontFamily = FontFamily(Font(R.font.peyda_reg)),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2B2B2B),
                    )
                }

                is BmiUiState.Error -> {
                    Spacer(modifier = Modifier.height(60.dp))
                    Text(
                        text = state.message,
                        fontFamily = FontFamily(Font(R.font.peyda_reg)),
                        fontSize = 16.sp,
                        color = Color(0xFFFF3B30),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.getBmi(age = age, weight = weight, height = height) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFC8D93)),
                    ) {
                        Text("تلاش مجدد", fontFamily = FontFamily(Font(R.font.peyda_reg)))
                    }
                }

                BmiUiState.Idle -> {
                    // Waiting for LaunchedEffect to trigger
                }
            }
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
                        navController?.navigate("genderScreen") {
                            popUpTo(0)
                        }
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
                        "شروع مجدد",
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
fun BmiLinearBarIndicator(
    bmi: Float,
    modifier: Modifier = Modifier,
) {
    val targetFraction = remember(bmi) {
        ((bmi - 15f) / (40f - 15f)).coerceIn(0.02f, 0.98f)
    }

    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "BmiBarFraction",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
        ) {
            val width = size.width
            val height = size.height

            val w1 = width * 0.22f
            val w2 = width * 0.35f
            val w3 = width * 0.25f
            val w4 = width - w1 - w2 - w3

            drawRect(color = Color(0xFF007AFF), topLeft = Offset(0f, 0f), size = Size(w1, height))
            drawRect(color = Color(0xFF00B050), topLeft = Offset(w1, 0f), size = Size(w2, height))
            drawRect(color = Color(0xFFFFCC00), topLeft = Offset(w1 + w2, 0f), size = Size(w3, height))
            drawRect(color = Color(0xFFFF3B30), topLeft = Offset(w1 + w2 + w3, 0f), size = Size(w4, height))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .padding(start = (animatedFraction * 300).dp)
                    .size(width = 6.dp, height = 24.dp)
                    .background(Color(0xFFFF9500), shape = RoundedCornerShape(3.dp)),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FinalScreenPreview() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF7F8FC),
    ) {
        FinalScreen(age = 34, weight = 90, height = 175)
    }
}