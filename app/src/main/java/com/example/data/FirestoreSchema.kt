package com.example.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.util.UUID

/**
 * Firestore Schema & Data Models for Logistics Application
 */

/**
 * Schema for Rider-Business Owner Real-Time Chat collection: `rider_chats`
 */
data class RiderChatMessageDoc(
    val messageId: String = UUID.randomUUID().toString(),
    val packageId: String = "pkg_1",
    val trackingNumber: String = "R-7458-4567-4434",
    val senderId: String = "",
    val senderName: String = "",
    val senderRole: String = "BUSINESS", // "BUSINESS" or "RIDER"
    val text: String = "",
    val orderSpecificsNote: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Schema for Delivery Status Logs collection: `delivery_logs`
 */
data class DeliveryLogDoc(
    val logId: String = "",
    val packageId: String = "",
    val trackingNumber: String = "",
    val userId: String = "",
    val userName: String = "",
    val riderId: String = "",
    val riderName: String = "",
    val originAddress: String = "",
    val destAddress: String = "",
    val status: String = "REQUESTED", // "REQUESTED", "PICKED_UP", "IN_TRANSIT", "DELIVERED"
    val statusNote: String = "Status updated",
    val updatedAtTimestamp: Long = System.currentTimeMillis()
)

/**
 * Schema for Pricing Engine History collection: `pricing_history`
 */
data class PricingHistoryDoc(
    val historyId: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val packageId: String = "",
    val weightKg: Double = 0.0,
    val distanceKm: Double = 0.0,
    val pricePerKm: Double = 0.0,
    val isPeakHour: Boolean = false,
    val peakSurgeFee: Double = 0.0,
    val expressSurcharge: Double = 0.0,
    val baseBookingFee: Double = 800.0,
    val totalUpfrontFare: Double = 0.0,
    val calculatedAtTimestamp: Long = System.currentTimeMillis()
)

/**
 * Schema for User Profiles collection: `user_profiles`
 */
data class UserProfileDoc(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val role: String = "BUSINESS", // "BUSINESS", "RIDER", "ADMIN"
    val phone: String = "",
    val businessName: String = "",
    val vehicleType: String = "",
    val rcNumber: String = "",
    val walletBalance: Double = 0.0,
    val rating: Float = 5.0f,
    val completedDeliveries: Int = 0,
    val createdAtTimestamp: Long = System.currentTimeMillis(),
    val updatedAtTimestamp: Long = System.currentTimeMillis()
)

/**
 * Singleton repository managing Firestore database operations for delivery logs,
 * pricing history, and user profiles.
 */
object FirestoreRepository {

    private val db by lazy {
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }

    const val COLLECTION_DELIVERY_LOGS = "delivery_logs"
    const val COLLECTION_PRICING_HISTORY = "pricing_history"
    const val COLLECTION_USER_PROFILES = "user_profiles"
    const val COLLECTION_WALLET_TRANSACTIONS = "wallet_transactions"
    const val COLLECTION_RIDER_RATINGS = "rider_ratings"
    const val COLLECTION_SCHEDULED_DELIVERIES = "scheduled_deliveries"
    const val COLLECTION_RIDER_CHATS = "rider_chats"

    /**
     * Stores a new rider-business owner chat message in Firestore.
     */
    fun sendRiderChatMessage(msg: RiderChatMessageDoc, onComplete: ((Boolean) -> Unit)? = null) {
        val firestore = db ?: run {
            onComplete?.invoke(false)
            return
        }
        val docId = if (msg.messageId.isBlank()) UUID.randomUUID().toString() else msg.messageId
        firestore.collection(COLLECTION_RIDER_CHATS)
            .document(docId)
            .set(msg.copy(messageId = docId), SetOptions.merge())
            .addOnSuccessListener { onComplete?.invoke(true) }
            .addOnFailureListener { onComplete?.invoke(false) }
    }

    /**
     * Listens in real-time to messages for a specific order/package from Firestore `rider_chats`.
     */
    fun listenToRiderChat(packageId: String, onUpdate: (List<RiderChatMessageDoc>) -> Unit): com.google.firebase.firestore.ListenerRegistration? {
        val firestore = db ?: return null
        if (packageId.isBlank()) return null

        return firestore.collection(COLLECTION_RIDER_CHATS)
            .whereEqualTo("packageId", packageId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    return@addSnapshotListener
                }
                val messages = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(RiderChatMessageDoc::class.java)
                }.sortedBy { it.timestamp }
                onUpdate(messages)
            }
    }

    /**
     * Stores a new delivery log event in Firestore.
     */
    fun saveDeliveryLog(log: DeliveryLogDoc, onComplete: ((Boolean) -> Unit)? = null) {
        val firestore = db ?: run {
            onComplete?.invoke(false)
            return
        }
        val docId = if (log.logId.isBlank()) UUID.randomUUID().toString() else log.logId
        firestore.collection(COLLECTION_DELIVERY_LOGS)
            .document(docId)
            .set(log.copy(logId = docId), SetOptions.merge())
            .addOnSuccessListener { onComplete?.invoke(true) }
            .addOnFailureListener { onComplete?.invoke(false) }
    }

    /**
     * Stores a pricing calculation record in Firestore.
     */
    fun savePricingHistory(history: PricingHistoryDoc, onComplete: ((Boolean) -> Unit)? = null) {
        val firestore = db ?: run {
            onComplete?.invoke(false)
            return
        }
        val docId = if (history.historyId.isBlank()) UUID.randomUUID().toString() else history.historyId
        firestore.collection(COLLECTION_PRICING_HISTORY)
            .document(docId)
            .set(history.copy(historyId = docId), SetOptions.merge())
            .addOnSuccessListener { onComplete?.invoke(true) }
            .addOnFailureListener { onComplete?.invoke(false) }
    }

    /**
     * Saves or updates a user profile document in Firestore.
     */
    fun saveUserProfile(profile: UserProfileDoc, onComplete: ((Boolean) -> Unit)? = null) {
        val firestore = db ?: run {
            onComplete?.invoke(false)
            return
        }
        if (profile.uid.isBlank()) {
            onComplete?.invoke(false)
            return
        }
        firestore.collection(COLLECTION_USER_PROFILES)
            .document(profile.uid)
            .set(profile, SetOptions.merge())
            .addOnSuccessListener { onComplete?.invoke(true) }
            .addOnFailureListener { onComplete?.invoke(false) }
    }

    /**
     * Fetches user profile data from Firestore.
     */
    fun fetchUserProfile(uid: String, onResult: (UserProfileDoc?) -> Unit) {
        val firestore = db ?: run {
            onResult(null)
            return
        }
        firestore.collection(COLLECTION_USER_PROFILES)
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    onResult(doc.toObject(UserProfileDoc::class.java))
                } else {
                    onResult(null)
                }
            }
            .addOnFailureListener { onResult(null) }
    }

    /**
     * Updates only the wallet balance field for a user in Firestore.
     */
    fun updateUserWalletBalance(uid: String, newBalance: Double, onComplete: ((Boolean) -> Unit)? = null) {
        val firestore = db ?: run {
            onComplete?.invoke(false)
            return
        }
        if (uid.isBlank()) {
            onComplete?.invoke(false)
            return
        }
        firestore.collection(COLLECTION_USER_PROFILES)
            .document(uid)
            .update("walletBalance", newBalance, "updatedAtTimestamp", System.currentTimeMillis())
            .addOnSuccessListener { onComplete?.invoke(true) }
            .addOnFailureListener { onComplete?.invoke(false) }
    }

    /**
     * Saves a new wallet transaction document in Firestore.
     */
    fun saveWalletTransaction(transaction: WalletTransactionDoc, onComplete: ((Boolean) -> Unit)? = null) {
        val firestore = db ?: run {
            onComplete?.invoke(false)
            return
        }
        val docId = if (transaction.transactionId.isBlank()) UUID.randomUUID().toString() else transaction.transactionId
        firestore.collection(COLLECTION_WALLET_TRANSACTIONS)
            .document(docId)
            .set(transaction.copy(transactionId = docId), SetOptions.merge())
            .addOnSuccessListener { onComplete?.invoke(true) }
            .addOnFailureListener { onComplete?.invoke(false) }
    }

    /**
     * Fetches transaction history for a specific user from Firestore.
     */
    fun fetchUserTransactions(userId: String, onResult: (List<WalletTransactionDoc>) -> Unit) {
        val firestore = db ?: run {
            onResult(emptyList())
            return
        }
        if (userId.isBlank()) {
            onResult(emptyList())
            return
        }
        firestore.collection(COLLECTION_WALLET_TRANSACTIONS)
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val transactions = querySnapshot.documents.mapNotNull { doc ->
                    doc.toObject(WalletTransactionDoc::class.java)
                }.sortedByDescending { it.timestamp }
                onResult(transactions)
            }
            .addOnFailureListener {
                onResult(emptyList())
            }
    }

    /**
     * Stores a rider rating document in Firestore `rider_ratings` collection
     * and updates the rider's average rating in `user_profiles`.
     */
    fun saveRiderRating(rating: RiderRatingDoc, onComplete: ((Boolean) -> Unit)? = null) {
        val firestore = db ?: run {
            onComplete?.invoke(false)
            return
        }
        val docId = if (rating.ratingId.isBlank()) UUID.randomUUID().toString() else rating.ratingId
        firestore.collection(COLLECTION_RIDER_RATINGS)
            .document(docId)
            .set(rating.copy(ratingId = docId), SetOptions.merge())
            .addOnSuccessListener {
                // Fetch existing rider ratings to recalculate average score
                if (rating.riderId.isNotBlank()) {
                    fetchRiderRatings(rating.riderId) { allRatings ->
                        if (allRatings.isNotEmpty()) {
                            val avgScore = allRatings.map { it.ratingStars }.average().toFloat()
                            firestore.collection(COLLECTION_USER_PROFILES)
                                .document(rating.riderId)
                                .update("rating", avgScore, "updatedAtTimestamp", System.currentTimeMillis())
                        }
                    }
                }
                onComplete?.invoke(true)
            }
            .addOnFailureListener { onComplete?.invoke(false) }
    }

    /**
     * Fetches all ratings submitted for a specific rider.
     */
    fun fetchRiderRatings(riderId: String, onResult: (List<RiderRatingDoc>) -> Unit) {
        val firestore = db ?: run {
            onResult(emptyList())
            return
        }
        if (riderId.isBlank()) {
            onResult(emptyList())
            return
        }
        firestore.collection(COLLECTION_RIDER_RATINGS)
            .whereEqualTo("riderId", riderId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val ratings = querySnapshot.documents.mapNotNull { doc ->
                    doc.toObject(RiderRatingDoc::class.java)
                }.sortedByDescending { it.timestamp }
                onResult(ratings)
            }
            .addOnFailureListener { onResult(emptyList()) }
    }

    /**
     * Stores a scheduled future delivery document in Firestore `scheduled_deliveries` collection
     * with status "PENDING_SCHEDULED".
     */
    fun saveScheduledDelivery(scheduledDoc: ScheduledDeliveryDoc, onComplete: ((Boolean) -> Unit)? = null) {
        val firestore = db ?: run {
            onComplete?.invoke(false)
            return
        }
        val docId = if (scheduledDoc.scheduledId.isBlank()) UUID.randomUUID().toString() else scheduledDoc.scheduledId
        firestore.collection(COLLECTION_SCHEDULED_DELIVERIES)
            .document(docId)
            .set(scheduledDoc.copy(scheduledId = docId, status = "PENDING_SCHEDULED"), SetOptions.merge())
            .addOnSuccessListener { onComplete?.invoke(true) }
            .addOnFailureListener { onComplete?.invoke(false) }
    }

    /**
     * Fetches all scheduled deliveries for a business from Firestore.
     */
    fun fetchScheduledDeliveries(businessId: String, onResult: (List<ScheduledDeliveryDoc>) -> Unit) {
        val firestore = db ?: run {
            onResult(emptyList())
            return
        }
        firestore.collection(COLLECTION_SCHEDULED_DELIVERIES)
            .whereEqualTo("businessId", businessId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val list = querySnapshot.documents.mapNotNull { doc ->
                    doc.toObject(ScheduledDeliveryDoc::class.java)
                }.sortedBy { it.scheduledTimestamp }
                onResult(list)
            }
            .addOnFailureListener { onResult(emptyList()) }
    }
}
