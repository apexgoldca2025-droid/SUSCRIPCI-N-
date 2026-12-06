package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BcvRateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface BcvRateUiState {
    data object Loading : BcvRateUiState
    data class Available(val vesPerUsd: Double) : BcvRateUiState
    data object Unavailable : BcvRateUiState
}

class BcvRateViewModel(
    private val repository: BcvRateRepository = BcvRateRepository()
) : ViewModel() {

    private val _rateState = MutableStateFlow<BcvRateUiState>(BcvRateUiState.Loading)
    val rateState: StateFlow<BcvRateUiState> = _rateState.asStateFlow()

    init {
        refreshRate()
    }

    fun refreshRate() {
        viewModelScope.launch {
            if (_rateState.value !is BcvRateUiState.Available) {
                _rateState.value = BcvRateUiState.Loading
            }
            val result = repository.fetchOfficialRate()
            _rateState.value = result.fold(
                onSuccess = { BcvRateUiState.Available(it) },
                onFailure = {
                    (_rateState.value as? BcvRateUiState.Available) ?: BcvRateUiState.Unavailable
                }
            )
        }
    }
}
