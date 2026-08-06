package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DeliveryLogDoc
import com.example.data.PackageEntity
import com.example.ui.LogisticsViewModel
import com.example.ui.components.DeliveryStatusChip
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * DeliveryMapScreen displays a interactive map interface placeholder (Google Maps integration preview)
 * to show real-time delivery progress and live location updates based on Firestore delivery logs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryMapScreen(
    viewModel: LogisticsViewModel? = null,
    selectedPackage: PackageEntity? = null,
    deliveryLogs: List<DeliveryLogDoc> = emptyList(),
    onBackClick: (() -> Unit)? = null
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("ALL") }

    // Fallback sample delivery log data if none provided
    val activeLogs = remember(deliveryLogs) {
        if (deliveryLogs.isNotEmpty()) {
            deliveryLogs
        } else {
            listOf(
                DeliveryLogDoc(
                    logId = "log_101",
                    packageId = selectedPackage?.id ?: "pkg_101",
                    trackingNumber = selectedPackage?.trackingNumber ?: "R-7458-4567-4434",
                    userName = "Ken Nwaeze",
                    riderName = "Chinoso James",
                    originAddress = selectedPackage?.originAddress ?: "Mbraugba, Ovom Amaa Asaa",
                    destAddress = selectedPackage?.destAddress ?: "19 Ademola Alabi close, Lagos",
                    status = "IN_TRANSIT",
                    statusNote = "Driver is on the way with package (Lagos Express Route)",
                    updatedAtTimestamp = System.currentTimeMillis() - 15 * 60 * 1000
                ),
                DeliveryLogDoc(
                    logId = "log_100",
                    packageId = selectedPackage?.id ?: "pkg_101",
                    trackingNumber = selectedPackage?.trackingNumber ?: "R-7458-4567-4434",
                    userName = "Ken Nwaeze",
                    riderName = "Chinoso James",
                    originAddress = selectedPackage?.originAddress ?: "Mbraugba, Ovom Amaa Asaa",
                    destAddress = selectedPackage?.destAddress ?: "19 Ademola Alabi close, Lagos",
                    status = "PICKED_UP",
                    statusNote = "Package picked up at hub center",
                    updatedAtTimestamp = System.currentTimeMillis() - 45 * 60 * 1000
                ),
                DeliveryLogDoc(
                    logId = "log_099",
                    packageId = selectedPackage?.id ?: "pkg_101",
                    trackingNumber = selectedPackage?.trackingNumber ?: "R-7458-4567-4434",
                    userName = "Ken Nwaeze",
                    riderName = "Chinoso James",
                    originAddress = selectedPackage?.originAddress ?: "Mbraugba, Ovom Amaa Asaa",
                    destAddress = selectedPackage?.destAddress ?: "19 Ademola Alabi close, Lagos",
                    status = "REQUESTED",
                    statusNote = "Delivery request submitted & assigned to rider",
                    updatedAtTimestamp = System.currentTimeMillis() - 90 * 60 * 1000
                )
            )
        }
    }

    val latestLog = activeLogs.firstOrNull() ?: DeliveryLogDoc()
    val currentStatus = latestLog.status.ifBlank { "IN_TRANSIT" }

    // Pulsing animation for active GPS indicator
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    // Animated rider progress along the route (0.0f to 1.0f)
    val progressAnim by animateFloatAsState(
        targetValue = when (currentStatus) {
            "REQUESTED" -> 0.1f
            "PICKED_UP" -> 0.35f
            "IN_TRANSIT" -> 0.70f
            "DELIVERED" -> 1.0f
            else -> 0.5f
        },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "progressAnim"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("delivery_map_screen")
    ) {
        // TOP APP BAR
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("map_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                } else {
                    Icon(
                        Icons.Default.Map,
                        contentDescription = null,
                        tint = BluePrimary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Real-Time Delivery Map",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Firestore Sync • Live GPS Progress",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }

                Surface(
                    color = GreenSuccess.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(GreenSuccess)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("LIVE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GreenSuccess)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // GOOGLE MAPS PLACEHOLDER CANVAS CONTAINER
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .testTag("google_maps_canvas_container")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Map Graphics Canvas
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Map terrain background texture
                            drawRect(color = Color(0xFFF1F5F9))

                            // Grid roads representation
                            val numLines = 12
                            for (i in 0..numLines) {
                                drawLine(
                                    color = Color(0xFFE2E8F0),
                                    start = Offset(i * w / numLines, 0f),
                                    end = Offset(i * w / numLines, h),
                                    strokeWidth = 2f
                                )
                                drawLine(
                                    color = Color(0xFFE2E8F0),
                                    start = Offset(0f, i * h / numLines),
                                    end = Offset(w, i * h / numLines),
                                    strokeWidth = 2f
                                )
                            }

                            // Secondary arterial street lines
                            drawLine(color = Color.White, start = Offset(0f, h * 0.35f), end = Offset(w, h * 0.35f), strokeWidth = 14f)
                            drawLine(color = Color.White, start = Offset(w * 0.45f, 0f), end = Offset(w * 0.45f, h), strokeWidth = 14f)

                            // Main Delivery Route Line (Polyline)
                            val startPoint = Offset(w * 0.15f, h * 0.75f)
                            val midPoint = Offset(w * 0.50f, h * 0.40f)
                            val endPoint = Offset(w * 0.85f, h * 0.20f)

                            // Traversed route
                            val currentRiderPoint = Offset(
                                startPoint.x + (endPoint.x - startPoint.x) * progressAnim,
                                startPoint.y + (endPoint.y - startPoint.y) * progressAnim
                            )

                            // Completed route segment (Solid Blue)
                            drawLine(
                                color = BluePrimary,
                                start = startPoint,
                                end = currentRiderPoint,
                                strokeWidth = 8f
                            )

                            // Remaining route segment (Dashed Blue)
                            drawLine(
                                color = BluePrimary.copy(alpha = 0.35f),
                                start = currentRiderPoint,
                                end = endPoint,
                                strokeWidth = 8f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 15f), 0f)
                            )

                            // Origin Marker (Green Pin)
                            drawCircle(color = GreenSuccess.copy(alpha = 0.3f), radius = 18f, center = startPoint)
                            drawCircle(color = GreenSuccess, radius = 12f, center = startPoint)
                            drawCircle(color = Color.White, radius = 5f, center = startPoint)

                            // Destination Marker (Red Pin)
                            val redColor = Color(0xFFEF4444)
                            drawCircle(color = redColor.copy(alpha = 0.3f), radius = 18f, center = endPoint)
                            drawCircle(color = redColor, radius = 12f, center = endPoint)
                            drawCircle(color = Color.White, radius = 5f, center = endPoint)

                            // Active Rider Marker (Pulsing Halo)
                            drawCircle(
                                color = BluePrimary.copy(alpha = pulseAlpha * 0.5f),
                                radius = 28f,
                                center = currentRiderPoint
                            )
                            drawCircle(color = BluePrimary, radius = 16f, center = currentRiderPoint)
                            drawCircle(color = Color.White, radius = 8f, center = currentRiderPoint)
                        }

                        // Top Map Banner: Google Maps API Integration Placeholder
                        Surface(
                            color = Color(0xDD0F172A),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .padding(12.dp)
                                .align(Alignment.TopStart)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Place,
                                    contentDescription = null,
                                    tint = Color(0xFF60A5FA),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Google Maps SDK Overlay • Live Vector Engine",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White
                                )
                            }
                        }

                        // Map Control Floating Buttons (Recenter / Zoom)
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FloatingActionButton(
                                onClick = { },
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = Slate900,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = "Recenter", modifier = Modifier.size(18.dp))
                            }
                            FloatingActionButton(
                                onClick = { },
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = Slate900,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Zoom In", modifier = Modifier.size(18.dp))
                            }
                        }

                        // Bottom Map Overlay - Live Route Summary
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                            shape = RoundedCornerShape(12.dp),
                            tonalElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                                .align(Alignment.BottomCenter)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(BluePrimary.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = latestLog.riderName.ifBlank { "Chinoso James" },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        DeliveryStatusChip(
                                            status = currentStatus,
                                            fontSize = 10.sp,
                                            iconSize = 12.dp
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Est. Arrival", fontSize = 10.sp, color = Slate500)
                                    Text("12 mins away", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GreenSuccess)
                                }
                            }
                        }
                    }
                }
            }

            // PACKAGE DETAILS & ADDRESS CARD
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Tracking Number", fontSize = 11.sp, color = Slate500)
                                Text(
                                    text = latestLog.trackingNumber.ifBlank { "R-7458-4567-4434" },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BluePrimary
                                )
                            }

                            DeliveryStatusChip(
                                status = currentStatus,
                                fontSize = 11.sp,
                                testTag = "map_status_chip"
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)

                        // Pickup Address
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.TripOrigin, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Pickup Origin", fontSize = 10.sp, color = Slate500)
                                Text(
                                    text = latestLog.originAddress.ifBlank { "Mbraugba, Ovom Amaa Asaa" },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Destination Address
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Delivery Destination", fontSize = 10.sp, color = Slate500)
                                Text(
                                    text = latestLog.destAddress.ifBlank { "19 Ademola Alabi close, Lagos" },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // FIRESTORE DELIVERY LOG HISTORY HEADER
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Firestore Status Logs (${activeLogs.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    TextButton(onClick = {
                        viewModel?.fetchDeliveryLogs(latestLog.packageId)
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sync Logs", fontSize = 12.sp)
                    }
                }
            }

            // DELIVERY LOG LIST ITEMS
            items(activeLogs) { logDoc ->
                DeliveryLogCardItem(log = logDoc)
            }
        }
    }
}

@Composable
fun DeliveryLogCardItem(log: DeliveryLogDoc) {
    val dateStr = remember(log.updatedAtTimestamp) {
        val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
        sdf.format(Date(log.updatedAtTimestamp))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DeliveryStatusChip(
                        status = log.status,
                        fontSize = 11.sp,
                        iconSize = 13.dp
                    )
                    Text(
                        text = dateStr,
                        fontSize = 10.sp,
                        color = Slate500
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = log.statusNote.ifBlank { "Status update logged in Firestore" },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (log.riderName.isNotBlank()) {
                    Text(
                        text = "Updated by rider: ${log.riderName}",
                        fontSize = 10.sp,
                        color = Slate500
                    )
                }
            }
        }
    }
}
