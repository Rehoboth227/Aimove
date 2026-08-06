package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RiderRatingDoc
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * RiderRatingDialog allows business owners to rate riders upon delivery completion
 * and submit structured feedback and stars to Firestore.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RiderRatingDialog(
    packageId: String = "",
    trackingNumber: String = "R-7458-4567-4434",
    riderId: String = "rider_chinoso",
    riderName: String = "Chinoso James",
    riderVehicle: String = "Honda Dispatch Bike (LND-452-XY)",
    businessId: String = "biz_ken",
    businessName: String = "Ken Logistics Ltd",
    onDismissRequest: () -> Unit,
    onSubmitRating: (RiderRatingDoc) -> Unit
) {
    var ratingStars by remember { mutableFloatStateOf(5.0f) }
    var commentText by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf("On Time", "Careful Handling", "Polite Behavior")) }
    var isSubmitting by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }

    val presetFeedbackTags = listOf(
        "On Time",
        "Careful Handling",
        "Polite Behavior",
        "Great Communication",
        "Speedy Delivery",
        "Professional Attire"
    )

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(
                onClick = {
                    isSubmitting = true
                    val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
                    val newRatingDoc = RiderRatingDoc(
                        packageId = packageId,
                        trackingNumber = trackingNumber,
                        businessId = businessId,
                        businessName = businessName,
                        riderId = riderId,
                        riderName = riderName,
                        ratingStars = ratingStars,
                        feedbackTags = selectedTags.toList(),
                        comment = commentText.trim(),
                        timestamp = System.currentTimeMillis(),
                        formattedDate = sdf.format(Date())
                    )
                    onSubmitRating(newRatingDoc)
                    isSubmitting = false
                    isSuccess = true
                },
                enabled = !isSubmitting && !isSuccess,
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("submit_rating_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Saving to Firestore...", fontSize = 13.sp)
                } else if (isSuccess) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rating Submitted!", fontSize = 13.sp)
                } else {
                    Text("Submit Rating", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest,
                modifier = Modifier.testTag("dismiss_rating_button")
            ) {
                Text("Cancel", color = Slate500)
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Rate Your Rider", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Delivery Completed • $trackingNumber", fontSize = 11.sp, color = Slate500)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // RIDER PROFILE SUMMARY CARD
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BluePrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(24.dp))
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(riderName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(riderVehicle, fontSize = 11.sp, color = Slate500)
                        }
                    }
                }

                // STAR RATING PICKER
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when (ratingStars.toInt()) {
                            5 -> "⭐⭐⭐⭐⭐ Outstanding Service!"
                            4 -> "⭐⭐⭐⭐ Very Good Delivery"
                            3 -> "⭐⭐⭐ Satisfactory Experience"
                            2 -> "⭐⭐ Needs Improvement"
                            else -> "⭐ Unsatisfactory Delivery"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BluePrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    InteractiveStarBar(
                        rating = ratingStars,
                        onRatingChanged = { ratingStars = it }
                    )
                }

                // FEEDBACK TAG CHIPS (FLOW ROW)
                Column {
                    Text("What went well?", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate900)
                    Spacer(modifier = Modifier.height(6.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        presetFeedbackTags.forEach { tag ->
                            val isSelected = selectedTags.contains(tag)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedTags = if (isSelected) selectedTags - tag else selectedTags + tag
                                },
                                label = { Text(tag, fontSize = 11.sp) },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp)) }
                                } else null,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("tag_chip_$tag")
                            )
                        }
                    }
                }

                // COMMENT FIELD
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    label = { Text("Additional Feedback (Optional)", fontSize = 12.sp) },
                    placeholder = { Text("Write a quick note for the dispatch manager...", fontSize = 11.sp) },
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rating_comment_input")
                )
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}

/**
 * Interactive 5-star rating bar component.
 */
@Composable
fun InteractiveStarBar(
    rating: Float,
    onRatingChanged: (Float) -> Unit,
    maxStars: Int = 5,
    starSize: Int = 36
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            val starRating = i.toFloat()
            val isFilled = rating >= starRating
            val scale by animateFloatAsState(
                targetValue = if (isFilled) 1.15f else 1.0f,
                animationSpec = spring(stiffness = 300f),
                label = "starScale"
            )

            Icon(
                imageVector = if (isFilled) Icons.Default.Star else Icons.Outlined.Star,
                contentDescription = "Star $i",
                tint = if (isFilled) Color(0xFFF59E0B) else Color(0xFFCBD5E1),
                modifier = Modifier
                    .size(starSize.dp)
                    .scale(scale)
                    .clickable { onRatingChanged(starRating) }
                    .testTag("star_button_$i")
            )
        }
    }
}

/**
 * Displays a summary card of rider ratings and reviews.
 */
@Composable
fun RiderRatingSummaryCard(
    averageRating: Float = 4.8f,
    totalRatingsCount: Int = 24,
    recentRatings: List<RiderRatingDoc> = emptyList()
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Rider Rating Score", fontSize = 12.sp, color = Slate500)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "%.1f".format(averageRating),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BluePrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(22.dp))
                    }
                }

                Surface(
                    color = BluePrimary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "$totalRatingsCount Business Reviews",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BluePrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (recentRatings.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                Text("Latest Feedback from Businesses", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(8.dp))

                recentRatings.take(3).forEach { ratingDoc ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = ratingDoc.businessName.ifBlank { "Business Owner" },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = ratingDoc.formattedDate,
                                    fontSize = 10.sp,
                                    color = Slate500
                                )
                            }
                            if (ratingDoc.feedbackTags.isNotEmpty()) {
                                Text(
                                    text = ratingDoc.feedbackTags.joinToString(" • "),
                                    fontSize = 11.sp,
                                    color = BluePrimary
                                )
                            }
                            if (ratingDoc.comment.isNotBlank()) {
                                Text(
                                    text = "\"${ratingDoc.comment}\"",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
