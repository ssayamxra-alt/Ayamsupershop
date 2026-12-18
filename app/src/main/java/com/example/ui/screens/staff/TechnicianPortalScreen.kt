package com.example.ui.screens.staff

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AmcContractEntity
import com.example.data.model.AppLang
import com.example.data.model.BookingCategory
import com.example.data.model.BookingStatus
import com.example.data.model.CartLineItem
import com.example.data.model.DeliveryStatus
import com.example.data.model.HomeDeliveryEntity
import com.example.data.model.InventoryItemEntity
import com.example.data.model.ItemCategory
import com.example.data.model.MeasureUnit
import com.example.data.model.PaymentMode
import com.example.data.model.ServiceBookingEntity
import com.example.data.model.TimeSlot
import com.example.data.model.TransactionEntity
import com.example.data.model.UnitConversionHelper
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VehicleSubType
import com.example.ui.components.AccountMyHistoryView
import com.example.ui.components.AssignedDeliveryCard
import com.example.ui.components.AssignedServiceJobCard
import com.example.ui.components.AyamTopAppBar
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.CategoryFilterSearchableDropdown
import com.example.ui.components.CombinedInventoryLookupSuggestions
import com.example.ui.components.CombinedInventorySearchHelper
import com.example.ui.components.DeleteOwnAccountSectionCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MeasureUnitSearchableDropdown
import com.example.ui.components.MeasureUnitSelectorChip
import com.example.ui.components.RedDotBadge
import com.example.ui.theme.AyamMonoFontFamily
import com.example.util.S

