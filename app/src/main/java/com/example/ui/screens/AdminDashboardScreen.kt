package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ApiLogEntity
import com.example.data.PackageEntity
import com.example.ui.AdminTab
import com.example.ui.LogisticsViewModel
import com.example.ui.RiderAdminModel
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900

@Composable
fun AdminDashboardScreen(
    viewModel: LogisticsViewModel,
    adminTab: AdminTab,
    packages: List<PackageEntity>,
    apiLogs: List<ApiLogEntity>,
    onSelectAdminTab: (AdminTab) -> Unit
) {
    val pinpointedRider by viewModel.pinpointedRider.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        // Admin Header with Log Out Action
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "REHOMOVE Admin Control",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Real-time Operations, Riders & API Control",
                    fontSize = 12.sp,
                    color = Slate500
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = Slate900,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "ADMIN PORTAL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Log Out Button for Admin
                IconButton(
                    onClick = { viewModel.adminLogout() },
                    modifier = Modifier.testTag("admin_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Logout,
                        contentDescription = "Log Out",
                        tint = Color(0xFFEF4444)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Admin Tab Selector Bar (4 Tabs: Deliveries, Riders, Reports, API System)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF1F5F9))
                .padding(4.dp)
        ) {
            AdminTabItem(
                title = "Deliveries",
                isSelected = (adminTab == AdminTab.DELIVERIES_MONITOR),
                modifier = Modifier.weight(1f),
                onClick = { onSelectAdminTab(AdminTab.DELIVERIES_MONITOR) }
            )
            AdminTabItem(
                title = "Riders",
                isSelected = (adminTab == AdminTab.RIDERS_MANAGEMENT),
                modifier = Modifier.weight(1f),
                onClick = { onSelectAdminTab(AdminTab.RIDERS_MANAGEMENT) }
            )
            AdminTabItem(
                title = "Reports",
                isSelected = (adminTab == AdminTab.REPORTS_ANALYTICS),
                modifier = Modifier.weight(1f),
                onClick = { onSelectAdminTab(AdminTab.REPORTS_ANALYTICS) }
            )
            AdminTabItem(
                title = "API System",
                isSelected = (adminTab == AdminTab.API_SYSTEM),
                modifier = Modifier.weight(1f),
                onClick = { onSelectAdminTab(AdminTab.API_SYSTEM) }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        when (adminTab) {
            AdminTab.DELIVERIES_MONITOR -> {
                AdminDeliveriesMonitor(viewModel, packages)
            }
            AdminTab.RIDERS_MANAGEMENT -> {
                AdminRidersManagement(viewModel)
            }
            AdminTab.REPORTS_ANALYTICS -> {
                AdminPerformanceReports(packages)
            }
            AdminTab.API_SYSTEM -> {
                AdminApiSystemSandbox(viewModel, apiLogs)
            }
        }
    }

    // PINPOINT LOCATION GPS DIALOG
    pinpointedRider?.let { rider ->
        PinpointRiderLocationDialog(
            rider = rider,
            onDismiss = { viewModel.pinpointRiderLocation(null) },
            onUpdateStatus = { riderId, newStatus, reason ->
                viewModel.updateRiderStatus(riderId, newStatus, reason)
            }
        )
    }
}

@Composable
fun AdminTabItem(title: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) BluePrimary else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else Slate500
        )
    }
}

