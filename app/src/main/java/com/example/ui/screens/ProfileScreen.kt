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
import com.example.ui.*
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900

@Composable
fun ProfileScreen(
    viewModel: LogisticsViewModel,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val savedCards by viewModel.savedCards.collectAsStateWithLifecycle()
    val savedBankAccounts by viewModel.savedBankAccounts.collectAsStateWithLifecycle()
    val notificationPrefs by viewModel.notificationPrefs.collectAsStateWithLifecycle()
    val referralData by viewModel.referralData.collectAsStateWithLifecycle()
    val transactions by viewModel.userTransactions.collectAsStateWithLifecycle()
    val userRole by viewModel.userRole.collectAsStateWithLifecycle()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsStateWithLifecycle()

    var activeModal by remember { mutableStateOf<ProfileModal?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            snackbarMessage = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Profile & Settings",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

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
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(BluePrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = BluePrimary,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = userProfile.fullName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = BluePrimary.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = if (userRole == "RIDER") "RIDER" else "BUSINESS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BluePrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = userProfile.email,
                            fontSize = 12.sp,
                            color = Slate500
                        )

                        Text(
                            text = userProfile.phone,
                            fontSize = 12.sp,
                            color = Slate500
                        )
                    }

                    IconButton(
                        onClick = { activeModal = ProfileModal.EDIT_PROFILE },
                        modifier = Modifier.testTag("header_edit_profile_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit Profile",
                            tint = BluePrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Settings Menu Options Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    // Dark Mode Toggle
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

                    // Biometric Authentication Toggle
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
                                Text("Biometric Login", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("Fingerprint / Face ID for quick sign in", fontSize = 11.sp, color = Slate500)
                            }
                        }
                        Switch(
                            checked = isBiometricEnabled,
                            onCheckedChange = {
                                viewModel.toggleBiometricEnabled(it)
                                snackbarMessage = if (it) "Biometric login enabled!" else "Biometric login disabled."
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = BluePrimary),
                            modifier = Modifier.testTag("toggle_biometric_switch")
                        )
                    }

                    Divider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))

                    ProfileMenuItem(
                        icon = Icons.Outlined.Person,
                        label = "Edit Profile",
                        subtitle = "Name, phone, demography & business details",
                        testTag = "menu_edit_profile",
                        onClick = { activeModal = ProfileModal.EDIT_PROFILE }
                    )

                    ProfileMenuItem(
                        icon = Icons.Outlined.Assessment,
                        label = "Statements & Reports",
                        subtitle = "Download transaction details, orders, deliveries",
                        testTag = "menu_statements_reports",
                        onClick = { activeModal = ProfileModal.STATEMENTS_REPORTS }
                    )

                    ProfileMenuItem(
                        icon = Icons.Outlined.Notifications,
                        label = "Notification Settings",
                        subtitle = "Mute, unmute, set location & tracking alerts",
                        testTag = "menu_notifications",
                        onClick = { activeModal = ProfileModal.NOTIFICATIONS }
                    )

                    ProfileMenuItem(
                        icon = Icons.Outlined.AccountBalance,
                        label = "Card & Bank account settings",
                        subtitle = "Manage payment cards & withdrawal accounts",
                        testTag = "menu_card_bank_settings",
                        onClick = { activeModal = ProfileModal.CARD_BANK_SETTINGS }
                    )

                    ProfileMenuItem(
                        icon = Icons.Outlined.CardGiftcard,
                        label = "Referrals",
                        subtitle = "Invite friends & check referral earnings",
                        testTag = "menu_referrals",
                        onClick = { activeModal = ProfileModal.REFERRALS }
                    )

                    ProfileMenuItem(
                        icon = Icons.Outlined.Info,
                        label = "About Us",
                        subtitle = "Learn about REHOMOVE, terms & privacy policy",
                        testTag = "menu_about_us",
                        onClick = { activeModal = ProfileModal.ABOUT_US }
                    )

                    Divider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))

                    // Log Out
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.navigateTo(AppScreen.SIGN_IN) }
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
                        Text("Log Out", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    // MODALS FOR EACH FUNCTIONAL PLACE
    when (activeModal) {
        ProfileModal.EDIT_PROFILE -> {
            EditProfileDialog(
                currentProfile = userProfile,
                onDismiss = { activeModal = null },
                onSave = { name, email, phone, addr, bName, rc, gender, state ->
                    viewModel.updateUserProfile(name, email, phone, addr, bName, rc, gender, state)
                    snackbarMessage = "Profile details updated successfully!"
                    activeModal = null
                }
            )
        }
        ProfileModal.STATEMENTS_REPORTS -> {
            StatementsAndReportsDialog(
                transactions = transactions,
                onDismiss = { activeModal = null },
                onExportReport = { period ->
                    snackbarMessage = "Statement for $period exported & saved to downloads!"
                }
            )
        }
        ProfileModal.NOTIFICATIONS -> {
            NotificationSettingsDialog(
                currentPrefs = notificationPrefs,
                onDismiss = { activeModal = null },
                onSave = { push, sms, driver, live, promo ->
                    viewModel.updateNotificationPreferences(push, sms, driver, live, promo)
                    snackbarMessage = "Notification preferences saved!"
                    activeModal = null
                }
            )
        }
        ProfileModal.CARD_BANK_SETTINGS -> {
            CardAndBankSettingsDialog(
                savedCards = savedCards,
                savedBankAccounts = savedBankAccounts,
                onDismiss = { activeModal = null },
                onAddCardClick = {
                    activeModal = null
                },
                onDeleteCard = { cardId -> viewModel.removePaymentCard(cardId) },
                onSetDefaultCard = { cardId -> viewModel.setDefaultCard(cardId) },
                onAddBank = { name, number, holder ->
                    viewModel.addBankAccount(name, number, holder)
                    snackbarMessage = "Bank account added for payouts!"
                },
                onDeleteBank = { bankId -> viewModel.removeBankAccount(bankId) }
            )
        }
        ProfileModal.REFERRALS -> {
            ReferralsDialog(
                referralData = referralData,
                onDismiss = { activeModal = null },
                onCopyCode = {
                    snackbarMessage = "Referral code REHO-KEN2026 copied to clipboard!"
                }
            )
        }
        ProfileModal.ABOUT_US -> {
            AboutUsDialog(
                onDismiss = { activeModal = null }
            )
        }
        null -> {}
    }
}

