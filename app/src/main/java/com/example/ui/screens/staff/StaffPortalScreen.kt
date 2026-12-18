package com.example.ui.screens.staff

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.Person
import androidx.compose.foundation.layout.heightIn
import com.example.data.model.AmcContractEntity
import com.example.data.model.AmcContractHelper
import com.example.data.model.AppLang
import com.example.data.model.BookingCategory
import com.example.data.model.BookingStatus
import com.example.data.model.CartLineItem
import com.example.data.model.ColdStorageChamberType
import com.example.data.model.ColdStorageDateHelper
import com.example.data.model.DeliveryStatus
import com.example.data.model.FarmerSellListingEntity
import com.example.data.model.HomeDeliveryEntity
import com.example.data.model.InventoryItemEntity
import com.example.data.model.ItemCategory
import com.example.data.model.MeasureUnit
import com.example.data.model.PaymentMode
import com.example.data.model.ProduceStatus
import com.example.data.model.RewardCartSelectionHelper
import com.example.data.model.RewardItemEntity
import com.example.data.model.RewardOptionEntity
import com.example.data.model.ServiceBookingEntity
import com.example.data.model.TimeSlot
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.UnitConversionHelper
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VehicleSubType
import com.example.ui.components.AccountMyHistoryView
import com.example.ui.components.AmcSectionHeaderAndList
import com.example.ui.components.AssignedDeliveryCard
import com.example.ui.components.AssignedServiceJobCard
import com.example.ui.components.AyamTopAppBar
import com.example.ui.components.BadgeTone
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.CalendarDatePickerField
import com.example.ui.components.CartRewardDropdownsAndTotalRow
import com.example.ui.components.CategoryFilterSearchableDropdown
import com.example.ui.components.ColdStorageBookingModuleCard
import com.example.ui.components.CombinedInventoryLookupSuggestions
import com.example.ui.components.CombinedInventorySearchHelper
import com.example.ui.components.DynamicUpiQrDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MeasureUnitSearchableDropdown
import com.example.ui.components.MeasureUnitSelectorChip
import com.example.ui.components.RedDotBadge
import com.example.ui.components.SearchableDropdownField
import com.example.ui.components.SearchableDropdownOption
import com.example.ui.components.SequentialDotBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.buildColdStorageBookingPayload
import com.example.ui.components.buildColdStorageMultiItemBookingPayload
import com.example.ui.theme.AyamMonoFontFamily
import com.example.ui.viewmodel.PostBillActionType
import com.example.util.S