@Composable
fun TechnicianPortalScreen(
    lang: AppLang,
    currentUser: UserEntity,
    users: List<UserEntity>,
    inventory: List<InventoryItemEntity>,
    deliveries: List<HomeDeliveryEntity> = emptyList(),
    bookings: List<ServiceBookingEntity>,
    amcContracts: List<AmcContractEntity> = emptyList(),
    transactions: List<TransactionEntity>,
    snackbarHostState: SnackbarHostState,
    navigateToHistoryTrigger: Int = 0,
    onToggleLang: () -> Unit,
    onLogout: () -> Unit,
    onUpdateDelivery: (HomeDeliveryEntity, DeliveryStatus) -> Unit = { _, _ -> },
    onCompleteDeliveryPayment: (HomeDeliveryEntity, PaymentMode) -> Unit = { _, _ -> },
    onUpdateBooking: (ServiceBookingEntity) -> Unit,
    onCompleteJobPayment: (ServiceBookingEntity, List<CartLineItem>, String, PaymentMode) -> Unit,
    onPlaceShopOrder: (String, PaymentMode, Boolean, String) -> Unit,
    onAddShopCart: (InventoryItemEntity, MeasureUnit) -> Unit,
    onAddManualShopItem: (CartLineItem) -> Unit = {},
    onSubmitProduceSell: (List<CartLineItem>, String) -> Unit,
    onCreateBooking: (UserEntity, BookingCategory, VehicleSubType, String, String, TimeSlot, Boolean, List<CartLineItem>, String, Int) -> Unit,
    onSaveAmc: (AmcContractEntity, Boolean) -> Unit = { _, _ -> },
    onGenerateAmcFeeInvoice: (AmcContractEntity, PaymentMode) -> Unit = { _, _ -> },
    onPrintAmcTerms: (AmcContractEntity) -> Unit = {},
    onShareAmcPdf: (AmcContractEntity) -> Unit = {},
    onDeleteAmc: (String) -> Unit = {},
    onViewInvoice: (TransactionEntity) -> Unit,
    onDeleteOwnAccount: () -> Unit = {}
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
            it.assignedMemberId == currentUser.uniqueId &&
                it.status != BookingStatus.COMPLETED &&
                it.status != BookingStatus.CANCELLED &&
                it.status != BookingStatus.DENIED
        }
        delCount + bkgCount
    }

    val navItems = listOf(
        Triple(S.t(lang, "Assigned", "असाइन कार्य"), Icons.Default.Engineering, "tech_nav_jobs"),
        Triple(S.t(lang, "Shop/Sell", "शॉप/बिक्री"), Icons.Default.Storefront, "tech_nav_shop"),
        Triple(S.t(lang, "Booking", "बुकिंग"), Icons.Default.Build, "tech_nav_booking"),
        Triple(S.t(lang, "My History", "माय हिस्ट्री"), Icons.Default.History, "tech_nav_history")
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp
        Scaffold(
            topBar = {
                AyamTopAppBar(
                    title = S.t(lang, "Technician, Mechanic & Driver Portal", "टेक्नीशियन, मैकेनिक और ड्राइवर पोर्टल"),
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
                                    if (idx == 0 && assignedCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(
                                                    containerColor = Color(0xFFDC2626),
                                                    contentColor = Color.White,
                                                    modifier = Modifier.testTag("tech_assigned_red_dot")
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
                                    if (idx == 0 && assignedCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(
                                                    containerColor = Color(0xFFDC2626),
                                                    contentColor = Color.White,
                                                    modifier = Modifier.testTag("tech_assigned_red_dot")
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
                    0 -> TechJobsQueueTab(
                        lang = lang,
                        currentUser = currentUser,
                        inventory = inventory,
                        deliveries = deliveries,
                        bookings = bookings,
                        onUpdateDelivery = onUpdateDelivery,
                        onCompleteDeliveryPayment = onCompleteDeliveryPayment,
                        onUpdateBooking = onUpdateBooking,
                        onCompleteJobPayment = onCompleteJobPayment,
                        onDeleteOwnAccount = onDeleteOwnAccount
                    )
                    1 -> TechShopAndProduceTab(
                        lang = lang,
                        inventory = inventory,
                        onAddShopCart = onAddShopCart,
                        onAddManualShopItem = onAddManualShopItem,
                        onPlaceShopOrder = onPlaceShopOrder,
                        onSubmitProduceSell = onSubmitProduceSell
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
                    3 -> TechHistoryTab(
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

@Composable
private fun TechJobsQueueTab(
    lang: AppLang,
    currentUser: UserEntity,
    inventory: List<InventoryItemEntity>,
    deliveries: List<HomeDeliveryEntity>,
    bookings: List<ServiceBookingEntity>,
    onUpdateDelivery: (HomeDeliveryEntity, DeliveryStatus) -> Unit,
    onCompleteDeliveryPayment: (HomeDeliveryEntity, PaymentMode) -> Unit,
    onUpdateBooking: (ServiceBookingEntity) -> Unit,
    onCompleteJobPayment: (ServiceBookingEntity, List<CartLineItem>, String, PaymentMode) -> Unit,
    onDeleteOwnAccount: () -> Unit = {}
) {
    val myDeliveries = remember(deliveries, currentUser.uniqueId) {
        deliveries.filter {
            it.assignedStaffId == currentUser.uniqueId &&
                it.status != DeliveryStatus.DELIVERED &&
                it.status != DeliveryStatus.DENIED
        }
    }
    val activeJobs = remember(bookings, currentUser.uniqueId) {
        bookings.filter {
            it.assignedMemberId == currentUser.uniqueId &&
                it.status != BookingStatus.COMPLETED &&
                it.status != BookingStatus.CANCELLED &&
                it.status != BookingStatus.DENIED
        }
    }
    val assignedTotal = activeJobs.size + myDeliveries.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = S.t(lang, "Assigned Jobs & Deliveries", "असाइन कार्य व डिलीवरी कतार"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (assignedTotal > 0) {
                    RedDotBadge(
                        count = assignedTotal,
                        showCount = true,
                        modifier = Modifier.testTag("tech_jobs_header_red_dot")
                    )
                }
            }
        }

        if (myDeliveries.isNotEmpty()) {
            items(myDeliveries, key = { "DEL_${it.orderId}" }) { del ->
                AssignedDeliveryCard(
                    lang = lang,
                    delivery = del,
                    onUpdateDelivery = onUpdateDelivery,
                    onCompleteDeliveryPayment = onCompleteDeliveryPayment
                )
            }
        }

        if (activeJobs.isEmpty() && myDeliveries.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Engineering,
                    title = S.t(lang, "No Pending Jobs or Deliveries", "कोई लंबित कार्य या डिलीवरी नहीं"),
                    subtitle = S.t(lang, "Jobs & trips assigned to you by Master Admin will appear here.", "मास्टर एडमिन द्वारा असाइन कार्य यहाँ दिखेंगे।")
                )
            }
        } else {
            items(activeJobs, key = { it.bookingId }) { job ->
                AssignedServiceJobCard(
                    lang = lang,
                    booking = job,
                    inventory = inventory,
                    onUpdateBooking = onUpdateBooking,
                    onCompleteJobPayment = onCompleteJobPayment
                )
            }
        }

        if (currentUser.role in listOf(UserRole.TECHNICIAN, UserRole.MECHANIC, UserRole.DRIVER)) {
            item(key = "delete_own_account_footer") {
                DeleteOwnAccountSectionCard(
                    lang = lang,
                    currentUser = currentUser,
                    onConfirmDeleteAccount = onDeleteOwnAccount
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TechShopAndProduceTab(
    lang: AppLang,
    inventory: List<InventoryItemEntity>,
    onAddShopCart: (InventoryItemEntity, MeasureUnit) -> Unit,
    onAddManualShopItem: (CartLineItem) -> Unit,
    onPlaceShopOrder: (String, PaymentMode, Boolean, String) -> Unit,
    onSubmitProduceSell: (List<CartLineItem>, String) -> Unit
) {
    var produceName by remember { mutableStateOf("") }
    var selectedProduceInv by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var produceQty by remember { mutableStateOf("10") }
    var produceRate by remember { mutableStateOf("30") }
    var produceUnit by remember { mutableStateOf(MeasureUnit.KILOGRAMS) }

    var shopSearch by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ItemCategory?>(null) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var manualShopQty by remember { mutableStateOf("1") }
    var manualShopRate by remember { mutableStateOf("0") }
    var manualShopUnit by remember { mutableStateOf(MeasureUnit.KILOGRAMS) }
    val selectedShopUnitMap = remember { mutableStateMapOf<String, MeasureUnit>() }

    val filteredShop = remember(inventory, shopSearch, selectedCategory) {
        CombinedInventorySearchHelper.filter(inventory, shopSearch).filter { item ->
            selectedCategory == null || item.category == selectedCategory
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(S.t(lang, "List Produce for Sale", "उपज बिक्री के लिए दर्ज करें"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = produceName,
                        onValueChange = { next ->
                            produceName = next
                            if (selectedProduceInv != null &&
                                next != selectedProduceInv?.nameEn &&
                                next != selectedProduceInv?.nameHi
                            ) {
                                selectedProduceInv = null
                            }
                        },
                        label = { Text(S.t(lang, "Search Combined Inventory or Enter Produce Name", "संयुक्त इन्वेंटरी खोजें या मैनुअल उपज नाम लिखें")) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (produceName.isNotEmpty()) {
                                IconButton(onClick = {
                                    produceName = ""
                                    selectedProduceInv = null
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = S.t(lang, "Clear", "साफ़ करें"))
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tech_produce_input")
                    )
                    if (produceName.isNotBlank() && selectedProduceInv == null) {
                        CombinedInventoryLookupSuggestions(
                            lang = lang,
                            query = produceName,
                            inventory = inventory,
                            showBuyingRate = true,
                            testTagPrefix = "tech_produce_suggest",
                            onSelectItem = { picked ->
                                selectedProduceInv = picked
                                produceName = if (lang == AppLang.HI && picked.nameHi.isNotBlank()) picked.nameHi else picked.nameEn
                                produceUnit = picked.unit
                                produceRate = (if (picked.buyingRate > 0.0) picked.buyingRate else picked.sellingPrice).toString()
                            }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = produceQty, onValueChange = { produceQty = it }, label = { Text(S.t(lang, "Qty", "मात्रा")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = produceRate, onValueChange = { produceRate = it }, label = { Text(S.t(lang, "Rate ₹", "दर ₹")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    }
                    MeasureUnitSearchableDropdown(
                        lang = lang,
                        selectedUnit = produceUnit,
                        onUnitSelected = { produceUnit = it },
                        testTagPrefix = "tech_produce_unit_dropdown"
                    )
                    Button(
                        onClick = {
                            val q = produceQty.toDoubleOrNull() ?: 0.0
                            val r = produceRate.toDoubleOrNull() ?: 0.0
                            if (produceName.isNotBlank() && q > 0 && r > 0) {
                                val matched = selectedProduceInv
                                val line = if (matched != null) {
                                    CartLineItem(matched.itemId, matched.nameEn, matched.nameHi, produceUnit.name, q, r, false, false)
                                } else {
                                    CartLineItem("", produceName.trim(), produceName.trim(), produceUnit.name, q, r, false, true)
                                }
                                onSubmitProduceSell(listOf(line), "")
                                produceName = ""
                                selectedProduceInv = null
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("tech_produce_submit_btn")
                    ) { Text(S.t(lang, "Submit Produce Listing", "बिक्री लिस्टिंग भेजें")) }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    S.t(lang, "Shop Joint Common Inventory (${filteredShop.size})", "शॉप संयुक्त इन्वेंटरी (${filteredShop.size})"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = shopSearch,
                        onValueChange = { shopSearch = it },
                        label = { Text(S.t(lang, "Search Combined Inventory (Name, ID, Barcode)", "संयुक्त इन्वेंटरी खोजें (नाम, ID, बारकोड)")) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (shopSearch.isNotEmpty()) {
                                IconButton(onClick = { shopSearch = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = S.t(lang, "Clear", "साफ़ करें"))
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tech_shop_search")
                    )
                    FilledTonalButton(
                        onClick = { showBarcodeScanner = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 56.dp)
                            .testTag("tech_barcode_scan_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = S.t(lang, "Scan Barcode", "बारकोड स्कैन करें")
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "Scan", "स्कैन"))
                    }
                }
                CategoryFilterSearchableDropdown(
                    lang = lang,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it },
                    testTagPrefix = "tech_shop_category_dropdown"
                )
            }
        }

        if (shopSearch.isNotBlank() && filteredShop.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tech_manual_shop_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = S.t(
                                lang,
                                "\"${shopSearch.trim()}\" not in Combined Inventory — Manual Item Order",
                                "\"${shopSearch.trim()}\" संयुक्त इन्वेंटरी में नहीं मिला — मैनुअल ऑर्डर करें"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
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
                                testTagPrefix = "tech_manual_shop_unit"
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val clean = shopSearch.trim()
                                val q = (manualShopQty.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.1)
                                val r = (manualShopRate.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                                if (clean.isNotBlank()) {
                                    onAddManualShopItem(
                                        CartLineItem("", clean, clean, manualShopUnit.name, q, r, false, true)
                                    )
                                    onPlaceShopOrder("Shop Counter Pickup", PaymentMode.CASH, false, "")
                                    shopSearch = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("tech_manual_shop_order_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(S.t(lang, "Order Manual Item", "मैनुअल आइटम ऑर्डर करें"))
                        }
                    }
                }
            }
        }

        items(filteredShop, key = { it.itemId }) { item ->
            val chosenUnit = selectedShopUnitMap[item.itemId] ?: item.unit
            val displayRate = UnitConversionHelper.convertRate(item.sellingPrice, item.unit, chosenUnit)
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (lang == AppLang.HI) item.nameHi else item.nameEn, fontWeight = FontWeight.Bold)
                        Text("${S.formatCurrency(displayRate)}/${chosenUnit.code}", fontFamily = AyamMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MeasureUnitSelectorChip(
                            lang = lang,
                            selectedUnit = chosenUnit,
                            onUnitSelected = { selectedShopUnitMap[item.itemId] = it },
                            testTagPrefix = "tech_shop_unit_${item.itemId}"
                        )
                        Button(onClick = {
                            onAddShopCart(item, chosenUnit)
                            onPlaceShopOrder("Shop Counter Pickup", PaymentMode.CASH, false, "")
                        }) {
                            Text(S.t(lang, "Order", "ऑर्डर"))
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
            onBarcodeScanned = { scanned ->
                shopSearch = scanned
            }
        )
    }
}

@Composable
private fun TechHistoryTab(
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
