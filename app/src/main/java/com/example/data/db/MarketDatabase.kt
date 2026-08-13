package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.CategoryDao
import com.example.data.dao.ItemDao
import com.example.data.dao.ShoppingTripDao
import com.example.data.dao.TripItemDao
import com.example.data.entity.CategoryEntity
import com.example.data.entity.ItemEntity
import com.example.data.entity.ShoppingTripEntity
import com.example.data.entity.TripItemEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        CategoryEntity::class,
        ItemEntity::class,
        ShoppingTripEntity::class,
        TripItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MarketDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun itemDao(): ItemDao
    abstract fun shoppingTripDao(): ShoppingTripDao
    abstract fun tripItemDao(): TripItemDao

    companion object {
        @Volatile
        private var INSTANCE: MarketDatabase? = null

        fun getDatabase(context: Context): MarketDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MarketDatabase::class.java,
                    "market_budget_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        prepopulateCategories(database.categoryDao())
                    }
                }
            }

            suspend fun prepopulateCategories(categoryDao: CategoryDao) {
                val defaultCategories = listOf(
                    CategoryEntity(name = "Vegetables", iconName = "vegetables"),
                    CategoryEntity(name = "Meat", iconName = "meat"),
                    CategoryEntity(name = "Fish", iconName = "fish"),
                    CategoryEntity(name = "Chicken", iconName = "chicken"),
                    CategoryEntity(name = "Transport", iconName = "transport"),
                    CategoryEntity(name = "Spices", iconName = "spices")
                )
                categoryDao.insertCategories(defaultCategories)
            }
        }
    }
}
