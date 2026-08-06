package com.example.data.repository

import com.example.data.*
import com.example.data.dao.*
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class LogisticsRepository(
    private val userDao: UserDao,
    private val packageDao: PackageDao,
    private val transactionDao: TransactionDao,
    private val apiLogDao: ApiLogDao
) {
    val allPackages: Flow<List<PackageEntity>> = packageDao.getAllPackages()
    val allApiLogs: Flow<List<ApiLogEntity>> = apiLogDao.getAllApiLogs()

    fun getPackagesForUser(userId: String): Flow<List<PackageEntity>> =
        packageDao.getPackagesByUser(userId)

    fun getPackagesForRider(riderId: String): Flow<List<PackageEntity>> =
        packageDao.getPackagesByRider(riderId)

    fun getTransactionsForUser(userId: String): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByUser(userId)

    fun getRiders(): Flow<List<UserEntity>> =
        userDao.getUsersByRole("RIDER")

    suspend fun getPackageByTracking(trackingNumber: String): Flow<PackageEntity?> =
        packageDao.getPackageByTrackingNumber(trackingNumber)

    suspend fun createPackage(pkg: PackageEntity) {
        packageDao.insertPackage(pkg)
        // Deduct balance from user wallet if payment is WALLET
        if (pkg.paymentMethod == "WALLET") {
            userDao.deductBalance(pkg.userId, pkg.totalFee)
            val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
            transactionDao.insertTransaction(
                TransactionEntity(
                    id = "tx_" + UUID.randomUUID().toString().take(8),
                    userId = pkg.userId,
                    title = "Delivery fee",
                    amount = -pkg.totalFee,
                    type = "DELIVERY_FEE",
                    dateString = dateStr
                )
            )
        }
        // Log API event for backend integration simulation
        val dateStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        apiLogDao.insertLog(
            ApiLogEntity(
                endpoint = "/api/v1/deliveries/create",
                method = "POST",
                statusCode = 201,
                payloadSnippet = """{"tracking":"${pkg.trackingNumber}","items":"${pkg.packageItems}"}""",
                responseSnippet = """{"status":"CREATED","id":"${pkg.id}"}""",
                timestampString = dateStr
            )
        )
    }

    suspend fun updatePackageStatus(packageId: String, newStatus: String) {
        packageDao.updatePackageStatus(packageId, newStatus)
        val dateStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        apiLogDao.insertLog(
            ApiLogEntity(
                endpoint = "/api/v1/webhooks/status_update",
                method = "POST",
                statusCode = 200,
                payloadSnippet = """{"id":"$packageId","status":"$newStatus"}""",
                responseSnippet = """{"status":"ACKNOWLEDGED"}""",
                timestampString = dateStr
            )
        )
    }

    suspend fun assignRider(packageId: String, riderId: String, riderName: String) {
        packageDao.assignRider(packageId, riderId, riderName)
    }

    suspend fun topUpWallet(userId: String, amount: Double) {
        userDao.topUpBalance(userId, amount)
        val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
        transactionDao.insertTransaction(
            TransactionEntity(
                id = "tx_" + UUID.randomUUID().toString().take(8),
                userId = userId,
                title = "Top up",
                amount = amount,
                type = "TOP_UP",
                dateString = dateStr
            )
        )
    }

    suspend fun registerUser(user: UserEntity) {
        userDao.insertUser(user)
    }

    suspend fun seedSampleDataIfEmpty() {
        if (packageDao.getPackageCount() == 0) {
            // Seed Users
            val userKen = UserEntity(
                id = "user_ken",
                fullName = "Ken Nwaeze",
                email = "nwaezeken@gmail.com",
                role = "BUSINESS",
                businessName = "Ken Tech Ventures",
                rcNumber = "RC-9485721",
                balance = 18712.00
            )
            val riderChinoso = UserEntity(
                id = "rider_1",
                fullName = "Chinoso James",
                email = "chinoso.james@rehomove.com",
                role = "RIDER",
                vehicleType = "Honda Accord (R-359-224G)",
                rating = 4.9f,
                completedDeliveries = 142
            )
            val riderJohn = UserEntity(
                id = "rider_2",
                fullName = "John Joshua",
                email = "john.joshua@rehomove.com",
                role = "RIDER",
                vehicleType = "TVS Motorcycle (KJA-882-XY)",
                rating = 4.8f,
                completedDeliveries = 98
            )
            val adminUser = UserEntity(
                id = "admin_1",
                fullName = "Admin Dispatch",
                email = "admin@rehomove.com",
                role = "ADMIN"
            )

            userDao.insertUser(userKen)
            userDao.insertUser(riderChinoso)
            userDao.insertUser(riderJohn)
            userDao.insertUser(adminUser)

            // Seed Packages matching the design screenshots
            val pkg1 = PackageEntity(
                id = "pkg_1",
                trackingNumber = "R-7458-4567-4434-5854",
                userId = "user_ken",
                userName = "Ken Nwaeze",
                userPhone = "+234 812 345 6789",
                riderId = "rider_1",
                riderName = "Chinoso James",
                riderPhone = "+234 603 6643 7265",
                riderVehicle = "Honda Accord (R-359-224G)",
                originAddress = "Mbraugba, Ovom Amaa Asaa",
                originState = "Abia state",
                originPhone = "+234 56543 96854",
                destAddress = "19 Ademola Alabi close",
                destState = "Lagos state",
                destPhone = "+234 70644 80655",
                packageItems = "Books ans stationary, Gami Ngwa",
                weightKg = 10.0,
                worthNgn = 25000.0,
                deliveryType = "INSTANT",
                status = "IN_TRANSIT",
                deliveryFee = 2500.0,
                instantFee = 300.0,
                taxServiceFee = 200.0,
                totalFee = 3000.0,
                paymentMethod = "WALLET"
            )

            val pkg2 = PackageEntity(
                id = "pkg_2",
                trackingNumber = "R-1029-3847-5610-9942",
                userId = "user_ken",
                userName = "Ken Nwaeze",
                userPhone = "+234 812 345 6789",
                riderId = "rider_2",
                riderName = "John Joshua",
                riderPhone = "+234 703 112 4490",
                riderVehicle = "TVS Motorcycle (KJA-882-XY)",
                originAddress = "Plot 12 Marina Road",
                originState = "Lagos state",
                originPhone = "+234 802 334 1122",
                destAddress = "45 Ikeja GRA Way",
                destState = "Lagos state",
                destPhone = "+234 803 554 9988",
                packageItems = "Electronic accessories & Cables",
                weightKg = 4.5,
                worthNgn = 45000.0,
                deliveryType = "SCHEDULED",
                scheduledTime = "Today, 4:00 PM",
                status = "REQUESTED",
                deliveryFee = 1800.0,
                instantFee = 0.0,
                taxServiceFee = 200.0,
                totalFee = 2000.0,
                paymentMethod = "CARD"
            )

            val pkg3 = PackageEntity(
                id = "pkg_3",
                trackingNumber = "R-9938-1123-8844-0012",
                userId = "user_ken",
                userName = "Ken Nwaeze",
                userPhone = "+234 812 345 6789",
                riderId = "rider_1",
                riderName = "Chinoso James",
                riderPhone = "+234 603 6643 7265",
                riderVehicle = "Honda Accord (R-359-224G)",
                originAddress = "Victoria Island Tech Hub",
                originState = "Lagos state",
                originPhone = "+234 801 000 3344",
                destAddress = "Lekki Phase 1, Admiralty Way",
                destState = "Lagos state",
                destPhone = "+234 809 111 2233",
                packageItems = "Office Documents & Hard drives",
                weightKg = 2.0,
                worthNgn = 120000.0,
                deliveryType = "INSTANT",
                status = "DELIVERED",
                deliveryFee = 3500.0,
                instantFee = 500.0,
                taxServiceFee = 200.0,
                totalFee = 4200.0,
                paymentMethod = "WALLET"
            )

            packageDao.insertPackage(pkg1)
            packageDao.insertPackage(pkg2)
            packageDao.insertPackage(pkg3)

            // Seed Transactions for Ken
            transactionDao.insertTransaction(
                TransactionEntity(
                    id = "tx_1",
                    userId = "user_ken",
                    title = "Delivery fee",
                    amount = -3000.0,
                    type = "DELIVERY_FEE",
                    dateString = "July 17, 2026"
                )
            )
            transactionDao.insertTransaction(
                TransactionEntity(
                    id = "tx_2",
                    userId = "user_ken",
                    title = "Top up",
                    amount = 15000.0,
                    type = "TOP_UP",
                    dateString = "July 19, 2026"
                )
            )
            transactionDao.insertTransaction(
                TransactionEntity(
                    id = "tx_3",
                    userId = "user_ken",
                    title = "Delivery fee",
                    amount = -4200.0,
                    type = "DELIVERY_FEE",
                    dateString = "July 24, 2026"
                )
            )
            transactionDao.insertTransaction(
                TransactionEntity(
                    id = "tx_4",
                    userId = "user_ken",
                    title = "Top up",
                    amount = 10000.0,
                    type = "TOP_UP",
                    dateString = "Aug 01, 2026"
                )
            )

            // Seed Api Logs for initial API monitor view
            apiLogDao.insertLog(
                ApiLogEntity(
                    endpoint = "/api/v1/deliveries/create",
                    method = "POST",
                    statusCode = 201,
                    payloadSnippet = """{"tracking":"R-7458-4567-4434-5854","weight":10.0}""",
                    responseSnippet = """{"status":"CREATED","id":"pkg_1"}""",
                    timestampString = "14:22:01"
                )
            )
            apiLogDao.insertLog(
                ApiLogEntity(
                    endpoint = "/api/v1/deliveries/R-7458-4567-4434-5854/track",
                    method = "GET",
                    statusCode = 200,
                    payloadSnippet = "{}",
                    responseSnippet = """{"status":"IN_TRANSIT","eta":"25 mins"}""",
                    timestampString = "14:25:40"
                )
            )
            apiLogDao.insertLog(
                ApiLogEntity(
                    endpoint = "/api/v1/webhooks/status_update",
                    method = "POST",
                    statusCode = 200,
                    payloadSnippet = """{"id":"pkg_1","status":"IN_TRANSIT"}""",
                    responseSnippet = """{"status":"ACKNOWLEDGED"}""",
                    timestampString = "14:30:12"
                )
            )
        }
    }
}
