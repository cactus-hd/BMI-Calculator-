package com.amir.bmical.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.dp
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

            Text(text = "سن: $age | وزن: $weight | قد: $height")

            Spacer(modifier = Modifier.height(20.dp))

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
                modifier = Modifier.clip(RoundedCornerShape(25.dp))
            ) {
                Text("دریافت نتیجه BMI")
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                CircularProgressIndicator()
            }

            bmiResult?.data?.let { data ->
                Text(text = "BMI: ${data.bmi}")
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Status: ${data.status}")
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Risk: ${data.risk}")
            }

        }
    }

}