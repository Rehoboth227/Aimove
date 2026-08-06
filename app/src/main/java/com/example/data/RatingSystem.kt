package com.example.data

import java.util.UUID

/**
 * Data model for rider ratings submitted by business owners upon delivery completion.
 * Stored in Firestore under the `rider_ratings` collection.
 */
data class RiderRatingDoc(
    val ratingId: String = UUID.randomUUID().toString(),
    val packageId: String = "",
    val trackingNumber: String = "",
    val businessId: String = "",
    val businessName: String = "",
    val riderId: String = "",
    val riderName: String = "",
    val ratingStars: Float = 5.0f,
    val feedbackTags: List<String> = emptyList(),
    val comment: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val formattedDate: String = ""
)

/**
 * Represents aggregated rating summary statistics for a rider.
 */
data class RiderRatingSummary(
    val riderId: String = "",
    val riderName: String = "",
    val averageRating: Float = 5.0f,
    val totalRatingsCount: Int = 0,
    val fiveStarCount: Int = 0,
    val fourStarCount: Int = 0,
    val threeStarCount: Int = 0,
    val twoStarCount: Int = 0,
    val oneStarCount: Int = 0,
    val recentReviews: List<RiderRatingDoc> = emptyList()
)
