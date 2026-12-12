package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PreferencesManager
import com.example.data.model.AmcContractEntity
import com.example.data.model.AppLang
import com.example.data.model.BankAccountEntity
import com.example.data.model.BankVaultConfig
import com.example.data.model.BarcodePrintSpec
import com.example.data.model.BookingStatus
import com.example.data.model.CartLineItem
import com.example.data.model.DeliveryStatus
import com.example.data.model.FarmerSellListingEntity
import com.example.data.model.HardwareDeviceEntity
import com.example.data.model.HardwareInterface
import com.example.data.model.HardwareType
import com.example.data.model.HomeDeliveryEntity
import com.example.data.model.InventoryItemEntity
import com.example.data.model.InvoiceRetentionHelper
import com.example.data.model.PaymentMode
import com.example.data.model.PrintSettings
import com.example.data.model.ProduceStatus
import com.example.data.model.ServiceBookingEntity
import com.example.data.model.StoreSyncLinkState
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VaultLedgerEntryEntity
import com.example.ui.components.AyamTopAppBar
import com.example.ui.components.BadgeTone
import com.example.ui.components.DeleteInvoiceConfirmDialog
import com.example.ui.components.StatusBadge
import com.example.ui.components.StoreHeroBannerCard
import com.example.ui.theme.AyamMonoFontFamily
import com.example.util.S