@Composable
fun StaffPortalScreen(
    lang: AppLang,
    currentUser: UserEntity,
    gstNumber: String,
    users: List<UserEntity>,
    inventory: List<InventoryItemEntity>,
    transactions: List<TransactionEntity>,
    deliveries: List<HomeDeliveryEntity>,
    bookings: List<ServiceBookingEntity>,
    farmerListings: List<FarmerSellListingEntity>,
    amcContracts: List<AmcContractEntity> = emptyList(),
    liveScaleGrams: Int,
    hasConnectedScale: Boolean,
    posCart: List<CartLineItem>,
    posType: TransactionType,
    posParty: UserEntity?,
    posGstEnabled: Boolean,
    posGstRatePercent: Double,
    posPartyGstin: String,
    snackbarHostState: SnackbarHostState,
    navigateToHistoryTrigger: Int = 0,
    onToggleLang: () -> Unit,
    onLogout: () -> Unit,
    onSetScalePower: (Boolean) -> Unit,
    onSetScaleGrams: (Int) -> Unit,
    onSetPosType: (TransactionType) -> Unit,
    onSetPosParty: (UserEntity?) -> Unit,
    onSetPosGstEnabled: (Boolean) -> Unit,
    onSetPosGstRatePercent: (Double) -> Unit,
    onSetPosPartyGstin: (String) -> Unit,
    onQuickRegisterParty: (String, String, String, UserRole) -> Unit,
    onAddPosItem: (InventoryItemEntity?, String, MeasureUnit, Double, Double, TransactionType, String) -> Unit,
    onUpdatePosLine: (Int, CartLineItem) -> Unit,
    onRemovePosLine: (Int) -> Unit,
    onCheckoutPos: (PaymentMode, String, () -> Unit) -> Unit,
    onDirectPosInvoiceAction: (PaymentMode, String, PostBillActionType, () -> Unit) -> Unit,
    onUpdateDelivery: (HomeDeliveryEntity, DeliveryStatus) -> Unit,
    onCompleteDeliveryPayment: (HomeDeliveryEntity, PaymentMode) -> Unit,
    onUpdateBooking: (ServiceBookingEntity) -> Unit,
    onCompleteServiceJobPayment: (ServiceBookingEntity, List<CartLineItem>, String, PaymentMode) -> Unit,
    onApproveFarmerListing: (FarmerSellListingEntity) -> Unit,
    onAssignFarmerPickup: (FarmerSellListingEntity, UserEntity) -> Unit = { _, _ -> },
    onCreateBooking: (UserEntity, BookingCategory, VehicleSubType, String, String, TimeSlot, Boolean, List<CartLineItem>, String, Int) -> Unit,
    onSaveAmc: (AmcContractEntity, Boolean) -> Unit = { _, _ -> },
    onGenerateAmcFeeInvoice: (AmcContractEntity, PaymentMode) -> Unit = { _, _ -> },
    onPrintAmcTerms: (AmcContractEntity) -> Unit = {},
    onShareAmcPdf: (AmcContractEntity) -> Unit = {},
    onDeleteAmc: (String) -> Unit = {},
    onViewInvoice: (TransactionEntity) -> Unit,
    rewardOptions: List<RewardOptionEntity> = emptyList(),
    rewardItems: List<RewardItemEntity> = emptyList()
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(navigateToHistoryTrigger) {
        if (navigateToHistoryTrigger > 0) {
            selectedTab = 3
        }
    }

    val assignedCount = remember(deliveries, bookings, currentUser.uniqueId) {
        val delCount = deliveries.count {
            it.assignedStaffId == currentUser.uniqueId &&
                it.status != DeliveryStatus.DELIVERED &&
                it.status != DeliveryStatus.DENIED
        }
        val bkgCount = bookings.count {
            (it.assignedMemberId == currentUser.uniqueId ||
                (it.category == BookingCategory.COLD_STORAGE && it.isOpenColdStoragePool)) &&
                it.status != BookingStatus.COMPLETED &&
                it.status != BookingStatus.CANCELLED &&
                it.status != BookingStatus.DENIED
        }
        delCount + bkgCount
    }

    val navItems = listOf(
        Triple(S.t(lang, "POS", "POS बिलिंग"), Icons.Default.PointOfSale, "staff_nav_pos"),
        Triple(S.t(lang, "Assigned", "असाइन कार्य"), Icons.Default.Assignment, "staff_nav_tasks"),
        Triple(S.t(lang, "Book", "बुकिंग"), Icons.Default.Build, "staff_nav_book"),
        Triple(S.t(lang, "My History", "माय हिस्ट्री"), Icons.Default.History, "staff_nav_history")
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp
        Scaffold(
            topBar = {
                AyamTopAppBar(
                    title = S.t(lang, "Staff POS & Operations", "स्टाफ POS और कार्य"),
                    subtitle = "${currentUser.name} • ${S.role(lang, currentUser.role)}",
                    lang = lang,
                    onToggleLang = onToggleLang,
                    user = currentUser,
                    onLogout = onLogout
                )
            },
            bottomBar = {
                if (!isWide) {
                    NavigationBar {
                        navItems.forEachIndexed { idx, (label, icon, tag) ->
                            NavigationBarItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = {
                                    if (idx == 1 && assignedCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(
                                                    containerColor = Color(0xFFDC2626),
                                                    contentColor = Color.White,
                                                    modifier = Modifier.testTag("staff_assigned_red_dot")
                                                ) {
                                                    Text(assignedCount.toString())
                                                }
                                            }
                                        ) {
                                            Icon(icon, contentDescription = label)
                                        }
                                    } else {
                                        Icon(icon, contentDescription = label)
                                    }
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag(tag)
                            )
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail {
                        navItems.forEachIndexed { idx, (label, icon, tag) ->
                            NavigationRailItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = {
                                    if (idx == 1 && assignedCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(
                                                    containerColor = Color(0xFFDC2626),
                                                    contentColor = Color.White,
                                                    modifier = Modifier.testTag("staff_assigned_red_dot")
                                                ) {
                                                    Text(assignedCount.toString())
                                                }
                                            }
                                        ) {
                                            Icon(icon, contentDescription = label)
                                        }
                                    } else {
                                        Icon(icon, contentDescription = label)
                                    }
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(tag)
                            )
                        }
                    }
                }

                when (selectedTab) {
                    0 -> StaffPosBillingTab(
                        lang = lang,
                        gstNumber = gstNumber,
                        users = users,
                        inventory = inventory,
                        liveScaleGrams = liveScaleGrams,
                        hasConnectedScale = hasConnectedScale,
                        posCart = posCart,
                        posType = posType,
                        posParty = posParty,
                        posGstEnabled = posGstEnabled,
                        posGstRatePercent = posGstRatePercent,
                        posPartyGstin = posPartyGstin,
                        onSetScalePower = onSetScalePower,
                        onSetScaleGrams = onSetScaleGrams,
                        onSetPosType = onSetPosType,
                        onSetPosParty = onSetPosParty,
                        onSetPosGstEnabled = onSetPosGstEnabled,
                        onSetPosGstRatePercent = onSetPosGstRatePercent,
                        onSetPosPartyGstin = onSetPosPartyGstin,
                        onQuickRegisterParty = onQuickRegisterParty,
                        onAddPosItem = onAddPosItem,
                        onUpdatePosLine = onUpdatePosLine,
                        onRemovePosLine = onRemovePosLine,
                        onCheckoutPos = onCheckoutPos,
                        onDirectPosInvoiceAction = onDirectPosInvoiceAction,
                        rewardOptions = rewardOptions,
                        rewardItems = rewardItems
                    )
                    1 -> StaffAssignedTasksTab(
                        lang = lang,
                        currentUser = currentUser,
                        users = users,
                        inventory = inventory,
                        deliveries = deliveries,
                        bookings = bookings,
                        farmerListings = farmerListings,
                        onUpdateDelivery = onUpdateDelivery,
                        onCompleteDeliveryPayment = onCompleteDeliveryPayment,
                        onUpdateBooking = onUpdateBooking,
                        onCompleteServiceJobPayment = onCompleteServiceJobPayment,
                        onApproveFarmerListing = onApproveFarmerListing,
                        onAssignFarmerPickup = onAssignFarmerPickup
                    )
                    2 -> WalkInBookingSection(
                        lang = lang,
                        users = users,
                        inventory = inventory,
                        defaultCustomer = currentUser,
                        amcContracts = amcContracts,
                        transactions = transactions,
                        onCreateBooking = onCreateBooking,
                        onSaveAmc = onSaveAmc,
                        onGenerateAmcFeeInvoice = onGenerateAmcFeeInvoice,
                        onViewInvoice = onViewInvoice,
                        onPrintAmcTerms = onPrintAmcTerms,
                        onShareAmcPdf = onShareAmcPdf,
                        onDeleteAmc = onDeleteAmc
                    )
                    3 -> StaffHistoryTab(
                        lang = lang,
                        currentUser = currentUser,
                        transactions = transactions,
                        onViewInvoice = onViewInvoice
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StaffPosBillingTab(
    lang: AppLang,
    gstNumber: String,
    users: List<UserEntity>,
    inventory: List<InventoryItemEntity>,
    liveScaleGrams: Int,
    hasConnectedScale: Boolean,
    posCart: List<CartLineItem>,
    posType: TransactionType,
    posParty: UserEntity?,
    posGstEnabled: Boolean,
    posGstRatePercent: Double,
    posPartyGstin: String,
    onSetScalePower: (Boolean) -> Unit,
    onSetScaleGrams: (Int) -> Unit,
    onSetPosType: (TransactionType) -> Unit,
    onSetPosParty: (UserEntity?) -> Unit,
    onSetPosGstEnabled: (Boolean) -> Unit,
    onSetPosGstRatePercent: (Double) -> Unit,
    onSetPosPartyGstin: (String) -> Unit,
    onQuickRegisterParty: (String, String, String, UserRole) -> Unit,
    onAddPosItem: (InventoryItemEntity?, String, MeasureUnit, Double, Double, TransactionType, String) -> Unit,
    onUpdatePosLine: (Int, CartLineItem) -> Unit,
    onRemovePosLine: (Int) -> Unit,
    onCheckoutPos: (PaymentMode, String, () -> Unit) -> Unit,
    onDirectPosInvoiceAction: (PaymentMode, String, PostBillActionType, () -> Unit) -> Unit,
    rewardOptions: List<RewardOptionEntity> = emptyList(),
    rewardItems: List<RewardItemEntity> = emptyList()
) {
    var partySearch by remember { mutableStateOf("") }
    var walkInName by remember { mutableStateOf("") }
    var walkInAddress by remember { mutableStateOf("") }
    var walkInRole by remember { mutableStateOf(UserRole.CUSTOMER) }

    var itemSearch by remember { mutableStateOf("") }
    var selectedPosCategory by remember { mutableStateOf<ItemCategory?>(null) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var isLiquidMode by remember { mutableStateOf(false) }
    var liquidVolume by remember { mutableStateOf("500") }
    var liquidUnit by remember { mutableStateOf(MeasureUnit.ML) }
    var liquidNotes by remember { mutableStateOf("") }
    var manualItemName by remember { mutableStateOf("") }
    var manualQty by remember { mutableStateOf("1") }
    var manualUnit by remember { mutableStateOf(MeasureUnit.KILOGRAMS) }
    var editableBuyRateMap by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var selectedPosUnitMap by remember { mutableStateOf<Map<String, MeasureUnit>>(emptyMap()) }

    var selectedPayment by remember { mutableStateOf(PaymentMode.CASH) }
    var showQrModal by remember { mutableStateOf(false) }
    var billNotes by remember { mutableStateOf("") }
    var selectedRewardOptionId by remember { mutableStateOf<String?>(null) }
    var selectedRewardItemId by remember { mutableStateOf<String?>(null) }
    var customGstRateInput by remember(posGstRatePercent) {
        mutableStateOf(
            if (posGstRatePercent % 1.0 == 0.0) posGstRatePercent.toInt().toString()
            else "%.2f".format(posGstRatePercent)
        )
    }

    val selectedRewardOption = remember(rewardOptions, selectedRewardOptionId) {
        rewardOptions.firstOrNull { it.optionId == selectedRewardOptionId && it.active }
    }
    val selectedRewardItem = remember(rewardItems, selectedRewardItemId) {
        rewardItems.firstOrNull { it.itemId == selectedRewardItemId && it.active }
    }
    LaunchedEffect(rewardOptions) {
        if (selectedRewardOptionId != null && rewardOptions.none { it.optionId == selectedRewardOptionId && it.active }) {
            selectedRewardOptionId = null
        }
    }
    LaunchedEffect(rewardItems) {
        if (selectedRewardItemId != null && rewardItems.none { it.itemId == selectedRewardItemId && it.active }) {
            selectedRewardItemId = null
        }
    }

    val partyDigits = partySearch.filter { it.isDigit() }
    val matchedParty = remember(partySearch, users) {
        val q = partySearch.trim()
        if (q.isEmpty()) null
        else users.find { it.uniqueId.equals(q, ignoreCase = true) || it.mobile == q }
    }
    val partyDropdownCandidates = remember(partySearch, users) {
        val q = partySearch.trim().lowercase()
        val eligible = users.filter { it.role != UserRole.ADMIN }
        if (q.isEmpty()) eligible.take(8)
        else eligible.filter {
            it.name.lowercase().contains(q) ||
                it.uniqueId.lowercase().contains(q) ||
                it.mobile.contains(q)
        }.take(8)
    }
    val showInlineRegistration = partyDigits.length == 10 && matchedParty == null && posParty == null

    val matchingInventory = remember(itemSearch, selectedPosCategory, inventory) {
        CombinedInventorySearchHelper.filter(inventory, itemSearch)
            .filter { selectedPosCategory == null || it.category == selectedPosCategory }
    }

    val cartSubtotal = posCart.sumOf { it.lineTotal }
    val cartKg = remember(posCart) { RewardCartSelectionHelper.computeTotalKg(posCart) }
    val gstBreakdown = remember(cartSubtotal, posGstEnabled, posGstRatePercent) {
        com.example.data.model.GstBillingCalculator.calculate(
            subtotal = cartSubtotal,
            gstEnabled = posGstEnabled,
            gstRatePercent = posGstRatePercent
        )
    }
    val payableTotal = gstBreakdown.grandTotal
    val combinedNotesWithReward = remember(billNotes, selectedRewardOption, selectedRewardItem) {
        val rewardNote = RewardCartSelectionHelper.buildRewardNote(selectedRewardOption, selectedRewardItem)
        listOf(billNotes.trim(), rewardNote).filter { it.isNotEmpty() }.joinToString(" | ").take(450)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(14.dp, 10.dp, 14.dp, 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Live Digital Weighing Machine Readout (ON/OFF Power Controls + Locked Sensor Weight)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (hasConnectedScale) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Scale, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                S.t(lang, "Live Digital Weighing Scale", "लाइव डिजिटल वजन काँटा"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StatusBadge(
                            if (hasConnectedScale) S.t(lang, "Scale ON", "काँटा ON है")
                            else S.t(lang, "Scale OFF", "काँटा OFF है"),
                            if (hasConnectedScale) BadgeTone.SUCCESS else BadgeTone.DANGER
                        )
                    }

                    // Dedicated Scale ON / OFF Power Option Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onSetScalePower(true) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (hasConnectedScale) Color(0xFF16A34A) else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (hasConnectedScale) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pos_scale_on_btn")
                        ) {
                            Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "Scale ON", "काँटा ON"), fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onSetScalePower(false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!hasConnectedScale) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (!hasConnectedScale) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pos_scale_off_btn")
                        ) {
                            Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "Scale OFF", "काँटा OFF"), fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val effectiveGrams = if (hasConnectedScale) liveScaleGrams else 0
                            val displayWeight = when {
                                !hasConnectedScale -> S.t(lang, "OFF (0 g)", "बंद (0 ग्राम)")
                                effectiveGrams >= 1000 -> "${"%.3f".format(effectiveGrams / 1000.0)} kg ($effectiveGrams g)"
                                else -> "$effectiveGrams gram"
                            }
                            Text(
                                text = displayWeight,
                                style = MaterialTheme.typography.headlineSmall,
                                fontFamily = AyamMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (hasConnectedScale) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("live_scale_readout")
                            )
                            Text(
                                text = if (hasConnectedScale) {
                                    S.t(
                                        lang,
                                        "Locked sensor weight (≥1000g auto-converts to kg in Cart)",
                                        "लॉक्ड सेंसर वजन (≥1000g कार्ट में स्वतः kg बनेगा)"
                                    )
                                } else {
                                    S.t(
                                        lang,
                                        "Weighing scale is OFF. Tap Scale ON above to read live weight.",
                                        "डिजिटल काँटा बंद है। लाइव वजन के लिए ऊपर 'काँटा ON' दबाएँ।"
                                    )
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Default.Lock, contentDescription = S.t(lang, "Locked sensor weight", "लॉक्ड वजन"), tint = MaterialTheme.colorScheme.primary)
                    }

                    // Hardware scale sensor calibration / sample stream steps (enabled when Scale is ON)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0, 500, 1250, 5000, 25000).forEach { g ->
                            FilterChip(
                                enabled = hasConnectedScale,
                                selected = hasConnectedScale && liveScaleGrams == g,
                                onClick = { onSetScaleGrams(g) },
                                label = { Text(if (g >= 1000) "${g / 1000}kg" else "${g}g") }
                            )
                        }
                    }

                    HorizontalDivider()

                    // Manual Liquid Mode Toggle (ml / ltr)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WaterDrop, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                S.t(lang, "Manual Liquid Mode (ml / ltr)", "मैनुअल लिक्विड मोड (ml / ltr)"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Switch(checked = isLiquidMode, onCheckedChange = { isLiquidMode = it })
                    }

                    if (isLiquidMode) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = liquidVolume,
                                onValueChange = { liquidVolume = it },
                                label = { Text(S.t(lang, "Volume", "मात्रा")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = liquidUnit == MeasureUnit.ML,
                                onClick = { liquidUnit = MeasureUnit.ML },
                                label = { Text("ml") }
                            )
                            FilterChip(
                                selected = liquidUnit == MeasureUnit.LTR,
                                onClick = { liquidUnit = MeasureUnit.LTR },
                                label = { Text("ltr") }
                            )
                        }
                        OutlinedTextField(
                            value = liquidNotes,
                            onValueChange = { liquidNotes = it },
                            label = { Text(S.t(lang, "Liquid Notes (Rate remains locked)", "लिक्विड नोट्स (दर लॉक रहेगी)")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // 2. Party Search (Customer / Farmer ID or Mobile + Inline Registration)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = S.t(lang, "Party Search (Vendor / Customer / Farmer)", "पार्टी खोज (विक्रेता / ग्राहक / किसान)"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    val partyDropdownOptions = remember(users, lang) {
                        users
                            .filter { it.role != UserRole.ADMIN }
                            .map { u ->
                                SearchableDropdownOption<UserEntity?>(
                                    value = u,
                                    primaryLabel = "${u.name} (${u.uniqueId})",
                                    secondaryLabel = "${S.role(lang, u.role)} • ${u.mobile}",
                                    searchKeywords = "${u.name} ${u.uniqueId} ${u.mobile} ${u.role.name} ${S.role(lang, u.role)}",
                                    testTag = "pos_party_dd_opt_${u.uniqueId}"
                                )
                            }
                    }
                    if (partyDropdownOptions.isNotEmpty()) {
                        SearchableDropdownField<UserEntity?>(
                            lang = lang,
                            label = S.t(lang, "Select Vendor / Customer / Farmer", "विक्रेता / ग्राहक / किसान चुनें"),
                            selectedLabel = posParty?.let { "${it.name} (${it.uniqueId})" }
                                ?: S.t(lang, "Tap to search & select party", "पार्टी खोजें व चुनें"),
                            options = partyDropdownOptions,
                            selectedValue = posParty,
                            onSelect = { picked ->
                                onSetPosParty(picked)
                                if (picked != null) {
                                    partySearch = picked.uniqueId
                                }
                            },
                            leadingIcon = Icons.Default.Person,
                            searchPlaceholder = S.t(lang, "Search Vendor, Customer, Farmer, Mobile...", "विक्रेता, ग्राहक, किसान या मोबाइल खोजें..."),
                            testTagPrefix = "pos_party_searchable_dropdown"
                        )
                    }
                    OutlinedTextField(
                        value = partySearch,
                        onValueChange = {
                            partySearch = it
                            val found = users.find { u ->
                                u.uniqueId.equals(it.trim(), ignoreCase = true) || u.mobile == it.trim()
                            }
                            if (found != null) onSetPosParty(found)
                        },
                        label = { Text(S.t(lang, "Search Party Name, Unique ID or Mobile", "पार्टी नाम, ID या मोबाइल खोजें")) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (partySearch.isNotEmpty()) {
                                IconButton(onClick = { partySearch = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = S.t(lang, "Clear", "साफ़ करें"))
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pos_party_search")
                    )

                    if (posParty == null && partySearch.isNotBlank() && partyDropdownCandidates.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                partyDropdownCandidates.take(5).forEach { candidate ->
                                    Surface(
                                        onClick = {
                                            onSetPosParty(candidate)
                                            partySearch = candidate.uniqueId
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("pos_party_pick_${candidate.uniqueId}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${candidate.name} (${candidate.uniqueId})", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                                Text("${S.role(lang, candidate.role)} • ${candidate.mobile}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Text(S.t(lang, "Select", "चुनें"), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (posParty != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${posParty.name} (${posParty.uniqueId})", fontWeight = FontWeight.Bold)
                                    Text("${S.role(lang, posParty.role)} • ${posParty.mobile} • ${posParty.address}", style = MaterialTheme.typography.bodySmall)
                                }
                                TextButton(onClick = { onSetPosParty(null) }) {
                                    Text(S.t(lang, "Clear", "हटाएँ"))
                                }
                            }
                        }
                    } else if (showInlineRegistration) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    S.t(lang, "New 10-Digit Mobile — Quick Register & Save to Admin Ledger", "नया मोबाइल — तुरंत पंजीकरण करें"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = walkInRole == UserRole.CUSTOMER,
                                        onClick = { walkInRole = UserRole.CUSTOMER },
                                        label = { Text(S.role(lang, UserRole.CUSTOMER)) }
                                    )
                                    FilterChip(
                                        selected = walkInRole == UserRole.FARMER,
                                        onClick = { walkInRole = UserRole.FARMER },
                                        label = { Text(S.role(lang, UserRole.FARMER)) }
                                    )
                                }
                                OutlinedTextField(value = walkInName, onValueChange = { walkInName = it }, label = { Text(S.t(lang, "Name", "नाम")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = walkInAddress, onValueChange = { walkInAddress = it }, label = { Text(S.t(lang, "Address", "पता")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = { onQuickRegisterParty(walkInName, partyDigits, walkInAddress, walkInRole) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(S.t(lang, "Generate Unique ID & Select Party", "यूनिक ID बनाएँ और चुनें"))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Combined Inventory Search Bar + Barcode Scan + Searchable Category Dropdown + Billing Cards
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = S.t(
                            lang,
                            "Combined Inventory Search & Billing (${matchingInventory.size})",
                            "संयुक्त इन्वेंटरी खोज और बिलिंग (${matchingInventory.size})"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = itemSearch,
                            onValueChange = { itemSearch = it },
                            label = { Text(S.t(lang, "Search Name, ID or Barcode", "नाम, ID या बारकोड खोजें")) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (itemSearch.isNotEmpty()) {
                                    IconButton(onClick = { itemSearch = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = S.t(lang, "Clear", "साफ़ करें"))
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pos_inventory_search")
                        )
                        FilledTonalButton(
                            onClick = { showBarcodeScanner = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 56.dp)
                                .testTag("pos_barcode_scan_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = S.t(lang, "Scan Barcode", "बारकोड स्कैन"),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "Scan", "स्कैन"), maxLines = 1)
                        }
                    }
                    CategoryFilterSearchableDropdown(
                        lang = lang,
                        selectedCategory = selectedPosCategory,
                        onCategorySelected = { selectedPosCategory = it },
                        testTagPrefix = "pos_category_dropdown"
                    )
                }
            }
        }

        if (itemSearch.isNotBlank() && matchingInventory.isEmpty()) {
            item {
                var fallbackQty by remember(itemSearch) { mutableStateOf("1") }
                var fallbackRate by remember(itemSearch) { mutableStateOf("50") }
                var fallbackUnit by remember(itemSearch) { mutableStateOf(MeasureUnit.KILOGRAMS) }
                val activeGrams = if (hasConnectedScale) liveScaleGrams else 0

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pos_search_manual_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = S.t(
                                lang,
                                "\"${itemSearch.trim()}\" not in Combined Inventory — Add Manually",
                                "\"${itemSearch.trim()}\" संयुक्त इन्वेंटरी में नहीं मिला — मैनुअल नाम से जोड़ें"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = fallbackQty,
                                onValueChange = { fallbackQty = it },
                                label = { Text(S.t(lang, "Qty", "मात्रा")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(0.8f)
                            )
                            OutlinedTextField(
                                value = fallbackRate,
                                onValueChange = { fallbackRate = it },
                                label = { Text(S.t(lang, "Rate ₹", "दर ₹")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            MeasureUnitSelectorChip(
                                lang = lang,
                                selectedUnit = fallbackUnit,
                                onUnitSelected = { fallbackUnit = it },
                                testTagPrefix = "pos_fallback_unit"
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val q = if (activeGrams > 0 && fallbackUnit == MeasureUnit.GRAM) activeGrams.toDouble() else (fallbackQty.toDoubleOrNull() ?: 1.0)
                                    val r = fallbackRate.toDoubleOrNull() ?: 0.0
                                    if (q > 0 && r > 0) {
                                        onAddPosItem(null, itemSearch.trim(), fallbackUnit, q, r, TransactionType.CUSTOMER_SELL, if (isLiquidMode) liquidNotes else "")
                                        itemSearch = ""
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pos_search_manual_sell")
                            ) {
                                Text(S.t(lang, "+ Customer Sell", "+ ग्राहक बिक्री"), maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    val q = if (activeGrams > 0 && fallbackUnit == MeasureUnit.GRAM) activeGrams.toDouble() else (fallbackQty.toDoubleOrNull() ?: 1.0)
                                    val r = fallbackRate.toDoubleOrNull() ?: 0.0
                                    if (q > 0 && r > 0) {
                                        onAddPosItem(null, itemSearch.trim(), fallbackUnit, q, r, TransactionType.FARMER_BUY, if (isLiquidMode) liquidNotes else "")
                                        itemSearch = ""
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pos_search_manual_buy")
                            ) {
                                Text(S.t(lang, "+ Farmer Buy", "+ किसान खरीदी"), maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        items(matchingInventory, key = { it.itemId }) { item ->
            val canStaffEditPurchaseRate = item.unit.isWeighingScaleUnit
            val activeScaleGrams = if (hasConnectedScale) liveScaleGrams else 0
            val defaultUnit = when {
                isLiquidMode && (item.unit == MeasureUnit.ML || item.unit == MeasureUnit.LTR) -> liquidUnit
                activeScaleGrams > 0 && item.unit.isWeighingScaleUnit -> MeasureUnit.GRAM
                else -> item.unit
            }
            val activeUnit = selectedPosUnitMap[item.itemId] ?: defaultUnit
            val activeQty = when {
                isLiquidMode && (activeUnit == MeasureUnit.ML || activeUnit == MeasureUnit.LTR) ->
                    liquidVolume.toDoubleOrNull() ?: 1.0
                activeScaleGrams > 0 && activeUnit == MeasureUnit.GRAM ->
                    activeScaleGrams.toDouble()
                activeScaleGrams > 0 && activeUnit == MeasureUnit.KILOGRAMS ->
                    activeScaleGrams / 1000.0
                activeScaleGrams > 0 && activeUnit == MeasureUnit.QUINTAL ->
                    activeScaleGrams / 100000.0
                else -> 1.0
            }
            val buyRateText = editableBuyRateMap[item.itemId] ?: item.buyingRate.toString()

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (lang == AppLang.HI) item.nameHi else item.nameEn,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "${item.itemId} • ${item.barcode} • ${S.t(lang, "Stock", "स्टॉक")}: ${"%.1f".format(item.stockQty)} ${item.unit.code}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = AyamMonoFontFamily
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${S.t(lang, "Sell (Locked)", "बिक्री (लॉक)")}: ${S.formatCurrency(item.sellingPrice)}/${item.unit.code}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = AyamMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    MeasureUnitSelectorChip(
                                        lang = lang,
                                        selectedUnit = activeUnit,
                                        onUnitSelected = { chosen ->
                                            selectedPosUnitMap = selectedPosUnitMap + (item.itemId to chosen)
                                        },
                                        testTagPrefix = "pos_inv_unit_${item.itemId}"
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (canStaffEditPurchaseRate) {
                                    OutlinedTextField(
                                        value = buyRateText,
                                        onValueChange = { v -> editableBuyRateMap = editableBuyRateMap + (item.itemId to v) },
                                        label = { Text(S.t(lang, "Purchase Rate (Scale) ₹/${item.unit.code}", "खरीदी दर (काँटा) ₹/${item.unit.code}")) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("pos_buy_rate_input_${item.itemId}")
                                    )
                                } else {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("pos_buy_rate_locked_${item.itemId}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = S.t(lang, "Locked", "लॉक"),
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = S.t(
                                                    lang,
                                                    "Buy Rate (Locked — Non-Scale): ${S.formatCurrency(item.buyingRate)}/${item.unit.code}",
                                                    "खरीदी दर (लॉक — नॉन-स्केल): ${S.formatCurrency(item.buyingRate)}/${item.unit.code}"
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontFamily = AyamMonoFontFamily,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onAddPosItem(
                                            item,
                                            item.nameEn,
                                            activeUnit,
                                            activeQty,
                                            item.sellingPrice,
                                            TransactionType.CUSTOMER_SELL,
                                            if (isLiquidMode) liquidNotes else ""
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pos_add_sell_${item.itemId}")
                                ) {
                                    Text(S.t(lang, "+ Customer Sell", "+ ग्राहक बिक्री"), maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val bRate = if (canStaffEditPurchaseRate) {
                                            buyRateText.toDoubleOrNull() ?: item.buyingRate
                                        } else {
                                            item.buyingRate
                                        }
                                        onAddPosItem(
                                            item,
                                            item.nameEn,
                                            activeUnit,
                                            activeQty,
                                            bRate,
                                            TransactionType.FARMER_BUY,
                                            if (isLiquidMode) liquidNotes else ""
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pos_add_buy_${item.itemId}")
                                ) {
                                    Text(S.t(lang, "+ Farmer Buy", "+ किसान खरीदी"), maxLines = 1)
                                }
                            }
                }
            }
        }

        // 3b. Manual Produce / Custom Entry (with Combined Inventory lookup + fallback)
        item {
            var manualRate by remember { mutableStateOf("40") }
            var selectedManualInv by remember { mutableStateOf<InventoryItemEntity?>(null) }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        S.t(lang, "Manual / Custom Item Entry (With Combined Inventory Search)", "मैनुअल / कस्टम आइटम प्रविष्टि (संयुक्त इन्वेंटरी खोज सहित)"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = manualItemName,
                            onValueChange = { next ->
                                manualItemName = next
                                if (selectedManualInv != null &&
                                    next != selectedManualInv?.nameEn &&
                                    next != selectedManualInv?.nameHi
                                ) {
                                    selectedManualInv = null
                                }
                            },
                            label = { Text(S.t(lang, "Search Inventory or Manual Name", "इन्वेंटरी खोजें या मैनुअल नाम लिखें")) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("pos_manual_item_name")
                        )
                        OutlinedTextField(
                            value = manualQty,
                            onValueChange = { manualQty = it },
                            label = { Text(S.t(lang, "Qty", "मात्रा")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(0.6f)
                        )
                    }
                    if (manualItemName.isNotBlank() && selectedManualInv == null) {
                        CombinedInventoryLookupSuggestions(
                            lang = lang,
                            query = manualItemName,
                            inventory = inventory,
                            showBuyingRate = posType == TransactionType.FARMER_BUY,
                            testTagPrefix = "pos_manual_suggest",
                            onSelectItem = { picked ->
                                selectedManualInv = picked
                                manualItemName = if (lang == AppLang.HI && picked.nameHi.isNotBlank()) picked.nameHi else picked.nameEn
                                manualUnit = picked.unit
                                manualRate = (if (posType == TransactionType.FARMER_BUY && picked.buyingRate > 0.0) picked.buyingRate else picked.sellingPrice).toString()
                            }
                        )
                    }
                    MeasureUnitSearchableDropdown(
                        lang = lang,
                        selectedUnit = manualUnit,
                        onUnitSelected = { manualUnit = it },
                        testTagPrefix = "pos_manual_unit_dropdown"
                    )
                    OutlinedTextField(
                        value = manualRate,
                        onValueChange = { manualRate = it },
                        label = { Text(S.t(lang, "Rate ₹ / ${manualUnit.code}", "दर ₹ / ${manualUnit.code}")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val activeGrams = if (hasConnectedScale) liveScaleGrams else 0
                                val q = if (activeGrams > 0 && manualUnit == MeasureUnit.GRAM) activeGrams.toDouble() else (manualQty.toDoubleOrNull() ?: 1.0)
                                val r = manualRate.toDoubleOrNull() ?: 0.0
                                if (manualItemName.isNotBlank() && q > 0 && r > 0) {
                                    onAddPosItem(selectedManualInv, manualItemName, manualUnit, q, r, TransactionType.CUSTOMER_SELL, liquidNotes)
                                    manualItemName = ""
                                    selectedManualInv = null
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pos_manual_sell_btn")
                        ) {
                            Text(S.t(lang, "+ Customer Sell", "+ ग्राहक बिक्री"), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val activeGrams = if (hasConnectedScale) liveScaleGrams else 0
                                val q = if (activeGrams > 0 && manualUnit == MeasureUnit.GRAM) activeGrams.toDouble() else (manualQty.toDoubleOrNull() ?: 1.0)
                                val r = manualRate.toDoubleOrNull() ?: 0.0
                                if (manualItemName.isNotBlank() && q > 0 && r > 0) {
                                    onAddPosItem(selectedManualInv, manualItemName, manualUnit, q, r, TransactionType.FARMER_BUY, liquidNotes)
                                    manualItemName = ""
                                    selectedManualInv = null
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pos_manual_buy_btn")
                        ) {
                            Text(S.t(lang, "+ Farmer Buy", "+ किसान खरीदी"), maxLines = 1)
                        }
                    }
                }
            }
        }

        // 4. Interactive POS Cart & Payment Checkout
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = S.t(lang, "Interactive POS Cart (${posCart.size})", "इंटरैक्टिव POS कार्ट (${posCart.size})"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = posType == TransactionType.CUSTOMER_SELL,
                            onClick = { onSetPosType(TransactionType.CUSTOMER_SELL) },
                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                        ) { Text(S.t(lang, "Customer Selling", "ग्राहक बिक्री")) }
                        SegmentedButton(
                            selected = posType == TransactionType.FARMER_BUY,
                            onClick = { onSetPosType(TransactionType.FARMER_BUY) },
                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                        ) { Text(S.t(lang, "Buying (Farmer/Vendor)", "खरीदी (किसान/विक्रेता)")) }
                    }

                    if (posCart.isEmpty()) {
                        Text(
                            text = S.t(lang, "Cart is empty. Add items from Inventory above.", "कार्ट खाली है। ऊपर से आइटम जोड़ें।"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        itemsIndexed(posCart) { idx, line ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(line.itemName, fontWeight = FontWeight.Bold)
                            Text(
                                "${"%.2f".format(line.quantity)} ${line.unit.code} × ${S.formatCurrency(line.rate)} = ${S.formatCurrency(line.lineTotal)}",
                                fontFamily = AyamMonoFontFamily,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                val nextQ = (line.quantity - 1.0).coerceAtLeast(0.25)
                                onUpdatePosLine(idx, line.copy(quantity = nextQ))
                            }) { Icon(Icons.Default.Remove, contentDescription = "Decrease") }
                            IconButton(onClick = {
                                onUpdatePosLine(idx, line.copy(quantity = line.quantity + 1.0))
                            }) { Icon(Icons.Default.Add, contentDescription = "Increase") }
                            IconButton(onClick = { onRemovePosLine(idx) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = S.t(lang, "Measure Unit:", "माप इकाई:"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        MeasureUnitSelectorChip(
                            lang = lang,
                            selectedUnit = line.unit,
                            onUnitSelected = { newUnit ->
                                if (newUnit != line.unit) {
                                    val newRate = UnitConversionHelper.convertRate(line.rate, line.unit, newUnit)
                                    onUpdatePosLine(idx, line.copy(unitName = newUnit.name, rate = newRate))
                                }
                            },
                            testTagPrefix = "pos_cart_unit_$idx"
                        )
                    }
                }
            }
        }

        if (posCart.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = S.t(lang, "Invoice GST & Tax Mode", "बिल GSTN और टैक्स विकल्प"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = posGstEnabled,
                                onClick = { onSetPosGstEnabled(true) },
                                shape = SegmentedButtonDefaults.itemShape(0, 2),
                                modifier = Modifier.testTag("pos_mode_with_gst")
                            ) {
                                Text(S.t(lang, "With GSTN & GST", "GSTN व GST सहित"), maxLines = 1)
                            }
                            SegmentedButton(
                                selected = !posGstEnabled,
                                onClick = { onSetPosGstEnabled(false) },
                                shape = SegmentedButtonDefaults.itemShape(1, 2),
                                modifier = Modifier.testTag("pos_mode_without_gst")
                            ) {
                                Text(S.t(lang, "Without GSTN & GST", "बिना GSTN व GST"), maxLines = 1)
                            }
                        }

                        if (posGstEnabled) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = S.t(lang, "Store GSTIN", "स्टोर GSTIN"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text(
                                            text = gstNumber.ifBlank { S.t(lang, "Not Configured", "सेट नहीं") },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = AyamMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = S.t(lang, "Select GST Tax Slab (%)", "GST टैक्स दर चुनें (%)"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        listOf(0.0, 5.0, 12.0, 18.0, 28.0).forEach { slab ->
                                            val isSelected = kotlin.math.abs(posGstRatePercent - slab) < 0.01
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = {
                                                    onSetPosGstRatePercent(slab)
                                                    customGstRateInput = slab.toInt().toString()
                                                },
                                                label = { Text("${slab.toInt()}%") },
                                                modifier = Modifier.testTag("pos_gst_slab_${slab.toInt()}")
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = customGstRateInput,
                                            onValueChange = { raw ->
                                                customGstRateInput = raw
                                                raw.toDoubleOrNull()?.let { onSetPosGstRatePercent(it) }
                                            },
                                            label = { Text(S.t(lang, "GST %", "GST %")) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier
                                                .weight(0.4f)
                                                .testTag("pos_gst_rate_input")
                                        )
                                        OutlinedTextField(
                                            value = posPartyGstin,
                                            onValueChange = onSetPosPartyGstin,
                                            label = { Text(S.t(lang, "Party GSTIN (Optional)", "पार्टी GSTIN (वैकल्पिक)")) },
                                            singleLine = true,
                                            modifier = Modifier
                                                .weight(0.6f)
                                                .testTag("pos_party_gstin_input")
                                        )
                                    }
                                    HorizontalDivider()
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(S.t(lang, "Taxable Subtotal", "कर-योग्य उप-योग"), style = MaterialTheme.typography.bodySmall)
                                        Text(S.formatCurrency(gstBreakdown.subtotal), fontFamily = AyamMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                                    }
                                    val halfRate = gstBreakdown.gstRatePercent / 2.0
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("CGST (${"%.2f".format(halfRate).trimEnd('0').trimEnd('.')}%)", style = MaterialTheme.typography.bodySmall)
                                        Text(S.formatCurrency(gstBreakdown.cgstAmount), fontFamily = AyamMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("SGST (${"%.2f".format(halfRate).trimEnd('0').trimEnd('.')}%)", style = MaterialTheme.typography.bodySmall)
                                        Text(S.formatCurrency(gstBreakdown.sgstAmount), fontFamily = AyamMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(S.t(lang, "Total GST Tax", "कुल GST टैक्स"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        Text(S.formatCurrency(gstBreakdown.gstAmount), fontFamily = AyamMonoFontFamily, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = S.t(
                                        lang,
                                        "Non-GST Retail Bill: Store GSTIN and GST tax will NOT be applied or printed.",
                                        "बिना GST खुदरा बिल: स्टोर GSTIN और GST टैक्स लागू या प्रिंट नहीं होगा।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        CartRewardDropdownsAndTotalRow(
                            lang = lang,
                            totalLabel = S.t(lang, "Payable Total", "कुल देय राशि"),
                            totalAmount = payableTotal,
                            totalKg = cartKg,
                            rewardOptions = rewardOptions,
                            rewardItems = rewardItems,
                            selectedOption = selectedRewardOption,
                            selectedItem = selectedRewardItem,
                            onSelectOption = { selectedRewardOptionId = it?.optionId },
                            onSelectItem = { selectedRewardItemId = it?.itemId },
                            testTagPrefix = "staff_pos"
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(PaymentMode.CASH, PaymentMode.ONLINE_UPI, PaymentMode.QR_CODE, PaymentMode.ATM_CARD).forEach { pm ->
                                FilterChip(
                                    selected = selectedPayment == pm,
                                    onClick = { selectedPayment = pm },
                                    label = { Text(S.payment(lang, pm)) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = billNotes,
                            onValueChange = { billNotes = it },
                            label = { Text(S.t(lang, "Invoice Notes (Optional)", "बिल नोट्स (वैकल्पिक)")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (selectedPayment == PaymentMode.QR_CODE) {
                                    showQrModal = true
                                } else {
                                    onCheckoutPos(selectedPayment, combinedNotesWithReward) {
                                        partySearch = ""
                                        billNotes = ""
                                        selectedRewardOptionId = null
                                        selectedRewardItemId = null
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("pos_checkout_btn")
                        ) {
                            Text(
                                if (posGstEnabled) {
                                    S.t(lang, "Generate GST Tax Invoice", "GST टैक्स बिल बनाएँ")
                                } else {
                                    S.t(lang, "Generate Non-GST Bill", "बिना GST बिल बनाएँ")
                                }
                            )
                        }

                        HorizontalDivider()
                        Text(
                            text = S.t(
                                lang,
                                "Instant Bill & Move to History (Print / Save PDF / WhatsApp)",
                                "तुरंत बिल प्रिंट / सेव / WhatsApp भेजें (कार्ट हटकर हिस्ट्री में दर्ज)"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onDirectPosInvoiceAction(selectedPayment, combinedNotesWithReward, PostBillActionType.PRINT_BILL) {
                                        partySearch = ""
                                        billNotes = ""
                                        selectedRewardOptionId = null
                                        selectedRewardItemId = null
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pos_direct_print_btn")
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(S.t(lang, "Print", "प्रिंट"), maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = {
                                    onDirectPosInvoiceAction(selectedPayment, combinedNotesWithReward, PostBillActionType.SAVE_PDF) {
                                        partySearch = ""
                                        billNotes = ""
                                        selectedRewardOptionId = null
                                        selectedRewardItemId = null
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pos_direct_save_pdf_btn")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(S.t(lang, "Save", "सेव"), maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    onDirectPosInvoiceAction(selectedPayment, combinedNotesWithReward, PostBillActionType.SEND_WHATSAPP) {
                                        partySearch = ""
                                        billNotes = ""
                                        selectedRewardOptionId = null
                                        selectedRewardItemId = null
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pos_direct_whatsapp_btn")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("WhatsApp", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            lang = lang,
            inventory = inventory,
            onDismiss = { showBarcodeScanner = false },
            onBarcodeScanned = { scannedCode ->
                itemSearch = scannedCode
                selectedPosCategory = null
            }
        )
    }

    if (showQrModal) {
        DynamicUpiQrDialog(
            amount = payableTotal,
            reference = posParty?.uniqueId ?: "AYAMPOS",
            lang = lang,
            onDismiss = { showQrModal = false },
            onConfirmPaid = {
                showQrModal = false
                onCheckoutPos(PaymentMode.QR_CODE, combinedNotesWithReward) {
                    partySearch = ""
                    billNotes = ""
                    selectedRewardOptionId = null
                    selectedRewardItemId = null
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StaffAssignedTasksTab(
    lang: AppLang,
    currentUser: UserEntity,
    users: List<UserEntity>,
    inventory: List<InventoryItemEntity>,
    deliveries: List<HomeDeliveryEntity>,
    bookings: List<ServiceBookingEntity>,
    farmerListings: List<FarmerSellListingEntity>,
    onUpdateDelivery: (HomeDeliveryEntity, DeliveryStatus) -> Unit,
    onCompleteDeliveryPayment: (HomeDeliveryEntity, PaymentMode) -> Unit,
    onUpdateBooking: (ServiceBookingEntity) -> Unit,
    onCompleteServiceJobPayment: (ServiceBookingEntity, List<CartLineItem>, String, PaymentMode) -> Unit,
    onApproveFarmerListing: (FarmerSellListingEntity) -> Unit,
    onAssignFarmerPickup: (FarmerSellListingEntity, UserEntity) -> Unit
) {
    val assignableMembers = remember(users) {
        users.filter { it.role in listOf(UserRole.STAFF, UserRole.TECHNICIAN, UserRole.MECHANIC, UserRole.DRIVER) }
    }
    var assignPickupTarget by remember { mutableStateOf<FarmerSellListingEntity?>(null) }
    val myDeliveries = deliveries.filter {
        it.assignedStaffId == currentUser.uniqueId &&
            it.status != DeliveryStatus.DELIVERED &&
            it.status != DeliveryStatus.DENIED
    }
    val myBookings = bookings.filter {
        (it.assignedMemberId == currentUser.uniqueId ||
            (it.category == BookingCategory.COLD_STORAGE && it.isOpenColdStoragePool)) &&
            it.status != BookingStatus.COMPLETED &&
            it.status != BookingStatus.CANCELLED &&
            it.status != BookingStatus.DENIED
    }
    val pickups = farmerListings.filter {
        it.takenFromHome && it.invoiceNo.isBlank() && it.status != ProduceStatus.BUY_COMPLETED
    }
    val assignedTotal = myDeliveries.size + myBookings.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = S.t(lang, "Assigned Deliveries, Jobs & Pickups", "असाइन की गई डिलीवरी, कार्य और पिकअप"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (assignedTotal > 0) {
                    RedDotBadge(
                        count = assignedTotal,
                        showCount = true,
                        modifier = Modifier.testTag("staff_tasks_header_red_dot")
                    )
                }
            }
        }
        if (myDeliveries.isEmpty() && myBookings.isEmpty() && pickups.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Assignment,
                    title = S.t(lang, "No Active Assigned Tasks", "कोई सक्रिय असाइन कार्य नहीं"),
                    subtitle = S.t(lang, "Tasks assigned by Master Admin appear here.", "मास्टर एडमिन द्वारा असाइन किए गए कार्य यहाँ दिखेंगे।")
                )
            }
        }
        items(myDeliveries, key = { it.orderId }) { del ->
            AssignedDeliveryCard(
                lang = lang,
                delivery = del,
                onUpdateDelivery = onUpdateDelivery,
                onCompleteDeliveryPayment = onCompleteDeliveryPayment
            )
        }

        items(myBookings, key = { it.bookingId }) { bkg ->
            AssignedServiceJobCard(
                lang = lang,
                booking = bkg,
                inventory = inventory,
                onUpdateBooking = onUpdateBooking,
                onCompleteJobPayment = onCompleteServiceJobPayment
            )
        }

        items(pickups, key = { it.listingId }) { listing ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("staff_pickup_card_${listing.listingId}")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${listing.listingId} • ${listing.farmerName} (${listing.farmerMobile})", fontWeight = FontWeight.Bold)
                    if (listing.farmerAddress.isNotBlank()) {
                        Text(
                            text = listing.farmerAddress,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("${S.t(lang, "Home Pickup", "घर से पिकअप")} • ${S.formatCurrency(listing.totalAmount)}", fontFamily = AyamMonoFontFamily)
                    Text(
                        text = if (listing.assignedStaffName.isNotBlank()) {
                            S.t(lang, "Assigned Staff: ${listing.assignedStaffName} (${listing.assignedStaffId})", "असाइन स्टाफ: ${listing.assignedStaffName} (${listing.assignedStaffId})")
                        } else {
                            S.t(lang, "Assigned Staff: Pending", "असाइन स्टाफ: लंबित")
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (listing.assignedStaffName.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { assignPickupTarget = listing },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("staff_assign_pickup_${listing.listingId}")
                        ) {
                            Text(
                                if (listing.assignedStaffId.isBlank())
                                    S.t(lang, "Assign Pickup Staff", "पिकअप स्टाफ असाइन करें")
                                else
                                    S.t(lang, "Reassign Staff", "स्टाफ बदलें")
                            )
                        }
                        Button(
                            onClick = { onApproveFarmerListing(listing) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(S.t(lang, "Complete Pickup & Pay", "पिकअप और भुगतान पूर्ण करें"))
                        }
                    }
                }
            }
        }
    }

    assignPickupTarget?.let { listing ->
        com.example.ui.screens.admin.MemberPickerDialog(
            lang = lang,
            title = S.t(lang, "Assign Staff for Home Pickup", "घर से पिकअप हेतु स्टाफ असाइन करें"),
            members = assignableMembers,
            onDismiss = { assignPickupTarget = null },
            onSelect = { member ->
                onAssignFarmerPickup(listing, member)
                assignPickupTarget = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalkInBookingSection(
    lang: AppLang,
    users: List<UserEntity>,
    inventory: List<InventoryItemEntity>,
    defaultCustomer: UserEntity,
    amcContracts: List<AmcContractEntity> = emptyList(),
    transactions: List<TransactionEntity> = emptyList(),
    onCreateBooking: (UserEntity, BookingCategory, VehicleSubType, String, String, TimeSlot, Boolean, List<CartLineItem>, String, Int) -> Unit,
    onSaveAmc: (AmcContractEntity, Boolean) -> Unit = { _, _ -> },
    onGenerateAmcFeeInvoice: (AmcContractEntity, PaymentMode) -> Unit = { _, _ -> },
    onViewInvoice: (TransactionEntity) -> Unit = {},
    onPrintAmcTerms: (AmcContractEntity) -> Unit = {},
    onShareAmcPdf: (AmcContractEntity) -> Unit = {},
    onDeleteAmc: (String) -> Unit = {}
) {
    var sectionMode by remember { mutableIntStateOf(0) }
    val accountAmcCount = remember(amcContracts, defaultCustomer.uniqueId, defaultCustomer.mobile) {
        AmcContractHelper.filterForUserAccount(amcContracts, defaultCustomer).size
    }

    var category by remember { mutableStateOf(BookingCategory.ELECTRICIAN) }
    var vehicleSub by remember { mutableStateOf(VehicleSubType.TRACTOR_HAL) }
    var coldChamber by remember { mutableStateOf(ColdStorageChamberType.CHILLED_PRODUCE) }
    var coldCommodity by remember { mutableStateOf("") }
    var coldQty by remember { mutableStateOf("100") }
    var coldUnit by remember { mutableStateOf(MeasureUnit.KILOGRAMS) }
    var coldDays by remember { mutableStateOf("15") }
    var coldStorageCart by remember { mutableStateOf<List<CartLineItem>>(emptyList()) }
    var work1 by remember { mutableStateOf("") }
    var prefDate by remember { mutableStateOf(ColdStorageDateHelper.todayIsoDate()) }
    var exitDate by remember { mutableStateOf(ColdStorageDateHelper.plusDaysIso(ColdStorageDateHelper.todayIsoDate(), 15)) }
    var timeSlot by remember { mutableStateOf(TimeSlot.MORNING) }
    var isHomeService by remember { mutableStateOf(true) }
    var customerQuery by remember { mutableStateOf("") }
    val selectedParty = remember(customerQuery, users, defaultCustomer) {
        val q = customerQuery.trim()
        users.find { it.uniqueId.equals(q, true) || it.mobile == q } ?: defaultCustomer
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            SegmentedButton(
                selected = sectionMode == 0,
                onClick = { sectionMode = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
                modifier = Modifier.testTag("walkin_service_mode_booking")
            ) {
                Text(S.t(lang, "Service Booking", "सर्विस बुकिंग"), maxLines = 1)
            }
            SegmentedButton(
                selected = sectionMode == 1,
                onClick = { sectionMode = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 2),
                modifier = Modifier.testTag("walkin_service_mode_amc")
            ) {
                Text(S.t(lang, "AMC ($accountAmcCount)", "AMC अनुबंध ($accountAmcCount)"), maxLines = 1)
            }
        }

        if (sectionMode == 1) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 84.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    AmcSectionHeaderAndList(
                        lang = lang,
                        currentUser = defaultCustomer,
                        users = users,
                        contracts = amcContracts,
                        transactions = transactions,
                        isMasterAdmin = false,
                        allowCustomerSwitch = true,
                        onSaveAmc = onSaveAmc,
                        onApproveAmc = null,
                        onGenerateAmcFeeInvoice = onGenerateAmcFeeInvoice,
                        onViewInvoice = onViewInvoice,
                        onPrintAmcTerms = onPrintAmcTerms,
                        onShareAmcPdf = onShareAmcPdf,
                        onDeleteAmc = onDeleteAmc,
                        testTagPrefix = "member_amc"
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                contentPadding = PaddingValues(16.dp, 6.dp, 16.dp, 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
        item {
            Text(
                S.t(lang, "Service, Tent, Vehicle & Cold Storage", "सर्विस, टेंट, वाहन व कोल्ड स्टोरेज बुकिंग"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = customerQuery,
                onValueChange = { customerQuery = it },
                label = { Text(S.t(lang, "Customer Mobile or ID (Optional)", "ग्राहक मोबाइल या ID (वैकल्पिक)")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text("${S.t(lang, "Booking For", "बुकिंग कर्ता")}: ${selectedParty.name} (${selectedParty.uniqueId})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(6.dp))
            val bookingCategoryOptions = remember(lang) {
                BookingCategory.entries.map { cat ->
                    SearchableDropdownOption(
                        value = cat,
                        primaryLabel = S.bookingCat(lang, cat),
                        secondaryLabel = if (lang == AppLang.HI) cat.labelEn else cat.labelHi,
                        searchKeywords = "${cat.name} ${cat.labelEn} ${cat.labelHi}",
                        testTag = "walkin_booking_cat_${cat.name}"
                    )
                }
            }
            SearchableDropdownField(
                lang = lang,
                label = S.t(lang, "Service / Booking Category", "सर्विस / बुकिंग श्रेणी"),
                selectedLabel = S.bookingCat(lang, category),
                options = bookingCategoryOptions,
                selectedValue = category,
                onSelect = { category = it },
                leadingIcon = Icons.Default.Build,
                searchPlaceholder = S.t(lang, "Search Service, Tent, Vehicle, Cold Storage...", "सर्विस, टेंट, वाहन, कोल्ड स्टोरेज खोजें..."),
                testTagPrefix = "walkin_booking_cat_dropdown"
            )
            if (category == BookingCategory.VEHICLE_BOOKING) {
                Spacer(modifier = Modifier.height(6.dp))
                val vehicleOptions = remember(lang) {
                    VehicleSubType.entries.filter { it != VehicleSubType.NONE }.map { v ->
                        SearchableDropdownOption(
                            value = v,
                            primaryLabel = S.vehicleSub(lang, v),
                            secondaryLabel = if (lang == AppLang.HI) v.labelEn else v.labelHi,
                            searchKeywords = "${v.name} ${v.labelEn} ${v.labelHi}"
                        )
                    }
                }
                SearchableDropdownField(
                    lang = lang,
                    label = S.t(lang, "Vehicle / Tractor Type", "वाहन / ट्रैक्टर प्रकार"),
                    selectedLabel = S.vehicleSub(lang, vehicleSub),
                    options = vehicleOptions,
                    selectedValue = vehicleSub,
                    onSelect = { vehicleSub = it },
                    leadingIcon = Icons.Default.DirectionsCar,
                    searchPlaceholder = S.t(lang, "Search Vehicle / Tractor...", "वाहन / ट्रैक्टर खोजें..."),
                    testTagPrefix = "walkin_vehicle_dropdown"
                )
            }
            if (category == BookingCategory.COLD_STORAGE) {
                Spacer(modifier = Modifier.height(6.dp))
                ColdStorageBookingModuleCard(
                    lang = lang,
                    chamberType = coldChamber,
                    onChamberSelected = { coldChamber = it },
                    commodityName = coldCommodity,
                    onCommodityChange = { coldCommodity = it },
                    qtyInput = coldQty,
                    onQtyChange = { coldQty = it },
                    measureUnit = coldUnit,
                    onMeasureUnitSelected = { coldUnit = it },
                    daysInput = coldDays,
                    onDaysChange = { coldDays = it },
                    inventory = inventory,
                    coldStorageCart = coldStorageCart,
                    onColdStorageCartChange = { coldStorageCart = it },
                    prefDate = prefDate,
                    onPrefDateChange = { prefDate = it },
                    exitDate = exitDate,
                    onExitDateChange = { exitDate = it },
                    testTagPrefix = "walkin_cold_storage"
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = work1,
                onValueChange = { work1 = it },
                label = {
                    Text(
                        if (category == BookingCategory.COLD_STORAGE)
                            S.t(lang, "Storage Notes / Packaging Details (Optional)", "भंडारण नोट्स / पैकिंग विवरण (वैकल्पिक)")
                        else
                            S.t(lang, "Work Details No-1 (30-word requirement)", "कार्य विवरण क्र.-1 (30 शब्दों में समस्या)")
                    )
                },
                minLines = if (category == BookingCategory.COLD_STORAGE) 2 else 3,
                modifier = Modifier.fillMaxWidth()
            )
            if (category != BookingCategory.COLD_STORAGE) {
                Spacer(modifier = Modifier.height(6.dp))
                CalendarDatePickerField(
                    lang = lang,
                    label = S.t(lang, "Preferred Date", "पसंदीदा तारीख"),
                    selectedDate = prefDate,
                    onDateSelected = { prefDate = it },
                    testTag = "walkin_pref_date_picker"
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            val timeSlotOptions = remember(lang) {
                TimeSlot.entries.map { ts ->
                    SearchableDropdownOption(
                        value = ts,
                        primaryLabel = S.timeSlot(lang, ts),
                        secondaryLabel = if (lang == AppLang.HI) ts.labelEn else ts.labelHi,
                        searchKeywords = "${ts.name} ${ts.labelEn} ${ts.labelHi}"
                    )
                }
            }
            SearchableDropdownField(
                lang = lang,
                label = S.t(lang, "Time Slot", "समय स्लॉट"),
                selectedLabel = S.timeSlot(lang, timeSlot),
                options = timeSlotOptions,
                selectedValue = timeSlot,
                onSelect = { timeSlot = it },
                leadingIcon = Icons.Default.Schedule,
                searchPlaceholder = S.t(lang, "Search Time Slot...", "समय स्लॉट खोजें..."),
                testTagPrefix = "walkin_timeslot_dropdown"
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (category == BookingCategory.COLD_STORAGE)
                        S.t(lang, "Home Crate Pickup Required", "घर से माल पिकअप आवश्यक")
                    else
                        S.t(lang, "Home Service Required", "होम सर्विस आवश्यक")
                )
                Switch(checked = isHomeService, onCheckedChange = { isHomeService = it })
            }
            Button(
                onClick = {
                    val (effectiveWork1, preview, daysCount) = if (category == BookingCategory.COLD_STORAGE) {
                        buildColdStorageMultiItemBookingPayload(
                            chamberType = coldChamber,
                            cartItems = coldStorageCart,
                            commodityName = coldCommodity,
                            qtyInput = coldQty,
                            measureUnit = coldUnit,
                            daysInput = coldDays,
                            prefDate = prefDate,
                            exitDate = exitDate,
                            extraNotes = work1
                        )
                    } else {
                        val defaultSrv = inventory.firstOrNull { it.category == com.example.data.model.ItemCategory.SERVICE_CHARGE }
                        val list = if (defaultSrv != null) {
                            listOf(CartLineItem(defaultSrv.itemId, defaultSrv.nameEn, defaultSrv.nameHi, defaultSrv.unit.name, 1.0, defaultSrv.sellingPrice, defaultSrv.isFixedPrice))
                        } else emptyList()
                        Triple(work1, list, 0)
                    }
                    onCreateBooking(
                        selectedParty,
                        category,
                        if (category == BookingCategory.VEHICLE_BOOKING) vehicleSub else VehicleSubType.NONE,
                        effectiveWork1,
                        prefDate,
                        timeSlot,
                        isHomeService,
                        preview,
                        if (category == BookingCategory.COLD_STORAGE) exitDate else "",
                        daysCount
                    )
                    work1 = ""
                    coldCommodity = ""
                    coldStorageCart = emptyList()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("walkin_submit_booking_btn")
            ) {
                Text(
                    if (category == BookingCategory.COLD_STORAGE)
                        S.t(lang, "Submit Cold Storage Booking", "कोल्ड स्टोरेज बुकिंग सबमिट करें")
                    else
                        S.t(lang, "Submit Service Booking", "सर्विस बुकिंग सबमिट करें")
                )
            }
        }
        }
    }
}
}

@Composable
private fun StaffHistoryTab(
    lang: AppLang,
    currentUser: UserEntity,
    transactions: List<TransactionEntity>,
    onViewInvoice: (TransactionEntity) -> Unit
) {
    AccountMyHistoryView(
        lang = lang,
        currentUser = currentUser,
        transactions = transactions,
        onViewInvoice = onViewInvoice
    )
}
