package com.example.data.dao

import androidx.room.*
import com.example.data.ApiLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ApiLogDao {
    @Query("SELECT * FROM api_logs ORDER BY id DESC")
    fun getAllApiLogs(): Flow<List<ApiLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ApiLogEntity)

    @Query("DELETE FROM api_logs")
    suspend fun clearLogs()
}
