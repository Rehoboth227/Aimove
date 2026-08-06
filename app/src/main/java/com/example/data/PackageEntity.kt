package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "packages")
data class PackageEntity(
    @PrimaryKey val id: String,
    val trackingNumber: String,
    val userId: String,
    val userName: String,
    val userPhone: String = "+234 812 345 6789",
    val riderId: String = "rider_1",
    val riderName: String = "Chinoso James",
    val riderPhone: String = "+234 603 6643 7265",
    val riderVehicle: String = "Honda Accord (R-359-224G)",
    val originAddress: String,
    val originState: String,
    val originPhone: String,
    val originNotes: String = "",
    val destAddress: String,
    val destState: String,
    val destPhone: String,
    val destNotes: String = "",
    val packageItems: String,
    val weightKg: Double,
    val worthNgn: Double,
    val deliveryType: String, // "INSTANT", "SCHEDULED"
    val scheduledTime: String = "",
    val status: String, // "REQUESTED", "PICKED_UP", "IN_TRANSIT", "DELIVERED"
    val deliveryFee: Double,
    val instantFee: Double = 300.0,
    val taxServiceFee: Double = 200.0,
    val totalFee: Double,
    val paymentMethod: String, // "WALLET", "CARD"
    val createdAtTimestamp: Long = System.currentTimeMillis()
)
