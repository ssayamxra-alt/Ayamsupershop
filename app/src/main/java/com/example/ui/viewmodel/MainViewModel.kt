package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesManager
import com.example.data.model.AmcContractEntity
import com.example.data.model.AmcContractHelper
import com.example.data.model.AmcContractStatus
import com.example.data.model.AppLang
import com.example.data.model.BankAccountEntity
import com.example.data.model.BankVaultConfig
import com.example.data.model.BarcodeLabelCalculator
import com.example.data.model.BarcodePrintSpec
import com.example.data.model.BookingCategory
import com.example.data.model.BookingStatus
import com.example.data.model.CartLineItem
import com.example.data.model.ColdStorageDateHelper
import com.example.data.model.ConnectionStatus
import com.example.data.model.DeliveryStatus
import com.example.data.model.FarmerSellListingEntity
import com.example.data.model.HardwareDeviceEntity
import com.example.data.model.HardwareInterface
import com.example.data.model.HardwareType
import com.example.data.model.HomeDeliveryEntity
import com.example.data.model.InventoryItemEntity
import com.example.data.model.InvoiceRetentionHelper
import com.example.data.model.LoginPortal
import com.example.data.model.MeasureUnit
import com.example.data.model.OtpSessionState
import com.example.data.model.PaymentMode
import com.example.data.model.PrintSettings
import com.example.data.model.RewardItemEntity
import com.example.data.model.RewardOptionEntity
import com.example.data.model.ServiceBookingEntity
import com.example.data.model.SharedStoreRegistrationEntity
import com.example.data.model.SharedSyncResult
import com.example.data.model.StoreConfigEntity
import com.example.data.model.StoreSyncCodeHelper
import com.example.data.model.StoreSyncLinkState
import com.example.data.model.StoreSyncLinkStatus
import com.example.data.model.TimeSlot
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.UnitConversionHelper
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VaultLedgerEntryEntity
import com.example.data.model.VehicleSubType
import com.example.data.repository.AssignmentAlertPayload
import com.example.data.repository.ErpRepository
import com.example.data.repository.StoreCodeConflictException
import com.example.util.HardwareBridge
import com.example.util.PdfPrintShareHelper
import com.example.util.S
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.security.SecureRandom

