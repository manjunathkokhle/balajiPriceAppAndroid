package com.balajiceramics.pricesearch.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "products",
    indices = [
        Index(value = ["item_code"]),
        Index(value = ["description"])
    ]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "item_code")
    val itemCode: String,
    val description: String,
    val type: String?,
    val sdp: Long?, // In paise
    val nrp: Long?, // In paise
    val mrp: Long?, // In paise
    val brand: String? = null,
    val category: String? = null,
    @ColumnInfo(name = "last_updated")
    val lastUpdated: String? = null
)
