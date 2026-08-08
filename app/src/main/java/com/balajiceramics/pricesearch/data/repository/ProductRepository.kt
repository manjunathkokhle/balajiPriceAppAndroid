package com.balajiceramics.pricesearch.data.repository

import androidx.sqlite.db.SimpleSQLiteQuery
import com.balajiceramics.pricesearch.data.database.FavoriteDao
import com.balajiceramics.pricesearch.data.database.ProductDao
import com.balajiceramics.pricesearch.data.database.RecentDao
import com.balajiceramics.pricesearch.data.database.entities.FavoriteEntity
import com.balajiceramics.pricesearch.data.database.entities.ProductEntity
import com.balajiceramics.pricesearch.data.database.entities.RecentProductEntity
import kotlinx.coroutines.flow.Flow

class ProductRepository(
    private val productDao: ProductDao,
    private val favoriteDao: FavoriteDao,
    private val recentDao: RecentDao
) {
    fun searchProducts(query: String): Flow<List<ProductEntity>> {
        val words = query.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) {
            return productDao.searchProductsRaw(SimpleSQLiteQuery("SELECT * FROM products LIMIT 0"))
        }

        val sql = StringBuilder("SELECT * FROM products WHERE ")
        val bindArgs = mutableListOf<Any>()

        words.forEachIndexed { index, word ->
            if (index > 0) sql.append(" AND ")
            sql.append("(item_code LIKE ? OR description LIKE ? OR type LIKE ?)")
            val pattern = "%$word%"
            bindArgs.add(pattern)
            bindArgs.add(pattern)
            bindArgs.add(pattern)
        }

        sql.append(" ORDER BY item_code ASC LIMIT 100")
        return productDao.searchProductsRaw(SimpleSQLiteQuery(sql.toString(), bindArgs.toTypedArray()))
    }

    suspend fun getProductById(id: Int): ProductEntity? {
        return productDao.getProductById(id)
    }

    suspend fun insertProducts(products: List<ProductEntity>) {
        productDao.insertProducts(products)
    }

    suspend fun deleteAllProducts() {
        productDao.deleteAllProducts()
    }

    suspend fun getProductCount(): Int {
        return productDao.getProductCount()
    }

    // Favorites
    fun getFavoriteProducts(): Flow<List<ProductEntity>> = favoriteDao.getFavoriteProducts()

    suspend fun toggleFavorite(productId: Int, isFavorite: Boolean) {
        if (isFavorite) {
            favoriteDao.insertFavorite(FavoriteEntity(productId))
        } else {
            favoriteDao.deleteFavorite(FavoriteEntity(productId))
        }
    }

    fun isFavorite(productId: Int): Flow<Boolean> = favoriteDao.isFavorite(productId)

    // Recents
    fun getRecentProducts(): Flow<List<ProductEntity>> = recentDao.getRecentProducts()

    suspend fun addToRecent(productId: Int) {
        recentDao.insertRecent(RecentProductEntity(productId))
        recentDao.trimRecent()
    }

    suspend fun clearRecent() {
        recentDao.clearRecent()
    }
}
