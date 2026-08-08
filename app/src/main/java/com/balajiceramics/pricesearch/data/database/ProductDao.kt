package com.balajiceramics.pricesearch.data.database

import androidx.room.*
import androidx.sqlite.db.SupportSQLiteQuery
import com.balajiceramics.pricesearch.data.database.entities.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @RawQuery(observedEntities = [ProductEntity::class])
    fun searchProductsRaw(query: SupportSQLiteQuery): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Int): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Query("DELETE FROM products")
    suspend fun deleteAllProducts()

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int
}
