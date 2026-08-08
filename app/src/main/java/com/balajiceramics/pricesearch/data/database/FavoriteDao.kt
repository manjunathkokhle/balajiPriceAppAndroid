package com.balajiceramics.pricesearch.data.database

import androidx.room.*
import com.balajiceramics.pricesearch.data.database.entities.FavoriteEntity
import com.balajiceramics.pricesearch.data.database.entities.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT p.* FROM products p INNER JOIN favorites f ON p.id = f.productId ORDER BY f.createdAt DESC")
    fun getFavoriteProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE productId = :productId)")
    fun isFavorite(productId: Int): Flow<Boolean>
}
