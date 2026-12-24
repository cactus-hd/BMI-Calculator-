package com.amir.bmical.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amir.bmical.R
import com.amir.bmical.model.BmiModel
import com.amir.bmical.utils.ApiRepository
import com.amir.bmical.utils.RetrofitInstance
import kotlinx.coroutines.launch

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
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "سن: $age | وزن: $weight | قد: $height",
                fontFamily = FontFamily(Font(R.font.peyda_reg)),
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                CircularProgressIndicator(color = Color(0xFFFC8D93))
            }

            bmiResult?.data?.let { data ->
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(0.85f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "BMI: ${data.bmi}",
                            fontFamily = FontFamily(Font(R.font.peyda_reg)),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "وضعیت: ${data.status}",
                            fontFamily = FontFamily(Font(R.font.peyda_reg)),
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "ریسک: ${data.risk}",
                            fontFamily = FontFamily(Font(R.font.peyda_reg)),
                            fontSize = 16.sp
                        )
                    }
                }
            }

        }

        Column(
            modifier = Modifier.fillMaxSize().padding(vertical = 40.dp),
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
                modifier = Modifier.clip(RoundedCornerShape(25.dp)).fillMaxWidth()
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