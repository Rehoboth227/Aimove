package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val amount: Double,
    val type: String, // "TOP_UP", "DELIVERY_FEE", "PAYOUT"
    val dateString: String,
    val timestamp: Long = System.currentTimeMillis()
)