@Composable
fun AdminPortalScreen(
    lang: AppLang,
    currentUser: UserEntity,
    gstNumber: String,
    users: List<UserEntity>,
    inventory: List<InventoryItemEntity>,
    transactions: List<TransactionEntity>,
    deliveries: List<HomeDeliveryEntity>,
    bookings: List<ServiceBookingEntity>,
    farmerListings: List<FarmerSellListingEntity>,
    amcContracts: List<AmcContractEntity>,
    hardwareDevices: List<HardwareDeviceEntity>,
    printSettings: PrintSettings,
    bankConfig: BankVaultConfig,
    bankAccounts: List<BankAccountEntity>,
    isVaultUnlocked: Boolean,
    vaultLedger: List<VaultLedgerEntryEntity>,
    storeSyncCode: String = PreferencesManager.DEFAULT_STORE_CODE,
    storeSyncLinkState: StoreSyncLinkState = StoreSyncLinkState(),
    pendingRemoteSyncCount: Int = 0,
    snackbarHostState: SnackbarHostState,
    onToggleLang: () -> Unit,
    onLogout: () -> Unit,
    onUpdateStoreSyncCode: (String, Boolean) -> Unit = { _, _ -> },
    onSyncRemoteCustomersNow: () -> Unit = {},
    onSaveGst: (String) -> Unit,
    onSaveInventoryItem: (InventoryItemEntity, Boolean) -> Unit,
    onDeleteInventoryItem: (String) -> Unit,
    onPrintItemBarcode: (InventoryItemEntity, Int) -> Unit,
    onPrintBarcodeBatch: (List<BarcodePrintSpec>) -> Unit = {},
    onUpdateDelivery: (HomeDeliveryEntity, DeliveryStatus, UserEntity?) -> Unit,
    onDeleteDelivery: (String) -> Unit = {},
    onAssignBooking: (ServiceBookingEntity, UserEntity) -> Unit,
    onAssignColdStoragePool: (ServiceBookingEntity) -> Unit = {},
    onUpdateBooking: (ServiceBookingEntity) -> Unit,
    onDeleteBooking: (String) -> Unit,
    onSaveUser: (String?, String, String, String, String, UserRole) -> Unit,
    onDeleteUser: (String) -> Unit,
    onViewInvoice: (TransactionEntity) -> Unit,
    onDeleteInvoice: (String) -> Unit = {},
    onApproveFarmerListing: (FarmerSellListingEntity) -> Unit,
    onDenyFarmerListing: (String) -> Unit,
    onRecordVendorPurchase: (UserEntity, List<CartLineItem>, PaymentMode, String, Boolean, Double, String) -> Unit,
    onSaveAmc: (AmcContractEntity, Boolean) -> Unit,
    onApproveAmc: (AmcContractEntity) -> Unit,
    onGenerateAmcFeeInvoice: (AmcContractEntity, PaymentMode) -> Unit = { _, _ -> },
    onPrintAmcTerms: (AmcContractEntity) -> Unit = {},
    onShareAmcPdf: (AmcContractEntity) -> Unit = {},
    onDeleteAmc: (String) -> Unit,
    onSaveHardware: (String?, String, HardwareType, HardwareInterface, String, String, String) -> Unit,
    onToggleHardware: (HardwareDeviceEntity) -> Unit,
    onDeleteHardware: (String) -> Unit,
    onSavePrintSettings: (PrintSettings) -> Unit,
    onSetupVaultPin: (String) -> Unit,
    onUnlockVaultPin: (String) -> Unit,
    onLockVault: () -> Unit,
    onSaveBankAccount: (BankAccountEntity) -> Unit,
    onSetPrimaryBankAccount: (String) -> Unit,
    onDeleteBankAccount: (String) -> Unit,
    onUpdateVaultEntry: (VaultLedgerEntryEntity) -> Unit,
    onDeleteVaultEntry: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val navItems = listOf(
        Triple(S.t(lang, "Home", "डैशबोर्ड"), Icons.Default.Dashboard, "admin_nav_home"),
        Triple(S.t(lang, "Inventory", "स्टॉक"), Icons.Default.Inventory2, "admin_nav_inventory"),
        Triple(S.t(lang, "Ops", "ऑर्डर/सेवा"), Icons.Default.LocalShipping, "admin_nav_ops"),
        Triple(S.t(lang, "Ledgers", "खाता/टीम"), Icons.Default.Group, "admin_nav_ledgers"),
        Triple(S.t(lang, "Suite", "बिज़नेस"), Icons.Default.BusinessCenter, "admin_nav_suite")
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp

        Scaffold(
            topBar = {
                AyamTopAppBar(
                    title = S.t(lang, "Master Admin ERP", "मास्टर एडमिन ERP"),
                    subtitle = S.t(lang, "Ayam Super Shop • Mahuli Chauk", "अयम सुपर शॉप • महुली चौक"),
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
                    0 -> AdminDashboardHome(
                        lang = lang,
                        gstNumber = gstNumber,
                        users = users,
                        inventory = inventory,
                        transactions = transactions,
                        deliveries = deliveries,
                        bookings = bookings,
                        farmerListings = farmerListings,
                        onSaveGst = onSaveGst,
                        onViewInvoice = onViewInvoice,
                        onDeleteInvoice = onDeleteInvoice,
                        onNavigateTab = { selectedTab = it }
                    )
                    1 -> AdminInventoryScreen(
                        lang = lang,
                        inventory = inventory,
                        users = users,
                        printSettings = printSettings,
                        onPrintItemBarcode = onPrintItemBarcode,
                        onPrintBarcodeBatch = onPrintBarcodeBatch,
                        onSaveItem = onSaveInventoryItem,
                        onDeleteItem = onDeleteInventoryItem
                    )
                    2 -> AdminOperationsScreen(
                        lang = lang,
                        deliveries = deliveries,
                        bookings = bookings,
                        users = users,
                        transactions = transactions,
                        onUpdateDelivery = onUpdateDelivery,
                        onDeleteDelivery = onDeleteDelivery,
                        onAssignBooking = onAssignBooking,
                        onAssignColdStoragePool = onAssignColdStoragePool,
                        onUpdateBooking = onUpdateBooking,
                        onDeleteBooking = onDeleteBooking,
                        onViewInvoice = onViewInvoice,
                        onDeleteInvoice = onDeleteInvoice
                    )
                    3 -> AdminPeopleLedgersScreen(
                        lang = lang,
                        users = users,
                        inventory = inventory,
                        transactions = transactions,
                        bookings = bookings,
                        farmerListings = farmerListings,
                        storeSyncCode = storeSyncCode,
                        storeSyncLinkState = storeSyncLinkState,
                        pendingRemoteSyncCount = pendingRemoteSyncCount,
                        onUpdateStoreSyncCode = onUpdateStoreSyncCode,
                        onSyncRemoteCustomersNow = onSyncRemoteCustomersNow,
                        onSaveUser = onSaveUser,
                        onDeleteUser = onDeleteUser,
                        onViewInvoice = onViewInvoice,
                        onDeleteInvoice = onDeleteInvoice,
                        onApproveFarmerListing = onApproveFarmerListing,
                        onDenyFarmerListing = onDenyFarmerListing,
                        onRecordVendorPurchase = onRecordVendorPurchase
                    )
                    4 -> AdminBusinessSuiteScreen(
                        lang = lang,
                        currentUser = currentUser,
                        amcContracts = amcContracts,
                        users = users,
                        transactions = transactions,
                        hardwareDevices = hardwareDevices,
                        printSettings = printSettings,
                        bankConfig = bankConfig,
                        bankAccounts = bankAccounts,
                        isVaultUnlocked = isVaultUnlocked,
                        vaultLedger = vaultLedger,
                        onSaveAmc = onSaveAmc,
                        onApproveAmc = onApproveAmc,
                        onGenerateAmcFeeInvoice = onGenerateAmcFeeInvoice,
                        onPrintAmcTerms = onPrintAmcTerms,
                        onShareAmcPdf = onShareAmcPdf,
                        onDeleteAmc = onDeleteAmc,
                        onSaveHardware = onSaveHardware,
                        onToggleHardware = onToggleHardware,
                        onDeleteHardware = onDeleteHardware,
                        onSavePrintSettings = onSavePrintSettings,
                        onSetupVaultPin = onSetupVaultPin,
                        onUnlockVaultPin = onUnlockVaultPin,
                        onLockVault = onLockVault,
                        onSaveBankAccount = onSaveBankAccount,
                        onSetPrimaryBankAccount = onSetPrimaryBankAccount,
                        onDeleteBankAccount = onDeleteBankAccount,
                        onViewInvoice = onViewInvoice,
                        onDeleteInvoice = onDeleteInvoice,
                        onUpdateVaultEntry = onUpdateVaultEntry,
                        onDeleteVaultEntry = onDeleteVaultEntry
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminDashboardHome(
    lang: AppLang,
    gstNumber: String,
    users: List<UserEntity>,
    inventory: List<InventoryItemEntity>,
    transactions: List<TransactionEntity>,
    deliveries: List<HomeDeliveryEntity>,
    bookings: List<ServiceBookingEntity>,
    farmerListings: List<FarmerSellListingEntity>,
    onSaveGst: (String) -> Unit,
    onViewInvoice: (TransactionEntity) -> Unit,
    onDeleteInvoice: (String) -> Unit,
    onNavigateTab: (Int) -> Unit
) {
    var globalQuery by remember { mutableStateOf("") }
    var gstInput by remember(gstNumber) { mutableStateOf(gstNumber) }
    var historyFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Selling/Credit, 2 = Buying/Debit
    var historyQuery by remember { mutableStateOf("") }
    var pendingDeleteInvoice by remember { mutableStateOf<TransactionEntity?>(null) }

    val activeTransactions = remember(transactions) { InvoiceRetentionHelper.filterActive(transactions) }
    val totalSales = activeTransactions.filter {
        it.type in listOf(TransactionType.CUSTOMER_SELL, TransactionType.DELIVERY_ORDER, TransactionType.SERVICE_BILL)
    }.sumOf { it.totalAmount }
    val totalProcurement = activeTransactions.filter {
        it.type in listOf(TransactionType.FARMER_BUY, TransactionType.VENDOR_BUY)
    }.sumOf { it.totalAmount }
    val lowStockCount = inventory.count { it.stockQty <= it.lowStockThreshold && it.lowStockThreshold > 0 }
    val pendingDeliveries = deliveries.count { it.status == DeliveryStatus.PENDING }
    val activeBookings = bookings.count {
        it.status in listOf(BookingStatus.PENDING, BookingStatus.APPROVED_ASSIGNED, BookingStatus.IN_PROGRESS)
    }
    val pendingListings = farmerListings.count { it.status == ProduceStatus.PENDING }

    val matchingUsers = remember(globalQuery, users) {
        val q = globalQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else users.filter {
            it.uniqueId.lowercase().contains(q) ||
                it.mobile.contains(q) ||
                it.name.lowercase().contains(q)
        }
    }
    val matchingItems = remember(globalQuery, inventory) {
        val q = globalQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else inventory.filter {
            it.itemId.lowercase().contains(q) ||
                it.barcode.lowercase().contains(q) ||
                it.nameEn.lowercase().contains(q) ||
                it.nameHi.lowercase().contains(q)
        }
    }
    val adminHistoryList = remember(activeTransactions, historyFilter, historyQuery) {
        val hq = historyQuery.trim().lowercase()
        activeTransactions.filter { tx ->
            val tabOk = when (historyFilter) {
                1 -> tx.type in listOf(TransactionType.CUSTOMER_SELL, TransactionType.DELIVERY_ORDER, TransactionType.SERVICE_BILL)
                2 -> tx.type in listOf(TransactionType.FARMER_BUY, TransactionType.VENDOR_BUY)
                else -> true
            }
            if (!tabOk) return@filter false
            if (hq.isEmpty()) return@filter true
            tx.invoiceNo.lowercase().contains(hq) ||
                tx.partyName.lowercase().contains(hq) ||
                tx.partyMobile.lowercase().contains(hq) ||
                tx.handledByName.lowercase().contains(hq) ||
                tx.items.any { it.itemName.lowercase().contains(hq) || it.itemNameHi.lowercase().contains(hq) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StoreHeroBannerCard(lang = lang, gstNumber = gstNumber)
        }

        // Global Search Bar across People + Inventory
        item {
            OutlinedTextField(
                value = globalQuery,
                onValueChange = { globalQuery = it },
                label = {
                    Text(
                        S.t(
                            lang,
                            "Global Search: ID, Mobile, Item ID, Barcode, Name",
                            "ग्लोबल खोज: ID, मोबाइल, आइटम ID, बारकोड या नाम"
                        )
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_global_search")
            )
        }

        if (globalQuery.isNotBlank()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = S.t(
                                lang,
                                "Search Results (${matchingUsers.size} People, ${matchingItems.size} Items)",
                                "खोज परिणाम (${matchingUsers.size} व्यक्ति, ${matchingItems.size} आइटम)"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        matchingUsers.take(5).forEach { u ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${u.name} (${u.uniqueId}) • ${u.mobile}", style = MaterialTheme.typography.bodySmall)
                                StatusBadge(S.role(lang, u.role), BadgeTone.INFO)
                            }
                        }
                        if (matchingUsers.isNotEmpty() && matchingItems.isNotEmpty()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        }
                        matchingItems.take(5).forEach { it ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${if (lang == AppLang.HI) it.nameHi else it.nameEn} (${it.itemId})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "${S.formatCurrency(it.sellingPrice)} • ${"%.1f".format(it.stockQty)} ${it.unit.code}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = AyamMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (matchingUsers.isEmpty() && matchingItems.isEmpty()) {
                            Text(
                                S.t(lang, "No matching people or items found.", "कोई मेल खाने वाला व्यक्ति या आइटम नहीं मिला।"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // KPI Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiTile(
                    title = S.t(lang, "Total Sales", "कुल बिक्री"),
                    value = S.formatCurrency(totalSales),
                    icon = Icons.Default.AccountBalanceWallet,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(4) }
                )
                KpiTile(
                    title = S.t(lang, "Procurement", "कुल खरीदी"),
                    value = S.formatCurrency(totalProcurement),
                    icon = Icons.Default.Inventory2,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(3) }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiTile(
                    title = S.t(lang, "Active Bookings", "सक्रिय बुकिंग"),
                    value = "$activeBookings",
                    icon = Icons.Default.Build,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(2) }
                )
                KpiTile(
                    title = S.t(lang, "Deliveries / Alerts", "डिलीवरी / अलर्ट"),
                    value = "$pendingDeliveries / $lowStockCount",
                    icon = Icons.Default.LocalShipping,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(1) }
                )
            }
        }

        if (pendingListings > 0) {
            item {
                Surface(
                    onClick = { onNavigateTab(3) },
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = S.t(
                            lang,
                            "$pendingListings Farmer Produce Sell listing(s) awaiting Admin approval →",
                            "$pendingListings किसान उपज बिक्री लिस्टिंग एडमिन स्वीकृति की प्रतीक्षा में →"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Admin-Editable GST Registration Number
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = S.t(lang, "Store GST Registration Number", "स्टोर GST पंजीकरण संख्या"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = gstInput,
                            onValueChange = { gstInput = it },
                            label = { Text("GSTIN") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_gst_input")
                        )
                        Button(
                            onClick = { onSaveGst(gstInput) },
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("admin_save_gst_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(S.t(lang, "Save", "सेव"))
                        }
                    }
                }
            }
        }

        // Admin Invoice History (Live list of all shop, delivery, service, farmer & vendor bills)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = S.t(lang, "Admin Invoice History (${activeTransactions.size})", "एडमिन बिल इतिहास (${activeTransactions.size})"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(onClick = { onNavigateTab(4) }) {
                        Text(S.t(lang, "Open Vault →", "वॉल्ट खोलें →"))
                    }
                }
                Text(
                    text = S.t(lang, "Invoices auto-delete 2 months after generation.", "बिल बनने के 2 महीने बाद इतिहास स्वतः साफ हो जाता है।"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = historyFilter == 0,
                        onClick = { historyFilter = 0 },
                        label = { Text(S.t(lang, "All (${activeTransactions.size})", "सभी (${activeTransactions.size})")) },
                        modifier = Modifier.testTag("admin_history_filter_all")
                    )
                    val sellCount = activeTransactions.count {
                        it.type in listOf(TransactionType.CUSTOMER_SELL, TransactionType.DELIVERY_ORDER, TransactionType.SERVICE_BILL)
                    }
                    val buyCount = activeTransactions.count {
                        it.type in listOf(TransactionType.FARMER_BUY, TransactionType.VENDOR_BUY)
                    }
                    FilterChip(
                        selected = historyFilter == 1,
                        onClick = { historyFilter = 1 },
                        label = { Text(S.t(lang, "Selling ($sellCount)", "बिक्री ($sellCount)")) },
                        modifier = Modifier.testTag("admin_history_filter_sell")
                    )
                    FilterChip(
                        selected = historyFilter == 2,
                        onClick = { historyFilter = 2 },
                        label = { Text(S.t(lang, "Buying ($buyCount)", "खरीदी ($buyCount)")) },
                        modifier = Modifier.testTag("admin_history_filter_buy")
                    )
                }
                OutlinedTextField(
                    value = historyQuery,
                    onValueChange = { historyQuery = it },
                    label = {
                        Text(
                            S.t(
                                lang,
                                "Search Invoices (Bill No, Party, Mobile, Item)",
                                "बिल खोजें (बिल नं., नाम, मोबाइल, आइटम)"
                            )
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (historyQuery.isNotEmpty()) {
                            IconButton(onClick = { historyQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = S.t(lang, "Clear", "साफ़ करें"))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_history_search")
                )
            }
        }

        if (adminHistoryList.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            S.t(lang, "No billed invoices yet. POS, Delivery & Service bills will list here immediately.", "अभी कोई बिल नहीं है। POS, डिलीवरी व सर्विस बिल यहाँ तुरंत दिखेंगे।"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(adminHistoryList, key = { "ADM_HIST_${it.invoiceNo}" }) { tx ->
                val isSell = tx.type in listOf(TransactionType.CUSTOMER_SELL, TransactionType.DELIVERY_ORDER, TransactionType.SERVICE_BILL)
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_history_row_${tx.invoiceNo}")
                ) {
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
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "${tx.invoiceNo} • ${tx.partyName}",
                                    fontFamily = AyamMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${S.txType(lang, tx.type)} • ${S.payment(lang, tx.paymentMode)} • ${S.t(lang, "By", "द्वारा")}: ${tx.handledByName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(
                                        text = if (isSell) S.t(lang, "Selling", "बिक्री") else S.t(lang, "Buying", "खरीदी"),
                                        tone = if (isSell) BadgeTone.SUCCESS else BadgeTone.WARNING
                                    )
                                    StatusBadge(
                                        text = if (tx.isGstInvoice) "GST ${tx.gstRatePercent}%" else S.t(lang, "Non-GST", "बिना GST"),
                                        tone = if (tx.isGstInvoice) BadgeTone.INFO else BadgeTone.NEUTRAL
                                    )
                                }
                            }
                            Text(
                                text = S.formatCurrency(tx.totalAmount),
                                fontFamily = AyamMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { pendingDeleteInvoice = tx },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_history_delete_${tx.invoiceNo}")
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = S.t(lang, "Delete Invoice", "बिल हटाएँ"),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    S.t(lang, "Delete", "हटाएँ"),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            OutlinedButton(
                                onClick = { onViewInvoice(tx) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_history_view_${tx.invoiceNo}")
                            ) {
                                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(S.t(lang, "View", "देखें"))
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDeleteInvoice?.let { tx ->
        DeleteInvoiceConfirmDialog(
            lang = lang,
            tx = tx,
            onDismiss = { pendingDeleteInvoice = null },
            onConfirmDelete = {
                pendingDeleteInvoice = null
                onDeleteInvoice(tx.invoiceNo)
            }
        )
    }
}

@Composable
private fun KpiTile(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = AyamMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
