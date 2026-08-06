package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PackageEntity
import com.example.ui.LogisticsViewModel
import com.example.ui.components.DeliveryStatusChip
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900

@Composable
fun TrackingScreen(
    viewModel: LogisticsViewModel,
    pkg: PackageEntity?,
    onOpenRiderChat: () -> Unit
) {
    var showRiderProfileModal by remember { mutableStateOf(false) }
    var showPackageInfoModal by remember { mutableStateOf(false) }

    val currentPackage = pkg ?: PackageEntity(
        id = "pkg_1",
        trackingNumber = "R-7458-4567-4434-5854",
        userId = "user_ken",
        userName = "Ken Nwaeze",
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
        totalFee = 3000.0,
        paymentMethod = "WALLET"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Track Package",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Live Simulated GPS Route Map Canvas
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    // Background map grid gridlines
                    for (i in 0..10) {
                        drawLine(
                            color = Color(0xFFE2E8F0),
                            start = Offset(i * width / 10f, 0f),
                            end = Offset(i * width / 10f, height),
                            strokeWidth = 1f
                        )
                        drawLine(
                            color = Color(0xFFE2E8F0),
                            start = Offset(0f, i * height / 10f),
                            end = Offset(width, i * height / 10f),
                            strokeWidth = 1f
                        )
                    }

                    // Route path line
                    val p1 = Offset(width * 0.2f, height * 0.75f)
                    val p2 = Offset(width * 0.5f, height * 0.4f)
                    val p3 = Offset(width * 0.8f, height * 0.25f)

                    drawLine(
                        color = BluePrimary,
                        start = p1,
                        end = p2,
                        strokeWidth = 6f
                    )
                    drawLine(
                        color = BluePrimary.copy(alpha = 0.4f),
                        start = p2,
                        end = p3,
                        strokeWidth = 6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                    )

                    // Origin pin
                    drawCircle(color = GreenSuccess, radius = 12f, center = p1)
                    drawCircle(color = Color.White, radius = 5f, center = p1)

                    // Rider current position pin
                    drawCircle(color = BluePrimary, radius = 20f, center = p2)
                    drawCircle(color = Color.White, radius = 12f, center = p2)

                    // Destination pin
                    drawCircle(color = Color(0xFFEF4444), radius = 12f, center = p3)
                }

                // Map Overlay Label
                Surface(
                    color = Color.White.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopStart)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Live GPS Tracking Active", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Package Tracking Status Timeline Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Tracking Number",
                            fontSize = 12.sp,
                            color = Slate500
                        )
                        Text(
                            text = currentPackage.trackingNumber,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )
                    }

                    DeliveryStatusChip(
                        status = currentPackage.status,
                        fontSize = 12.sp,
                        testTag = "tracking_status_chip"
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Package Status", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                Spacer(modifier = Modifier.height(14.dp))

                // Stepper Timeline
                TimelineStep(
                    title = "Course requested",
                    time = "July 7, 2026 08:00am",
                    isCompleted = true,
                    isLast = false
                )
                TimelineStep(
                    title = "Package ready for delivery",
                    time = "July 7, 2026 08:50am",
                    isCompleted = true,
                    isLast = false
                )
                TimelineStep(
                    title = "Package in transit",
                    time = "July 7, 2026 10:00am",
                    isCompleted = currentPackage.status == "IN_TRANSIT" || currentPackage.status == "DELIVERED",
                    isLast = false
                )
                TimelineStep(
                    title = "Package delivered",
                    time = "July 7, 2026 10:30am",
                    isCompleted = currentPackage.status == "DELIVERED",
                    isLast = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { showPackageInfoModal = true },
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Text("Package Info", fontSize = 12.sp, color = Slate500)
                    }

                    Button(
                        onClick = { viewModel.openRatingDialogForPackage(currentPackage) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        modifier = Modifier.weight(1f).height(44.dp).testTag("rate_rider_button")
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rate Rider", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Rider Details Card
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showRiderProfileModal = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(BluePrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(30.dp))
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(currentPackage.riderName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(currentPackage.riderVehicle, fontSize = 12.sp, color = Slate500)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("4.9 (142 completed deliveries)", fontSize = 11.sp, color = Slate500)
                        }
                    }
                }

                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Slate500)
            }
        }
    }

    // RIDER PROFILE MODAL
    if (showRiderProfileModal) {
        AlertDialog(
            onDismissRequest = { showRiderProfileModal = false },
            confirmButton = {},
            dismissButton = {},
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(BluePrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(44.dp))
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(currentPackage.riderName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        repeat(5) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Car Model", fontSize = 11.sp, color = Slate500)
                            Text("Honda accord", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Registration", fontSize = 11.sp, color = Slate500)
                            Text("R-359-224G", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Gender", fontSize = 11.sp, color = Slate500)
                            Text("Male", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Customer Reviews", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.align(Alignment.Start))

                    Spacer(modifier = Modifier.height(8.dp))

                    ReviewItem("Mrs Bimbo", "Right on time", "5.0 ★")
                    ReviewItem("Gentle Jack", "Calls with update on location", "5.0 ★")

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                showRiderProfileModal = false
                                onOpenRiderChat()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                            modifier = Modifier.weight(1f).testTag("send_rider_message_btn")
                        ) {
                            Text("Message", fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                showRiderProfileModal = false
                                viewModel.openRatingDialogForPackage(currentPackage)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                            modifier = Modifier.weight(1f).testTag("modal_rate_rider_btn")
                        ) {
                            Text("Rate Rider", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { showRiderProfileModal = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Close", fontSize = 11.sp, color = Slate500)
                        }
                    }
                }
            }
        )
    }

    // PACKAGE INFO MODAL
    if (showPackageInfoModal) {
        AlertDialog(
            onDismissRequest = { showPackageInfoModal = false },
            confirmButton = {
                TextButton(onClick = { showPackageInfoModal = false }) {
                    Text("Close")
                }
            },
            title = { Text("Package Details", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Origin: ${currentPackage.originAddress}, ${currentPackage.originState}")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Destination: ${currentPackage.destAddress}, ${currentPackage.destState}")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Items: ${currentPackage.packageItems}")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Weight: ${currentPackage.weightKg} kg")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Total Charge: ₦${currentPackage.totalFee}")
                }
            }
        )
    }
}

@Composable
fun TimelineStep(title: String, time: String, isCompleted: Boolean, isLast: Boolean) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) BluePrimary else Slate500.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(36.dp)
                        .background(if (isCompleted) BluePrimary else Slate500.copy(alpha = 0.3f))
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = if (isCompleted) Slate900 else Slate500)
            Text(time, fontSize = 11.sp, color = Slate500)
        }
    }
}

@Composable
fun ReviewItem(author: String, comment: String, rating: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Text(author.take(1), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(author, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(comment, fontSize = 11.sp, color = Slate500)
            }
        }
        Text(rating, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
    }
}
