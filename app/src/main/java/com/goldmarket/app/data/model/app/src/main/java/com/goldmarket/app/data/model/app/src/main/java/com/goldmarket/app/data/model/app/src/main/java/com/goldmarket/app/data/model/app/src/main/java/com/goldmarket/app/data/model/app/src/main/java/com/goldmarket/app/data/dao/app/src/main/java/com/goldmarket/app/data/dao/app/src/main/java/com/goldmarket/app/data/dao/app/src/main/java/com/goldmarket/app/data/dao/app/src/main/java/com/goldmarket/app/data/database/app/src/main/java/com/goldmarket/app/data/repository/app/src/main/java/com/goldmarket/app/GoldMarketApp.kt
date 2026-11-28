package com.goldmarket.app

import android.app.Application
import com.goldmarket.app.data.database.AppDatabase
import com.goldmarket.app.data.repository.AppRepository

class GoldMarketApp : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    
    val repository by lazy {
        AppRepository(
            productDao = database.productDao(),
            categoryDao = database.categoryDao(),
            invoiceDao = database.invoiceDao(),
            debtDao = database.debtDao()
        )
    }
}
