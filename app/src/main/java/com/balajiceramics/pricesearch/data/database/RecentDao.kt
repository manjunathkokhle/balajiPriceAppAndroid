package com.balajiceramics.pricesearch.data.database

import androidx.room.*
import com.balajiceramics.pricesearch.data.database.entities.ProductEntity
import com.balajiceramics.pricesearch.data.database.entities.RecentProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentDao {
    @Query("SELECT p.* FROM products p INNER JOIN recent_products r ON p.id = r.productId ORDER BY r.viewedAt DESC LIMIT 20")
    fun getRecentProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecent(recent: RecentProductEntity)

    @Query("DELETE FROM recent_products")
    suspend fun clearRecent()
    
    @Query("DELETE FROM recent_products WHERE productId NOT IN (SELECT productId FROM recent_products ORDER BY viewedAt DESC LIMIT 20)")
    suspend fun trimRecent()
}
