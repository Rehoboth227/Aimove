package com.example.ui.screens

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
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.TransactionEntity
import com.example.ui.LogisticsViewModel
import com.example.ui.SavedCard
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900

@Composable
fun WalletScreen(
    viewModel: LogisticsViewModel,
    transactions: List<TransactionEntity>,
    onTopUpClick: () -> Unit
) {
    val savedCards by viewModel.savedCards.collectAsStateWithLifecycle()
    var showTopUpDialog by remember { mutableStateOf(false) }
    var showAddCardDialog by remember { mutableStateOf(false) }
    var topUpAmountText by remember { mutableStateOf("10000") }
    var selectedFundingCardId by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                text = "Wallet & Payments",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Balance Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BluePrimary),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Ken Nwaeze",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Current balance",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                            Text(
                                text = "₦18,712.00",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Quick Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        WalletQuickAction(
                            icon = Icons.Outlined.AccountBalance,
                            label = "Bank",
                            onClick = { showTopUpDialog = true }
                        )
                        WalletQuickAction(
                            icon = Icons.Outlined.AddCircleOutline,
                            label = "Top Up",
                            onClick = { showTopUpDialog = true }
                        )
                        WalletQuickAction(
                            icon = Icons.Outlined.CreditCard,
                            label = "+ Add Card",
                            onClick = { showAddCardDialog = true }
                        )
                    }
                }
            }
        }

        // SAVED PAYMENT CARDS SECTION
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CreditCard,
                            contentDescription = null,
                            tint = BluePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Saved Debit & Credit Cards",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    TextButton(
                        onClick = { showAddCardDialog = true },
                        modifier = Modifier.testTag("add_card_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Card", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (savedCards.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Outlined.CreditCard, contentDescription = null, tint = Slate500, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No saved debit or credit cards yet", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Slate500)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { showAddCardDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                            ) {
                                Text("+ Add Debit or Credit Card", fontSize = 12.sp)
                            }
                        }
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(savedCards) { card ->
                            SavedCardItem(
                                card = card,
                                onSetDefault = { viewModel.setDefaultCard(card.id) },
                                onDelete = { viewModel.removePaymentCard(card.id) }
                            )
                        }
                    }
                }
            }
        }

        // TRANSACTION HISTORY SECTION
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transaction History",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                TextButton(
                    onClick = { viewModel.toggleTransactionHistoryScreen(true) },
                    modifier = Modifier.testTag("view_full_history_button")
                ) {
                    Text("View All Debits & Credits", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(16.dp))
                }
            }
        }

        items(transactions) { tx ->
            TransactionRowItem(tx)
        }
    }

    // TOP UP DIALOG
    if (showTopUpDialog) {
        AlertDialog(
            onDismissRequest = { showTopUpDialog = false },
            title = { Text("Fund Your Wallet", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Select or enter amount to top up:", fontSize = 13.sp, color = Slate500)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("5000", "10000", "20000").forEach { preset ->
                            OutlinedButton(
                                onClick = { topUpAmountText = preset },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (topUpAmountText == preset) BluePrimary.copy(alpha = 0.1f) else Color.Transparent
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("₦$preset", fontSize = 11.sp, color = BluePrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = topUpAmountText,
                        onValueChange = { topUpAmountText = it },
                        label = { Text("Amount (NGN)") },
                        modifier = Modifier.fillMaxWidth().testTag("topup_amount_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    if (savedCards.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Payment Source:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        savedCards.forEach { card ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedFundingCardId = card.id }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = (selectedFundingCardId == card.id || (selectedFundingCardId.isEmpty() && card.isDefault)),
                                    onClick = { selectedFundingCardId = card.id }
                                )
                                Text("${card.cardBrand} ${card.cardType} (•••• ${card.lastFour})", fontSize = 12.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = topUpAmountText.toDoubleOrNull() ?: 5000.0
                        viewModel.topUpWallet(amt)
                        showTopUpDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    modifier = Modifier.testTag("confirm_topup_button")
                ) {
                    Text("Confirm Top Up")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTopUpDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ADD DEBIT OR CREDIT CARD DIALOG
    if (showAddCardDialog) {
        AddCardDialog(
            onDismiss = { showAddCardDialog = false },
            onAddCard = { name, number, expiry, cvv, type, brand ->
                viewModel.addPaymentCard(name, number, expiry, cvv, type, brand)
                showAddCardDialog = false
            }
        )
    }
}

@Composable
fun SavedCardItem(
    card: SavedCard,
    onSetDefault: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    val gradient = when (card.cardBrand.lowercase()) {
        "visa" -> Brush.linearGradient(listOf(Color(0xFF1A1F71), Color(0xFF2563EB)))
        "mastercard" -> Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFFD97706)))
        "verve" -> Brush.linearGradient(listOf(Color(0xFF065F46), Color(0xFF10B981)))
        else -> Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF0F172A)))
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(260.dp)
            .height(155.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header: Card Type & Brand + Menu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = card.cardType.uppercase(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        if (card.isDefault) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = GreenSuccess,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "DEFAULT",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = Color.White)
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            if (!card.isDefault) {
                                DropdownMenuItem(
                                    text = { Text("Set as Default") },
                                    onClick = {
                                        onSetDefault()
                                        showMenu = false
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Delete Card", color = Color.Red) },
                                onClick = {
                                    onDelete()
                                    showMenu = false
                                }
                            )
                        }
                    }
                }

                // Card Number
                Text(
                    text = card.cardNumber,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 1.5.sp
                )

                // Footer: Holder Name & Expiry + Brand Logo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = card.cardHolderName.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "EXP: ${card.expiryDate}",
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }

                    Text(
                        text = card.cardBrand.uppercase(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun AddCardDialog(
    onDismiss: () -> Unit,
    onAddCard: (holderName: String, cardNumber: String, expiry: String, cvv: String, type: String, brand: String) -> Unit
) {
    var cardHolderName by remember { mutableStateOf("Ken Nwaeze") }
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var cardType by remember { mutableStateOf("Debit Card") } // "Debit Card" or "Credit Card"
    var cardBrand by remember { mutableStateOf("Mastercard") } // "Mastercard", "Visa", "Verve", "Amex"

    val previewGradient = when (cardBrand.lowercase()) {
        "visa" -> Brush.linearGradient(listOf(Color(0xFF1A1F71), Color(0xFF2563EB)))
        "mastercard" -> Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFFD97706)))
        "verve" -> Brush.linearGradient(listOf(Color(0xFF065F46), Color(0xFF10B981)))
        else -> Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF0F172A)))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Debit or Credit Card", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Live Card Preview Graphic
                Card(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(previewGradient)
                            .padding(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = cardType.uppercase(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Text(
                                    text = cardBrand.uppercase(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }

                            val formattedDisplayNumber = if (cardNumber.isBlank()) "•••• •••• •••• ••••"
                            else cardNumber.chunked(4).joinToString(" ")

                            Text(
                                text = formattedDisplayNumber,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = cardHolderName.ifBlank { "CARDHOLDER NAME" }.uppercase(),
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = "EXP: ${expiryDate.ifBlank { "MM/YY" }}",
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                // Card Type Selection: Debit Card vs Credit Card
                Text("Card Type", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Debit Card", "Credit Card").forEach { type ->
                        FilterChip(
                            selected = (cardType == type),
                            onClick = { cardType = type },
                            label = { Text(type, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f).testTag("chip_${type.lowercase().replace(" ", "_")}")
                        )
                    }
                }

                // Card Brand Selection
                Text("Card Brand", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Mastercard", "Visa", "Verve", "Amex").forEach { brand ->
                        FilterChip(
                            selected = (cardBrand == brand),
                            onClick = { cardBrand = brand },
                            label = { Text(brand, fontSize = 10.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OutlinedTextField(
                    value = cardHolderName,
                    onValueChange = { cardHolderName = it },
                    label = { Text("Cardholder Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("card_holder_input")
                )

                OutlinedTextField(
                    value = cardNumber,
                    onValueChange = { if (it.length <= 19) cardNumber = it.filter { char -> char.isDigit() } },
                    label = { Text("Card Number (16 Digits)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("card_number_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { if (it.length <= 5) expiryDate = it },
                        label = { Text("Expiry (MM/YY)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("card_expiry_input")
                    )

                    OutlinedTextField(
                        value = cvv,
                        onValueChange = { if (it.length <= 4) cvv = it.filter { char -> char.isDigit() } },
                        label = { Text("CVV") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("card_cvv_input")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (cardNumber.length >= 12 && expiryDate.isNotBlank()) {
                        onAddCard(cardHolderName, cardNumber, expiryDate, cvv, cardType, cardBrand)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                enabled = cardNumber.length >= 12 && expiryDate.isNotBlank(),
                modifier = Modifier.testTag("save_card_button")
            ) {
                Text("Save Card")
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
fun WalletQuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun TransactionRowItem(tx: TransactionEntity) {
    val isDeposit = tx.amount > 0

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isDeposit) GreenSuccess.copy(alpha = 0.15f) else Color(0xFFEF4444).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDeposit) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                        contentDescription = null,
                        tint = if (isDeposit) GreenSuccess else Color(0xFFEF4444),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(tx.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(tx.dateString, fontSize = 11.sp, color = Slate500)
                }
            }

            Text(
                text = "${if (isDeposit) "+" else ""}₦${kotlin.math.abs(tx.amount)}",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (isDeposit) GreenSuccess else Color(0xFFEF4444)
            )
        }
    }
}
