package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.LogisticsViewModel
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendPackageModal(
    viewModel: LogisticsViewModel,
    onDismiss: () -> Unit
) {
    var step by remember { mutableStateOf(1) } // 1: Details Input, 2: Review Charges, 3: Payment, 4: Success

    var originAddress by remember { mutableStateOf("Mbraugba, Ovom Amaa Asaa") }
    var originState by remember { mutableStateOf("Abia state") }
    var originPhone by remember { mutableStateOf("+234 56543 96854") }

    var destAddress by remember { mutableStateOf("19 Ademola Alabi close") }
    var destState by remember { mutableStateOf("Lagos state") }
    var destPhone by remember { mutableStateOf("+234 70644 80655") }

    var packageItems by remember { mutableStateOf("Books ans stationary, Gami Ngwa") }
    var weightKg by remember { mutableStateOf("10.0") }
    var worthNgn by remember { mutableStateOf("25000") }

    var deliveryType by remember { mutableStateOf("INSTANT") } // "INSTANT" or "SCHEDULED"
    var selectedPaymentMethod by remember { mutableStateOf("WALLET") } // "WALLET" or "CARD"

    var scheduledDateString by remember { mutableStateOf("2026-08-08") }
    var scheduledTimeSlot by remember { mutableStateOf("09:30 AM") }

    var showSendDatePicker by remember { mutableStateOf(false) }
    var showSendTimePicker by remember { mutableStateOf(false) }

    val sendDatePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis() + 86400000
    )
    val sendTimePickerState = rememberTimePickerState(
        initialHour = 9,
        initialMinute = 30,
        is24Hour = false
    )

    var generatedTrackingNumber by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 1 && step < 4) {
                    IconButton(onClick = { step-- }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }

                Text(
                    text = if (step == 4) "Transaction Successful" else "Send a package",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp))

            when (step) {
                1 -> {
                    // STEP 1: FORM INPUTS
                    // Origin Details
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.MyLocation, contentDescription = null, tint = BluePrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Origin Details", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = originAddress,
                        onValueChange = { originAddress = it },
                        label = { Text("Address") },
                        modifier = Modifier.fillMaxWidth().testTag("origin_address_input"),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = originState,
                            onValueChange = { originState = it },
                            label = { Text("State, Country") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = originPhone,
                            onValueChange = { originPhone = it },
                            label = { Text("Phone number") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Destination Details
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = BluePrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Destination Details", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = destAddress,
                        onValueChange = { destAddress = it },
                        label = { Text("Address") },
                        modifier = Modifier.fillMaxWidth().testTag("dest_address_input"),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = destState,
                            onValueChange = { destState = it },
                            label = { Text("State, Country") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = destPhone,
                            onValueChange = { destPhone = it },
                            label = { Text("Phone number") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Package Details
                    Text("Package Details", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = packageItems,
                        onValueChange = { packageItems = it },
                        label = { Text("Package items") },
                        modifier = Modifier.fillMaxWidth().testTag("package_items_input"),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = weightKg,
                            onValueChange = { weightKg = it },
                            label = { Text("Weight of item (kg)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = worthNgn,
                            onValueChange = { worthNgn = it },
                            label = { Text("Worth of items (NGN)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Delivery Type Selection
                    Text("Select delivery type", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (deliveryType == "INSTANT") BluePrimary else Color(0xFFF1F5F9)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clickable { deliveryType = "INSTANT" }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.Timer,
                                    contentDescription = null,
                                    tint = if (deliveryType == "INSTANT") Color.White else Slate500
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Instant delivery",
                                    color = if (deliveryType == "INSTANT") Color.White else Slate500,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (deliveryType == "SCHEDULED") BluePrimary else Color(0xFFF1F5F9)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clickable { deliveryType = "SCHEDULED" }
                                .testTag("select_scheduled_delivery_type")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.CalendarMonth,
                                    contentDescription = null,
                                    tint = if (deliveryType == "SCHEDULED") Color.White else Slate500
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Scheduled delivery",
                                    color = if (deliveryType == "SCHEDULED") Color.White else Slate500,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    // ANIMATED DATE & TIME PICKER BLOCK FOR SCHEDULED DELIVERY
                    AnimatedVisibility(visible = deliveryType == "SCHEDULED") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp)
                                .background(BluePrimary.copy(alpha = 0.06f), RoundedCornerShape(14.dp))
                                .border(1.dp, BluePrimary.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Schedule Pickup Date & Time",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BluePrimary
                                )

                                TextButton(
                                    onClick = {
                                        onDismiss()
                                        viewModel.toggleScheduleDialog(true)
                                    }
                                ) {
                                    Text("Full Form →", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Interactive Date Calendar Card Button
                            Card(
                                onClick = { showSendDatePicker = true },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BluePrimary.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("send_open_calendar_btn")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text("Selected Date", fontSize = 9.sp, color = Slate500)
                                            Text(scheduledDateString, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                                        }
                                    }

                                    Surface(
                                        color = BluePrimary.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text("Calendar 📅", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BluePrimary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Interactive Time Clock Card Button
                            Card(
                                onClick = { showSendTimePicker = true },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BluePrimary.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("send_open_clock_btn")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Schedule, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text("Selected Time", fontSize = 9.sp, color = Slate500)
                                            Text(scheduledTimeSlot, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                                        }
                                    }

                                    Surface(
                                        color = BluePrimary.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text("Clock Picker ⏰", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BluePrimary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Surface(
                                color = Color(0xFFD97706).copy(alpha = 0.12f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "🗓️ Scheduled for $scheduledDateString at $scheduledTimeSlot • Saved to Firestore (PENDING_SCHEDULED)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFD97706),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { step = 2 },
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("send_package_next_button")
                    ) {
                        Text("Calculate & Review", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                2 -> {
                    // STEP 2: SUMMARY & CHARGES BREAKDOWN
                    val weightVal = weightKg.toDoubleOrNull() ?: 5.0
                    val fareResult = viewModel.calculateUpfrontFare(
                        weightKg = weightVal,
                        distanceKm = 14.5,
                        deliveryType = deliveryType,
                        isPeakHour = false
                    )

                    Text("Package Information", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BluePrimary)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Origin details", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("$originAddress, $originState", fontSize = 13.sp, color = Slate500)
                    Text(originPhone, fontSize = 13.sp, color = Slate500)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Destination details", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("$destAddress, $destState", fontSize = 13.sp, color = Slate500)
                    Text(destPhone, fontSize = 13.sp, color = Slate500)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Other details", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Package Items", fontSize = 12.sp, color = Slate500)
                        Text(packageItems, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFFD97706))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Weight of items", fontSize = 12.sp, color = Slate500)
                        Text("${weightKg}kg", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }

                    Divider(modifier = Modifier.padding(vertical = 16.dp))

                    // Clean Backend-Calculated Price Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BluePrimary.copy(alpha = 0.08f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BluePrimary.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Automated Upfront Fare", fontSize = 12.sp, color = Slate500, fontWeight = FontWeight.Medium)
                                    Text(
                                        "₦${String.format("%,.2f", fareResult.totalFare)}",
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Black,
                                        color = BluePrimary
                                    )
                                }

                                Surface(
                                    color = GreenSuccess.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Guaranteed Price", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GreenSuccess)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                "Rate calculated dynamically by backend engine based on weight class (${weightVal}kg) influencing price per distance across 14.5 km route.",
                                fontSize = 11.sp,
                                color = Slate500
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { step = 1 },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Edit package", color = Slate500)
                        }

                        Button(
                            onClick = { step = 3 },
                            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("make_payment_button")
                        ) {
                            Text("Make payment", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                3 -> {
                    // STEP 3: PAYMENT METHOD SELECTION
                    Text("Add payment method", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Complete the payment using your preferred method", fontSize = 13.sp, color = Slate500)

                    Spacer(modifier = Modifier.height(20.dp))

                    // Option 1: Pay with Wallet
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedPaymentMethod == "WALLET") BluePrimary.copy(alpha = 0.08f) else Color.White
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp,
                            if (selectedPaymentMethod == "WALLET") BluePrimary else Color.LightGray
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPaymentMethod = "WALLET" }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (selectedPaymentMethod == "WALLET"),
                                onClick = { selectedPaymentMethod = "WALLET" },
                                colors = RadioButtonDefaults.colors(selectedColor = BluePrimary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Pay with wallet", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Complete the payment using your wallet (Bal: ₦18,712.00)", fontSize = 12.sp, color = Slate500)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Option 2: Credit/Debit Card
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedPaymentMethod == "CARD") BluePrimary.copy(alpha = 0.08f) else Color.White
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp,
                            if (selectedPaymentMethod == "CARD") BluePrimary else Color.LightGray
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPaymentMethod = "CARD" }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (selectedPaymentMethod == "CARD"),
                                onClick = { selectedPaymentMethod = "CARD" },
                                colors = RadioButtonDefaults.colors(selectedColor = BluePrimary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Credit / debit card", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("**** **** 3323 (REHOMOVE Card)", fontSize = 12.sp, color = Slate500)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = {
                            val w = weightKg.toDoubleOrNull() ?: 10.0
                            val valNgn = worthNgn.toDoubleOrNull() ?: 25000.0
                            generatedTrackingNumber = viewModel.createNewDelivery(
                                originAddress, originState, originPhone,
                                destAddress, destState, destPhone,
                                packageItems, w, valNgn, deliveryType, selectedPaymentMethod,
                                scheduledDate = if (deliveryType == "SCHEDULED") scheduledDateString else "",
                                scheduledTime = if (deliveryType == "SCHEDULED") scheduledTimeSlot else ""
                            )
                            step = 4
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("proceed_to_pay_button")
                    ) {
                        Text("Proceed to pay", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                4 -> {
                    // STEP 4: SUCCESS CONFIRMATION
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(GreenSuccess),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Success",
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            "Transaction Successful",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            "Your rider is on the way to your destination",
                            fontSize = 14.sp,
                            color = Slate500
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            "Tracking Number: $generatedTrackingNumber",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = { onDismiss() },
                            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("track_my_item_button")
                        ) {
                            Text("Track my item", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Go back to homepage", color = Slate500)
                        }
                    }
                }
            }
        }
    }

    // DATE PICKER DIALOG FOR SEND PACKAGE MODAL
    if (showSendDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showSendDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        sendDatePickerState.selectedDateMillis?.let { millis ->
                            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                            scheduledDateString = sdf.format(java.util.Date(millis))
                        }
                        showSendDatePicker = false
                    }
                ) {
                    Text("OK", fontWeight = FontWeight.Bold, color = BluePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSendDatePicker = false }) {
                    Text("Cancel", color = Slate500)
                }
            }
        ) {
            DatePicker(state = sendDatePickerState)
        }
    }

    // CLOCK TIME PICKER DIALOG FOR SEND PACKAGE MODAL
    if (showSendTimePicker) {
        AlertDialog(
            onDismissRequest = { showSendTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val hour = sendTimePickerState.hour
                        val minute = sendTimePickerState.minute
                        val amPm = if (hour >= 12) "PM" else "AM"
                        val hour12 = if (hour % 12 == 0) 12 else hour % 12
                        scheduledTimeSlot = "%02d:%02d %s".format(hour12, minute, amPm)
                        showSendTimePicker = false
                    }
                ) {
                    Text("OK", fontWeight = FontWeight.Bold, color = BluePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSendTimePicker = false }) {
                    Text("Cancel", color = Slate500)
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Select Delivery Time", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Slate900)
                    Spacer(modifier = Modifier.height(12.dp))
                    TimePicker(state = sendTimePickerState)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}
