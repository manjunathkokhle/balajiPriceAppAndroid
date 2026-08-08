package com.balajiceramics.pricesearch.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recent_products")
data class RecentProductEntity(
    @PrimaryKey
    val productId: Int,
    val viewedAt: Long = System.currentTimeMillis()
)