enum class ProfileModal {
    EDIT_PROFILE,
    STATEMENTS_REPORTS,
    NOTIFICATIONS,
    CARD_BANK_SETTINGS,
    REFERRALS,
    ABOUT_US
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    label: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(BluePrimary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = BluePrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, fontSize = 11.sp, color = Slate500)
            }
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Slate500)
    }
}

// 1. EDIT PROFILE DIALOG
@Composable
fun EditProfileDialog(
    currentProfile: UserProfileData,
    onDismiss: () -> Unit,
    onSave: (name: String, email: String, phone: String, addr: String, bName: String, rc: String, gender: String, state: String) -> Unit
) {
    var fullName by remember { mutableStateOf(currentProfile.fullName) }
    var email by remember { mutableStateOf(currentProfile.email) }
    var phone by remember { mutableStateOf(currentProfile.phone) }
    var address by remember { mutableStateOf(currentProfile.address) }
    var businessName by remember { mutableStateOf(currentProfile.businessName) }
    var rcNumber by remember { mutableStateOf(currentProfile.rcNumber) }
    var gender by remember { mutableStateOf(currentProfile.gender) }
    var stateOfResidence by remember { mutableStateOf(currentProfile.stateOfResidence) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile & Account Details", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Demographics & Contact Info", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BluePrimary)

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_fullname_input")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_email_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("edit_phone_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = { gender = it },
                        label = { Text("Gender") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stateOfResidence,
                        onValueChange = { stateOfResidence = it },
                        label = { Text("State") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Default Pickup / Delivery Address") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text("Business Details", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BluePrimary)

                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it },
                    label = { Text("Registered Business Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = rcNumber,
                    onValueChange = { rcNumber = it },
                    label = { Text("CAC / RC Registration Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(fullName, email, phone, address, businessName, rcNumber, gender, stateOfResidence)
                },
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// 2. STATEMENTS & REPORTS DIALOG
@Composable
fun StatementsAndReportsDialog(
    transactions: List<com.example.data.TransactionEntity>,
    onDismiss: () -> Unit,
    onExportReport: (String) -> Unit
) {
    var selectedTimeframe by remember { mutableStateOf("THIS_MONTH") }

    val totalSpent = transactions.filter { it.amount < 0 }.sumOf { kotlin.math.abs(it.amount) }
    val totalTopup = transactions.filter { it.amount > 0 }.sumOf { it.amount }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Statements & Reports", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Icon(Icons.Outlined.Assessment, contentDescription = null, tint = BluePrimary)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Select Report Period:", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("LAST_7_DAYS", "THIS_MONTH", "LAST_30_DAYS", "ALL_TIME").forEach { period ->
                        Surface(
                            color = if (selectedTimeframe == period) BluePrimary else Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTimeframe = period }
                        ) {
                            Text(
                                text = period.replace("_", " "),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTimeframe == period) Color.White else Slate500,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }

                // Financial Summary Box
                Card(
                    colors = CardDefaults.cardColors(containerColor = Slate900),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Deliveries Spent", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                            Text("₦${totalSpent.toInt()}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Wallet Funded", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                            Text("₦${totalTopup.toInt()}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GreenSuccess)
                        }
                    }
                }

                Text("Itemized Summary (${transactions.size} Records):", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                transactions.take(4).forEach { tx ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(tx.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(tx.dateString, fontSize = 10.sp, color = Slate500)
                        }
                        Text(
                            text = "${if (tx.amount > 0) "+" else ""}₦${kotlin.math.abs(tx.amount).toInt()}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (tx.amount > 0) GreenSuccess else Color(0xFFEF4444)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onExportReport(selectedTimeframe.replace("_", " "))
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                modifier = Modifier.testTag("download_statement_btn")
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export PDF Statement")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

// 3. NOTIFICATION SETTINGS DIALOG
@Composable
fun NotificationSettingsDialog(
    currentPrefs: NotificationPreferences,
    onDismiss: () -> Unit,
    onSave: (push: Boolean, sms: Boolean, driver: Boolean, live: Boolean, promo: Boolean) -> Unit
) {
    var pushEnabled by remember { mutableStateOf(currentPrefs.pushEnabled) }
    var smsDeliveryUpdates by remember { mutableStateOf(currentPrefs.smsDeliveryUpdates) }
    var driverArrivalAlerts by remember { mutableStateOf(currentPrefs.driverArrivalAlerts) }
    var liveTrackingAlerts by remember { mutableStateOf(currentPrefs.liveTrackingAlerts) }
    var promotionalEmails by remember { mutableStateOf(currentPrefs.promotionalEmails) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Notification & Alert Settings", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NotificationToggleRow(
                    label = "Push Notifications",
                    subtitle = "Receive real-time push alerts on phone",
                    checked = pushEnabled,
                    onCheckedChange = { pushEnabled = it }
                )
                NotificationToggleRow(
                    label = "Order Status SMS Alerts",
                    subtitle = "Get SMS notifications for order pick & drop",
                    checked = smsDeliveryUpdates,
                    onCheckedChange = { smsDeliveryUpdates = it }
                )
                NotificationToggleRow(
                    label = "Driver Arrival Proximity",
                    subtitle = "Alert when rider is 5 minutes away",
                    checked = driverArrivalAlerts,
                    onCheckedChange = { driverArrivalAlerts = it }
                )
                NotificationToggleRow(
                    label = "Live Location Tracking",
                    subtitle = "Stream live GPS updates to recipient",
                    checked = liveTrackingAlerts,
                    onCheckedChange = { liveTrackingAlerts = it }
                )
                NotificationToggleRow(
                    label = "Promotional Offers & News",
                    subtitle = "Receive discount codes & campaign emails",
                    checked = promotionalEmails,
                    onCheckedChange = { promotionalEmails = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(pushEnabled, smsDeliveryUpdates, driverArrivalAlerts, liveTrackingAlerts, promotionalEmails) },
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                modifier = Modifier.testTag("save_notifications_btn")
            ) {
                Text("Save Preferences")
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
fun NotificationToggleRow(
    label: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 11.sp, color = Slate500)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = BluePrimary)
        )
    }
}

// 4. CARD & BANK ACCOUNT SETTINGS DIALOG
@Composable
fun CardAndBankSettingsDialog(
    savedCards: List<SavedCard>,
    savedBankAccounts: List<BankAccountData>,
    onDismiss: () -> Unit,
    onAddCardClick: () -> Unit,
    onDeleteCard: (String) -> Unit,
    onSetDefaultCard: (String) -> Unit,
    onAddBank: (bankName: String, accountNumber: String, accountName: String) -> Unit,
    onDeleteBank: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 for Cards, 1 for Bank Accounts
    var showAddBankFields by remember { mutableStateOf(false) }

    var newBankName by remember { mutableStateOf("Guaranty Trust Bank (GTBank)") }
    var newAccountNumber by remember { mutableStateOf("") }
    var newAccountName by remember { mutableStateOf("Ken Nwaeze") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Cards & Bank Accounts", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Manage funding debit cards and payout bank accounts", fontSize = 11.sp, color = Slate500)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Tab Switcher (Cards vs Bank Accounts)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selectedTab == 0) BluePrimary else Color.Transparent)
                            .clickable { selectedTab = 0 },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Debit/Credit Cards (${savedCards.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 0) Color.White else Slate500)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selectedTab == 1) BluePrimary else Color.Transparent)
                            .clickable { selectedTab = 1 },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Bank Accounts (${savedBankAccounts.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 1) Color.White else Slate500)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (selectedTab == 0) {
                    // CARDS TAB
                    savedCards.forEach { card ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CreditCard, contentDescription = null, tint = BluePrimary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("${card.cardBrand} ${card.cardType}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("${card.cardNumber} (Exp: ${card.expiryDate})", fontSize = 11.sp, color = Slate500)
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (card.isDefault) {
                                        Surface(color = GreenSuccess, shape = RoundedCornerShape(4.dp)) {
                                            Text("DEFAULT", fontSize = 8.sp, color = Color.White, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                        }
                                    } else {
                                        TextButton(onClick = { onSetDefaultCard(card.id) }) {
                                            Text("Set Default", fontSize = 10.sp, color = BluePrimary)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteCard(card.id) }, modifier = Modifier.size(24.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // BANK ACCOUNTS TAB
                    savedBankAccounts.forEach { bank ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.AccountBalance, contentDescription = null, tint = BluePrimary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(bank.bankName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("${bank.accountNumber} • ${bank.accountName}", fontSize = 11.sp, color = Slate500)
                                    }
                                }

                                IconButton(onClick = { onDeleteBank(bank.id) }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Bank", tint = Color.Red, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    if (showAddBankFields) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = newBankName,
                            onValueChange = { newBankName = it },
                            label = { Text("Bank Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newAccountNumber,
                            onValueChange = { if (it.length <= 10) newAccountNumber = it.filter { c -> c.isDigit() } },
                            label = { Text("Account Number (10 Digits)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newAccountName,
                            onValueChange = { newAccountName = it },
                            label = { Text("Account Holder Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (newAccountNumber.length == 10) {
                                    onAddBank(newBankName, newAccountNumber, newAccountName)
                                    showAddBankFields = false
                                    newAccountNumber = ""
                                }
                            },
                            enabled = newAccountNumber.length == 10,
                            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        ) {
                            Text("Save Bank Account")
                        }
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showAddBankFields = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+ Add New Payout Bank Account", fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

// 5. REFERRALS DIALOG
@Composable
fun ReferralsDialog(
    referralData: ReferralData,
    onDismiss: () -> Unit,
    onCopyCode: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Refer & Earn", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Share your referral code with business partners & friends to earn ₦500 delivery credit for each successful sign up!",
                    fontSize = 12.sp,
                    color = Slate500
                )

                // Code Banner
                Card(
                    colors = CardDefaults.cardColors(containerColor = BluePrimary.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Your Unique Referral Code:", fontSize = 11.sp, color = Slate500)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = referralData.referralCode,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = BluePrimary,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onCopyCode,
                            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                            modifier = Modifier.testTag("copy_referral_code_btn")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Code & Link", fontSize = 12.sp)
                        }
                    }
                }

                // Stats Box
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Slate900),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Total Earned", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                            Text("₦${referralData.totalEarnedNgn.toInt()}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GreenSuccess)
                        }
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Friends Invited", fontSize = 10.sp, color = Slate500)
                            Text("${referralData.totalFriendsReferred} Users", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Slate900)
                        }
                    }
                }

                Text("Recently Joined Friends:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                referralData.referredFriends.forEach { friend ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(friend, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                        Text("+₦500 Bonus", fontSize = 11.sp, color = GreenSuccess, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

// 6. ABOUT US DIALOG
@Composable
fun AboutUsDialog(
    onDismiss: () -> Unit
) {
    var expandTerms by remember { mutableStateOf(false) }
    var expandPrivacy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = BluePrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("About REHOMOVE", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "REHOMOVE Enterprise Logistics v2.4.0 (Build 108)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BluePrimary
                )

                Text(
                    text = "REHOMOVE is Nigeria's premier technology-driven logistics ecosystem connecting business merchants, express delivery riders, and automated package dispatching seamlessly with real-time tracking.",
                    fontSize = 12.sp,
                    color = Slate500,
                    lineHeight = 16.sp
                )

                Divider()

                // Expandable Terms & Conditions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandTerms = !expandTerms }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Terms & Conditions of Service", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Icon(
                        imageVector = if (expandTerms) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = Slate500
                    )
                }

                AnimatedVisibility(visible = expandTerms) {
                    Text(
                        text = "1. Deliveries are picked up according to user specified origin and destination.\n2. Packages containing restricted items or hazard materials are strictly prohibited.\n3. Insurance coverage applies up to declared item valuation under standard freight terms.",
                        fontSize = 11.sp,
                        color = Slate500,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // Expandable Privacy Policy
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandPrivacy = !expandPrivacy }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Privacy Policy & Data Security", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Icon(
                        imageVector = if (expandPrivacy) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = Slate500
                    )
                }

                AnimatedVisibility(visible = expandPrivacy) {
                    Text(
                        text = "Your personal information, GPS coordinates, and payment records are encrypted using 256-bit AES protocol. We never share user contact details with unauthorized third parties.",
                        fontSize = 11.sp,
                        color = Slate500,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Divider()

                Text("Support & Inquiries:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Email: support@rehomove.com", fontSize = 11.sp, color = Slate500)
                Text("Customer Helpline: +234 (0) 700-REHOMOVE", fontSize = 11.sp, color = Slate500)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
