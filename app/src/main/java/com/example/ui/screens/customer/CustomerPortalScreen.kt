package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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
import com.example.data.model.ServiceBookingEntity
import com.example.data.model.TimeSlot
import com.example.data.model.TransactionEntity
import com.example.data.model.UnitConversionHelper
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VehicleSubType
import com.example.ui.components.AccountMyHistoryView
import com.example.ui.components.AmcSectionHeaderAndList
import com.example.ui.components.AyamTopAppBar
import com.example.ui.components.BadgeTone
import com.example.ui.components.CalendarDatePickerField
import com.example.ui.components.CategoryFilterSearchableDropdown
import com.example.ui.components.ColdStorageBookingModuleCard
import com.example.ui.components.CombinedInventoryLookupSuggestions
import com.example.ui.components.CombinedInventorySearchHelper
import com.example.ui.components.DeleteOwnAccountSectionCard
import com.example.ui.components.DynamicUpiQrDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MeasureUnitSearchableDropdown
import com.example.ui.components.MeasureUnitSelectorChip
import com.example.ui.components.SearchableDropdownField
import com.example.ui.components.SearchableDropdownOption
import com.example.ui.components.SequentialDotBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.StoreHeroBannerCard
import com.example.ui.components.buildColdStorageBookingPayload
import com.example.ui.components.buildColdStorageMultiItemBookingPayload
import com.example.ui.theme.AyamMonoFontFamily
import com.example.ui.viewmodel.PostBillActionType
import com.example.util.S

