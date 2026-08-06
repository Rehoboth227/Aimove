package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ScheduledDeliveryDoc
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * ScheduleDeliveryDialog provides date & time picker controls allowing business owners
 * to schedule future deliveries and store them in Firestore with status "PENDING_SCHEDULED".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleDeliveryDialog(
    businessId: String = "biz_ken",
    businessName: String = "Ken Logistics Ltd",
    defaultOrigin: String = "Mbraugba, Ovom Amaa Asaa",
    onDismissRequest: () -> Unit,
    onScheduleSubmitted: (ScheduledDeliveryDoc) -> Unit
) {
    var recipientName by remember { mutableStateOf("") }
    var recipientPhone by remember { mutableStateOf("") }
    var originAddress by remember { mutableStateOf(defaultOrigin) }
    var destAddress by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Parcel / Package") }
    var weightText by remember { mutableStateOf("2.5") }
    var notesText by remember { mutableStateOf("") }

    // Date & Time Selection State
    val calendar = remember { Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) } }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val dateDisplayFormat = remember { SimpleDateFormat("EEE, MMM dd, yyyy", Locale.getDefault()) }

    var selectedDateMillis by remember { mutableLongStateOf(calendar.timeInMillis) }
    var selectedDateString by remember { mutableStateOf(dateFormat.format(calendar.time)) }
    var selectedDateDisplay by remember { mutableStateOf(dateDisplayFormat.format(calendar.time)) }

    var selectedTimeSlot by remember { mutableStateOf("09:30 AM") }
    var isSubmitting by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }

    // Dialog state for M3 DatePicker & TimePicker
    var showDatePickerModal by remember { mutableStateOf(false) }
    var showTimePickerModal by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDateMillis
    )

    val timePickerState = rememberTimePickerState(
        initialHour = 9,
        initialMinute = 30,
        is24Hour = false
    )

    // Preset date shortcut options
    val datePresets = remember {
        val today = Calendar.getInstance()
        val tomorrow = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val next3Days = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 3) }
        val nextWeek = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 7) }

        listOf(
            "Tomorrow" to tomorrow,
            "In 3 Days" to next3Days,
            "Next Week" to nextWeek
        )
    }

    val timeSlots = listOf(
        "08:00 AM", "09:30 AM", "11:00 AM",
        "01:30 PM", "03:00 PM", "05:00 PM"
    )

    val packageCategories = listOf(
        "Parcel / Package",
        "Documents",
        "E-Commerce Goods",
        "Perishables / Food",
        "Heavy Cargo"
    )

    val estimatedPrice = remember(weightText, selectedCategory) {
        val w = weightText.toDoubleOrNull() ?: 1.0
        val base = when (selectedCategory) {
            "Heavy Cargo" -> 6000.0
            "Perishables / Food" -> 4000.0
            "E-Commerce Goods" -> 3000.0
            else -> 2500.0
        }
        base + (w * 400.0)
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(
                onClick = {
                    if (recipientName.isBlank() || destAddress.isBlank()) return@Button

                    isSubmitting = true
                    val weightVal = weightText.toDoubleOrNull() ?: 1.0
                    val newScheduledDoc = ScheduledDeliveryDoc(
                        businessId = businessId,
                        businessName = businessName,
                        recipientName = recipientName.trim(),
                        recipientPhone = recipientPhone.trim(),
                        originAddress = originAddress.trim(),
                        destAddress = destAddress.trim(),
                        packageCategory = selectedCategory,
                        weightKg = weightVal,
                        estimatedPrice = estimatedPrice,
                        scheduledDate = selectedDateString,
                        scheduledTime = selectedTimeSlot,
                        scheduledTimestamp = selectedDateMillis,
                        status = "PENDING_SCHEDULED",
                        notes = notesText.trim()
                    )
                    onScheduleSubmitted(newScheduledDoc)
                    isSubmitting = false
                    isSuccess = true
                },
                enabled = recipientName.isNotBlank() && destAddress.isNotBlank() && !isSubmitting && !isSuccess,
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("confirm_schedule_delivery_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scheduling...", fontSize = 12.sp)
                } else if (isSuccess) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scheduled!", fontSize = 12.sp)
                } else {
                    Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Schedule Delivery (₦%,.0f)".format(estimatedPrice), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest,
                modifier = Modifier.testTag("dismiss_schedule_button")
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(BluePrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ScheduleSend, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Schedule Delivery", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Text("Store in Firestore with PENDING_SCHEDULED status", fontSize = 11.sp, color = Slate500)
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // DATE PICKER SECTION
                item {
                    Column {
                        Text("1. Select Pickup Date", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Slate900)
                        Spacer(modifier = Modifier.height(6.dp))

                        // Selected Date Card / Trigger
                        Card(
                            onClick = { showDatePickerModal = true },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BluePrimary.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_date_picker_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Scheduled Date", fontSize = 10.sp, color = Slate500)
                                        Text(selectedDateDisplay, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                                    }
                                }

                                Surface(
                                    color = BluePrimary.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Change", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BluePrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Date Quick Presets Row
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(datePresets) { (label, cal) ->
                                val dateStr = dateFormat.format(cal.time)
                                val isSelected = selectedDateString == dateStr
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedDateMillis = cal.timeInMillis
                                        selectedDateString = dateStr
                                        selectedDateDisplay = dateDisplayFormat.format(cal.time)
                                    },
                                    label = { Text(label, fontSize = 11.sp) },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.testTag("date_preset_$label")
                                )
                            }
                        }
                    }
                }

                // TIME PICKER SECTION
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("2. Select Pickup Time Slot", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Slate900)
                            TextButton(
                                onClick = { showTimePickerModal = true },
                                modifier = Modifier.testTag("open_clock_picker_btn")
                            ) {
                                Icon(Icons.Default.AccessTime, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clock Picker", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                            }
                        }

                        Card(
                            onClick = { showTimePickerModal = true },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BluePrimary.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_time_picker_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Scheduled Time", fontSize = 10.sp, color = Slate500)
                                        Text(selectedTimeSlot, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                                    }
                                }

                                Surface(
                                    color = BluePrimary.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Set Time", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BluePrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(timeSlots) { slot ->
                                val isSelected = selectedTimeSlot == slot
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedTimeSlot = slot },
                                    label = { Text(slot, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                    leadingIcon = if (isSelected) {
                                        { Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(12.dp)) }
                                    } else null,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.testTag("time_slot_$slot")
                                )
                            }
                        }
                    }
                }

                // RECIPIENT & ADDRESS DETAILS
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("3. Delivery Details", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Slate900)

                        OutlinedTextField(
                            value = recipientName,
                            onValueChange = { recipientName = it },
                            label = { Text("Recipient Name *") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Slate500) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("schedule_recipient_name")
                        )

                        OutlinedTextField(
                            value = recipientPhone,
                            onValueChange = { recipientPhone = it },
                            label = { Text("Recipient Phone Number") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Slate500) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("schedule_recipient_phone")
                        )

                        OutlinedTextField(
                            value = originAddress,
                            onValueChange = { originAddress = it },
                            label = { Text("Pickup Origin Address") },
                            leadingIcon = { Icon(Icons.Default.TripOrigin, contentDescription = null, tint = GreenSuccess) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("schedule_origin_address")
                        )

                        OutlinedTextField(
                            value = destAddress,
                            onValueChange = { destAddress = it },
                            label = { Text("Destination Address *") },
                            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFEF4444)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("schedule_dest_address")
                        )
                    }
                }

                // CATEGORY & WEIGHT
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("4. Package Category & Weight", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Slate900)

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(packageCategories) { cat ->
                                val isSelected = selectedCategory == cat
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat, fontSize = 11.sp) },
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = weightText,
                                onValueChange = { weightText = it },
                                label = { Text("Weight (kg)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("schedule_weight_input")
                            )

                            OutlinedTextField(
                                value = notesText,
                                onValueChange = { notesText = it },
                                label = { Text("Special Notes") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.5f)
                            )
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(20.dp)
    )

    // MATERIAL 3 DATE PICKER DIALOG
    if (showDatePickerModal) {
        DatePickerDialog(
            onDismissRequest = { showDatePickerModal = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDateMillis = millis
                            val d = Date(millis)
                            selectedDateString = dateFormat.format(d)
                            selectedDateDisplay = dateDisplayFormat.format(d)
                        }
                        showDatePickerModal = false
                    }
                ) {
                    Text("OK", fontWeight = FontWeight.Bold, color = BluePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerModal = false }) {
                    Text("Cancel", color = Slate500)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // MATERIAL 3 CLOCK TIME PICKER DIALOG
    if (showTimePickerModal) {
        AlertDialog(
            onDismissRequest = { showTimePickerModal = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val hour = timePickerState.hour
                        val minute = timePickerState.minute
                        val amPm = if (hour >= 12) "PM" else "AM"
                        val hour12 = if (hour % 12 == 0) 12 else hour % 12
                        selectedTimeSlot = "%02d:%02d %s".format(hour12, minute, amPm)
                        showTimePickerModal = false
                    }
                ) {
                    Text("OK", fontWeight = FontWeight.Bold, color = BluePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePickerModal = false }) {
                    Text("Cancel", color = Slate500)
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Select Pickup Time", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Slate900)
                    Spacer(modifier = Modifier.height(12.dp))
                    TimePicker(state = timePickerState)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}

/**
 * Display card listing upcoming scheduled deliveries with PENDING_SCHEDULED status.
 */
@Composable
fun ScheduledDeliveryItemCard(
    item: ScheduledDeliveryDoc,
    onCancel: (() -> Unit)? = null
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scheduled_item_${item.scheduledId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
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
                            .background(BluePrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ScheduleSend, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(item.trackingNumber, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BluePrimary)
                        Text(item.recipientName.ifBlank { "Recipient" }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                DeliveryStatusChip(
                    status = item.status,
                    fontSize = 10.sp,
                    testTag = "scheduled_status_chip_${item.scheduledId}"
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Slate500, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${item.scheduledDate} @ ${item.scheduledTime}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "₦%,.0f".format(item.estimatedPrice),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = GreenSuccess
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Destination: ${item.destAddress}",
                fontSize = 11.sp,
                color = Slate500,
                maxLines = 1
            )
        }
    }
}
