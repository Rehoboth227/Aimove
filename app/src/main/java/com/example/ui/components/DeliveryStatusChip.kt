package com.example.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.GreenSuccess

/**
 * Data representation for status visual attributes
 */
data class StatusVisuals(
    val label: String,
    val containerColor: Color,
    val contentColor: Color,
    val icon: ImageVector
)

/**
 * Reusable color-coded visual status indicator component (chips) that dynamically
 * reflects Firestore delivery states like 'Pending', 'In-Transit', 'Delivered', 'Cancelled', etc.
 */
@Composable
fun DeliveryStatusChip(
    status: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 11.sp,
    iconSize: Dp = 14.dp,
    showIcon: Boolean = true,
    testTag: String? = null
) {
    val visuals = getStatusVisuals(status)

    val chipModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    Surface(
        color = visuals.containerColor,
        shape = RoundedCornerShape(12.dp),
        modifier = chipModifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showIcon) {
                Icon(
                    imageVector = visuals.icon,
                    contentDescription = visuals.label,
                    tint = visuals.contentColor,
                    modifier = Modifier.size(iconSize)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }

            Text(
                text = visuals.label,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                color = visuals.contentColor
            )
        }
    }
}

/**
 * Normalizes and maps raw Firestore status strings to distinct color-coded theme visuals.
 */
fun getStatusVisuals(rawStatus: String): StatusVisuals {
    val upper = rawStatus.uppercase().trim()
    return when {
        // DELIVERED / COMPLETED
        upper == "DELIVERED" || upper == "COMPLETED" -> {
            StatusVisuals(
                label = "Delivered",
                containerColor = GreenSuccess.copy(alpha = 0.15f),
                contentColor = Color(0xFF15803D), // Green 700
                icon = Icons.Default.CheckCircle
            )
        }

        // IN-TRANSIT / PICKED_UP
        upper == "IN_TRANSIT" || upper == "IN TRANSIT" || upper == "DISPATCHED" -> {
            StatusVisuals(
                label = "In-Transit",
                containerColor = BluePrimary.copy(alpha = 0.15f),
                contentColor = BluePrimary,
                icon = Icons.Default.LocalShipping
            )
        }

        upper == "PICKED_UP" || upper == "PICKED UP" -> {
            StatusVisuals(
                label = "Picked Up",
                containerColor = Color(0xFF3B82F6).copy(alpha = 0.15f),
                contentColor = Color(0xFF1D4ED8),
                icon = Icons.Default.Inventory2
            )
        }

        // PENDING / REQUESTED / SCHEDULED
        upper == "PENDING_SCHEDULED" || upper == "SCHEDULED" -> {
            StatusVisuals(
                label = "Pending Scheduled",
                containerColor = Color(0xFFFEF3C7), // Amber 100
                contentColor = Color(0xFFB45309), // Amber 700
                icon = Icons.Default.Schedule
            )
        }

        upper == "PENDING" || upper == "REQUESTED" -> {
            StatusVisuals(
                label = "Pending",
                containerColor = Color(0xFFFEF3C7),
                contentColor = Color(0xFFD97706),
                icon = Icons.Default.HourglassTop
            )
        }

        // CANCELLED / FAILED / REJECTED
        upper == "CANCELLED" || upper == "CANCELED" || upper == "FAILED" || upper == "REJECTED" -> {
            StatusVisuals(
                label = "Cancelled",
                containerColor = Color(0xFFFEE2E2), // Red 100
                contentColor = Color(0xFFDC2626), // Red 600
                icon = Icons.Default.Cancel
            )
        }

        // DEFAULT FALLBACK
        else -> {
            val formatted = upper.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
            StatusVisuals(
                label = if (formatted.isBlank()) "Pending" else formatted,
                containerColor = Color(0xFFF1F5F9),
                contentColor = Color(0xFF475569),
                icon = Icons.Default.PendingActions
            )
        }
    }
}
