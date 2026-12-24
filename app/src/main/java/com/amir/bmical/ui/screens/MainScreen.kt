package com.amir.bmical.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.amir.bmical.model.BmiModel
import com.amir.bmical.utils.ApiRepository
import com.amir.bmical.utils.RetrofitInstance
import kotlinx.coroutines.launch

@Composable
fun mainScreen() {

    var age by remember {
        mutableStateOf("")
    }
    var weight by remember {
        mutableStateOf("")
    }
    var height by remember {
        mutableStateOf("")
    }

    var bmiResult by remember {
        mutableStateOf<BmiModel?>(null)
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

            TextField(
                age,
                {age=it},
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            TextField(
                weight,
                {weight=it},
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            TextField(
                height,
                {height=it},
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    val ageint = age.toIntOrNull()
                    val weightint = weight.toIntOrNull()
                    val heightint = height.toIntOrNull()

                    if (ageint != null && weightint != null && heightint != null) {
                        scope.launch {
                            ApiRepository.safeGetBmi {
                                RetrofitInstance.api.getBmi(
                                    age = ageint, weight = weightint, height = heightint
                                )
                            }
                                .onSuccess { response ->
                                    bmiResult = response
                                }
                                .onFailure {
                                    bmiResult = null
                                }
                        }
                    }

                },
                modifier = Modifier.clip(RoundedCornerShape(25.dp))
            ) {
                Text("click")
            }

            Spacer(modifier = Modifier.height(16.dp))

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