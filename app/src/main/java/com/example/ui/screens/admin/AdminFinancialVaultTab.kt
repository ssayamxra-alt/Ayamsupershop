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
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLang
import com.example.data.model.BankAccountEntity
import com.example.data.model.BankVaultConfig
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.VaultLedgerEntryEntity
import com.example.data.model.VaultMethodBreakdown
import com.example.data.model.VaultReportPeriod
import com.example.data.model.VaultSummaryCalculator
import com.example.ui.components.BadgeTone
import com.example.ui.components.DeleteInvoiceConfirmDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AyamMonoFontFamily
import com.example.ui.theme.StatusDangerText
import com.example.ui.theme.StatusSuccessText
import com.example.util.S
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FinancialVaultTab(
    lang: AppLang,
    bankConfig: BankVaultConfig,
    bankAccounts: List<BankAccountEntity>,
    transactions: List<TransactionEntity>,
    isUnlocked: Boolean,
    ledger: List<VaultLedgerEntryEntity>,
    onSetupPin: (String) -> Unit,
    onUnlockPin: (String) -> Unit,
    onLock: () -> Unit,
    onSaveBankAccount: (BankAccountEntity) -> Unit,
    onSetPrimaryBankAccount: (String) -> Unit,
    onDeleteBankAccount: (String) -> Unit,
    onViewInvoice: (TransactionEntity) -> Unit,
    onDeleteInvoice: (String) -> Unit = {},
    onUpdateEntry: (VaultLedgerEntryEntity) -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    if (!isUnlocked) {
        var pinInput by remember { mutableStateOf("") }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (!bankConfig.isPinSet)
                    S.t(lang, "Set Up 4-Digit Financial Vault PIN", "4-अंकीय फाइनेंशियल वॉल्ट PIN सेट करें")
                else
                    S.t(lang, "Unlock Bank & Financial Vault", "बैंक और फाइनेंशियल वॉल्ट अनलॉक करें"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = pinInput,
                onValueChange = { if (it.length <= 4) pinInput = it.filter { c -> c.isDigit() } },
                label = { Text(S.t(lang, "Enter 4-Digit PIN", "4-अंकीय PIN दर्ज करें")) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .testTag("vault_pin_input")
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    if (!bankConfig.isPinSet) onSetupPin(pinInput) else onUnlockPin(pinInput)
                },
                modifier = Modifier.testTag("vault_pin_submit")
            ) {
                Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (!bankConfig.isPinSet) S.t(lang, "Set PIN & Unlock", "PIN सेट करें") else S.t(lang, "Unlock Vault", "वॉल्ट खोलें"))
            }
        }
        return
    }

    var reportPeriod by remember { mutableStateOf(VaultReportPeriod.ALL) }
    var invoiceListTab by remember { mutableIntStateOf(0) } // 0 = Selling/Credit, 1 = Buying/Debit, 2 = Settlement Ledger
    var editingBank by remember { mutableStateOf<BankAccountEntity?>(null) }
    var showBankDialog by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<VaultLedgerEntryEntity?>(null) }
    var pendingDeleteInvoice by remember { mutableStateOf<TransactionEntity?>(null) }

    val startMs = remember(reportPeriod) {
        if (reportPeriod == VaultReportPeriod.ALL) {
            0L
        } else {
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            when (reportPeriod) {
                VaultReportPeriod.ALL -> 0L
                VaultReportPeriod.DAY -> cal.timeInMillis
                VaultReportPeriod.MONTH -> {
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                    cal.timeInMillis
                }
                VaultReportPeriod.YEAR -> {
                    cal.set(Calendar.DAY_OF_YEAR, 1)
                    cal.timeInMillis
                }
            }
        }
    }

    val summary = remember(transactions, startMs) {
        VaultSummaryCalculator.compute(transactions, startMs)
    }
    val periodLedger = remember(ledger, startMs) {
        if (startMs <= 0L) ledger else ledger.filter { it.createdAtMillis >= startMs }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 6.dp, 16.dp, 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header + Lock Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = S.t(lang, "Bank & Financial Vault", "बैंक और फाइनेंशियल वॉल्ट"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(onClick = onLock) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "Lock", "लॉक"))
                }
            }
        }

        // Multiple Bank Accounts List Card
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = S.t(lang, "Bank Accounts (${bankAccounts.size})", "बैंक खाते (${bankAccounts.size})"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = {
                                editingBank = BankAccountEntity(primary = bankAccounts.isEmpty())
                                showBankDialog = true
                            },
                            modifier = Modifier.testTag("vault_add_bank_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(S.t(lang, "Add Bank", "बैंक जोड़ें"))
                        }
                    }

                    if (bankAccounts.isEmpty()) {
                        if (bankConfig.accountNumber.isNotBlank()) {
                            Text(
                                text = S.t(
                                    lang,
                                    "Legacy Bank: A/C ${bankConfig.accountNumber} (${bankConfig.ifscCode}) • Tap Add Bank to save into multi-bank list.",
                                    "सहेजा गया बैंक: A/C ${bankConfig.accountNumber} (${bankConfig.ifscCode}) • मल्टी-बैंक सूची में जोड़ने के लिए 'बैंक जोड़ें' दबाएँ।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = S.t(
                                    lang,
                                    "No bank accounts added yet. Tap Add Bank to save Bank Name, Account No, Holder Name, IFSC, Mobile & UPI ID.",
                                    "अभी कोई बैंक खाता नहीं जोड़ा गया है। बैंक नाम, खाता नंबर, खाताधारक, IFSC, मोबाइल और UPI ID जोड़ने के लिए 'बैंक जोड़ें' दबाएँ।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        bankAccounts.forEachIndexed { idx, bank ->
                            if (idx > 0) HorizontalDivider()
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = bank.bankName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (bank.isPrimary) {
                                            StatusBadge(S.t(lang, "Primary", "मुख्य"), BadgeTone.SUCCESS)
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (!bank.isPrimary) {
                                            TextButton(onClick = { onSetPrimaryBankAccount(bank.bankId) }) {
                                                Text(S.t(lang, "Set Primary", "मुख्य बनाएँ"))
                                            }
                                        }
                                        IconButton(onClick = {
                                            editingBank = bank
                                            showBankDialog = true
                                        }) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = S.t(lang, "Edit Bank", "बैंक संपादित"),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(onClick = { onDeleteBankAccount(bank.bankId) }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = S.t(lang, "Delete Bank", "बैंक हटाएँ"),
                                                modifier = Modifier.size(18.dp),
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${S.t(lang, "A/C No", "खाता नं.")}: ${bank.accountNumber}  •  IFSC: ${bank.ifscCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = AyamMonoFontFamily
                                )
                                Text(
                                    text = "${S.t(lang, "Holder", "धारक")}: ${bank.accountHolderName}  •  ${S.t(lang, "Mob", "मोबाइल")}: ${bank.linkedMobile.ifBlank { "-" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (bank.upiId.isNotBlank()) {
                                    Text(
                                        text = "UPI ID: ${bank.upiId}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = AyamMonoFontFamily,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Report Period Filter Chips
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VaultReportPeriod.entries.forEach { period ->
                    FilterChip(
                        selected = reportPeriod == period,
                        onClick = { reportPeriod = period },
                        label = { Text(S.t(lang, period.labelEn, period.labelHi)) }
                    )
                }
            }
        }

        // Payment Method Summary Breakdown (Cash, UPI, ATM Card) + Grand Total P&L
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = S.t(lang, "Payment Method Summary Details", "भुगतान माध्यम सारांश विवरण"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                PaymentMethodBreakdownCard(
                    lang = lang,
                    title = S.t(lang, "Cash Method (Cash / COD)", "कैश माध्यम (नकद / COD)"),
                    icon = Icons.Default.Payments,
                    breakdown = summary.cash
                )
                PaymentMethodBreakdownCard(
                    lang = lang,
                    title = S.t(lang, "UPI Method (Online UPI & QR)", "UPI माध्यम (ऑनलाइन UPI व QR)"),
                    icon = Icons.Default.QrCode2,
                    breakdown = summary.upi
                )
                PaymentMethodBreakdownCard(
                    lang = lang,
                    title = S.t(lang, "ATM Card Method", "ATM कार्ड माध्यम"),
                    icon = Icons.Default.CreditCard,
                    breakdown = summary.atmCard
                )

                // Grand Calculation Result Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = S.t(lang, "Total Calculation Result", "कुल गणना परिणाम (लाभ / हानि)"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = S.t(
                                lang,
                                "Selling = Shop POS + Home Delivery + Service Invoices  |  Buying = Farmer + Vendor Purchases",
                                "बिक्री = शॉप POS + होम डिलीवरी + सर्विस बिल  |  खरीदी = किसान + विक्रेता खरीदी बिल"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                        SummaryAmountRow(
                            label = S.t(lang, "Total Selling / Credit Amount (+)", "कुल बिक्री / क्रेडिट राशि (+)"),
                            amount = summary.totalSellingCredit,
                            color = StatusSuccessText
                        )
                        SummaryAmountRow(
                            label = S.t(lang, "Total Buying / Debit Amount (-)", "कुल खरीदी / डेबिट राशि (-)"),
                            amount = summary.totalBuyingDebit,
                            color = StatusDangerText
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                        SummaryAmountRow(
                            label = S.t(lang, "= Total Profit Amount", "= कुल लाभ राशि (Profit)"),
                            amount = summary.totalProfitAmount,
                            color = StatusSuccessText,
                            bold = true
                        )
                        SummaryAmountRow(
                            label = S.t(lang, "= Total Loss Amount", "= कुल हानि राशि (Loss)"),
                            amount = summary.totalLossAmount,
                            color = if (summary.totalLossAmount > 0) StatusDangerText else MaterialTheme.colorScheme.onSurfaceVariant,
                            bold = true
                        )
                    }
                }
            }
        }

        // Two-Category Invoices & Vault Ledger Switcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = S.t(lang, "All App Invoices (Two Categories)", "ऐप के सभी बिल (दो श्रेणियाँ)"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = invoiceListTab == 0,
                        onClick = { invoiceListTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 3),
                        modifier = Modifier.testTag("vault_tab_selling")
                    ) {
                        Text(
                            text = S.t(lang, "Credit (${summary.sellingInvoices.size})", "बिक्री (${summary.sellingInvoices.size})"),
                            maxLines = 1
                        )
                    }
                    SegmentedButton(
                        selected = invoiceListTab == 1,
                        onClick = { invoiceListTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 3),
                        modifier = Modifier.testTag("vault_tab_buying")
                    ) {
                        Text(
                            text = S.t(lang, "Debit (${summary.buyingInvoices.size})", "खरीदी (${summary.buyingInvoices.size})"),
                            maxLines = 1
                        )
                    }
                    SegmentedButton(
                        selected = invoiceListTab == 2,
                        onClick = { invoiceListTab = 2 },
                        shape = SegmentedButtonDefaults.itemShape(2, 3),
                        modifier = Modifier.testTag("vault_tab_ledger")
                    ) {
                        Text(
                            text = S.t(lang, "Ledger (${periodLedger.size})", "खाता (${periodLedger.size})"),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        when (invoiceListTab) {
            0 -> {
                if (summary.sellingInvoices.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            title = S.t(lang, "No Selling / Credit Invoices", "कोई बिक्री / क्रेडिट बिल नहीं"),
                            subtitle = S.t(
                                lang,
                                "Shop POS, Home Delivery, and Service invoices will appear here.",
                                "शॉप POS, होम डिलीवरी और सर्विस के बिल यहाँ दिखेंगे।"
                            )
                        )
                    }
                } else {
                    items(summary.sellingInvoices, key = { "SELL-${it.invoiceNo}" }) { tx ->
                        VaultInvoiceRowCard(
                            lang = lang,
                            tx = tx,
                            isCredit = true,
                            onViewInvoice = { onViewInvoice(tx) },
                            onDeleteInvoice = { pendingDeleteInvoice = tx }
                        )
                    }
                }
            }

            1 -> {
                if (summary.buyingInvoices.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            title = S.t(lang, "No Buying / Debit Invoices", "कोई खरीदी / डेबिट बिल नहीं"),
                            subtitle = S.t(
                                lang,
                                "Farmer grain purchases and Vendor purchase invoices will appear here.",
                                "किसान अनाज खरीदी और विक्रेता खरीदी के बिल यहाँ दिखेंगे।"
                            )
                        )
                    }
                } else {
                    items(summary.buyingInvoices, key = { "BUY-${it.invoiceNo}" }) { tx ->
                        VaultInvoiceRowCard(
                            lang = lang,
                            tx = tx,
                            isCredit = false,
                            onViewInvoice = { onViewInvoice(tx) },
                            onDeleteInvoice = { pendingDeleteInvoice = tx }
                        )
                    }
                }
            }

            else -> {
                if (periodLedger.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.AccountBalance,
                            title = S.t(lang, "No Vault Ledger Entries", "कोई वॉल्ट खाता प्रविष्टि नहीं"),
                            subtitle = S.t(
                                lang,
                                "Settled transactions automatically record here.",
                                "सभी भुगतान प्रविष्टियाँ यहाँ स्वचालित सहेजी जाती हैं।"
                            )
                        )
                    }
                } else {
                    items(periodLedger, key = { it.entryId }) { entry ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${entry.invoiceNo} • ${S.payment(lang, entry.paymentMode)}",
                                        fontFamily = AyamMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(entry.description, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        entry.settledToAccount,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${if (entry.isCredit) "+" else "-"}${S.formatCurrency(entry.amount)}",
                                        fontFamily = AyamMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (entry.isCredit) StatusSuccessText else StatusDangerText
                                    )
                                    Row {
                                        IconButton(onClick = { editingEntry = entry }) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = S.t(lang, "Edit", "संपादित"),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(onClick = { onDeleteEntry(entry.entryId) }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = S.t(lang, "Delete", "हटाएँ"),
                                                modifier = Modifier.size(18.dp),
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
        }
    }

    if (showBankDialog && editingBank != null) {
        val current = editingBank!!
        BankAccountEditorDialog(
            lang = lang,
            initial = current,
            onDismiss = { showBankDialog = false },
            onSave = { updated ->
                onSaveBankAccount(updated)
                showBankDialog = false
            }
        )
    }

    editingEntry?.let { entry ->
        var amt by remember { mutableStateOf(entry.amount.toString()) }
        var desc by remember { mutableStateOf(entry.description) }
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            title = { Text(S.t(lang, "Edit Vault Entry", "वॉल्ट प्रविष्टि संपादित")) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .imePadding(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = amt,
                        onValueChange = { amt = it },
                        label = { Text(S.t(lang, "Amount ₹", "राशि ₹")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text(S.t(lang, "Description", "विवरण")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateEntry(entry.copy(amount = amt.toDoubleOrNull() ?: entry.amount, description = desc))
                    editingEntry = null
                }) { Text(S.t(lang, "Save", "सेव")) }
            },
            dismissButton = {
                TextButton(onClick = { editingEntry = null }) { Text(S.t(lang, "Cancel", "रद्द")) }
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
private fun PaymentMethodBreakdownCard(
    lang: AppLang,
    title: String,
    icon: ImageVector,
    breakdown: VaultMethodBreakdown
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(S.t(lang, "Selling / Credit", "बिक्री / क्रेडिट"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        S.formatCurrency(breakdown.sellingAmount),
                        fontFamily = AyamMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = StatusSuccessText
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(S.t(lang, "Buying / Debit", "खरीदी / डेबिट"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        S.formatCurrency(breakdown.buyingAmount),
                        fontFamily = AyamMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = StatusDangerText
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(S.t(lang, "Profit Amount", "लाभ राशि"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        S.formatCurrency(breakdown.profitAmount),
                        fontFamily = AyamMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = StatusSuccessText
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(S.t(lang, "Loss Amount", "हानि राशि"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        S.formatCurrency(breakdown.lossAmount),
                        fontFamily = AyamMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (breakdown.lossAmount > 0) StatusDangerText else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryAmountRow(
    label: String,
    amount: Double,
    color: androidx.compose.ui.graphics.Color,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = S.formatCurrency(amount),
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontFamily = AyamMonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun VaultInvoiceRowCard(
    lang: AppLang,
    tx: TransactionEntity,
    isCredit: Boolean,
    onViewInvoice: () -> Unit,
    onDeleteInvoice: () -> Unit
) {
    val dateStr = remember(tx.createdAtMillis) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(tx.createdAtMillis))
    }
    val sourceLabel = when (tx.type) {
        TransactionType.CUSTOMER_SELL -> S.t(lang, "Shop POS", "शॉप POS")
        TransactionType.DELIVERY_ORDER -> S.t(lang, "Home Delivery", "होम डिलीवरी")
        TransactionType.SERVICE_BILL -> S.t(lang, "Service Bill", "सर्विस बिल")
        TransactionType.FARMER_BUY -> S.t(lang, "Farmer Purchase", "किसान खरीदी")
        TransactionType.VENDOR_BUY -> S.t(lang, "Vendor Purchase", "विक्रेता खरीदी")
    }
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vault_invoice_card_${tx.invoiceNo}")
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = tx.invoiceNo,
                            fontFamily = AyamMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        StatusBadge(
                            text = sourceLabel,
                            tone = if (isCredit) BadgeTone.SUCCESS else BadgeTone.WARNING
                        )
                    }
                    Text(
                        text = "${tx.partyName} (${tx.partyId.ifBlank { "Walk-in" }})",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "${S.payment(lang, tx.paymentMode)} • $dateStr",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${if (isCredit) "+" else "-"}${S.formatCurrency(tx.totalAmount)}",
                    fontFamily = AyamMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (isCredit) StatusSuccessText else StatusDangerText
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDeleteInvoice,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("vault_invoice_delete_${tx.invoiceNo}")
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = S.t(lang, "Delete Invoice", "बिल हटाएँ"),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        S.t(lang, "Delete", "हटाएँ"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                OutlinedButton(
                    onClick = onViewInvoice,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("vault_invoice_view_${tx.invoiceNo}")
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "View", "देखें"), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun BankAccountEditorDialog(
    lang: AppLang,
    initial: BankAccountEntity,
    onDismiss: () -> Unit,
    onSave: (BankAccountEntity) -> Unit
) {
    var bankName by remember { mutableStateOf(initial.bankName) }
    var accountNo by remember { mutableStateOf(initial.accountNumber) }
    var holderName by remember { mutableStateOf(initial.accountHolderName) }
    var ifsc by remember { mutableStateOf(initial.ifscCode) }
    var mobile by remember { mutableStateOf(initial.linkedMobile) }
    var upiId by remember { mutableStateOf(initial.upiId) }
    var makePrimary by remember { mutableStateOf(initial.primary) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial.bankId.isBlank())
                    S.t(lang, "Add Bank Account", "नया बैंक खाता जोड़ें")
                else
                    S.t(lang, "Edit Bank Account", "बैंक खाता संपादित करें")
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
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text(S.t(lang, "Bank Name *", "बैंक का नाम *")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_bank_name_input")
                )
                OutlinedTextField(
                    value = accountNo,
                    onValueChange = { accountNo = it.filter { ch -> ch.isDigit() || ch == '-' } },
                    label = { Text(S.t(lang, "Account Number *", "खाता संख्या *")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_bank_acct_input")
                )
                OutlinedTextField(
                    value = holderName,
                    onValueChange = { holderName = it },
                    label = { Text(S.t(lang, "Account Holder Name *", "खाताधारक का नाम *")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_bank_holder_input")
                )
                OutlinedTextField(
                    value = ifsc,
                    onValueChange = { ifsc = it.uppercase().take(20) },
                    label = { Text(S.t(lang, "IFSC Code *", "IFSC कोड *")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_bank_ifsc_input")
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { if (it.length <= 15) mobile = it.filter { c -> c.isDigit() } },
                    label = { Text(S.t(lang, "Mobile Number", "मोबाइल नंबर")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_bank_mobile_input")
                )
                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it.trim() },
                    label = { Text(S.t(lang, "UPI ID (e.g. 9340232886@upi)", "UPI ID (जैसे 9340232886@upi)")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_bank_upi_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = S.t(lang, "Set as Primary Bank", "मुख्य सेटलमेंट बैंक बनाएँ"),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = makePrimary,
                        onCheckedChange = { makePrimary = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            bankName = bankName.trim(),
                            accountNumber = accountNo.trim(),
                            accountHolderName = holderName.trim(),
                            ifscCode = ifsc.trim().uppercase(),
                            linkedMobile = mobile.trim(),
                            upiId = upiId.trim(),
                            primary = makePrimary
                        )
                    )
                },
                modifier = Modifier.testTag("vault_bank_save_btn")
            ) {
                Text(S.t(lang, "Save", "सेव"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(S.t(lang, "Cancel", "रद्द"))
            }
        }
    )
}
