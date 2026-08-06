package com.example.ui

import android.app.Application
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.database.AppDatabase
import com.example.data.repository.LogisticsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppScreen {
    ONBOARDING,
    SIGN_IN,
    SIGN_UP,
    FORGOT_PASSWORD,
    OTP_VERIFICATION,
    SET_NEW_PASSWORD,
    MAIN_APP
}

enum class MainTab {
    HOME,
    WALLET,
    TRACK,
    PROFILE
}

enum class AdminTab {
    DELIVERIES_MONITOR,
    RIDERS_MANAGEMENT,
    REPORTS_ANALYTICS,
    API_SYSTEM
}

data class RiderAdminModel(
    val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val vehicleModel: String,
    val plateNumber: String,
    val status: String, // "ACTIVE", "SUSPENDED", "DEACTIVATED", "TERMINATED"
    val statusReason: String = "",
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val currentSpeedKmH: Int = 35,
    val batteryPercent: Int = 88,
    val lastPing: String = "2 mins ago",
    val rating: Double,
    val completedDeliveries: Int,
    val activePackageId: String? = "pkg_1",
    val complianceFlags: List<String> = emptyList()
)

data class SavedCard(
    val id: String = UUID.randomUUID().toString(),
    val cardHolderName: String,
    val cardNumber: String,
    val lastFour: String,
    val expiryDate: String,
    val cardType: String = "Debit Card", // "Debit Card" or "Credit Card"
    val cardBrand: String = "Mastercard", // "Mastercard", "Visa", "Verve", "Amex"
    val isDefault: Boolean = false
)

data class BankAccountData(
    val id: String = UUID.randomUUID().toString(),
    val bankName: String,
    val accountNumber: String,
    val accountName: String,
    val isDefault: Boolean = false
)

data class UserProfileData(
    val fullName: String = "Ken Nwaeze",
    val email: String = "nwaezeken@gmail.com",
    val phone: String = "+234 706 448 0655",
    val address: String = "19 Ademola Alabi close, Ikeja, Lagos state",
    val businessName: String = "Ken Logistics & Trading Ltd",
    val rcNumber: String = "RC-984572",
    val gender: String = "Male",
    val stateOfResidence: String = "Lagos State"
)

data class RiderProfileData(
    val fullName: String = "Chinoso James",
    val phone: String = "+234 603 6643 7265",
    val email: String = "chinoso.rider@rehomove.com",
    val vehicleModel: String = "Honda Accord (R-359-224G)",
    val plateNumber: String = "R-359-224G",
    val licenseNumber: String = "DL-9842109-NG",
    val city: String = "Ikeja, Lagos State",
    val isVerified: Boolean = true,
    val rating: Double = 4.9,
    val totalTrips: Int = 142,
    val totalEarningsNgn: Double = 285400.0,
    val todayEarningsNgn: Double = 14500.0,
    val bankAccountName: String = "Chinoso James",
    val bankName: String = "Guaranty Trust Bank (GTBank)",
    val accountNumber: String = "0129847291"
)

data class NotificationPreferences(
    val pushEnabled: Boolean = true,
    val smsDeliveryUpdates: Boolean = true,
    val driverArrivalAlerts: Boolean = true,
    val liveTrackingAlerts: Boolean = true,
    val promotionalEmails: Boolean = false
)

data class ReferralData(
    val referralCode: String = "REHO-KEN2026",
    val totalEarnedNgn: Double = 2500.0,
    val totalFriendsReferred: Int = 5,
    val inviteLink: String = "https://rehomove.com/invite/REHO-KEN2026",
    val referredFriends: List<String> = listOf("Chisom Okeke", "Babatunde Adebayo", "Grace Danjuma", "Emeka Nwosu", "Fatima Bello")
)

data class UpfrontFareResult(
    val totalFare: Double,
    val distanceKm: Double,
    val pricePerKm: Double,
    val isPeakHour: Boolean,
    val peakSurgeFee: Double,
    val instantExpressFee: Double
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String, // "USER" or "SUPPORT" or "RIDER"
    val senderName: String,
    val text: String,
    val time: String = "10:14 AM"
)

class LogisticsViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    val repository = LogisticsRepository(
        database.userDao(),
        database.packageDao(),
        database.transactionDao(),
        database.apiLogDao()
    )

    val userRepository = com.example.data.repository.UserRepository()
    val firestoreUserWallet: StateFlow<UserWallet?> = userRepository.userWallet
    val firestoreTransactions: StateFlow<List<WalletTransactionDoc>> = userRepository.transactionsHistory

    private val _showTransactionHistoryScreen = MutableStateFlow(false)
    val showTransactionHistoryScreen: StateFlow<Boolean> = _showTransactionHistoryScreen.asStateFlow()

    fun toggleTransactionHistoryScreen(show: Boolean) {
        _showTransactionHistoryScreen.value = show
    }

    fun refreshFirestoreTransactions() {
        userRepository.fetchTransactionHistory()
    }

    fun topUpWallet(amount: Double, description: String = "Wallet Top-up") {
        userRepository.topUpWallet(amount, description)
    }

    fun deductWallet(amount: Double, description: String = "Delivery Fare Payment") {
        userRepository.deductWallet(amount, description)
    }

    // Rating System State & Actions
    private val _ratingTargetPackage = MutableStateFlow<PackageEntity?>(null)
    val ratingTargetPackage: StateFlow<PackageEntity?> = _ratingTargetPackage.asStateFlow()

    private val _showRatingDialog = MutableStateFlow(false)
    val showRatingDialog: StateFlow<Boolean> = _showRatingDialog.asStateFlow()

    fun openRatingDialogForPackage(pkg: PackageEntity? = null) {
        _ratingTargetPackage.value = pkg
        _showRatingDialog.value = true
    }

    fun dismissRatingDialog() {
        _showRatingDialog.value = false
        _ratingTargetPackage.value = null
    }

    fun submitRiderRating(ratingDoc: com.example.data.RiderRatingDoc, onComplete: ((Boolean) -> Unit)? = null) {
        com.example.data.FirestoreRepository.saveRiderRating(ratingDoc) { success ->
            if (success) {
                // Also update local package status or notify snackbar
            }
            onComplete?.invoke(success)
        }
    }

    // Scheduled Future Deliveries State & Actions
    private val _scheduledDeliveries = MutableStateFlow<List<com.example.data.ScheduledDeliveryDoc>>(
        listOf(
            com.example.data.ScheduledDeliveryDoc(
                scheduledId = "sch_101",
                packageId = "pkg_sch_1",
                trackingNumber = "SCH-8841-9920",
                recipientName = "Amaka Okafor",
                recipientPhone = "08034567890",
                originAddress = "Mbraugba, Ovom Amaa Asaa",
                destAddress = "45 Factory Road, Aba",
                packageCategory = "Parcel / Package",
                weightKg = 3.2,
                estimatedPrice = 3800.0,
                scheduledDate = "2026-08-08",
                scheduledTime = "09:30 AM",
                status = "PENDING_SCHEDULED",
                notes = "Handle fragile glassware carefully"
            )
        )
    )
    val scheduledDeliveries: StateFlow<List<com.example.data.ScheduledDeliveryDoc>> = _scheduledDeliveries.asStateFlow()

    private val _showScheduleDialog = MutableStateFlow(false)
    val showScheduleDialog: StateFlow<Boolean> = _showScheduleDialog.asStateFlow()

    fun toggleScheduleDialog(show: Boolean) {
        _showScheduleDialog.value = show
    }

    fun scheduleFutureDelivery(doc: com.example.data.ScheduledDeliveryDoc) {
        _scheduledDeliveries.value = listOf(doc) + _scheduledDeliveries.value
        com.example.data.FirestoreRepository.saveScheduledDelivery(doc) { success ->
            if (success) {
                fetchScheduledDeliveries()
            }
        }
    }

    fun fetchScheduledDeliveries(businessId: String = "biz_ken") {
        com.example.data.FirestoreRepository.fetchScheduledDeliveries(businessId) { list ->
            if (list.isNotEmpty()) {
                _scheduledDeliveries.value = list
            }
        }
    }

    // Auth & Navigation States
    private val _currentScreen = MutableStateFlow(AppScreen.ONBOARDING)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _userRole = MutableStateFlow("BUSINESS") // "BUSINESS", "RIDER", "ADMIN"
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _activeTab = MutableStateFlow(MainTab.HOME)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _adminTab = MutableStateFlow(AdminTab.DELIVERIES_MONITOR)
    val adminTab: StateFlow<AdminTab> = _adminTab.asStateFlow()

    private val _currentUserEmail = MutableStateFlow("nwaezeken@gmail.com")
    val currentUserEmail: StateFlow<String> = _currentUserEmail.asStateFlow()

    val currentAccount: StateFlow<UserEntity?> = _currentUserEmail
        .flatMapLatest { email -> database.userDao().getUserByEmail(email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val packages: StateFlow<List<PackageEntity>> = repository.allPackages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userTransactions: StateFlow<List<TransactionEntity>> = repository.getTransactionsForUser("user_ken")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val apiLogs: StateFlow<List<ApiLogEntity>> = repository.allApiLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableRiders: StateFlow<List<UserEntity>> = repository.getRiders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected package for Tracking & Detail View
    private val _selectedTrackingPackageId = MutableStateFlow<String?>("pkg_1")
    val selectedTrackingPackageId: StateFlow<String?> = _selectedTrackingPackageId.asStateFlow()

    val selectedPackage: StateFlow<PackageEntity?> = _selectedTrackingPackageId
        .flatMapLatest { id ->
            if (id != null) database.packageDao().getPackageById(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Package creation state
    private val _showSendPackageModal = MutableStateFlow(false)
    val showSendPackageModal: StateFlow<Boolean> = _showSendPackageModal.asStateFlow()

    // Support & Rider Chat State
    private val _supportMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(sender = "SUPPORT", senderName = "Customer Assistance", text = "Hello, How can I be of assistance today?", time = "09:30 AM"),
            ChatMessage(sender = "USER", senderName = "Ken Nwaeze", text = "Hi, my name is Chisom. I need to clarify a payment dispute", time = "09:32 AM"),
            ChatMessage(sender = "SUPPORT", senderName = "Customer Assistance", text = "Alright, Kindly upload ID", time = "09:33 AM")
        )
    )
    val supportMessages: StateFlow<List<ChatMessage>> = _supportMessages.asStateFlow()

    private val _showSupportChat = MutableStateFlow(false)
    val showSupportChat: StateFlow<Boolean> = _showSupportChat.asStateFlow()

    private val _showRiderChat = MutableStateFlow(false)
    val showRiderChat: StateFlow<Boolean> = _showRiderChat.asStateFlow()

    private val _firestoreRiderChatMessages = MutableStateFlow<List<RiderChatMessageDoc>>(emptyList())
    val firestoreRiderChatMessages: StateFlow<List<RiderChatMessageDoc>> = _firestoreRiderChatMessages.asStateFlow()

    private var riderChatListenerRegistration: com.google.firebase.firestore.ListenerRegistration? = null

    fun toggleRiderChat(show: Boolean, packageId: String = "pkg_1") {
        _showRiderChat.value = show
        if (show) {
            startListeningToRiderChat(packageId)
        } else {
            riderChatListenerRegistration?.remove()
            riderChatListenerRegistration = null
        }
    }

    fun startListeningToRiderChat(packageId: String) {
        riderChatListenerRegistration?.remove()
        riderChatListenerRegistration = FirestoreRepository.listenToRiderChat(packageId) { docs ->
            _firestoreRiderChatMessages.value = docs
        }
    }

    private val _riderMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(sender = "RIDER", senderName = "Chinoso James", text = "Hello, Please check your phone, I just booked you to deliver my stuff", time = "10:00 AM"),
            ChatMessage(sender = "USER", senderName = "Ken", text = "Thank you for contacting me.", time = "10:01 AM"),
            ChatMessage(sender = "RIDER", senderName = "Chinoso James", text = "I am already on my way to the pick up venue.", time = "10:02 AM"),
            ChatMessage(sender = "USER", senderName = "Ken", text = "Alright, I will be waiting", time = "10:03 AM")
        )
    )
    val riderMessages: StateFlow<List<ChatMessage>> = _riderMessages.asStateFlow()

    // Dark Mode state
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Biometric Security state
    private val _isBiometricEnabled = MutableStateFlow(true)
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    fun toggleBiometricEnabled(enabled: Boolean) {
        _isBiometricEnabled.value = enabled
    }

    fun authenticateWithBiometrics(
        activity: FragmentActivity,
        targetRole: String = "BUSINESS",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val manager = com.example.util.BiometricPromptManager(activity)
        val roleTitle = when (targetRole.uppercase()) {
            "RIDER" -> "Rider Account"
            "ADMIN" -> "Admin Portal"
            else -> "Business Account"
        }

        when (val availability = manager.checkBiometricAvailability()) {
            is com.example.util.BiometricStatus.Ready -> {
                manager.promptBiometricAuth(
                    activity = activity,
                    title = "Biometric Sign In",
                    subtitle = "Verify Fingerprint or Face ID to access your $roleTitle",
                    onResult = { result ->
                        when (result) {
                            is com.example.util.BiometricAuthResult.Success -> {
                                setRole(targetRole)
                                navigateTo(AppScreen.MAIN_APP)
                                onSuccess()
                            }
                            is com.example.util.BiometricAuthResult.Error -> {
                                onError(result.message)
                            }
                            is com.example.util.BiometricAuthResult.Failed -> {
                                onError("Biometric verification failed. Please try again.")
                            }
                        }
                    }
                )
            }
            is com.example.util.BiometricStatus.Unavailable -> {
                // If hardware is not present or enrolled in emulator/device, allow rapid fallback authentication for seamless testing
                setRole(targetRole)
                navigateTo(AppScreen.MAIN_APP)
                onSuccess()
            }
        }
    }

    // Saved Payment Cards State
    private val _savedCards = MutableStateFlow<List<SavedCard>>(
        listOf(
            SavedCard(
                id = "card_1",
                cardHolderName = "Ken Nwaeze",
                cardNumber = "•••• •••• •••• 4829",
                lastFour = "4829",
                expiryDate = "12/27",
                cardType = "Debit Card",
                cardBrand = "Mastercard",
                isDefault = true
            ),
            SavedCard(
                id = "card_2",
                cardHolderName = "Ken Nwaeze",
                cardNumber = "•••• •••• •••• 1092",
                lastFour = "1092",
                expiryDate = "05/29",
                cardType = "Credit Card",
                cardBrand = "Visa",
                isDefault = false
            )
        )
    )
    val savedCards: StateFlow<List<SavedCard>> = _savedCards.asStateFlow()

    // User Profile Data State
    private val _userProfile = MutableStateFlow(UserProfileData())
    val userProfile: StateFlow<UserProfileData> = _userProfile.asStateFlow()

    // Saved Bank Accounts for Withdrawals/Payouts
    private val _savedBankAccounts = MutableStateFlow<List<BankAccountData>>(
        listOf(
            BankAccountData(
                id = "bank_1",
                bankName = "Guaranty Trust Bank (GTBank)",
                accountNumber = "0123456789",
                accountName = "Ken Nwaeze",
                isDefault = true
            ),
            BankAccountData(
                id = "bank_2",
                bankName = "Kuda Microfinance Bank",
                accountNumber = "2098765432",
                accountName = "Ken Nwaeze",
                isDefault = false
            )
        )
    )
    val savedBankAccounts: StateFlow<List<BankAccountData>> = _savedBankAccounts.asStateFlow()

    // Notification Preferences State
    private val _notificationPrefs = MutableStateFlow(NotificationPreferences())
    val notificationPrefs: StateFlow<NotificationPreferences> = _notificationPrefs.asStateFlow()

    // Rider Profile Data State
    private val _riderProfile = MutableStateFlow(RiderProfileData())
    val riderProfile: StateFlow<RiderProfileData> = _riderProfile.asStateFlow()

    // Referral Data State
    private val _referralData = MutableStateFlow(ReferralData())
    val referralData: StateFlow<ReferralData> = _referralData.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedSampleDataIfEmpty()
        }
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun setRole(role: String) {
        _userRole.value = role
    }

    fun selectMainTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun selectAdminTab(tab: AdminTab) {
        _adminTab.value = tab
    }

    fun selectPackageForTracking(packageId: String) {
        _selectedTrackingPackageId.value = packageId
        _activeTab.value = MainTab.TRACK
    }

    fun toggleSendPackageModal(show: Boolean) {
        _showSendPackageModal.value = show
    }

    fun toggleSupportChat(show: Boolean) {
        _showSupportChat.value = show
    }

    fun toggleRiderChat(show: Boolean) {
        _showRiderChat.value = show
    }

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    fun sendSupportMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(sender = "USER", senderName = "Ken", text = text)
        _supportMessages.value = _supportMessages.value + userMsg

        // Simulate Support Agent response
        viewModelScope.launch {
            kotlinx.coroutines.delay(1000)
            val reply = ChatMessage(
                sender = "SUPPORT",
                senderName = "Customer Assistance",
                text = "Thank you for providing the details! Our REHOMOVE dispatch team is actively processing your request."
            )
            _supportMessages.value = _supportMessages.value + reply
        }
    }

    fun sendRiderMessage(text: String, targetPkg: PackageEntity? = null) {
        if (text.isBlank()) return
        val currentRole = _userRole.value
        val pkg = targetPkg ?: selectedPackage.value
        val pkgId = pkg?.id ?: "pkg_1"
        val trackingNum = pkg?.trackingNumber ?: "R-7458-4567-4434"

        val senderName = if (currentRole == "RIDER") "Chinoso James" else "Ken Nwaeze"
        val userMsg = ChatMessage(
            sender = if (currentRole == "RIDER") "RIDER" else "USER",
            senderName = senderName,
            text = text
        )
        _riderMessages.value = _riderMessages.value + userMsg

        val firestoreMsgDoc = RiderChatMessageDoc(
            messageId = UUID.randomUUID().toString(),
            packageId = pkgId,
            trackingNumber = trackingNum,
            senderId = if (currentRole == "RIDER") "rider_chinoso" else "user_ken",
            senderName = senderName,
            senderRole = currentRole,
            text = text,
            orderSpecificsNote = "Order #$trackingNum • ${pkg?.packageItems ?: "General Order"}",
            timestamp = System.currentTimeMillis()
        )

        FirestoreRepository.sendRiderChatMessage(firestoreMsgDoc)

        // If sent by business owner, simulate automatic rider confirmation if Firestore is delayed
        if (currentRole != "RIDER") {
            viewModelScope.launch {
                kotlinx.coroutines.delay(1200)
                val replyText = "Received! Approaching destination for package #$trackingNum."
                val replyMsg = ChatMessage(
                    sender = "RIDER",
                    senderName = "Chinoso James",
                    text = replyText
                )
                _riderMessages.value = _riderMessages.value + replyMsg

                val riderReplyDoc = RiderChatMessageDoc(
                    messageId = UUID.randomUUID().toString(),
                    packageId = pkgId,
                    trackingNumber = trackingNum,
                    senderId = "rider_chinoso",
                    senderName = "Chinoso James",
                    senderRole = "RIDER",
                    text = replyText,
                    orderSpecificsNote = "Rider update for #$trackingNum",
                    timestamp = System.currentTimeMillis()
                )
                FirestoreRepository.sendRiderChatMessage(riderReplyDoc)
            }
        }
    }

    fun registerWithThirdParty(providerName: String, role: String = "BUSINESS") {
        val email = when (providerName.lowercase()) {
            "google" -> "user.google@gmail.com"
            "apple" -> "user.apple@icloud.com"
            "facebook" -> "user.fb@facebook.com"
            else -> "user.phone@rehomove.com"
        }
        val name = "Auth User ($providerName)"

        _userRole.value = role.uppercase()
        _userProfile.value = _userProfile.value.copy(
            fullName = name,
            email = email
        )
        _currentScreen.value = AppScreen.MAIN_APP

        FirestoreRepository.saveUserProfile(
            UserProfileDoc(
                uid = "user_" + UUID.randomUUID().toString().take(6),
                fullName = name,
                email = email,
                role = role.uppercase()
            )
        )
    }

    fun calculateUpfrontFare(
        weightKg: Double,
        distanceKm: Double = 14.5,
        deliveryType: String = "SAME_DAY",
        isPeakHour: Boolean = false,
        hourOfDay: Int? = null
    ): UpfrontFareResult {
        val result = PricingEngine.calculateUpfrontFare(
            weightKg = weightKg,
            distanceKm = distanceKm,
            deliveryType = deliveryType,
            hourOfDay = hourOfDay,
            forcedPeak = isPeakHour
        )

        return UpfrontFareResult(
            totalFare = result.totalUpfrontFare,
            distanceKm = result.distanceKm,
            pricePerKm = result.pricePerKm,
            isPeakHour = result.isPeakHour,
            peakSurgeFee = result.peakSurgeFee,
            instantExpressFee = result.expressSurcharge
        )
    }

    fun createNewDelivery(
        originAddress: String,
        originState: String,
        originPhone: String,
        destAddress: String,
        destState: String,
        destPhone: String,
        items: String,
        weight: Double,
        worth: Double,
        deliveryType: String,
        paymentMethod: String,
        scheduledDate: String = "",
        scheduledTime: String = ""
    ): String {
        val randomDigits = (1000..9999).random()
        val trackingNum = "R-$randomDigits-4567-${(1000..9999).random()}-5854"
        
        val fareResult = calculateUpfrontFare(
            weightKg = weight,
            distanceKm = 14.5,
            deliveryType = deliveryType,
            isPeakHour = false // Default non-peak
        )
        
        val deliveryFee = fareResult.totalFare
        val instantFee = fareResult.instantExpressFee
        val taxFee = 200.0
        val total = deliveryFee + taxFee
        val pkgId = "pkg_" + UUID.randomUUID().toString().take(8)

        val newPackage = PackageEntity(
            id = pkgId,
            trackingNumber = trackingNum,
            userId = "user_ken",
            userName = "Ken Nwaeze",
            userPhone = "+234 812 345 6789",
            riderId = "rider_1",
            riderName = "Chinoso James",
            riderPhone = "+234 603 6643 7265",
            riderVehicle = "Honda Accord (R-359-224G)",
            originAddress = originAddress.ifBlank { "Mbraugba, Ovom Amaa Asaa" },
            originState = originState.ifBlank { "Abia state" },
            originPhone = originPhone.ifBlank { "+234 56543 96854" },
            destAddress = destAddress.ifBlank { "19 Ademola Alabi close" },
            destState = destState.ifBlank { "Lagos state" },
            destPhone = destPhone.ifBlank { "+234 70644 80655" },
            packageItems = items.ifBlank { "Package Items & Docs" },
            weightKg = if (weight <= 0) 5.0 else weight,
            worthNgn = worth,
            deliveryType = deliveryType,
            status = if (deliveryType == "SCHEDULED") "PENDING_SCHEDULED" else "REQUESTED",
            deliveryFee = deliveryFee,
            instantFee = instantFee,
            taxServiceFee = taxFee,
            totalFee = total,
            paymentMethod = paymentMethod
        )

        viewModelScope.launch {
            repository.createPackage(newPackage)
            _selectedTrackingPackageId.value = pkgId

            if (deliveryType == "SCHEDULED" || scheduledDate.isNotBlank()) {
                val scheduledDoc = com.example.data.ScheduledDeliveryDoc(
                    packageId = pkgId,
                    trackingNumber = trackingNum,
                    businessId = "biz_ken",
                    businessName = "Ken Logistics Ltd",
                    recipientName = "Recipient (${newPackage.destPhone})",
                    recipientPhone = newPackage.destPhone,
                    originAddress = newPackage.originAddress,
                    destAddress = newPackage.destAddress,
                    packageCategory = newPackage.packageItems,
                    weightKg = newPackage.weightKg,
                    estimatedPrice = total,
                    scheduledDate = scheduledDate.ifBlank { "Tomorrow (2026-08-08)" },
                    scheduledTime = scheduledTime.ifBlank { "09:30 AM" },
                    status = "PENDING_SCHEDULED",
                    notes = "Scheduled via Send Package modal"
                )
                scheduleFutureDelivery(scheduledDoc)
            }

            FirestoreRepository.savePricingHistory(
                PricingHistoryDoc(
                    userId = "user_ken",
                    packageId = pkgId,
                    weightKg = newPackage.weightKg,
                    distanceKm = fareResult.distanceKm,
                    pricePerKm = fareResult.pricePerKm,
                    isPeakHour = fareResult.isPeakHour,
                    peakSurgeFee = fareResult.peakSurgeFee,
                    expressSurcharge = fareResult.instantExpressFee,
                    totalUpfrontFare = deliveryFee
                )
            )

            FirestoreRepository.saveDeliveryLog(
                DeliveryLogDoc(
                    packageId = pkgId,
                    trackingNumber = trackingNum,
                    userId = "user_ken",
                    userName = "Ken Nwaeze",
                    originAddress = newPackage.originAddress,
                    destAddress = newPackage.destAddress,
                    status = "REQUESTED",
                    statusNote = "New delivery order created"
                )
            )
        }
        return trackingNum
    }

    fun updateDeliveryStatus(packageId: String, nextStatus: String) {
        viewModelScope.launch {
            repository.updatePackageStatus(packageId, nextStatus)

            FirestoreRepository.saveDeliveryLog(
                DeliveryLogDoc(
                    packageId = packageId,
                    status = nextStatus,
                    statusNote = "Delivery status transitioned to $nextStatus"
                )
            )
        }
    }

    fun assignRiderToPackage(packageId: String, riderId: String, riderName: String) {
        viewModelScope.launch {
            repository.assignRider(packageId, riderId, riderName)
        }
    }

    fun topUpWallet(amount: Double) {
        viewModelScope.launch {
            repository.topUpWallet("user_ken", amount)
        }
    }

    fun addPaymentCard(
        holderName: String,
        cardNumber: String,
        expiryDate: String,
        cvv: String,
        cardType: String,
        cardBrand: String
    ) {
        val cleanNumber = cardNumber.replace(" ", "").replace("-", "")
        val last4 = if (cleanNumber.length >= 4) cleanNumber.takeLast(4) else "1234"
        val maskedNumber = "•••• •••• •••• $last4"
        val newCard = SavedCard(
            cardHolderName = holderName.ifBlank { "Ken Nwaeze" },
            cardNumber = maskedNumber,
            lastFour = last4,
            expiryDate = expiryDate.ifBlank { "12/28" },
            cardType = cardType.ifBlank { "Debit Card" },
            cardBrand = cardBrand.ifBlank { "Mastercard" },
            isDefault = _savedCards.value.isEmpty()
        )
        _savedCards.value = _savedCards.value + newCard
    }

    fun removePaymentCard(cardId: String) {
        _savedCards.value = _savedCards.value.filter { it.id != cardId }
    }

    fun setDefaultCard(cardId: String) {
        _savedCards.value = _savedCards.value.map {
            it.copy(isDefault = (it.id == cardId))
        }
    }

    fun updateUserProfile(
        name: String,
        email: String,
        phone: String,
        address: String,
        businessName: String,
        rcNumber: String,
        gender: String,
        state: String
    ) {
        _userProfile.value = UserProfileData(
            fullName = name.ifBlank { _userProfile.value.fullName },
            email = email.ifBlank { _userProfile.value.email },
            phone = phone.ifBlank { _userProfile.value.phone },
            address = address.ifBlank { _userProfile.value.address },
            businessName = businessName.ifBlank { _userProfile.value.businessName },
            rcNumber = rcNumber.ifBlank { _userProfile.value.rcNumber },
            gender = gender.ifBlank { _userProfile.value.gender },
            stateOfResidence = state.ifBlank { _userProfile.value.stateOfResidence }
        )
    }

    fun addBankAccount(bankName: String, accountNumber: String, accountName: String) {
        val newAccount = BankAccountData(
            bankName = bankName.ifBlank { "Guaranty Trust Bank" },
            accountNumber = accountNumber.ifBlank { "0123456789" },
            accountName = accountName.ifBlank { _userProfile.value.fullName },
            isDefault = _savedBankAccounts.value.isEmpty()
        )
        _savedBankAccounts.value = _savedBankAccounts.value + newAccount
    }

    fun removeBankAccount(bankId: String) {
        _savedBankAccounts.value = _savedBankAccounts.value.filter { it.id != bankId }
    }

    fun updateNotificationPreferences(
        push: Boolean,
        sms: Boolean,
        driverAlerts: Boolean,
        liveTracking: Boolean,
        promo: Boolean
    ) {
        _notificationPrefs.value = NotificationPreferences(
            pushEnabled = push,
            smsDeliveryUpdates = sms,
            driverArrivalAlerts = driverAlerts,
            liveTrackingAlerts = liveTracking,
            promotionalEmails = promo
        )
    }

    fun updateRiderProfile(
        name: String,
        phone: String,
        email: String,
        vehicleModel: String,
        plateNumber: String,
        licenseNumber: String,
        city: String,
        bankName: String,
        accountNumber: String,
        accountName: String
    ) {
        _riderProfile.value = _riderProfile.value.copy(
            fullName = name.ifBlank { _riderProfile.value.fullName },
            phone = phone.ifBlank { _riderProfile.value.phone },
            email = email.ifBlank { _riderProfile.value.email },
            vehicleModel = vehicleModel.ifBlank { _riderProfile.value.vehicleModel },
            plateNumber = plateNumber.ifBlank { _riderProfile.value.plateNumber },
            licenseNumber = licenseNumber.ifBlank { _riderProfile.value.licenseNumber },
            city = city.ifBlank { _riderProfile.value.city },
            bankName = bankName.ifBlank { _riderProfile.value.bankName },
            accountNumber = accountNumber.ifBlank { _riderProfile.value.accountNumber },
            bankAccountName = accountName.ifBlank { _riderProfile.value.bankAccountName }
        )
    }

    fun withdrawRiderEarnings(amount: Double): Boolean {
        val current = _riderProfile.value.todayEarningsNgn
        if (amount > 0 && amount <= current) {
            _riderProfile.value = _riderProfile.value.copy(
                todayEarningsNgn = current - amount
            )
            return true
        }
        return false
    }

    fun fetchDeliveryLogs(packageId: String) {
        // Can query Firestore or local logs
    }

    fun executeApiTestRequest(endpoint: String, method: String, jsonPayload: String) {
        viewModelScope.launch {
            val dateStr = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
            database.apiLogDao().insertLog(
                ApiLogEntity(
                    endpoint = endpoint,
                    method = method,
                    statusCode = 200,
                    payloadSnippet = jsonPayload,
                    responseSnippet = """{"status":"SUCCESS","message":"API Execution completed cleanly","timestamp":"$dateStr"}""",
                    timestampString = dateStr
                )
            )
        }
    }

    // Admin Rider Management & Pinpoint Location State
    private val _adminRiders = MutableStateFlow<List<RiderAdminModel>>(
        listOf(
            RiderAdminModel(
                id = "rider_1",
                name = "Chinoso James",
                phone = "+234 603 6643 7265",
                email = "chinoso.rider@rehomove.com",
                vehicleModel = "Honda Accord (Dispatch Bike)",
                plateNumber = "R-359-224G",
                status = "ACTIVE",
                locationName = "Ikeja City Mall, Lagos",
                latitude = 6.6018,
                longitude = 3.3515,
                currentSpeedKmH = 42,
                batteryPercent = 91,
                lastPing = "Just now",
                rating = 4.9,
                completedDeliveries = 142,
                activePackageId = "R-7458-4567-4434",
                complianceFlags = emptyList()
            ),
            RiderAdminModel(
                id = "rider_2",
                name = "John Joshua",
                phone = "+234 802 9931 0023",
                email = "j.joshua@rehomove.com",
                vehicleModel = "TVS XL100 Motorcycle",
                plateNumber = "LND-452-XY",
                status = "ACTIVE",
                locationName = "Maryland Flyover, Lagos",
                latitude = 6.5684,
                longitude = 3.3683,
                currentSpeedKmH = 38,
                batteryPercent = 78,
                lastPing = "1 min ago",
                rating = 4.8,
                completedDeliveries = 98,
                activePackageId = "R-8841-9920-1120",
                complianceFlags = emptyList()
            ),
            RiderAdminModel(
                id = "rider_3",
                name = "Babatunde Ade",
                phone = "+234 701 5543 2190",
                email = "babatunde.a@rehomove.com",
                vehicleModel = "Bajaj Boxer 150 Express",
                plateNumber = "APP-882-AB",
                status = "SUSPENDED",
                statusReason = "Unauthorized detour & route breach flagged by AI engine",
                locationName = "Surulere Stadium, Lagos",
                latitude = 6.5000,
                longitude = 3.3500,
                currentSpeedKmH = 0,
                batteryPercent = 45,
                lastPing = "12 mins ago",
                rating = 4.1,
                completedDeliveries = 54,
                activePackageId = null,
                complianceFlags = listOf("Route Detour Violation", "Late Pickup Warning")
            ),
            RiderAdminModel(
                id = "rider_4",
                name = "Emmanuel David",
                phone = "+234 813 8820 4410",
                email = "e.david@rehomove.com",
                vehicleModel = "Hauejue Express Bike",
                plateNumber = "EKY-109-YY",
                status = "DEACTIVATED",
                statusReason = "Customer rating dropped below platform threshold (<4.2)",
                locationName = "Yaba Tech Bus Stop, Lagos",
                latitude = 6.5181,
                longitude = 3.3850,
                currentSpeedKmH = 0,
                batteryPercent = 12,
                lastPing = "1 hour ago",
                rating = 3.9,
                completedDeliveries = 32,
                activePackageId = null,
                complianceFlags = listOf("Multiple Customer Complaints", "Delayed Proof of Delivery")
            ),
            RiderAdminModel(
                id = "rider_5",
                name = "Usman Garba",
                phone = "+234 809 1122 3344",
                email = "u.garba@rehomove.com",
                vehicleModel = "Honda Ace 110 Cargo",
                plateNumber = "ABJ-304-CD",
                status = "ACTIVE",
                locationName = "Victoria Island Wharf, Lagos",
                latitude = 6.4281,
                longitude = 3.4219,
                currentSpeedKmH = 28,
                batteryPercent = 84,
                lastPing = "3 mins ago",
                rating = 4.95,
                completedDeliveries = 210,
                activePackageId = "R-1092-3392-8812",
                complianceFlags = emptyList()
            )
        )
    )
    val adminRiders: StateFlow<List<RiderAdminModel>> = _adminRiders.asStateFlow()

    private val _pinpointedRider = MutableStateFlow<RiderAdminModel?>(null)
    val pinpointedRider: StateFlow<RiderAdminModel?> = _pinpointedRider.asStateFlow()

    fun updateRiderStatus(riderId: String, newStatus: String, reason: String = "") {
        _adminRiders.value = _adminRiders.value.map { r ->
            if (r.id == riderId) {
                r.copy(status = newStatus, statusReason = reason)
            } else r
        }
        if (_pinpointedRider.value?.id == riderId) {
            _pinpointedRider.value = _pinpointedRider.value?.copy(status = newStatus, statusReason = reason)
        }
    }

    fun pinpointRiderLocation(rider: RiderAdminModel?) {
        _pinpointedRider.value = rider
    }

    fun adminLogout() {
        _userRole.value = "BUSINESS"
        _currentScreen.value = AppScreen.SIGN_IN
    }
}
