package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.PreferencesManager
import com.example.data.model.AppLang
import com.example.data.model.BookingStatus
import com.example.data.model.PaymentMode
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.remote.RuntimeFirebaseInitializer
import com.example.data.repository.ErpRepository
import com.example.ui.components.AssignmentNotificationDialog
import com.example.ui.components.InvoiceDetailModal
import com.example.ui.screens.admin.AdminPortalScreen
import com.example.ui.screens.auth.AuthPortalScreen
import com.example.ui.screens.auth.CloudAuthScreen
import com.example.ui.screens.auth.isFirebaseAvailable
import com.example.ui.screens.auth.signOutCloudSession
import com.example.ui.screens.customer.CustomerPortalScreen
import com.example.ui.screens.staff.StaffPortalScreen
import com.example.ui.screens.staff.TechnicianPortalScreen
import com.example.ui.theme.AyamSuperShopTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.util.S
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        setContent {
            AyamSuperShopTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) { PreferencesManager(context.applicationContext) }
    val appLang by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = AppLang.EN)
    val runtimeFirebaseJson by prefs.runtimeFirebaseJsonFlow.collectAsStateWithLifecycle(initialValue = null)
    var authRefreshTick by remember { mutableIntStateOf(0) }
    var firebaseInitTick by remember { mutableIntStateOf(0) }

    var resolvedAuthState by remember(auth) { mutableStateOf(auth) }
    var isResolvingAuth by remember(auth) { mutableStateOf(auth == null) }

    LaunchedEffect(auth, context, runtimeFirebaseJson, firebaseInitTick) {
        if (auth != null) {
            resolvedAuthState = auth
            isResolvingAuth = false
            return@LaunchedEffect
        }
        val initialized = withContext(Dispatchers.IO) {
            if (RuntimeFirebaseInitializer.ensureInitialized(context, runtimeFirebaseJson)) {
                runCatching { Firebase.auth }.getOrNull()
            } else {
                null
            }
        }
        resolvedAuthState = initialized
        isResolvingAuth = false
    }

    if (isResolvingAuth) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val resolvedAuth = resolvedAuthState

    if (resolvedAuth == null) {
        CloudAuthScreen(
            lang = appLang,
            firebaseConfigured = false,
            onToggleLang = {
                scope.launch { prefs.setLanguage(appLang.toggle()) }
            },
            onAuthSuccess = {},
            onFirebaseConfigured = { rawJson ->
                scope.launch {
                    prefs.setRuntimeFirebaseJson(rawJson)
                    firebaseInitTick++
                }
            }
        )
        return
    }

    val firebaseUser by resolvedAuth.authStateFlow().collectAsStateWithLifecycle(initialValue = resolvedAuth.currentUser)

    val user = remember(firebaseUser, authRefreshTick) { firebaseUser ?: resolvedAuth.currentUser }
    if (user == null) {
        CloudAuthScreen(
            lang = appLang,
            firebaseConfigured = true,
            onToggleLang = {
                scope.launch { prefs.setLanguage(appLang.toggle()) }
            },
            onAuthSuccess = { authRefreshTick++ }
        )
    } else {
        key(user.uid) {
            AyamAppRoot(cloudUid = user.uid)
        }
    }
}

