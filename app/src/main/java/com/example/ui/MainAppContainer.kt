package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.*
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.REHOMOVETheme
import com.example.ui.theme.Slate500

@Composable
fun MainAppContainer(viewModel: LogisticsViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val userRole by viewModel.userRole.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val adminTab by viewModel.adminTab.collectAsStateWithLifecycle()

    val packages by viewModel.packages.collectAsStateWithLifecycle()
    val userTransactions by viewModel.userTransactions.collectAsStateWithLifecycle()
    val apiLogs by viewModel.apiLogs.collectAsStateWithLifecycle()
    val selectedPackage by viewModel.selectedPackage.collectAsStateWithLifecycle()

    val showSendPackageModal by viewModel.showSendPackageModal.collectAsStateWithLifecycle()
    val showSupportChat by viewModel.showSupportChat.collectAsStateWithLifecycle()
    val showRiderChat by viewModel.showRiderChat.collectAsStateWithLifecycle()
    val showTransactionHistoryScreen by viewModel.showTransactionHistoryScreen.collectAsStateWithLifecycle()
    val showRatingDialog by viewModel.showRatingDialog.collectAsStateWithLifecycle()
    val showScheduleDialog by viewModel.showScheduleDialog.collectAsStateWithLifecycle()
    val ratingTargetPackage by viewModel.ratingTargetPackage.collectAsStateWithLifecycle()
    val supportMessages by viewModel.supportMessages.collectAsStateWithLifecycle()
    val riderMessages by viewModel.riderMessages.collectAsStateWithLifecycle()
    val firestoreRiderChatMessages by viewModel.firestoreRiderChatMessages.collectAsStateWithLifecycle()

    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

    REHOMOVETheme(darkTheme = isDarkMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentScreen) {
                AppScreen.ONBOARDING -> OnboardingScreen(viewModel)
                AppScreen.SIGN_IN -> SignInScreen(viewModel)
                AppScreen.SIGN_UP -> SignUpScreen(viewModel)
                AppScreen.FORGOT_PASSWORD -> ForgotPasswordScreen(viewModel)
                AppScreen.OTP_VERIFICATION -> OtpVerificationScreen(viewModel)
                AppScreen.SET_NEW_PASSWORD -> SetNewPasswordScreen(viewModel)

                AppScreen.MAIN_APP -> {
                    if (showTransactionHistoryScreen) {
                        TransactionHistoryScreen(
                            viewModel = viewModel,
                            onBackClick = { viewModel.toggleTransactionHistoryScreen(false) }
                        )
                    } else if (showSupportChat) {
                        SupportChatScreen(
                            viewModel = viewModel,
                            title = "Customer Assistance",
                            messages = supportMessages,
                            onSendMessage = { text -> viewModel.sendSupportMessage(text) },
                            onBack = { viewModel.toggleSupportChat(false) }
                        )
                    } else if (showRiderChat) {
                        RiderOwnerChatScreen(
                            viewModel = viewModel,
                            pkg = selectedPackage ?: packages.firstOrNull(),
                            userRole = userRole,
                            messages = riderMessages,
                            firestoreMessages = firestoreRiderChatMessages,
                            onSendMessage = { text -> viewModel.sendRiderMessage(text, selectedPackage ?: packages.firstOrNull()) },
                            onBack = { viewModel.toggleRiderChat(false) }
                        )
                    } else {
                        Scaffold(
                            bottomBar = {
                                if (userRole == "BUSINESS") {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        windowInsets = WindowInsets.navigationBars
                                    ) {
                                        NavigationBarItem(
                                            selected = (activeTab == MainTab.HOME),
                                            onClick = { viewModel.selectMainTab(MainTab.HOME) },
                                            icon = {
                                                Icon(
                                                    if (activeTab == MainTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                                    contentDescription = "Home"
                                                )
                                            },
                                            label = { Text("Home", fontSize = 11.sp) },
                                            modifier = Modifier.testTag("nav_home")
                                        )

                                        NavigationBarItem(
                                            selected = (activeTab == MainTab.WALLET),
                                            onClick = { viewModel.selectMainTab(MainTab.WALLET) },
                                            icon = {
                                                Icon(
                                                    if (activeTab == MainTab.WALLET) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet,
                                                    contentDescription = "Wallet"
                                                )
                                            },
                                            label = { Text("Wallet", fontSize = 11.sp) },
                                            modifier = Modifier.testTag("nav_wallet")
                                        )

                                        NavigationBarItem(
                                            selected = (activeTab == MainTab.TRACK),
                                            onClick = { viewModel.selectMainTab(MainTab.TRACK) },
                                            icon = {
                                                Icon(
                                                    if (activeTab == MainTab.TRACK) Icons.Filled.LocationOn else Icons.Outlined.LocationOn,
                                                    contentDescription = "Track"
                                                )
                                            },
                                            label = { Text("Track", fontSize = 11.sp) },
                                            modifier = Modifier.testTag("nav_track")
                                        )

                                        NavigationBarItem(
                                            selected = (activeTab == MainTab.PROFILE),
                                            onClick = { viewModel.selectMainTab(MainTab.PROFILE) },
                                            icon = {
                                                Icon(
                                                    if (activeTab == MainTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                                                    contentDescription = "Profile"
                                                )
                                            },
                                            label = { Text("Profile", fontSize = 11.sp) },
                                            modifier = Modifier.testTag("nav_profile")
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (userRole) {
                                    "BUSINESS" -> {
                                        when (activeTab) {
                                            MainTab.HOME -> BusinessHomeScreen(
                                                viewModel = viewModel,
                                                packages = packages,
                                                onOpenSendPackage = { viewModel.toggleSendPackageModal(true) },
                                                onOpenFundWallet = { viewModel.selectMainTab(MainTab.WALLET) },
                                                onOpenCustomerCare = { viewModel.toggleSupportChat(true) },
                                                onBookRider = { viewModel.toggleSendPackageModal(true) }
                                            )
                                            MainTab.WALLET -> WalletScreen(
                                                viewModel = viewModel,
                                                transactions = userTransactions,
                                                onTopUpClick = { }
                                            )
                                            MainTab.TRACK -> TrackingScreen(
                                                viewModel = viewModel,
                                                pkg = selectedPackage,
                                                onOpenRiderChat = { viewModel.toggleRiderChat(true) }
                                            )
                                            MainTab.PROFILE -> ProfileScreen(
                                                viewModel = viewModel,
                                                isDarkMode = isDarkMode,
                                                onToggleDarkMode = { viewModel.toggleDarkMode(it) }
                                            )
                                        }
                                    }

                                    "RIDER" -> RiderDashboardScreen(
                                        viewModel = viewModel,
                                        packages = packages,
                                        onOpenCustomerChat = { viewModel.toggleRiderChat(true) }
                                    )

                                    "ADMIN" -> AdminDashboardScreen(
                                        viewModel = viewModel,
                                        adminTab = adminTab,
                                        packages = packages,
                                        apiLogs = apiLogs,
                                        onSelectAdminTab = { tab -> viewModel.selectAdminTab(tab) }
                                    )
                                }
                            }
                        }
                    }

                    // MODAL SHEET FOR SENDING PACKAGE
                    if (showSendPackageModal) {
                        SendPackageModal(
                            viewModel = viewModel,
                            onDismiss = { viewModel.toggleSendPackageModal(false) }
                        )
                    }

                    // RIDER RATING DIALOG
                    if (showRatingDialog) {
                        val pkg = ratingTargetPackage ?: selectedPackage
                        com.example.ui.components.RiderRatingDialog(
                            packageId = pkg?.id ?: "pkg_1",
                            trackingNumber = pkg?.trackingNumber ?: "R-7458-4567-4434",
                            riderId = "rider_chinoso",
                            riderName = pkg?.riderName ?: "Chinoso James",
                            riderVehicle = pkg?.riderVehicle ?: "Honda Dispatch Bike (LND-452-XY)",
                            onDismissRequest = { viewModel.dismissRatingDialog() },
                            onSubmitRating = { ratingDoc ->
                                viewModel.submitRiderRating(ratingDoc)
                            }
                        )
                    }

                    // SCHEDULE FUTURE DELIVERY DIALOG
                    if (showScheduleDialog) {
                        com.example.ui.components.ScheduleDeliveryDialog(
                            onDismissRequest = { viewModel.toggleScheduleDialog(false) },
                            onScheduleSubmitted = { scheduledDoc ->
                                viewModel.scheduleFutureDelivery(scheduledDoc)
                            }
                        )
                    }
                }
            }
        }
    }
}
