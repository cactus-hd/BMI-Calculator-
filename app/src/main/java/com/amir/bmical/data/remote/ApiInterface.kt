package com.amir.bmical.data.remote

import com.amir.bmical.data.model.BmiModel
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiInterface {

    @GET("bmi")
    suspend fun getBmi(
        @Query("age") age: Int,
        @Query("weight") weight: Int,
        @Query("height") height: Int,
    ): BmiModel

}