enum class PostBillActionType {
    PRINT_BILL,
    SAVE_PDF,
    PRINT_BARCODES,
    SEND_WHATSAPP
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class MainViewModel(
    private val repo: ErpRepository,
    private val currentUserId: String
) : ViewModel() {

    private val prefs: PreferencesManager get() = repo.prefs
    private val secureRandom = SecureRandom()

    private val _cloudSyncError = MutableStateFlow<String?>(null)
    val cloudSyncError: StateFlow<String?> = _cloudSyncError.asStateFlow()

    val language: StateFlow<AppLang> = prefs.languageFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), AppLang.EN
    )

    val storeConfigState: StateFlow<UiState<StoreConfigEntity>> =
        repo.observeStoreConfig(currentUserId)
            .map<StoreConfigEntity, UiState<StoreConfigEntity>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing store config", rootError)
                val msg = rootError.localizedMessage ?: "Failed to sync store config"
                _cloudSyncError.value = msg
                emit(UiState.Error(msg))
            }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val gstNumber: StateFlow<String> = storeConfigState
        .map { state -> (state as? UiState.Success)?.data?.gstNumber ?: "22AAAAA0000A1Z5" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), "22AAAAA0000A1Z5")

    val bankConfig: StateFlow<BankVaultConfig> = storeConfigState
        .map { state -> (state as? UiState.Success)?.data?.toBankVaultConfig() ?: BankVaultConfig() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), BankVaultConfig())

    val printSettings: StateFlow<PrintSettings> = storeConfigState
        .map { state -> (state as? UiState.Success)?.data?.toPrintSettings() ?: PrintSettings() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), PrintSettings())

    private fun <T> Flow<List<T>>.toSafeListStateFlow(label: String): StateFlow<List<T>> =
        map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                val msg = rootError.localizedMessage ?: "Failed to sync $label"
                _cloudSyncError.value = msg
                emit(UiState.Error(msg))
            }
            .map { state -> (state as? UiState.Success)?.data ?: emptyList() }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList()
            )

    val users: StateFlow<List<UserEntity>> =
        repo.observeUsers(currentUserId).toSafeListStateFlow("profiles")

    val inventory: StateFlow<List<InventoryItemEntity>> =
        repo.observeInventory(currentUserId).toSafeListStateFlow("inventory")

    val transactions: StateFlow<List<TransactionEntity>> =
        repo.observeTransactions(currentUserId)
            .map { InvoiceRetentionHelper.filterActive(it) }
            .toSafeListStateFlow("transactions")

    val homeDeliveries: StateFlow<List<HomeDeliveryEntity>> =
        repo.observeHomeDeliveries(currentUserId).toSafeListStateFlow("home_deliveries")

    val serviceBookings: StateFlow<List<ServiceBookingEntity>> =
        repo.observeServiceBookings(currentUserId).toSafeListStateFlow("service_bookings")

    val farmerListings: StateFlow<List<FarmerSellListingEntity>> =
        repo.observeFarmerListings(currentUserId).toSafeListStateFlow("farmer_sell_listings")

    val amcContracts: StateFlow<List<AmcContractEntity>> =
        repo.observeAmcContracts(currentUserId).toSafeListStateFlow("amc_contracts")

    val hardwareDevices: StateFlow<List<HardwareDeviceEntity>> =
        repo.observeHardwareDevices(currentUserId).toSafeListStateFlow("hardware_devices")

    val vaultLedger: StateFlow<List<VaultLedgerEntryEntity>> =
        repo.observeVaultLedger(currentUserId).toSafeListStateFlow("vault_ledger")

    val bankAccounts: StateFlow<List<BankAccountEntity>> =
        repo.observeBankAccounts(currentUserId).toSafeListStateFlow("bank_accounts")

    val rewardOptions: StateFlow<List<RewardOptionEntity>> =
        repo.observeRewardOptions(currentUserId).toSafeListStateFlow("reward_options")

    val rewardItems: StateFlow<List<RewardItemEntity>> =
        repo.observeRewardItems(currentUserId).toSafeListStateFlow("reward_items")

    val storeSyncCode: StateFlow<String> = prefs.storeSyncCodeFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        PreferencesManager.DEFAULT_STORE_CODE
    )

    val incomingSharedRegistrations: StateFlow<List<SharedStoreRegistrationEntity>> =
        repo.observeIncomingSharedRegistrations(currentUserId).toSafeListStateFlow("shared_store_registrations")

    private val _storeSyncLinkState = MutableStateFlow(
        StoreSyncLinkState(
            status = StoreSyncLinkStatus.LINKING,
            activeCode = PreferencesManager.DEFAULT_STORE_CODE
        )
    )
    val storeSyncLinkState: StateFlow<StoreSyncLinkState> = _storeSyncLinkState.asStateFlow()

    private val remoteSyncMutex = Mutex()

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _isSessionReady = MutableStateFlow(false)
    val isSessionReady: StateFlow<Boolean> = _isSessionReady.asStateFlow()

    private val _loginOtpSession = MutableStateFlow(OtpSessionState())
    val loginOtpSession: StateFlow<OtpSessionState> = _loginOtpSession.asStateFlow()

    private val _regOtpSession = MutableStateFlow(OtpSessionState())
    val regOtpSession: StateFlow<OtpSessionState> = _regOtpSession.asStateFlow()

    private val _isVaultUnlocked = MutableStateFlow(false)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    val liveScaleGrams: StateFlow<Int> = HardwareBridge.liveScaleGrams
    val scaleConnected: StateFlow<Boolean> = HardwareBridge.scaleConnected

    private val _posCart = MutableStateFlow<List<CartLineItem>>(emptyList())
    val posCart: StateFlow<List<CartLineItem>> = _posCart.asStateFlow()

    private val _posTransactionType = MutableStateFlow(TransactionType.CUSTOMER_SELL)
    val posTransactionType: StateFlow<TransactionType> = _posTransactionType.asStateFlow()

    private val _posParty = MutableStateFlow<UserEntity?>(null)
    val posParty: StateFlow<UserEntity?> = _posParty.asStateFlow()

    private val _posGstEnabled = MutableStateFlow(true)
    val posGstEnabled: StateFlow<Boolean> = _posGstEnabled.asStateFlow()

    private val _posGstRatePercent = MutableStateFlow(5.0)
    val posGstRatePercent: StateFlow<Double> = _posGstRatePercent.asStateFlow()

    private val _posPartyGstin = MutableStateFlow("")
    val posPartyGstin: StateFlow<String> = _posPartyGstin.asStateFlow()

    private val _shopCart = MutableStateFlow<List<CartLineItem>>(emptyList())
    val shopCart: StateFlow<List<CartLineItem>> = _shopCart.asStateFlow()

    private val _farmerSellCart = MutableStateFlow<List<CartLineItem>>(emptyList())
    val farmerSellCart: StateFlow<List<CartLineItem>> = _farmerSellCart.asStateFlow()

    private val _activeInvoiceModal = MutableStateFlow<TransactionEntity?>(null)
    val activeInvoiceModal: StateFlow<TransactionEntity?> = _activeInvoiceModal.asStateFlow()

    private val _showPostBillActions = MutableStateFlow(false)
    val showPostBillActions: StateFlow<Boolean> = _showPostBillActions.asStateFlow()

    private val _activeInvoiceFromBilling = MutableStateFlow(false)

    private val _navigateToHistoryTrigger = MutableStateFlow(0)
    val navigateToHistoryTrigger: StateFlow<Int> = _navigateToHistoryTrigger.asStateFlow()

    private val _assignmentAlert = MutableStateFlow<AssignmentAlertPayload?>(null)
    val assignmentAlert: StateFlow<AssignmentAlertPayload?> = _assignmentAlert.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessage = _snackbarMessage.asSharedFlow()

    private val _scalePowerOverride = MutableStateFlow<Boolean?>(null)

    val hasConnectedScale: StateFlow<Boolean> = combine(
        hardwareDevices,
        scaleConnected,
        _scalePowerOverride
    ) { devices, direct, override ->
        override ?: (direct || devices.any {
            it.hardwareType == HardwareType.WEIGHING_SCALE && it.status == ConnectionStatus.CONNECTED
        })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), false)

    init {
        viewModelScope.launch {
            val savedId = runCatching { prefs.currentUserIdFlow.first() }.getOrNull()
            if (!savedId.isNullOrBlank()) {
                _currentUser.value = withContext(Dispatchers.IO) {
                    withTimeoutOrNull(3000L) { repo.getUserById(savedId) }
                }
            }
            val initResult = withContext(Dispatchers.IO) {
                withTimeoutOrNull(4000L) { repo.initializeStore(currentUserId) }
            }
            initResult?.onFailure { err ->
                val msg = err.localizedMessage ?: "Failed to initialize cloud store"
                _cloudSyncError.value = msg
                showMessage(msg)
            }
            _isSessionReady.value = true
            if (initResult == null) {
                withContext(Dispatchers.IO) {
                    repo.initializeStore(currentUserId)
                }
            }
        }
        viewModelScope.launch {
            val prunedIds = mutableSetOf<String>()
            repo.observeTransactions(currentUserId)
                .catch { /* handled by stateFlow observer */ }
                .flowOn(Dispatchers.Default)
                .collect { rawList ->
                    val expired = rawList.filter {
                        InvoiceRetentionHelper.isExpired(it) && prunedIds.add(it.invoiceNo)
                    }
                    if (expired.isNotEmpty()) {
                        withContext(Dispatchers.IO) {
                            repo.deleteExpiredTransactions(currentUserId)
                        }
                    }
                }
        }
        viewModelScope.launch {
            storeConfigState.collect { state ->
                val savedCode = (state as? UiState.Success)?.data?.storeSyncCode
                    ?.trim()?.uppercase()?.takeIf { it.length >= 3 }
                if (savedCode != null && _currentUser.value?.role == UserRole.ADMIN) {
                    val currentLocal = runCatching { prefs.storeSyncCodeFlow.first() }.getOrNull()
                    if (currentLocal != savedCode) {
                        prefs.setStoreSyncCode(savedCode)
                    }
                }
            }
        }
        viewModelScope.launch {
            combine(_currentUser, storeSyncCode) { user, code ->
                (user?.role == UserRole.ADMIN) to code
            }
                .distinctUntilChanged()
                .collect { (isAdmin, code) ->
                    if (isAdmin && code.isNotBlank()) {
                        val linkRes = linkAdminDirectory(
                            requestedCode = code,
                            allowAutoSwitchOnDefaultConflict = true,
                            notifyOnAutoSwitch = true
                        )
                        if (linkRes.isSuccess) {
                            performSharedRegistrationSync(silentIfNone = true)
                        }
                    }
                }
        }
        viewModelScope.launch {
            combine(_currentUser, incomingSharedRegistrations) { user, pending ->
                (user?.role == UserRole.ADMIN) to pending.filter { !it.syncedByAdmin }
            }
                .collect { (isAdmin, unsynced) ->
                    if (isAdmin && unsynced.isNotEmpty()) {
                        performSharedRegistrationSync(
                            silentIfNone = true,
                            prefetchedPending = unsynced
                        )
                    }
                }
        }
    }

    private suspend fun linkAdminDirectory(
        requestedCode: String,
        allowAutoSwitchOnDefaultConflict: Boolean,
        notifyOnAutoSwitch: Boolean
    ): Result<String> {
        val cleanRequested = StoreSyncCodeHelper.normalize(requestedCode)
        _storeSyncLinkState.value = StoreSyncLinkState(
            status = StoreSyncLinkStatus.LINKING,
            activeCode = cleanRequested
        )
        val result = withContext(Dispatchers.IO) {
            repo.publishStoreDirectoryAsAdmin(
                storeCode = cleanRequested,
                allowAutoSwitchOnDefaultConflict = allowAutoSwitchOnDefaultConflict
            )
        }
        result.onSuccess { resolvedCode ->
            _storeSyncLinkState.value = StoreSyncLinkState(
                status = StoreSyncLinkStatus.LINKED,
                activeCode = resolvedCode,
                message = ""
            )
            if (notifyOnAutoSwitch && resolvedCode != cleanRequested) {
                showMessage(
                    S.t(
                        language.value,
                        "Code '$cleanRequested' was claimed by another account. Your unique Shop Sync Code is now '$resolvedCode' — share '$resolvedCode' with new customer phones.",
                        "'$cleanRequested' पहले से दूसरे खाते से जुड़ा था। आपका नया शॉप सिंक कोड '$resolvedCode' है — नए ग्राहक फोन में '$resolvedCode' डालें।"
                    )
                )
            }
        }.onFailure { err ->
            val lang = language.value
            val status = if (err is StoreCodeConflictException) {
                StoreSyncLinkStatus.CONFLICT
            } else {
                StoreSyncLinkStatus.ERROR
            }
            val msg = if (err is StoreCodeConflictException) {
                S.t(
                    lang,
                    "Code '${err.code}' is linked to another Google account. Enter a unique Shop Sync Code and tap Link.",
                    "कोड '${err.code}' दूसरे Google खाते से लिंक है। कोई नया शॉप सिंक कोड लिखकर Link दबाएँ।"
                )
            } else {
                err.localizedMessage ?: S.t(lang, "Failed to link Shop Sync Code", "शॉप सिंक कोड लिंक नहीं हो सका")
            }
            _storeSyncLinkState.value = StoreSyncLinkState(
                status = status,
                activeCode = cleanRequested,
                message = msg
            )
        }
        return result
    }

    private suspend fun performSharedRegistrationSync(
        silentIfNone: Boolean,
        prefetchedPending: List<SharedStoreRegistrationEntity>? = null
    ): Result<SharedSyncResult> = remoteSyncMutex.withLock {
        val lang = language.value
        val fetchResult = withContext(Dispatchers.IO) {
            repo.fetchPendingSharedRegistrations(currentUserId)
        }
        val serverPending = fetchResult.getOrNull().orEmpty()
        val combinedPending = (serverPending + prefetchedPending.orEmpty())
            .filter { !it.syncedByAdmin }
            .distinctBy { it.registrationId }

        if (combinedPending.isEmpty()) {
            val activeCode = _storeSyncLinkState.value.activeCode.ifBlank { storeSyncCode.value }
            if (fetchResult.isFailure && !silentIfNone) {
                val err = fetchResult.exceptionOrNull()
                showMessage(err?.localizedMessage ?: S.t(lang, "Failed to check remote registrations", "दूरस्थ ग्राहक जाँच विफल"))
                return@withLock Result.failure(err ?: IllegalStateException("Sync failed"))
            }
            if (!silentIfNone) {
                showMessage(
                    S.t(
                        lang,
                        "No pending remote registrations for Shop Sync Code '$activeCode'.",
                        "शॉप सिंक कोड '$activeCode' पर कोई नया लंबित ग्राहक नहीं मिला।"
                    )
                )
            }
            return@withLock Result.success(SharedSyncResult())
        }

        val syncResult = withContext(Dispatchers.IO) {
            repo.syncIncomingSharedRegistrations(currentUserId, combinedPending)
        }
        syncResult.onSuccess { res ->
            if (res.importedCount > 0) {
                showMessage(
                    S.t(
                        lang,
                        "Synced ${res.importedCount} new remote customer(s) into Admin list!",
                        "${res.importedCount} नए दूरस्थ ग्राहक एडमिन सूची में जुड़ गए!"
                    )
                )
            } else if (!silentIfNone) {
                showMessage(
                    S.t(
                        lang,
                        "Linked ${res.linkedExistingCount} existing customer record(s) (already in Admin list).",
                        "${res.linkedExistingCount} ग्राहक पहले से एडमिन सूची में मौजूद थे, सिंक अपडेट हो गया।"
                    )
                )
            }
        }.onFailure { err ->
            if (!silentIfNone) {
                showMessage(err.localizedMessage ?: "Remote sync failed")
            }
        }
        syncResult
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            prefs.setLanguage(language.value.toggle())
        }
    }

    fun showMessage(msg: String) {
        _snackbarMessage.tryEmit(msg)
    }

    // ==================== MOBILE OTP AUTHENTICATION & REGISTRATION ====================

    fun requestLoginOtp(identifier: String, portal: LoginPortal) {
        viewModelScope.launch {
            val lang = language.value
            val clean = identifier.trim()
            if (clean.isBlank()) {
                showMessage(S.t(lang, "Enter Mobile Number or User ID", "मोबाइल नंबर या यूज़र ID दर्ज करें"))
                return@launch
            }
            val user = repo.findUserForPortal(clean, portal)
            if (user == null) {
                showMessage(
                    S.t(
                        lang,
                        "No registered account found in this portal. Please register first.",
                        "इस पोर्टल में कोई पंजीकृत खाता नहीं मिला। कृपया पहले नया प्रोफ़ाइल बनाएँ।"
                    )
                )
                return@launch
            }
            val otp = (1000 + secureRandom.nextInt(9000)).toString()
            val expiry = System.currentTimeMillis() + 2 * 60 * 1000L
            _loginOtpSession.value = OtpSessionState(
                identifier = clean,
                resolvedUser = user,
                generatedOtp = otp,
                expiresAtMillis = expiry,
                isOtpSent = true,
                dispatchNotice = S.t(
                    lang,
                    "SMS OTP dispatched to ${user.mobile}: $otp (Valid 2 min)",
                    "${user.mobile} पर SMS OTP भेजा गया: $otp (2 मिनट वैध)"
                )
            )
        }
    }

    fun verifyLoginOtp(enteredOtp: String) {
        viewModelScope.launch {
            val lang = language.value
            val session = _loginOtpSession.value
            if (!session.isOtpSent || session.resolvedUser == null) {
                showMessage(S.t(lang, "Please request an OTP first.", "कृपया पहले OTP मँगवाएँ।"))
                return@launch
            }
            if (System.currentTimeMillis() > session.expiresAtMillis) {
                showMessage(S.t(lang, "OTP expired. Please resend OTP.", "OTP की समय-सीमा समाप्त। पुनः भेजें।"))
                return@launch
            }
            if (enteredOtp.trim() != session.generatedOtp) {
                showMessage(S.t(lang, "Invalid 4-digit OTP. Try again.", "अमान्य 4-अंकीय OTP। पुनः प्रयास करें।"))
                return@launch
            }
            val user = session.resolvedUser
            prefs.setCurrentUserId(user.uniqueId)
            _currentUser.value = user
            _loginOtpSession.value = OtpSessionState()
            _isVaultUnlocked.value = false
            if (user.role == UserRole.ADMIN) {
                launch {
                    val linkRes = linkAdminDirectory(
                        requestedCode = storeSyncCode.value,
                        allowAutoSwitchOnDefaultConflict = true,
                        notifyOnAutoSwitch = true
                    )
                    if (linkRes.isSuccess) {
                        performSharedRegistrationSync(silentIfNone = true)
                    }
                }
            }
            showMessage(S.t(lang, "Welcome, ${user.name} (${user.uniqueId})", "स्वागत है, ${user.name} (${user.uniqueId})"))
        }
    }

    fun resetLoginOtp() {
        _loginOtpSession.value = OtpSessionState()
    }

    fun requestRegistrationOtp(mobile: String) {
        viewModelScope.launch {
            val lang = language.value
            val digits = mobile.filter { it.isDigit() }
            if (digits.length != 10) {
                showMessage(S.t(lang, "Enter a valid 10-digit mobile number", "मान्य 10-अंकीय मोबाइल नंबर दर्ज करें"))
                return@launch
            }
            val existing = repo.getUserByMobile(digits)
            if (existing != null) {
                showMessage(
                    S.t(
                        lang,
                        "Mobile $digits is already registered as ${existing.uniqueId}.",
                        "मोबाइल $digits पहले से ${existing.uniqueId} के रूप में पंजीकृत है।"
                    )
                )
                return@launch
            }
            val otp = (1000 + secureRandom.nextInt(9000)).toString()
            _regOtpSession.value = OtpSessionState(
                identifier = digits,
                generatedOtp = otp,
                expiresAtMillis = System.currentTimeMillis() + 2 * 60 * 1000L,
                isOtpSent = true,
                dispatchNotice = S.t(
                    lang,
                    "Registration SMS OTP for $digits: $otp",
                    "$digits के लिए पंजीकरण SMS OTP: $otp"
                )
            )
        }
    }

    fun updateStoreSyncCode(code: String, publishAsAdmin: Boolean = false) {
        viewModelScope.launch {
            val clean = StoreSyncCodeHelper.normalize(code)
            prefs.setStoreSyncCode(clean)
            if (publishAsAdmin && _currentUser.value?.role == UserRole.ADMIN) {
                linkAdminDirectory(
                    requestedCode = clean,
                    allowAutoSwitchOnDefaultConflict = false,
                    notifyOnAutoSwitch = false
                )
                    .onSuccess { resolved ->
                        showMessage(
                            S.t(
                                language.value,
                                "Shop Sync Code '$resolved' linked! New Android device registrations will sync to Admin.",
                                "शॉप सिंक कोड '$resolved' जुड़ गया! नए Android फोन से पंजीकृत ग्राहक एडमिन में दिखेंगे।"
                            )
                        )
                        performSharedRegistrationSync(silentIfNone = true)
                    }
                    .onFailure { err ->
                        showMessage(
                            _storeSyncLinkState.value.message.ifBlank {
                                err.localizedMessage ?: "Failed to publish Shop Sync Code"
                            }
                        )
                    }
            }
        }
    }

    fun syncSharedCustomersNow() {
        viewModelScope.launch {
            val user = _currentUser.value
            if (user?.role != UserRole.ADMIN) return@launch
            val linkResult = linkAdminDirectory(
                requestedCode = storeSyncCode.value,
                allowAutoSwitchOnDefaultConflict = true,
                notifyOnAutoSwitch = true
            )
            if (linkResult.isFailure) {
                showMessage(
                    _storeSyncLinkState.value.message.ifBlank {
                        linkResult.exceptionOrNull()?.localizedMessage ?: "Shop Sync Code link failed"
                    }
                )
                return@launch
            }
            performSharedRegistrationSync(silentIfNone = false)
        }
    }

    fun syncCurrentUserProfileToStore(storeCode: String = storeSyncCode.value) {
        viewModelScope.launch {
            val lang = language.value
            val user = _currentUser.value ?: return@launch
            if (user.role == UserRole.ADMIN) return@launch
            val clean = StoreSyncCodeHelper.normalize(storeCode)
            prefs.setStoreSyncCode(clean)
            withContext(Dispatchers.IO) {
                repo.submitSharedRegistration(user = user, storeCode = clean)
            }
                .onSuccess {
                    showMessage(
                        S.t(
                            lang,
                            "Profile synced to Store '$clean'! Master Admin will see it immediately.",
                            "प्रोफ़ाइल स्टोर '$clean' पर सिंक हो गया! मास्टर एडमिन सूची में तुरंत दिखेगा।"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(
                        err.localizedMessage ?: S.t(
                            lang,
                            "Could not sync to '$clean'. Check Admin's Shop Sync Code.",
                            "'$clean' से सिंक नहीं हो सका। मास्टर एडमिन का शॉप सिंक कोड जाँचें।"
                        )
                    )
                }
        }
    }

    fun completeRegistration(
        name: String,
        mobile: String,
        address: String,
        role: UserRole,
        enteredOtp: String,
        storeCode: String = storeSyncCode.value,
        autoSignIn: Boolean = true,
        onSuccess: (UserEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            val lang = language.value
            if (role == UserRole.STAFF || role == UserRole.ADMIN) {
                showMessage(
                    S.t(
                        lang,
                        "Staff accounts can only be added by Master Admin",
                        "स्टाफ खाता केवल मास्टर एडमिन द्वारा ही बनाया जा सकता है"
                    )
                )
                return@launch
            }
            val digits = mobile.filter { it.isDigit() }
            if (name.isBlank() || digits.length != 10 || address.isBlank()) {
                showMessage(S.t(lang, "Fill Name, 10-digit Mobile & Address", "नाम, 10-अंकीय मोबाइल और पता भरें"))
                return@launch
            }
            val reg = _regOtpSession.value
            if (!reg.isOtpSent || reg.identifier != digits) {
                showMessage(S.t(lang, "Verify mobile with OTP first", "पहले OTP से मोबाइल सत्यापित करें"))
                return@launch
            }
            if (System.currentTimeMillis() > reg.expiresAtMillis) {
                showMessage(S.t(lang, "OTP expired. Resend OTP.", "OTP समाप्त हो गया। पुनः भेजें।"))
                return@launch
            }
            if (enteredOtp.trim() != reg.generatedOtp) {
                showMessage(S.t(lang, "Incorrect 4-digit OTP", "गलत 4-अंकीय OTP"))
                return@launch
            }
            val cleanCode = StoreSyncCodeHelper.normalize(storeCode)
            prefs.setStoreSyncCode(cleanCode)
            repo.registerUserWithSyncOutcome(name, digits, address, role, storeCode = cleanCode)
                .onSuccess { outcome ->
                    val created = outcome.user
                    _regOtpSession.value = OtpSessionState()
                    if (autoSignIn && role != UserRole.VENDOR) {
                        prefs.setCurrentUserId(created.uniqueId)
                        _currentUser.value = created
                    }
                    if (outcome.sharedSynced) {
                        showMessage(
                            S.t(
                                lang,
                                "Profile created (${created.uniqueId}) & synced to store '${outcome.resolvedStoreCode}'!",
                                "प्रोफ़ाइल बन गया (${created.uniqueId}) और स्टोर '${outcome.resolvedStoreCode}' में सिंक हो गया!"
                            )
                        )
                    } else {
                        showMessage(
                            S.t(
                                lang,
                                "Profile created (${created.uniqueId}), but store sync pending: ${outcome.syncWarning ?: "Code '${outcome.resolvedStoreCode}' not linked yet"}.",
                                "प्रोफ़ाइल बन गया (${created.uniqueId}), पर एडमिन सिंक बाकी है: ${outcome.syncWarning ?: "कोड '${outcome.resolvedStoreCode}' अभी लिंक नहीं है"}।"
                            )
                        )
                    }
                    onSuccess(created)
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to create profile")
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            prefs.setCurrentUserId(null)
            _currentUser.value = null
            _isVaultUnlocked.value = false
            _posCart.value = emptyList()
            _posParty.value = null
            _shopCart.value = emptyList()
            _farmerSellCart.value = emptyList()
        }
    }

    fun deleteOwnAccount() {
        viewModelScope.launch {
            val lang = language.value
            val user = _currentUser.value ?: return@launch
            val allowedSelfDeleteRoles = listOf(
                UserRole.CUSTOMER,
                UserRole.FARMER,
                UserRole.TECHNICIAN,
                UserRole.MECHANIC,
                UserRole.DRIVER
            )
            if (user.role !in allowedSelfDeleteRoles) {
                showMessage(
                    S.t(
                        lang,
                        "This account role cannot be self-deleted",
                        "यह खाता भूमिका स्वयं नहीं हटाई जा सकती"
                    )
                )
                return@launch
            }
            repo.deleteUser(user.uniqueId)
                .onSuccess {
                    prefs.setCurrentUserId(null)
                    _currentUser.value = null
                    _isVaultUnlocked.value = false
                    _posCart.value = emptyList()
                    _posParty.value = null
                    _shopCart.value = emptyList()
                    _farmerSellCart.value = emptyList()
                    showMessage(
                        S.t(
                            lang,
                            "Account ${user.uniqueId} (${user.name}) deleted",
                            "खाता ${user.uniqueId} (${user.name}) हटा दिया गया"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: S.t(lang, "Failed to delete account", "खाता हटाने में त्रुटि"))
                }
        }
    }

    // ==================== ADMIN CONFIG & INVENTORY ====================

    fun updateGstNumber(newGst: String) {
        viewModelScope.launch {
            repo.updateStoreGstNumber(newGst)
                .onSuccess {
                    showMessage(S.t(language.value, "GSTIN updated in cloud", "GSTIN क्लाउड में अपडेट किया गया"))
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to update GSTIN")
                }
        }
    }

    fun saveInventoryItem(item: InventoryItemEntity, isNew: Boolean) {
        viewModelScope.launch {
            val withId = if (isNew || item.itemId.isBlank()) {
                item.copy(itemId = repo.generateNextItemId())
            } else {
                item
            }
            val finalItem = if (withId.barcode.isBlank()) {
                withId.copy(barcode = repo.generateBarcode())
            } else {
                withId
            }
            repo.upsertInventoryItem(finalItem)
                .onSuccess {
                    showMessage(
                        S.t(
                            language.value,
                            "Saved ${finalItem.nameEn} (${finalItem.itemId})",
                            "${finalItem.nameHi} (${finalItem.itemId}) सेव किया गया"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to save item")
                }
        }
    }

    fun deleteInventoryItem(itemId: String) {
        viewModelScope.launch {
            repo.deleteInventoryItem(itemId)
                .onSuccess { showMessage(S.t(language.value, "Item deleted", "आइटम हटाया गया")) }
                .onFailure { err -> showMessage(err.localizedMessage ?: "Delete failed") }
        }
    }

    // ==================== USERS & VENDORS ====================

    fun adminSaveUser(
        existingId: String?,
        name: String,
        mobile: String,
        address: String,
        email: String,
        role: UserRole
    ) {
        viewModelScope.launch {
            val digits = mobile.filter { it.isDigit() }
            if (name.isBlank() || digits.length < 10) {
                showMessage(S.t(language.value, "Valid name & 10-digit mobile required", "मान्य नाम और 10-अंकीय मोबाइल आवश्यक"))
                return@launch
            }
            val id = existingId?.takeIf { it.isNotBlank() } ?: repo.generateNextUniqueId(role)
            repo.upsertUser(
                UserEntity(
                    uniqueId = id,
                    name = name.trim(),
                    mobile = digits,
                    address = address.trim(),
                    email = email.trim(),
                    roleName = role.name
                )
            )
                .onSuccess {
                    showMessage(S.t(language.value, "Saved $name ($id)", "$name ($id) सेव किया गया"))
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to save profile")
                }
        }
    }

    fun adminDeleteUser(uniqueId: String) {
        viewModelScope.launch {
            if (uniqueId == "ADM-001") {
                showMessage(S.t(language.value, "Primary Master Admin cannot be deleted", "मुख्य मास्टर एडमिन को हटाया नहीं जा सकता"))
                return@launch
            }
            repo.deleteUser(uniqueId)
                .onSuccess { showMessage(S.t(language.value, "Profile removed", "प्रोफ़ाइल हटाया गया")) }
                .onFailure { err -> showMessage(err.localizedMessage ?: "Failed to delete profile") }
        }
    }

    fun recordVendorPurchase(
        vendor: UserEntity,
        items: List<CartLineItem>,
        paymentMode: PaymentMode,
        notes: String,
        gstEnabled: Boolean = false,
        gstRatePercent: Double = 0.0,
        partyGstin: String = ""
    ) {
        viewModelScope.launch {
            val admin = _currentUser.value ?: return@launch
            if (items.isEmpty()) return@launch
            repo.completePosTransaction(
                type = TransactionType.VENDOR_BUY,
                party = vendor,
                handledBy = admin,
                items = items,
                paymentMode = paymentMode,
                notes = notes,
                gstEnabled = gstEnabled,
                gstRatePercent = gstRatePercent,
                storeGstin = gstNumber.value,
                partyGstin = partyGstin
            )
                .onSuccess { tx ->
                    _activeInvoiceModal.value = tx
                    _showPostBillActions.value = false
                    showMessage(
                        S.t(
                            language.value,
                            "Vendor purchase ${tx.invoiceNo} merged into Joint Inventory!",
                            "विक्रेता खरीदी ${tx.invoiceNo} संयुक्त स्टॉक में जोड़ी गई!"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Vendor purchase failed")
                }
        }
    }

    // ==================== DELIVERIES & BOOKINGS ====================

    fun updateHomeDeliveryStatus(
        delivery: HomeDeliveryEntity,
        newStatus: DeliveryStatus,
        staff: UserEntity? = null
    ) {
        viewModelScope.launch {
            val updated = delivery.copy(
                statusName = newStatus.name,
                assignedStaffId = staff?.uniqueId ?: delivery.assignedStaffId,
                assignedStaffName = staff?.name ?: delivery.assignedStaffName,
                assignedStaffMobile = staff?.mobile ?: delivery.assignedStaffMobile
            )
            repo.updateHomeDelivery(updated)
                .onSuccess {
                    if (staff != null && newStatus == DeliveryStatus.APPROVED_ASSIGNED) {
                        _assignmentAlert.value = repo.buildDeliveryAssignmentPayload(updated, staff)
                        showMessage(
                            S.t(
                                language.value,
                                "Delivery assigned to ${staff.name}. SMS & WhatsApp alerts ready.",
                                "डिलीवरी ${staff.name} को असाइन हुई। SMS व WhatsApp अलर्ट तैयार।"
                            )
                        )
                    } else {
                        showMessage(S.t(language.value, "Delivery updated: ${newStatus.labelEn}", "डिलीवरी अपडेट: ${newStatus.labelHi}"))
                    }
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to update delivery")
                }
        }
    }

    fun deleteHomeDelivery(orderId: String) {
        viewModelScope.launch {
            repo.deleteHomeDelivery(orderId)
                .onSuccess { showMessage(S.t(language.value, "Delivery order deleted", "डिलीवरी ऑर्डर हटाया गया")) }
                .onFailure { err -> showMessage(err.localizedMessage ?: "Failed to delete delivery order") }
        }
    }

    fun completeHomeDeliveryPayment(delivery: HomeDeliveryEntity, paymentMode: PaymentMode) {
        viewModelScope.launch {
            val handler = _currentUser.value ?: return@launch
            repo.completeHomeDeliveryPayment(delivery, handler, paymentMode)
                .onSuccess { tx ->
                    _activeInvoiceFromBilling.value = true
                    _activeInvoiceModal.value = tx
                    _showPostBillActions.value = true
                    showMessage(
                        S.t(
                            language.value,
                            "Delivery invoice ${tx.invoiceNo} saved to Admin, Member & Customer My History!",
                            "डिलीवरी बिल ${tx.invoiceNo} एडमिन, कर्मी व ग्राहक के माय हिस्ट्री में सहेजा गया!"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to settle delivery")
                }
        }
    }

    fun createBooking(
        customer: UserEntity,
        category: BookingCategory,
        vehicleSubType: VehicleSubType,
        workDetailsNo1: String,
        preferredDate: String,
        timeSlot: TimeSlot,
        isHomeService: Boolean,
        previewItems: List<CartLineItem>,
        exitDate: String = "",
        storageDays: Int = 0
    ) {
        viewModelScope.launch {
            val lang = language.value
            if (workDetailsNo1.isBlank()) {
                showMessage(S.t(lang, "Please enter Work Details No-1", "कृपया कार्य विवरण क्र.-1 दर्ज करें"))
                return@launch
            }
            repo.createServiceBooking(
                customer = customer,
                category = category,
                vehicleSubType = vehicleSubType,
                workDetailsNo1 = workDetailsNo1,
                preferredDate = preferredDate,
                timeSlot = timeSlot,
                isHomeService = isHomeService,
                previewItems = previewItems,
                exitDate = exitDate,
                storageDays = storageDays
            )
                .onSuccess { booking ->
                    showMessage(
                        S.t(
                            lang,
                            "Booking #${booking.rowNumber} (${booking.bookingId}) submitted!",
                            "बुकिंग #${booking.rowNumber} (${booking.bookingId}) सबमिट हो गई!"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to submit booking")
                }
        }
    }

    fun assignBookingToMember(booking: ServiceBookingEntity, member: UserEntity) {
        viewModelScope.launch {
            repo.assignServiceBooking(booking, member)
                .onSuccess { payload ->
                    _assignmentAlert.value = payload
                    showMessage(
                        S.t(
                            language.value,
                            "Assigned to ${member.name}. SMS & WhatsApp alerts ready.",
                            "${member.name} को असाइन किया गया। SMS और WhatsApp अलर्ट तैयार।"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Assignment failed")
                }
        }
    }

    fun assignColdStoragePool(booking: ServiceBookingEntity) {
        viewModelScope.launch {
            repo.assignColdStorageToAllStaffPool(booking)
                .onSuccess {
                    showMessage(
                        S.t(
                            language.value,
                            "Cold Storage #${booking.rowNumber} sent to All Staff assigned list (No specific member).",
                            "कोल्ड स्टोरेज #${booking.rowNumber} सभी स्टाफ की असाइन सूची में भेजा गया।"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to open Cold Storage pool")
                }
        }
    }

    fun dismissAssignmentAlert() {
        _assignmentAlert.value = null
    }

    fun updateServiceBooking(booking: ServiceBookingEntity) {
        viewModelScope.launch {
            repo.updateServiceBooking(booking)
                .onSuccess { showMessage(S.t(language.value, "Booking updated", "बुकिंग अपडेट की गई")) }
                .onFailure { err -> showMessage(err.localizedMessage ?: "Booking update failed") }
        }
    }

    fun deleteServiceBooking(bookingId: String) {
        viewModelScope.launch {
            repo.deleteServiceBooking(bookingId)
                .onSuccess { showMessage(S.t(language.value, "Booking deleted", "बुकिंग हटाई गई")) }
                .onFailure { err -> showMessage(err.localizedMessage ?: "Delete booking failed") }
        }
    }

    fun completeServiceJobPayment(
        booking: ServiceBookingEntity,
        items: List<CartLineItem>,
        workDetailsNo2: String,
        paymentMode: PaymentMode
    ) {
        viewModelScope.launch {
            val handler = _currentUser.value ?: return@launch
            val words = workDetailsNo2.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            if (words.isEmpty()) {
                showMessage(
                    S.t(
                        language.value,
                        "Work Details No-2 (technician summary) is mandatory",
                        "कार्य विवरण क्र.-2 (टेक्नीशियन सारांश) अनिवार्य है"
                    )
                )
                return@launch
            }
            repo.completeServiceBookingPayment(
                booking = booking,
                handledBy = handler,
                finalItems = items,
                workDetailsNo2 = workDetailsNo2.trim(),
                paymentMode = paymentMode
            )
                .onSuccess { tx ->
                    _activeInvoiceFromBilling.value = true
                    _activeInvoiceModal.value = tx
                    _showPostBillActions.value = true
                    showMessage(
                        S.t(
                            language.value,
                            "Service invoice ${tx.invoiceNo} saved to Admin, Member & Customer My History!",
                            "सर्विस बिल ${tx.invoiceNo} एडमिन, कर्मी व ग्राहक के माय हिस्ट्री में सहेजा गया!"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to complete service bill")
                }
        }
    }

    // ==================== FARMER PRODUCE SELL LISTINGS ====================

    fun addToFarmerSellCart(item: CartLineItem) {
        _farmerSellCart.value = _farmerSellCart.value + item
    }

    fun updateFarmerSellCartItem(index: Int, updated: CartLineItem) {
        _farmerSellCart.value = _farmerSellCart.value.mapIndexed { idx, old ->
            if (idx == index) updated else old
        }
    }

    fun removeFarmerSellCartItem(index: Int) {
        _farmerSellCart.value = _farmerSellCart.value.filterIndexed { idx, _ -> idx != index }
    }

    fun submitFarmerSellCart(takenFromHome: Boolean, paymentMode: PaymentMode, rewardNote: String = "") {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val items = _farmerSellCart.value
            if (items.isEmpty()) return@launch
            repo.submitFarmerSellListing(user, items, takenFromHome, paymentMode)
                .onSuccess { listing ->
                    _farmerSellCart.value = emptyList()
                    val rewardSuffix = if (rewardNote.isNotBlank()) " • $rewardNote" else ""
                    showMessage(
                        S.t(
                            language.value,
                            "Produce listing ${listing.listingId} sent to Master Admin!$rewardSuffix",
                            "उपज बिक्री लिस्टिंग ${listing.listingId} मास्टर एडमिन को भेजी गई!$rewardSuffix"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to submit listing")
                }
        }
    }

    fun approveAndBuyFarmerListing(listing: FarmerSellListingEntity) {
        viewModelScope.launch {
            val admin = _currentUser.value ?: return@launch
            repo.approveAndBuyFarmerListing(listing, admin)
                .onSuccess { tx ->
                    _activeInvoiceFromBilling.value = true
                    _activeInvoiceModal.value = tx
                    _showPostBillActions.value = true
                    showMessage(
                        S.t(
                            language.value,
                            "Approved & bought! Stock merged into Joint Inventory (${tx.invoiceNo})",
                            "स्वीकृत व खरीदी पूर्ण! स्टॉक संयुक्त इन्वेंटरी में जुड़ा (${tx.invoiceNo})"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to buy produce")
                }
        }
    }

    fun assignFarmerListingPickup(listing: FarmerSellListingEntity, member: UserEntity) {
        viewModelScope.launch {
            repo.assignFarmerListingPickup(listing, member)
                .onSuccess {
                    showMessage(
                        S.t(
                            language.value,
                            "Pickup ${listing.listingId} assigned to ${member.name} (${S.role(language.value, member.role)})",
                            "पिकअप ${listing.listingId} ${member.name} (${S.role(language.value, member.role)}) को असाइन किया गया"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to assign pickup staff")
                }
        }
    }

    fun denyAndDeleteFarmerListing(listingId: String) {
        viewModelScope.launch {
            repo.deleteFarmerListing(listingId)
                .onSuccess { showMessage(S.t(language.value, "Farmer listing denied & removed", "किसान लिस्टिंग अस्वीकृत व हटाई गई")) }
                .onFailure { err -> showMessage(err.localizedMessage ?: "Delete listing failed") }
        }
    }

    // ==================== POS CONSOLE & SHOPPING CART ====================

    fun setLiveScalePower(on: Boolean) {
        _scalePowerOverride.value = on
        HardwareBridge.setScaleConnection(on)
        showMessage(
            if (on) S.t(language.value, "Digital Weighing Scale ON", "डिजिटल वजन काँटा ON किया गया")
            else S.t(language.value, "Digital Weighing Scale OFF", "डिजिटल वजन काँटा OFF किया गया")
        )
    }

    fun setLiveScaleGrams(grams: Int) {
        if (hasConnectedScale.value) {
            HardwareBridge.setScaleConnection(true)
            HardwareBridge.updateScaleSensorReading(grams)
        }
    }

    fun setPosTransactionType(type: TransactionType) {
        if (type == TransactionType.CUSTOMER_SELL || type == TransactionType.FARMER_BUY) {
            _posTransactionType.value = type
        }
    }

    fun setPosParty(user: UserEntity?) {
        _posParty.value = user
    }

    fun setPosGstEnabled(enabled: Boolean) {
        _posGstEnabled.value = enabled
    }

    fun setPosGstRatePercent(rate: Double) {
        _posGstRatePercent.value = rate.coerceIn(0.0, 100.0)
    }

    fun setPosPartyGstin(gstin: String) {
        _posPartyGstin.value = gstin.uppercase().take(15)
    }

    fun quickRegisterWalkInParty(
        name: String,
        mobile: String,
        address: String,
        role: UserRole
    ) {
        viewModelScope.launch {
            val digits = mobile.filter { it.isDigit() }
            if (name.isBlank() || digits.length != 10) {
                showMessage(S.t(language.value, "Enter Name & 10-digit Mobile", "नाम और 10-अंकीय मोबाइल दर्ज करें"))
                return@launch
            }
            val existing = repo.getUserByMobile(digits)
            if (existing != null) {
                _posParty.value = existing
                showMessage(S.t(language.value, "Party loaded: ${existing.uniqueId}", "पार्टी जोड़ी गई: ${existing.uniqueId}"))
            } else {
                repo.registerUser(
                    name = name,
                    mobile = digits,
                    address = address.ifBlank { "MAHULI CHAUK" },
                    role = role
                )
                    .onSuccess { party ->
                        _posParty.value = party
                        showMessage(S.t(language.value, "Party loaded: ${party.uniqueId}", "पार्टी जोड़ी गई: ${party.uniqueId}"))
                    }
                    .onFailure { err ->
                        showMessage(err.localizedMessage ?: "Failed to register walk-in party")
                    }
            }
        }
    }

    fun addItemToPosCart(
        item: InventoryItemEntity?,
        manualName: String,
        unit: MeasureUnit,
        quantity: Double,
        customBuyingRate: Double,
        mode: TransactionType,
        notes: String = ""
    ) {
        if (_posTransactionType.value != mode && _posCart.value.isNotEmpty()) {
            _posCart.value = emptyList()
        }
        _posTransactionType.value = mode

        val finalUnit: MeasureUnit
        val finalQty: Double
        if (unit == MeasureUnit.GRAM && quantity >= 1000.0) {
            finalUnit = MeasureUnit.KILOGRAMS
            finalQty = quantity / 1000.0
        } else {
            finalUnit = unit
            finalQty = quantity
        }

        val canEditBuyRate = item == null || item.unit.isWeighingScaleUnit
        val rateToUse = if (mode == TransactionType.CUSTOMER_SELL) {
            if (item != null) {
                UnitConversionHelper.convertRate(item.sellingPrice, item.unit, finalUnit)
            } else {
                customBuyingRate
            }
        } else {
            if (item == null) {
                customBuyingRate
            } else if (!canEditBuyRate) {
                UnitConversionHelper.convertRate(item.buyingRate, item.unit, finalUnit)
            } else if (kotlin.math.abs(customBuyingRate - item.buyingRate) < 0.0001) {
                UnitConversionHelper.convertRate(item.buyingRate, item.unit, finalUnit)
            } else {
                customBuyingRate
            }
        }

        val isLocked = mode == TransactionType.CUSTOMER_SELL || (item != null && !item.unit.isWeighingScaleUnit)

        val line = CartLineItem(
            itemId = item?.itemId ?: "MAN-${System.currentTimeMillis().toString().takeLast(4)}",
            itemName = item?.nameEn ?: manualName.trim(),
            itemNameHi = item?.nameHi ?: manualName.trim(),
            unitName = finalUnit.name,
            quantity = finalQty,
            rate = rateToUse,
            rateLocked = isLocked,
            manualEntry = item == null,
            notes = notes
        )
        _posCart.value = _posCart.value + line
    }

    fun updatePosCartLine(index: Int, updated: CartLineItem) {
        _posCart.value = _posCart.value.mapIndexed { idx, old ->
            if (idx == index) updated else old
        }
    }

    fun removePosCartLine(index: Int) {
        _posCart.value = _posCart.value.filterIndexed { idx, _ -> idx != index }
    }

    fun checkoutPosCart(paymentMode: PaymentMode, notes: String = "", onCleared: () -> Unit = {}) {
        viewModelScope.launch {
            val lang = language.value
            val handler = _currentUser.value ?: return@launch
            val party = _posParty.value
            val items = _posCart.value
            if (party == null) {
                showMessage(S.t(lang, "Select or register a Customer/Farmer first", "पहले ग्राहक या किसान चुनें / जोड़ें"))
                return@launch
            }
            if (items.isEmpty()) {
                showMessage(S.t(lang, "POS Cart is empty", "POS कार्ट खाली है"))
                return@launch
            }
            repo.completePosTransaction(
                type = _posTransactionType.value,
                party = party,
                handledBy = handler,
                items = items,
                paymentMode = paymentMode,
                notes = notes,
                gstEnabled = _posGstEnabled.value,
                gstRatePercent = _posGstRatePercent.value,
                storeGstin = gstNumber.value,
                partyGstin = _posPartyGstin.value
            )
                .onSuccess { tx ->
                    _posCart.value = emptyList()
                    _posParty.value = null
                    _posPartyGstin.value = ""
                    _activeInvoiceFromBilling.value = true
                    _activeInvoiceModal.value = tx
                    _showPostBillActions.value = true
                    onCleared()
                    showMessage(
                        S.t(
                            lang,
                            "Bill generated: ${tx.invoiceNo} (₹${"%.2f".format(tx.totalAmount)})",
                            "बिल बन गया: ${tx.invoiceNo} (₹${"%.2f".format(tx.totalAmount)})"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Checkout failed")
                }
        }
    }

    fun checkoutPosCartWithAction(
        context: Context,
        paymentMode: PaymentMode,
        notes: String = "",
        action: PostBillActionType,
        onCleared: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val lang = language.value
            val handler = _currentUser.value ?: return@launch
            val items = _posCart.value
            if (items.isEmpty()) {
                showMessage(S.t(lang, "POS Cart is empty", "POS कार्ट खाली है"))
                return@launch
            }
            val mode = _posTransactionType.value
            val resolvedParty = _posParty.value ?: if (mode == TransactionType.CUSTOMER_SELL) {
                UserEntity(
                    uniqueId = "WALKIN",
                    name = S.t(lang, "Walk-In Customer", "वॉक-इन ग्राहक"),
                    mobile = "0000000000",
                    address = "Store Counter",
                    roleName = UserRole.CUSTOMER.name
                )
            } else {
                showMessage(S.t(lang, "Select or register a Farmer first", "पहले किसान चुनें / जोड़ें"))
                return@launch
            }
            repo.completePosTransaction(
                type = mode,
                party = resolvedParty,
                handledBy = handler,
                items = items,
                paymentMode = paymentMode,
                notes = notes,
                gstEnabled = _posGstEnabled.value,
                gstRatePercent = _posGstRatePercent.value,
                storeGstin = gstNumber.value,
                partyGstin = _posPartyGstin.value
            )
                .onSuccess { tx ->
                    _posCart.value = emptyList()
                    _posParty.value = null
                    _posPartyGstin.value = ""
                    closeInvoiceModal()
                    onCleared()
                    dispatchInvoiceAction(context, tx, action)
                    _navigateToHistoryTrigger.value += 1
                    showMessage(
                        S.t(
                            lang,
                            "Invoice ${tx.invoiceNo} saved to My History & Admin History!",
                            "बिल ${tx.invoiceNo} माय हिस्ट्री व एडमिन हिस्ट्री में सहेजा गया!"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Checkout failed")
                }
        }
    }

    fun addToShopCart(item: InventoryItemEntity, qty: Double = 1.0, unit: MeasureUnit = item.unit) {
        val current = _shopCart.value.toMutableList()
        val unitRate = UnitConversionHelper.convertRate(item.sellingPrice, item.unit, unit)
        val idx = current.indexOfFirst { it.itemId == item.itemId && it.unit == unit }
        if (idx >= 0) {
            val old = current[idx]
            current[idx] = old.copy(quantity = old.quantity + qty)
        } else {
            current += CartLineItem(
                itemId = item.itemId,
                itemName = item.nameEn,
                itemNameHi = item.nameHi,
                unitName = unit.name,
                quantity = qty,
                rate = unitRate,
                rateLocked = true
            )
        }
        _shopCart.value = current
    }

    fun addManualToShopCart(line: CartLineItem) {
        if (line.itemName.isBlank() || line.quantity <= 0.0) return
        val current = _shopCart.value.toMutableList()
        val cleanName = line.itemName.trim()
        val idx = current.indexOfFirst {
            it.isManualEntry && it.itemName.equals(cleanName, ignoreCase = true) && it.unit == line.unit
        }
        if (idx >= 0) {
            val old = current[idx]
            current[idx] = old.copy(
                quantity = old.quantity + line.quantity,
                rate = if (line.rate > 0.0) line.rate else old.rate
            )
        } else {
            current += line.copy(
                itemId = line.itemId.ifBlank { "MAN-SHOP-${System.currentTimeMillis().toString().takeLast(4)}" },
                itemName = cleanName,
                itemNameHi = line.itemNameHi.ifBlank { cleanName },
                rateLocked = false,
                manualEntry = true
            )
        }
        _shopCart.value = current
    }

    fun updateShopCartItem(index: Int, updated: CartLineItem) {
        _shopCart.value = _shopCart.value.mapIndexed { idx, old ->
            if (idx == index) updated else old
        }
    }

    fun removeShopCartItem(index: Int) {
        _shopCart.value = _shopCart.value.filterIndexed { idx, _ -> idx != index }
    }

    fun checkoutShopCart(
        address: String,
        paymentMode: PaymentMode,
        isHomeDelivery: Boolean,
        rewardNote: String = ""
    ) {
        viewModelScope.launch {
            val customer = _currentUser.value ?: return@launch
            val items = _shopCart.value
            if (items.isEmpty()) return@launch
            repo.placeHomeDeliveryOrder(customer, address, items, paymentMode, isHomeDelivery, rewardNote)
                .onSuccess { (order, tx) ->
                    _shopCart.value = emptyList()
                    _activeInvoiceFromBilling.value = true
                    _activeInvoiceModal.value = tx
                    _showPostBillActions.value = true
                    showMessage(
                        S.t(
                            language.value,
                            "Order ${order.orderId} & Invoice ${tx.invoiceNo} saved!",
                            "ऑर्डर ${order.orderId} और बिल ${tx.invoiceNo} सहेजा गया!"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to place order")
                }
        }
    }

    fun checkoutShopCartWithAction(
        context: Context,
        address: String,
        paymentMode: PaymentMode,
        isHomeDelivery: Boolean,
        action: PostBillActionType,
        rewardNote: String = ""
    ) {
        viewModelScope.launch {
            val customer = _currentUser.value ?: return@launch
            val items = _shopCart.value
            if (items.isEmpty()) return@launch
            repo.placeHomeDeliveryOrder(customer, address, items, paymentMode, isHomeDelivery, rewardNote)
                .onSuccess { (order, tx) ->
                    _shopCart.value = emptyList()
                    closeInvoiceModal()
                    dispatchInvoiceAction(context, tx, action)
                    _navigateToHistoryTrigger.value += 1
                    showMessage(
                        S.t(
                            language.value,
                            "Invoice ${tx.invoiceNo} (${order.orderId}) saved to My History & Admin History!",
                            "बिल ${tx.invoiceNo} (${order.orderId}) माय हिस्ट्री व एडमिन हिस्ट्री में जुड़ गया!"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to place order")
                }
        }
    }

    // ==================== AMC, HARDWARE & FINANCIAL VAULT ====================

    private fun resolveCustomerAddressForContract(contract: AmcContractEntity): String {
        if (contract.customerAddress.isNotBlank()) return contract.customerAddress
        val cleanMob = contract.customerMobile.filter { it.isDigit() }.takeLast(10)
        val matched = users.value.firstOrNull { u ->
            (contract.customerId.isNotBlank() && u.uniqueId.equals(contract.customerId, ignoreCase = true)) ||
                (cleanMob.length == 10 && u.mobile.filter { it.isDigit() }.takeLast(10) == cleanMob)
        } ?: _currentUser.value?.takeIf { u ->
            (contract.customerId.isNotBlank() && u.uniqueId.equals(contract.customerId, ignoreCase = true)) ||
                (cleanMob.length == 10 && u.mobile.filter { it.isDigit() }.takeLast(10) == cleanMob)
        }
        return matched?.address?.takeIf { it.isNotBlank() } ?: "Mahuli Chauk"
    }

    fun saveAmcContract(contract: AmcContractEntity, isNew: Boolean) {
        viewModelScope.launch {
            val resolvedAddr = resolveCustomerAddressForContract(contract)
            val withDefaults = contract.copy(
                customerAddress = contract.customerAddress.ifBlank { resolvedAddr },
                routineServiceDate = contract.routineServiceDate.ifBlank { contract.startDate }
            )
            val finalContract = if (isNew || withDefaults.contractId.isBlank()) {
                withDefaults.copy(contractId = "AMC-${System.currentTimeMillis().toString().takeLast(5)}")
            } else {
                withDefaults
            }
            repo.upsertAmcContract(finalContract)
                .onSuccess {
                    val msg = when {
                        finalContract.status == AmcContractStatus.APPROVED_ACTIVE ->
                            S.t(language.value, "AMC approved & saved to customer account", "AMC स्वीकृत व ग्राहक खाते में सेव किया गया")
                        finalContract.termsAccepted ->
                            S.t(language.value, "AMC terms accepted & sent to Master Admin", "AMC शर्तें स्वीकार कर मास्टर एडमिन को भेजा गया")
                        else ->
                            S.t(language.value, "AMC draft saved (awaiting customer acceptance)", "AMC ड्राफ्ट सेव किया गया (ग्राहक स्वीकृति लंबित)")
                    }
                    showMessage(msg)
                }
                .onFailure { err -> showMessage(err.localizedMessage ?: "Failed to save AMC") }
        }
    }

    fun approveAmcContract(contract: AmcContractEntity) {
        viewModelScope.launch {
            if (!contract.termsAccepted) {
                showMessage(
                    S.t(
                        language.value,
                        "Customer must accept Terms & Conditions before Master Admin approval.",
                        "मास्टर एडमिन की स्वीकृति से पहले ग्राहक द्वारा नियम स्वीकार करना आवश्यक है।"
                    )
                )
                return@launch
            }
            val today = ColdStorageDateHelper.todayIsoDate()
            val resolvedAddr = resolveCustomerAddressForContract(contract)
            val approved = contract.copy(
                customerAddress = contract.customerAddress.ifBlank { resolvedAddr },
                routineServiceDate = contract.routineServiceDate.ifBlank { contract.startDate },
                active = true,
                statusName = AmcContractStatus.APPROVED_ACTIVE.name,
                termsAccepted = true,
                acceptedAt = contract.acceptedAt.ifBlank { today }
            )
            repo.upsertAmcContract(approved)
                .onSuccess {
                    showMessage(
                        S.t(
                            language.value,
                            "AMC ${contract.contractId} approved & saved to ${contract.customerName}'s account",
                            "AMC ${contract.contractId} स्वीकृत व ${contract.customerName} के खाते में सेव हुआ"
                        )
                    )
                }
                .onFailure { err -> showMessage(err.localizedMessage ?: "Approve AMC failed") }
        }
    }

    fun generateAmcFeeInvoice(
        contract: AmcContractEntity,
        paymentMode: PaymentMode = contract.paymentMode,
        extraNotes: String = ""
    ) {
        viewModelScope.launch {
            val lang = language.value
            val handler = _currentUser.value ?: UserEntity(
                uniqueId = contract.customerId.ifBlank { "COUNTER" },
                name = contract.customerName.ifBlank { "Customer" },
                mobile = contract.customerMobile,
                address = resolveCustomerAddressForContract(contract),
                roleName = UserRole.CUSTOMER.name
            )
            val resolvedAddr = resolveCustomerAddressForContract(contract)
            repo.generateAmcFeeInvoice(
                contract = contract,
                resolvedCustomerAddress = resolvedAddr,
                handledBy = handler,
                paymentMode = paymentMode,
                storeGstin = gstNumber.value,
                extraNotes = extraNotes
            )
                .onSuccess { tx ->
                    openInvoiceModal(tx, showDualActions = true)
                    showMessage(
                        S.t(
                            lang,
                            "AMC Fee Invoice ${tx.invoiceNo} ready (Print / PDF / WhatsApp)!",
                            "AMC शुल्क बिल ${tx.invoiceNo} तैयार है (प्रिंट / PDF / WhatsApp)!"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to generate AMC fee invoice")
                }
        }
    }

    fun printAmcWithTerms(context: Context, contract: AmcContractEntity) {
        val resolvedAddr = resolveCustomerAddressForContract(contract)
        PdfPrintShareHelper.printAmcWithTerms(
            context = context,
            contract = contract,
            customerAddress = resolvedAddr,
            gstNumber = gstNumber.value,
            lang = language.value,
            settings = printSettings.value
        )
    }

    fun shareAmcWithTermsPdf(context: Context, contract: AmcContractEntity) {
        val resolvedAddr = resolveCustomerAddressForContract(contract)
        PdfPrintShareHelper.shareAmcWithTermsPdf(
            context = context,
            contract = contract,
            customerAddress = resolvedAddr,
            gstNumber = gstNumber.value,
            lang = language.value,
            settings = printSettings.value
        )
    }

    fun deleteAmcContract(contractId: String) {
        viewModelScope.launch {
            val existing = amcContracts.value.firstOrNull { it.contractId == contractId }
            if (existing != null && !AmcContractHelper.hasContractEnded(existing)) {
                showMessage(
                    S.t(
                        language.value,
                        "AMC can only be deleted after contract end date (${existing.endDate}).",
                        "AMC अनुबंध केवल समाप्ति तिथि (${existing.endDate}) बीतने के बाद ही हटाया जा सकता है।"
                    )
                )
                return@launch
            }
            repo.deleteAmcContract(contractId)
                .onSuccess { showMessage(S.t(language.value, "Expired AMC Contract deleted", "समाप्त AMC अनुबंध हटाया गया")) }
                .onFailure { err -> showMessage(err.localizedMessage ?: "Delete AMC failed") }
        }
    }

    fun savePrintSettings(settings: PrintSettings) {
        viewModelScope.launch {
            repo.savePrintSettings(settings)
                .onSuccess {
                    showMessage(
                        S.t(
                            language.value,
                            "Print Settings saved (${settings.billPageSize.widthMm}×${settings.billPageSize.heightMm}mm Bill | ${settings.barcodePageSize.widthMm}×${settings.barcodePageSize.heightMm}mm Barcode)",
                            "प्रिंट सेटिंग्स सेव की गईं (${settings.billPageSize.widthMm}×${settings.billPageSize.heightMm}mm बिल | ${settings.barcodePageSize.widthMm}×${settings.barcodePageSize.heightMm}mm बारकोड)"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to save print settings")
                }
        }
    }

    fun printInventoryBarcodes(context: Context, item: InventoryItemEntity, copies: Int = 1) {
        printInventoryBarcodeBatch(
            context = context,
            specs = listOf(
                BarcodePrintSpec(
                    item = item,
                    quantity = 1.0,
                    selectedUnit = item.unit,
                    copies = copies
                )
            )
        )
    }

    fun printInventoryBarcodeBatch(context: Context, specs: List<BarcodePrintSpec>) {
        if (specs.isEmpty()) return
        val requestedTotal = specs.sumOf { it.safeCopies }
        val lines = BarcodeLabelCalculator.expandBatchToCartLines(
            specs = specs,
            maxTotalLabels = BarcodeLabelCalculator.MAX_BATCH_LABELS
        )
        if (lines.isEmpty()) return
        if (requestedTotal > BarcodeLabelCalculator.MAX_BATCH_LABELS) {
            showMessage(
                S.t(
                    language.value,
                    "Printing first ${BarcodeLabelCalculator.MAX_BATCH_LABELS} barcode labels (batch limit).",
                    "एक बार में अधिकतम ${BarcodeLabelCalculator.MAX_BATCH_LABELS} बारकोड लेबल प्रिंट किए जा रहे हैं।"
                )
            )
        }
        PdfPrintShareHelper.printBarcodeLabels(
            context = context,
            items = lines,
            inventory = inventory.value,
            settings = printSettings.value
        )
    }

    fun saveHardwareDevice(
        existingId: String?,
        name: String,
        type: HardwareType,
        iface: HardwareInterface,
        serialNumber: String,
        portOrMac: String,
        defaultPageSizeName: String = ""
    ) {
        viewModelScope.launch {
            val id = existingId ?: "HW-${System.currentTimeMillis()}-${(100..999).random()}"
            val device = HardwareDeviceEntity(
                deviceId = id,
                deviceName = name.trim(),
                hardwareTypeName = type.name,
                connectionInterfaceName = iface.name,
                machineSerialNumber = serialNumber.trim(),
                portOrMacAddress = portOrMac.trim(),
                statusName = ConnectionStatus.CONNECTED.name,
                defaultPageSizeName = defaultPageSizeName
            )
            repo.upsertHardwareDevice(device)
                .onSuccess {
                    if (type == HardwareType.WEIGHING_SCALE) {
                        _scalePowerOverride.value = true
                        HardwareBridge.setScaleConnection(true)
                    }
                    showMessage(S.t(language.value, "Device $name connected", "डिवाइस $name कनेक्ट हुआ"))
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Hardware save failed")
                }
        }
    }

    fun toggleHardwareConnection(context: Context, device: HardwareDeviceEntity) {
        viewModelScope.launch {
            val next = if (device.status == ConnectionStatus.CONNECTED) {
                ConnectionStatus.DISCONNECTED
            } else {
                ConnectionStatus.CONNECTED
            }
            repo.setHardwareStatus(device, next)
                .onSuccess {
                    if (device.hardwareType == HardwareType.WEIGHING_SCALE) {
                        val on = next == ConnectionStatus.CONNECTED
                        _scalePowerOverride.value = on
                        HardwareBridge.setScaleConnection(on)
                    }
                    showMessage(S.t(language.value, "${device.deviceName}: ${next.labelEn}", "${device.deviceName}: ${next.labelHi}"))
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to toggle hardware")
                }
        }
    }

    fun deleteHardwareDevice(deviceId: String) {
        viewModelScope.launch {
            repo.deleteHardwareDevice(deviceId)
                .onSuccess { showMessage(S.t(language.value, "Device removed", "डिवाइस हटाया गया")) }
                .onFailure { err -> showMessage(err.localizedMessage ?: "Delete device failed") }
        }
    }

    fun setupVaultPin(pin: String) {
        viewModelScope.launch {
            if (pin.length != 4 || !pin.all { it.isDigit() }) {
                showMessage(S.t(language.value, "PIN must be 4 digits", "PIN 4 अंकों का होना चाहिए"))
                return@launch
            }
            repo.setupVaultPin(pin)
                .onSuccess {
                    _isVaultUnlocked.value = true
                    showMessage(S.t(language.value, "Financial Vault PIN configured", "फाइनेंशियल वॉल्ट PIN सेट हुआ"))
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to set Vault PIN")
                }
        }
    }

    fun unlockVaultWithPin(pin: String) {
        viewModelScope.launch {
            if (repo.verifyVaultPin(pin)) {
                _isVaultUnlocked.value = true
            } else {
                showMessage(S.t(language.value, "Incorrect Vault PIN", "गलत वॉल्ट PIN"))
            }
        }
    }

    fun lockVault() {
        _isVaultUnlocked.value = false
    }

    fun saveBankDetails(accountNumber: String, holderName: String, ifsc: String, mobile: String) {
        viewModelScope.launch {
            repo.saveBankDetails(accountNumber, holderName, ifsc, mobile)
                .onSuccess {
                    showMessage(S.t(language.value, "Bank account details saved", "बैंक खाता विवरण सेव किया गया"))
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to save bank details")
                }
        }
    }

    fun saveBankAccount(account: BankAccountEntity) {
        viewModelScope.launch {
            val lang = language.value
            if (account.bankName.isBlank() || account.accountNumber.isBlank() || account.accountHolderName.isBlank() || account.ifscCode.isBlank()) {
                showMessage(
                    S.t(
                        lang,
                        "Fill Bank Name, Account No, Holder Name & IFSC",
                        "बैंक नाम, खाता संख्या, खाताधारक और IFSC भरें"
                    )
                )
                return@launch
            }
            repo.upsertBankAccount(account)
                .onSuccess {
                    showMessage(S.t(lang, "Bank account saved", "बैंक खाता सेव किया गया"))
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to save bank account")
                }
        }
    }

    fun setPrimaryBankAccount(bankId: String) {
        viewModelScope.launch {
            repo.setPrimaryBankAccount(bankId)
                .onSuccess {
                    showMessage(S.t(language.value, "Primary settlement bank updated", "मुख्य सेटलमेंट बैंक अपडेट हुआ"))
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to switch primary bank")
                }
        }
    }

    // ==================== CRM REWARD OPTIONS & ITEMS ====================

    fun saveRewardOption(option: RewardOptionEntity, isNew: Boolean) {
        viewModelScope.launch {
            val lang = language.value
            if (option.title.isBlank()) {
                showMessage(S.t(lang, "Enter Reward Option name/title", "रिवॉर्ड ऑप्शन का नाम लिखें"))
                return@launch
            }
            repo.saveRewardOption(option, isNew)
                .onSuccess {
                    showMessage(
                        S.t(
                            lang,
                            "Reward option saved & synced to all carts!",
                            "रिवॉर्ड ऑप्शन सेव हुआ और सभी कार्ट में अपडेट हो गया!"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: S.t(lang, "Failed to save reward option", "रिवॉर्ड ऑप्शन सेव नहीं हो सका"))
                }
        }
    }

    fun deleteRewardOption(optionId: String) {
        viewModelScope.launch {
            repo.deleteRewardOption(optionId)
                .onSuccess {
                    showMessage(S.t(language.value, "Reward option deleted", "रिवॉर्ड ऑप्शन हटा दिया गया"))
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to delete reward option")
                }
        }
    }

    fun saveRewardItem(item: RewardItemEntity, isNew: Boolean) {
        viewModelScope.launch {
            val lang = language.value
            if (item.itemName.isBlank()) {
                showMessage(S.t(lang, "Enter Reward Item name", "रिवॉर्ड आइटम का नाम लिखें"))
                return@launch
            }
            repo.saveRewardItem(item, isNew)
                .onSuccess {
                    showMessage(
                        S.t(
                            lang,
                            "Reward item saved & synced to all carts!",
                            "रिवॉर्ड आइटम सेव हुआ और सभी कार्ट में अपडेट हो गया!"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: S.t(lang, "Failed to save reward item", "रिवॉर्ड आइटम सेव नहीं हो सका"))
                }
        }
    }

    fun deleteRewardItem(itemId: String) {
        viewModelScope.launch {
            repo.deleteRewardItem(itemId)
                .onSuccess {
                    showMessage(S.t(language.value, "Reward item deleted", "रिवॉर्ड आइटम हटा दिया गया"))
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to delete reward item")
                }
        }
    }

    fun saveRewardOptionsCsv(rawCsv: String) {
        viewModelScope.launch {
            val lang = language.value
            repo.replaceRewardOptionsFromCsv(rawCsv)
                .onSuccess { count ->
                    showMessage(
                        S.t(
                            lang,
                            "Saved $count reward option(s) — updated live in Staff cart!",
                            "$count रिवॉर्ड ऑप्शन सेव हुए — स्टाफ कार्ट में तुरंत अपडेट हो गए!"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: S.t(lang, "Failed to save reward options", "रिवॉर्ड ऑप्शन सेव नहीं हो सके"))
                }
        }
    }

    fun saveRewardItemsCsv(rawCsv: String) {
        viewModelScope.launch {
            val lang = language.value
            repo.replaceRewardItemsFromCsv(rawCsv)
                .onSuccess { count ->
                    showMessage(
                        S.t(
                            lang,
                            "Saved $count reward item(s) — updated live in Staff cart!",
                            "$count रिवॉर्ड आइटम सेव हुए — स्टाफ कार्ट में तुरंत अपडेट हो गए!"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: S.t(lang, "Failed to save reward items", "रिवॉर्ड आइटम सेव नहीं हो सके"))
                }
        }
    }

    fun deleteBankAccount(bankId: String) {
        viewModelScope.launch {
            repo.deleteBankAccount(bankId)
                .onSuccess {
                    showMessage(S.t(language.value, "Bank account removed", "बैंक खाता हटाया गया"))
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Failed to delete bank account")
                }
        }
    }

    fun updateVaultEntry(entry: VaultLedgerEntryEntity) {
        viewModelScope.launch {
            repo.upsertVaultEntry(entry)
                .onSuccess { showMessage(S.t(language.value, "Ledger entry updated", "खाता प्रविष्टि अपडेट हुई")) }
                .onFailure { err -> showMessage(err.localizedMessage ?: "Update entry failed") }
        }
    }

    fun deleteVaultEntry(entryId: String) {
        viewModelScope.launch {
            repo.deleteVaultEntry(entryId)
                .onSuccess { showMessage(S.t(language.value, "Ledger entry deleted", "खाता प्रविष्टि हटाई गई")) }
                .onFailure { err -> showMessage(err.localizedMessage ?: "Delete entry failed") }
        }
    }

    fun deleteTransaction(invoiceNo: String) {
        viewModelScope.launch {
            val lang = language.value
            val actor = _currentUser.value
            if (actor == null || actor.role != UserRole.ADMIN) {
                showMessage(
                    S.t(
                        lang,
                        "Only Master Admin can delete saved invoices.",
                        "केवल मास्टर एडमिन ही सहेजे गए बिल हटा सकते हैं।"
                    )
                )
                return@launch
            }
            repo.deleteTransaction(invoiceNo)
                .onSuccess {
                    if (_activeInvoiceModal.value?.invoiceNo == invoiceNo) {
                        _activeInvoiceModal.value = null
                        _showPostBillActions.value = false
                    }
                    showMessage(
                        S.t(
                            lang,
                            "Invoice $invoiceNo deleted from history.",
                            "बिल $invoiceNo इतिहास से हटाया गया।"
                        )
                    )
                }
                .onFailure { err ->
                    showMessage(err.localizedMessage ?: "Delete invoice failed")
                }
        }
    }

    // ==================== INVOICE MODAL & PRINT/SHARE ====================

    fun openInvoiceModal(tx: TransactionEntity, showDualActions: Boolean = true) {
        _activeInvoiceFromBilling.value = false
        _activeInvoiceModal.value = tx
        _showPostBillActions.value = showDualActions
    }

    fun closeInvoiceModal() {
        _activeInvoiceFromBilling.value = false
        _activeInvoiceModal.value = null
        _showPostBillActions.value = false
    }

    private fun dispatchInvoiceAction(context: Context, tx: TransactionEntity, action: PostBillActionType) {
        val activePrintSettings = printSettings.value
        when (action) {
            PostBillActionType.PRINT_BILL ->
                PdfPrintShareHelper.printBillReceipt(context, tx, gstNumber.value, language.value, activePrintSettings)
            PostBillActionType.SAVE_PDF ->
                PdfPrintShareHelper.shareInvoicePdf(context, tx, gstNumber.value, language.value, activePrintSettings)
            PostBillActionType.PRINT_BARCODES ->
                PdfPrintShareHelper.printBarcodeLabels(context, tx.items, inventory.value, activePrintSettings)
            PostBillActionType.SEND_WHATSAPP -> {
                val msg = PdfPrintShareHelper.buildInvoiceShareText(tx, gstNumber.value, language.value)
                PdfPrintShareHelper.openWhatsApp(context, tx.partyMobile, msg)
            }
        }
    }

    private fun handleModalInvoiceAction(context: Context, tx: TransactionEntity, action: PostBillActionType) {
        val fromBilling = _activeInvoiceFromBilling.value
        dispatchInvoiceAction(context, tx, action)
        if (fromBilling) {
            _posCart.value = emptyList()
            _posParty.value = null
            _posPartyGstin.value = ""
            _shopCart.value = emptyList()
            closeInvoiceModal()
            _navigateToHistoryTrigger.value += 1
            showMessage(
                S.t(
                    language.value,
                    "Invoice ${tx.invoiceNo} listed in My History & Admin History",
                    "बिल ${tx.invoiceNo} माय हिस्ट्री और एडमिन हिस्ट्री में दर्ज हुआ"
                )
            )
        } else {
            closeInvoiceModal()
        }
    }

    fun printBill(context: Context, tx: TransactionEntity) {
        handleModalInvoiceAction(context, tx, PostBillActionType.PRINT_BILL)
    }

    fun printBarcodeLabels(context: Context, tx: TransactionEntity) {
        handleModalInvoiceAction(context, tx, PostBillActionType.PRINT_BARCODES)
    }

    fun saveAndSharePdf(context: Context, tx: TransactionEntity) {
        handleModalInvoiceAction(context, tx, PostBillActionType.SAVE_PDF)
    }

    fun sendInvoiceViaWhatsApp(context: Context, tx: TransactionEntity) {
        handleModalInvoiceAction(context, tx, PostBillActionType.SEND_WHATSAPP)
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
