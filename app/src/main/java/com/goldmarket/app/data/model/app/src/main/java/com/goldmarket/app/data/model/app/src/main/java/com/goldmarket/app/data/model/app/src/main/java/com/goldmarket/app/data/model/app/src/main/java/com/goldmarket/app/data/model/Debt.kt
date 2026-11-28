package com.goldmarket.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "debts")
data class Debt(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val customerName: String,
    val amount: Long,
    val description: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val settlementDate: Long? = null,   // تاریخ تسویه
    val isSettled: Boolean = false
)
