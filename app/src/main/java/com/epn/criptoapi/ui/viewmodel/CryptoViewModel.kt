package com.epn.criptoapi.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.epn.criptoapi.data.local.FavoritesManager
import com.epn.criptoapi.data.repository.CryptoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class CryptoUiState {
    object Loading : CryptoUiState()
    data class Success(val cryptos: List<com.epn.criptoapi.data.model.Crypto>) : CryptoUiState()
    data class Error(val message: String) : CryptoUiState()
}

class CryptoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CryptoRepository()
    private val favoritesManager = FavoritesManager(application)

    private val _uiState = MutableStateFlow<CryptoUiState>(CryptoUiState.Loading)
    val uiState: StateFlow<CryptoUiState> = _uiState

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _favoriteIds = MutableStateFlow(favoritesManager.getFavoriteIds())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds

    init {
        loadCryptos()
    }

    fun loadCryptos() {
        viewModelScope.launch {
            _uiState.value = CryptoUiState.Loading
            repository.getCryptoList().fold(
                onSuccess = { _uiState.value = CryptoUiState.Success(it) },
                onFailure = { _uiState.value = CryptoUiState.Error(it.message ?: "Error") }
            )
        }
    }

    fun refresh() = loadCryptos()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(id: String) {
        _favoriteIds.value = favoritesManager.toggleFavorite(id)
    }
}
