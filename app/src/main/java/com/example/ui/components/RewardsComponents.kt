package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLang
import com.example.data.model.RewardItemEntity
import com.example.data.model.RewardOptionEntity
import com.example.ui.theme.AyamMonoFontFamily
import com.example.util.S

/**
 * Cart summary row with:
 * - LEFT side: Reward Option dropdown button, and directly below it, Reward Item dropdown button.
 * - RIGHT side: Total Amount (and optional cart weight in Kg).
 *
 * Updates automatically in real time when Master Admin adds/edits/deletes options or items in CRM.
 */
@Composable
fun CartRewardDropdownsAndTotalRow(
    lang: AppLang,
    totalLabel: String,
    totalAmount: Double,
    totalKg: Double,
    rewardOptions: List<RewardOptionEntity>,
    rewardItems: List<RewardItemEntity>,
    selectedOption: RewardOptionEntity?,
    selectedItem: RewardItemEntity?,
    onSelectOption: (RewardOptionEntity?) -> Unit,
    onSelectItem: (RewardItemEntity?) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val activeOptions = remember(rewardOptions) { rewardOptions.filter { it.active } }
    val activeItems = remember(rewardItems) { rewardItems.filter { it.active } }
    var optionMenuExpanded by remember { mutableStateOf(false) }
    var itemMenuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // LEFT SIDE: Reward Option dropdown + Reward Item dropdown just below it
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box {
                Surface(
                    onClick = { optionMenuExpanded = true },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(
                        1.dp,
                        if (selectedOption != null) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("${testTagPrefix}_reward_option_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CardGiftcard,
                                contentDescription = S.t(lang, "Reward Option", "रिवॉर्ड ऑप्शन"),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = S.t(lang, "Reward Option", "रिवॉर्ड ऑप्शन"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                Text(
                                    text = selectedOption?.displayLabel
                                        ?: S.t(lang, "Select Offer", "ऑफ़र चुनें"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selectedOption != null) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = optionMenuExpanded,
                    onDismissRequest = { optionMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                S.t(lang, "None (No Reward Option)", "कोई नहीं (रिवॉर्ड हटाएँ)"),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        onClick = {
                            onSelectOption(null)
                            optionMenuExpanded = false
                        }
                    )
                    if (activeOptions.isEmpty()) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    S.t(
                                        lang,
                                        "No reward options added by Admin yet",
                                        "एडमिन ने अभी कोई रिवॉर्ड ऑप्शन नहीं जोड़ा है"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            enabled = false,
                            onClick = {}
                        )
                    } else {
                        HorizontalDivider()
                        activeOptions.forEach { opt ->
                            val eligible = opt.isEligible(totalAmount, totalKg)
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (eligible) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = opt.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            val meta = buildList {
                                                if (opt.criteriaSummary.isNotBlank()) add(opt.criteriaSummary)
                                                if (opt.rewardBenefit.isNotBlank()) add(opt.rewardBenefit)
                                            }.joinToString(" • ")
                                            if (meta.isNotBlank()) {
                                                Text(
                                                    text = meta,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                },
                                onClick = {
                                    onSelectOption(opt)
                                    optionMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Box {
                Surface(
                    onClick = { itemMenuExpanded = true },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(
                        1.dp,
                        if (selectedItem != null) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("${testTagPrefix}_reward_item_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Redeem,
                                contentDescription = S.t(lang, "Reward Items", "रिवॉर्ड आइटम्स"),
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = S.t(lang, "Reward Items", "रिवॉर्ड आइटम्स"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                Text(
                                    text = selectedItem?.displayLabel
                                        ?: S.t(lang, "Select Item", "आइटम चुनें"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selectedItem != null) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = itemMenuExpanded,
                    onDismissRequest = { itemMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                S.t(lang, "None (No Reward Item)", "कोई नहीं (आइटम हटाएँ)"),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        onClick = {
                            onSelectItem(null)
                            itemMenuExpanded = false
                        }
                    )
                    if (activeItems.isEmpty()) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    S.t(
                                        lang,
                                        "No reward items added by Admin yet",
                                        "एडमिन ने अभी कोई रिवॉर्ड आइटम नहीं जोड़ा है"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            enabled = false,
                            onClick = {}
                        )
                    } else {
                        HorizontalDivider()
                        activeItems.forEach { item ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = item.itemName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (item.note.isNotBlank()) {
                                            Text(
                                                text = item.note,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    onSelectItem(item)
                                    itemMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // RIGHT SIDE: Total Amount
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = totalLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = S.formatCurrency(totalAmount),
                style = MaterialTheme.typography.titleLarge,
                fontFamily = AyamMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (totalKg > 0.0) {
                Text(
                    text = "${"%.2f".format(totalKg)} kg",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = AyamMonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Admin CRM -> Single Reward Option editor (comma-separated `,` list).
 * Every comma-separated entry saved here appears live as a dropdown option in Staff Sell & Buying Cart.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminCrmRewardOptionsTab(
    lang: AppLang,
    rewardOptions: List<RewardOptionEntity>,
    onSaveCsv: (String) -> Unit
) {
    val existingCsv = remember(rewardOptions) {
        rewardOptions.filter { it.active }.joinToString(", ") { it.title }
    }
    var csvInput by remember(existingCsv) { mutableStateOf(existingCsv) }
    val previewList = remember(csvInput) {
        com.example.data.model.RewardCartSelectionHelper.parseCommaSeparated(csvInput)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("crm_single_reward_option_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = S.t(lang, "Reward Option (Comma Separated)", "रिवॉर्ड ऑप्शन (कॉमा , से अलग लिखें)"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = S.t(
                            lang,
                            "Enter all reward options separated by commas (,). On Save, every entry immediately updates the Reward Option dropdown in the Staff Sell & Buying Cart.",
                            "सभी रिवॉर्ड ऑप्शन कॉमा (,) लगाकर एक साथ लिखें। सेव करते ही वे सभी स्टाफ के सेल और खरीद कार्ट के ड्रॉपडाउन में तुरंत अपडेट हो जाएँगे।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = csvInput,
                        onValueChange = { csvInput = it },
                        label = {
                            Text(
                                S.t(
                                    lang,
                                    "e.g. ₹500 Offer, ₹1000 Offer, 5kg Free 100g",
                                    "जैसे: ₹500 ऑफ़र, ₹1000 ऑफ़र, 5kg पर 100g मुफ़्त"
                                )
                            )
                        },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("crm_reward_option_csv_input")
                    )
                    if (previewList.isNotEmpty()) {
                        Text(
                            text = S.t(
                                lang,
                                "Staff Dropdown Preview (${previewList.size}):",
                                "स्टाफ ड्रॉपडाउन प्रीव्यू (${previewList.size}):"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            previewList.forEach { entry ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = entry,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
                            onClick = { onSaveCsv(csvInput) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("crm_save_reward_option_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "Save Reward Option", "रिवॉर्ड ऑप्शन सेव करें"))
                        }
                        if (csvInput.isNotEmpty()) {
                            IconButton(
                                onClick = { csvInput = "" },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("crm_clear_reward_option_btn")
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = S.t(lang, "Clear", "साफ़ करें"),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Admin CRM -> Single Reward Items editor (comma-separated `,` list).
 * Every comma-separated entry saved here appears live as a dropdown item in Staff Sell & Buying Cart.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminCrmRewardItemsTab(
    lang: AppLang,
    rewardItems: List<RewardItemEntity>,
    onSaveCsv: (String) -> Unit
) {
    val existingCsv = remember(rewardItems) {
        rewardItems.filter { it.active }.joinToString(", ") { it.itemName }
    }
    var csvInput by remember(existingCsv) { mutableStateOf(existingCsv) }
    val previewList = remember(csvInput) {
        com.example.data.model.RewardCartSelectionHelper.parseCommaSeparated(csvInput)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("crm_single_reward_item_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Redeem,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = S.t(lang, "Reward Items (Comma Separated)", "रिवॉर्ड आइटम्स (कॉमा , से अलग लिखें)"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = S.t(
                            lang,
                            "Enter all reward item names separated by commas (,). On Save, every item immediately updates the Reward Items dropdown in the Staff Sell & Buying Cart.",
                            "सभी रिवॉर्ड आइटम के नाम कॉमा (,) लगाकर एक साथ लिखें। सेव करते ही वे सभी स्टाफ के सेल और खरीद कार्ट के ड्रॉपडाउन में तुरंत अपडेट हो जाएँगे।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = csvInput,
                        onValueChange = { csvInput = it },
                        label = {
                            Text(
                                S.t(
                                    lang,
                                    "e.g. Steel Spoon, Glass Set, Sugar 100g",
                                    "जैसे: स्टील चम्मच, ग्लास सेट, चीनी 100g"
                                )
                            )
                        },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("crm_reward_item_csv_input")
                    )
                    if (previewList.isNotEmpty()) {
                        Text(
                            text = S.t(
                                lang,
                                "Staff Dropdown Preview (${previewList.size}):",
                                "स्टाफ ड्रॉपडाउन प्रीव्यू (${previewList.size}):"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            previewList.forEach { entry ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = entry,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
                            onClick = { onSaveCsv(csvInput) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("crm_save_reward_item_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "Save Reward Items", "रिवॉर्ड आइटम्स सेव करें"))
                        }
                        if (csvInput.isNotEmpty()) {
                            IconButton(
                                onClick = { csvInput = "" },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("crm_clear_reward_item_btn")
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = S.t(lang, "Clear", "साफ़ करें"),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

