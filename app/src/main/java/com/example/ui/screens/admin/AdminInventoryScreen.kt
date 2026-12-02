package com.example.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.ui.platform.LocalContext
import com.example.data.model.AppLang
import com.example.data.model.BuyingFromSource
import com.example.data.model.InventoryItemEntity
import com.example.data.model.ItemCategory
import com.example.data.model.LowStockDraftEntry
import com.example.data.model.LowStockReportHelper
import com.example.data.model.MeasureUnit
import com.example.data.model.PrintSettings
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.components.BadgeTone
import com.example.ui.components.CategoryFilterSearchableDropdown
import com.example.ui.components.CategorySearchableDropdown
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MeasureUnitSearchableDropdown
import com.example.ui.components.MeasureUnitSelectorChip
import com.example.ui.components.SearchableDropdownField
import com.example.ui.components.SearchableDropdownOption
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AyamMonoFontFamily
import com.example.util.PdfPrintShareHelper
import com.example.util.S

private enum class InvFilter { ALL, MOST_SOLD, LOW_STOCK }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminInventoryScreen(
    lang: AppLang,
    inventory: List<InventoryItemEntity>,
    users: List<UserEntity> = emptyList(),
    printSettings: PrintSettings = PrintSettings(),
    onPrintItemBarcode: (InventoryItemEntity, Int) -> Unit = { _, _ -> },
    onSaveItem: (InventoryItemEntity, Boolean) -> Unit,
    onDeleteItem: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(InvFilter.ALL) }
    var selectedCategory by remember { mutableStateOf<ItemCategory?>(null) }
    var editingItem by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var isNewItem by remember { mutableStateOf(false) }
    var showLowStockReportDialog by remember { mutableStateOf(false) }
    var barcodePrintItem by remember { mutableStateOf<InventoryItemEntity?>(null) }

    val filtered = remember(inventory, searchQuery, activeFilter, selectedCategory) {
        inventory
            .filter { item ->
                val q = searchQuery.trim().lowercase()
                val matchesSearch = q.isEmpty() ||
                    item.nameEn.lowercase().contains(q) ||
                    item.nameHi.lowercase().contains(q) ||
                    item.itemId.lowercase().contains(q) ||
                    item.barcode.lowercase().contains(q)
                val matchesCat = selectedCategory == null || item.category == selectedCategory
                val matchesSpecial = when (activeFilter) {
                    InvFilter.ALL -> true
                    InvFilter.MOST_SOLD -> item.soldCount > 0
                    InvFilter.LOW_STOCK -> item.stockQty <= item.lowStockThreshold
                }
                matchesSearch && matchesCat && matchesSpecial
            }
            .let { list ->
                if (activeFilter == InvFilter.MOST_SOLD) list.sortedByDescending { it.soldCount }
                else list
            }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    isNewItem = true
                    editingItem = InventoryItemEntity(
                        itemId = "",
                        barcode = "890${System.currentTimeMillis().toString().takeLast(10).padStart(10, '0')}",
                        nameEn = "",
                        nameHi = "",
                        categoryName = ItemCategory.GROCERY.name,
                        unitName = MeasureUnit.KILOGRAMS.name,
                        sellingPrice = 0.0,
                        buyingRate = 0.0,
                        buyingFromSourceName = BuyingFromSource.VENDOR.name,
                        buyingFromPartyName = "",
                        purchaseWithGst = false,
                        purchaseGstRatePercent = 0.0,
                        stockQty = 0.0,
                        lowStockThreshold = 10.0,
                        fixedPrice = true
                    )
                },
                modifier = Modifier.testTag("add_inventory_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = S.t(lang, "Add Item", "आइटम जोड़ें"))
            }
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .imePadding(),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 90.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = S.t(lang, "Joint Common Inventory (${inventory.size})", "संयुक्त सामान्य इन्वेंटरी (${inventory.size})"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = S.t(
                        lang,
                        "Unified retail & farmer/vendor procurement stock. Purchases auto-merge by Item ID or Name.",
                        "एकीकृत खुदरा व किसान/विक्रेता खरीदी स्टॉक। खरीदी पर स्टॉक स्वतः जुड़ता है।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text(S.t(lang, "Search Name, Item ID or Barcode", "नाम, आइटम ID या बारकोड से खोजें")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_inventory_search")
                )
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = activeFilter == InvFilter.ALL,
                        onClick = { activeFilter = InvFilter.ALL },
                        label = { Text(S.t(lang, "All Items", "सभी आइटम")) }
                    )
                    FilterChip(
                        selected = activeFilter == InvFilter.MOST_SOLD,
                        onClick = { activeFilter = InvFilter.MOST_SOLD },
                        label = { Text(S.t(lang, "Most Sold", "सर्वाधिक बिका")) }
                    )
                    FilterChip(
                        selected = activeFilter == InvFilter.LOW_STOCK,
                        onClick = {
                            activeFilter = InvFilter.LOW_STOCK
                            showLowStockReportDialog = true
                        },
                        label = { Text(S.t(lang, "Low Stock Alert", "कम स्टॉक अलर्ट")) },
                        modifier = Modifier.testTag("admin_low_stock_filter_chip")
                    )
                    if (activeFilter == InvFilter.LOW_STOCK) {
                        FilledTonalButton(
                            onClick = { showLowStockReportDialog = true },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_low_stock_open_list_btn")
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "Printable Low Stock List", "प्रिंटेबल कम स्टॉक सूची"))
                        }
                    }
                }
            }

            item {
                CategoryFilterSearchableDropdown(
                    lang = lang,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it },
                    testTagPrefix = "admin_inv_category_dropdown"
                )
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Inventory2,
                        title = S.t(lang, "No Matching Items", "कोई आइटम नहीं मिला"),
                        subtitle = S.t(lang, "Tap + to add a new product or adjust filters.", "नया उत्पाद जोड़ने के लिए + दबाएँ।")
                    )
                }
            } else {
                items(filtered, key = { it.itemId }) { item ->
                    val isLow = item.stockQty <= item.lowStockThreshold && item.lowStockThreshold > 0
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (lang == AppLang.HI) item.nameHi else item.nameEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${item.itemId} • ${S.t(lang, "Barcode", "बारकोड")}: ${item.barcode}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = AyamMonoFontFamily,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${S.t(lang, "Category", "श्रेणी")}: ${S.category(lang, item.category)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = { barcodePrintItem = item },
                                        modifier = Modifier.testTag("admin_inv_barcode_print_${item.itemId}")
                                    ) {
                                        Icon(
                                            Icons.Default.QrCode2,
                                            contentDescription = S.t(lang, "Print Barcode", "बारकोड प्रिंट"),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            isNewItem = false
                                            editingItem = item
                                        }
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = S.t(lang, "Edit", "संपादित करें"))
                                    }
                                    IconButton(onClick = { onDeleteItem(item.itemId) }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = S.t(lang, "Delete", "हटाएँ"),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            val sourceLabel = buildString {
                                append(S.buyingSource(lang, item.buyingFromSource))
                                if (item.buyingFromPartyName.isNotBlank()) {
                                    append(" — ${item.buyingFromPartyName}")
                                }
                            }
                            Text(
                                text = "${S.t(lang, "Buying From", "खरीदी स्रोत")}: $sourceLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                StatusBadge(
                                    text = if (item.isPurchaseWithGst) {
                                        S.t(lang, "Purchase GST: ${item.purchaseGstRatePercent}%", "खरीदी GST: ${item.purchaseGstRatePercent}%")
                                    } else {
                                        S.t(lang, "Purchase: Non-GST", "खरीदी: बिना GST")
                                    },
                                    tone = if (item.isPurchaseWithGst) BadgeTone.INFO else BadgeTone.NEUTRAL
                                )
                                StatusBadge(
                                    text = if (item.unit.isWeighingScaleUnit) {
                                        S.t(lang, "Weighing Scale • Staff Buy Editable", "तौल काँटा • स्टाफ खरीदी दर संपादन योग्य")
                                    } else {
                                        S.t(lang, "Non-Scale • Staff Buy Locked", "नॉन-स्केल • स्टाफ खरीदी दर लॉक")
                                    },
                                    tone = if (item.unit.isWeighingScaleUnit) BadgeTone.WARNING else BadgeTone.NEUTRAL
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${S.t(lang, "Sell Rate", "बिक्री दर")}: ${S.formatCurrency(item.sellingPrice)}/${item.unit.code}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = AyamMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${S.t(lang, "Buy Rate", "खरीदी दर")}: ${S.formatCurrency(item.buyingRate)} • ${S.t(lang, "Sold", "बिका")}: ${item.soldCount}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = AyamMonoFontFamily,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isLow) {
                                        StatusBadge(
                                            text = "${S.t(lang, "LOW", "कम")}: ${"%.1f".format(item.stockQty)} ${item.unit.code}",
                                            tone = BadgeTone.DANGER
                                        )
                                    } else {
                                        StatusBadge(
                                            text = "${S.t(lang, "Stock", "स्टॉक")}: ${"%.1f".format(item.stockQty)} ${item.unit.code}",
                                            tone = BadgeTone.SUCCESS
                                        )
                                    }
                                    MeasureUnitSelectorChip(
                                        lang = lang,
                                        selectedUnit = item.unit,
                                        onUnitSelected = { newUnit ->
                                            if (newUnit != item.unit) {
                                                onSaveItem(item.copy(unitName = newUnit.name), false)
                                            }
                                        },
                                        testTagPrefix = "admin_inv_unit_${item.itemId}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingItem?.let { item ->
        InventoryEditorDialog(
            lang = lang,
            initial = item,
            isNew = isNewItem,
            inventory = inventory,
            users = users,
            onDismiss = { editingItem = null },
            onSave = { updated ->
                onSaveItem(updated, isNewItem)
                editingItem = null
            }
        )
    }

    if (showLowStockReportDialog) {
        LowStockPrintableDialog(
            lang = lang,
            inventory = inventory,
            printSettings = printSettings,
            onDismiss = { showLowStockReportDialog = false }
        )
    }

    barcodePrintItem?.let { item ->
        var copiesText by remember(item.itemId) { mutableStateOf("1") }
        val activePrinterLabel = printSettings.barcodePrinterName.ifBlank { S.t(lang, "System Default", "सिस्टम डिफ़ॉल्ट") }
        AlertDialog(
            onDismissRequest = { barcodePrintItem = null },
            title = {
                Text(S.t(lang, "Print Barcode Labels", "बारकोड लेबल प्रिंट करें"))
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${if (lang == AppLang.HI) item.nameHi else item.nameEn} (${item.itemId})",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${S.t(lang, "Barcode", "बारकोड")}: ${item.barcode}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = AyamMonoFontFamily
                    )
                    Text(
                        text = "${S.t(lang, "Machine", "मशीन")}: $activePrinterLabel\n${S.t(lang, "Page Size", "पेज आकार")}: ${S.pageSize(lang, printSettings.barcodePageSize)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = copiesText,
                        onValueChange = { raw -> copiesText = raw.filter { it.isDigit() }.take(3) },
                        label = { Text(S.t(lang, "Number of Label Copies", "लेबल प्रतियों की संख्या")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_inv_barcode_copies_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val copies = (copiesText.toIntOrNull() ?: 1).coerceIn(1, 100)
                        onPrintItemBarcode(item, copies)
                        barcodePrintItem = null
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_inv_barcode_confirm_btn")
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "Print Labels", "लेबल प्रिंट करें"))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { barcodePrintItem = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(S.t(lang, "Cancel", "रद्द"))
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InventoryEditorDialog(
    lang: AppLang,
    initial: InventoryItemEntity,
    isNew: Boolean,
    inventory: List<InventoryItemEntity>,
    users: List<UserEntity>,
    onDismiss: () -> Unit,
    onSave: (InventoryItemEntity) -> Unit
) {
    var nameEn by remember { mutableStateOf(initial.nameEn) }
    var nameHi by remember { mutableStateOf(initial.nameHi) }
    var barcode by remember {
        mutableStateOf(
            initial.barcode.ifBlank { "890${System.currentTimeMillis().toString().takeLast(10).padStart(10, '0')}" }
        )
    }
    var category by remember { mutableStateOf(initial.category) }
    var unit by remember { mutableStateOf(initial.unit) }
    var buyingFromSource by remember { mutableStateOf(initial.buyingFromSource) }
    var buyingFromPartyName by remember { mutableStateOf(initial.buyingFromPartyName) }
    var purchaseWithGst by remember { mutableStateOf(initial.purchaseWithGst) }
    var purchaseGstRate by remember {
        mutableStateOf(
            if (initial.purchaseGstRatePercent > 0.0) initial.purchaseGstRatePercent.toString() else "5"
        )
    }
    var sellPrice by remember { mutableStateOf(if (initial.sellingPrice > 0) initial.sellingPrice.toString() else "") }
    var buyRate by remember { mutableStateOf(if (initial.buyingRate > 0) initial.buyingRate.toString() else "") }
    var stockQty by remember { mutableStateOf(if (initial.stockQty > 0) initial.stockQty.toString() else "") }
    var lowThreshold by remember { mutableStateOf(initial.lowStockThreshold.toString()) }
    var isFixedPrice by remember { mutableStateOf(initial.isFixedPrice) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isNew) S.t(lang, "Add Inventory Item", "नया इन्वेंटरी आइटम जोड़ें")
                else S.t(lang, "Edit ${initial.itemId}", "${initial.itemId} संपादित करें")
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
                val jointItemOptions = remember(inventory, lang) {
                    inventory.map { inv ->
                        SearchableDropdownOption<InventoryItemEntity?>(
                            value = inv,
                            primaryLabel = if (lang == AppLang.HI && inv.nameHi.isNotBlank()) inv.nameHi else inv.nameEn,
                            secondaryLabel = "${inv.itemId} • ${S.category(lang, inv.category)} • ${S.formatCurrency(inv.sellingPrice)}/${inv.unit.code}",
                            searchKeywords = "${inv.itemId} ${inv.barcode} ${inv.nameEn} ${inv.nameHi} ${inv.category.labelEn}",
                            testTag = "admin_editor_pick_item_${inv.itemId}"
                        )
                    }
                }
                if (jointItemOptions.isNotEmpty()) {
                    SearchableDropdownField<InventoryItemEntity?>(
                        lang = lang,
                        label = S.t(lang, "Search Joint Inventory Item (Optional)", "संयुक्त इन्वेंटरी से आइटम चुनें (वैकल्पिक)"),
                        selectedLabel = if (nameEn.isNotBlank()) nameEn else S.t(lang, "Tap to search catalog or type new below", "कैटलॉग खोजें या नीचे नया नाम लिखें"),
                        options = jointItemOptions,
                        selectedValue = inventory.firstOrNull { it.nameEn.equals(nameEn.trim(), ignoreCase = true) },
                        onSelect = { picked ->
                            if (picked != null) {
                                nameEn = picked.nameEn
                                nameHi = picked.nameHi
                                category = picked.category
                                unit = picked.unit
                                buyingFromSource = picked.buyingFromSource
                                buyingFromPartyName = picked.buyingFromPartyName
                                sellPrice = if (picked.sellingPrice > 0) picked.sellingPrice.toString() else ""
                                buyRate = if (picked.buyingRate > 0) picked.buyingRate.toString() else ""
                                purchaseWithGst = picked.purchaseWithGst
                                purchaseGstRate = if (picked.purchaseGstRatePercent > 0) picked.purchaseGstRatePercent.toString() else "5"
                                lowThreshold = picked.lowStockThreshold.toString()
                                isFixedPrice = picked.isFixedPrice
                            }
                        },
                        leadingIcon = Icons.Default.Search,
                        searchPlaceholder = S.t(lang, "Search Item Name, ID or Barcode...", "आइटम नाम, ID या बारकोड खोजें..."),
                        testTagPrefix = "admin_editor_item_search_dropdown"
                    )
                }
                OutlinedTextField(
                    value = nameEn,
                    onValueChange = { nameEn = it },
                    label = { Text(S.t(lang, "Item Name (English)", "आइटम नाम (English)")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_editor_name_en")
                )
                OutlinedTextField(
                    value = nameHi,
                    onValueChange = { nameHi = it },
                    label = { Text(S.t(lang, "Item Name (Hindi)", "आइटम नाम (हिन्दी)")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_editor_name_hi")
                )
                OutlinedTextField(
                    value = barcode,
                    onValueChange = { barcode = it },
                    label = { Text(S.t(lang, "Barcode (Auto Generated)", "बारकोड (स्वतः जनरेट)")) },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                barcode = "890${System.currentTimeMillis().toString().takeLast(10).padStart(10, '0')}"
                            }
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = S.t(lang, "Regenerate Barcode", "नया बारकोड बनाएँ")
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                CategorySearchableDropdown(
                    lang = lang,
                    selectedCategory = category,
                    onCategorySelected = { category = it },
                    testTagPrefix = "admin_editor_category_dropdown"
                )
                MeasureUnitSearchableDropdown(
                    lang = lang,
                    selectedUnit = unit,
                    onUnitSelected = { unit = it },
                    testTagPrefix = "admin_editor_unit_dropdown"
                )
                val buyingSourceOptions = remember(lang) {
                    BuyingFromSource.entries.map { src ->
                        SearchableDropdownOption(
                            value = src,
                            primaryLabel = S.buyingSource(lang, src),
                            secondaryLabel = if (lang == AppLang.HI) src.labelEn else src.labelHi,
                            searchKeywords = "${src.name} ${src.labelEn} ${src.labelHi}",
                            testTag = "admin_editor_source_${src.name}"
                        )
                    }
                }
                SearchableDropdownField(
                    lang = lang,
                    label = S.t(lang, "Buying From (Vendor / Farmer / Customer)", "खरीदी स्रोत (विक्रेता / किसान / ग्राहक)"),
                    selectedLabel = S.buyingSource(lang, buyingFromSource),
                    options = buyingSourceOptions,
                    selectedValue = buyingFromSource,
                    onSelect = { buyingFromSource = it },
                    leadingIcon = Icons.Default.Inventory2,
                    searchPlaceholder = S.t(lang, "Search Source (Vendor, Farmer, Customer)...", "खरीदी स्रोत खोजें..."),
                    testTagPrefix = "admin_editor_source_dropdown"
                )
                val buyingPartyUsers = remember(users, lang) {
                    users
                        .filter { it.role in listOf(UserRole.VENDOR, UserRole.FARMER, UserRole.CUSTOMER) }
                        .map { u ->
                            SearchableDropdownOption<UserEntity?>(
                                value = u,
                                primaryLabel = u.name,
                                secondaryLabel = "${u.uniqueId} • ${S.role(lang, u.role)} • ${u.mobile}",
                                searchKeywords = "${u.name} ${u.uniqueId} ${u.mobile} ${u.role.name} ${S.role(lang, u.role)}",
                                testTag = "admin_editor_party_${u.uniqueId}"
                            )
                        }
                }
                if (buyingPartyUsers.isNotEmpty()) {
                    SearchableDropdownField<UserEntity?>(
                        lang = lang,
                        label = S.t(lang, "Select Buying Party (Vendor / Farmer / Customer)", "खरीदी पार्टी चुनें (विक्रेता / किसान / ग्राहक)"),
                        selectedLabel = buyingFromPartyName.ifBlank { S.t(lang, "Search registered Vendors, Farmers, Customers...", "पंजीकृत विक्रेता, किसान, ग्राहक खोजें...") },
                        options = buyingPartyUsers,
                        selectedValue = users.firstOrNull { it.name.equals(buyingFromPartyName.trim(), ignoreCase = true) },
                        onSelect = { party ->
                            if (party != null) {
                                buyingFromPartyName = party.name
                                buyingFromSource = when (party.role) {
                                    UserRole.FARMER -> BuyingFromSource.FARMER
                                    UserRole.CUSTOMER -> BuyingFromSource.CUSTOMER
                                    else -> BuyingFromSource.VENDOR
                                }
                            }
                        },
                        leadingIcon = Icons.Default.Person,
                        searchPlaceholder = S.t(lang, "Search Party Name, ID or Mobile...", "पार्टी नाम, ID या मोबाइल खोजें..."),
                        testTagPrefix = "admin_editor_party_search_dropdown"
                    )
                }
                OutlinedTextField(
                    value = buyingFromPartyName,
                    onValueChange = { buyingFromPartyName = it },
                    label = { Text(S.t(lang, "Buying Party Name (Editable)", "पार्टी का नाम (संपादन योग्य)")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_editor_party_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sellPrice,
                        onValueChange = { sellPrice = it },
                        label = { Text(S.t(lang, "Selling Rate ₹", "बिक्री दर ₹")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = buyRate,
                        onValueChange = { buyRate = it },
                        label = { Text(S.t(lang, "Purchase Rate ₹", "खरीदी दर ₹")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(S.t(lang, "Purchased With GST Tax?", "GST टैक्स के साथ खरीदा गया?"))
                    Switch(checked = purchaseWithGst, onCheckedChange = { purchaseWithGst = it })
                }
                if (purchaseWithGst) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(5.0, 12.0, 18.0, 28.0).forEach { slab ->
                            val selected = kotlin.math.abs((purchaseGstRate.toDoubleOrNull() ?: 0.0) - slab) < 0.01
                            FilterChip(
                                selected = selected,
                                onClick = { purchaseGstRate = slab.toInt().toString() },
                                label = { Text("${slab.toInt()}%") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = purchaseGstRate,
                        onValueChange = { purchaseGstRate = it },
                        label = { Text(S.t(lang, "Purchase GST Tax %", "खरीदी GST दर %")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stockQty,
                        onValueChange = { stockQty = it },
                        label = { Text(S.t(lang, "Store Stock Qty", "स्टोर स्टॉक मात्रा")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lowThreshold,
                        onValueChange = { lowThreshold = it },
                        label = { Text(S.t(lang, "Low Alert", "कम अलर्ट")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(S.t(lang, "Fixed Catalog Price (Locked for Staff)", "निश्चित मूल्य (स्टाफ के लिए लॉक)"))
                    Switch(checked = isFixedPrice, onCheckedChange = { isFixedPrice = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nameEn.isNotBlank()) {
                        val gstPct = if (purchaseWithGst) {
                            (purchaseGstRate.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
                        } else 0.0
                        onSave(
                            initial.copy(
                                nameEn = nameEn.trim(),
                                nameHi = nameHi.trim().ifBlank { nameEn.trim() },
                                barcode = barcode.trim(),
                                categoryName = category.name,
                                unitName = unit.name,
                                sellingPrice = sellPrice.toDoubleOrNull() ?: 0.0,
                                buyingRate = buyRate.toDoubleOrNull() ?: 0.0,
                                buyingFromSourceName = buyingFromSource.name,
                                buyingFromPartyName = buyingFromPartyName.trim(),
                                purchaseWithGst = purchaseWithGst,
                                purchaseGstRatePercent = gstPct,
                                stockQty = stockQty.toDoubleOrNull() ?: 0.0,
                                lowStockThreshold = lowThreshold.toDoubleOrNull() ?: 10.0,
                                fixedPrice = isFixedPrice
                            )
                        )
                    }
                }
            ) {
                Text(S.t(lang, "Save", "सेव करें"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(S.t(lang, "Cancel", "रद्द करें")) }
        }
    )
}

@Composable
private fun LowStockPrintableDialog(
    lang: AppLang,
    inventory: List<InventoryItemEntity>,
    printSettings: PrintSettings = PrintSettings(),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var draftEntries by remember(inventory) {
        mutableStateOf(LowStockReportHelper.buildDefaultEntries(inventory))
    }
    var qtyTextMap by remember(inventory) {
        mutableStateOf(
            LowStockReportHelper.buildDefaultEntries(inventory).associate { entry ->
                entry.itemId to if (entry.qty % 1.0 == 0.0) entry.qty.toInt().toString() else "%.2f".format(entry.qty)
            }
        )
    }

    val grouped = remember(draftEntries) { LowStockReportHelper.groupByCategory(draftEntries) }
    val grandTotal = remember(draftEntries) { LowStockReportHelper.grandTotal(draftEntries) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text(
                    text = S.t(lang, "Printable Low Stock Alert List (${draftEntries.size})", "प्रिंटेबल कम स्टॉक अलर्ट सूची (${draftEntries.size})"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (draftEntries.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Default.Inventory2,
                        title = S.t(lang, "All Stock Above Threshold", "सभी स्टॉक पर्याप्त हैं"),
                        subtitle = S.t(lang, "No low-stock items right now.", "इस समय कोई कम स्टॉक आइटम नहीं है।")
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        grouped.forEach { (category, catEntries) ->
                            item(key = "LOW_CAT_${category.name}") {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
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
                                            text = "${S.category(lang, category)} (${catEntries.size})",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text(
                                            text = S.formatCurrency(LowStockReportHelper.categorySubtotal(catEntries)),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontFamily = AyamMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                            items(catEntries, key = { "LOW_${it.itemId}" }) { entry ->
                                val qtyText = qtyTextMap[entry.itemId] ?: entry.qty.toString()
                                Card(
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (lang == AppLang.HI && entry.itemNameHi.isNotBlank()) entry.itemNameHi else entry.itemName,
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                                Text(
                                                    text = "${entry.itemId} • ${S.t(lang, "Stock", "स्टॉक")}: ${"%.1f".format(entry.currentStockQty)} / ${"%.1f".format(entry.threshold)} ${entry.baseUnit.code}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontFamily = AyamMonoFontFamily,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = S.formatCurrency(entry.lineTotal),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontFamily = AyamMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = qtyText,
                                                onValueChange = { raw ->
                                                    qtyTextMap = qtyTextMap + (entry.itemId to raw)
                                                    val parsed = raw.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                                                    draftEntries = draftEntries.map {
                                                        if (it.itemId == entry.itemId) it.copy(qty = parsed) else it
                                                    }
                                                },
                                                label = { Text(S.t(lang, "Order Qty", "ऑर्डर मात्रा")) },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                singleLine = true,
                                                modifier = Modifier
                                                    .weight(0.8f)
                                                    .testTag("low_stock_qty_${entry.itemId}")
                                            )
                                            Column(
                                                modifier = Modifier.weight(1.2f),
                                                horizontalAlignment = Alignment.End
                                            ) {
                                                MeasureUnitSelectorChip(
                                                    lang = lang,
                                                    selectedUnit = entry.selectedUnit,
                                                    onUnitSelected = { newUnit ->
                                                        draftEntries = draftEntries.map {
                                                            if (it.itemId == entry.itemId) it.copy(selectedUnit = newUnit) else it
                                                        }
                                                    },
                                                    testTagPrefix = "low_stock_unit_${entry.itemId}"
                                                )
                                                Text(
                                                    text = "${S.t(lang, "Rate", "दर")}: ${S.formatCurrency(entry.unitRate)}/${entry.selectedUnit.code}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontFamily = AyamMonoFontFamily,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider()
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = S.t(lang, "Grand Total Estimate", "कुल अनुमानित राशि"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = S.formatCurrency(grandTotal),
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = AyamMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (draftEntries.isNotEmpty()) {
                    FilledTonalButton(
                        onClick = { PdfPrintShareHelper.shareLowStockPdf(context, draftEntries, lang, printSettings) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("low_stock_pdf_btn")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "Save PDF", "PDF सेव"))
                    }
                    Button(
                        onClick = { PdfPrintShareHelper.printLowStockReport(context, draftEntries, lang, printSettings) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("low_stock_print_btn")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "Print", "प्रिंट"))
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("low_stock_close_btn")
            ) {
                Text(S.t(lang, "Close", "बंद करें"))
            }
        }
    )
}

