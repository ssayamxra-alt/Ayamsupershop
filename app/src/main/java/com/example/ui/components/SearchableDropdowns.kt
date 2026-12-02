package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.filled.Print
import com.example.data.model.AppLang
import com.example.data.model.ItemCategory
import com.example.data.model.MeasureUnit
import com.example.data.model.PrintPageSize
import com.example.data.model.PrintPaperCategory
import com.example.ui.theme.AyamMonoFontFamily
import com.example.util.S

data class SearchableDropdownOption<T>(
    val value: T,
    val primaryLabel: String,
    val secondaryLabel: String = "",
    val searchKeywords: String = "",
    val testTag: String = ""
)

object SearchableDropdownFilter {
    fun <T> filter(
        options: List<SearchableDropdownOption<T>>,
        query: String
    ): List<SearchableDropdownOption<T>> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return options
        return options.filter { opt ->
            opt.primaryLabel.lowercase().contains(q) ||
                opt.secondaryLabel.lowercase().contains(q) ||
                opt.searchKeywords.lowercase().contains(q)
        }
    }
}

@Composable
fun <T> SearchableOptionPickerDialog(
    lang: AppLang,
    title: String,
    searchPlaceholder: String,
    options: List<SearchableDropdownOption<T>>,
    selectedValue: T,
    onDismiss: () -> Unit,
    onSelect: (T) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(options, query) {
        SearchableDropdownFilter.filter(options, query)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .imePadding()
                .testTag("searchable_dropdown_dialog"),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = S.t(lang, "Close", "बंद करें")
                        )
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(searchPlaceholder) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = S.t(lang, "Clear", "साफ़ करें")
                                )
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("searchable_dropdown_search_input")
                )

                HorizontalDivider()

                if (filtered.isEmpty()) {
                    Text(
                        text = S.t(
                            lang,
                            "No matching option for \"$query\"",
                            "\"$query\" के लिए कोई विकल्प नहीं मिला"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filtered) { opt ->
                            val isSelected = opt.value == selectedValue
                            Surface(
                                onClick = {
                                    onSelect(opt.value)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                border = if (isSelected) {
                                    BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                                } else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .let { mod ->
                                        if (opt.testTag.isNotBlank()) mod.testTag(opt.testTag) else mod
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = opt.primaryLabel,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        if (opt.secondaryLabel.isNotBlank()) {
                                            Text(
                                                text = opt.secondaryLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = S.t(lang, "Selected", "चयनित"),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(S.t(lang, "Close", "बंद करें"))
                    }
                }
            }
        }
    }
}

@Composable
fun <T> SearchableDropdownField(
    lang: AppLang,
    label: String,
    selectedLabel: String,
    options: List<SearchableDropdownOption<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    searchPlaceholder: String = S.t(lang, "Search option...", "विकल्प खोजें..."),
    testTagPrefix: String = "searchable_dropdown"
) {
    var showPicker by remember { mutableStateOf(false) }

    Surface(
        onClick = { showPicker = true },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag(testTagPrefix)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Column {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = selectedLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showPicker) {
        SearchableOptionPickerDialog(
            lang = lang,
            title = label,
            searchPlaceholder = searchPlaceholder,
            options = options.map { opt ->
                if (opt.testTag.isBlank()) {
                    opt.copy(testTag = "${testTagPrefix}_opt_${opt.value.toString()}")
                } else opt
            },
            selectedValue = selectedValue,
            onDismiss = { showPicker = false },
            onSelect = onSelect
        )
    }
}

@Composable
fun CategoryFilterSearchableDropdown(
    lang: AppLang,
    selectedCategory: ItemCategory?,
    onCategorySelected: (ItemCategory?) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "category_filter_dropdown"
) {
    val options = remember(lang) {
        buildList {
            add(
                SearchableDropdownOption<ItemCategory?>(
                    value = null,
                    primaryLabel = S.t(lang, "All Categories", "सभी श्रेणियाँ"),
                    secondaryLabel = S.t(lang, "Show every item category", "सभी श्रेणियों के आइटम दिखाएँ"),
                    searchKeywords = "all sabhi sab सभी category",
                    testTag = "${testTagPrefix}_ALL"
                )
            )
            ItemCategory.entries.forEach { cat ->
                add(
                    SearchableDropdownOption<ItemCategory?>(
                        value = cat,
                        primaryLabel = S.category(lang, cat),
                        secondaryLabel = if (lang == AppLang.HI) cat.labelEn else cat.labelHi,
                        searchKeywords = "${cat.name} ${cat.labelEn} ${cat.labelHi}",
                        testTag = "${testTagPrefix}_${cat.name}"
                    )
                )
            }
        }
    }

    val currentText = selectedCategory?.let { S.category(lang, it) }
        ?: S.t(lang, "All Categories", "सभी श्रेणियाँ")

    SearchableDropdownField(
        lang = lang,
        label = S.t(lang, "Filter by Category", "श्रेणी के अनुसार चुनें"),
        selectedLabel = currentText,
        options = options,
        selectedValue = selectedCategory,
        onSelect = onCategorySelected,
        leadingIcon = Icons.Default.Category,
        searchPlaceholder = S.t(lang, "Search Category (Grocery, Grains, Spare...)", "श्रेणी खोजें (किराना, अनाज, पार्ट्स...)"),
        modifier = modifier,
        testTagPrefix = testTagPrefix
    )
}

@Composable
fun CategorySearchableDropdown(
    lang: AppLang,
    selectedCategory: ItemCategory,
    onCategorySelected: (ItemCategory) -> Unit,
    modifier: Modifier = Modifier,
    label: String = S.t(lang, "Category / Item Type", "श्रेणी / आइटम प्रकार"),
    testTagPrefix: String = "category_dropdown"
) {
    val options = remember(lang) {
        ItemCategory.entries.map { cat ->
            SearchableDropdownOption(
                value = cat,
                primaryLabel = S.category(lang, cat),
                secondaryLabel = if (lang == AppLang.HI) cat.labelEn else cat.labelHi,
                searchKeywords = "${cat.name} ${cat.labelEn} ${cat.labelHi}",
                testTag = "${testTagPrefix}_${cat.name}"
            )
        }
    }
    SearchableDropdownField(
        lang = lang,
        label = label,
        selectedLabel = S.category(lang, selectedCategory),
        options = options,
        selectedValue = selectedCategory,
        onSelect = onCategorySelected,
        leadingIcon = Icons.Default.Category,
        searchPlaceholder = S.t(lang, "Search Category...", "श्रेणी खोजें..."),
        modifier = modifier,
        testTagPrefix = testTagPrefix
    )
}

private fun unitSearchAliases(unit: MeasureUnit): String = when (unit) {
    MeasureUnit.GRAM -> "g gm gms grams"
    MeasureUnit.KILOGRAMS -> "kg kgs kilo kilogram"
    MeasureUnit.QUINTAL -> "qtl quintals 100kg"
    MeasureUnit.ML -> "ml millilitre milliliter"
    MeasureUnit.LTR -> "l ltr litre liter"
    MeasureUnit.METRE -> "m mtr meter"
    MeasureUnit.KILOMETRES -> "km kms kilometer"
    MeasureUnit.PKT -> "pkt packet pack"
    MeasureUnit.PCS -> "pcs pc piece pieces"
    MeasureUnit.SET -> "set sets"
    MeasureUnit.QTY -> "qty quantity"
    MeasureUnit.HALF_DOZEN -> "half dozen 6"
    MeasureUnit.DOZEN -> "dozen doz 12"
    MeasureUnit.NO -> "no nos number"
    MeasureUnit.BUNDLE -> "bundle bdl"
}

@Composable
fun MeasureUnitSearchableDropdown(
    lang: AppLang,
    selectedUnit: MeasureUnit,
    onUnitSelected: (MeasureUnit) -> Unit,
    modifier: Modifier = Modifier,
    label: String = S.t(lang, "Measure Unit", "माप इकाई"),
    testTagPrefix: String = "unit_dropdown"
) {
    val options = remember(lang) {
        MeasureUnit.entries.map { unit ->
            SearchableDropdownOption(
                value = unit,
                primaryLabel = if (lang == AppLang.HI) "${unit.labelHi} (${unit.code})" else unit.labelEn,
                secondaryLabel = if (unit.isWeighingScaleUnit) {
                    "${unit.code} • ${S.t(lang, "Weighing Scale", "तौल काँटा")}"
                } else {
                    unit.code
                },
                searchKeywords = "${unit.name} ${unit.code} ${unit.labelEn} ${unit.labelHi} ${unitSearchAliases(unit)}",
                testTag = "${testTagPrefix}_${unit.name}"
            )
        }
    }
    SearchableDropdownField(
        lang = lang,
        label = label,
        selectedLabel = if (lang == AppLang.HI) "${selectedUnit.labelHi} (${selectedUnit.code})" else selectedUnit.code,
        options = options,
        selectedValue = selectedUnit,
        onSelect = onUnitSelected,
        leadingIcon = Icons.Default.Straighten,
        searchPlaceholder = S.t(lang, "Search Unit (kg, gram, ltr, pkt, dozen...)", "इकाई खोजें (kg, ग्राम, लीटर, दर्जन...)"),
        modifier = modifier,
        testTagPrefix = testTagPrefix
    )
}

fun buildMeasureUnitDropdownOptions(
    lang: AppLang,
    testTagPrefix: String
): List<SearchableDropdownOption<MeasureUnit>> =
    MeasureUnit.entries.map { unit ->
        SearchableDropdownOption(
            value = unit,
            primaryLabel = if (lang == AppLang.HI) "${unit.labelHi} (${unit.code})" else unit.code,
            secondaryLabel = if (unit.isWeighingScaleUnit) {
                S.t(lang, "Weighing Scale Unit", "तौल काँटा इकाई")
            } else {
                unit.labelHi
            },
            searchKeywords = "${unit.name} ${unit.code} ${unit.labelEn} ${unit.labelHi} ${unitSearchAliases(unit)}",
            testTag = "${testTagPrefix}_${unit.name}"
        )
    }

@Composable
fun MeasureUnitChipTriggerLabel(unit: MeasureUnit, lang: AppLang): String {
    return if (lang == AppLang.HI) "${unit.labelHi} (${unit.code})" else S.unit(lang, unit)
}

private fun pageSizeSearchAliases(size: PrintPageSize): String = when (size.category) {
    PrintPaperCategory.BARCODE_LABEL -> "barcode label sticker tag qr thermal mm inch"
    PrintPaperCategory.THERMAL_ROLL -> "thermal pos receipt roll bill mm inch"
    PrintPaperCategory.NORMAL_PAPER -> "normal paper bill invoice sheet a3 a4 a5 a6 b5 letter legal laser inkjet"
}

fun buildPrintPageSizeDropdownOptions(
    lang: AppLang,
    testTagPrefix: String
): List<SearchableDropdownOption<PrintPageSize>> =
    PrintPageSize.entries.map { size ->
        SearchableDropdownOption(
            value = size,
            primaryLabel = S.pageSize(lang, size),
            secondaryLabel = "${S.paperCategory(lang, size.category)} • ${size.widthMm}×${size.heightMm} mm (${size.widthPt}×${size.heightPt} pt)",
            searchKeywords = "${size.name} ${size.labelEn} ${size.labelHi} ${size.widthMm}x${size.heightMm} ${size.widthMm}mm ${size.category.labelEn} ${size.category.labelHi} ${pageSizeSearchAliases(size)}",
            testTag = "${testTagPrefix}_${size.name}"
        )
    }

@Composable
fun PrintPageSizeSearchableDropdown(
    lang: AppLang,
    selectedSize: PrintPageSize,
    onSizeSelected: (PrintPageSize) -> Unit,
    modifier: Modifier = Modifier,
    label: String = S.t(lang, "Print Page Size (Barcode to Bill)", "प्रिंट पेज आकार (बारकोड से बिल)"),
    testTagPrefix: String = "print_page_size_dropdown"
) {
    val options = remember(lang, testTagPrefix) {
        buildPrintPageSizeDropdownOptions(lang, testTagPrefix)
    }
    SearchableDropdownField(
        lang = lang,
        label = label,
        selectedLabel = S.pageSize(lang, selectedSize),
        options = options,
        selectedValue = selectedSize,
        onSelect = onSizeSelected,
        leadingIcon = Icons.Default.Print,
        searchPlaceholder = S.t(
            lang,
            "Search Page Size (50x25, Barcode, 58mm, 80mm, A4, A5, Letter...)",
            "पेज आकार खोजें (50x25, बारकोड, 58mm, 80mm, A4, A5, लेटर...)"
        ),
        modifier = modifier,
        testTagPrefix = testTagPrefix
    )
}