@Composable
fun AdminDeliveriesMonitor(viewModel: LogisticsViewModel, packages: List<PackageEntity>) {
    var statusFilter by remember { mutableStateOf("ALL") }

    val filteredPackages = when (statusFilter) {
        "IN_TRANSIT" -> packages.filter { it.status == "IN_TRANSIT" }
        "REQUESTED" -> packages.filter { it.status == "REQUESTED" }
        "DELIVERED" -> packages.filter { it.status == "DELIVERED" }
        else -> packages
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Filter Chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("ALL", "IN_TRANSIT", "REQUESTED", "DELIVERED").forEach { f ->
                FilterChip(
                    selected = (statusFilter == f),
                    onClick = { statusFilter = f },
                    label = { Text(f, fontSize = 11.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(filteredPackages) { pkg ->
                AdminDeliveryRowCard(
                    pkg = pkg,
                    onUpdateStatus = { newStatus -> viewModel.updateDeliveryStatus(pkg.id, newStatus) },
                    onAssignRider = { rId, rName -> viewModel.assignRiderToPackage(pkg.id, rId, rName) }
                )
            }
        }
    }
}

@Composable
fun AdminDeliveryRowCard(
    pkg: PackageEntity,
    onUpdateStatus: (String) -> Unit,
    onAssignRider: (String, String) -> Unit
) {
    var showAssignModal by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(pkg.trackingNumber, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BluePrimary)
                Surface(
                    color = when (pkg.status) {
                        "DELIVERED" -> GreenSuccess.copy(alpha = 0.15f)
                        "IN_TRANSIT" -> BluePrimary.copy(alpha = 0.15f)
                        else -> Color(0xFFF59E0B).copy(alpha = 0.15f)
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        pkg.status,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (pkg.status) {
                            "DELIVERED" -> GreenSuccess
                            "IN_TRANSIT" -> BluePrimary
                            else -> Color(0xFFD97706)
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text("User: ${pkg.userName} (${pkg.userPhone})", fontSize = 12.sp)
            Text("Items: ${pkg.packageItems} (${pkg.weightKg}kg)", fontSize = 12.sp, color = Slate500)
            Text("Rider: ${pkg.riderName} (${pkg.riderPhone})", fontSize = 12.sp, color = Slate500)

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val nextStatus = when (pkg.status) {
                            "REQUESTED" -> "IN_TRANSIT"
                            "IN_TRANSIT" -> "DELIVERED"
                            else -> "REQUESTED"
                        }
                        onUpdateStatus(nextStatus)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    modifier = Modifier.weight(1f).height(36.dp)
                ) {
                    Text("Advance Status", fontSize = 11.sp)
                }

                OutlinedButton(
                    onClick = { showAssignModal = true },
                    modifier = Modifier.weight(1f).height(36.dp)
                ) {
                    Text("Assign Rider", fontSize = 11.sp, color = Slate500)
                }
            }
        }
    }

    if (showAssignModal) {
        AlertDialog(
            onDismissRequest = { showAssignModal = false },
            title = { Text("Assign Rider") },
            text = {
                Column {
                    Text("Select rider for shipment ${pkg.trackingNumber}:", fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = {
                        onAssignRider("rider_1", "Chinoso James")
                        showAssignModal = false
                    }) {
                        Text("Chinoso James (Honda Accord)")
                    }
                    TextButton(onClick = {
                        onAssignRider("rider_2", "John Joshua")
                        showAssignModal = false
                    }) {
                        Text("John Joshua (TVS Motorcycle)")
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
fun AdminPerformanceReports(packages: List<PackageEntity>) {
    var timeFrame by remember { mutableStateOf("THIS_WEEK") }
    val totalVolume = packages.size
    val totalRevenue = packages.sumOf { it.totalFee }
    val deliveredCount = packages.count { it.status == "DELIVERED" }
    val onTimeRate = if (totalVolume > 0) (deliveredCount.toFloat() / totalVolume * 100) else 98.4f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Date selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Real-Time Performance Metrics", fontWeight = FontWeight.Bold, fontSize = 15.sp)

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("TODAY", "THIS_WEEK", "MONTH").forEach { period ->
                    Surface(
                        color = if (timeFrame == period) BluePrimary else Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.clickable { timeFrame = period }
                    ) {
                        Text(
                            period.replace("_", " "),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (timeFrame == period) Color.White else Slate500,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2x2 Metric Cards Grid
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                title = "Total Deliveries",
                value = "$totalVolume",
                icon = Icons.Outlined.LocalShipping,
                color = BluePrimary,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "On-Time Rate",
                value = "${String.format("%.1f", onTimeRate)}%",
                icon = Icons.Outlined.Speed,
                color = GreenSuccess,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                title = "Total Revenue",
                value = "₦${totalRevenue.toInt()}",
                icon = Icons.Outlined.Payments,
                color = Color(0xFF8B5CF6),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Active Riders",
                value = "12 On Duty",
                icon = Icons.Outlined.DirectionsBike,
                color = Color(0xFFF59E0B),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Generated Detailed Performance Report Preview
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Generated Performance Report Summary", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Icon(Icons.Default.Download, contentDescription = "Export Report", tint = BluePrimary)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider()
                Spacer(modifier = Modifier.height(12.dp))

                ReportLine(label = "Platform SLA Compliance", value = "99.2%")
                ReportLine(label = "Average Pickup Duration", value = "14.2 mins")
                ReportLine(label = "Average Delivery Duration", value = "28.5 mins")
                ReportLine(label = "Failed / Disputed Deliveries", value = "0.0%")
                ReportLine(label = "Rider Payout Efficiency", value = "98.8%")

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = { },
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("export_pdf_report_btn")
                ) {
                    Text("Export Full PDF Performance Report", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, fontSize = 11.sp, color = Slate500)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Slate900)
        }
    }
}

@Composable
fun ReportLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = Slate500)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AdminApiSystemSandbox(viewModel: LogisticsViewModel, apiLogs: List<ApiLogEntity>) {
    var testEndpoint by remember { mutableStateOf("/api/v1/deliveries/create") }
    var testPayload by remember { mutableStateOf("""{"origin":"Lagos","dest":"Abuja","weight":5.0}""") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text("System API Integration & Webhooks", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("Embed REHOMOVE API directly within existing business infrastructure", fontSize = 12.sp, color = Slate500)

        Spacer(modifier = Modifier.height(16.dp))

        // API Key & Webhook Status Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("API Credentials", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Production Key: rehomove_live_sk_99a84b12c7x", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                Text("Webhook Endpoint: https://api.rehomove.com/v1/webhook", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Interactive API Tester Sandbox
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("API Request Executor / Sandbox", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = testEndpoint,
                    onValueChange = { testEndpoint = it },
                    label = { Text("Endpoint Path") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = testPayload,
                    onValueChange = { testPayload = it },
                    label = { Text("JSON Payload Body") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        viewModel.executeApiTestRequest(testEndpoint, "POST", testPayload)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    modifier = Modifier.fillMaxWidth().height(42.dp).testTag("execute_api_test_btn")
                ) {
                    Text("Execute API Request (POST)")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Real-time API Logs Feed
        Text("Real-Time System API Logs", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(10.dp))

        apiLogs.take(6).forEach { log ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${log.method} ${log.endpoint}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BluePrimary)
                        Text("${log.statusCode} OK", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = GreenSuccess)
                    }
                    Text("Payload: ${log.payloadSnippet}", fontSize = 11.sp, color = Slate500)
                    Text("Response: ${log.responseSnippet}", fontSize = 11.sp, color = Slate500)
                }
            }
        }
    }
}

@Composable
fun AdminRidersManagement(viewModel: LogisticsViewModel) {
    val riders by viewModel.adminRiders.collectAsStateWithLifecycle()
    var statusFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }

    var riderToManageStatus by remember { mutableStateOf<RiderAdminModel?>(null) }

    val filteredRiders = riders.filter { rider ->
        val matchesStatus = when (statusFilter) {
            "ACTIVE" -> rider.status == "ACTIVE"
            "SUSPENDED" -> rider.status == "SUSPENDED"
            "DEACTIVATED" -> rider.status == "DEACTIVATED"
            "TERMINATED" -> rider.status == "TERMINATED"
            else -> true
        }
        val matchesQuery = searchQuery.isBlank() ||
                rider.name.contains(searchQuery, ignoreCase = true) ||
                rider.plateNumber.contains(searchQuery, ignoreCase = true) ||
                rider.vehicleModel.contains(searchQuery, ignoreCase = true) ||
                rider.phone.contains(searchQuery, ignoreCase = true)

        matchesStatus && matchesQuery
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search & Filter Header
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search rider name, plate #, phone...", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Slate500) },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Slate500)
                    }
                }
            } else null,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_riders_input"),
            singleLine = true,
            shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Status Filter Chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            listOf("ALL", "ACTIVE", "SUSPENDED", "DEACTIVATED", "TERMINATED").forEach { status ->
                FilterChip(
                    selected = (statusFilter == status),
                    onClick = { statusFilter = status },
                    label = {
                        Text(
                            text = status,
                            fontSize = 11.sp,
                            fontWeight = if (statusFilter == status) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    modifier = Modifier.testTag("filter_rider_chip_$status")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredRiders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No riders found matching the specified criteria.",
                    color = Slate500,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filteredRiders) { rider ->
                    AdminRiderCard(
                        rider = rider,
                        onPinpointLocation = { viewModel.pinpointRiderLocation(rider) },
                        onManageStatus = { riderToManageStatus = rider }
                    )
                }
            }
        }
    }

    // MANAGE RIDER STATUS MODAL
    riderToManageStatus?.let { rider ->
        ManageRiderStatusDialog(
            rider = rider,
            onDismiss = { riderToManageStatus = null },
            onSaveStatus = { newStatus, reason ->
                viewModel.updateRiderStatus(rider.id, newStatus, reason)
                riderToManageStatus = null
            }
        )
    }
}

@Composable
fun AdminRiderCard(
    rider: RiderAdminModel,
    onPinpointLocation: () -> Unit,
    onManageStatus: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_rider_card_${rider.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Rider Name, Rating, Status Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BluePrimary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = rider.name.take(1),
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = rider.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${rider.rating} • ${rider.completedDeliveries} Trips",
                                fontSize = 11.sp,
                                color = Slate500
                            )
                        }
                    }
                }

                // Status Badge
                val (badgeBg, badgeFg) = when (rider.status) {
                    "ACTIVE" -> GreenSuccess.copy(alpha = 0.15f) to GreenSuccess
                    "SUSPENDED" -> Color(0xFFF59E0B).copy(alpha = 0.15f) to Color(0xFFD97706)
                    "DEACTIVATED" -> Color(0xFFEF4444).copy(alpha = 0.15f) to Color(0xFFDC2626)
                    else -> Color(0xFF881337).copy(alpha = 0.15f) to Color(0xFF881337)
                }

                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = rider.status,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Vehicle & Contact Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Vehicle: ${rider.vehicleModel}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text("Plate #: ${rider.plateNumber}", fontSize = 11.sp, color = Slate500)
                    Text("Phone: ${rider.phone}", fontSize = 11.sp, color = Slate500)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Current Location:", fontSize = 10.sp, color = Slate500)
                    Text(
                        text = rider.locationName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BluePrimary,
                        maxLines = 1
                    )
                    Text("Ping: ${rider.lastPing}", fontSize = 10.sp, color = Slate500)
                }
            }

            // Compliance Warnings Banner if flagged
            if (rider.complianceFlags.isNotEmpty() || rider.statusReason.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = Color(0xFFFEF2F2),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            if (rider.complianceFlags.isNotEmpty()) {
                                Text(
                                    text = "Flagged: ${rider.complianceFlags.joinToString(", ")}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF991B1B)
                                )
                            }
                            if (rider.statusReason.isNotBlank()) {
                                Text(
                                    text = "Reason: ${rider.statusReason}",
                                    fontSize = 10.sp,
                                    color = Color(0xFF7F1D1D)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons (Pinpoint GPS & Manage Status)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPinpointLocation,
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("pinpoint_rider_gps_btn_${rider.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.GpsFixed,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pinpoint GPS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onManageStatus,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("manage_rider_status_btn_${rider.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = Slate900,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Manage Status", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate900)
                }
            }
        }
    }
}

