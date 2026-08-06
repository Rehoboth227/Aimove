package com.example.data

import java.util.UUID

/**
 * Firestore data model for scheduled future deliveries.
 * Stored under `scheduled_deliveries` collection with status "PENDING_SCHEDULED".
 */
data class ScheduledDeliveryDoc(
    val scheduledId: String = UUID.randomUUID().toString(),
    val packageId: String = UUID.randomUUID().toString(),
    val trackingNumber: String = "SCH-${(1000..9999).random()}-${(1000..9999).random()}",
    val businessId: String = "biz_ken",
    val businessName: String = "Ken Logistics Ltd",
    val recipientName: String = "",
    val recipientPhone: String = "",
    val originAddress: String = "",
    val destAddress: String = "",
    val packageCategory: String = "Parcel / Package",
    val weightKg: Double = 2.5,
    val estimatedPrice: Double = 3500.0,
    val scheduledDate: String = "",
    val scheduledTime: String = "",
    val scheduledTimestamp: Long = System.currentTimeMillis() + 86400000,
    val status: String = "PENDING_SCHEDULED",
    val notes: String = "",
    val createdAtTimestamp: Long = System.currentTimeMillis()
)
