package com.balajiceramics.pricesearch.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.balajiceramics.pricesearch.data.database.entities.ProductEntity
import com.balajiceramics.pricesearch.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProductDetailsViewModel(
    private val repository: ProductRepository,
    private val productId: Int
) : ViewModel() {

    private val _product = MutableStateFlow<ProductEntity?>(null)
    val product: StateFlow<ProductEntity?> = _product.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    init {
        loadProduct()
        observeFavoriteStatus()
        addToRecent()
    }

    private fun loadProduct() {
        viewModelScope.launch {
            _product.value = repository.getProductById(productId)
        }
    }

    private fun observeFavoriteStatus() {
        viewModelScope.launch {
            repository.isFavorite(productId).collectLatest {
                _isFavorite.value = it
            }
        }
    }

    private fun addToRecent() {
        viewModelScope.launch {
            repository.addToRecent(productId)
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            repository.toggleFavorite(productId, !_isFavorite.value)
        }
    }
}

class ProductDetailsViewModelFactory(
    private val repository: ProductRepository,
    private val productId: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductDetailsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductDetailsViewModel(repository, productId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
