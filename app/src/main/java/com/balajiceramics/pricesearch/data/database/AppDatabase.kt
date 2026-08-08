package com.balajiceramics.pricesearch.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.balajiceramics.pricesearch.data.database.entities.FavoriteEntity
import com.balajiceramics.pricesearch.data.database.entities.ProductEntity
import com.balajiceramics.pricesearch.data.database.entities.RecentProductEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Database(
    entities = [ProductEntity::class, FavoriteEntity::class, RecentProductEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun recentDao(): RecentDao

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch {
                    val productDao = database.productDao()
                    productDao.deleteAllProducts()
                    productDao.insertProducts(getSampleProducts())
                }
            }
        }

        private fun getSampleProducts(): List<ProductEntity> {
            return listOf(
                ProductEntity(
                    itemCode = "AAD-WHT-ACC00B7X",
                    description = "MOULD FOR ANDROS 100X100",
                    type = "OTW",
                    sdp = 84745L,
                    nrp = 100000L,
                    mrp = 100000L
                ),
                ProductEntity(
                    itemCode = "AAL-CHR-40506X",
                    description = "TOWEL HOLDER 600mm",
                    type = "OTW",
                    sdp = 762711L,
                    nrp = 900000L,
                    mrp = 900000L
                ),
                ProductEntity(
                    itemCode = "AAL-CHR-40518X",
                    description = "GLASS TOOTH BRUSH HOLDER",
                    type = "OTW",
                    sdp = 410000L,
                    nrp = 410000L,
                    mrp = 410000L
                ),
                ProductEntity(
                    itemCode = "AAL-CHR-40519X",
                    description = "LOTION DISPENSER",
                    type = "OTW",
                    sdp = 898305L,
                    nrp = 1060000L,
                    mrp = 1060000L
                ),
                ProductEntity(
                    itemCode = "AAL-CHR-40520X",
                    description = "TWIN TOWEL HOLDER",
                    type = "OTW",
                    sdp = 669491L,
                    nrp = 790000L,
                    mrp = 790000L
                ),
                ProductEntity(
                    itemCode = "AAL-CHR-40521X",
                    description = "TOWEL RING",
                    type = "OTW",
                    sdp = 432203L,
                    nrp = 510000L,
                    mrp = 510000L
                )
            )
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "prices.db"
                )
                    .addCallback(AppDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