@Composable
fun CustomerPortalScreen(
    lang: AppLang,
    currentUser: UserEntity,
    gstNumber: String,
    inventory: List<InventoryItemEntity>,
    shopCart: List<CartLineItem>,
    farmerSellCart: List<CartLineItem>,
    deliveries: List<HomeDeliveryEntity>,
    farmerListings: List<FarmerSellListingEntity>,
    bookings: List<ServiceBookingEntity>,
    amcContracts: List<AmcContractEntity> = emptyList(),
    transactions: List<TransactionEntity>,
    snackbarHostState: SnackbarHostState,
    navigateToHistoryTrigger: Int = 0,
    onToggleLang: () -> Unit,
    onLogout: () -> Unit,
    onAddShopItem: (InventoryItemEntity, MeasureUnit) -> Unit,
    onAddManualShopItem: (CartLineItem) -> Unit = {},
    onUpdateShopItem: (Int, CartLineItem) -> Unit,
    onRemoveShopItem: (Int) -> Unit,
    onCheckoutShop: (String, PaymentMode, Boolean, String) -> Unit,
    onDirectShopInvoiceAction: (String, PaymentMode, Boolean, PostBillActionType, String) -> Unit,
    onAddFarmerSellItem: (CartLineItem) -> Unit,
    onUpdateFarmerSellItem: (Int, CartLineItem) -> Unit,
    onRemoveFarmerSellItem: (Int) -> Unit,
    onSubmitFarmerSellCart: (Boolean, PaymentMode, String) -> Unit,
    onCreateBooking: (UserEntity, BookingCategory, VehicleSubType, String, String, TimeSlot, Boolean, List<CartLineItem>, String, Int) -> Unit,
    onCancelBooking: (ServiceBookingEntity) -> Unit,
    onSaveAmc: (AmcContractEntity, Boolean) -> Unit = { _, _ -> },
    onGenerateAmcFeeInvoice: (AmcContractEntity, PaymentMode) -> Unit = { _, _ -> },
    onPrintAmcTerms: (AmcContractEntity) -> Unit = {},
    onShareAmcPdf: (AmcContractEntity) -> Unit = {},
    onDeleteAmc: (String) -> Unit = {},
    onViewInvoice: (TransactionEntity) -> Unit,
    storeSyncCode: String = com.example.data.local.PreferencesManager.DEFAULT_STORE_CODE,
    onSyncProfileToStore: (String) -> Unit = {},
    onDeleteOwnAccount: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(navigateToHistoryTrigger) {
        if (navigateToHistoryTrigger > 0) {
            selectedTab = 3
        }
    }

    val navItems = listOf(
        Triple(S.t(lang, "Shop", "दुकान"), Icons.Default.ShoppingCart, "cust_nav_shop"),
        Triple(S.t(lang, "Sell Crop", "उपज बेचें"), Icons.Default.Agriculture, "cust_nav_sell"),
        Triple(S.t(lang, "Service", "सर्विस"), Icons.Default.Build, "cust_nav_service"),
        Triple(S.t(lang, "My History", "माय हिस्ट्री"), Icons.Default.History, "cust_nav_history")
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp
        Scaffold(
            topBar = {
                AyamTopAppBar(
                    title = S.t(lang, "Customer, Farmer & Vendor Portal", "ग्राहक, किसान व विक्रेता पोर्टल"),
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
                                icon = { Icon(icon, contentDescription = label) },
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
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                modifier = Modifier.testTag(tag)
                            )
                        }
                    }
                }

                when (selectedTab) {
                    0 -> ShopAndHomeDeliveryTab(
                        lang = lang,
                        currentUser = currentUser,
                        gstNumber = gstNumber,
                        inventory = inventory,
                        cart = shopCart,
                        deliveries = deliveries.filter { it.customerId == currentUser.uniqueId },
                        transactions = transactions,
                        onAddItem = onAddShopItem,
                        onAddManualItem = onAddManualShopItem,
                        onUpdateItem = onUpdateShopItem,
                        onRemoveItem = onRemoveShopItem,
                        onCheckout = onCheckoutShop,
                        onDirectShopInvoiceAction = onDirectShopInvoiceAction,
                        onViewInvoice = onViewInvoice,
                        storeSyncCode = storeSyncCode,
                        onSyncProfileToStore = onSyncProfileToStore,
                        onDeleteOwnAccount = onDeleteOwnAccount
                    )
                    1 -> FarmerSellTab(
                        lang = lang,
                        currentUser = currentUser,
                        inventory = inventory,
                        sellCart = farmerSellCart,
                        myListings = farmerListings.filter {
                            it.farmerId == currentUser.uniqueId &&
                                it.invoiceNo.isBlank() &&
                                it.status != ProduceStatus.BUY_COMPLETED
                        },
                        onAddItem = onAddFarmerSellItem,
                        onUpdateItem = onUpdateFarmerSellItem,
                        onRemoveItem = onRemoveFarmerSellItem,
                        onSubmitCart = onSubmitFarmerSellCart
                    )
                    2 -> CustomerServiceBookingTab(
                        lang = lang,
                        currentUser = currentUser,
                        inventory = inventory,
                        myBookings = bookings.filter {
                            it.customerId == currentUser.uniqueId &&
                                it.invoiceNo.isBlank() &&
                                it.status != BookingStatus.COMPLETED
                        },
                        amcContracts = amcContracts,
                        transactions = transactions,
                        onCreateBooking = onCreateBooking,
                        onCancelBooking = onCancelBooking,
                        onSaveAmc = onSaveAmc,
                        onGenerateAmcFeeInvoice = onGenerateAmcFeeInvoice,
                        onPrintAmcTerms = onPrintAmcTerms,
                        onShareAmcPdf = onShareAmcPdf,
                        onDeleteAmc = onDeleteAmc,
                        onViewInvoice = onViewInvoice
                    )
                    3 -> CustomerHistoryTab(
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
private fun ShopAndHomeDeliveryTab(
    lang: AppLang,
    currentUser: UserEntity,
    gstNumber: String,
    inventory: List<InventoryItemEntity>,
    cart: List<CartLineItem>,
    deliveries: List<HomeDeliveryEntity>,
    transactions: List<TransactionEntity>,
    onAddItem: (InventoryItemEntity, MeasureUnit) -> Unit,
    onAddManualItem: (CartLineItem) -> Unit,
    onUpdateItem: (Int, CartLineItem) -> Unit,
    onRemoveItem: (Int) -> Unit,
    onCheckout: (String, PaymentMode, Boolean, String) -> Unit,
    onDirectShopInvoiceAction: (String, PaymentMode, Boolean, PostBillActionType, String) -> Unit,
    onViewInvoice: (TransactionEntity) -> Unit,
    storeSyncCode: String = com.example.data.local.PreferencesManager.DEFAULT_STORE_CODE,
    onSyncProfileToStore: (String) -> Unit = {},
    onDeleteOwnAccount: () -> Unit = {}
) {
    var syncCodeInput by remember(storeSyncCode) { mutableStateOf(storeSyncCode) }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ItemCategory?>(null) }
    var showManualEntry by remember { mutableStateOf(false) }
    var manualShopName by remember { mutableStateOf("") }
    var manualShopQty by remember { mutableStateOf("1") }
    var manualShopUnit by remember { mutableStateOf(MeasureUnit.KILOGRAMS) }
    var manualShopRate by remember { mutableStateOf("0") }
    var deliveryAddr by remember(currentUser.address) { mutableStateOf(currentUser.address) }
    var isHomeDelivery by remember { mutableStateOf(true) }
    var paymentMode by remember { mutableStateOf(PaymentMode.COD) }
    var showQr by remember { mutableStateOf(false) }
    val selectedShopUnitMap = remember { mutableStateMapOf<String, MeasureUnit>() }

    val filtered = remember(inventory, search, selectedCategory) {
        CombinedInventorySearchHelper.filter(inventory, search).filter { item ->
            selectedCategory == null || item.category == selectedCategory
        }
    }
    val cartTotal = cart.sumOf { it.lineTotal }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StoreHeroBannerCard(lang = lang, gstNumber = gstNumber)
        }

        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_store_sync_card")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = S.t(
                            lang,
                            "Store Sync Link • Sync Profile to Master Admin",
                            "स्टोर सिंक लिंक • प्रोफ़ाइल को मास्टर एडमिन से जोड़ें"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = syncCodeInput,
                            onValueChange = { syncCodeInput = it.uppercase().filter { ch -> ch.isLetterOrDigit() || ch == '_' || ch == '-' } },
                            label = { Text(S.t(lang, "Shop Sync Code", "शॉप सिंक कोड")) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("customer_store_sync_code_input")
                        )
                        FilledTonalButton(
                            onClick = { onSyncProfileToStore(syncCodeInput) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("customer_sync_profile_btn")
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(S.t(lang, "Sync to Admin", "एडमिन से सिंक"))
                        }
                    }
                }
            }
        }

        // Live Order & Delivery Tracking
        if (deliveries.isNotEmpty()) {
            item {
                Text(
                    S.t(lang, "Live Order & Delivery Tracking", "लाइव ऑर्डर और डिलीवरी ट्रैकिंग"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(deliveries, key = { it.orderId }) { del ->
                val progress = when (del.status) {
                    DeliveryStatus.PENDING -> 0.25f
                    DeliveryStatus.APPROVED_ASSIGNED -> 0.5f
                    DeliveryStatus.OUT_FOR_DELIVERY -> 0.78f
                    DeliveryStatus.DELIVERED -> 1f
                    DeliveryStatus.DENIED -> 0f
                }
                val linkedInvoice = remember(transactions, del.invoiceNo) {
                    del.invoiceNo.takeIf { it.isNotBlank() }?.let { inv ->
                        transactions.firstOrNull { it.invoiceNo == inv }
                    }
                }
                val approvalLabel = when (del.status) {
                    DeliveryStatus.PENDING -> S.t(lang, "Awaiting Admin Approval", "एडमिन स्वीकृति लंबित")
                    DeliveryStatus.DENIED -> S.t(lang, "Denied by Admin", "एडमिन द्वारा अस्वीकृत")
                    DeliveryStatus.DELIVERED -> S.t(lang, "Approved & Completed", "स्वीकृत व पूर्ण")
                    else -> S.t(lang, "Approved by Admin", "एडमिन द्वारा स्वीकृत")
                }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cust_delivery_card_${del.orderId}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${del.orderId} • ${S.formatCurrency(del.totalAmount)}", fontFamily = AyamMonoFontFamily, fontWeight = FontWeight.Bold)
                            StatusBadge(
                                S.deliveryStatus(lang, del.status),
                                when (del.status) {
                                    DeliveryStatus.DELIVERED -> BadgeTone.SUCCESS
                                    DeliveryStatus.DENIED -> BadgeTone.DANGER
                                    DeliveryStatus.PENDING -> BadgeTone.WARNING
                                    else -> BadgeTone.INFO
                                }
                            )
                        }
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(S.t(lang, "Pending", "लंबित"), style = MaterialTheme.typography.labelSmall)
                            Text(S.t(lang, "Assigned", "असाइन"), style = MaterialTheme.typography.labelSmall)
                            Text(S.t(lang, "On Way", "रास्ते में"), style = MaterialTheme.typography.labelSmall)
                            Text(S.t(lang, "Delivered", "पहुँचा"), style = MaterialTheme.typography.labelSmall)
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cust_delivery_status_col_${del.orderId}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(S.t(lang, "Order Status:", "ऑर्डर स्थिति:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(S.deliveryStatus(lang, del.status), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(S.t(lang, "Admin Approval:", "एडमिन स्वीकृति:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(approvalLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(S.t(lang, "Assigned Member:", "असाइन कर्मी:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = if (del.assignedStaffName.isNotBlank()) {
                                            "${del.assignedStaffName} (${del.assignedStaffId}) • ${del.assignedStaffMobile}"
                                        } else {
                                            S.t(lang, "Awaiting Assignment", "असाइन लंबित")
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (del.assignedStaffName.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(S.t(lang, "Payment Mode:", "भुगतान माध्यम:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(S.payment(lang, del.paymentMode), style = MaterialTheme.typography.labelMedium)
                                }
                                if (del.estimatedTime.isNotBlank()) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(S.t(lang, "ETA:", "अपेक्षित समय:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(del.estimatedTime, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                if (del.invoiceNo.isNotBlank()) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(S.t(lang, "Invoice No:", "बिल क्रमांक:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(del.invoiceNo, style = MaterialTheme.typography.labelMedium, fontFamily = AyamMonoFontFamily, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        if (linkedInvoice != null) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                FilledTonalButton(
                                    onClick = { onViewInvoice(linkedInvoice) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("cust_del_view_inv_${del.orderId}")
                                ) {
                                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(S.t(lang, "View Invoice", "बिल देखें"))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Shop Combined Inventory Search
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text(S.t(lang, "Search Combined Inventory (Name, ID, Barcode)", "संयुक्त इन्वेंटरी खोजें (नाम, ID, बारकोड)")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (search.isNotEmpty()) {
                            IconButton(onClick = { search = "" }) {
                                Icon(Icons.Default.Close, contentDescription = S.t(lang, "Clear", "साफ़ करें"))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cust_shop_search")
                )
                CategoryFilterSearchableDropdown(
                    lang = lang,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it },
                    testTagPrefix = "cust_shop_category_dropdown"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = S.t(lang, "Matches: ${filtered.size}", "मिलान: ${filtered.size}"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilterChip(
                        selected = showManualEntry || (search.isNotBlank() && filtered.isEmpty()),
                        onClick = { showManualEntry = !showManualEntry },
                        label = { Text(S.t(lang, "+ Manual Unlisted Item", "+ मैनुअल आइटम जोड़ें")) },
                        modifier = Modifier.testTag("cust_toggle_manual_shop_btn")
                    )
                }
            }
        }

        if (showManualEntry || (search.isNotBlank() && filtered.isEmpty())) {
            item {
                val prefilledName = manualShopName.ifBlank { search.trim() }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cust_manual_shop_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (search.isNotBlank() && filtered.isEmpty()) {
                                S.t(
                                    lang,
                                    "\"${search.trim()}\" not found in Combined Inventory — Manual Item Entry",
                                    "\"${search.trim()}\" संयुक्त इन्वेंटरी में नहीं मिला — मैनुअल नाम से जोड़ें"
                                )
                            } else {
                                S.t(lang, "Manual / Custom Item Entry for Cart", "कार्ट के लिए मैनुअल / कस्टम आइटम प्रविष्टि")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedTextField(
                            value = prefilledName,
                            onValueChange = { manualShopName = it },
                            label = { Text(S.t(lang, "Manual Item Name", "मैनुअल आइटम नाम")) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cust_manual_shop_name")
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = manualShopQty,
                                onValueChange = { manualShopQty = it },
                                label = { Text(S.t(lang, "Qty", "मात्रा")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(0.8f)
                            )
                            OutlinedTextField(
                                value = manualShopRate,
                                onValueChange = { manualShopRate = it },
                                label = { Text(S.t(lang, "Rate ₹", "दर ₹")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(0.9f)
                            )
                            MeasureUnitSelectorChip(
                                lang = lang,
                                selectedUnit = manualShopUnit,
                                onUnitSelected = { manualShopUnit = it },
                                testTagPrefix = "cust_manual_shop_unit"
                            )
                        }
                        Button(
                            onClick = {
                                val finalName = prefilledName.trim()
                                val q = (manualShopQty.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.1)
                                val r = (manualShopRate.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                                if (finalName.isNotBlank()) {
                                    onAddManualItem(
                                        CartLineItem(
                                            itemId = "",
                                            itemName = finalName,
                                            itemNameHi = finalName,
                                            unitName = manualShopUnit.name,
                                            quantity = q,
                                            rate = r,
                                            rateLocked = false,
                                            manualEntry = true
                                        )
                                    )
                                    manualShopName = ""
                                    search = ""
                                    showManualEntry = false
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("cust_add_manual_shop_item")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(S.t(lang, "Add Manual Item to Cart", "मैनुअल आइटम कार्ट में जोड़ें"))
                        }
                    }
                }
            }
        }

        items(filtered, key = { it.itemId }) { item ->
            val chosenUnit = selectedShopUnitMap[item.itemId] ?: item.unit
            val displayRate = UnitConversionHelper.convertRate(item.sellingPrice, item.unit, chosenUnit)
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (lang == AppLang.HI) item.nameHi else item.nameEn, fontWeight = FontWeight.Bold)
                            Text(
                                "${item.itemId} • ${S.formatCurrency(displayRate)} / ${chosenUnit.code}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = AyamMonoFontFamily,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MeasureUnitSelectorChip(
                                lang = lang,
                                selectedUnit = chosenUnit,
                                onUnitSelected = { selectedShopUnitMap[item.itemId] = it },
                                testTagPrefix = "cust_shop_unit_${item.itemId}"
                            )
                            Button(
                                onClick = { onAddItem(item, chosenUnit) },
                                modifier = Modifier.testTag("cust_add_cart_${item.itemId}")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(S.t(lang, "Add", "जोड़ें"))
                            }
                        }
                    }
                }
            }
        }

        // Cart & Checkout
        if (cart.isNotEmpty()) {
            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    S.t(lang, "My Cart (${cart.size})", "मेरा कार्ट (${cart.size})"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            itemsIndexed(cart) { idx, line ->
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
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
                                Text(if (lang == AppLang.HI && line.itemNameHi.isNotBlank()) line.itemNameHi else line.itemName, fontWeight = FontWeight.Bold)
                                Text("${"%.2f".format(line.quantity)} ${line.unit.code} × ${S.formatCurrency(line.rate)} = ${S.formatCurrency(line.lineTotal)}", fontFamily = AyamMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = {
                                    val nq = (line.quantity - 1.0).coerceAtLeast(1.0)
                                    onUpdateItem(idx, line.copy(quantity = nq))
                                }) { Icon(Icons.Default.Remove, contentDescription = "Decrease") }
                                IconButton(onClick = { onUpdateItem(idx, line.copy(quantity = line.quantity + 1.0)) }) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase")
                                }
                                IconButton(onClick = { onRemoveItem(idx) }) {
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
                                S.t(lang, "Measure Unit", "माप इकाई"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            MeasureUnitSelectorChip(
                                lang = lang,
                                selectedUnit = line.unit,
                                onUnitSelected = { newUnit ->
                                    val baseInv = inventory.firstOrNull { it.itemId == line.itemId }
                                    val newRate = if (baseInv != null) {
                                        UnitConversionHelper.convertRate(baseInv.sellingPrice, baseInv.unit, newUnit)
                                    } else {
                                        UnitConversionHelper.convertRate(line.rate, line.unit, newUnit)
                                    }
                                    onUpdateItem(idx, line.copy(unitName = newUnit.name, rate = newRate))
                                },
                                testTagPrefix = "cust_cart_unit_$idx"
                            )
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(S.t(lang, "Home Delivery", "होम डिलीवरी"))
                            Switch(checked = isHomeDelivery, onCheckedChange = { isHomeDelivery = it })
                        }
                        if (isHomeDelivery) {
                            OutlinedTextField(value = deliveryAddr, onValueChange = { deliveryAddr = it }, label = { Text(S.t(lang, "Delivery Address", "डिलीवरी पता")) }, modifier = Modifier.fillMaxWidth())
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(PaymentMode.COD, PaymentMode.ONLINE_UPI, PaymentMode.QR_CODE, PaymentMode.ATM_CARD).forEach { pm ->
                                FilterChip(selected = paymentMode == pm, onClick = { paymentMode = pm }, label = { Text(S.payment(lang, pm)) })
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(S.t(lang, "Order Total", "ऑर्डर कुल"), fontWeight = FontWeight.Bold)
                            Text(S.formatCurrency(cartTotal), fontFamily = AyamMonoFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Button(
                            onClick = {
                                if (paymentMode == PaymentMode.QR_CODE) showQr = true
                                else onCheckout(deliveryAddr, paymentMode, isHomeDelivery, "")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("cust_place_order_btn")
                        ) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "Place Order & Generate Bill", "ऑर्डर बुक करें व बिल बनाएँ"))
                        }

                        HorizontalDivider()
                        Text(
                            text = S.t(
                                lang,
                                "Instant Invoice (Print / Save PDF / WhatsApp -> My History)",
                                "तुरंत बिल (प्रिंट / सेव / WhatsApp -> माय हिस्ट्री में दर्ज)"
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
                                    onDirectShopInvoiceAction(deliveryAddr, paymentMode, isHomeDelivery, PostBillActionType.PRINT_BILL, "")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("cust_direct_print_btn")
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(S.t(lang, "Print", "प्रिंट"), maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = {
                                    onDirectShopInvoiceAction(deliveryAddr, paymentMode, isHomeDelivery, PostBillActionType.SAVE_PDF, "")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("cust_direct_save_pdf_btn")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(S.t(lang, "Save", "सेव"), maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    onDirectShopInvoiceAction(deliveryAddr, paymentMode, isHomeDelivery, PostBillActionType.SEND_WHATSAPP, "")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("cust_direct_whatsapp_btn")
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

        if (currentUser.role in listOf(UserRole.CUSTOMER, UserRole.FARMER)) {
            item(key = "delete_own_account_footer") {
                DeleteOwnAccountSectionCard(
                    lang = lang,
                    currentUser = currentUser,
                    onConfirmDeleteAccount = onDeleteOwnAccount
                )
            }
        }
    }

    if (showQr) {
        DynamicUpiQrDialog(
            amount = cartTotal,
            reference = currentUser.uniqueId,
            lang = lang,
            onDismiss = { showQr = false },
            onConfirmPaid = {
                showQr = false
                onCheckout(deliveryAddr, PaymentMode.QR_CODE, isHomeDelivery, "")
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FarmerSellTab(
    lang: AppLang,
    currentUser: UserEntity,
    inventory: List<InventoryItemEntity>,
    sellCart: List<CartLineItem>,
    myListings: List<FarmerSellListingEntity>,
    onAddItem: (CartLineItem) -> Unit,
    onUpdateItem: (Int, CartLineItem) -> Unit,
    onRemoveItem: (Int) -> Unit,
    onSubmitCart: (Boolean, PaymentMode, String) -> Unit
) {
    var produceType by remember { mutableStateOf("Grains") }
    var itemName by remember { mutableStateOf("") }
    var selectedInvItem by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var sellRate by remember { mutableStateOf("28") }
    var qty by remember { mutableStateOf("10") }
    var unit by remember { mutableStateOf(MeasureUnit.KILOGRAMS) }
    var takenFromHome by remember { mutableStateOf(false) }
    var paymentMode by remember { mutableStateOf(PaymentMode.CASH) }

    val sellUnits = MeasureUnit.entries

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(S.t(lang, "Farmer / Customer Sell Produce", "किसान / ग्राहक उपज बिक्री"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val produceCategoryOptions = remember(lang) {
                        listOf(
                            Triple("Grains", "अनाज", "grains anaj wheat rice"),
                            Triple("Vegetables", "सब्ज़ियाँ", "vegetables sabzi potato onion tomato"),
                            Triple("Fruits", "फल", "fruits phal mango apple banana"),
                            Triple("Grocery", "किराना", "grocery kirana pulses dal"),
                            Triple("Oils & Liquids", "तेल व तरल", "oil mustard milk"),
                            Triple("Agri Inputs", "कृषि सामग्री", "seeds fertilizer खाद बीज"),
                            Triple("General Items", "सामान्य वस्तु", "general other अन्य")
                        ).map { (en, hi, kw) ->
                            SearchableDropdownOption(
                                value = en,
                                primaryLabel = S.t(lang, en, hi),
                                secondaryLabel = if (lang == AppLang.HI) en else hi,
                                searchKeywords = kw,
                                testTag = "farmer_produce_cat_${en.lowercase().replace(" ", "_")}"
                            )
                        }
                    }
                    SearchableDropdownField(
                        lang = lang,
                        label = S.t(lang, "Produce Category", "उपज श्रेणी"),
                        selectedLabel = produceCategoryOptions.firstOrNull { it.value == produceType }?.primaryLabel ?: produceType,
                        options = produceCategoryOptions,
                        selectedValue = produceType,
                        onSelect = { produceType = it },
                        leadingIcon = Icons.Default.Agriculture,
                        searchPlaceholder = S.t(lang, "Search Produce Category...", "उपज श्रेणी खोजें..."),
                        testTagPrefix = "farmer_produce_cat_dropdown"
                    )
                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { next ->
                            itemName = next
                            if (selectedInvItem != null &&
                                next != selectedInvItem?.nameEn &&
                                next != selectedInvItem?.nameHi
                            ) {
                                selectedInvItem = null
                            }
                        },
                        label = { Text(S.t(lang, "Search Combined Inventory or Enter Produce Name", "संयुक्त इन्वेंटरी खोजें या मैनुअल उपज नाम लिखें")) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (itemName.isNotEmpty()) {
                                IconButton(onClick = {
                                    itemName = ""
                                    selectedInvItem = null
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = S.t(lang, "Clear", "साफ़ करें"))
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("farmer_sell_item_input")
                    )
                    if (itemName.isNotBlank() && selectedInvItem == null) {
                        CombinedInventoryLookupSuggestions(
                            lang = lang,
                            query = itemName,
                            inventory = inventory,
                            showBuyingRate = true,
                            testTagPrefix = "farmer_sell_suggest",
                            onSelectItem = { picked ->
                                selectedInvItem = picked
                                itemName = if (lang == AppLang.HI && picked.nameHi.isNotBlank()) picked.nameHi else picked.nameEn
                                unit = picked.unit
                                sellRate = (if (picked.buyingRate > 0.0) picked.buyingRate else picked.sellingPrice).toString()
                            }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = sellRate, onValueChange = { sellRate = it }, label = { Text(S.t(lang, "Selling Rate ₹", "बिक्री दर ₹")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text(S.t(lang, "Quantity", "मात्रा")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    }
                    MeasureUnitSearchableDropdown(
                        lang = lang,
                        selectedUnit = unit,
                        onUnitSelected = { unit = it },
                        testTagPrefix = "farmer_sell_unit_dropdown"
                    )
                    Button(
                        onClick = {
                            val r = sellRate.toDoubleOrNull() ?: 0.0
                            val q = qty.toDoubleOrNull() ?: 0.0
                            if (itemName.isNotBlank() && r > 0 && q > 0) {
                                val matched = selectedInvItem
                                onAddItem(
                                    if (matched != null) {
                                        CartLineItem(
                                            itemId = matched.itemId,
                                            itemName = matched.nameEn,
                                            itemNameHi = matched.nameHi,
                                            unitName = unit.name,
                                            quantity = q,
                                            rate = r,
                                            rateLocked = false,
                                            manualEntry = false
                                        )
                                    } else {
                                        CartLineItem(
                                            itemId = "",
                                            itemName = "$produceType: ${itemName.trim()}",
                                            itemNameHi = itemName.trim(),
                                            unitName = unit.name,
                                            quantity = q,
                                            rate = r,
                                            rateLocked = false,
                                            manualEntry = true
                                        )
                                    }
                                )
                                itemName = ""
                                selectedInvItem = null
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("farmer_sell_add_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "Add to Sell Cart", "बिक्री कार्ट में जोड़ें"))
                    }
                }
            }
        }

        if (sellCart.isNotEmpty()) {
            itemsIndexed(sellCart) { idx, line ->
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))) {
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
                                Text("${line.quantity} ${line.unit.code} × ${S.formatCurrency(line.rate)} = ${S.formatCurrency(line.lineTotal)}", fontFamily = AyamMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                            }
                            Row {
                                IconButton(onClick = {
                                    onUpdateItem(idx, line.copy(quantity = (line.quantity - 1.0).coerceAtLeast(1.0)))
                                }) { Icon(Icons.Default.Remove, contentDescription = "Decrease") }
                                IconButton(onClick = { onUpdateItem(idx, line.copy(quantity = line.quantity + 1.0)) }) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase")
                                }
                                IconButton(onClick = { onRemoveItem(idx) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                S.t(lang, "Measure Unit", "माप इकाई"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            MeasureUnitSelectorChip(
                                lang = lang,
                                selectedUnit = line.unit,
                                onUnitSelected = { newUnit ->
                                    val newRate = UnitConversionHelper.convertRate(line.rate, line.unit, newUnit)
                                    onUpdateItem(idx, line.copy(unitName = newUnit.name, rate = newRate))
                                },
                                testTagPrefix = "farmer_sell_unit_$idx"
                            )
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(S.t(lang, "Taken from Home (Pickup)", "घर से पिकअप करवाएँ"))
                            Switch(checked = takenFromHome, onCheckedChange = { takenFromHome = it })
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(PaymentMode.CASH, PaymentMode.ONLINE_UPI, PaymentMode.ATM_CARD).forEach { pm ->
                                FilterChip(selected = paymentMode == pm, onClick = { paymentMode = pm }, label = { Text(S.payment(lang, pm)) })
                            }
                        }
                        Button(
                            onClick = { onSubmitCart(takenFromHome, paymentMode, "") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("farmer_sell_submit_btn")
                        ) {
                            Text(S.t(lang, "Send Sell Invoice to Master Admin", "बिक्री बिल मास्टर एडमिन को भेजें"))
                        }
                    }
                }
            }
        }

        if (myListings.isNotEmpty()) {
            item {
                Text(S.t(lang, "My Produce Sell Listings", "मेरी उपज बिक्री लिस्टिंग"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(myListings, key = { it.listingId }) { listing ->
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(listing.listingId, fontFamily = AyamMonoFontFamily, fontWeight = FontWeight.Bold)
                            Text("${S.formatCurrency(listing.totalAmount)} • ${S.payment(lang, listing.paymentMode)}", style = MaterialTheme.typography.bodySmall)
                        }
                        StatusBadge(
                            S.produceStatus(lang, listing.status),
                            when (listing.status) {
                                ProduceStatus.BUY_COMPLETED -> BadgeTone.SUCCESS
                                ProduceStatus.DENIED -> BadgeTone.DANGER
                                ProduceStatus.PENDING -> BadgeTone.WARNING
                                ProduceStatus.APPROVED_ASSIGNED -> BadgeTone.INFO
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomerServiceBookingTab(
    lang: AppLang,
    currentUser: UserEntity,
    inventory: List<InventoryItemEntity>,
    myBookings: List<ServiceBookingEntity>,
    amcContracts: List<AmcContractEntity>,
    transactions: List<TransactionEntity>,
    onCreateBooking: (UserEntity, BookingCategory, VehicleSubType, String, String, TimeSlot, Boolean, List<CartLineItem>, String, Int) -> Unit,
    onCancelBooking: (ServiceBookingEntity) -> Unit,
    onSaveAmc: (AmcContractEntity, Boolean) -> Unit,
    onGenerateAmcFeeInvoice: (AmcContractEntity, PaymentMode) -> Unit,
    onPrintAmcTerms: (AmcContractEntity) -> Unit,
    onShareAmcPdf: (AmcContractEntity) -> Unit,
    onDeleteAmc: (String) -> Unit,
    onViewInvoice: (TransactionEntity) -> Unit
) {
    var serviceSectionMode by remember { mutableIntStateOf(0) }
    val myAmcCount = remember(amcContracts, currentUser.uniqueId, currentUser.mobile) {
        AmcContractHelper.filterForUserAccount(amcContracts, currentUser).size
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
    var includeInspectionPreview by remember { mutableStateOf(true) }

    val wordCount = work1.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size

    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            SegmentedButton(
                selected = serviceSectionMode == 0,
                onClick = { serviceSectionMode = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
                modifier = Modifier.testTag("cust_service_mode_booking")
            ) {
                Text(S.t(lang, "Service Booking", "सर्विस बुकिंग"), maxLines = 1)
            }
            SegmentedButton(
                selected = serviceSectionMode == 1,
                onClick = { serviceSectionMode = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 2),
                modifier = Modifier.testTag("cust_service_mode_amc")
            ) {
                Text(S.t(lang, "AMC ($myAmcCount)", "AMC अनुबंध ($myAmcCount)"), maxLines = 1)
            }
        }

        if (serviceSectionMode == 1) {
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
                        currentUser = currentUser,
                        users = listOf(currentUser),
                        contracts = amcContracts,
                        transactions = transactions,
                        isMasterAdmin = false,
                        allowCustomerSwitch = false,
                        onSaveAmc = onSaveAmc,
                        onApproveAmc = null,
                        onGenerateAmcFeeInvoice = onGenerateAmcFeeInvoice,
                        onViewInvoice = onViewInvoice,
                        onPrintAmcTerms = onPrintAmcTerms,
                        onShareAmcPdf = onShareAmcPdf,
                        onDeleteAmc = onDeleteAmc,
                        testTagPrefix = "cust_amc"
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                contentPadding = PaddingValues(16.dp, 6.dp, 16.dp, 84.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
        item {
            Text(
                S.t(lang, "Service, Tent, Vehicle & Cold Storage", "सर्विस, टेंट, वाहन व कोल्ड स्टोरेज बुकिंग"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val bookingCatOptions = remember(lang) {
                        BookingCategory.entries.map { cat ->
                            SearchableDropdownOption(
                                value = cat,
                                primaryLabel = S.bookingCat(lang, cat),
                                secondaryLabel = if (lang == AppLang.HI) cat.labelEn else cat.labelHi,
                                searchKeywords = "${cat.name} ${cat.labelEn} ${cat.labelHi}",
                                testTag = "cust_booking_cat_${cat.name}"
                            )
                        }
                    }
                    SearchableDropdownField(
                        lang = lang,
                        label = S.t(lang, "Service / Booking Type", "सर्विस / बुकिंग प्रकार"),
                        selectedLabel = S.bookingCat(lang, category),
                        options = bookingCatOptions,
                        selectedValue = category,
                        onSelect = { category = it },
                        leadingIcon = Icons.Default.Build,
                        searchPlaceholder = S.t(lang, "Search Service, Tent, Vehicle, Cold Storage...", "सर्विस, टेंट, वाहन, कोल्ड स्टोरेज खोजें..."),
                        testTagPrefix = "cust_booking_cat_dropdown"
                    )
                    if (category == BookingCategory.VEHICLE_BOOKING) {
                        val vehicleOptions = remember(lang) {
                            VehicleSubType.entries.filter { it != VehicleSubType.NONE }.map { v ->
                                SearchableDropdownOption(
                                    value = v,
                                    primaryLabel = S.vehicleSub(lang, v),
                                    secondaryLabel = if (lang == AppLang.HI) v.labelEn else v.labelHi,
                                    searchKeywords = "${v.name} ${v.labelEn} ${v.labelHi}",
                                    testTag = "cust_vehicle_${v.name}"
                                )
                            }
                        }
                        SearchableDropdownField(
                            lang = lang,
                            label = S.t(lang, "Select Vehicle / Tractor Type", "वाहन / ट्रैक्टर प्रकार चुनें"),
                            selectedLabel = S.vehicleSub(lang, vehicleSub),
                            options = vehicleOptions,
                            selectedValue = vehicleSub,
                            onSelect = { vehicleSub = it },
                            leadingIcon = Icons.Default.DirectionsCar,
                            searchPlaceholder = S.t(lang, "Search Vehicle / Tractor...", "वाहन / ट्रैक्टर खोजें..."),
                            testTagPrefix = "cust_vehicle_dropdown"
                        )
                    }
                    if (category == BookingCategory.COLD_STORAGE) {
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
                            testTagPrefix = "cust_cold_storage"
                        )
                    }
                    OutlinedTextField(
                        value = work1,
                        onValueChange = { work1 = it },
                        label = {
                            Text(
                                if (category == BookingCategory.COLD_STORAGE) {
                                    S.t(lang, "Storage Notes / Packaging Details (Optional)", "भंडारण नोट्स / पैकिंग विवरण (वैकल्पिक)")
                                } else {
                                    S.t(
                                        lang,
                                        "Work Details No-1 (30-word description) [$wordCount/30]",
                                        "कार्य विवरण क्र.-1 (30 शब्दों में समस्या) [$wordCount/30]"
                                    )
                                }
                            )
                        },
                        minLines = if (category == BookingCategory.COLD_STORAGE) 2 else 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (category != BookingCategory.COLD_STORAGE) {
                        CalendarDatePickerField(
                            lang = lang,
                            label = S.t(lang, "Preferred Date", "पसंदीदा तारीख"),
                            selectedDate = prefDate,
                            onDateSelected = { prefDate = it },
                            testTag = "cust_pref_date_picker"
                        )
                    }
                    val timeSlotOptions = remember(lang) {
                        TimeSlot.entries.map { ts ->
                            SearchableDropdownOption(
                                value = ts,
                                primaryLabel = S.timeSlot(lang, ts),
                                secondaryLabel = if (lang == AppLang.HI) ts.labelEn else ts.labelHi,
                                searchKeywords = "${ts.name} ${ts.labelEn} ${ts.labelHi}",
                                testTag = "cust_timeslot_${ts.name}"
                            )
                        }
                    }
                    SearchableDropdownField(
                        lang = lang,
                        label = S.t(lang, "Expected Time Slot", "अपेक्षित समय स्लॉट"),
                        selectedLabel = S.timeSlot(lang, timeSlot),
                        options = timeSlotOptions,
                        selectedValue = timeSlot,
                        onSelect = { timeSlot = it },
                        leadingIcon = Icons.Default.Schedule,
                        searchPlaceholder = S.t(lang, "Search Time Slot...", "समय स्लॉट खोजें..."),
                        testTagPrefix = "cust_timeslot_dropdown"
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (category == BookingCategory.COLD_STORAGE)
                                S.t(lang, "Home Crate Pickup Needed", "घर से माल पिकअप चाहिए")
                            else
                                S.t(lang, "Home Service Toggle", "होम सर्विस")
                        )
                        Switch(checked = isHomeService, onCheckedChange = { isHomeService = it })
                    }
                    if (category != BookingCategory.COLD_STORAGE) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(S.t(lang, "Include Inspection Fee Preview (₹150)", "निरीक्षण शुल्क प्रीव्यू जोड़ें (₹150)"))
                            Switch(checked = includeInspectionPreview, onCheckedChange = { includeInspectionPreview = it })
                        }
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
                                val srv = inventory.firstOrNull { it.category == com.example.data.model.ItemCategory.SERVICE_CHARGE }
                                val list = if (includeInspectionPreview && srv != null) {
                                    listOf(CartLineItem(srv.itemId, srv.nameEn, srv.nameHi, srv.unit.name, 1.0, srv.sellingPrice, srv.isFixedPrice))
                                } else emptyList()
                                Triple(work1, list, 0)
                            }
                            onCreateBooking(
                                currentUser,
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
                            .testTag("cust_submit_booking_btn")
                    ) {
                        Text(
                            if (category == BookingCategory.COLD_STORAGE)
                                S.t(lang, "Book Cold Storage Slot", "कोल्ड स्टोरेज स्लॉट बुक करें")
                            else
                                S.t(lang, "Book Service / Vehicle / Tent", "बुकिंग सबमिट करें")
                        )
                    }
                }
            }
        }

        if (myBookings.isNotEmpty()) {
            item {
                Text(S.t(lang, "My Bookings (${myBookings.size})", "मेरी बुकिंग (${myBookings.size})"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(myBookings, key = { it.bookingId }) { b ->
                val linkedInvoice = remember(transactions, b.invoiceNo) {
                    b.invoiceNo.takeIf { it.isNotBlank() }?.let { inv ->
                        transactions.firstOrNull { it.invoiceNo == inv }
                    }
                }
                val approvalLabel = when (b.status) {
                    BookingStatus.PENDING -> S.t(lang, "Awaiting Admin Approval", "एडमिन स्वीकृति लंबित")
                    BookingStatus.DENIED -> S.t(lang, "Denied by Admin", "एडमिन द्वारा अस्वीकृत")
                    BookingStatus.CANCELLED -> S.t(lang, "Cancelled", "रद्द किया गया")
                    BookingStatus.COMPLETED -> S.t(lang, "Approved & Completed", "स्वीकृत व पूर्ण")
                    BookingStatus.APPROVED_ASSIGNED, BookingStatus.IN_PROGRESS -> S.t(lang, "Approved by Admin", "एडमिन द्वारा स्वीकृत")
                }
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cust_booking_card_${b.bookingId}")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                SequentialDotBadge(b.rowNumber, b.status != BookingStatus.CANCELLED && b.status != BookingStatus.DENIED)
                                Column {
                                    Text(S.bookingCat(lang, b.category), fontWeight = FontWeight.Bold)
                                    Text("${b.bookingId} • ${b.preferredDate} • ${S.timeSlot(lang, b.timeSlot)}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            StatusBadge(
                                S.bookingStatus(lang, b.status),
                                when (b.status) {
                                    BookingStatus.COMPLETED -> BadgeTone.SUCCESS
                                    BookingStatus.CANCELLED, BookingStatus.DENIED -> BadgeTone.DANGER
                                    BookingStatus.PENDING -> BadgeTone.WARNING
                                    else -> BadgeTone.INFO
                                }
                            )
                        }
                        Text(b.workDetailsNo1, style = MaterialTheme.typography.bodySmall)

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cust_booking_status_col_${b.bookingId}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(S.t(lang, "Booking Status:", "बुकिंग स्थिति:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(S.bookingStatus(lang, b.status), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(S.t(lang, "Admin Approval:", "एडमिन स्वीकृति:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(approvalLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(S.t(lang, "Assigned Member:", "असाइन कर्मी:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = when {
                                            b.isOpenColdStoragePool -> S.t(lang, "Open Staff Pool (Cold Storage)", "सभी स्टाफ के लिए खुला")
                                            b.assignedMemberName.isNotBlank() -> "${b.assignedMemberName} (${b.assignedMemberId}) • ${b.assignedMemberMobile}"
                                            else -> S.t(lang, "Awaiting Assignment", "असाइन लंबित")
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (b.assignedMemberName.isNotBlank() || b.isOpenColdStoragePool) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (b.category == BookingCategory.COLD_STORAGE && (b.exitDate.isNotBlank() || b.storageDays > 0)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(S.t(lang, "Storage Duration:", "भंडारण अवधि:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "${b.preferredDate} → ${b.exitDate.ifBlank { "-" }} (${b.storageDays} ${S.t(lang, "days", "दिन")})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = AyamMonoFontFamily
                                        )
                                    }
                                }
                                if (b.workDetailsNo2.isNotBlank()) {
                                    Text(
                                        "${S.t(lang, "Work Summary", "कार्य विवरण")}: ${b.workDetailsNo2}",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                val chargeAmount = linkedInvoice?.totalAmount ?: b.estimatedAmount
                                if (chargeAmount > 0) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            if (linkedInvoice != null) S.t(lang, "Final Bill:", "अंतिम बिल:") else S.t(lang, "Est. Charge:", "अनुमानित शुल्क:"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            S.formatCurrency(chargeAmount),
                                            fontFamily = AyamMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                                if (b.invoiceNo.isNotBlank()) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(S.t(lang, "Invoice No:", "बिल क्रमांक:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(b.invoiceNo, style = MaterialTheme.typography.labelMedium, fontFamily = AyamMonoFontFamily, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (b.status == BookingStatus.PENDING) {
                                OutlinedButton(
                                    onClick = { onCancelBooking(b) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(S.t(lang, "Cancel / Unbook", "बुकिंग रद्द करें"))
                                }
                            }
                            if (linkedInvoice != null) {
                                FilledTonalButton(
                                    onClick = { onViewInvoice(linkedInvoice) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("cust_bkg_view_inv_${b.bookingId}")
                                ) {
                                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(S.t(lang, "View Invoice", "बिल देखें"))
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
}

@Composable
private fun CustomerHistoryTab(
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
