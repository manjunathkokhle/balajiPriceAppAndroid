package com.balajiceramics.pricesearch.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.balajiceramics.pricesearch.data.preferences.UserPreferences
import com.balajiceramics.pricesearch.data.repository.ProductRepository
import com.balajiceramics.pricesearch.import.ExcelImporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class ImportState {
    object Idle : ImportState()
    object Loading : ImportState()
    data class Success(val count: Int, val invalid: Int, val duplicates: Int) : ImportState()
    data class Error(val message: String) : ImportState()
}

class SettingsViewModel(
    private val repository: ProductRepository,
    private val excelImporter: ExcelImporter,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _importState = MutableStateFlow<ImportState>(ImportState.Idle)
    val importState: StateFlow<ImportState> = _importState.asStateFlow()

    private val _productCount = MutableStateFlow(0)
    val productCount: StateFlow<Int> = _productCount.asStateFlow()

    val showSdpNrp: StateFlow<Boolean> = userPreferences.showSdpNrp
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false
        )

    init {
        updateProductCount()
    }

    private fun updateProductCount() {
        viewModelScope.launch {
            _productCount.value = repository.getProductCount()
        }
    }

    fun importExcel(uri: Uri) {
        viewModelScope.launch {
            _importState.value = ImportState.Loading
            try {
                var totalImported = 0
                
                val result = withContext(Dispatchers.IO) {
                    repository.deleteAllProducts()
                    excelImporter.importFromUri(uri) { batch ->
                        repository.insertProducts(batch)
                        totalImported += batch.size
                    }
                }

                if (totalImported > 0) {
                    updateProductCount()
                    _importState.value = ImportState.Success(totalImported, result.invalidRows, result.duplicateRows)
                } else {
                    _importState.value = ImportState.Error("No valid products found or mandatory columns (Item Code, Description) missing.")
                }
            } catch (e: Exception) {
                _importState.value = ImportState.Error("Import failed: ${e.localizedMessage}")
            }
        }
    }

    fun clearRecent() {
        viewModelScope.launch {
            repository.clearRecent()
        }
    }

    fun clearDatabase(password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (password == "7400") {
            viewModelScope.launch {
                try {
                    repository.deleteAllProducts()
                    updateProductCount()
                    onSuccess()
                } catch (e: Exception) {
                    onError("Failed to clear database: ${e.localizedMessage}")
                }
            }
        } else {
            onError("Incorrect password")
        }
    }

    fun resetImportState() {
        _importState.value = ImportState.Idle
    }

    fun setShowSdpNrp(show: Boolean) {
        viewModelScope.launch {
            userPreferences.setShowSdpNrp(show)
        }
    }
}

class SettingsViewModelFactory(
    private val repository: ProductRepository,
    private val excelImporter: ExcelImporter,
    private val userPreferences: UserPreferences
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(repository, excelImporter, userPreferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
