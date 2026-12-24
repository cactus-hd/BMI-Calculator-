package com.amir.bmical.domain

import com.amir.bmical.model.BmiModel
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiInterface {


    @GET("bmi")
    suspend fun getBmi(
        @Query("age") age: Int,
        @Query("weight") weight: Int,
        @Query("height") height: Int
    ): BmiModel

}