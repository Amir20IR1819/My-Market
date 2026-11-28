package com.goldmarket.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "invoice_items")
data class InvoiceItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val invoiceId: Long,
    val productId: Long,
    val productName: String,
    val quantity: Double = 1.0,
    val unitPrice: Long,
    val totalPrice: Long,
    val isWeighted: Boolean = false,
    val weight: Double? = null
)
