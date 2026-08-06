package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PackageEntity
import com.example.ui.AppScreen
import com.example.ui.LogisticsViewModel
import com.example.ui.RiderProfileData
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900

enum class RiderTab {
    DASHBOARD,
    AVAILABLE_ORDERS,
    LIVE_NAVIGATION,
    PROFILE
}

@Composable
fun RiderDashboardScreen(
    viewModel: LogisticsViewModel,
    packages: List<PackageEntity>,
    onOpenCustomerChat: () -> Unit
) {
    val riderProfile by viewModel.riderProfile.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsStateWithLifecycle()

    var activeRiderTab by remember { mutableStateOf(RiderTab.DASHBOARD) }
    var isOnline by remember { mutableStateOf(true) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedOrderForDetail by remember { mutableStateOf<PackageEntity?>(null) }
    var showEditRiderProfileModal by remember { mutableStateOf(false) }
    var showWithdrawEarningsModal by remember { mutableStateOf(false) }
    var showProofOfDeliveryModalForPackage by remember { mutableStateOf<PackageEntity?>(null) }

    val activeRiderDelivery = packages.firstOrNull { it.status == "IN_TRANSIT" || it.status == "PICKED_UP" }
    val availableRequests = packages.filter { it.status == "REQUESTED" }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            snackbarMessage = null
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = (activeRiderTab == RiderTab.DASHBOARD),
                    onClick = { activeRiderTab = RiderTab.DASHBOARD },
                    icon = {
                        Icon(
                            if (activeRiderTab == RiderTab.DASHBOARD) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                            contentDescription = "Dashboard"
                        )
                    },
                    label = { Text("Insights", fontSize = 11.sp) },
                    modifier = Modifier.testTag("rider_nav_dashboard")
                )

                NavigationBarItem(
                    selected = (activeRiderTab == RiderTab.AVAILABLE_ORDERS),
                    onClick = { activeRiderTab = RiderTab.AVAILABLE_ORDERS },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (availableRequests.isNotEmpty()) {
                                    Badge { Text("${availableRequests.size}") }
                                }
                            }
                        ) {
                            Icon(
                                if (activeRiderTab == RiderTab.AVAILABLE_ORDERS) Icons.Filled.LocalShipping else Icons.Outlined.LocalShipping,
                                contentDescription = "Orders"
                            )
                        }
                    },
                    label = { Text("Orders", fontSize = 11.sp) },
                    modifier = Modifier.testTag("rider_nav_orders")
                )

                NavigationBarItem(
                    selected = (activeRiderTab == RiderTab.LIVE_NAVIGATION),
                    onClick = { activeRiderTab = RiderTab.LIVE_NAVIGATION },
                    icon = {
                        Icon(
                            if (activeRiderTab == RiderTab.LIVE_NAVIGATION) Icons.Filled.Navigation else Icons.Outlined.Navigation,
                            contentDescription = "GPS Nav"
                        )
                    },
                    label = { Text("GPS Nav", fontSize = 11.sp) },
                    modifier = Modifier.testTag("rider_nav_gps")
                )

                NavigationBarItem(
                    selected = (activeRiderTab == RiderTab.PROFILE),
                    onClick = { activeRiderTab = RiderTab.PROFILE },
                    icon = {
                        Icon(
                            if (activeRiderTab == RiderTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                            contentDescription = "Profile"
                        )
                    },
                    label = { Text("Profile", fontSize = 11.sp) },
                    modifier = Modifier.testTag("rider_nav_profile")
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (activeRiderTab) {
                RiderTab.DASHBOARD -> RiderInsightsContent(
                    riderProfile = riderProfile,
                    isOnline = isOnline,
                    onToggleOnline = { isOnline = it },
                    activeDelivery = activeRiderDelivery,
                    availableRequestsCount = availableRequests.size,
                    onMarkInTransit = { pkgId ->
                        viewModel.updateDeliveryStatus(pkgId, "IN_TRANSIT")
                        snackbarMessage = "Delivery status updated to IN-TRANSIT!"
                    },
                    onMarkDelivered = { pkg ->
                        showProofOfDeliveryModalForPackage = pkg
                    },
                    onOpenChat = onOpenCustomerChat,
                    onNavigateToOrders = { activeRiderTab = RiderTab.AVAILABLE_ORDERS },
                    onNavigateToGps = { activeRiderTab = RiderTab.LIVE_NAVIGATION },
                    onOpenWithdrawal = { showWithdrawEarningsModal = true }
                )

                RiderTab.AVAILABLE_ORDERS -> RiderAvailableOrdersContent(
                    availableRequests = availableRequests,
                    onSelectOrder = { pkg -> selectedOrderForDetail = pkg },
                    onAcceptOrder = { pkgId ->
                        viewModel.assignRiderToPackage(pkgId, "rider_1", riderProfile.fullName)
                        viewModel.updateDeliveryStatus(pkgId, "IN_TRANSIT")
                        snackbarMessage = "Order accepted! Navigate to pickup location."
                    }
                )

                RiderTab.LIVE_NAVIGATION -> RiderLiveNavigationContent(
                    activeDelivery = activeRiderDelivery,
                    onMarkInTransit = { pkgId ->
                        viewModel.updateDeliveryStatus(pkgId, "IN_TRANSIT")
                        snackbarMessage = "Status updated: IN-TRANSIT!"
                    },
                    onMarkDelivered = { pkg ->
                        showProofOfDeliveryModalForPackage = pkg
                    },
                    onOpenChat = onOpenCustomerChat
                )

                RiderTab.PROFILE -> RiderProfileContent(
                    riderProfile = riderProfile,
                    isDarkMode = isDarkMode,
                    isBiometricEnabled = isBiometricEnabled,
                    onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                    onToggleBiometric = {
                        viewModel.toggleBiometricEnabled(it)
                        snackbarMessage = if (it) "Rider biometric sign in enabled!" else "Rider biometric sign in disabled."
                    },
                    onEditProfile = { showEditRiderProfileModal = true },
                    onWithdrawClick = { showWithdrawEarningsModal = true },
                    onLogOut = {
                        viewModel.setRole("BUSINESS")
                        viewModel.navigateTo(AppScreen.SIGN_IN)
                    }
                )
            }
        }
    }

    // MODAL DIALOGS FOR RIDER
    selectedOrderForDetail?.let { pkg ->
        RiderOrderDetailDialog(
            pkg = pkg,
            onDismiss = { selectedOrderForDetail = null },
            onAccept = {
                viewModel.assignRiderToPackage(pkg.id, "rider_1", riderProfile.fullName)
                viewModel.updateDeliveryStatus(pkg.id, "IN_TRANSIT")
                snackbarMessage = "Order #${pkg.trackingNumber} accepted!"
                selectedOrderForDetail = null
                activeRiderTab = RiderTab.DASHBOARD
            }
        )
    }

    if (showEditRiderProfileModal) {
        EditRiderProfileDialog(
            profile = riderProfile,
            onDismiss = { showEditRiderProfileModal = false },
            onSave = { name, phone, email, vehicle, plate, license, city, bName, bNum, bHolder ->
                viewModel.updateRiderProfile(name, phone, email, vehicle, plate, license, city, bName, bNum, bHolder)
                snackbarMessage = "Rider profile & vehicle details updated!"
                showEditRiderProfileModal = false
            }
        )
    }

    if (showWithdrawEarningsModal) {
        WithdrawEarningsDialog(
            todayEarnings = riderProfile.todayEarningsNgn,
            bankName = riderProfile.bankName,
            accountNumber = riderProfile.accountNumber,
            accountName = riderProfile.bankAccountName,
            onDismiss = { showWithdrawEarningsModal = false },
            onConfirmWithdraw = { amount ->
                val success = viewModel.withdrawRiderEarnings(amount)
                if (success) {
                    snackbarMessage = "Payout of ₦${amount.toInt()} initiated to ${riderProfile.bankName}!"
                    showWithdrawEarningsModal = false
                } else {
                    snackbarMessage = "Insufficient earnings balance for payout."
                }
            }
        )
    }

    showProofOfDeliveryModalForPackage?.let { pkg ->
        ProofOfDeliveryDialog(
            pkg = pkg,
            onDismiss = { showProofOfDeliveryModalForPackage = null },
            onConfirmProof = { pinCode ->
                viewModel.updateDeliveryStatus(pkg.id, "DELIVERED")
                viewModel.withdrawRiderEarnings(-pkg.deliveryFee) // Add payout to earnings
                snackbarMessage = "Order #${pkg.trackingNumber.takeLast(6)} verified with PIN $pinCode & marked DELIVERED! ₦${pkg.deliveryFee.toInt()} credited!"
                showProofOfDeliveryModalForPackage = null
            }
        )
    }
}

