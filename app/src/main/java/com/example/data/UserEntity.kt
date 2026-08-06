package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val role: String, // "BUSINESS", "RIDER", "ADMIN"
    val vehicleType: String = "",
    val businessName: String = "",
    val rcNumber: String = "",
    val password: String = "123456",
    val balance: Double = 18712.00,
    val rating: Float = 4.9f,
    val completedDeliveries: Int = 124,
    val isOnline: Boolean = true
)
