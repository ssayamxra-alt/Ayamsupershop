package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.data.model.AppLang
import com.example.data.model.BookingCategory
import com.example.data.model.BookingStatus
import com.example.data.model.ColdStorageDateHelper
import com.example.data.model.DeliveryStatus
import com.example.data.model.FarmerSellListingEntity
import com.example.data.model.GstBillingCalculator
import com.example.data.model.HomeDeliveryEntity
import com.example.data.model.ProduceStatus
import com.example.data.model.ServiceBookingEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.components.BadgeTone
import com.example.ui.components.CalendarDatePickerField
import com.example.ui.components.DeleteInvoiceConfirmDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SearchableDropdownOption
import com.example.ui.components.SearchableOptionPickerDialog
import com.example.ui.components.SequentialDotBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AyamMonoFontFamily
import com.example.util.S

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminOperationsScreen(
    lang: AppLang,
    deliveries: List<HomeDeliveryEntity>,
    bookings: List<ServiceBookingEntity>,
    users: List<UserEntity>,
    transactions: List<TransactionEntity> = emptyList(),
    farmerListings: List<FarmerSellListingEntity> = emptyList(),
    onUpdateDelivery: (HomeDeliveryEntity, DeliveryStatus, UserEntity?) -> Unit,
    onDeleteDelivery: (String) -> Unit = {},
    onAssignBooking: (ServiceBookingEntity, UserEntity) -> Unit,
    onAssignColdStoragePool: (ServiceBookingEntity) -> Unit = {},
    onUpdateBooking: (ServiceBookingEntity) -> Unit,
    onDeleteBooking: (String) -> Unit,
    onAssignFarmerPickup: (FarmerSellListingEntity, UserEntity) -> Unit = { _, _ -> },
    onApproveFarmerListing: (FarmerSellListingEntity) -> Unit = {},
    onDenyFarmerListing: (String) -> Unit = {},
    onViewInvoice: (TransactionEntity) -> Unit = {},
    onDeleteInvoice: (String) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val staffList = remember(users) { users.filter { it.role in listOf(UserRole.STAFF, UserRole.DRIVER) } }
    val assignableMembers = remember(users) {
        users.filter { it.role in listOf(UserRole.STAFF, UserRole.TECHNICIAN, UserRole.MECHANIC, UserRole.DRIVER) }
    }
    val unbilledDeliveries = remember(deliveries) {
        deliveries.filter { it.invoiceNo.isBlank() }
    }
    val unbilledBookings = remember(bookings) {
        bookings.filter { it.invoiceNo.isBlank() }
    }
    val pickupListings = remember(farmerListings) {
        farmerListings.filter { it.takenFromHome && it.invoiceNo.isBlank() && it.status != ProduceStatus.BUY_COMPLETED }
    }
    val unbilledDeliveryNumbers = remember(unbilledDeliveries) {
        var seq = 1L
        buildMap {
            unbilledDeliveries.forEach { d -> put(d.orderId, seq++) }
        }
    }
    val unbilledBookingNumbers = remember(unbilledBookings) {
        var seq = 1L
        buildMap {
            unbilledBookings.forEach { b -> put(b.bookingId, seq++) }
        }
    }
    val unbilledPickupNumbers = remember(pickupListings) {
        var seq = 1L
        buildMap {
            pickupListings.forEach { p -> put(p.listingId, seq++) }
        }
    }

    var assignDeliveryTarget by remember { mutableStateOf<HomeDeliveryEntity?>(null) }
    var assignBookingTarget by remember { mutableStateOf<ServiceBookingEntity?>(null) }
    var assignPickupTarget by remember { mutableStateOf<FarmerSellListingEntity?>(null) }
    var editBookingTarget by remember { mutableStateOf<ServiceBookingEntity?>(null) }
    var pendingDeleteInvoice by remember { mutableStateOf<TransactionEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            SegmentedButton(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 2)
            ) {
                Text(
                    S.t(
                        lang,
                        "Home Deliveries (${unbilledDeliveries.size + pickupListings.size})",
                        "होम डिलीवरी (${unbilledDeliveries.size + pickupListings.size})"
                    )
                )
            }
            SegmentedButton(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 2)
            ) {
                Text(
                    S.t(
                        lang,
                        "Service & Bookings (${unbilledBookings.size})",
                        "सर्विस व बुकिंग (${unbilledBookings.size})"
                    )
                )
            }
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                contentPadding = PaddingValues(16.dp, 6.dp, 16.dp, 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (unbilledDeliveries.isEmpty() && pickupListings.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.LocalShipping,
                            title = S.t(lang, "No Pending Home Deliveries or Pickups", "कोई लंबित होम डिलीवरी या पिकअप नहीं"),
                            subtitle = S.t(lang, "Only unbilled deliveries & home pickups appear here. Billed invoices move to Ledgers & Vault.", "यहाँ केवल बिना बिल वाली डिलीवरी व पिकअप दिखते हैं। बिल बनते ही वे लेजर व वॉल्ट में चले जाते हैं।")
                        )
                    }
                } else {
                    items(unbilledDeliveries, key = { it.orderId }) { del ->
                        val items = del.items
                        val tone = when (del.status) {
                            DeliveryStatus.PENDING -> BadgeTone.WARNING
                            DeliveryStatus.APPROVED_ASSIGNED -> BadgeTone.INFO
                            DeliveryStatus.OUT_FOR_DELIVERY -> BadgeTone.INFO
                            DeliveryStatus.DELIVERED -> BadgeTone.SUCCESS
                            DeliveryStatus.DENIED -> BadgeTone.DANGER
                        }
                        var statusMenuExpanded by remember(del.orderId) { mutableStateOf(false) }
                        val linkedInvoice = remember(transactions, del.invoiceNo) {
                            del.invoiceNo.takeIf { it.isNotBlank() }?.let { inv ->
                                transactions.firstOrNull { it.invoiceNo == inv }
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_delivery_card_${del.orderId}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        val delSeq = unbilledDeliveryNumbers[del.orderId]
                                        if (delSeq != null) {
                                            SequentialDotBadge(
                                                rowNumber = delSeq,
                                                isActive = del.status in listOf(
                                                    DeliveryStatus.PENDING,
                                                    DeliveryStatus.APPROVED_ASSIGNED,
                                                    DeliveryStatus.OUT_FOR_DELIVERY
                                                )
                                            )
                                        }
                                        Text(
                                            text = "${del.orderId} • ${del.customerName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    StatusBadge(S.deliveryStatus(lang, del.status), tone)
                                }
                                Text(
                                    text = "${S.t(lang, "Mob", "मो")}: ${del.customerMobile} • ${del.deliveryAddress}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${items.size} ${S.t(lang, "items", "वस्तुएं")} • ${S.formatCurrency(del.totalAmount)} • ${S.payment(lang, del.paymentMode)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = AyamMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                )

                                // Structured Status Column
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(S.t(lang, "Status:", "स्थिति:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(S.deliveryStatus(lang, del.status), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(S.t(lang, "Assigned Member:", "असाइन कर्मी:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                text = if (del.assignedStaffName.isNotBlank()) {
                                                    "${del.assignedStaffName} (${del.assignedStaffId})"
                                                } else {
                                                    S.t(lang, "Awaiting Assignment", "असाइन लंबित")
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (del.assignedStaffName.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (del.invoiceNo.isNotBlank()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(S.t(lang, "Invoice:", "बिल:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(del.invoiceNo, style = MaterialTheme.typography.labelMedium, fontFamily = AyamMonoFontFamily, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (del.status != DeliveryStatus.DELIVERED && del.status != DeliveryStatus.DENIED) {
                                        Button(
                                            onClick = { assignDeliveryTarget = del },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_assign_delivery_${del.orderId}")
                                        ) {
                                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                if (del.assignedStaffId.isBlank())
                                                    S.t(lang, "Approve & Assign", "स्वीकृत व असाइन")
                                                else
                                                    S.t(lang, "Reassign Member", "सदस्य बदलें")
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onUpdateDelivery(del, DeliveryStatus.DENIED, null) },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_deny_delivery_${del.orderId}")
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(S.t(lang, "Deny", "अस्वीकृत"))
                                        }
                                    }

                                    FilledTonalButton(
                                        onClick = { statusMenuExpanded = true },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("admin_status_delivery_${del.orderId}")
                                    ) {
                                        Text(S.t(lang, "Status", "स्थिति"))
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                                    }
                                    if (statusMenuExpanded) {
                                        val delStatusOptions = remember(lang) {
                                            DeliveryStatus.entries.map { st ->
                                                SearchableDropdownOption(
                                                    value = st,
                                                    primaryLabel = S.deliveryStatus(lang, st),
                                                    secondaryLabel = st.name,
                                                    searchKeywords = "${st.name} ${S.deliveryStatus(AppLang.EN, st)} ${S.deliveryStatus(AppLang.HI, st)}"
                                                )
                                            }
                                        }
                                        SearchableOptionPickerDialog(
                                            lang = lang,
                                            title = S.t(lang, "Update Delivery Status", "डिलीवरी स्थिति बदलें"),
                                            searchPlaceholder = S.t(lang, "Search Status...", "स्थिति खोजें..."),
                                            options = delStatusOptions,
                                            selectedValue = del.status,
                                            onDismiss = { statusMenuExpanded = false },
                                            onSelect = { st ->
                                                if (st == DeliveryStatus.APPROVED_ASSIGNED && del.assignedStaffId.isBlank()) {
                                                    assignDeliveryTarget = del
                                                } else {
                                                    onUpdateDelivery(del, st, null)
                                                }
                                            }
                                        )
                                    }

                                    if (linkedInvoice != null) {
                                        FilledTonalButton(
                                            onClick = { onViewInvoice(linkedInvoice) },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_view_del_inv_${del.orderId}")
                                        ) {
                                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(S.t(lang, "View Invoice", "बिल देखें"))
                                        }
                                        OutlinedButton(
                                            onClick = { pendingDeleteInvoice = linkedInvoice },
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_delete_del_inv_${linkedInvoice.invoiceNo}")
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(S.t(lang, "Delete Bill", "बिल हटाएँ"), color = MaterialTheme.colorScheme.error)
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { onDeleteDelivery(del.orderId) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("admin_delete_delivery_${del.orderId}")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = S.t(lang, "Delete", "हटाएँ"), tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(S.t(lang, "Delete", "हटाएँ"), color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }

                if (pickupListings.isNotEmpty()) {
                    item {
                        Text(
                            text = S.t(
                                lang,
                                "Farmer Pickup from Home (${pickupListings.size})",
                                "किसान उपज घर से पिकअप (${pickupListings.size})"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    items(pickupListings, key = { "PICKUP_${it.listingId}" }) { listing ->
                        val pickupSeq = unbilledPickupNumbers[listing.listingId]
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_pickup_card_${listing.listingId}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (pickupSeq != null) {
                                            SequentialDotBadge(
                                                rowNumber = pickupSeq,
                                                isActive = listing.status != ProduceStatus.BUY_COMPLETED
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = "${listing.listingId} • ${listing.farmerName}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${listing.farmerMobile} • ${listing.farmerAddress}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    StatusBadge(
                                        S.produceStatus(lang, listing.status),
                                        if (listing.status == ProduceStatus.BUY_COMPLETED) BadgeTone.SUCCESS else BadgeTone.WARNING
                                    )
                                }
                                Text(
                                    text = "${S.t(lang, "Total", "कुल")}: ${S.formatCurrency(listing.totalAmount)} • ${
                                        if (listing.assignedStaffName.isNotBlank()) {
                                            S.t(lang, "Pickup Staff: ${listing.assignedStaffName} (${listing.assignedStaffId})", "पिकअप स्टाफ: ${listing.assignedStaffName} (${listing.assignedStaffId})")
                                        } else {
                                            S.t(lang, "Pickup Staff: Awaiting Assignment", "पिकअप स्टाफ: असाइन लंबित")
                                        }
                                    }",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (listing.assignedStaffName.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (listing.status != ProduceStatus.BUY_COMPLETED) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Button(
                                            onClick = { assignPickupTarget = listing },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_assign_pickup_${listing.listingId}")
                                        ) {
                                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                if (listing.assignedStaffId.isBlank())
                                                    S.t(lang, "Assign Pickup Staff", "पिकअप स्टाफ असाइन करें")
                                                else
                                                    S.t(lang, "Reassign Staff", "स्टाफ बदलें")
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onApproveFarmerListing(listing) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(S.t(lang, "Approve & Buy", "स्वीकृत व खरीदें"))
                                        }
                                        OutlinedButton(
                                            onClick = { onDenyFarmerListing(listing.listingId) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(S.t(lang, "Deny", "अस्वीकृत"))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                contentPadding = PaddingValues(16.dp, 6.dp, 16.dp, 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (unbilledBookings.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Build,
                            title = S.t(lang, "No Pending Service / Booking Jobs", "कोई लंबित सर्विस / बुकिंग नहीं"),
                            subtitle = S.t(lang, "Only unbilled bookings appear here with 1, 2, 3... numbers. Billed jobs move to Ledgers & Vault.", "यहाँ केवल बिना बिल वाली बुकिंग क्रम संख्या के साथ दिखती हैं। बिल बनते ही वे लेजर व वॉल्ट में चली जाती हैं।")
                        )
                    }
                } else {
                    items(unbilledBookings, key = { it.bookingId }) { bkg ->
                        val tone = when (bkg.status) {
                            BookingStatus.PENDING -> BadgeTone.WARNING
                            BookingStatus.APPROVED_ASSIGNED, BookingStatus.IN_PROGRESS -> BadgeTone.INFO
                            BookingStatus.COMPLETED -> BadgeTone.SUCCESS
                            BookingStatus.DENIED, BookingStatus.CANCELLED -> BadgeTone.DANGER
                        }
                        var statusMenuExpanded by remember(bkg.bookingId) { mutableStateOf(false) }
                        val linkedInvoice = remember(transactions, bkg.invoiceNo) {
                            bkg.invoiceNo.takeIf { it.isNotBlank() }?.let { inv ->
                                transactions.firstOrNull { it.invoiceNo == inv }
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_booking_card_${bkg.bookingId}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        val bookingSeq = unbilledBookingNumbers[bkg.bookingId]
                                        if (bookingSeq != null) {
                                            SequentialDotBadge(
                                                rowNumber = bookingSeq,
                                                isActive = bkg.status in listOf(
                                                    BookingStatus.PENDING,
                                                    BookingStatus.APPROVED_ASSIGNED,
                                                    BookingStatus.IN_PROGRESS
                                                )
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = S.bookingCat(lang, bkg.category),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${bkg.bookingId} • ${bkg.preferredDate} • ${S.timeSlot(lang, bkg.timeSlot)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    StatusBadge(S.bookingStatus(lang, bkg.status), tone)
                                }

                                Text(
                                    text = "${bkg.customerName} (${bkg.customerId}) • ${bkg.customerMobile}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${S.t(lang, "Work Details No-1", "कार्य विवरण-1")}: ${bkg.workDetailsNo1}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (bkg.category == BookingCategory.COLD_STORAGE && (bkg.exitDate.isNotBlank() || bkg.storageDays > 0)) {
                                    Text(
                                        text = "${S.t(lang, "Storage Duration", "भंडारण अवधि")}: ${bkg.preferredDate} → ${bkg.exitDate.ifBlank { "-" }} (${bkg.storageDays} ${S.t(lang, "days", "दिन")})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = AyamMonoFontFamily,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (bkg.estimatedAmount > 0 || bkg.finalAmount > 0) {
                                    val amt = if (bkg.finalAmount > 0) bkg.finalAmount else bkg.estimatedAmount
                                    Text(
                                        text = "${S.t(lang, "Charge", "शुल्क")}: ${S.formatCurrency(amt)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = AyamMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }

                                // Structured Status Column
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(S.t(lang, "Status:", "स्थिति:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(S.bookingStatus(lang, bkg.status), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(S.t(lang, "Assigned Member:", "असाइन कर्मी:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                text = if (bkg.assignedMemberName.isNotBlank()) {
                                                    "${bkg.assignedMemberName} (${bkg.assignedMemberId})"
                                                } else {
                                                    S.t(lang, "Awaiting Assignment", "असाइन लंबित")
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (bkg.assignedMemberName.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (bkg.invoiceNo.isNotBlank()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(S.t(lang, "Invoice:", "बिल:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(bkg.invoiceNo, style = MaterialTheme.typography.labelMedium, fontFamily = AyamMonoFontFamily, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (bkg.status != BookingStatus.COMPLETED && bkg.status != BookingStatus.CANCELLED && bkg.status != BookingStatus.DENIED) {
                                        Button(
                                            onClick = { assignBookingTarget = bkg },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("assign_booking_${bkg.bookingId}")
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                if (bkg.assignedMemberId.isBlank())
                                                    S.t(lang, "Approve & Assign", "स्वीकृत व असाइन")
                                                else
                                                    S.t(lang, "Reassign Member", "सदस्य बदलें")
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onUpdateBooking(bkg.copy(statusName = BookingStatus.DENIED.name)) },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("deny_booking_${bkg.bookingId}")
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(S.t(lang, "Deny", "अस्वीकृत"))
                                        }
                                    }

                                    FilledTonalButton(
                                        onClick = { statusMenuExpanded = true },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("status_booking_${bkg.bookingId}")
                                    ) {
                                        Text(S.t(lang, "Status", "स्थिति"))
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                                    }
                                    if (statusMenuExpanded) {
                                        val bkgStatusOptions = remember(lang) {
                                            BookingStatus.entries.map { st ->
                                                SearchableDropdownOption(
                                                    value = st,
                                                    primaryLabel = S.bookingStatus(lang, st),
                                                    secondaryLabel = st.name,
                                                    searchKeywords = "${st.name} ${S.bookingStatus(AppLang.EN, st)} ${S.bookingStatus(AppLang.HI, st)}"
                                                )
                                            }
                                        }
                                        SearchableOptionPickerDialog(
                                            lang = lang,
                                            title = S.t(lang, "Update Booking Status", "बुकिंग स्थिति बदलें"),
                                            searchPlaceholder = S.t(lang, "Search Status...", "स्थिति खोजें..."),
                                            options = bkgStatusOptions,
                                            selectedValue = bkg.status,
                                            onDismiss = { statusMenuExpanded = false },
                                            onSelect = { st ->
                                                if (st == BookingStatus.APPROVED_ASSIGNED && bkg.assignedMemberId.isBlank()) {
                                                    assignBookingTarget = bkg
                                                } else {
                                                    onUpdateBooking(bkg.copy(statusName = st.name))
                                                }
                                            }
                                        )
                                    }

                                    if (linkedInvoice != null) {
                                        FilledTonalButton(
                                            onClick = { onViewInvoice(linkedInvoice) },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_view_bkg_inv_${bkg.bookingId}")
                                        ) {
                                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(S.t(lang, "View Invoice", "बिल देखें"))
                                        }
                                        OutlinedButton(
                                            onClick = { pendingDeleteInvoice = linkedInvoice },
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_delete_bkg_inv_${linkedInvoice.invoiceNo}")
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(S.t(lang, "Delete Bill", "बिल हटाएँ"), color = MaterialTheme.colorScheme.error)
                                        }
                                    }

                                    IconButton(
                                        onClick = { editBookingTarget = bkg },
                                        modifier = Modifier.testTag("edit_booking_${bkg.bookingId}")
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = S.t(lang, "Edit", "संपादित"))
                                    }
                                    IconButton(
                                        onClick = { onDeleteBooking(bkg.bookingId) },
                                        modifier = Modifier.testTag("delete_booking_${bkg.bookingId}")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = S.t(lang, "Delete", "हटाएँ"), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    assignDeliveryTarget?.let { del ->
        MemberPickerDialog(
            lang = lang,
            title = S.t(lang, "Assign Staff / Driver", "डिलीवरी स्टाफ / ड्राइवर असाइन करें"),
            members = staffList,
            onDismiss = { assignDeliveryTarget = null },
            onSelect = { member ->
                onUpdateDelivery(del, DeliveryStatus.APPROVED_ASSIGNED, member)
                assignDeliveryTarget = null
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

    assignBookingTarget?.let { bkg ->
        MemberPickerDialog(
            lang = lang,
            title = S.t(lang, "Assign Staff / Tech / Mech / Driver", "स्टाफ / टेक्नीशियन / मैकेनिक / ड्राइवर असाइन करें"),
            members = assignableMembers,
            showNoAssignPoolOption = bkg.category == BookingCategory.COLD_STORAGE,
            onNoAssignPool = {
                onAssignColdStoragePool(bkg)
                assignBookingTarget = null
            },
            onDismiss = { assignBookingTarget = null },
            onSelect = { member ->
                onAssignBooking(bkg, member)
                assignBookingTarget = null
            }
        )
    }

    assignPickupTarget?.let { listing ->
        MemberPickerDialog(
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

    editBookingTarget?.let { bkg ->
        var work1 by remember(bkg.bookingId) { mutableStateOf(bkg.workDetailsNo1) }
        var date by remember(bkg.bookingId) { mutableStateOf(bkg.preferredDate) }
        var exitDate by remember(bkg.bookingId) { mutableStateOf(bkg.exitDate) }
        var daysText by remember(bkg.bookingId) {
            mutableStateOf(
                when {
                    bkg.storageDays > 0 -> bkg.storageDays.toString()
                    bkg.preferredDate.isNotBlank() && bkg.exitDate.isNotBlank() ->
                        ColdStorageDateHelper.calculateDaysBetween(bkg.preferredDate, bkg.exitDate).coerceAtLeast(1).toString()
                    else -> "15"
                }
            )
        }
        AlertDialog(
            onDismissRequest = { editBookingTarget = null },
            title = {
                Text(
                    if (bkg.status == BookingStatus.COMPLETED)
                        S.t(lang, "Edit Booking (${bkg.bookingId})", "बुकिंग (${bkg.bookingId}) संपादित करें")
                    else
                        S.t(lang, "Edit Booking #${bkg.rowNumber}", "बुकिंग #${bkg.rowNumber} संपादित करें")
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
                    OutlinedTextField(
                        value = work1,
                        onValueChange = { work1 = it },
                        label = { Text(S.t(lang, "Work Details No-1", "कार्य विवरण-1")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    CalendarDatePickerField(
                        lang = lang,
                        label = S.t(lang, "Preferred / Entry Date", "प्रवेश / पसंदीदा तारीख"),
                        selectedDate = date,
                        onDateSelected = { pickedDate ->
                            date = pickedDate
                            if (bkg.category == BookingCategory.COLD_STORAGE && exitDate.isNotBlank()) {
                                val calcDays = ColdStorageDateHelper.calculateDaysBetween(pickedDate, exitDate)
                                if (calcDays > 0) {
                                    daysText = calcDays.toString()
                                }
                            }
                        },
                        testTag = "admin_edit_bkg_pref_date"
                    )
                    if (bkg.category == BookingCategory.COLD_STORAGE) {
                        CalendarDatePickerField(
                            lang = lang,
                            label = S.t(lang, "Exit Date (Cold Storage)", "निकासी तारीख (कोल्ड स्टोरेज)"),
                            selectedDate = exitDate,
                            onDateSelected = { pickedExit ->
                                exitDate = pickedExit
                                val calcDays = ColdStorageDateHelper.calculateDaysBetween(date, pickedExit)
                                if (calcDays > 0) {
                                    daysText = calcDays.toString()
                                }
                            },
                            testTag = "admin_edit_bkg_exit_date"
                        )
                        OutlinedTextField(
                            value = daysText,
                            onValueChange = { raw ->
                                daysText = raw
                                val parsed = raw.toIntOrNull()?.coerceAtLeast(1)
                                if (parsed != null && date.isNotBlank()) {
                                    val newExit = ColdStorageDateHelper.plusDaysIso(date, parsed)
                                    if (newExit.isNotBlank()) exitDate = newExit
                                }
                            },
                            label = { Text(S.t(lang, "Storage Days (Editable)", "भंडारण दिन (संपादन योग्य)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_edit_bkg_days")
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val updated = if (bkg.category == BookingCategory.COLD_STORAGE) {
                        val safeDays = (daysText.toIntOrNull() ?: bkg.storageDays).coerceAtLeast(1)
                        val updatedItems = ColdStorageDateHelper.recalculateColdStorageItems(bkg.items, safeDays)
                        val updatedAmt = GstBillingCalculator.round2(updatedItems.sumOf { it.lineTotal })
                        bkg.copy(
                            workDetailsNo1 = work1,
                            preferredDate = date,
                            exitDate = exitDate,
                            storageDays = safeDays,
                            items = updatedItems,
                            estimatedAmount = if (updatedAmt > 0) updatedAmt else bkg.estimatedAmount,
                            finalAmount = if (bkg.finalAmount > 0 && updatedAmt > 0) updatedAmt else bkg.finalAmount
                        )
                    } else {
                        bkg.copy(workDetailsNo1 = work1, preferredDate = date)
                    }
                    onUpdateBooking(updated)
                    editBookingTarget = null
                }) { Text(S.t(lang, "Save", "सेव करें")) }
            },
            dismissButton = {
                TextButton(onClick = { editBookingTarget = null }) { Text(S.t(lang, "Cancel", "रद्द")) }
            }
        )
    }
}

@Composable
internal fun MemberPickerDialog(
    lang: AppLang,
    title: String,
    members: List<UserEntity>,
    showNoAssignPoolOption: Boolean = false,
    onNoAssignPool: () -> Unit = {},
    onDismiss: () -> Unit,
    onSelect: (UserEntity) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filteredMembers = remember(members, search, lang) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) members
        else members.filter { m ->
            m.name.lowercase().contains(q) ||
                m.uniqueId.lowercase().contains(q) ||
                m.mobile.contains(q) ||
                S.role(lang, m.role).lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            if (members.isEmpty() && !showNoAssignPoolOption) {
                Text(
                    S.t(
                        lang,
                        "No Staff/Technician/Mechanic/Driver registered yet. Add one in Ledgers -> Staff/Team.",
                        "अभी कोई स्टाफ/टेक्नीशियन/मैकेनिक/ड्राइवर पंजीकृत नहीं है। लेजर -> स्टाफ/टीम में जोड़ें।"
                    )
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .imePadding(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (showNoAssignPoolOption) {
                        Button(
                            onClick = onNoAssignPool,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("member_picker_no_assign_pool")
                        ) {
                            Text(
                                S.t(
                                    lang,
                                    "No Assign — Send to All Staff Pool",
                                    "कोई असाइन नहीं — सभी स्टाफ सूची में भेजें"
                                )
                            )
                        }
                        Text(
                            text = S.t(
                                lang,
                                "Cold Storage booking appears in every Staff's assigned list so any staff can fill Exit Date & bill.",
                                "कोल्ड स्टोरेज बुकिंग सभी स्टाफ की सूची में दिखेगी ताकि कोई भी स्टाफ निकासी तारीख व बिल बना सके।"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider()
                    }
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        label = { Text(S.t(lang, "Search Member by Name, ID, Role, Mobile", "नाम, ID, भूमिका या मोबाइल से खोजें")) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("member_picker_search")
                    )
                    if (filteredMembers.isEmpty()) {
                        Text(
                            text = S.t(lang, "No matching team member found.", "कोई मिलता सदस्य नहीं मिला।"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        filteredMembers.forEach { m ->
                            OutlinedButton(
                                onClick = { onSelect(m) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("${m.name} (${m.uniqueId} • ${S.role(lang, m.role)})")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(S.t(lang, "Close", "बंद करें")) }
        }
    )
}
