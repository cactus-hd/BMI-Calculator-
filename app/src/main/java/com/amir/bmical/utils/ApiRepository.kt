package com.amir.bmical.utils

import android.util.Log
import coil.request.ImageRequest
import retrofit2.HttpException
import java.io.IOException

object ApiRepository {

    suspend fun <T> safeGetBmi(request: suspend () -> T): Result<T> {
        return try {
            val Response = request()
            Result.success(Response)
        }catch (e: Exception){
            when(e){
                is IOException -> Log.e("TAG", "connection error")
                is HttpException -> Log.e("TAG", "Http error")
                else -> Log.e("TAG", "Unknown error")
            }
            Result.failure(e)
        }
    }

}