@Composable
fun AyamAppRoot(cloudUid: String) {
    val vm: MainViewModel = viewModel(
        key = cloudUid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val prefs = PreferencesManager(app)
                MainViewModel(
                    repo = ErpRepository(db = db, prefs = prefs),
                    currentUserId = cloudUid
                )
            }
        }
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val isSessionReady by vm.isSessionReady.collectAsStateWithLifecycle()
    val cloudSyncError by vm.cloudSyncError.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val lang by vm.language.collectAsStateWithLifecycle()
    val gstNumber by vm.gstNumber.collectAsStateWithLifecycle()
    val storeSyncCode by vm.storeSyncCode.collectAsStateWithLifecycle()
    val loginOtpSession by vm.loginOtpSession.collectAsStateWithLifecycle()
    val regOtpSession by vm.regOtpSession.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        vm.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (!isSessionReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = S.t(lang, "Connecting to store cloud...", "स्टोर क्लाउड से कनेक्ट हो रहा है..."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val user = currentUser
    if (user == null) {
        AuthPortalScreen(
            lang = lang,
            gstNumber = gstNumber,
            storeSyncCode = storeSyncCode,
            loginOtpSession = loginOtpSession,
            regOtpSession = regOtpSession,
            snackbarHostState = snackbarHostState,
            cloudSyncError = cloudSyncError,
            onDisconnectCloud = {
                vm.logout()
                val cm = runCatching { CredentialManager.create(context) }.getOrNull()
                signOutCloudSession(cm, scope)
            },
            onToggleLang = vm::toggleLanguage,
            onRequestLoginOtp = vm::requestLoginOtp,
            onVerifyLoginOtp = vm::verifyLoginOtp,
            onResetLoginOtp = vm::resetLoginOtp,
            onRequestRegOtp = vm::requestRegistrationOtp,
            onCompleteRegistration = { name, mob, addr, role, otp, storeCode ->
                vm.completeRegistration(name, mob, addr, role, otp, storeCode = storeCode, autoSignIn = true)
            }
        )
    } else {
        SignedInPortalContent(
            vm = vm,
            user = user,
            lang = lang,
            gstNumber = gstNumber,
            storeSyncCode = storeSyncCode,
            snackbarHostState = snackbarHostState
        )
    }
}

@Composable
private fun SignedInPortalContent(
    vm: MainViewModel,
    user: UserEntity,
    lang: AppLang,
    gstNumber: String,
    storeSyncCode: String,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current

    val bankConfig by vm.bankConfig.collectAsStateWithLifecycle()
    val printSettings by vm.printSettings.collectAsStateWithLifecycle()
    val isVaultUnlocked by vm.isVaultUnlocked.collectAsStateWithLifecycle()

    val users by vm.users.collectAsStateWithLifecycle()
    val incomingSharedRegistrations by vm.incomingSharedRegistrations.collectAsStateWithLifecycle()
    val storeSyncLinkState by vm.storeSyncLinkState.collectAsStateWithLifecycle()
    val inventory by vm.inventory.collectAsStateWithLifecycle()
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val deliveries by vm.homeDeliveries.collectAsStateWithLifecycle()
    val bookings by vm.serviceBookings.collectAsStateWithLifecycle()
    val farmerListings by vm.farmerListings.collectAsStateWithLifecycle()
    val amcContracts by vm.amcContracts.collectAsStateWithLifecycle()
    val hardwareDevices by vm.hardwareDevices.collectAsStateWithLifecycle()
    val vaultLedger by vm.vaultLedger.collectAsStateWithLifecycle()
    val bankAccounts by vm.bankAccounts.collectAsStateWithLifecycle()
    val rewardOptions by vm.rewardOptions.collectAsStateWithLifecycle()
    val rewardItems by vm.rewardItems.collectAsStateWithLifecycle()

    val liveScaleGrams by vm.liveScaleGrams.collectAsStateWithLifecycle()
    val hasConnectedScale by vm.hasConnectedScale.collectAsStateWithLifecycle()
    val posCart by vm.posCart.collectAsStateWithLifecycle()
    val posType by vm.posTransactionType.collectAsStateWithLifecycle()
    val posParty by vm.posParty.collectAsStateWithLifecycle()
    val posGstEnabled by vm.posGstEnabled.collectAsStateWithLifecycle()
    val posGstRatePercent by vm.posGstRatePercent.collectAsStateWithLifecycle()
    val posPartyGstin by vm.posPartyGstin.collectAsStateWithLifecycle()

    val shopCart by vm.shopCart.collectAsStateWithLifecycle()
    val farmerSellCart by vm.farmerSellCart.collectAsStateWithLifecycle()

    val activeInvoiceModal by vm.activeInvoiceModal.collectAsStateWithLifecycle()
    val showPostBillActions by vm.showPostBillActions.collectAsStateWithLifecycle()
    val navigateToHistoryTrigger by vm.navigateToHistoryTrigger.collectAsStateWithLifecycle()
    val assignmentAlert by vm.assignmentAlert.collectAsStateWithLifecycle()

    when (user.role) {
        UserRole.ADMIN -> AdminPortalScreen(
            lang = lang,
            currentUser = user,
            gstNumber = gstNumber,
            users = users,
            inventory = inventory,
            transactions = transactions,
            deliveries = deliveries,
            bookings = bookings,
            farmerListings = farmerListings,
            amcContracts = amcContracts,
            hardwareDevices = hardwareDevices,
            printSettings = printSettings,
            bankConfig = bankConfig,
            bankAccounts = bankAccounts,
            isVaultUnlocked = isVaultUnlocked,
            vaultLedger = vaultLedger,
            rewardOptions = rewardOptions,
            rewardItems = rewardItems,
            onSaveRewardOptionsCsv = vm::saveRewardOptionsCsv,
            onSaveRewardItemsCsv = vm::saveRewardItemsCsv,
            storeSyncCode = storeSyncCode,
            storeSyncLinkState = storeSyncLinkState,
            pendingRemoteSyncCount = incomingSharedRegistrations.count { !it.syncedByAdmin },
            snackbarHostState = snackbarHostState,
            onToggleLang = vm::toggleLanguage,
            onLogout = vm::logout,
            onUpdateStoreSyncCode = vm::updateStoreSyncCode,
            onSyncRemoteCustomersNow = vm::syncSharedCustomersNow,
            onSaveGst = vm::updateGstNumber,
            onSaveInventoryItem = vm::saveInventoryItem,
            onDeleteInventoryItem = vm::deleteInventoryItem,
            onPrintItemBarcode = { item, copies -> vm.printInventoryBarcodes(context, item, copies) },
            onPrintBarcodeBatch = { specs -> vm.printInventoryBarcodeBatch(context, specs) },
            onUpdateDelivery = vm::updateHomeDeliveryStatus,
            onDeleteDelivery = vm::deleteHomeDelivery,
            onAssignBooking = vm::assignBookingToMember,
            onAssignColdStoragePool = vm::assignColdStoragePool,
            onUpdateBooking = vm::updateServiceBooking,
            onDeleteBooking = vm::deleteServiceBooking,
            onSaveUser = vm::adminSaveUser,
            onDeleteUser = vm::adminDeleteUser,
            onViewInvoice = { tx -> vm.openInvoiceModal(tx, showDualActions = false) },
            onDeleteInvoice = vm::deleteTransaction,
            onApproveFarmerListing = vm::approveAndBuyFarmerListing,
            onDenyFarmerListing = vm::denyAndDeleteFarmerListing,
            onAssignFarmerPickup = vm::assignFarmerListingPickup,
            onRecordVendorPurchase = vm::recordVendorPurchase,
            onSaveAmc = vm::saveAmcContract,
            onApproveAmc = vm::approveAmcContract,
            onGenerateAmcFeeInvoice = { contract, pm -> vm.generateAmcFeeInvoice(contract, pm) },
            onPrintAmcTerms = { contract -> vm.printAmcWithTerms(context, contract) },
            onShareAmcPdf = { contract -> vm.shareAmcWithTermsPdf(context, contract) },
            onDeleteAmc = vm::deleteAmcContract,
            onSaveHardware = vm::saveHardwareDevice,
            onToggleHardware = { dev -> vm.toggleHardwareConnection(context, dev) },
            onDeleteHardware = vm::deleteHardwareDevice,
            onSavePrintSettings = vm::savePrintSettings,
            onSetupVaultPin = vm::setupVaultPin,
            onUnlockVaultPin = vm::unlockVaultWithPin,
            onLockVault = vm::lockVault,
            onSaveBankAccount = vm::saveBankAccount,
            onSetPrimaryBankAccount = vm::setPrimaryBankAccount,
            onDeleteBankAccount = vm::deleteBankAccount,
            onUpdateVaultEntry = vm::updateVaultEntry,
            onDeleteVaultEntry = vm::deleteVaultEntry
        )

        UserRole.STAFF -> StaffPortalScreen(
            lang = lang,
            currentUser = user,
            gstNumber = gstNumber,
            users = users,
            inventory = inventory,
            transactions = transactions,
            deliveries = deliveries,
            bookings = bookings,
            farmerListings = farmerListings,
            amcContracts = amcContracts,
            liveScaleGrams = liveScaleGrams,
            hasConnectedScale = hasConnectedScale,
            posCart = posCart,
            posType = posType,
            posParty = posParty,
            posGstEnabled = posGstEnabled,
            posGstRatePercent = posGstRatePercent,
            posPartyGstin = posPartyGstin,
            snackbarHostState = snackbarHostState,
            navigateToHistoryTrigger = navigateToHistoryTrigger,
            onToggleLang = vm::toggleLanguage,
            onLogout = vm::logout,
            onSetScalePower = vm::setLiveScalePower,
            onSetScaleGrams = vm::setLiveScaleGrams,
            onSetPosType = vm::setPosTransactionType,
            onSetPosParty = vm::setPosParty,
            onSetPosGstEnabled = vm::setPosGstEnabled,
            onSetPosGstRatePercent = vm::setPosGstRatePercent,
            onSetPosPartyGstin = vm::setPosPartyGstin,
            onQuickRegisterParty = vm::quickRegisterWalkInParty,
            onAddPosItem = vm::addItemToPosCart,
            onUpdatePosLine = vm::updatePosCartLine,
            onRemovePosLine = vm::removePosCartLine,
            onCheckoutPos = vm::checkoutPosCart,
            onDirectPosInvoiceAction = { pm, notes, action, onCleared ->
                vm.checkoutPosCartWithAction(context, pm, notes, action, onCleared)
            },
            onUpdateDelivery = { del, status -> vm.updateHomeDeliveryStatus(del, status, null) },
            onCompleteDeliveryPayment = vm::completeHomeDeliveryPayment,
            onUpdateBooking = vm::updateServiceBooking,
            onCompleteServiceJobPayment = vm::completeServiceJobPayment,
            onApproveFarmerListing = vm::approveAndBuyFarmerListing,
            onAssignFarmerPickup = vm::assignFarmerListingPickup,
            onCreateBooking = vm::createBooking,
            onSaveAmc = vm::saveAmcContract,
            onGenerateAmcFeeInvoice = { contract, pm -> vm.generateAmcFeeInvoice(contract, pm) },
            onPrintAmcTerms = { contract -> vm.printAmcWithTerms(context, contract) },
            onShareAmcPdf = { contract -> vm.shareAmcWithTermsPdf(context, contract) },
            onDeleteAmc = vm::deleteAmcContract,
            onViewInvoice = { tx -> vm.openInvoiceModal(tx, showDualActions = true) },
            rewardOptions = rewardOptions,
            rewardItems = rewardItems
        )

        UserRole.TECHNICIAN, UserRole.MECHANIC, UserRole.DRIVER -> TechnicianPortalScreen(
            lang = lang,
            currentUser = user,
            users = users,
            inventory = inventory,
            deliveries = deliveries,
            bookings = bookings,
            amcContracts = amcContracts,
            transactions = transactions,
            snackbarHostState = snackbarHostState,
            navigateToHistoryTrigger = navigateToHistoryTrigger,
            onToggleLang = vm::toggleLanguage,
            onLogout = vm::logout,
            onUpdateDelivery = { del, status -> vm.updateHomeDeliveryStatus(del, status, null) },
            onCompleteDeliveryPayment = vm::completeHomeDeliveryPayment,
            onUpdateBooking = vm::updateServiceBooking,
            onCompleteJobPayment = vm::completeServiceJobPayment,
            onPlaceShopOrder = vm::checkoutShopCart,
            onAddShopCart = { item, unit -> vm.addToShopCart(item, 1.0, unit) },
            onAddManualShopItem = vm::addManualToShopCart,
            onSubmitProduceSell = { list, rewardNote ->
                list.forEach { vm.addToFarmerSellCart(it) }
                vm.submitFarmerSellCart(false, PaymentMode.CASH, rewardNote)
            },
            onCreateBooking = vm::createBooking,
            onSaveAmc = vm::saveAmcContract,
            onGenerateAmcFeeInvoice = { contract, pm -> vm.generateAmcFeeInvoice(contract, pm) },
            onPrintAmcTerms = { contract -> vm.printAmcWithTerms(context, contract) },
            onShareAmcPdf = { contract -> vm.shareAmcWithTermsPdf(context, contract) },
            onDeleteAmc = vm::deleteAmcContract,
            onViewInvoice = { tx -> vm.openInvoiceModal(tx, showDualActions = false) },
            onDeleteOwnAccount = vm::deleteOwnAccount
        )

        UserRole.CUSTOMER, UserRole.FARMER, UserRole.VENDOR -> CustomerPortalScreen(
            lang = lang,
            currentUser = user,
            gstNumber = gstNumber,
            inventory = inventory,
            shopCart = shopCart,
            farmerSellCart = farmerSellCart,
            deliveries = deliveries,
            farmerListings = farmerListings,
            bookings = bookings,
            amcContracts = amcContracts,
            transactions = transactions,
            snackbarHostState = snackbarHostState,
            navigateToHistoryTrigger = navigateToHistoryTrigger,
            onToggleLang = vm::toggleLanguage,
            onLogout = vm::logout,
            onAddShopItem = { item, unit -> vm.addToShopCart(item, 1.0, unit) },
            onAddManualShopItem = vm::addManualToShopCart,
            onUpdateShopItem = vm::updateShopCartItem,
            onRemoveShopItem = vm::removeShopCartItem,
            onCheckoutShop = vm::checkoutShopCart,
            onDirectShopInvoiceAction = { addr, pm, isHome, action, rewardNote ->
                vm.checkoutShopCartWithAction(context, addr, pm, isHome, action, rewardNote)
            },
            onAddFarmerSellItem = vm::addToFarmerSellCart,
            onUpdateFarmerSellItem = vm::updateFarmerSellCartItem,
            onRemoveFarmerSellItem = vm::removeFarmerSellCartItem,
            onSubmitFarmerSellCart = vm::submitFarmerSellCart,
            onCreateBooking = vm::createBooking,
            onCancelBooking = { b -> vm.updateServiceBooking(b.copy(statusName = BookingStatus.CANCELLED.name)) },
            onSaveAmc = vm::saveAmcContract,
            onGenerateAmcFeeInvoice = { contract, pm -> vm.generateAmcFeeInvoice(contract, pm) },
            onPrintAmcTerms = { contract -> vm.printAmcWithTerms(context, contract) },
            onShareAmcPdf = { contract -> vm.shareAmcWithTermsPdf(context, contract) },
            onDeleteAmc = vm::deleteAmcContract,
            onViewInvoice = { tx -> vm.openInvoiceModal(tx, showDualActions = false) },
            storeSyncCode = storeSyncCode,
            onSyncProfileToStore = vm::syncCurrentUserProfileToStore,
            onDeleteOwnAccount = vm::deleteOwnAccount
        )
    }

    activeInvoiceModal?.let { tx ->
        InvoiceDetailModal(
            tx = tx,
            gstNumber = gstNumber,
            lang = lang,
            showDualActions = showPostBillActions,
            printSettings = printSettings,
            onDismiss = vm::closeInvoiceModal,
            onPrintBill = { vm.printBill(context, tx) },
            onPrintBarcodes = { vm.printBarcodeLabels(context, tx) },
            onSavePdf = { vm.saveAndSharePdf(context, tx) },
            onSendWhatsApp = { vm.sendInvoiceViaWhatsApp(context, tx) },
            onDeleteInvoice = if (user.role == UserRole.ADMIN) {
                { vm.deleteTransaction(tx.invoiceNo) }
            } else {
                null
            }
        )
    }

    assignmentAlert?.let { payload ->
        AssignmentNotificationDialog(
            payload = payload,
            lang = lang,
            onDismiss = vm::dismissAssignmentAlert
        )
    }
}
