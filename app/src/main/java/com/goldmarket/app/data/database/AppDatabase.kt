package com.goldmarket.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.goldmarket.app.data.dao.CategoryDao
import com.goldmarket.app.data.dao.DebtDao
import com.goldmarket.app.data.dao.InvoiceDao
import com.goldmarket.app.data.dao.ProductDao
import com.goldmarket.app.data.model.Category
import com.goldmarket.app.data.model.Debt
import com.goldmarket.app.data.model.Invoice
import com.goldmarket.app.data.model.InvoiceItem
import com.goldmarket.app.data.model.Product

@Database(
    entities = [
        Product::class,
        Category::class,
        Invoice::class,
        InvoiceItem::class,
        Debt::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun categoryDao(): CategoryDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun debtDao(): DebtDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gold_market_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