// 1. DASHBOARD / INSIGHTS TAB CONTENT
@Composable
fun RiderInsightsContent(
    riderProfile: RiderProfileData,
    isOnline: Boolean,
    onToggleOnline: (Boolean) -> Unit,
    activeDelivery: PackageEntity?,
    availableRequestsCount: Int,
    onMarkInTransit: (String) -> Unit,
    onMarkDelivered: (PackageEntity) -> Unit,
    onOpenChat: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToGps: () -> Unit,
    onOpenWithdrawal: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top Rider Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BluePrimary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(riderProfile.fullName, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.Verified, contentDescription = "Verified", tint = GreenSuccess, modifier = Modifier.size(16.dp))
                    }
                    Text(riderProfile.vehicleModel, fontSize = 12.sp, color = Slate500)
                }
            }

            // Online Switcher Pill
            Surface(
                color = if (isOnline) GreenSuccess.copy(alpha = 0.12f) else Slate500.copy(alpha = 0.12f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isOnline) "ONLINE" else "OFFLINE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOnline) GreenSuccess else Slate500
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = isOnline,
                        onCheckedChange = onToggleOnline,
                        colors = SwitchDefaults.colors(checkedThumbColor = GreenSuccess),
                        modifier = Modifier.height(24.dp).testTag("rider_online_switch")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main Earnings Banner Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Today's Net Earnings", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Text(
                            "₦${riderProfile.todayEarningsNgn.toInt()}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = onOpenWithdrawal,
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("rider_withdraw_btn")
                    ) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Payout", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = Color.White.copy(alpha = 0.15f))
                Spacer(modifier = Modifier.height(12.dp))

                // Stats Metrics Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RiderMetricItem(label = "Trips Today", value = "8 Trips", color = GreenSuccess)
                    RiderMetricItem(label = "Acceptance", value = "98%", color = BluePrimary)
                    RiderMetricItem(label = "Rating", value = "${riderProfile.rating} ★", color = Color(0xFFF59E0B))
                    RiderMetricItem(label = "Total Trips", value = "${riderProfile.totalTrips}", color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ACTIVE DELIVERY TASK CARD
        if (activeDelivery != null) {
            Text("Active Delivery Task", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BluePrimary)
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = BluePrimary.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                "TASK #${activeDelivery.trackingNumber}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BluePrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }

                        Text(
                            "Payout: ₦${activeDelivery.deliveryFee.toInt()}",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = GreenSuccess
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(activeDelivery.packageItems, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.TripOrigin, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("PICKUP", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Slate500)
                            Text(activeDelivery.originAddress, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("Sender: ${activeDelivery.userName} (${activeDelivery.originPhone})", fontSize = 11.sp, color = Slate500)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("DROP-OFF", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Slate500)
                            Text(activeDelivery.destAddress, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("Recipient: ${activeDelivery.destPhone}", fontSize = 11.sp, color = Slate500)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Progress Status Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Current Status:", fontSize = 12.sp, color = Slate500)
                        Surface(
                            color = if (activeDelivery.status == "DELIVERED") GreenSuccess else BluePrimary,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                activeDelivery.status,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (activeDelivery.status == "REQUESTED" || activeDelivery.status == "PICKED_UP") {
                            Button(
                                onClick = { onMarkInTransit(activeDelivery.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                                modifier = Modifier.weight(1f).testTag("rider_mark_intransit_btn")
                            ) {
                                Text("Start Transit")
                            }
                        } else if (activeDelivery.status == "IN_TRANSIT") {
                            Button(
                                onClick = { onMarkDelivered(activeDelivery) },
                                colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                                modifier = Modifier.weight(1f).testTag("rider_mark_delivered_btn")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Complete POD")
                            }
                        }

                        OutlinedButton(
                            onClick = onNavigateToGps,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("rider_open_gps_btn")
                        ) {
                            Icon(Icons.Default.Navigation, contentDescription = "GPS Nav", tint = BluePrimary, modifier = Modifier.size(18.dp))
                        }

                        IconButton(
                            onClick = onOpenChat,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(BluePrimary.copy(alpha = 0.1f))
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = "Chat Customer", tint = BluePrimary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Available Requests Banner / Quick Launcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Available Orders Nearby", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            TextButton(onClick = onNavigateToOrders) {
                Text("View All ($availableRequestsCount)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (availableRequestsCount > 0) {
            Card(
                colors = CardDefaults.cardColors(containerColor = BluePrimary.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToOrders() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalShipping, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("$availableRequestsCount Pickup Requests Ready", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Select and accept orders in your area", fontSize = 11.sp, color = Slate500)
                        }
                    }
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = BluePrimary)
                }
            }
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "No pending orders currently nearby. Stay online to receive instant dispatch notifications!",
                    fontSize = 12.sp,
                    color = Slate500,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun RiderMetricItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

// 2. AVAILABLE ORDERS & SELECT TAB CONTENT
@Composable
fun RiderAvailableOrdersContent(
    availableRequests: List<PackageEntity>,
    onSelectOrder: (PackageEntity) -> Unit,
    onAcceptOrder: (String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") }

    val filteredList = remember(availableRequests, selectedFilter) {
        when (selectedFilter) {
            "HIGH_PAYOUT" -> availableRequests.filter { it.deliveryFee >= 3500 }
            "EXPRESS" -> availableRequests.filter { it.deliveryType == "INSTANT" }
            else -> availableRequests
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Text("Available Delivery Requests", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Tap any order to view pickup specifications and accept task", fontSize = 12.sp, color = Slate500)

        Spacer(modifier = Modifier.height(14.dp))

        // Filter Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "ALL" to "All (${availableRequests.size})",
                "HIGH_PAYOUT" to "High Payout > ₦3.5k",
                "EXPRESS" to "Express Instant"
            ).forEach { (tag, label) ->
                Surface(
                    color = if (selectedFilter == tag) BluePrimary else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.clickable { selectedFilter = tag }
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedFilter == tag) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No Matching Pickup Requests", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Check back shortly or change your category filter", fontSize = 12.sp, color = Slate500)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filteredList) { req ->
                    RiderOrderCardItem(
                        req = req,
                        onViewDetail = { onSelectOrder(req) },
                        onAccept = { onAcceptOrder(req.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun RiderOrderCardItem(
    req: PackageEntity,
    onViewDetail: () -> Unit,
    onAccept: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDetail() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(req.packageItems, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    if (req.deliveryType == "INSTANT") {
                        Surface(color = Color(0xFFEF4444), shape = RoundedCornerShape(4.dp)) {
                            Text("EXPRESS", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                        }
                    }
                }

                Text("₦${req.deliveryFee.toInt()}", fontWeight = FontWeight.Black, fontSize = 17.sp, color = GreenSuccess)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("From: ${req.originAddress}", fontSize = 12.sp, color = Slate500, maxLines = 1)
            Text("To: ${req.destAddress}", fontSize = 12.sp, color = Slate500, maxLines = 1)

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Weight: ${req.weightKg}kg", fontSize = 11.sp, color = Slate500)
                Text("Declared Worth: ₦${req.worthNgn.toInt()}", fontSize = 11.sp, color = Slate500)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onViewDetail,
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Text("View Specs", fontSize = 12.sp)
                }

                Button(
                    onClick = onAccept,
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(40.dp)
                        .testTag("accept_order_button")
                ) {
                    Text("Accept Order", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 3. RIDER PROFILE & VEHICLE CONTENT
@Composable
fun RiderProfileContent(
    riderProfile: RiderProfileData,
    isDarkMode: Boolean,
    isBiometricEnabled: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onEditProfile: () -> Unit,
    onWithdrawClick: () -> Unit,
    onLogOut: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Rider Profile & Vehicle Settings", fontWeight = FontWeight.Bold, fontSize = 20.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // Profile Header Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(BluePrimary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(36.dp))
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(riderProfile.fullName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.Verified, contentDescription = "Verified Rider", tint = GreenSuccess, modifier = Modifier.size(16.dp))
                    }

                    Text(riderProfile.phone, fontSize = 12.sp, color = Slate500)
                    Text(riderProfile.email, fontSize = 12.sp, color = Slate500)
                }

                IconButton(onClick = onEditProfile, modifier = Modifier.testTag("edit_rider_profile_btn")) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit Profile", tint = BluePrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Vehicle Info Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Registered Vehicle Details", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Surface(color = GreenSuccess.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp)) {
                        Text("APPROVED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = GreenSuccess, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Vehicle Model", fontSize = 10.sp, color = Slate500)
                        Text(riderProfile.vehicleModel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text("Plate Number", fontSize = 10.sp, color = Slate500)
                        Text(riderProfile.plateNumber, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Driver License No.", fontSize = 10.sp, color = Slate500)
                        Text(riderProfile.licenseNumber, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text("Operating City", fontSize = 10.sp, color = Slate500)
                        Text(riderProfile.city, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Payout Bank Account Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Payout Bank Account", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                    Text(riderProfile.bankName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${riderProfile.accountNumber} • ${riderProfile.bankAccountName}", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                }

                OutlinedButton(
                    onClick = onWithdrawClick,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)
                ) {
                    Text("Payout", fontSize = 12.sp, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Rider Settings & Options Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                // Dark Mode Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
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
                            Icon(Icons.Outlined.DarkMode, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text("Enable Dark Mode", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = onToggleDarkMode,
                        colors = SwitchDefaults.colors(checkedThumbColor = BluePrimary)
                    )
                }

                Divider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))

                // Biometric Login Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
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
                            Icon(Icons.Outlined.Fingerprint, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("Rider Biometric Login", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Fingerprint / Face ID for fast login", fontSize = 11.sp, color = Slate500)
                        }
                    }
                    Switch(
                        checked = isBiometricEnabled,
                        onCheckedChange = onToggleBiometric,
                        colors = SwitchDefaults.colors(checkedThumbColor = BluePrimary),
                        modifier = Modifier.testTag("rider_biometric_toggle_switch")
                    )
                }

                Divider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))

                ProfileMenuItem(
                    icon = Icons.Outlined.Edit,
                    label = "Edit Rider Profile & Vehicle",
                    subtitle = "Update contact details, vehicle plate & license",
                    testTag = "rider_menu_edit_profile",
                    onClick = onEditProfile
                )

                ProfileMenuItem(
                    icon = Icons.Outlined.AccountBalance,
                    label = "Manage Earnings & Payout Bank",
                    subtitle = "Set bank account details for express withdrawal",
                    testTag = "rider_menu_manage_payout",
                    onClick = onWithdrawClick
                )

                Divider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLogOut() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444).copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Logout, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text("Log Out of Rider Account", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                }
            }
        }
    }
}

// ORDER DETAIL DIALOG
@Composable
fun RiderOrderDetailDialog(
    pkg: PackageEntity,
    onDismiss: () -> Unit,
    onAccept: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Package Specs #${pkg.trackingNumber.takeLast(6)}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Payout: ₦${pkg.deliveryFee.toInt()}", fontWeight = FontWeight.Black, fontSize = 16.sp, color = GreenSuccess)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Package Description:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate500)
                Text(pkg.packageItems, fontSize = 14.sp, fontWeight = FontWeight.Bold)

                Divider()

                Text("Pickup Origin:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                Text(pkg.originAddress, fontSize = 13.sp)
                Text("Sender: ${pkg.userName} • ${pkg.originPhone}", fontSize = 11.sp, color = Slate500)

                Spacer(modifier = Modifier.height(4.dp))

                Text("Delivery Destination:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GreenSuccess)
                Text(pkg.destAddress, fontSize = 13.sp)
                Text("Recipient Contact: ${pkg.destPhone}", fontSize = 11.sp, color = Slate500)

                Divider()

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Package Weight: ${pkg.weightKg} kg", fontSize = 12.sp, color = Slate500)
                    Text("Declared Worth: ₦${pkg.worthNgn.toInt()}", fontSize = 12.sp, color = Slate500)
                }

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Delivery Mode: ${pkg.deliveryType}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Payment: ${pkg.paymentMethod}", fontSize = 12.sp, color = Slate500)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                modifier = Modifier.testTag("dialog_accept_order_btn")
            ) {
                Text("Accept Order & Start Pickup")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

// EDIT RIDER PROFILE DIALOG
@Composable
fun EditRiderProfileDialog(
    profile: RiderProfileData,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, email: String, vehicle: String, plate: String, license: String, city: String, bName: String, bNum: String, bHolder: String) -> Unit
) {
    var fullName by remember { mutableStateOf(profile.fullName) }
    var phone by remember { mutableStateOf(profile.phone) }
    var email by remember { mutableStateOf(profile.email) }
    var vehicleModel by remember { mutableStateOf(profile.vehicleModel) }
    var plateNumber by remember { mutableStateOf(profile.plateNumber) }
    var licenseNumber by remember { mutableStateOf(profile.licenseNumber) }
    var city by remember { mutableStateOf(profile.city) }
    var bankName by remember { mutableStateOf(profile.bankName) }
    var accountNumber by remember { mutableStateOf(profile.accountNumber) }
    var accountName by remember { mutableStateOf(profile.bankAccountName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Rider Profile & Vehicle", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Personal Info", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BluePrimary)

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Vehicle & Verification Specs", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BluePrimary)

                OutlinedTextField(
                    value = vehicleModel,
                    onValueChange = { vehicleModel = it },
                    label = { Text("Vehicle Make & Model") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = plateNumber,
                        onValueChange = { plateNumber = it },
                        label = { Text("Plate No.") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = licenseNumber,
                        onValueChange = { licenseNumber = it },
                        label = { Text("Driver License") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Operating Area / City") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Payout Bank Details", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BluePrimary)

                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Bank Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = accountNumber,
                    onValueChange = { accountNumber = it },
                    label = { Text("10-Digit Account Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = accountName,
                    onValueChange = { accountName = it },
                    label = { Text("Account Holder Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(fullName, phone, email, vehicleModel, plateNumber, licenseNumber, city, bankName, accountNumber, accountName) },
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Text("Save Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// WITHDRAW EARNINGS DIALOG
@Composable
fun WithdrawEarningsDialog(
    todayEarnings: Double,
    bankName: String,
    accountNumber: String,
    accountName: String,
    onDismiss: () -> Unit,
    onConfirmWithdraw: (Double) -> Unit
) {
    var withdrawAmountText by remember { mutableStateOf(todayEarnings.toInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Earnings Payout / Withdrawal", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Slate900),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Available Earnings Balance", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                        Text("₦${todayEarnings.toInt()}", fontSize = 22.sp, fontWeight = FontWeight.Black, color = GreenSuccess)
                    }
                }

                Text("Withdrawal Payout Destination:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(bankName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("$accountNumber • $accountName", fontSize = 11.sp, color = Slate500)
                    }
                }

                OutlinedTextField(
                    value = withdrawAmountText,
                    onValueChange = { withdrawAmountText = it.filter { c -> c.isDigit() } },
                    label = { Text("Withdrawal Amount (₦)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = withdrawAmountText.toDoubleOrNull() ?: 0.0
                    onConfirmWithdraw(amount)
                },
                enabled = (withdrawAmountText.toDoubleOrNull() ?: 0.0) > 0,
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                modifier = Modifier.testTag("confirm_withdrawal_btn")
            ) {
                Text("Process Instant Withdrawal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// 4. GPS LIVE NAVIGATION & TURN-BY-TURN CONTENT (SUGGESTION 2)
@Composable
fun RiderLiveNavigationContent(
    activeDelivery: PackageEntity?,
    onMarkInTransit: (String) -> Unit,
    onMarkDelivered: (PackageEntity) -> Unit,
    onOpenChat: () -> Unit
) {
    var speedKmH by remember { mutableStateOf(36) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("GPS Live Guidance", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Turn-by-turn route simulation & dropoff ETA", fontSize = 12.sp, color = Slate500)
            }

            Surface(
                color = GreenSuccess.copy(alpha = 0.15f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.GpsFixed, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("GPS LOCKED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GreenSuccess)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (activeDelivery == null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Outlined.Navigation, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No Active Route Currently Loaded", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Accept a delivery request from the 'Orders' tab to launch live GPS turn-by-turn navigation.",
                        fontSize = 12.sp,
                        color = Slate500,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            // Live Map Route Visual Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = Slate900),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Map Header Overlay
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = BluePrimary, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                "TASK #${activeDelivery.trackingNumber.takeLast(6)}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Speed, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("$speedKmH km/h", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Simulated Vector Route Canvas Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E293B))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(color = BluePrimary, shape = CircleShape, modifier = Modifier.size(24.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("A", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("••••••••••••••", color = BluePrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(24.dp))
                                    Text("••••••••••••••", color = GreenSuccess, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }

                                Surface(color = GreenSuccess, shape = CircleShape, modifier = Modifier.size(24.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("B", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Live Route Guidance: Ikeja Express Route", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // ETA and Distance Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("REMAINING DISTANCE", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                            Text("2.8 km", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ESTIMATED ETA", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                            Text("8 Mins", fontSize = 18.sp, fontWeight = FontWeight.Black, color = GreenSuccess)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("ESTIMATED PAYOUT", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                            Text("₦${activeDelivery.deliveryFee.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Step-By-Step Guidance List
            Text("Turn-by-Turn Waypoints", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    GpsStepItem(
                        icon = Icons.Default.TurnRight,
                        stepNumber = "1",
                        instruction = "In 200m, turn right onto Ikeja Commercial Ave",
                        distance = "200 meters"
                    )

                    Divider()

                    GpsStepItem(
                        icon = Icons.Default.Straight,
                        stepNumber = "2",
                        instruction = "Proceed straight along Allen Avenue Corridor",
                        distance = "1.4 kilometers"
                    )

                    Divider()

                    GpsStepItem(
                        icon = Icons.Default.TurnLeft,
                        stepNumber = "3",
                        instruction = "Turn left onto destination street towards ${activeDelivery.destAddress}",
                        distance = "1.2 kilometers"
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (activeDelivery.status == "IN_TRANSIT") {
                    Button(
                        onClick = { onMarkDelivered(activeDelivery) },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("gps_confirm_delivered_btn")
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Verify Customer POD PIN", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { onMarkInTransit(activeDelivery.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("gps_start_transit_btn")
                    ) {
                        Text("Start Transit Route", fontWeight = FontWeight.Bold)
                    }
                }

                IconButton(
                    onClick = onOpenChat,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BluePrimary.copy(alpha = 0.12f))
                ) {
                    Icon(Icons.Default.Chat, contentDescription = "Chat Customer", tint = BluePrimary)
                }
            }
        }
    }
}

@Composable
fun GpsStepItem(
    icon: ImageVector,
    stepNumber: String,
    instruction: String,
    distance: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(BluePrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(18.dp))
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text("Step $stepNumber: $instruction", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(distance, fontSize = 11.sp, color = Slate500)
        }
    }
}

// 5. PROOF OF DELIVERY (POD) & CUSTOMER VERIFICATION PIN DIALOG (SUGGESTION 3)
@Composable
fun ProofOfDeliveryDialog(
    pkg: PackageEntity,
    onDismiss: () -> Unit,
    onConfirmProof: (pinCode: String) -> Unit
) {
    var customerPinInput by remember { mutableStateOf("") }
    var photoCaptured by remember { mutableStateOf(true) }
    var pinError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Proof of Delivery (POD) Verification", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = BluePrimary.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Task: #${pkg.trackingNumber.takeLast(6)}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Recipient: ${pkg.destPhone}", fontSize = 12.sp, color = Slate500)
                        Text("Payout: ₦${pkg.deliveryFee.toInt()}", fontWeight = FontWeight.Bold, color = GreenSuccess, fontSize = 12.sp)
                    }
                }

                Text(
                    "Ask the recipient for their 4-digit Delivery PIN provided in their app tracking screen (Default PIN: 4821)",
                    fontSize = 12.sp,
                    color = Slate500
                )

                OutlinedTextField(
                    value = customerPinInput,
                    onValueChange = {
                        if (it.length <= 4) {
                            customerPinInput = it.filter { c -> c.isDigit() }
                            pinError = false
                        }
                    },
                    label = { Text("4-Digit Customer PIN") },
                    isError = pinError,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth().testTag("pod_pin_input")
                )

                if (pinError) {
                    Text("Please enter a valid 4-digit recipient PIN (e.g., 4821)", color = Color(0xFFEF4444), fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Simulated POD Photo Attachment Toggle
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (photoCaptured) GreenSuccess.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { photoCaptured = !photoCaptured }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (photoCaptured) Icons.Default.CheckCircle else Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            tint = if (photoCaptured) GreenSuccess else Slate500
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                if (photoCaptured) "Photo POD Attached & Signature Verified" else "Tap to Snap Delivery Photo POD",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (photoCaptured) GreenSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("Ensures dispute protection for riders", fontSize = 10.sp, color = Slate500)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (customerPinInput.length == 4) {
                        onConfirmProof(customerPinInput)
                    } else {
                        pinError = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                modifier = Modifier.testTag("verify_pod_submit_btn")
            ) {
                Text("Verify & Release Earnings", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
