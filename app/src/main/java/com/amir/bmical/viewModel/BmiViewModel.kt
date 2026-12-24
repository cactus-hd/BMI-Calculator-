package com.amir.bmical.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amir.bmical.data.model.BmiModel
import com.amir.bmical.data.repository.BmiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface BmiUiState {
    object Idle : BmiUiState
    object Loading : BmiUiState
    data class Success(val bmiModel: BmiModel) : BmiUiState
    data class Error(val message: String) : BmiUiState
}

class BmiViewModel : ViewModel() {

    private val repository = BmiRepository()

    private val _uiState = MutableStateFlow<BmiUiState>(BmiUiState.Idle)
    val uiState: StateFlow<BmiUiState> = _uiState.asStateFlow()

    fun getBmi(age: Int, weight: Int, height: Int) {
        viewModelScope.launch {
            _uiState.value = BmiUiState.Loading
            repository.getBmi(age = age, weight = weight, height = height)
                .onSuccess { result ->
                    _uiState.value = BmiUiState.Success(result)
                }
                .onFailure { error ->
                    _uiState.value = BmiUiState.Error(error.localizedMessage ?: "خطا در دریافت اطلاعات")
                }
        }
    }
}