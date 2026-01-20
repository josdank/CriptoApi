package com.epn.criptoapi.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.epn.criptoapi.data.local.FavoritesManager
import com.epn.criptoapi.data.repository.CryptoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class FavoritesUiState {
    object Loading : FavoritesUiState()
    object Empty : FavoritesUiState()
    data class Success(val favorites: List<com.epn.criptoapi.data.model.Crypto>) : FavoritesUiState()
    data class Error(val message: String) : FavoritesUiState()
}

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CryptoRepository()
    private val favoritesManager = FavoritesManager(application)

    private val _uiState = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState: StateFlow<FavoritesUiState> = _uiState

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        val ids = favoritesManager.getFavoriteIds()
        if (ids.isEmpty()) {
            _uiState.value = FavoritesUiState.Empty
            return
        }

        viewModelScope.launch {
            _uiState.value = FavoritesUiState.Loading
            repository.searchCrypto(ids.joinToString(",")).fold(
                onSuccess = { _uiState.value = FavoritesUiState.Success(it) },
                onFailure = { _uiState.value = FavoritesUiState.Error(it.message ?: "Error") }
            )
        }
    }

    fun removeFavorite(id: String) {
        favoritesManager.removeFavorite(id)
        loadFavorites()
    }
}
