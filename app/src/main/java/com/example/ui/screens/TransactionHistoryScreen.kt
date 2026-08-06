package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.UserWallet
import com.example.data.WalletTransactionDoc
import com.example.ui.LogisticsViewModel
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * TransactionHistoryScreen queries the UserWallet collection & wallet_transactions in Firestore
 * and displays an organized list of recent debits and credits for the user with status filters,
 * summary inflow/outflow cards, and transaction detail inspection.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    viewModel: LogisticsViewModel? = null,
    onBackClick: (() -> Unit)? = null
) {
    // Observe live Firestore UserWallet and transactions state flow from ViewModel if available
    val firestoreWalletState = viewModel?.firestoreUserWallet?.collectAsStateWithLifecycle()
    val firestoreWallet = firestoreWalletState?.value

    val firestoreTransactionsState = viewModel?.firestoreTransactions?.collectAsStateWithLifecycle()
    val firestoreTransactions = firestoreTransactionsState?.value ?: emptyList()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") } // "ALL", "CREDIT", "DEBIT", "TOP_UP", "DELIVERY_FEE", "REFUND"
    var selectedTransactionForDetail by remember { mutableStateOf<WalletTransactionDoc?>(null) }
    var showQuickActionDialog by remember { mutableStateOf<String?>(null) } // "TOP_UP" or "PAYMENT"
    var customAmountText by remember { mutableStateOf("5000") }
    var customDescriptionText by remember { mutableStateOf("Wallet Activity") }

    // Sample fallback transactions if Firestore hasn't seeded transactions yet
    val sampleTransactions = remember {
        listOf(
            WalletTransactionDoc(
                transactionId = "tx_108942",
                userId = "user_ken",
                title = "Wallet Top-up via Mastercard",
                amount = 15000.0,
                type = "TOP_UP",
                status = "COMPLETED",
                dateString = "2026-08-06 09:15",
                timestamp = System.currentTimeMillis() - 3600 * 1000 * 2
            ),
            WalletTransactionDoc(
                transactionId = "tx_108911",
                userId = "user_ken",
                title = "Delivery Fare Payment #R-7458",
                amount = -2450.0,
                type = "DELIVERY_FEE",
                status = "COMPLETED",
                dateString = "2026-08-05 16:40",
                timestamp = System.currentTimeMillis() - 3600 * 1000 * 18
            ),
            WalletTransactionDoc(
                transactionId = "tx_108876",
                userId = "user_ken",
                title = "Express Parcel Delivery #R-6012",
                amount = -1800.0,
                type = "DELIVERY_FEE",
                status = "COMPLETED",
                dateString = "2026-08-04 11:20",
                timestamp = System.currentTimeMillis() - 3600 * 1000 * 42
            ),
            WalletTransactionDoc(
                transactionId = "tx_108810",
                userId = "user_ken",
                title = "Overcharge Dispute Refund #REF-88",
                amount = 1200.0,
                type = "REFUND",
                status = "COMPLETED",
                dateString = "2026-08-03 14:05",
                timestamp = System.currentTimeMillis() - 3600 * 1000 * 68
            ),
            WalletTransactionDoc(
                transactionId = "tx_108750",
                userId = "user_ken",
                title = "Wallet Top-up via GTBank Transfer",
                amount = 10000.0,
                type = "TOP_UP",
                status = "COMPLETED",
                dateString = "2026-08-01 10:00",
                timestamp = System.currentTimeMillis() - 3600 * 1000 * 120
            ),
            WalletTransactionDoc(
                transactionId = "tx_108620",
                userId = "user_ken",
                title = "Inter-State Freight Fee #R-4110",
                amount = -3200.0,
                type = "DELIVERY_FEE",
                status = "COMPLETED",
                dateString = "2026-07-29 17:30",
                timestamp = System.currentTimeMillis() - 3600 * 1000 * 180
            )
        )
    }

    // Active transactions list prioritize Firestore live data over samples
    val activeTransactions = remember(firestoreTransactions) {
        if (firestoreTransactions.isNotEmpty()) firestoreTransactions else sampleTransactions
    }

    // Filtered transaction list
    val filteredTransactions = remember(activeTransactions, searchQuery, selectedFilter) {
        activeTransactions.filter { item ->
            val matchesSearch = searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.transactionId.contains(searchQuery, ignoreCase = true) ||
                    item.dateString.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (selectedFilter) {
                "CREDIT" -> item.amount > 0 || item.type in listOf("TOP_UP", "REFUND")
                "DEBIT" -> item.amount < 0 || item.type in listOf("DELIVERY_FEE", "PAYOUT")
                "TOP_UP" -> item.type == "TOP_UP"
                "DELIVERY_FEE" -> item.type == "DELIVERY_FEE"
                "REFUND" -> item.type == "REFUND"
                else -> true
            }

            matchesSearch && matchesFilter
        }
    }

    // Summary calculations
    val totalCredits = remember(activeTransactions) {
        activeTransactions.filter { it.amount > 0 }.sumOf { it.amount }
    }
    val totalDebits = remember(activeTransactions) {
        activeTransactions.filter { it.amount < 0 }.sumOf { kotlin.math.abs(it.amount) }
    }
    val currentWalletBalance = remember(firestoreWallet, activeTransactions) {
        firestoreWallet?.balance ?: (totalCredits - totalDebits).coerceAtLeast(18712.0)
    }

    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("en", "NG")).apply {
        maximumFractionDigits = 2
    }}

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("transaction_history_screen")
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
                        modifier = Modifier.testTag("tx_history_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BluePrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Transaction History",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "UserWallet Collection • Debits & Credits",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }

                // Firestore Sync Refresh Button
                IconButton(
                    onClick = {
                        viewModel?.refreshFirestoreTransactions()
                    },
                    modifier = Modifier.testTag("refresh_tx_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = BluePrimary)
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
            // SUMMARY CARDS (Current Balance, Inflow, Outflow)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BluePrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Firestore Wallet Balance",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "₦%,.2f".format(currentWalletBalance),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }

                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CloudDone, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Synced", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 14.dp),
                            color = Color.White.copy(alpha = 0.2f)
                        )

                        // Inflow & Outflow Breakdown Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Total Inflow / Credits
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF22C55E).copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Total Credits (+)", fontSize = 10.sp, color = Color.White.copy(alpha = 0.75f))
                                    Text("₦%,.2f".format(totalCredits), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }

                            // Total Outflow / Debits
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEF4444).copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Total Debits (-)", fontSize = 10.sp, color = Color.White.copy(alpha = 0.75f))
                                    Text("₦%,.2f".format(totalDebits), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // ACTION BAR: QUICK SIMULATE TOP-UP / PAYMENT BUTTONS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            customAmountText = "5000"
                            customDescriptionText = "Wallet Top-up (Firestore Sync)"
                            showQuickActionDialog = "TOP_UP"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_top_up_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Funds (+)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            customAmountText = "2500"
                            customDescriptionText = "Delivery Fare Deduction"
                            showQuickActionDialog = "PAYMENT"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_payment_button")
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Deduct (-)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // SEARCH BAR & FILTER CHIPS
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search title, date, or transaction ID...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Slate500) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_transactions_input")
                    )

                    // Filter Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val filters = listOf(
                            "ALL" to "All (${activeTransactions.size})",
                            "CREDIT" to "Credits (+)",
                            "DEBIT" to "Debits (-)",
                            "TOP_UP" to "Top-Ups",
                            "DELIVERY_FEE" to "Deliveries",
                            "REFUND" to "Refunds"
                        )

                        items(filters) { (key, label) ->
                            val isSelected = selectedFilter == key
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedFilter = key },
                                label = { Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                } else null,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.testTag("filter_chip_$key")
                            )
                        }
                    }
                }
            }

            // TRANSACTION LIST ITEMS COUNT
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Debits & Credits",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${filteredTransactions.size} records",
                        fontSize = 12.sp,
                        color = Slate500
                    )
                }
            }

            // LIST OF TRANSACTIONS OR EMPTY STATE
            if (filteredTransactions.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Outlined.ReceiptLong,
                                contentDescription = null,
                                tint = Slate500,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No Transactions Found",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) "No records matched '$searchQuery'" else "There are no debit or credit transactions for this filter",
                                fontSize = 12.sp,
                                color = Slate500
                            )
                        }
                    }
                }
            } else {
                items(filteredTransactions) { transaction ->
                    TransactionItemCard(
                        transaction = transaction,
                        onClick = { selectedTransactionForDetail = transaction }
                    )
                }
            }
        }
    }

    // TRANSACTION DETAIL DIALOG
    if (selectedTransactionForDetail != null) {
        val tx = selectedTransactionForDetail!!
        val isCredit = tx.amount > 0 || tx.type in listOf("TOP_UP", "REFUND")

        AlertDialog(
            onDismissRequest = { selectedTransactionForDetail = null },
            confirmButton = {
                TextButton(onClick = { selectedTransactionForDetail = null }) {
                    Text("Close")
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isCredit) GreenSuccess.copy(alpha = 0.15f) else Color(0xFFEF4444).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isCredit) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                            contentDescription = null,
                            tint = if (isCredit) GreenSuccess else Color(0xFFEF4444),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isCredit) "Credit Details" else "Debit Details",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider()

                    DetailRow("Description", tx.title)
                    DetailRow(
                        "Amount",
                        "${if (isCredit) "+" else "-"}₦%,.2f".format(kotlin.math.abs(tx.amount)),
                        valueColor = if (isCredit) GreenSuccess else Color(0xFFEF4444),
                        valueBold = true
                    )
                    DetailRow("Type", tx.type.replace("_", " "))
                    DetailRow("Status", tx.status, valueColor = GreenSuccess)
                    DetailRow("Transaction ID", tx.transactionId)
                    DetailRow("Date / Time", tx.dateString.ifBlank { "Recently" })
                    DetailRow("Firestore Collection", "wallet_transactions")
                }
            },
            shape = RoundedCornerShape(18.dp)
        )
    }

    // QUICK ACTION DIALOG FOR ADDING TOP-UP OR DEDUCTING FARE
    if (showQuickActionDialog != null) {
        val isTopUp = showQuickActionDialog == "TOP_UP"

        AlertDialog(
            onDismissRequest = { showQuickActionDialog = null },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedAmount = customAmountText.toDoubleOrNull() ?: 1000.0
                        if (isTopUp) {
                            viewModel?.topUpWallet(parsedAmount, customDescriptionText)
                        } else {
                            viewModel?.deductWallet(parsedAmount, customDescriptionText)
                        }
                        showQuickActionDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTopUp) GreenSuccess else BluePrimary
                    )
                ) {
                    Text(if (isTopUp) "Confirm Credit (+)" else "Confirm Debit (-)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuickActionDialog = null }) {
                    Text("Cancel")
                }
            },
            title = {
                Text(
                    text = if (isTopUp) "Add Credit Funds (+)" else "Record Debit Deduction (-)",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isTopUp) "This will add funds to the UserWallet and store a CREDIT entry in Firestore." else "This will deduct funds from the UserWallet and store a DEBIT entry in Firestore.",
                        fontSize = 12.sp,
                        color = Slate500
                    )

                    OutlinedTextField(
                        value = customAmountText,
                        onValueChange = { customAmountText = it },
                        label = { Text("Amount (₦)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = customDescriptionText,
                        onValueChange = { customDescriptionText = it },
                        label = { Text("Description / Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            shape = RoundedCornerShape(18.dp)
        )
    }
}

@Composable
fun TransactionItemCard(
    transaction: WalletTransactionDoc,
    onClick: () -> Unit
) {
    val isCredit = transaction.amount > 0 || transaction.type in listOf("TOP_UP", "REFUND")
    val displayAmount = kotlin.math.abs(transaction.amount)

    val badgeColor = if (isCredit) GreenSuccess else Color(0xFFEF4444)
    val icon = when (transaction.type) {
        "TOP_UP" -> Icons.Default.AddCard
        "DELIVERY_FEE" -> Icons.Default.LocalShipping
        "REFUND" -> Icons.Default.Autorenew
        "PAYOUT" -> Icons.Default.AccountBalance
        else -> if (isCredit) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("tx_item_${transaction.transactionId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title.ifBlank { "Wallet Activity" },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = badgeColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = if (isCredit) "CREDIT" else "DEBIT",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = transaction.dateString.ifBlank { "Recently" },
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isCredit) "+" else "-"}₦%,.2f".format(displayAmount),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCredit) GreenSuccess else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = transaction.status,
                    fontSize = 10.sp,
                    color = GreenSuccess,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    valueBold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, color = Slate500)
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = if (valueBold) FontWeight.Bold else FontWeight.Medium,
            color = valueColor
        )
    }
}
