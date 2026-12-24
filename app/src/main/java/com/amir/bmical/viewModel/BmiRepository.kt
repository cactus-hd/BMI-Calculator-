package com.amir.bmical.viewModel

import com.amir.bmical.model.BmiModel
import com.amir.bmical.utils.ApiRepository
import com.amir.bmical.utils.RetrofitInstance

class BmiRepository {

    suspend fun getBmi(age: Int, weight: Int, height: Int): Result<BmiModel> =
        ApiRepository.safeGetBmi {
            RetrofitInstance.api.getBmi(age = age, weight = weight, height = height)
        }

}