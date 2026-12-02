package com.example.ui.screens.admin

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AmcContractEntity
import com.example.data.model.AppLang
import com.example.data.model.BankAccountEntity
import com.example.data.model.BankVaultConfig
import com.example.data.model.BroadcastCampaign
import com.example.data.model.ConnectionStatus
import com.example.data.model.HardwareDeviceEntity
import com.example.data.model.HardwareInterface
import com.example.data.model.HardwareType
import com.example.data.model.PrintPageSize
import com.example.data.model.PrintSettings
import com.example.data.model.TransactionEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VaultLedgerEntryEntity
import com.example.ui.components.BadgeTone
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PrintPageSizeSearchableDropdown
import com.example.ui.components.SearchableDropdownField
import com.example.ui.components.SearchableDropdownOption
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AyamMonoFontFamily
import com.example.ui.theme.StatusDangerText
import com.example.ui.theme.StatusSuccessText
import com.example.util.DiscoveredSystemDevice
import com.example.util.HardwareBridge
import com.example.util.PdfPrintShareHelper
import com.example.util.S

@Composable
fun AdminBusinessSuiteScreen(
    lang: AppLang,
    amcContracts: List<AmcContractEntity>,
    users: List<UserEntity>,
    transactions: List<TransactionEntity>,
    hardwareDevices: List<HardwareDeviceEntity>,
    printSettings: PrintSettings,
    bankConfig: BankVaultConfig,
    bankAccounts: List<BankAccountEntity>,
    isVaultUnlocked: Boolean,
    vaultLedger: List<VaultLedgerEntryEntity>,
    onSaveAmc: (AmcContractEntity, Boolean) -> Unit,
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
    onViewInvoice: (TransactionEntity) -> Unit,
    onDeleteInvoice: (String) -> Unit = {},
    onUpdateVaultEntry: (VaultLedgerEntryEntity) -> Unit,
    onDeleteVaultEntry: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            SegmentedButton(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 4)
            ) { Text("AMC", maxLines = 1) }
            SegmentedButton(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 4)
            ) { Text(S.t(lang, "CRM", "प्रचार"), maxLines = 1) }
            SegmentedButton(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                shape = SegmentedButtonDefaults.itemShape(2, 4)
            ) { Text(S.t(lang, "POS HW", "मशीन"), maxLines = 1) }
            SegmentedButton(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                shape = SegmentedButtonDefaults.itemShape(3, 4)
            ) { Text(S.t(lang, "Vault", "वॉल्ट"), maxLines = 1) }
        }

        when (selectedTab) {
            0 -> AmcManagerTab(lang, amcContracts, onSaveAmc, onDeleteAmc)
            1 -> WhatsAppCrmTab(lang, users)
            2 -> HardwareManagerTab(
                lang = lang,
                devices = hardwareDevices,
                printSettings = printSettings,
                onSaveDevice = onSaveHardware,
                onToggleDevice = onToggleHardware,
                onDeleteDevice = onDeleteHardware,
                onSavePrintSettings = onSavePrintSettings
            )
            3 -> FinancialVaultTab(
                lang = lang,
                bankConfig = bankConfig,
                bankAccounts = bankAccounts,
                transactions = transactions,
                isUnlocked = isVaultUnlocked,
                ledger = vaultLedger,
                onSetupPin = onSetupVaultPin,
                onUnlockPin = onUnlockVaultPin,
                onLock = onLockVault,
                onSaveBankAccount = onSaveBankAccount,
                onSetPrimaryBankAccount = onSetPrimaryBankAccount,
                onDeleteBankAccount = onDeleteBankAccount,
                onViewInvoice = onViewInvoice,
                onDeleteInvoice = onDeleteInvoice,
                onUpdateEntry = onUpdateVaultEntry,
                onDeleteEntry = onDeleteVaultEntry
            )
        }
    }
}

