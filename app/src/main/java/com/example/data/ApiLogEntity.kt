package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "api_logs")
data class ApiLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val endpoint: String,
    val method: String, // "GET", "POST", "PUT"
    val statusCode: Int, // 200, 201, 400, 500
    val payloadSnippet: String,
    val responseSnippet: String,
    val timestampString: String
)
