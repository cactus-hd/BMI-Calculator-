package com.amir.bmical.data.repository

import com.amir.bmical.data.model.BmiModel
import com.amir.bmical.data.remote.RetrofitInstance
import com.amir.bmical.utils.ApiRepository

class BmiRepository {

    suspend fun getBmi(age: Int, weight: Int, height: Int): Result<BmiModel> =
        ApiRepository.safeGetBmi {
            RetrofitInstance.api.getBmi(age = age, weight = weight, height = height)
        }

}