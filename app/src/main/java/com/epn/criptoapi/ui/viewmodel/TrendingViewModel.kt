package com.epn.criptoapi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.epn.criptoapi.data.repository.CryptoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class TrendingUiState {
    object Loading : TrendingUiState()
    data class Success(val trendingCoins: List<com.epn.criptoapi.data.model.TrendingCoin>) : TrendingUiState()
    data class Error(val message: String) : TrendingUiState()
}

class TrendingViewModel : ViewModel() {

    private val repository = CryptoRepository()

    private val _uiState = MutableStateFlow<TrendingUiState>(TrendingUiState.Loading)
    val uiState: StateFlow<TrendingUiState> = _uiState

    init {
        loadTrendingCryptos()
    }

    fun loadTrendingCryptos() {
        viewModelScope.launch {
            _uiState.value = TrendingUiState.Loading
            repository.getTrendingCryptos().fold(
                onSuccess = { _uiState.value = TrendingUiState.Success(it) },
                onFailure = { _uiState.value = TrendingUiState.Error(it.message ?: "Error") }
            )
        }
    }
}
