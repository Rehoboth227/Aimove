package com.example.data.dao

import androidx.room.*
import com.example.data.PackageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PackageDao {
    @Query("SELECT * FROM packages ORDER BY createdAtTimestamp DESC")
    fun getAllPackages(): Flow<List<PackageEntity>>

    @Query("SELECT * FROM packages WHERE userId = :userId ORDER BY createdAtTimestamp DESC")
    fun getPackagesByUser(userId: String): Flow<List<PackageEntity>>

    @Query("SELECT * FROM packages WHERE riderId = :riderId ORDER BY createdAtTimestamp DESC")
    fun getPackagesByRider(riderId: String): Flow<List<PackageEntity>>

    @Query("SELECT * FROM packages WHERE id = :id LIMIT 1")
    fun getPackageById(id: String): Flow<PackageEntity?>

    @Query("SELECT * FROM packages WHERE trackingNumber = :trackingNumber LIMIT 1")
    fun getPackageByTrackingNumber(trackingNumber: String): Flow<PackageEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackage(pkg: PackageEntity)

    @Update
    suspend fun updatePackage(pkg: PackageEntity)

    @Query("UPDATE packages SET status = :status WHERE id = :packageId")
    suspend fun updatePackageStatus(packageId: String, status: String)

    @Query("UPDATE packages SET riderId = :riderId, riderName = :riderName WHERE id = :packageId")
    suspend fun assignRider(packageId: String, riderId: String, riderName: String)

    @Query("SELECT COUNT(*) FROM packages")
    suspend fun getPackageCount(): Int
}
