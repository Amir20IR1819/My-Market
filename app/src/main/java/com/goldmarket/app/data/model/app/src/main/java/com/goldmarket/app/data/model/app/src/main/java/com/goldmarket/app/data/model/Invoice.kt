package com.goldmarket.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val invoiceNumber: String,
    val customerName: String? = null,
    val totalAmount: Long = 0,
    val discount: Long = 0,
    val finalAmount: Long = 0,
    val freeAmount: Long = 0,           // مبلغ آزاد
    val isPaid: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
