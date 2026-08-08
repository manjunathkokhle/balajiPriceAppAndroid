package com.balajiceramics.pricesearch.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey
    val productId: Int,
    val createdAt: Long = System.currentTimeMillis()
)