@Composable
fun ManageRiderStatusDialog(
    rider: RiderAdminModel,
    onDismiss: () -> Unit,
    onSaveStatus: (newStatus: String, reason: String) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(rider.status) }
    var reasonNote by remember { mutableStateOf(rider.statusReason) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Organization Compliance Action", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column {
                Text(
                    text = "Update status for rider ${rider.name} (${rider.plateNumber}):",
                    fontSize = 13.sp,
                    color = Slate500
                )

                Spacer(modifier = Modifier.height(14.dp))

                listOf(
                    "ACTIVE" to "Active (Approved & Ready for Dispatch)",
                    "SUSPENDED" to "Suspend (Temporary Hold - Breach Under Review)",
                    "DEACTIVATED" to "Deactivate (Account Disabled)",
                    "TERMINATED" to "Terminate (Permanently Barred from Platform)"
                ).forEach { (statusKey, labelText) ->
                    val isSelected = selectedStatus == statusKey
                    Surface(
                        color = if (isSelected) BluePrimary.copy(alpha = 0.1f) else Color.Transparent,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedStatus = statusKey }
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedStatus = statusKey }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = labelText,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) BluePrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = reasonNote,
                    onValueChange = { reasonNote = it },
                    label = { Text("Reason / Guideline Violation Note", fontSize = 12.sp) },
                    placeholder = { Text("e.g. Speeding, route detour, customer dispute...", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveStatus(selectedStatus, reasonNote) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (selectedStatus) {
                        "ACTIVE" -> GreenSuccess
                        "SUSPENDED" -> Color(0xFFD97706)
                        "DEACTIVATED" -> Color(0xFFDC2626)
                        else -> Color(0xFF881337)
                    }
                )
            ) {
                Text("Confirm Status Update", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun PinpointRiderLocationDialog(
    rider: RiderAdminModel,
    onDismiss: () -> Unit,
    onUpdateStatus: (riderId: String, newStatus: String, reason: String) -> Unit
) {
    var isPingSent by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.GpsFixed,
                        contentDescription = null,
                        tint = BluePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pinpoint GPS: ${rider.name}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Slate500)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Interactive GPS Radar Map Graphics Canvas Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Slate900),
                    contentAlignment = Alignment.Center
                ) {
                    // Circular Target Rings
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                    )

                    // Pin Marker Pulse
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(BluePrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Navigation,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = Color.Black.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "${rider.name} • ${rider.currentSpeedKmH} km/h",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Live Telemetry Badge Overlay Top Right
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${rider.batteryPercent}% • GPS Active", fontSize = 10.sp, color = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // GPS Telemetry Details
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Precise Coordinates:", fontSize = 11.sp, color = Slate500)
                            Text("${rider.latitude}° N, ${rider.longitude}° E", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Current Address:", fontSize = 11.sp, color = Slate500)
                            Text(rider.locationName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Assigned Active Shipment:", fontSize = 11.sp, color = Slate500)
                            Text(rider.activePackageId ?: "No Active Delivery", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (isPingSent) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "High-precision GPS telemetry beacon successfully sent to ${rider.name}'s device!",
                        fontSize = 11.sp,
                        color = GreenSuccess,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick Admin Action Controls
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { isPingSent = true },
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Text("Refresh GPS Ping", fontSize = 11.sp)
                    }

                    if (rider.status == "ACTIVE") {
                        OutlinedButton(
                            onClick = {
                                onUpdateStatus(rider.id, "SUSPENDED", "Immediate administrative suspension via pinpoint map")
                                onDismiss()
                            },
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDC2626)),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text("Suspend Rider", fontSize = 11.sp, color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                onUpdateStatus(rider.id, "ACTIVE", "Restored to active status by Admin")
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text("Activate Rider", fontSize = 11.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}
