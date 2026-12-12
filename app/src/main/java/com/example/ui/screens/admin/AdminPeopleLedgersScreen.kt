package com.example.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.PreferencesManager
import com.example.data.model.AppLang
import com.example.data.model.BookingStatus
import com.example.data.model.CartLineItem
import com.example.data.model.FarmerSellListingEntity
import com.example.data.model.InventoryItemEntity
import com.example.data.model.MeasureUnit
import com.example.data.model.PaymentMode
import com.example.data.model.ProduceStatus
import com.example.data.model.RankMetric
import com.example.data.model.RankPeriod
import com.example.data.model.ServiceBookingEntity
import com.example.data.model.StoreSyncLinkState
import com.example.data.model.StoreSyncLinkStatus
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.components.BadgeTone
import com.example.ui.components.CombinedInventoryLookupSuggestions
import com.example.ui.components.DeleteInvoiceConfirmDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MeasureUnitSelectorChip
import com.example.ui.components.SearchableDropdownField
import com.example.ui.components.SearchableDropdownOption
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AyamMonoFontFamily
import com.example.util.PdfPrintShareHelper
import com.example.util.S
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPeopleLedgersScreen(
    lang: AppLang,
    users: List<UserEntity>,
    inventory: List<InventoryItemEntity> = emptyList(),
    transactions: List<TransactionEntity>,
    bookings: List<ServiceBookingEntity>,
    farmerListings: List<FarmerSellListingEntity>,
    storeSyncCode: String = PreferencesManager.DEFAULT_STORE_CODE,
    storeSyncLinkState: StoreSyncLinkState = StoreSyncLinkState(),
    pendingRemoteSyncCount: Int = 0,
    onUpdateStoreSyncCode: (String, Boolean) -> Unit = { _, _ -> },
    onSyncRemoteCustomersNow: () -> Unit = {},
    onSaveUser: (String?, String, String, String, String, UserRole) -> Unit,
    onDeleteUser: (String) -> Unit,
    onViewInvoice: (TransactionEntity) -> Unit,
    onDeleteInvoice: (String) -> Unit = {},
    onApproveFarmerListing: (FarmerSellListingEntity) -> Unit,
    onDenyFarmerListing: (String) -> Unit,
    onRecordVendorPurchase: (UserEntity, List<CartLineItem>, PaymentMode, String, Boolean, Double, String) -> Unit
) {
    var selectedSection by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    val effectiveSyncCode = storeSyncLinkState.activeCode.ifBlank { storeSyncCode }
    var syncCodeInput by remember(effectiveSyncCode) { mutableStateOf(effectiveSyncCode) }
    var userEditorRoleDefault by remember { mutableStateOf<UserRole?>(null) }
    var editingUser by remember { mutableStateOf<UserEntity?>(null) }
    var vendorPurchaseTarget by remember { mutableStateOf<UserEntity?>(null) }
    var pendingDeleteInvoice by remember { mutableStateOf<TransactionEntity?>(null) }

    // Staff ranking controls
    var rankPeriod by remember { mutableStateOf(RankPeriod.MONTH) }
    var rankMetric by remember { mutableStateOf(RankMetric.HIGHEST_AMOUNT) }

    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            SegmentedButton(
                selected = selectedSection == 0,
                onClick = { selectedSection = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 3)
            ) {
                Text(S.t(lang, "Cust/Farm", "ग्राहक/किसान"), maxLines = 1)
            }
            SegmentedButton(
                selected = selectedSection == 1,
                onClick = { selectedSection = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 3)
            ) {
                Text(S.t(lang, "Vendors", "विक्रेता"), maxLines = 1)
            }
            SegmentedButton(
                selected = selectedSection == 2,
                onClick = { selectedSection = 2 },
                shape = SegmentedButtonDefaults.itemShape(2, 3)
            ) {
                Text(S.t(lang, "Staff/Team", "स्टाफ/टीम"), maxLines = 1)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text(S.t(lang, "Search Name, ID, or Mobile", "नाम, ID या मोबाइल से खोजें")) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    editingUser = null
                    userEditorRoleDefault = when (selectedSection) {
                        0 -> UserRole.CUSTOMER
                        1 -> UserRole.VENDOR
                        else -> UserRole.STAFF
                    }
                },
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = S.t(lang, "Add", "जोड़ें"))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (selectedSection == 0) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("admin_remote_sync_card")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = S.t(
                                lang,
                                "Multi-Phone Customer Sync ($effectiveSyncCode)",
                                "अन्य Android फोन ग्राहक सिंक ($effectiveSyncCode)"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        val (badgeText, badgeTone) = when (storeSyncLinkState.status) {
                            StoreSyncLinkStatus.CONFLICT -> S.t(lang, "Code Conflict", "कोड टकराव") to BadgeTone.WARNING
                            StoreSyncLinkStatus.ERROR -> S.t(lang, "Sync Error", "सिंक त्रुटि") to BadgeTone.DANGER
                            StoreSyncLinkStatus.LINKING -> S.t(lang, "Linking...", "लिंक हो रहा है...") to BadgeTone.NEUTRAL
                            StoreSyncLinkStatus.LINKED -> if (pendingRemoteSyncCount > 0) {
                                S.t(lang, "$pendingRemoteSyncCount New Pending", "$pendingRemoteSyncCount नए लंबित") to BadgeTone.WARNING
                            } else {
                                S.t(lang, "Linked: $effectiveSyncCode", "लिंक: $effectiveSyncCode") to BadgeTone.SUCCESS
                            }
                        }
                        StatusBadge(
                            text = badgeText,
                            tone = badgeTone
                        )
                    }
                    if (storeSyncLinkState.message.isNotBlank()) {
                        Text(
                            text = storeSyncLinkState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("admin_sync_error_text")
                        )
                    } else {
                        Text(
                            text = S.t(
                                lang,
                                "Share '$effectiveSyncCode' on new customer Android phones in Create Profile -> Shop Sync Code.",
                                "नए ग्राहक के Android फोन में Create Profile -> शॉप सिंक कोड में '$effectiveSyncCode' डालें।"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
                                .testTag("admin_sync_code_input")
                        )
                        OutlinedButton(
                            onClick = { onUpdateStoreSyncCode(syncCodeInput, true) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_save_sync_code_btn")
                        ) {
                            Text(S.t(lang, "Link", "लिंक"))
                        }
                        FilledTonalButton(
                            onClick = onSyncRemoteCustomersNow,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_sync_remote_customers_btn")
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(S.t(lang, "Sync", "सिंक"))
                        }
                    }
                }
            }
        }

        when (selectedSection) {
            0 -> CustomersAndFarmersLedgerTab(
                lang = lang,
                users = users,
                transactions = transactions,
                farmerListings = farmerListings,
                searchQuery = searchQuery,
                onDeleteUser = onDeleteUser,
                onViewInvoice = onViewInvoice,
                onDeleteInvoice = { pendingDeleteInvoice = it },
                onApproveListing = onApproveFarmerListing,
                onDenyListing = onDenyFarmerListing
            )
            1 -> VendorsLedgerTab(
                lang = lang,
                users = users,
                transactions = transactions,
                searchQuery = searchQuery,
                onEditVendor = {
                    editingUser = it
                    userEditorRoleDefault = UserRole.VENDOR
                },
                onDeleteVendor = onDeleteUser,
                onRecordPurchase = { vendorPurchaseTarget = it },
                onViewInvoice = onViewInvoice,
                onDeleteInvoice = { pendingDeleteInvoice = it }
            )
            2 -> StaffDirectoryTab(
                lang = lang,
                users = users,
                transactions = transactions,
                bookings = bookings,
                searchQuery = searchQuery,
                rankPeriod = rankPeriod,
                rankMetric = rankMetric,
                onPeriodChange = { rankPeriod = it },
                onMetricChange = { rankMetric = it },
                onEditStaff = {
                    editingUser = it
                    userEditorRoleDefault = it.role
                },
                onDeleteStaff = onDeleteUser,
                onViewInvoice = onViewInvoice,
                onDeleteInvoice = { pendingDeleteInvoice = it }
            )
        }
    }

    if (userEditorRoleDefault != null) {
        UserEditorDialog(
            lang = lang,
            initial = editingUser,
            defaultRole = userEditorRoleDefault!!,
            allowedRoles = when (selectedSection) {
                0 -> listOf(UserRole.CUSTOMER, UserRole.FARMER)
                1 -> listOf(UserRole.VENDOR)
                else -> listOf(UserRole.STAFF, UserRole.TECHNICIAN, UserRole.MECHANIC, UserRole.DRIVER)
            },
            onDismiss = {
                userEditorRoleDefault = null
                editingUser = null
            },
            onSave = { name, mob, addr, email, role ->
                onSaveUser(editingUser?.uniqueId, name, mob, addr, email, role)
                userEditorRoleDefault = null
                editingUser = null
            }
        )
    }

    vendorPurchaseTarget?.let { vendor ->
        VendorPurchaseDialog(
            lang = lang,
            vendor = vendor,
            inventory = inventory,
            onDismiss = { vendorPurchaseTarget = null },
            onSubmit = { items, mode, notes, gstEnabled, gstRate, partyGstin ->
                onRecordVendorPurchase(vendor, items, mode, notes, gstEnabled, gstRate, partyGstin)
                vendorPurchaseTarget = null
            }
        )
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
private fun CustomersAndFarmersLedgerTab(
    lang: AppLang,
    users: List<UserEntity>,
    transactions: List<TransactionEntity>,
    farmerListings: List<FarmerSellListingEntity>,
    searchQuery: String,
    onDeleteUser: (String) -> Unit,
    onViewInvoice: (TransactionEntity) -> Unit,
    onDeleteInvoice: (TransactionEntity) -> Unit,
    onApproveListing: (FarmerSellListingEntity) -> Unit,
    onDenyListing: (String) -> Unit
) {
    var roleFilter by remember { mutableStateOf<UserRole?>(null) }
    val filteredUsers = remember(users, searchQuery, roleFilter) {
        val q = searchQuery.trim().lowercase()
        users.filter { u ->
            u.role in listOf(UserRole.CUSTOMER, UserRole.FARMER) &&
                (roleFilter == null || u.role == roleFilter) &&
                (q.isEmpty() || u.name.lowercase().contains(q) || u.uniqueId.lowercase().contains(q) || u.mobile.contains(q))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (farmerListings.isNotEmpty()) {
            item {
                Text(
                    text = S.t(lang, "Farmer Produce Sell Listings (${farmerListings.size})", "किसान उपज बिक्री लिस्टिंग (${farmerListings.size})"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            items(farmerListings, key = { it.listingId }) { listing ->
                val items = listing.items
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${listing.listingId} • ${listing.farmerName} (${listing.farmerId})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            StatusBadge(
                                S.produceStatus(lang, listing.status),
                                if (listing.status == ProduceStatus.BUY_COMPLETED) BadgeTone.SUCCESS else BadgeTone.WARNING
                            )
                        }
                        items.forEach { l ->
                            Text(
                                text = "• ${l.itemName} (${l.quantity} ${l.unit.code}) @ ${S.formatCurrency(l.rate)} = ${S.formatCurrency(l.lineTotal)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = AyamMonoFontFamily
                            )
                        }
                        Text(
                            text = "${S.t(lang, "Total", "कुल")}: ${S.formatCurrency(listing.totalAmount)} • ${if (listing.takenFromHome) S.t(lang, "Pickup from Home", "घर से पिकअप") else S.t(lang, "Drop at Shop", "दुकान पर")}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (listing.status != ProduceStatus.BUY_COMPLETED) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onApproveListing(listing) }) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(S.t(lang, "Approve & Buy", "स्वीकृत व खरीदें"))
                                }
                                OutlinedButton(onClick = { onDenyListing(listing.listingId) }) {
                                    Text(S.t(lang, "Deny & Delete", "अस्वीकृत व हटाएँ"))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = roleFilter == null,
                    onClick = { roleFilter = null },
                    label = { Text(S.t(lang, "All", "सभी")) }
                )
                FilterChip(
                    selected = roleFilter == UserRole.CUSTOMER,
                    onClick = { roleFilter = UserRole.CUSTOMER },
                    label = { Text(S.role(lang, UserRole.CUSTOMER)) }
                )
                FilterChip(
                    selected = roleFilter == UserRole.FARMER,
                    onClick = { roleFilter = UserRole.FARMER },
                    label = { Text(S.role(lang, UserRole.FARMER)) }
                )
            }
        }

        if (filteredUsers.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Group,
                    title = S.t(lang, "No Customers or Farmers", "कोई ग्राहक या किसान नहीं"),
                    subtitle = S.t(lang, "Tap + above to register a Customer or Farmer.", "ग्राहक या किसान जोड़ने के लिए + दबाएँ।")
                )
            }
        } else {
            items(filteredUsers, key = { it.uniqueId }) { user ->
                val userTxs = transactions.filter { it.partyId == user.uniqueId }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${user.name} (${user.uniqueId})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${S.role(lang, user.role)} • ${user.mobile} • ${user.address}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteUser(user.uniqueId) }) {
                                Icon(Icons.Default.Delete, contentDescription = S.t(lang, "Delete", "हटाएँ"), tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        if (userTxs.isNotEmpty()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                            userTxs.forEach { tx ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${tx.invoiceNo} • ${S.formatCurrency(tx.totalAmount)} • ${if (tx.isGstInvoice) "GST ${tx.gstRatePercent}%" else "Non-GST"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = AyamMonoFontFamily,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(
                                            onClick = { onViewInvoice(tx) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(S.t(lang, "View", "देखें"))
                                        }
                                        IconButton(
                                            onClick = { onDeleteInvoice(tx) },
                                            modifier = Modifier.testTag("ledger_cust_delete_inv_${tx.invoiceNo}")
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = S.t(lang, "Delete Invoice", "बिल हटाएँ"),
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VendorsLedgerTab(
    lang: AppLang,
    users: List<UserEntity>,
    transactions: List<TransactionEntity>,
    searchQuery: String,
    onEditVendor: (UserEntity) -> Unit,
    onDeleteVendor: (String) -> Unit,
    onRecordPurchase: (UserEntity) -> Unit,
    onViewInvoice: (TransactionEntity) -> Unit,
    onDeleteInvoice: (TransactionEntity) -> Unit
) {
    val context = LocalContext.current
    val vendors = remember(users, searchQuery) {
        val q = searchQuery.trim().lowercase()
        users.filter { u ->
            u.role == UserRole.VENDOR &&
                (q.isEmpty() || u.name.lowercase().contains(q) || u.uniqueId.lowercase().contains(q) || u.mobile.contains(q))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (vendors.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.ShoppingBag,
                    title = S.t(lang, "No Vendors Registered", "कोई विक्रेता पंजीकृत नहीं"),
                    subtitle = S.t(lang, "Tap + above to add wholesale suppliers & vendors.", "थोक विक्रेता जोड़ने के लिए + दबाएँ।")
                )
            }
        } else {
            items(vendors, key = { it.uniqueId }) { vendor ->
                val vTxs = transactions.filter { it.partyId == vendor.uniqueId }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${vendor.name} (${vendor.uniqueId})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${vendor.mobile} • ${vendor.address}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(onClick = { onEditVendor(vendor) }) {
                                    Icon(Icons.Default.Edit, contentDescription = S.t(lang, "Edit", "संपादित"))
                                }
                                IconButton(onClick = { onDeleteVendor(vendor.uniqueId) }) {
                                    Icon(Icons.Default.Delete, contentDescription = S.t(lang, "Delete", "हटाएँ"), tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { PdfPrintShareHelper.dialPhone(context, vendor.mobile) }) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(S.t(lang, "Call", "कॉल"))
                            }
                            OutlinedButton(onClick = { PdfPrintShareHelper.openWhatsApp(context, vendor.mobile, "Hello ${vendor.name}, from ${S.BUSINESS_NAME_EN}") }) {
                                Icon(Icons.Default.Message, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("WhatsApp")
                            }
                            if (vendor.email.isNotBlank()) {
                                OutlinedButton(onClick = { PdfPrintShareHelper.sendEmail(context, vendor.email, "Purchase Inquiry - ${S.BUSINESS_NAME_EN}") }) {
                                    Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(S.t(lang, "Email", "ईमेल"))
                                }
                            }
                            Button(onClick = { onRecordPurchase(vendor) }) {
                                Text(S.t(lang, "+ Record Purchase", "+ खरीदी दर्ज करें"))
                            }
                        }

                        if (vTxs.isNotEmpty()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            vTxs.forEach { tx ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${tx.invoiceNo} • ${S.formatCurrency(tx.totalAmount)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = AyamMonoFontFamily,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(
                                            onClick = { onViewInvoice(tx) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(S.t(lang, "View", "देखें"))
                                        }
                                        IconButton(
                                            onClick = { onDeleteInvoice(tx) },
                                            modifier = Modifier.testTag("ledger_vendor_delete_inv_${tx.invoiceNo}")
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = S.t(lang, "Delete Invoice", "बिल हटाएँ"),
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StaffDirectoryTab(
    lang: AppLang,
    users: List<UserEntity>,
    transactions: List<TransactionEntity>,
    bookings: List<ServiceBookingEntity>,
    searchQuery: String,
    rankPeriod: RankPeriod,
    rankMetric: RankMetric,
    onPeriodChange: (RankPeriod) -> Unit,
    onMetricChange: (RankMetric) -> Unit,
    onEditStaff: (UserEntity) -> Unit,
    onDeleteStaff: (String) -> Unit,
    onViewInvoice: (TransactionEntity) -> Unit,
    onDeleteInvoice: (TransactionEntity) -> Unit
) {
    val periodStartMillis = remember(rankPeriod) { computePeriodStart(rankPeriod) }
    val staffRanked = remember(users, transactions, bookings, searchQuery, periodStartMillis, rankMetric) {
        val q = searchQuery.trim().lowercase()
        users
            .filter {
                it.role in listOf(UserRole.STAFF, UserRole.TECHNICIAN, UserRole.MECHANIC, UserRole.DRIVER) &&
                    (q.isEmpty() || it.name.lowercase().contains(q) || it.uniqueId.lowercase().contains(q) || it.mobile.contains(q))
            }
            .map { member ->
                val memberTxs = transactions.filter { it.handledById == member.uniqueId && it.createdAtMillis >= periodStartMillis }
                val sellTotal = memberTxs.filter {
                    it.type in listOf(TransactionType.CUSTOMER_SELL, TransactionType.DELIVERY_ORDER, TransactionType.SERVICE_BILL)
                }.sumOf { it.totalAmount }
                val buyTotal = memberTxs.filter {
                    it.type in listOf(TransactionType.FARMER_BUY, TransactionType.VENDOR_BUY)
                }.sumOf { it.totalAmount }
                val completedJobs = bookings.count {
                    it.assignedMemberId == member.uniqueId && it.status == BookingStatus.COMPLETED && it.createdAtMillis >= periodStartMillis
                }
                StaffStatRow(member, sellTotal, buyTotal, memberTxs.size, completedJobs, memberTxs)
            }
            .sortedByDescending { row ->
                if (rankMetric == RankMetric.HIGHEST_SALES) row.salesCount.toDouble() else row.sellTotal
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RankPeriod.entries.forEach { p ->
                    FilterChip(
                        selected = rankPeriod == p,
                        onClick = { onPeriodChange(p) },
                        label = { Text(S.t(lang, p.labelEn, p.labelHi)) }
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RankMetric.entries.forEach { m ->
                    FilterChip(
                        selected = rankMetric == m,
                        onClick = { onMetricChange(m) },
                        label = { Text(S.t(lang, m.labelEn, m.labelHi)) }
                    )
                }
            }
        }

        if (staffRanked.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Group,
                    title = S.t(lang, "No Staff, Tech, Mechanic or Driver", "कोई स्टाफ, टेक्नीशियन, मैकेनिक या ड्राइवर नहीं"),
                    subtitle = S.t(lang, "Tap + above to add team members.", "टीम सदस्य जोड़ने के लिए + दबाएँ।")
                )
            }
        } else {
            items(staffRanked, key = { it.member.uniqueId }) { row ->
                val m = row.member
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${m.name} (${m.uniqueId})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${S.role(lang, m.role)} • ${m.mobile}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(onClick = { onEditStaff(m) }) {
                                    Icon(Icons.Default.Edit, contentDescription = S.t(lang, "Edit", "संपादित"))
                                }
                                IconButton(onClick = { onDeleteStaff(m.uniqueId) }) {
                                    Icon(Icons.Default.Delete, contentDescription = S.t(lang, "Delete", "हटाएँ"), tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(S.t(lang, "Selling Total", "कुल बिक्री"), style = MaterialTheme.typography.labelSmall)
                                    Text(S.formatCurrency(row.sellTotal), fontFamily = AyamMonoFontFamily, fontWeight = FontWeight.Bold)
                                }
                                Column {
                                    Text(S.t(lang, "Buying Total", "कुल खरीदी"), style = MaterialTheme.typography.labelSmall)
                                    Text(S.formatCurrency(row.buyTotal), fontFamily = AyamMonoFontFamily, fontWeight = FontWeight.Bold)
                                }
                                Column {
                                    Text(S.t(lang, "Jobs Done", "पूर्ण कार्य"), style = MaterialTheme.typography.labelSmall)
                                    Text("${row.completedJobs}", fontFamily = AyamMonoFontFamily, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (row.transactions.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            row.transactions.forEach { tx ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${tx.invoiceNo} • ${S.formatCurrency(tx.totalAmount)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = AyamMonoFontFamily,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(
                                            onClick = { onViewInvoice(tx) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(S.t(lang, "View", "देखें"))
                                        }
                                        IconButton(
                                            onClick = { onDeleteInvoice(tx) },
                                            modifier = Modifier.testTag("ledger_staff_delete_inv_${tx.invoiceNo}")
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = S.t(lang, "Delete Invoice", "बिल हटाएँ"),
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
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

private data class StaffStatRow(
    val member: UserEntity,
    val sellTotal: Double,
    val buyTotal: Double,
    val salesCount: Int,
    val completedJobs: Int,
    val transactions: List<TransactionEntity>
)

private fun computePeriodStart(period: RankPeriod): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    when (period) {
        RankPeriod.DAY -> Unit
        RankPeriod.MONTH -> cal.set(Calendar.DAY_OF_MONTH, 1)
        RankPeriod.YEAR -> cal.set(Calendar.DAY_OF_YEAR, 1)
    }
    return cal.timeInMillis
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserEditorDialog(
    lang: AppLang,
    initial: UserEntity?,
    defaultRole: UserRole,
    allowedRoles: List<UserRole>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, UserRole) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var mobile by remember { mutableStateOf(initial?.mobile ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var role by remember { mutableStateOf(initial?.role ?: defaultRole) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) S.t(lang, "Add Profile", "नया प्रोफ़ाइल जोड़ें")
                else S.t(lang, "Edit ${initial.uniqueId}", "${initial.uniqueId} संपादित करें")
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (allowedRoles.size > 1) {
                    val roleOptions = remember(allowedRoles, lang) {
                        allowedRoles.map { r ->
                            SearchableDropdownOption(
                                value = r,
                                primaryLabel = S.role(lang, r),
                                secondaryLabel = "${r.idPrefix} • ${if (lang == AppLang.HI) r.labelEn else r.labelHi}",
                                searchKeywords = "${r.name} ${r.idPrefix} ${r.labelEn} ${r.labelHi}",
                                testTag = "user_editor_role_${r.name}"
                            )
                        }
                    }
                    SearchableDropdownField(
                        lang = lang,
                        label = S.t(lang, "Account Role / Designation", "खाता भूमिका / पद"),
                        selectedLabel = S.role(lang, role),
                        options = roleOptions,
                        selectedValue = role,
                        onSelect = { role = it },
                        leadingIcon = Icons.Default.Badge,
                        searchPlaceholder = S.t(lang, "Search Role (Driver, Mechanic, Farmer...)", "भूमिका खोजें (ड्राइवर, मैकेनिक...)"),
                        testTagPrefix = "user_editor_role_dropdown"
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(S.t(lang, "Full Name", "पूरा नाम")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { if (it.length <= 10) mobile = it.filter { c -> c.isDigit() } },
                    label = { Text(S.t(lang, "Mobile Number", "मोबाइल नंबर")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(S.t(lang, "Address", "पता")) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (role == UserRole.VENDOR) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(S.t(lang, "Email (Optional)", "ईमेल (वैकल्पिक)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, mobile, address, email, role) }) {
                Text(S.t(lang, "Save", "सेव करें"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(S.t(lang, "Cancel", "रद्द")) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VendorPurchaseDialog(
    lang: AppLang,
    vendor: UserEntity,
    inventory: List<InventoryItemEntity>,
    onDismiss: () -> Unit,
    onSubmit: (List<CartLineItem>, PaymentMode, String, Boolean, Double, String) -> Unit
) {
    var itemName by remember { mutableStateOf("") }
    var selectedInv by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var unit by remember { mutableStateOf(MeasureUnit.KILOGRAMS) }
    var qty by remember { mutableStateOf("10") }
    var rate by remember { mutableStateOf("100") }
    var purchaseCart by remember { mutableStateOf<List<CartLineItem>>(emptyList()) }
    var paymentMode by remember { mutableStateOf(PaymentMode.CASH) }
    var notes by remember { mutableStateOf("") }
    var gstEnabled by remember { mutableStateOf(false) }
    var gstRate by remember { mutableStateOf(5.0) }
    var vendorGstin by remember { mutableStateOf("") }

    val qVal = qty.toDoubleOrNull() ?: 0.0
    val rVal = rate.toDoubleOrNull() ?: 0.0
    val pendingLine = if (itemName.isNotBlank() && qVal > 0 && rVal > 0) {
        val matched = selectedInv
        if (matched != null) {
            CartLineItem(matched.itemId, matched.nameEn, matched.nameHi, unit.name, qVal, rVal, false, false)
        } else {
            CartLineItem("", itemName.trim(), itemName.trim(), unit.name, qVal, rVal, false, true)
        }
    } else null
    val effectiveCart = purchaseCart.ifEmpty { listOfNotNull(pendingLine) }
    val cartTotalRaw = effectiveCart.sumOf { it.lineTotal }
    val breakdown = com.example.data.model.GstBillingCalculator.calculate(cartTotalRaw, gstEnabled, gstRate)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(S.t(lang, "Vendor Purchase: ${vendor.name}", "विक्रेता खरीदी: ${vendor.name}")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = itemName,
                    onValueChange = { next ->
                        itemName = next
                        if (selectedInv != null &&
                            next != selectedInv?.nameEn &&
                            next != selectedInv?.nameHi
                        ) {
                            selectedInv = null
                        }
                    },
                    label = { Text(S.t(lang, "Search Combined Inventory or Enter Manual Name", "संयुक्त इन्वेंटरी खोजें या मैनुअल नाम लिखें")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (itemName.isNotEmpty()) {
                            IconButton(onClick = {
                                itemName = ""
                                selectedInv = null
                            }) {
                                Icon(Icons.Default.Close, contentDescription = S.t(lang, "Clear", "साफ़ करें"))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vendor_purchase_item_input")
                )
                if (itemName.isNotBlank() && selectedInv == null) {
                    CombinedInventoryLookupSuggestions(
                        lang = lang,
                        query = itemName,
                        inventory = inventory,
                        showBuyingRate = true,
                        testTagPrefix = "vendor_purchase_suggest",
                        onSelectItem = { picked ->
                            selectedInv = picked
                            itemName = if (lang == AppLang.HI && picked.nameHi.isNotBlank()) picked.nameHi else picked.nameEn
                            unit = picked.unit
                            rate = (if (picked.buyingRate > 0.0) picked.buyingRate else picked.sellingPrice).toString()
                        }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it },
                        label = { Text(S.t(lang, "Qty", "मात्रा")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(0.8f)
                    )
                    OutlinedTextField(
                        value = rate,
                        onValueChange = { rate = it },
                        label = { Text(S.t(lang, "Buy Rate ₹", "खरीदी दर ₹")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    MeasureUnitSelectorChip(
                        lang = lang,
                        selectedUnit = unit,
                        onUnitSelected = { unit = it },
                        testTagPrefix = "vendor_purchase_unit"
                    )
                }
                FilledTonalButton(
                    onClick = {
                        pendingLine?.let { line ->
                            purchaseCart = purchaseCart + line
                            itemName = ""
                            selectedInv = null
                        }
                    },
                    enabled = pendingLine != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("vendor_add_cart_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "+ Add to Purchase Cart List", "+ खरीदी कार्ट सूची में जोड़ें"))
                }

                if (purchaseCart.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        S.t(lang, "Purchase Cart List (${purchaseCart.size})", "खरीदी कार्ट सूची (${purchaseCart.size})"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    purchaseCart.forEachIndexed { idx, line ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${idx + 1}. ${line.itemName} (${line.quantity} ${line.unit.code}) = ${S.formatCurrency(line.lineTotal)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = AyamMonoFontFamily,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { purchaseCart = purchaseCart.filterIndexed { i, _ -> i != idx } }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = gstEnabled,
                        onClick = { gstEnabled = true },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text(S.t(lang, "With GST", "GST सहित"), maxLines = 1) }
                    SegmentedButton(
                        selected = !gstEnabled,
                        onClick = { gstEnabled = false },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text(S.t(lang, "No GST", "बिना GST"), maxLines = 1) }
                }
                if (gstEnabled) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(5.0, 12.0, 18.0, 28.0).forEach { slab ->
                            FilterChip(
                                selected = kotlin.math.abs(gstRate - slab) < 0.01,
                                onClick = { gstRate = slab },
                                label = { Text("${slab.toInt()}%") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = vendorGstin,
                        onValueChange = { vendorGstin = it.uppercase().take(15) },
                        label = { Text(S.t(lang, "Vendor GSTIN (Optional)", "विक्रेता GSTIN (वैकल्पिक)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(
                    text = if (gstEnabled) {
                        "${S.t(lang, "Subtotal", "उप-योग")}: ${S.formatCurrency(breakdown.subtotal)} + GST: ${S.formatCurrency(breakdown.gstAmount)} = ${S.formatCurrency(breakdown.grandTotal)}"
                    } else {
                        "${S.t(lang, "Total (Non-GST)", "कुल (बिना GST)")}: ${S.formatCurrency(breakdown.grandTotal)}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = AyamMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(PaymentMode.CASH, PaymentMode.ONLINE_UPI, PaymentMode.ATM_CARD).forEach { pm ->
                        FilterChip(selected = paymentMode == pm, onClick = { paymentMode = pm }, label = { Text(S.payment(lang, pm)) })
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(S.t(lang, "Bill / Challan Notes", "बिल / चालान नोट्स")) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val itemsToSave = purchaseCart.ifEmpty { listOfNotNull(pendingLine) }
                    if (itemsToSave.isNotEmpty()) {
                        onSubmit(itemsToSave, paymentMode, notes, gstEnabled, gstRate, vendorGstin)
                    }
                }
            ) {
                Text(S.t(lang, "Save & Merge Stock", "सेव व स्टॉक में जोड़ें"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(S.t(lang, "Cancel", "रद्द")) }
        }
    )
}

