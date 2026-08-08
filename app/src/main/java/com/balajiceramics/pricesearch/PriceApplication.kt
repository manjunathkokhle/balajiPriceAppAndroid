package com.balajiceramics.pricesearch

import android.app.Application
import com.balajiceramics.pricesearch.data.database.AppDatabase
import com.balajiceramics.pricesearch.data.preferences.UserPreferences
import com.balajiceramics.pricesearch.data.repository.ProductRepository
import com.balajiceramics.pricesearch.import.ExcelImporter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class PriceApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob())

    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    val repository by lazy { 
        ProductRepository(
            database.productDao(),
            database.favoriteDao(),
            database.recentDao()
        ) 
    }
    val excelImporter by lazy { ExcelImporter(this) }
    val userPreferences by lazy { UserPreferences(this) }
}
