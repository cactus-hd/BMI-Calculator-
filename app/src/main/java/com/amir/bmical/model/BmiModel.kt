package com.amir.bmical.model

data class BmiModel(
    val success : Boolean,
    val data : Data
)

data class Data(
    val bmi : Float,
    val status : String,
    val risk : String,
)