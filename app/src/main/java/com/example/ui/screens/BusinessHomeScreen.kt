package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PackageEntity
import com.example.ui.LogisticsViewModel
import com.example.ui.MainTab
import com.example.ui.components.DeliveryStatusChip
import com.example.ui.components.ScheduledDeliveryItemCard
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun BusinessHomeScreen(
    viewModel: LogisticsViewModel,
    packages: List<PackageEntity>,
    onOpenSendPackage: () -> Unit,
    onOpenFundWallet: () -> Unit,
    onOpenCustomerCare: () -> Unit,
    onBookRider: () -> Unit
) {
    val activePackage = packages.firstOrNull { it.status == "IN_TRANSIT" || it.status == "REQUESTED" }
    val scheduledDeliveriesState = viewModel.scheduledDeliveries.collectAsStateWithLifecycle()
    val scheduledDeliveries = scheduledDeliveriesState.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Search Bar with Services Filter
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Search services",
                    fontSize = 14.sp,
                    color = Slate500
                )
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Slate500
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Greeting Header Card
        Card(
            colors = CardDefaults.cardColors(containerColor = BluePrimary),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hello Ken",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "We trust you are having a great time",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Special for you Banners Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Special for you",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Slate500
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                PromoBannerCard(
                    title = "Tech Meetup coming soon",
                    bgColor = Color(0xFF1E1B4B),
                    badgeText = "DISPATCH PROMO"
                )
            }
            item {
                PromoBannerCard(
                    title = "Love & Resolution Offer",
                    bgColor = Color(0xFF854D0E),
                    badgeText = "20% OFF"
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Actions Grid Title
        Text(
            text = "What would you like to do",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 14.dp)
        )

        // 2x2 Grid of Main Action Cards
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ActionCard(
                    title = "Customer Care",
                    subtitle = "Our customer care service line is available from 8-9pm week days and 9-5 weekends. Tap to call us today",
                    icon = Icons.Outlined.SupportAgent,
                    cardColor = Color(0xFFEFF6FF),
                    iconColor = BluePrimary,
                    modifier = Modifier.weight(1f).testTag("action_customer_care"),
                    onClick = onOpenCustomerCare
                )
                ActionCard(
                    title = "Send a package",
                    subtitle = "Request for a driver to pick up or deliver your package for you",
                    icon = Icons.Outlined.Inventory2,
                    cardColor = Color(0xFFEFF6FF),
                    iconColor = BluePrimary,
                    modifier = Modifier.weight(1f).testTag("action_send_package"),
                    onClick = onOpenSendPackage
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ActionCard(
                    title = "Fund your wallet",
                    subtitle = "To fund your wallet is as easy as ABC, make use of our fast technology and top-up your wallet today",
                    icon = Icons.Outlined.AccountBalanceWallet,
                    cardColor = Color(0xFFEFF6FF),
                    iconColor = BluePrimary,
                    modifier = Modifier.weight(1f).testTag("action_fund_wallet"),
                    onClick = onOpenFundWallet
                )
                ActionCard(
                    title = "Book a rider",
                    subtitle = "Search for available rider within your area",
                    icon = Icons.Outlined.TwoWheeler,
                    cardColor = Color(0xFFEFF6FF),
                    iconColor = BluePrimary,
                    modifier = Modifier.weight(1f).testTag("action_book_rider"),
                    onClick = onBookRider
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SCHEDULE FUTURE DELIVERY BANNER CARD
        Card(
            onClick = { viewModel.toggleScheduleDialog(true) },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BluePrimary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("action_schedule_future_delivery")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(BluePrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ScheduleSend,
                            contentDescription = null,
                            tint = BluePrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = "Schedule Future Delivery",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Set date & time for upcoming package pickups",
                            fontSize = 11.sp,
                            color = Slate500
                        )
                    }
                }

                Button(
                    onClick = { viewModel.toggleScheduleDialog(true) },
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("schedule_now_btn")
                ) {
                    Text("Schedule", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // SCHEDULED DELIVERIES (PENDING) SECTION
        if (scheduledDeliveries.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Scheduled Deliveries (Pending)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                TextButton(onClick = { viewModel.toggleScheduleDialog(true) }) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                scheduledDeliveries.forEach { item ->
                    ScheduledDeliveryItemCard(item = item)
                }
            }
        }

        // Active Delivery Tracking Card if available
        if (activePackage != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectPackageForTracking(activePackage.id) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DirectionsBike,
                                contentDescription = null,
                                tint = BluePrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Package In Transit",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        DeliveryStatusChip(
                            status = activePackage.status,
                            fontSize = 11.sp,
                            testTag = "home_active_status_chip"
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Your rider (${activePackage.riderName}) is on the way to your destination",
                        fontSize = 13.sp,
                        color = Slate500
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.selectPackageForTracking(activePackage.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                    ) {
                        Text("Track my item", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun PromoBannerCard(title: String, bgColor: Color, badgeText: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .width(220.dp)
            .height(110.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 10.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun ActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    cardColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .height(160.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = Slate500,
                    lineHeight = 13.sp,
                    maxLines = 3
                )
            }
        }
    }
}
