package com.balajiceramics.pricesearch.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.balajiceramics.pricesearch.data.database.entities.ProductEntity
import com.balajiceramics.pricesearch.data.preferences.UserPreferences
import com.balajiceramics.pricesearch.data.repository.ProductRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class FavoritesViewModel(
    private val repository: ProductRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    val favorites: StateFlow<List<ProductEntity>> = repository.getFavoriteProducts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val showSdpNrp: StateFlow<Boolean> = userPreferences.showSdpNrp
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false
        )
}

class FavoritesViewModelFactory(
    private val repository: ProductRepository,
    private val userPreferences: UserPreferences
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FavoritesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FavoritesViewModel(repository, userPreferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
