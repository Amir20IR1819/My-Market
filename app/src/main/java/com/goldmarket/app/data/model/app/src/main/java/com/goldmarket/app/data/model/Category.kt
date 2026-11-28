package com.goldmarket.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val color: String = "#FFD700", // رنگ طلایی پیش‌فرض
    val createdAt: Long = System.currentTimeMillis()
)
