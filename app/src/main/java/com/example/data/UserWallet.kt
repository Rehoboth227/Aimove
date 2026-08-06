package com.example.data

import java.util.UUID

/**
 * Represents a user's wallet state including current balance and transaction summary.
 */
data class UserWallet(
    val userId: String = "",
    val balance: Double = 0.0,
    val currency: String = "NGN",
    val recentTransactions: List<WalletTransactionDoc> = emptyList(),
    val lastUpdatedTimestamp: Long = System.currentTimeMillis()
)

/**
 * Firestore document schema for individual wallet transactions in `wallet_transactions` collection.
 */
data class WalletTransactionDoc(
    val transactionId: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val title: String = "",
    val amount: Double = 0.0,
    val type: String = "TOP_UP", // "TOP_UP", "DELIVERY_FEE", "REFUND", "PAYOUT"
    val status: String = "COMPLETED",
    val dateString: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
