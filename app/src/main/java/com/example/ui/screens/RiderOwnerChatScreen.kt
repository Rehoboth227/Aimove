package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PackageEntity
import com.example.data.RiderChatMessageDoc
import com.example.ui.ChatMessage
import com.example.ui.LogisticsViewModel
import com.example.ui.components.DeliveryStatusChip
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RiderOwnerChatScreen(
    viewModel: LogisticsViewModel,
    pkg: PackageEntity?,
    userRole: String, // "BUSINESS" or "RIDER"
    messages: List<ChatMessage>,
    firestoreMessages: List<RiderChatMessageDoc>,
    onSendMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var showOrderDetailsBanner by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()

    val currentPkg = pkg ?: PackageEntity(
        id = "pkg_1",
        trackingNumber = "R-7458-4567-4434",
        userId = "user_ken",
        userName = "Ken Nwaeze",
        originAddress = "19 Ademola Alabi close, Ikeja",
        originState = "Lagos State",
        originPhone = "+234 706 448 0655",
        destAddress = "42 Allen Avenue, Ikeja, Lagos",
        destState = "Lagos State",
        destPhone = "+234 802 334 9182",
        packageItems = "Electronics & Laptops",
        weightKg = 5.0,
        worthNgn = 120000.0,
        deliveryType = "INSTANT",
        status = "IN_TRANSIT",
        deliveryFee = 2500.0,
        totalFee = 3000.0,
        paymentMethod = "WALLET",
        riderName = "Chinoso James",
        riderPhone = "+234 603 6643 7265",
        riderVehicle = "Honda Dispatch Bike (LND-452-XY)"
    )

    val partnerName = if (userRole == "RIDER") "Ken Nwaeze (Business Owner)" else "${currentPkg.riderName} (Rider)"
    val partnerSubtext = if (userRole == "RIDER") "Sender • Ken Logistics Ltd" else currentPkg.riderVehicle

    // Combine local & Firestore messages cleanly if Firestore messages exist
    val displayMessages = remember(messages, firestoreMessages) {
        if (firestoreMessages.isNotEmpty()) {
            firestoreMessages.map { doc ->
                val isMe = if (userRole == "RIDER") doc.senderRole == "RIDER" else doc.senderRole == "BUSINESS"
                val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
                val timeStr = sdf.format(Date(doc.timestamp))
                ChatMessage(
                    id = doc.messageId,
                    sender = if (isMe) "USER" else "RIDER",
                    senderName = doc.senderName,
                    text = doc.text,
                    time = timeStr
                )
            }
        } else {
            messages
        }
    }

    LaunchedEffect(displayMessages.size) {
        if (displayMessages.isNotEmpty()) {
            listState.animateScrollToItem(displayMessages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // TOP APP BAR / CHAT HEADER
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("rider_chat_back_btn")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(BluePrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (userRole == "RIDER") Icons.Default.BusinessCenter else Icons.Default.TwoWheeler,
                            contentDescription = null,
                            tint = BluePrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = partnerName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(GreenSuccess)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Firestore Realtime Active • $partnerSubtext",
                                fontSize = 10.sp,
                                color = Slate500,
                                maxLines = 1
                            )
                        }
                    }

                    IconButton(
                        onClick = { showOrderDetailsBanner = !showOrderDetailsBanner },
                        modifier = Modifier.testTag("toggle_order_banner_btn")
                    ) {
                        Icon(
                            imageVector = if (showOrderDetailsBanner) Icons.Default.ExpandLess else Icons.Default.Info,
                            contentDescription = "Order Details",
                            tint = BluePrimary
                        )
                    }
                }

                // PINNED ORDER SPECIFICS HEADER BANNER
                AnimatedVisibility(visible = showOrderDetailsBanner) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BluePrimary.copy(alpha = 0.07f)),
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BluePrimary.copy(alpha = 0.2f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Inventory2, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = currentPkg.trackingNumber,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = BluePrimary
                                    )
                                }

                                DeliveryStatusChip(
                                    status = currentPkg.status,
                                    fontSize = 10.sp,
                                    iconSize = 12.dp
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "📦 ${currentPkg.packageItems} (${currentPkg.weightKg} kg)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Slate900
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = "📍 From: ${currentPkg.originAddress}",
                                fontSize = 10.sp,
                                color = Slate500,
                                maxLines = 1
                            )
                            Text(
                                text = "🏁 To: ${currentPkg.destAddress}",
                                fontSize = 10.sp,
                                color = Slate500,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // MESSAGES LIST
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(displayMessages) { msg ->
                val isUserMsg = msg.sender == "USER"
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isUserMsg) Alignment.End else Alignment.Start
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (isUserMsg) Arrangement.End else Arrangement.Start
                    ) {
                        if (!isUserMsg) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(BluePrimary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = msg.senderName.take(1),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BluePrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        Text(
                            text = if (isUserMsg) "You (${if (userRole == "RIDER") "Rider" else "Owner"})" else msg.senderName,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate500
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUserMsg) BluePrimary else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(
                            topStart = 14.dp,
                            topEnd = 14.dp,
                            bottomStart = if (isUserMsg) 14.dp else 2.dp,
                            bottomEnd = if (isUserMsg) 2.dp else 14.dp
                        ),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Text(
                            text = msg.text,
                            color = if (isUserMsg) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Text(
                        text = msg.time,
                        fontSize = 10.sp,
                        color = Slate500,
                        modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
                    )
                }
            }
        }

        // QUICK ORDER SPECIFICS ACTION CHIPS
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                val quickPrompts = if (userRole == "RIDER") {
                    listOf(
                        "📍 I've arrived at pickup location",
                        "📦 Package loaded safely",
                        "⌛ Stuck in Ikeja traffic (5 mins delay)",
                        "🏁 Arriving at destination now"
                    )
                } else {
                    listOf(
                        "📦 Please handle fragile box with care",
                        "🚪 Gate code is 4920 (Ask for Mr. Ken)",
                        "⏱️ What is your current estimated arrival time?",
                        "📞 Recipient phone: ${currentPkg.destPhone.ifBlank { "+234 802 334 9182" }}"
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(quickPrompts) { prompt ->
                        SuggestionChip(
                            onClick = {
                                onSendMessage(prompt)
                            },
                            label = { Text(prompt, fontSize = 11.sp) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("chat_quick_chip")
                        )
                    }
                }
            }
        }

        // CHAT INPUT BAR
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Type order specifics or question...", fontSize = 12.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rider_chat_input_field"),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BluePrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                FilledIconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = BluePrimary),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("send_rider_chat_btn")
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