@Composable
private fun AmcManagerTab(
    lang: AppLang,
    contracts: List<AmcContractEntity>,
    onSave: (AmcContractEntity, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    var editing by remember { mutableStateOf<AmcContractEntity?>(null) }
    var isNew by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 6.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = S.t(lang, "AMC Contract Management", "AMC अनुबंध प्रबंधन"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = {
                        isNew = true
                        editing = AmcContractEntity(
                            contractId = "",
                            customerId = "",
                            customerName = "",
                            customerMobile = "",
                            equipmentOrService = "",
                            startDate = "2026-11-28",
                            endDate = "2027-11-27",
                            contractValue = 1500.0
                        )
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "Add AMC", "AMC जोड़ें"))
                }
            }
        }

        if (contracts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Description,
                    title = S.t(lang, "No AMC Contracts Yet", "कोई AMC अनुबंध नहीं"),
                    subtitle = S.t(lang, "Add Annual Maintenance Contracts for regular service customers.", "नियमित ग्राहकों के लिए वार्षिक रखरखाव अनुबंध जोड़ें।")
                )
            }
        } else {
            items(contracts, key = { it.contractId }) { c ->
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
                                    text = "${c.contractId} • ${c.customerName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${c.equipmentOrService} • ${c.customerMobile}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "${c.startDate} → ${c.endDate} | ${S.formatCurrency(c.contractValue)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = AyamMonoFontFamily,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row {
                                IconButton(onClick = {
                                    isNew = false
                                    editing = c
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = S.t(lang, "Edit", "संपादित"))
                                }
                                IconButton(onClick = { onDelete(c.contractId) }) {
                                    Icon(Icons.Default.Delete, contentDescription = S.t(lang, "Delete", "हटाएँ"), tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { c ->
        var custName by remember { mutableStateOf(c.customerName) }
        var custMobile by remember { mutableStateOf(c.customerMobile) }
        var equip by remember { mutableStateOf(c.equipmentOrService) }
        var start by remember { mutableStateOf(c.startDate) }
        var end by remember { mutableStateOf(c.endDate) }
        var valueStr by remember { mutableStateOf(c.contractValue.toString()) }
        var notes by remember { mutableStateOf(c.notes) }

        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(if (isNew) S.t(lang, "New AMC Contract", "नया AMC अनुबंध") else S.t(lang, "Edit ${c.contractId}", "${c.contractId} संपादित")) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .imePadding(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = custName, onValueChange = { custName = it }, label = { Text(S.t(lang, "Customer Name", "ग्राहक नाम")) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = custMobile, onValueChange = { custMobile = it }, label = { Text(S.t(lang, "Mobile", "मोबाइल")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = equip, onValueChange = { equip = it }, label = { Text(S.t(lang, "Equipment / Service Covered", "उपकरण / सेवा")) }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text(S.t(lang, "Start", "प्रारंभ")) }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text(S.t(lang, "End", "समाप्ति")) }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = valueStr, onValueChange = { valueStr = it }, label = { Text(S.t(lang, "Value ₹", "राशि ₹")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(S.t(lang, "Notes", "विवरण")) }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (custName.isNotBlank() && equip.isNotBlank()) {
                        onSave(
                            c.copy(
                                customerName = custName.trim(),
                                customerMobile = custMobile.trim(),
                                equipmentOrService = equip.trim(),
                                startDate = start.trim(),
                                endDate = end.trim(),
                                contractValue = valueStr.toDoubleOrNull() ?: 0.0,
                                notes = notes.trim()
                            ),
                            isNew
                        )
                        editing = null
                    }
                }) { Text(S.t(lang, "Save", "सेव करें")) }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) { Text(S.t(lang, "Cancel", "रद्द")) }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WhatsAppCrmTab(
    lang: AppLang,
    users: List<UserEntity>
) {
    val context = LocalContext.current
    val targets = remember(users) {
        users.filter { it.role in listOf(UserRole.CUSTOMER, UserRole.FARMER) && it.mobile.length >= 10 }
    }
    var campaign by remember { mutableStateOf(BroadcastCampaign.NEW_OFFERS) }
    var customMsg by remember {
        mutableStateOf(
            "Namaste from AYAM SUPER SHOP AND SERVICE CENTRE MAHULI CHAUK! Special festive & mandi offers available today. Call 9340232886."
        )
    }
    val selectedIds = remember { mutableStateListOf<String>() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 6.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = S.t(lang, "WhatsApp Broadcast CRM", "WhatsApp ब्रॉडकास्ट CRM"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BroadcastCampaign.entries.forEach { camp ->
                    FilterChip(
                        selected = campaign == camp,
                        onClick = {
                            campaign = camp
                            customMsg = when (camp) {
                                BroadcastCampaign.NEW_OFFERS -> S.t(
                                    lang,
                                    "NEW OFFERS at AYAM SUPER SHOP MAHULI CHAUK! Fresh discounts on grocery & grains. Visit or order via 9340232886.",
                                    "अयम सुपर शॉप महुली चौक पर नए ऑफ़र! राशन और अनाज पर विशेष छूट। ऑर्डर करें: 9340232886."
                                )
                                BroadcastCampaign.NEW_ARRIVALS -> S.t(
                                    lang,
                                    "NEW ARRIVALS: Fresh stock of Wheat, Rice, Mustard Oil & Tractor Spare Parts now at AYAM SUPER SHOP MAHULI CHAUK!",
                                    "नया स्टॉक उपलब्ध: ताज़ा गेहूँ, चावल, सरसों तेल व ट्रैक्टर पार्ट्स अयम सुपर शॉप महुली चौक पर उपलब्ध हैं!"
                                )
                                BroadcastCampaign.CUSTOMER_REWARDS -> S.t(
                                    lang,
                                    "CUSTOMER REWARDS: Thank you for shopping with AYAM SUPER SHOP MAHULI CHAUK! Show your ID on next bill for reward benefits.",
                                    "ग्राहक रिवॉर्ड्स: अयम सुपर शॉप महुली चौक से खरीदारी के लिए धन्यवाद! अगले बिल पर विशेष लाभ पाएँ।"
                                )
                            }
                        },
                        label = { Text(S.t(lang, camp.labelEn, camp.labelHi)) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = customMsg,
                onValueChange = { customMsg = it },
                label = { Text(S.t(lang, "Broadcast Message", "प्रचार संदेश")) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    selectedIds.clear()
                    selectedIds.addAll(targets.map { it.uniqueId })
                }) { Text(S.t(lang, "Select All (${targets.size})", "सभी चुनें (${targets.size})")) }
                Button(
                    enabled = selectedIds.isNotEmpty(),
                    onClick = {
                        val firstMob = targets.firstOrNull { it.uniqueId in selectedIds }?.mobile ?: return@Button
                        PdfPrintShareHelper.openWhatsApp(context, firstMob, customMsg)
                    }
                ) {
                    Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "Broadcast (${selectedIds.size})", "प्रसारण (${selectedIds.size})"))
                }
            }
        }

        if (targets.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Message,
                    title = S.t(lang, "No Customer Contacts", "कोई ग्राहक संपर्क नहीं"),
                    subtitle = S.t(lang, "Registered Customers and Farmers with WhatsApp numbers appear here.", "पंजीकृत ग्राहक और किसान यहाँ दिखेंगे।")
                )
            }
        } else {
            items(targets, key = { it.uniqueId }) { u ->
                val checked = u.uniqueId in selectedIds
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { c ->
                                if (c) selectedIds.add(u.uniqueId) else selectedIds.remove(u.uniqueId)
                            }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${u.name} (${u.uniqueId})", fontWeight = FontWeight.SemiBold)
                            Text("${S.role(lang, u.role)} • ${u.mobile}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { PdfPrintShareHelper.openWhatsApp(context, u.mobile, customMsg) }) {
                            Icon(Icons.Default.Message, contentDescription = "WhatsApp", tint = Color(0xFF16A34A))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HardwareManagerTab(
    lang: AppLang,
    devices: List<HardwareDeviceEntity>,
    printSettings: PrintSettings,
    onSaveDevice: (String?, String, HardwareType, HardwareInterface, String, String, String) -> Unit,
    onToggleDevice: (HardwareDeviceEntity) -> Unit,
    onDeleteDevice: (String) -> Unit,
    onSavePrintSettings: (PrintSettings) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var showPrintSettingsDialog by remember { mutableStateOf(false) }
    var editingDevice by remember { mutableStateOf<HardwareDeviceEntity?>(null) }
    var prefillHardwareType by remember { mutableStateOf(HardwareType.WEIGHING_SCALE) }
    var prefillInterface by remember { mutableStateOf(HardwareInterface.RS232_SERIAL) }
    var prefillName by remember { mutableStateOf("") }
    var prefillSerial by remember { mutableStateOf("") }
    var prefillPort by remember { mutableStateOf("") }
    var discoveredList by remember { mutableStateOf<List<DiscoveredSystemDevice>>(emptyList()) }

    val printerDevices = remember(devices) { devices.filter { it.hardwareType.isPrinter } }

    val btLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        discoveredList = HardwareBridge.scanSystemDevices(context)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 6.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = S.t(lang, "Hardware & Print Machine Manager", "हार्डवेयर और प्रिंट मशीन मैनेजर"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = S.t(
                    lang,
                    "Add multiple Normal Paper Printers, Thermal Printers, Barcode Label Printers, Scanners & Weighing Scales via Wi-Fi/IP, Bluetooth, USB or Serial.",
                    "अनेक सामान्य पेपर प्रिंटर, थर्मल प्रिंटर, बारकोड लेबल प्रिंटर, स्कैनर व काँटा Wi-Fi/IP, ब्लूटूथ, USB या सीरियल से जोड़ें।"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        editingDevice = null
                        prefillHardwareType = HardwareType.WEIGHING_SCALE
                        prefillInterface = HardwareInterface.RS232_SERIAL
                        prefillName = ""
                        prefillSerial = "SN-${System.currentTimeMillis().toString().takeLast(5)}"
                        prefillPort = "COM1 / /dev/ttyUSB0"
                        showAddDialog = true
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("pos_hw_add_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "Add Hardware / Printer", "हार्डवेयर / प्रिंटर जोड़ें"))
                }
                FilledTonalButton(
                    onClick = {
                        editingDevice = null
                        prefillHardwareType = HardwareType.NORMAL_PAPER_PRINTER
                        prefillInterface = HardwareInterface.WIFI_NETWORK
                        prefillName = S.t(lang, "Normal Paper Printer ${printerDevices.size + 1}", "सामान्य पेपर प्रिंटर ${printerDevices.size + 1}")
                        prefillSerial = "NPP-${System.currentTimeMillis().toString().takeLast(5)}"
                        prefillPort = "192.168.1.100:9100"
                        showAddDialog = true
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("pos_hw_add_normal_printer_btn")
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "Add Normal Printer", "सामान्य प्रिंटर जोड़ें"))
                }
                FilledTonalButton(
                    onClick = { showPrintSettingsDialog = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("pos_hw_settings_btn")
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "Print Settings", "प्रिंट सेटिंग्स"))
                }
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !HardwareBridge.hasBluetoothPermission(context)) {
                            btLauncher.launch(arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN))
                        } else {
                            discoveredList = HardwareBridge.scanSystemDevices(context)
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("pos_hw_scan_btn")
                ) {
                    Icon(Icons.Default.BluetoothSearching, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "Auto-Scan BT/USB", "ऑटो-स्कैन BT/USB"))
                }
            }
        }

        // Active Bill & Barcode Print Settings Summary Card
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pos_hw_settings_summary_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = S.t(lang, "Global Print Settings", "ग्लोबल प्रिंट सेटिंग्स"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StatusBadge(
                            text = S.t(lang, "${printerDevices.size} Printers", "${printerDevices.size} प्रिंटर"),
                            tone = if (printerDevices.isNotEmpty()) BadgeTone.SUCCESS else BadgeTone.NEUTRAL
                        )
                    }
                    Text(
                        text = S.t(
                            lang,
                            "Bill Machine: ${printSettings.billPrinterName.ifBlank { "System Default Printer" }}",
                            "बिल प्रिंट मशीन: ${printSettings.billPrinterName.ifBlank { "सिस्टम डिफ़ॉल्ट प्रिंटर" }}"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = S.t(
                            lang,
                            "Bill Page Size: ${S.pageSize(lang, printSettings.billPageSize)}",
                            "बिल पेज आकार: ${S.pageSize(lang, printSettings.billPageSize)}"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = AyamMonoFontFamily
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                    Text(
                        text = S.t(
                            lang,
                            "Barcode Machine: ${printSettings.barcodePrinterName.ifBlank { "System Default Printer" }}",
                            "बारकोड प्रिंट मशीन: ${printSettings.barcodePrinterName.ifBlank { "सिस्टम डिफ़ॉल्ट प्रिंटर" }}"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = S.t(
                            lang,
                            "Barcode Page Size: ${S.pageSize(lang, printSettings.barcodePageSize)}",
                            "बारकोड पेज आकार: ${S.pageSize(lang, printSettings.barcodePageSize)}"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = AyamMonoFontFamily
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { showPrintSettingsDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("pos_hw_open_print_settings_btn")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(S.t(lang, "Change Machine & Print Page Size", "मशीन व प्रिंट पेज आकार बदलें"))
                    }
                }
            }
        }

        if (discoveredList.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(S.t(lang, "Detected System BT/USB Devices", "मिले हुए BT/USB डिवाइस"), fontWeight = FontWeight.Bold)
                        discoveredList.forEach { d ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${d.name} (${d.iface.labelEn}) • ${d.addressOrPort}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        editingDevice = null
                                        prefillName = d.name
                                        prefillHardwareType = HardwareType.THERMAL_PRINTER
                                        prefillInterface = d.iface
                                        prefillSerial = d.serialNumber
                                        prefillPort = d.addressOrPort
                                        showAddDialog = true
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) { Text(S.t(lang, "Pair", "जोड़ें")) }
                            }
                        }
                    }
                }
            }
        }

        if (devices.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Devices,
                    title = S.t(lang, "No POS Hardware Configured", "कोई POS हार्डवेयर सेट नहीं"),
                    subtitle = S.t(lang, "Add Multiple Normal Paper, Thermal or Barcode Printers, Scanners & Scales.", "एक से अधिक सामान्य पेपर, थर्मल, बारकोड प्रिंटर, स्कैनर व काँटा जोड़ें।")
                )
            }
        } else {
            items(devices, key = { it.deviceId }) { dev ->
                val tone = when (dev.status) {
                    ConnectionStatus.CONNECTED -> BadgeTone.SUCCESS
                    ConnectionStatus.STANDBY -> BadgeTone.WARNING
                    ConnectionStatus.DISCONNECTED -> BadgeTone.DANGER
                }
                val isBillActive = printSettings.billPrinterId == dev.deviceId
                val isBarcodeActive = printSettings.barcodePrinterId == dev.deviceId
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pos_hw_card_${dev.deviceId}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(dev.deviceName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${S.hwType(lang, dev.hardwareType)} • ${S.hwIface(lang, dev.connectionInterface)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "ID: ${dev.deviceId} • S/N: ${dev.machineSerialNumber} • ${dev.portOrMacAddress}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = AyamMonoFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                dev.defaultPageSize?.let { defSize ->
                                    Text(
                                        text = S.t(lang, "Default Paper: ${S.pageSize(lang, defSize)}", "डिफ़ॉल्ट पेज: ${S.pageSize(lang, defSize)}"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                StatusBadge(S.connStatus(lang, dev.status), tone)
                                if (isBillActive) {
                                    StatusBadge(S.t(lang, "Bill Printer", "बिल प्रिंटर"), BadgeTone.INFO)
                                }
                                if (isBarcodeActive) {
                                    StatusBadge(S.t(lang, "Barcode Printer", "बारकोड प्रिंटर"), BadgeTone.INFO)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onToggleDevice(dev) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (dev.status == ConnectionStatus.CONNECTED) S.t(lang, "Disconnect", "डिस्कनेक्ट") else S.t(lang, "Connect", "कनेक्ट"))
                            }
                            if (dev.hardwareType.isPrinter) {
                                OutlinedButton(
                                    onClick = {
                                        onSavePrintSettings(
                                            printSettings.copy(
                                                billPrinterId = dev.deviceId,
                                                billPrinterName = dev.deviceName,
                                                billPageSizeName = dev.defaultPageSize?.name ?: printSettings.billPageSizeName
                                            )
                                        )
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("set_bill_printer_${dev.deviceId}")
                                ) {
                                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isBillActive) S.t(lang, "Active Bill", "सक्रिय बिल") else S.t(lang, "Set Bill", "बिल सेट"))
                                }
                                OutlinedButton(
                                    onClick = {
                                        onSavePrintSettings(
                                            printSettings.copy(
                                                barcodePrinterId = dev.deviceId,
                                                barcodePrinterName = dev.deviceName,
                                                barcodePageSizeName = dev.defaultPageSize?.name ?: printSettings.barcodePageSizeName
                                            )
                                        )
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("set_barcode_printer_${dev.deviceId}")
                                ) {
                                    Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isBarcodeActive) S.t(lang, "Active Barcode", "सक्रिय बारकोड") else S.t(lang, "Set Barcode", "बारकोड सेट"))
                                }
                            }
                            IconButton(
                                onClick = {
                                    editingDevice = dev
                                    showAddDialog = true
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = S.t(lang, "Edit", "संपादित"))
                            }
                            IconButton(
                                onClick = { onDeleteDevice(dev.deviceId) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = S.t(lang, "Delete", "हटाएँ"), tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var devName by remember(editingDevice, prefillName) {
            mutableStateOf(editingDevice?.deviceName ?: prefillName)
        }
        var hwType by remember(editingDevice, prefillHardwareType) {
            mutableStateOf(editingDevice?.hardwareType ?: prefillHardwareType)
        }
        var iface by remember(editingDevice, prefillInterface) {
            mutableStateOf(editingDevice?.connectionInterface ?: prefillInterface)
        }
        var serial by remember(editingDevice, prefillSerial) {
            mutableStateOf(editingDevice?.machineSerialNumber ?: prefillSerial)
        }
        var port by remember(editingDevice, prefillPort) {
            mutableStateOf(editingDevice?.portOrMacAddress ?: prefillPort)
        }
        var defaultSize by remember(editingDevice, prefillHardwareType) {
            mutableStateOf(
                editingDevice?.defaultPageSize ?: when (editingDevice?.hardwareType ?: prefillHardwareType) {
                    HardwareType.BARCODE_PRINTER -> PrintPageSize.LABEL_50_25
                    HardwareType.THERMAL_PRINTER -> PrintPageSize.THERMAL_80MM
                    HardwareType.NORMAL_PAPER_PRINTER -> PrintPageSize.PAPER_A4
                    else -> PrintPageSize.PAPER_A4
                }
            )
        }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    if (editingDevice != null) S.t(lang, "Edit ${editingDevice!!.deviceName}", "${editingDevice!!.deviceName} संपादित")
                    else S.t(lang, "Add / Configure POS Hardware", "नया POS हार्डवेयर / प्रिंटर जोड़ें")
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
                        value = devName,
                        onValueChange = { devName = it },
                        label = { Text(S.t(lang, "Device / Printer Name", "डिवाइस / प्रिंटर नाम")) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hw_dialog_name_input")
                    )
                    Text(S.t(lang, "Hardware Type", "हार्डवेयर प्रकार"), style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HardwareType.entries.forEach { t ->
                            FilterChip(
                                selected = hwType == t,
                                onClick = {
                                    hwType = t
                                    if (editingDevice == null) {
                                        defaultSize = when (t) {
                                            HardwareType.BARCODE_PRINTER -> PrintPageSize.LABEL_50_25
                                            HardwareType.THERMAL_PRINTER -> PrintPageSize.THERMAL_80MM
                                            HardwareType.NORMAL_PAPER_PRINTER -> PrintPageSize.PAPER_A4
                                            else -> defaultSize
                                        }
                                        if (t == HardwareType.NORMAL_PAPER_PRINTER && iface == HardwareInterface.RS232_SERIAL) {
                                            iface = HardwareInterface.WIFI_NETWORK
                                            port = "192.168.1.100:9100"
                                        }
                                    }
                                },
                                label = { Text(S.hwType(lang, t)) },
                                modifier = Modifier.testTag("hw_type_chip_${t.name}")
                            )
                        }
                    }
                    Text(S.t(lang, "Interface", "इंटरफ़ेस"), style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HardwareInterface.entries.forEach { i ->
                            FilterChip(
                                selected = iface == i,
                                onClick = {
                                    iface = i
                                    if (editingDevice == null && prefillPort.isBlank()) {
                                        port = when (i) {
                                            HardwareInterface.WIFI_NETWORK -> "192.168.1.100:9100"
                                            HardwareInterface.USB_PORT -> "USB001"
                                            HardwareInterface.BLUETOOTH -> "00:11:22:33:44:55"
                                            HardwareInterface.RS232_SERIAL -> "COM1 / /dev/ttyUSB0"
                                        }
                                    }
                                },
                                label = { Text(S.hwIface(lang, i)) },
                                modifier = Modifier.testTag("hw_iface_chip_${i.name}")
                            )
                        }
                    }
                    if (hwType.isPrinter) {
                        PrintPageSizeSearchableDropdown(
                            lang = lang,
                            selectedSize = defaultSize,
                            onSizeSelected = { defaultSize = it },
                            label = S.t(lang, "Default Printer Page Size", "डिफ़ॉल्ट प्रिंटर पेज आकार"),
                            testTagPrefix = "hw_dialog_page_size_dropdown"
                        )
                    }
                    OutlinedTextField(
                        value = serial,
                        onValueChange = { serial = it },
                        label = { Text(S.t(lang, "Machine Serial Number", "मशीन सीरियल नंबर")) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hw_dialog_serial_input")
                    )
                    OutlinedTextField(
                        value = port,
                        onValueChange = { port = it },
                        label = { Text(S.t(lang, "IP / Port / MAC Address", "IP / पोर्ट / MAC पता")) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hw_dialog_port_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (devName.isNotBlank() && serial.isNotBlank()) {
                            val sizeName = if (hwType.isPrinter) defaultSize.name else ""
                            onSaveDevice(editingDevice?.deviceId, devName, hwType, iface, serial, port, sizeName)
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hw_dialog_save_btn")
                ) { Text(S.t(lang, "Save & Connect", "सेव व कनेक्ट")) }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(S.t(lang, "Cancel", "रद्द")) }
            }
        )
    }

    if (showPrintSettingsDialog) {
        PrintSettingsDialog(
            lang = lang,
            initialSettings = printSettings,
            printerDevices = printerDevices,
            onDismiss = { showPrintSettingsDialog = false },
            onSave = { updated ->
                onSavePrintSettings(updated)
                showPrintSettingsDialog = false
            }
        )
    }
}

@Composable
private fun PrintSettingsDialog(
    lang: AppLang,
    initialSettings: PrintSettings,
    printerDevices: List<HardwareDeviceEntity>,
    onDismiss: () -> Unit,
    onSave: (PrintSettings) -> Unit
) {
    var billPrinterId by remember(initialSettings) { mutableStateOf(initialSettings.billPrinterId) }
    var billPrinterName by remember(initialSettings) { mutableStateOf(initialSettings.billPrinterName) }
    var billPageSize by remember(initialSettings) { mutableStateOf(initialSettings.billPageSize) }

    var barcodePrinterId by remember(initialSettings) { mutableStateOf(initialSettings.barcodePrinterId) }
    var barcodePrinterName by remember(initialSettings) { mutableStateOf(initialSettings.barcodePrinterName) }
    var barcodePageSize by remember(initialSettings) { mutableStateOf(initialSettings.barcodePageSize) }

    val printerOptions = remember(printerDevices, lang) {
        buildList {
            add(
                SearchableDropdownOption(
                    value = "",
                    primaryLabel = S.t(lang, "System Default Printer", "सिस्टम डिफ़ॉल्ट प्रिंटर"),
                    secondaryLabel = S.t(lang, "Android Print Service chooser (All connected printers)", "Android प्रिंट सेवा द्वारा चुनें"),
                    searchKeywords = "default system android print",
                    testTag = "printer_opt_DEFAULT"
                )
            )
            printerDevices.forEach { dev ->
                add(
                    SearchableDropdownOption(
                        value = dev.deviceId,
                        primaryLabel = dev.deviceName,
                        secondaryLabel = "${S.hwType(lang, dev.hardwareType)} • ${S.hwIface(lang, dev.connectionInterface)} • ${dev.portOrMacAddress} (${S.connStatus(lang, dev.status)})",
                        searchKeywords = "${dev.deviceName} ${dev.deviceId} ${dev.hardwareType.labelEn} ${dev.hardwareType.labelHi} ${dev.connectionInterface.labelEn} ${dev.portOrMacAddress}",
                        testTag = "printer_opt_${dev.deviceId}"
                    )
                )
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = S.t(lang, "Bill & Barcode Print Settings", "बिल और बारकोड प्रिंट सेटिंग्स"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = S.t(
                        lang,
                        "Select your print machine and paper size. All Bills, PDFs, Low-Stock Reports & Barcodes across the app will print in these sizes.",
                        "प्रिंट मशीन और पेज आकार चुनें। पूरे ऐप में सभी बिल, PDF, कम स्टॉक सूची और बारकोड इसी आकार में प्रिंट होंगे।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = S.t(lang, "1. Bill Print Settings", "1. बिल प्रिंट सेटिंग्स"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                SearchableDropdownField(
                    lang = lang,
                    label = S.t(lang, "Bill Print Machine", "बिल प्रिंट मशीन"),
                    selectedLabel = billPrinterName.ifBlank { S.t(lang, "System Default Printer", "सिस्टम डिफ़ॉल्ट प्रिंटर") },
                    options = printerOptions,
                    selectedValue = billPrinterId,
                    onSelect = { selectedId ->
                        billPrinterId = selectedId
                        val dev = printerDevices.firstOrNull { it.deviceId == selectedId }
                        billPrinterName = dev?.deviceName ?: ""
                        dev?.defaultPageSize?.let { billPageSize = it }
                    },
                    leadingIcon = Icons.Default.Print,
                    searchPlaceholder = S.t(lang, "Search Configured Printers (Thermal, Normal Paper)...", "प्रिंटर खोजें (थर्मल, सामान्य पेपर)..."),
                    testTagPrefix = "bill_printer_dropdown"
                )

                PrintPageSizeSearchableDropdown(
                    lang = lang,
                    selectedSize = billPageSize,
                    onSizeSelected = { billPageSize = it },
                    label = S.t(lang, "Bill Print Page Size (All Sizes)", "बिल प्रिंट पेज आकार (सभी साइज)"),
                    testTagPrefix = "bill_page_size_dropdown"
                )

                HorizontalDivider()

                Text(
                    text = S.t(lang, "2. Barcode Print Settings", "2. बारकोड प्रिंट सेटिंग्स"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                SearchableDropdownField(
                    lang = lang,
                    label = S.t(lang, "Barcode Print Machine", "बारकोड प्रिंट मशीन"),
                    selectedLabel = barcodePrinterName.ifBlank { S.t(lang, "System Default Printer", "सिस्टम डिफ़ॉल्ट प्रिंटर") },
                    options = printerOptions,
                    selectedValue = barcodePrinterId,
                    onSelect = { selectedId ->
                        barcodePrinterId = selectedId
                        val dev = printerDevices.firstOrNull { it.deviceId == selectedId }
                        barcodePrinterName = dev?.deviceName ?: ""
                        dev?.defaultPageSize?.let { barcodePageSize = it }
                    },
                    leadingIcon = Icons.Default.QrCode2,
                    searchPlaceholder = S.t(lang, "Search Barcode or Normal Printers...", "बारकोड या सामान्य प्रिंटर खोजें..."),
                    testTagPrefix = "barcode_printer_dropdown"
                )

                PrintPageSizeSearchableDropdown(
                    lang = lang,
                    selectedSize = barcodePageSize,
                    onSizeSelected = { barcodePageSize = it },
                    label = S.t(lang, "Barcode Print Page Size (All Sizes)", "बारकोड प्रिंट पेज आकार (सभी साइज)"),
                    testTagPrefix = "barcode_page_size_dropdown"
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = S.t(lang, "Active Output Dimensions:", "सक्रिय प्रिंट आकार:"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Bill: ${billPageSize.widthMm}×${billPageSize.heightMm} mm (${billPageSize.widthPt}×${billPageSize.heightPt} pt)",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AyamMonoFontFamily
                        )
                        Text(
                            text = "Barcode: ${barcodePageSize.widthMm}×${barcodePageSize.heightMm} mm (${barcodePageSize.widthPt}×${barcodePageSize.heightPt} pt)",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AyamMonoFontFamily
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        PrintSettings(
                            billPrinterId = billPrinterId,
                            billPrinterName = billPrinterName,
                            billPageSizeName = billPageSize.name,
                            barcodePrinterId = barcodePrinterId,
                            barcodePrinterName = barcodePrinterName,
                            barcodePageSizeName = barcodePageSize.name
                        )
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_print_settings_btn")
            ) {
                Text(S.t(lang, "Save Settings", "सेटिंग्स सेव करें"))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(S.t(lang, "Cancel", "रद्द"))
            }
        }
    )
}
