package com.goldmarket.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val barcode: String? = null,
    val categoryId: Long? = null,
    val imagePath: String? = null,
    
    // قیمت‌ها (به تومان)
    val priceSingle: Long = 0,          // قیمت تکی
    val pricePack: Long = 0,            // قیمت بسته‌ای / پاکتی
    val isCigarette: Boolean = false,   // آیا سیگار است؟
    
    // کالای وزنی
    val isWeighted: Boolean = false,
    val pricePerKg: Long = 0,
    
    val stock: Double = 0.0,            // موجودی
    val minStock: Double = 0.0,         // حداقل موجودی برای هشدار
    
    val isPriceUpdated: Boolean = false, // آیا قیمت اخیراً تغییر کرده؟
    
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
