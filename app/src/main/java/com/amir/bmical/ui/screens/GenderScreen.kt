package com.amir.bmical.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.amir.bmical.R

@Composable
fun GenderScreen(navController: NavHostController? = null) {
    var selectedGender by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = buildAnnotatedString {
                    append("جنسیتت رو  ")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("انتخاب کن")
                    }
                },
                fontSize = 20.sp,
                color = Color(0xFF1E1E1E),
                letterSpacing = 1.sp,
                fontFamily = FontFamily(Font(R.font.peyda_bold))
            )

            Spacer(modifier = Modifier.height(36.dp))

            GenderCard(
                title = "پسر",
                imageRes = R.drawable.male,
                isSelected = selectedGender == "پسر",
                onClick = {
                    selectedGender = "پسر"
                }
            )

            Spacer(modifier = Modifier.height(28.dp))

            GenderCard(
                title = "دختر",
                imageRes = R.drawable.female,
                isSelected = selectedGender == "دختر",
                onClick = {
                    selectedGender = "دختر"
                }
            )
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
                    if (selectedGender != null) {
                        navController?.navigate("AgeScreen")
                    }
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
                    .fillMaxWidth()
                    .height(54.dp),
                enabled = selectedGender != null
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

@Composable
fun GenderCard(
    title: String,
    imageRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary

    Card(
        onClick = onClick,
        modifier = Modifier
            .width(230.dp)
            .height(230.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = if (isSelected) BorderStroke(2.dp, primaryColor) else null,
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 10.dp else 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                modifier = Modifier.size(130.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) primaryColor else Color(0xFF2B2B2B),
                fontFamily = FontFamily(Font(R.font.peyda_bold))
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GenderScreenPreview() {
    GenderScreen()
}
