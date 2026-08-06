package com.example.data.repository

import com.example.data.FirestoreRepository
import com.example.data.UserProfileDoc
import com.example.data.UserWallet
import com.example.data.WalletTransactionDoc
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Repository for managing Firebase Auth user session data, linking it to
 * the Firestore user profiles collection (`user_profiles`), and managing
 * user wallet balances and transaction history in Firestore.
 */
class UserRepository(
    private val firestoreRepository: FirestoreRepository = FirestoreRepository
) {

    private val auth: FirebaseAuth? by lazy {
        runCatching { FirebaseAuth.getInstance() }.getOrNull()
    }

    private val _currentUser = MutableStateFlow<FirebaseUser?>(null)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _userProfile = MutableStateFlow<UserProfileDoc?>(null)
    val userProfile: StateFlow<UserProfileDoc?> = _userProfile.asStateFlow()

    private val _userWallet = MutableStateFlow<UserWallet?>(null)
    val userWallet: StateFlow<UserWallet?> = _userWallet.asStateFlow()

    private val _transactionsHistory = MutableStateFlow<List<WalletTransactionDoc>>(emptyList())
    val transactionsHistory: StateFlow<List<WalletTransactionDoc>> = _transactionsHistory.asStateFlow()

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _currentUser.value = user
        if (user != null) {
            syncProfileFromFirestore(user.uid)
        } else {
            _userProfile.value = null
            _userWallet.value = null
            _transactionsHistory.value = emptyList()
        }
    }

    init {
        runCatching {
            val user = auth?.currentUser
            _currentUser.value = user
            auth?.addAuthStateListener(authStateListener)
        }
        val currentUid = getCurrentUserId()
        if (currentUid != null) {
            syncProfileFromFirestore(currentUid)
        }
    }

    /**
     * Retrieves the current authenticated user's UID or null if not signed in.
     */
    fun getCurrentUserId(): String? = auth?.currentUser?.uid

    /**
     * Retrieves the current authenticated user's email address.
     */
    fun getCurrentUserEmail(): String? = auth?.currentUser?.email

    /**
     * Checks if a user is currently authenticated via Firebase Auth.
     */
    fun isUserLoggedIn(): Boolean = auth?.currentUser != null

    /**
     * Syncs the local profile state and wallet data with Firestore.
     */
    fun syncProfileFromFirestore(uid: String = getCurrentUserId() ?: "") {
        if (uid.isBlank()) return
        firestoreRepository.fetchUserProfile(uid) { doc ->
            if (doc != null) {
                _userProfile.value = doc
                _userWallet.value = UserWallet(
                    userId = doc.uid,
                    balance = doc.walletBalance,
                    currency = "NGN",
                    recentTransactions = _transactionsHistory.value
                )
            } else {
                val firebaseUser = auth?.currentUser
                if (firebaseUser != null && firebaseUser.uid == uid) {
                    val initialDoc = UserProfileDoc(
                        uid = firebaseUser.uid,
                        fullName = firebaseUser.displayName ?: "User",
                        email = firebaseUser.email ?: "",
                        role = "BUSINESS",
                        walletBalance = 0.0
                    )
                    _userProfile.value = initialDoc
                    _userWallet.value = UserWallet(
                        userId = initialDoc.uid,
                        balance = 0.0,
                        currency = "NGN"
                    )
                    firestoreRepository.saveUserProfile(initialDoc)
                }
            }
            fetchTransactionHistory(uid)
        }
    }

    /**
     * Fetches the complete transaction history for the user from Firestore.
     */
    fun fetchTransactionHistory(uid: String = getCurrentUserId() ?: "", onResult: ((List<WalletTransactionDoc>) -> Unit)? = null) {
        if (uid.isBlank()) {
            onResult?.invoke(emptyList())
            return
        }
        firestoreRepository.fetchUserTransactions(uid) { transactions ->
            _transactionsHistory.value = transactions
            _userWallet.value = _userWallet.value?.copy(recentTransactions = transactions)
            onResult?.invoke(transactions)
        }
    }

    /**
     * Updates wallet balance in Firestore and records a new transaction history entry.
     *
     * @param amountDelta Positive for top-ups/refunds, negative for payments/deductions.
     * @param title Description/title of the transaction (e.g. "Wallet Top-Up", "Delivery Payment")
     * @param type Category of transaction ("TOP_UP", "DELIVERY_FEE", "REFUND", "PAYOUT")
     */
    fun updateWalletBalance(
        amountDelta: Double,
        title: String,
        type: String = "TOP_UP",
        onComplete: ((Boolean) -> Unit)? = null
    ) {
        val uid = getCurrentUserId() ?: _userProfile.value?.uid ?: "user_default"
        val currentBalance = _userProfile.value?.walletBalance ?: 0.0
        val newBalance = (currentBalance + amountDelta).coerceAtLeast(0.0)

        // 1. Update local user profile & wallet state
        val updatedProfile = _userProfile.value?.copy(
            walletBalance = newBalance,
            updatedAtTimestamp = System.currentTimeMillis()
        ) ?: UserProfileDoc(uid = uid, walletBalance = newBalance)

        _userProfile.value = updatedProfile

        // 2. Format current date string for display
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val dateString = sdf.format(Date())

        // 3. Construct new transaction doc
        val transactionDoc = WalletTransactionDoc(
            transactionId = UUID.randomUUID().toString(),
            userId = uid,
            title = title,
            amount = amountDelta,
            type = type,
            status = "COMPLETED",
            dateString = dateString,
            timestamp = System.currentTimeMillis()
        )

        // 4. Save to Firestore
        firestoreRepository.updateUserWalletBalance(uid, newBalance) { success ->
            if (success) {
                firestoreRepository.saveWalletTransaction(transactionDoc) { txSuccess ->
                    fetchTransactionHistory(uid)
                    onComplete?.invoke(txSuccess)
                }
            } else {
                onComplete?.invoke(false)
            }
        }

        // Update local wallet model immediately for fast UI feedback
        val currentTxList = _transactionsHistory.value.toMutableList().apply {
            add(0, transactionDoc)
        }
        _transactionsHistory.value = currentTxList
        _userWallet.value = UserWallet(
            userId = uid,
            balance = newBalance,
            currency = "NGN",
            recentTransactions = currentTxList,
            lastUpdatedTimestamp = System.currentTimeMillis()
        )
    }

    /**
     * Adds funds to the user's wallet.
     */
    fun topUpWallet(amount: Double, description: String = "Wallet Top-up", onComplete: ((Boolean) -> Unit)? = null) {
        if (amount <= 0.0) {
            onComplete?.invoke(false)
            return
        }
        updateWalletBalance(
            amountDelta = amount,
            title = description,
            type = "TOP_UP",
            onComplete = onComplete
        )
    }

    /**
     * Deducts delivery fee or charges from the user's wallet balance.
     */
    fun deductWallet(amount: Double, description: String = "Delivery Fare Payment", onComplete: ((Boolean) -> Unit)? = null) {
        if (amount <= 0.0) {
            onComplete?.invoke(false)
            return
        }
        updateWalletBalance(
            amountDelta = -amount,
            title = description,
            type = "DELIVERY_FEE",
            onComplete = onComplete
        )
    }

    /**
     * Links and saves user session data into the Firestore `user_profiles` collection.
     */
    fun saveOrUpdateProfile(
        fullName: String,
        email: String,
        role: String = "BUSINESS",
        phone: String = "",
        businessName: String = "",
        vehicleType: String = "",
        rcNumber: String = "",
        onComplete: ((Boolean) -> Unit)? = null
    ) {
        val uid = getCurrentUserId() ?: "user_${System.currentTimeMillis()}"
        val currentDoc = _userProfile.value
        val updatedProfile = UserProfileDoc(
            uid = uid,
            fullName = fullName,
            email = email,
            role = role.uppercase(),
            phone = phone.ifBlank { currentDoc?.phone ?: "" },
            businessName = businessName.ifBlank { currentDoc?.businessName ?: "" },
            vehicleType = vehicleType.ifBlank { currentDoc?.vehicleType ?: "" },
            rcNumber = rcNumber.ifBlank { currentDoc?.rcNumber ?: "" },
            walletBalance = currentDoc?.walletBalance ?: 0.0,
            rating = currentDoc?.rating ?: 5.0f,
            completedDeliveries = currentDoc?.completedDeliveries ?: 0,
            updatedAtTimestamp = System.currentTimeMillis()
        )

        _userProfile.value = updatedProfile
        firestoreRepository.saveUserProfile(updatedProfile, onComplete)
    }

    /**
     * Signs out the current Firebase user and clears profile & wallet session data.
     */
    fun signOut() {
        runCatching { auth?.signOut() }
        _currentUser.value = null
        _userProfile.value = null
        _userWallet.value = null
        _transactionsHistory.value = emptyList()
    }

    fun detachListener() {
        runCatching {
            auth?.removeAuthStateListener(authStateListener)
        }
    }
}
