package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.data.model.AppLang
import com.example.data.model.BookingCategory
import com.example.data.model.BookingStatus
import com.example.data.model.CartLineItem
import com.example.data.model.ColdStorageChamberType
import com.example.data.model.ColdStorageDateHelper
import com.example.data.model.DeliveryStatus
import com.example.data.model.GstBillingCalculator
import com.example.data.model.HomeDeliveryEntity
import com.example.data.model.InventoryItemEntity
import com.example.data.model.InvoiceRetentionHelper
import com.example.data.model.ItemCategory
import com.example.data.model.ManualServiceCartCalculator
import com.example.data.model.MeasureUnit
import com.example.data.model.PaymentMode
import com.example.data.model.PrintSettings
import com.example.data.model.ServiceBookingEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.UnitConversionHelper
import com.example.data.model.UserEntity
import com.example.data.repository.AssignmentAlertPayload
import com.example.ui.theme.ActiveDotGreen
import com.example.ui.theme.AyamMonoFontFamily
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusDangerText
import com.example.ui.theme.StatusInfoBg
import com.example.ui.theme.StatusInfoText
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusSuccessText
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningText
import com.example.util.PdfPrintShareHelper
import com.example.util.S
import com.example.util.UpiQrCodeView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyamTopAppBar(
    title: String,
    subtitle: String,
    lang: AppLang,
    onToggleLang: () -> Unit,
    user: UserEntity? = null,
    onLogout: (() -> Unit)? = null
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        ),
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (user != null) "${user.uniqueId} • $subtitle" else subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        actions = {
            Surface(
                onClick = onToggleLang,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .padding(end = 4.dp)
                    .testTag("language_toggle_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = stringResource(R.string.cd_language_toggle),
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (lang == AppLang.EN) "हिन्दी" else "ENG",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            if (onLogout != null) {
                IconButton(
                    onClick = onLogout,
                    modifier = Modifier.testTag("logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.cd_logout)
                    )
                }
            }
        }
    )
}

private object BannerBitmapCache {
    @Volatile
    var heroBanner: ImageBitmap? = null
}

@Composable
fun StoreHeroBannerCard(
    lang: AppLang,
    gstNumber: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bannerBitmap by produceState<ImageBitmap?>(
        initialValue = BannerBitmapCache.heroBanner,
        key1 = R.drawable.img_shop_hero_banner
    ) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    val res = context.resources
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeResource(res, R.drawable.img_shop_hero_banner, bounds)
                    var sample = 1
                    while ((bounds.outWidth / sample) > 960 || (bounds.outHeight / sample) > 960) {
                        sample *= 2
                    }
                    val opts = BitmapFactory.Options().apply {
                        inSampleSize = sample
                        inPreferredConfig = Bitmap.Config.RGB_565
                    }
                    BitmapFactory.decodeResource(res, R.drawable.img_shop_hero_banner, opts)
                        ?.asImageBitmap()
                        ?.also { BannerBitmapCache.heroBanner = it }
                }.getOrNull()
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            val loadedBanner = bannerBitmap
            if (loadedBanner != null) {
                Image(
                    bitmap = loadedBanner,
                    contentDescription = stringResource(R.string.cd_shop_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF0A4D3C), Color(0xFF062E22))
                            )
                        )
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC062E22),
                                Color(0x99062E22),
                                Color(0xEE042018)
                            )
                        )
                    )
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    Text(
                        text = S.businessName(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${S.businessAddress(lang)} • Mob: ${S.BUSINESS_MOBILE}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD1FAE5)
                    )
                    if (gstNumber.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = Color(0xFFF59E0B),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "GSTIN: $gstNumber",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = AyamMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1F1600),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

enum class BadgeTone { SUCCESS, WARNING, INFO, DANGER, NEUTRAL }

@Composable
fun StatusBadge(text: String, tone: BadgeTone) {
    val (bg, fg) = when (tone) {
        BadgeTone.SUCCESS -> StatusSuccessBg to StatusSuccessText
        BadgeTone.WARNING -> StatusWarningBg to StatusWarningText
        BadgeTone.INFO -> StatusInfoBg to StatusInfoText
        BadgeTone.DANGER -> StatusDangerBg to StatusDangerText
        BadgeTone.NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MeasureUnitSelectorChip(
    lang: AppLang,
    selectedUnit: MeasureUnit,
    onUnitSelected: (MeasureUnit) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "unit_picker"
) {
    var expanded by remember { mutableStateOf(false) }
    val options = remember(lang, testTagPrefix) {
        buildMeasureUnitDropdownOptions(lang, testTagPrefix)
    }
    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
            border = androidx.compose.foundation.BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag(testTagPrefix)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    text = S.unit(lang, selectedUnit),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = AyamMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = S.t(lang, "Select Measure Unit", "माप इकाई चुनें"),
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        if (expanded) {
            SearchableOptionPickerDialog(
                lang = lang,
                title = S.t(lang, "Select Measure Unit", "माप इकाई चुनें"),
                searchPlaceholder = S.t(lang, "Search Unit (kg, gram, ltr, pkt, dozen...)", "इकाई खोजें (kg, ग्राम, लीटर, दर्जन...)"),
                options = options,
                selectedValue = selectedUnit,
                onDismiss = { expanded = false },
                onSelect = onUnitSelected
            )
        }
    }
}

@Composable
fun SequentialDotBadge(rowNumber: Long, isActive: Boolean = true) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "$rowNumber",
                style = MaterialTheme.typography.labelLarge,
                fontFamily = AyamMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isActive) ActiveDotGreen else Color.Gray)
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DynamicUpiQrDialog(
    amount: Double,
    reference: String,
    lang: AppLang,
    onDismiss: () -> Unit,
    onConfirmPaid: () -> Unit
) {
    val upiUri = "upi://pay?pa=${S.BUSINESS_MOBILE}@upi&pn=AYAM%20SUPER%20SHOP&am=${"%.2f".format(amount)}&cu=INR&tn=$reference"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.QrCode2, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(S.t(lang, "Dynamic UPI QR Payment", "डायनामिक UPI QR भुगतान"))
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = S.formatCurrency(amount),
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = AyamMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                UpiQrCodeView(upiPayload = upiUri, qrSize = 175.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${S.BUSINESS_MOBILE}@upi",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = AyamMonoFontFamily
                )
                Text(
                    text = S.t(lang, "Scan with PhonePe / GPay / Paytm", "PhonePe / GPay / Paytm से स्कैन करें"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmPaid,
                modifier = Modifier.testTag("confirm_upi_qr_paid")
            ) {
                Text(S.t(lang, "Confirm Received", "भुगतान प्राप्त हुआ"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(S.t(lang, "Cancel", "रद्द करें"))
            }
        }
    )
}

@Composable
fun DeleteInvoiceConfirmDialog(
    lang: AppLang,
    tx: TransactionEntity,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = {
            Text(
                text = S.t(lang, "Delete Saved Invoice?", "सहेजा गया बिल हटाएँ?"),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${tx.invoiceNo} • ${S.txType(lang, tx.type)}",
                    fontFamily = AyamMonoFontFamily,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${tx.partyName.ifBlank { "Walk-in Party" }} • ${S.formatCurrency(tx.totalAmount)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = S.t(
                        lang,
                        "This will permanently delete this invoice from Admin History, Vault History, Ledgers & Account My History before the automatic 2-month cleanup.",
                        "यह बिल 2 माह की स्वतः समाप्ति से पहले एडमिन हिस्ट्री, वॉल्ट हिस्ट्री, खाता और अकाउंट माय हिस्ट्री से स्थायी रूप से हटा देगा।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_delete_invoice_btn")
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(S.t(lang, "Delete Invoice", "बिल हटाएँ"))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cancel_delete_invoice_btn")
            ) {
                Text(S.t(lang, "Cancel", "रद्द करें"))
            }
        }
    )
}

@Composable
fun InvoiceDetailModal(
    tx: TransactionEntity,
    gstNumber: String,
    lang: AppLang,
    showDualActions: Boolean,
    printSettings: PrintSettings = PrintSettings(),
    onDismiss: () -> Unit,
    onPrintBill: () -> Unit,
    onPrintBarcodes: () -> Unit,
    onSavePdf: () -> Unit,
    onSendWhatsApp: () -> Unit,
    onDeleteInvoice: (() -> Unit)? = null
) {
    val items = tx.items
    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(tx.createdAtMillis))
    var showDeleteConfirm by remember(tx.invoiceNo) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val isGst = tx.isGstInvoice
            val displayStoreGstin = tx.resolvedStoreGstin(gstNumber)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .heightIn(max = maxHeight * 0.90f),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isGst) {
                                    S.t(lang, "Tax Invoice & Receipt", "GST टैक्स बिल और रसीद")
                                } else {
                                    S.t(lang, "Retail Bill & Receipt", "खुदरा बिल और रसीद (बिना GST)")
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            StatusBadge(
                                text = if (isGst) {
                                    S.t(lang, "With GSTN & GST (${tx.gstRatePercent}%)", "GSTN और GST सहित (${tx.gstRatePercent}%)")
                                } else {
                                    S.t(lang, "Without GSTN & GST", "बिना GSTN और GST")
                                },
                                tone = if (isGst) BadgeTone.SUCCESS else BadgeTone.NEUTRAL
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val billPrinterLabel = printSettings.billPrinterName.ifBlank { S.t(lang, "Default Printer", "डिफ़ॉल्ट प्रिंटर") }
                            Text(
                                text = S.t(
                                    lang,
                                    "Print: $billPrinterLabel • ${S.pageSize(lang, printSettings.billPageSize)}",
                                    "प्रिंट: $billPrinterLabel • ${S.pageSize(lang, printSettings.billPageSize)}"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = S.t(lang, "Close", "बंद करें"))
                        }
                    }

                    HorizontalDivider()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {

                // Store Header
                Text(
                    text = S.businessName(lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${S.businessAddress(lang)} | Mob: ${S.BUSINESS_MOBILE}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isGst && displayStoreGstin.isNotBlank()) {
                    Text(
                        text = "Store GSTIN: $displayStoreGstin",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = AyamMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        val parsedReward = remember(tx.notes) {
                            com.example.data.model.RewardCartSelectionHelper.parseRewardNote(tx.notes)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = tx.invoiceNo,
                                fontFamily = AyamMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            StatusBadge(S.txType(lang, tx.type), BadgeTone.INFO)
                        }
                        if (parsedReward.hasAny) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("invoice_reward_summary_box")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (parsedReward.rewardOption.isNotBlank()) {
                                        Text(
                                            text = "${S.t(lang, "Reward Option", "रिवॉर्ड ऑप्शन")}: ${parsedReward.rewardOption}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (parsedReward.rewardItem.isNotBlank()) {
                                        Text(
                                            text = "${S.t(lang, "Reward Items", "रिवॉर्ड आइटम्स")}: ${parsedReward.rewardItem}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${S.t(lang, "Date", "दिनांक")}: $dateStr",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "${S.t(lang, "Party", "पार्टी")}: ${tx.partyName} (${tx.partyId}) • ${tx.partyMobile}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (isGst && tx.partyGstin.isNotBlank()) {
                            Text(
                                text = "${S.t(lang, "Party GSTIN", "पार्टी GSTIN")}: ${tx.partyGstin}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = AyamMonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "${S.t(lang, "Payment", "भुगतान")}: ${S.payment(lang, tx.paymentMode)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "${S.t(lang, "Handled By", "बिलिंग कर्ता")}: ${tx.handledByName} (${tx.handledById})",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = S.t(lang, "Itemized Summary", "वस्तु विवरण"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))

                items.forEachIndexed { idx, line ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                0.5.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${idx + 1}. ${if (lang == AppLang.HI && line.itemNameHi.isNotBlank()) line.itemNameHi else line.itemName}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${"%.2f".format(line.quantity)} ${line.unit.code} × ${S.formatCurrency(line.rate)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = AyamMonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = S.formatCurrency(line.lineTotal),
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = AyamMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (isGst) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val halfRate = tx.gstRatePercent / 2.0
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(S.t(lang, "Taxable Subtotal", "कर-योग्य उप-योग"), style = MaterialTheme.typography.bodySmall)
                                Text(S.formatCurrency(tx.subtotal), fontFamily = AyamMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("CGST (${"%.2f".format(halfRate).trimEnd('0').trimEnd('.')}%)", style = MaterialTheme.typography.bodySmall)
                                Text(S.formatCurrency(tx.cgstAmount), fontFamily = AyamMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("SGST (${"%.2f".format(halfRate).trimEnd('0').trimEnd('.')}%)", style = MaterialTheme.typography.bodySmall)
                                Text(S.formatCurrency(tx.sgstAmount), fontFamily = AyamMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(S.t(lang, "Total GST (${tx.gstRatePercent}%)", "कुल GST (${tx.gstRatePercent}%)"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(S.formatCurrency(tx.gstAmount), fontFamily = AyamMonoFontFamily, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = S.t(lang, "GRAND TOTAL", "कुल राशि"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = S.formatCurrency(tx.totalAmount),
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = AyamMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("invoice_hindi_footer")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = com.example.util.PdfPrintShareHelper.INVOICE_FOOTER_HI_LINE_1,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                        )
                        Text(
                            text = com.example.util.PdfPrintShareHelper.INVOICE_FOOTER_HI_LINE_2,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                }

                    HorizontalDivider()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onPrintBill,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("print_bill_receipt_btn")
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(S.t(lang, "Print Bill", "बिल प्रिंट"), maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = onSavePdf,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("save_pdf_btn")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(S.t(lang, "Save PDF", "PDF सेव"), maxLines = 1)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (showDualActions || items.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = onPrintBarcodes,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("print_barcode_labels_btn")
                                ) {
                                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(S.t(lang, "Barcode Labels", "बारकोड लेबल"), maxLines = 1)
                                }
                            }
                            Button(
                                onClick = onSendWhatsApp,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("send_whatsapp_invoice_btn")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(S.t(lang, "WhatsApp", "WhatsApp भेजें"), maxLines = 1)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (onDeleteInvoice != null) {
                                OutlinedButton(
                                    onClick = { showDeleteConfirm = true },
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("invoice_modal_delete_btn")
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        S.t(lang, "Delete", "हटाएँ"),
                                        color = MaterialTheme.colorScheme.error,
                                        maxLines = 1
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("invoice_modal_close_btn")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(S.t(lang, "Close", "बंद करें"), maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && onDeleteInvoice != null) {
        DeleteInvoiceConfirmDialog(
            lang = lang,
            tx = tx,
            onDismiss = { showDeleteConfirm = false },
            onConfirmDelete = {
                showDeleteConfirm = false
                onDeleteInvoice()
            }
        )
    }
}

@Composable
fun AssignmentNotificationDialog(
    payload: AssignmentAlertPayload,
    lang: AppLang,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val memberMsg = S.t(lang, payload.memberMessageEn, payload.memberMessageHi)
    val custMsg = S.t(lang, payload.customerMessageEn, payload.customerMessageHi)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(S.t(lang, payload.titleEn, payload.titleHi))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = S.t(
                        lang,
                        "${payload.referenceId} assigned to ${payload.memberName}. Send WhatsApp & Text (SMS) messages below:",
                        "${payload.referenceId} ${payload.memberName} को असाइन हुआ। नीचे WhatsApp और Text SMS भेजें:"
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = S.t(lang, "Assigned Member (${payload.memberName}):", "असाइन कर्मी (${payload.memberName}):"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { PdfPrintShareHelper.openSms(context, payload.memberMobile, memberMsg) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("alert_sms_member_btn")
                    ) {
                        Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "SMS Member", "SMS कर्मी"), maxLines = 1)
                    }
                    Button(
                        onClick = { PdfPrintShareHelper.openWhatsApp(context, payload.memberMobile, memberMsg) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("alert_wa_member_btn")
                    ) {
                        Icon(Icons.Default.Message, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "WA Member", "WA कर्मी"), maxLines = 1)
                    }
                }
                Text(
                    text = S.t(lang, "Booking Customer (${payload.customerName}):", "बुकिंग ग्राहक (${payload.customerName}):"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { PdfPrintShareHelper.openSms(context, payload.customerMobile, custMsg) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("alert_sms_customer_btn")
                    ) {
                        Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "SMS Cust", "SMS ग्राहक"), maxLines = 1)
                    }
                    Button(
                        onClick = { PdfPrintShareHelper.openWhatsApp(context, payload.customerMobile, custMsg) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("alert_wa_customer_btn")
                    ) {
                        Icon(Icons.Default.Message, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "WA Cust", "WA ग्राहक"), maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(S.t(lang, "Done", "पूर्ण"))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarDatePickerField(
    lang: AppLang,
    label: String,
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "calendar_date_field"
) {
    var showPicker by remember { mutableStateOf(false) }

    Surface(
        onClick = { showPicker = true },
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = selectedDate.ifBlank { S.t(lang, "Tap to open calendar", "कैलेंडर खोलने के लिए टैप करें") },
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = AyamMonoFontFamily,
                    color = if (selectedDate.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }

    if (showPicker) {
        val initialMillis = remember(selectedDate) {
            ColdStorageDateHelper.isoToUtcMillis(selectedDate)
                ?: ColdStorageDateHelper.isoToUtcMillis(ColdStorageDateHelper.todayIsoDate())
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onDateSelected(ColdStorageDateHelper.utcMillisToIsoDate(millis))
                        }
                        showPicker = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(S.t(lang, "Select", "चुनें"))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPicker = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(S.t(lang, "Cancel", "रद्द करें"))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColdStorageBookingModuleCard(
    lang: AppLang,
    chamberType: ColdStorageChamberType,
    onChamberSelected: (ColdStorageChamberType) -> Unit,
    commodityName: String,
    onCommodityChange: (String) -> Unit,
    qtyInput: String,
    onQtyChange: (String) -> Unit,
    measureUnit: MeasureUnit,
    onMeasureUnitSelected: (MeasureUnit) -> Unit,
    daysInput: String,
    onDaysChange: (String) -> Unit,
    inventory: List<InventoryItemEntity> = emptyList(),
    coldStorageCart: List<CartLineItem> = emptyList(),
    onColdStorageCartChange: (List<CartLineItem>) -> Unit = {},
    prefDate: String = "",
    onPrefDateChange: (String) -> Unit = {},
    exitDate: String = "",
    onExitDateChange: (String) -> Unit = {},
    testTagPrefix: String = "cold_storage"
) {
    val qty = (qtyInput.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val days = (daysInput.toIntOrNull() ?: 0).coerceAtLeast(1)
    var selectedInvNameHi by remember { mutableStateOf("") }
    var matchedFromInventory by remember { mutableStateOf(false) }

    val cartTotal = coldStorageCart.sumOf { it.lineTotal }
    val draftEstimate = if (commodityName.isNotBlank() || coldStorageCart.isEmpty()) qty * days * chamberType.ratePerDay else 0.0
    val estimatedTotal = GstBillingCalculator.round2(cartTotal + draftEstimate)

    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AcUnit,
                    contentDescription = S.t(lang, "Cold Storage", "कोल्ड स्टोरेज"),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = S.t(lang, "Cold Storage Chamber & Multi-Item Cart", "कोल्ड स्टोरेज चैंबर व मल्टी-आइटम कार्ट"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            val chamberOptions = remember(lang, testTagPrefix) {
                ColdStorageChamberType.entries.map { chamber ->
                    SearchableDropdownOption(
                        value = chamber,
                        primaryLabel = "${S.coldStorageChamber(lang, chamber)} • ₹${chamber.ratePerDay.toInt()}/day",
                        secondaryLabel = "${chamber.tempRange} • ${if (lang == AppLang.HI) chamber.labelEn else chamber.labelHi}",
                        searchKeywords = "${chamber.name} ${chamber.labelEn} ${chamber.labelHi} ${chamber.tempRange}",
                        testTag = "${testTagPrefix}_chamber_${chamber.name}"
                    )
                }
            }
            SearchableDropdownField(
                lang = lang,
                label = S.t(lang, "Select Temperature Chamber", "तापमान चैंबर चुनें"),
                selectedLabel = "${S.coldStorageChamber(lang, chamberType)} • ₹${chamberType.ratePerDay.toInt()}/day",
                options = chamberOptions,
                selectedValue = chamberType,
                onSelect = onChamberSelected,
                leadingIcon = Icons.Default.AcUnit,
                searchPlaceholder = S.t(lang, "Search Chamber (Frozen, Chilled, Seed...)", "चैंबर खोजें..."),
                testTagPrefix = "${testTagPrefix}_chamber_dropdown"
            )

            OutlinedTextField(
                value = commodityName,
                onValueChange = { next ->
                    onCommodityChange(next)
                    matchedFromInventory = false
                },
                label = {
                    Text(
                        S.t(
                            lang,
                            "Search Combined Inventory or Enter Item Name",
                            "संयुक्त इन्वेंटरी खोजें या आइटम नाम लिखें"
                        )
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (commodityName.isNotEmpty()) {
                        IconButton(onClick = {
                            onCommodityChange("")
                            matchedFromInventory = false
                        }) {
                            Icon(Icons.Default.Close, contentDescription = S.t(lang, "Clear", "साफ़ करें"))
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${testTagPrefix}_commodity_input")
            )
            if (inventory.isNotEmpty() && commodityName.isNotBlank() && !matchedFromInventory) {
                CombinedInventoryLookupSuggestions(
                    lang = lang,
                    query = commodityName,
                    inventory = inventory,
                    showBuyingRate = false,
                    testTagPrefix = "${testTagPrefix}_inv_suggest",
                    onSelectItem = { item ->
                        val pickedName = if (lang == AppLang.HI && item.nameHi.isNotBlank()) item.nameHi else item.nameEn
                        onCommodityChange(pickedName)
                        selectedInvNameHi = item.nameHi.ifBlank { item.nameEn }
                        onMeasureUnitSelected(item.unit)
                        matchedFromInventory = true
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = qtyInput,
                    onValueChange = onQtyChange,
                    label = { Text(S.t(lang, "Quantity", "मात्रा")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${testTagPrefix}_qty_input")
                )
                MeasureUnitSelectorChip(
                    lang = lang,
                    selectedUnit = measureUnit,
                    onUnitSelected = onMeasureUnitSelected,
                    testTagPrefix = "${testTagPrefix}_unit"
                )
                OutlinedTextField(
                    value = daysInput,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }
                        onDaysChange(digits)
                        val d = digits.toIntOrNull() ?: 0
                        if (d > 0) {
                            if (prefDate.isNotBlank()) {
                                val nextExit = ColdStorageDateHelper.plusDaysIso(prefDate, d)
                                if (nextExit.isNotBlank()) onExitDateChange(nextExit)
                            }
                            if (coldStorageCart.isNotEmpty()) {
                                onColdStorageCartChange(
                                    ColdStorageDateHelper.recalculateColdStorageItems(coldStorageCart, d, chamberType.ratePerDay)
                                )
                            }
                        }
                    },
                    label = { Text(S.t(lang, "Days", "दिन")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("${testTagPrefix}_days_input")
                )
            }

            if (prefDate.isNotBlank()) {
                CalendarDatePickerField(
                    lang = lang,
                    label = S.t(lang, "Preferred Entry Date (Calendar)", "पसंदीदा प्रवेश तारीख (कैलेंडर)"),
                    selectedDate = prefDate,
                    onDateSelected = { pickedPref ->
                        onPrefDateChange(pickedPref)
                        val d = ColdStorageDateHelper.calculateDaysBetween(pickedPref, exitDate)
                        if (d > 0) {
                            onDaysChange(d.toString())
                            if (coldStorageCart.isNotEmpty()) {
                                onColdStorageCartChange(
                                    ColdStorageDateHelper.recalculateColdStorageItems(coldStorageCart, d, chamberType.ratePerDay)
                                )
                            }
                        } else if ((daysInput.toIntOrNull() ?: 0) > 0) {
                            onExitDateChange(ColdStorageDateHelper.plusDaysIso(pickedPref, days))
                        }
                    },
                    testTag = "${testTagPrefix}_pref_date_picker"
                )
                CalendarDatePickerField(
                    lang = lang,
                    label = S.t(lang, "Exit Date (Auto-Calculates Total Days)", "निकासी तारीख (कुल दिन स्वतः निकलेंगे)"),
                    selectedDate = exitDate,
                    onDateSelected = { pickedExit ->
                        onExitDateChange(pickedExit)
                        val d = ColdStorageDateHelper.calculateDaysBetween(prefDate, pickedExit)
                        if (d > 0) {
                            onDaysChange(d.toString())
                            if (coldStorageCart.isNotEmpty()) {
                                onColdStorageCartChange(
                                    ColdStorageDateHelper.recalculateColdStorageItems(coldStorageCart, d, chamberType.ratePerDay)
                                )
                            }
                        }
                    },
                    testTag = "${testTagPrefix}_exit_date_picker"
                )
            }

            FilledTonalButton(
                onClick = {
                    val cleanName = commodityName.trim()
                    if (cleanName.isNotEmpty() && qty > 0.0) {
                        val safeDays = days.coerceAtLeast(1)
                        val newLine = CartLineItem(
                            itemId = "COLD-${chamberType.name.take(4)}-${coldStorageCart.size + 1}",
                            itemName = "Cold Storage: $cleanName (${chamberType.tempRange}, ${safeDays}d)",
                            itemNameHi = "कोल्ड स्टोरेज: ${selectedInvNameHi.ifBlank { cleanName }} (${chamberType.tempRange}, $safeDays दिन)",
                            unitName = measureUnit.name,
                            quantity = qty,
                            rate = GstBillingCalculator.round2(chamberType.ratePerDay * safeDays),
                            rateLocked = false,
                            manualEntry = true,
                            notes = "CS_DAYS:$safeDays|CS_RATE:${chamberType.ratePerDay}"
                        )
                        onColdStorageCartChange(coldStorageCart + newLine)
                        onCommodityChange("")
                        selectedInvNameHi = ""
                        matchedFromInventory = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("${testTagPrefix}_add_item_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(S.t(lang, "+ Add Item to Storage Cart (${coldStorageCart.size})", "+ स्टोरेज कार्ट में जोड़ें (${coldStorageCart.size})"))
            }

            if (coldStorageCart.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = S.t(lang, "Cold Storage Cart List (${coldStorageCart.size} items)", "कोल्ड स्टोरेज कार्ट सूची (${coldStorageCart.size} आइटम)"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    coldStorageCart.forEachIndexed { idx, line ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("${testTagPrefix}_cart_row_$idx")
                        ) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${idx + 1}. ${if (lang == AppLang.HI && line.itemNameHi.isNotBlank()) line.itemNameHi else line.itemName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${"%.2f".format(line.quantity)} ${line.unit.code} × ${S.formatCurrency(line.rate)} = ${S.formatCurrency(line.lineTotal)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = AyamMonoFontFamily,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = {
                                            val nextQ = (line.quantity - 1.0).coerceAtLeast(1.0)
                                            onColdStorageCartChange(
                                                coldStorageCart.mapIndexed { i, old -> if (i == idx) old.copy(quantity = nextQ) else old }
                                            )
                                        }) {
                                            Icon(Icons.Default.Remove, contentDescription = S.t(lang, "Decrease", "कम करें"), modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(onClick = {
                                            onColdStorageCartChange(
                                                coldStorageCart.mapIndexed { i, old -> if (i == idx) old.copy(quantity = old.quantity + 1.0) else old }
                                            )
                                        }) {
                                            Icon(Icons.Default.Add, contentDescription = S.t(lang, "Increase", "बढ़ाएँ"), modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(onClick = {
                                            onColdStorageCartChange(coldStorageCart.filterIndexed { i, _ -> i != idx })
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = S.t(lang, "Remove", "हटाएँ"), tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(S.t(lang, "Measure Unit", "माप इकाई"), style = MaterialTheme.typography.labelSmall)
                                    MeasureUnitSelectorChip(
                                        lang = lang,
                                        selectedUnit = line.unit,
                                        onUnitSelected = { newUnit ->
                                            onColdStorageCartChange(
                                                coldStorageCart.mapIndexed { i, old -> if (i == idx) old.copy(unitName = newUnit.name) else old }
                                            )
                                        },
                                        testTagPrefix = "${testTagPrefix}_cart_unit_$idx"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = S.t(
                            lang,
                            "Rate: ₹${chamberType.ratePerDay.toInt()}/${measureUnit.code}/day × $days d",
                            "दर: ₹${chamberType.ratePerDay.toInt()}/${measureUnit.code}/दिन × $days दिन"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${S.t(lang, "Total Est.", "कुल अनुमान")}: ${S.formatCurrency(estimatedTotal)}",
                        fontFamily = AyamMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

fun buildColdStorageBookingPayload(
    chamberType: ColdStorageChamberType,
    commodityName: String,
    qtyInput: String,
    measureUnit: MeasureUnit,
    daysInput: String,
    extraNotes: String
): Pair<String, List<CartLineItem>> {
    val qty = (qtyInput.toDoubleOrNull() ?: 0.0).coerceAtLeast(1.0)
    val days = (daysInput.toIntOrNull() ?: 0).coerceAtLeast(1)
    val cleanCommodity = commodityName.trim().ifBlank { "Farm Produce Lot" }
    val summary = buildString {
        append("Cold Storage [${chamberType.tempRange}]: $cleanCommodity • $qty ${measureUnit.code} × $days days")
        if (extraNotes.isNotBlank()) {
            append(" • Notes: ${extraNotes.trim()}")
        }
    }
    val lineItem = CartLineItem(
        itemId = "COLD-${chamberType.name.take(4)}",
        itemName = "Cold Storage: $cleanCommodity (${chamberType.tempRange}, ${days}d)",
        itemNameHi = "कोल्ड स्टोरेज: $cleanCommodity (${chamberType.tempRange}, $days दिन)",
        unitName = measureUnit.name,
        quantity = qty,
        rate = chamberType.ratePerDay * days,
        rateLocked = false,
        manualEntry = true,
        notes = "CS_DAYS:$days|CS_RATE:${chamberType.ratePerDay}"
    )
    return summary to listOf(lineItem)
}

fun buildColdStorageMultiItemBookingPayload(
    chamberType: ColdStorageChamberType,
    cartItems: List<CartLineItem>,
    commodityName: String,
    qtyInput: String,
    measureUnit: MeasureUnit,
    daysInput: String,
    prefDate: String,
    exitDate: String,
    extraNotes: String
): Triple<String, List<CartLineItem>, Int> {
    val safeDays = (daysInput.toIntOrNull() ?: 0).coerceAtLeast(1)
    val updatedCart = ColdStorageDateHelper.recalculateColdStorageItems(cartItems, safeDays, chamberType.ratePerDay)
    val combined = if (commodityName.isNotBlank() || updatedCart.isEmpty()) {
        val (_, draftList) = buildColdStorageBookingPayload(
            chamberType = chamberType,
            commodityName = commodityName,
            qtyInput = qtyInput,
            measureUnit = measureUnit,
            daysInput = safeDays.toString(),
            extraNotes = ""
        )
        updatedCart + draftList.mapIndexed { i, item ->
            item.copy(itemId = "COLD-${chamberType.name.take(4)}-${updatedCart.size + i + 1}")
        }
    } else {
        updatedCart
    }
    val summary = buildString {
        append("Cold Storage [${chamberType.tempRange}]: ${combined.size} item(s) × $safeDays days")
        if (prefDate.isNotBlank() && exitDate.isNotBlank()) {
            append(" ($prefDate → $exitDate)")
        }
        append(" — ")
        append(combined.joinToString(", ") { "${it.itemName.removePrefix("Cold Storage: ").substringBefore(" (")} (${it.quantity} ${it.unit.code})" })
        if (extraNotes.isNotBlank()) {
            append(" • Notes: ${extraNotes.trim()}")
        }
    }
    return Triple(summary, combined, safeDays)
}

private enum class MyHistoryFilter {
    ALL,
    SELLING,
    BUYING,
    GST_ONLY
}

object UserInvoiceHistoryHelper {
    fun isCreditInvoice(tx: TransactionEntity): Boolean =
        tx.type == TransactionType.CUSTOMER_SELL ||
            tx.type == TransactionType.DELIVERY_ORDER ||
            tx.type == TransactionType.SERVICE_BILL

    fun filterInvoicesForUser(
        user: UserEntity,
        transactions: List<TransactionEntity>
    ): List<TransactionEntity> {
        val cleanId = user.uniqueId.trim()
        val cleanMobile = user.mobile.filter { it.isDigit() }
        return transactions
            .filter { tx ->
                val matchPartyId = cleanId.isNotBlank() && tx.partyId.trim().equals(cleanId, ignoreCase = true)
                val matchHandlerId = cleanId.isNotBlank() && tx.handledById.trim().equals(cleanId, ignoreCase = true)
                val txDigits = tx.partyMobile.filter { it.isDigit() }
                val matchMobile = cleanMobile.length >= 10 && txDigits == cleanMobile
                matchPartyId || matchHandlerId || matchMobile
            }
            .sortedByDescending { it.createdAtMillis }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountMyHistoryView(
    lang: AppLang,
    currentUser: UserEntity,
    transactions: List<TransactionEntity>,
    onViewInvoice: (TransactionEntity) -> Unit,
    onDeleteInvoice: ((TransactionEntity) -> Unit)? = null
) {
    val accountInvoices = remember(transactions, currentUser.uniqueId, currentUser.mobile) {
        UserInvoiceHistoryHelper.filterInvoicesForUser(
            user = currentUser,
            transactions = InvoiceRetentionHelper.filterActive(transactions)
        )
    }
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(MyHistoryFilter.ALL) }
    var pendingDeleteTx by remember { mutableStateOf<TransactionEntity?>(null) }

    val filteredInvoices = remember(accountInvoices, searchQuery, activeFilter) {
        val q = searchQuery.trim().lowercase()
        accountInvoices.filter { tx ->
            val filterMatch = when (activeFilter) {
                MyHistoryFilter.ALL -> true
                MyHistoryFilter.SELLING -> UserInvoiceHistoryHelper.isCreditInvoice(tx)
                MyHistoryFilter.BUYING -> !UserInvoiceHistoryHelper.isCreditInvoice(tx)
                MyHistoryFilter.GST_ONLY -> tx.isGstInvoice
            }
            if (!filterMatch) return@filter false
            if (q.isEmpty()) return@filter true
            tx.invoiceNo.lowercase().contains(q) ||
                tx.partyName.lowercase().contains(q) ||
                tx.partyMobile.lowercase().contains(q) ||
                tx.handledByName.lowercase().contains(q) ||
                tx.notes.lowercase().contains(q) ||
                S.payment(lang, tx.paymentMode).lowercase().contains(q) ||
                tx.items.any {
                    it.itemName.lowercase().contains(q) || it.itemNameHi.lowercase().contains(q)
                }
        }
    }

    val totalFilteredAmount = remember(filteredInvoices) {
        filteredInvoices.sumOf { it.totalAmount }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = S.t(
                                lang,
                                "My History (${accountInvoices.size})",
                                "माय हिस्ट्री (${accountInvoices.size})"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${currentUser.name} • ${currentUser.uniqueId} (${S.role(lang, currentUser.role)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        Text(
                            text = S.t(
                                lang,
                                "Showing ${filteredInvoices.size} of ${accountInvoices.size} invoices • Auto-clears after 2 months",
                                "कुल ${accountInvoices.size} में से ${filteredInvoices.size} बिल • 2 माह बाद स्वतः हटते हैं"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = S.t(lang, "Total", "कुल राशि"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Text(
                            text = S.formatCurrency(totalFilteredAmount),
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = AyamMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = {
                    Text(
                        S.t(
                            lang,
                            "Search My Invoices (Bill No, Item, Party, Mode)",
                            "अपने बिल खोजें (बिल नं., आइटम, नाम, भुगतान)"
                        )
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = S.t(lang, "Clear", "साफ़ करें"))
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("my_history_search")
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = activeFilter == MyHistoryFilter.ALL,
                    onClick = { activeFilter = MyHistoryFilter.ALL },
                    label = { Text(S.t(lang, "All (${accountInvoices.size})", "सभी (${accountInvoices.size})")) },
                    modifier = Modifier.testTag("my_history_filter_all")
                )
                FilterChip(
                    selected = activeFilter == MyHistoryFilter.SELLING,
                    onClick = { activeFilter = MyHistoryFilter.SELLING },
                    label = { Text(S.t(lang, "Selling / Orders", "बिक्री / ऑर्डर")) },
                    modifier = Modifier.testTag("my_history_filter_sell")
                )
                FilterChip(
                    selected = activeFilter == MyHistoryFilter.BUYING,
                    onClick = { activeFilter = MyHistoryFilter.BUYING },
                    label = { Text(S.t(lang, "Produce / Supply", "उपज / सप्लाई बिल")) },
                    modifier = Modifier.testTag("my_history_filter_buy")
                )
                FilterChip(
                    selected = activeFilter == MyHistoryFilter.GST_ONLY,
                    onClick = { activeFilter = MyHistoryFilter.GST_ONLY },
                    label = { Text(S.t(lang, "With GST", "GST सहित")) },
                    modifier = Modifier.testTag("my_history_filter_gst")
                )
            }
        }

        if (filteredInvoices.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.History,
                    title = if (accountInvoices.isEmpty()) {
                        S.t(lang, "No Invoices in My History Yet", "माय हिस्ट्री में अभी कोई बिल नहीं")
                    } else {
                        S.t(lang, "No Matching Invoices", "कोई मिलता बिल नहीं मिला")
                    },
                    subtitle = S.t(
                        lang,
                        "All shop, delivery, service, farmer & vendor bills for your account appear here.",
                        "आपके खाते के सभी दुकान, डिलीवरी, सर्विस, किसान व विक्रेता बिल यहाँ सूचीबद्ध होंगे।"
                    )
                )
            }
        } else {
            items(filteredInvoices, key = { it.invoiceNo }) { tx ->
                val dateStr = remember(tx.createdAtMillis) {
                    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(tx.createdAtMillis))
                }
                val isCredit = UserInvoiceHistoryHelper.isCreditInvoice(tx)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("my_history_card_${tx.invoiceNo}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = tx.invoiceNo,
                                    fontFamily = AyamMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    StatusBadge(
                                        text = S.txType(lang, tx.type),
                                        tone = if (isCredit) BadgeTone.INFO else BadgeTone.WARNING
                                    )
                                    StatusBadge(
                                        text = if (tx.isGstInvoice) {
                                            S.t(lang, "GST ${tx.gstRatePercent}%", "GST ${tx.gstRatePercent}%")
                                        } else {
                                            S.t(lang, "Non-GST", "बिना GST")
                                        },
                                        tone = if (tx.isGstInvoice) BadgeTone.SUCCESS else BadgeTone.NEUTRAL
                                    )
                                }
                            }
                            Text(
                                text = S.formatCurrency(tx.totalAmount),
                                fontFamily = AyamMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isCredit) StatusSuccessText else MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = "${tx.partyName.ifBlank { "Walk-in Party" }}${if (tx.partyMobile.isNotBlank()) " (${tx.partyMobile})" else ""} • ${S.t(lang, "By", "द्वारा")}: ${tx.handledByName.ifBlank { "Store" }}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = "$dateStr • ${S.payment(lang, tx.paymentMode)} • ${tx.items.size} ${S.t(lang, "items", "आइटम")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (tx.notes.isNotBlank()) {
                            Text(
                                text = tx.notes,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (onDeleteInvoice != null) {
                                OutlinedButton(
                                    onClick = { pendingDeleteTx = tx },
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("my_history_delete_${tx.invoiceNo}")
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = S.t(lang, "Delete Invoice", "बिल हटाएँ"),
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        S.t(lang, "Delete", "हटाएँ"),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            FilledTonalButton(
                                onClick = { onViewInvoice(tx) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("my_history_view_${tx.invoiceNo}")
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

    pendingDeleteTx?.let { tx ->
        DeleteInvoiceConfirmDialog(
            lang = lang,
            tx = tx,
            onDismiss = { pendingDeleteTx = null },
            onConfirmDelete = {
                pendingDeleteTx = null
                onDeleteInvoice?.invoke(tx)
            }
        )
    }
}

@Composable
fun RedDotBadge(
    count: Int = 0,
    showCount: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (showCount && count > 0) {
        Surface(
            color = Color(0xFFDC2626),
            shape = CircleShape,
            modifier = modifier
        ) {
            Text(
                text = count.toString(),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    } else {
        Box(
            modifier = modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(Color(0xFFDC2626))
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AssignedDeliveryCard(
    lang: AppLang,
    delivery: HomeDeliveryEntity,
    onUpdateDelivery: (HomeDeliveryEntity, DeliveryStatus) -> Unit,
    onCompleteDeliveryPayment: (HomeDeliveryEntity, PaymentMode) -> Unit
) {
    var selectedPayment by remember(delivery.orderId) {
        mutableStateOf(
            if (delivery.paymentMode == PaymentMode.COD) PaymentMode.CASH else delivery.paymentMode
        )
    }
    var showQr by remember(delivery.orderId) { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("assigned_delivery_card_${delivery.orderId}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RedDotBadge()
                    Text("${delivery.orderId} • ${delivery.customerName}", fontWeight = FontWeight.Bold)
                }
                StatusBadge(S.deliveryStatus(lang, delivery.status), BadgeTone.INFO)
            }
            Text("${delivery.customerMobile} • ${delivery.deliveryAddress}", style = MaterialTheme.typography.bodySmall)

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = S.t(lang, "Order Card List (${delivery.items.size} items)", "ऑर्डर कार्ड सूची (${delivery.items.size} आइटम)"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    delivery.items.forEachIndexed { idx, line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${idx + 1}. ${if (lang == AppLang.HI && line.itemNameHi.isNotBlank()) line.itemNameHi else line.itemName} (${line.quantity} ${line.unit.code})",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = S.formatCurrency(line.lineTotal),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = AyamMonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(S.t(lang, "Bill Total", "बिल कुल"), fontWeight = FontWeight.Bold)
                        Text(
                            S.formatCurrency(delivery.totalAmount),
                            fontFamily = AyamMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(PaymentMode.CASH, PaymentMode.ONLINE_UPI, PaymentMode.QR_CODE, PaymentMode.ATM_CARD).forEach { pm ->
                    FilterChip(
                        selected = selectedPayment == pm,
                        onClick = { selectedPayment = pm },
                        label = { Text(S.payment(lang, pm)) }
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (delivery.status == DeliveryStatus.APPROVED_ASSIGNED) {
                    OutlinedButton(
                        onClick = { onUpdateDelivery(delivery, DeliveryStatus.OUT_FOR_DELIVERY) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("assigned_out_del_${delivery.orderId}")
                    ) {
                        Text(S.t(lang, "Out for Delivery", "डिलीवरी पर निकलें"))
                    }
                }
                Button(
                    onClick = {
                        if (selectedPayment == PaymentMode.QR_CODE) {
                            showQr = true
                        } else {
                            onCompleteDeliveryPayment(delivery, selectedPayment)
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("assigned_complete_del_${delivery.orderId}")
                ) {
                    Text(S.t(lang, "Complete & Generate Invoice", "पूर्ण करें व बिल बनाएँ"))
                }
            }
        }
    }

    if (showQr) {
        DynamicUpiQrDialog(
            amount = delivery.totalAmount,
            reference = delivery.orderId,
            lang = lang,
            onDismiss = { showQr = false },
            onConfirmPaid = {
                showQr = false
                onCompleteDeliveryPayment(delivery, PaymentMode.QR_CODE)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AssignedServiceJobCard(
    lang: AppLang,
    booking: ServiceBookingEntity,
    inventory: List<InventoryItemEntity>,
    onUpdateBooking: (ServiceBookingEntity) -> Unit,
    onCompleteJobPayment: (ServiceBookingEntity, List<CartLineItem>, String, PaymentMode) -> Unit
) {
    var work2 by remember(booking.bookingId) { mutableStateOf(booking.workDetailsNo2) }
    var serviceCart by remember(booking.bookingId, booking.items) { mutableStateOf(booking.items) }
    var exitDateInput by remember(booking.bookingId, booking.exitDate) { mutableStateOf(booking.exitDate) }
    var storageDaysInput by remember(booking.bookingId, booking.storageDays) {
        mutableStateOf(if (booking.storageDays > 0) booking.storageDays.toString() else "")
    }

    // List 1 state: Search Combined Inventory Cart List
    var invSearchQuery by remember(booking.bookingId) { mutableStateOf("") }

    // List 2 state: Manual Cart List
    var manualServiceType by remember(booking.bookingId) { mutableStateOf(booking.category) }
    var manualItemName by remember(booking.bookingId) { mutableStateOf("") }
    var manualUnit by remember(booking.bookingId) { mutableStateOf(MeasureUnit.QTY) }
    var manualQty by remember(booking.bookingId) { mutableStateOf("1") }
    var manualStorageDays by remember(booking.bookingId) {
        mutableStateOf(if (booking.category == BookingCategory.COLD_STORAGE && booking.storageDays > 0) booking.storageDays.toString() else "0")
    }
    var manualDrivenKm by remember(booking.bookingId) { mutableStateOf("") }
    var manualDrivenBetween by remember(booking.bookingId) { mutableStateOf("") }
    var manualDrivenHours by remember(booking.bookingId) { mutableStateOf("") }
    var manualServiceCharge by remember(booking.bookingId) { mutableStateOf("0") }
    var manualPrice by remember(booking.bookingId) { mutableStateOf("200") }

    var paymentMode by remember(booking.bookingId) { mutableStateOf(PaymentMode.CASH) }
    var showQr by remember(booking.bookingId) { mutableStateOf(false) }

    val wordCount = work2.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size
    val jobTotal = serviceCart.sumOf { it.lineTotal }
    val manualPreviewTotal = remember(manualQty, manualPrice, manualStorageDays, manualServiceCharge) {
        ManualServiceCartCalculator.computeTotal(
            quantity = manualQty.toDoubleOrNull() ?: 1.0,
            price = manualPrice.toDoubleOrNull() ?: 0.0,
            storageDays = manualStorageDays.toIntOrNull() ?: 0,
            serviceCharges = manualServiceCharge.toDoubleOrNull() ?: 0.0
        )
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("assigned_booking_card_${booking.bookingId}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    RedDotBadge()
                    SequentialDotBadge(booking.rowNumber)
                    Column {
                        Text(S.bookingCat(lang, booking.category), fontWeight = FontWeight.Bold)
                        Text("${booking.bookingId} • ${booking.preferredDate}", style = MaterialTheme.typography.labelSmall)
                    }
                }
                StatusBadge(S.bookingStatus(lang, booking.status), BadgeTone.INFO)
            }

            if (booking.isOpenColdStoragePool) {
                StatusBadge(
                    text = S.t(lang, "Open Cold Storage Pool (All Staff Eligible)", "ओपन कोल्ड स्टोरेज पूल (सभी स्टाफ)"),
                    tone = BadgeTone.WARNING
                )
            }

            Text("${booking.customerName} (${booking.customerId}) • ${booking.customerMobile} • ${booking.customerAddress}", style = MaterialTheme.typography.bodySmall)
            Text("${S.t(lang, "Customer Problem (Work-1)", "ग्राहक समस्या (कार्य-1)")}: ${booking.workDetailsNo1}", style = MaterialTheme.typography.bodySmall)

            if (booking.category == BookingCategory.COLD_STORAGE) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = S.t(lang, "Cold Storage Exit & Days (Staff Editable)", "कोल्ड स्टोरेज निकासी व दिन (स्टाफ द्वारा संपादन योग्य)"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${S.t(lang, "Entry Date", "प्रवेश तारीख")}: ${booking.preferredDate}",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = AyamMonoFontFamily
                        )
                        CalendarDatePickerField(
                            lang = lang,
                            label = S.t(lang, "Exit Date (Select to Auto-Calculate Days)", "निकासी तारीख (कुल दिन स्वतः निकलेंगे)"),
                            selectedDate = exitDateInput,
                            onDateSelected = { pickedExit ->
                                exitDateInput = pickedExit
                                val d = ColdStorageDateHelper.calculateDaysBetween(booking.preferredDate, pickedExit)
                                if (d > 0) {
                                    storageDaysInput = d.toString()
                                    serviceCart = ColdStorageDateHelper.recalculateColdStorageItems(serviceCart, d)
                                }
                            },
                            testTag = "assigned_cs_exit_date_${booking.bookingId}"
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = storageDaysInput,
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }
                                    storageDaysInput = digits
                                    val d = digits.toIntOrNull() ?: 0
                                    if (d > 0) {
                                        val nextExit = ColdStorageDateHelper.plusDaysIso(booking.preferredDate, d)
                                        if (nextExit.isNotBlank()) exitDateInput = nextExit
                                        serviceCart = ColdStorageDateHelper.recalculateColdStorageItems(serviceCart, d)
                                    }
                                },
                                label = { Text(S.t(lang, "Total Storage Days", "कुल भंडारण दिन")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("assigned_cs_days_${booking.bookingId}")
                            )
                            FilledTonalButton(
                                onClick = {
                                    val d = storageDaysInput.toIntOrNull() ?: booking.storageDays
                                    val updatedEst = serviceCart.sumOf { it.lineTotal }
                                    onUpdateBooking(
                                        booking.copy(
                                            exitDate = exitDateInput,
                                            storageDays = d.coerceAtLeast(0),
                                            items = serviceCart,
                                            estimatedAmount = updatedEst,
                                            finalAmount = updatedEst
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("assigned_cs_save_dates_${booking.bookingId}")
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(S.t(lang, "Save Dates", "तारीख सेव"))
                            }
                        }
                    }
                }
            }

            if (booking.status == BookingStatus.APPROVED_ASSIGNED) {
                OutlinedButton(
                    onClick = { onUpdateBooking(booking.copy(statusName = BookingStatus.IN_PROGRESS.name)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("assigned_in_progress_${booking.bookingId}")
                ) {
                    Text(S.t(lang, "Mark Job In Progress", "कार्य प्रगति पर चिह्नित करें"))
                }
            }

            OutlinedTextField(
                value = work2,
                onValueChange = { work2 = it },
                label = {
                    Text(
                        S.t(
                            lang,
                            "Mandatory Work Details No-2 (30 words max) [$wordCount/30]",
                            "अनिवार्य कार्य विवरण क्र.-2 (30 शब्द) [$wordCount/30]"
                        )
                    )
                },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("assigned_work2_${booking.bookingId}")
            )

            HorizontalDivider()

            if (booking.status == BookingStatus.IN_PROGRESS) {
                // JOB CARD LIST 1: Search Combined Inventory Cart List
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("assigned_inv_cart_section_${booking.bookingId}")
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            S.t(lang, "Job Card List 1: Search Combined Inventory Cart List", "जॉब कार्ड सूची 1: संयुक्त इन्वेंटरी खोज कार्ट सूची"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            inventory.filter {
                                it.category in listOf(
                                    ItemCategory.SPARE_PARTS,
                                    ItemCategory.SERVICE_CHARGE
                                )
                            }.forEach { part ->
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        serviceCart = serviceCart + CartLineItem(
                                            itemId = part.itemId,
                                            itemName = part.nameEn,
                                            itemNameHi = part.nameHi,
                                            unitName = part.unit.name,
                                            quantity = 1.0,
                                            rate = part.sellingPrice,
                                            rateLocked = part.isFixedPrice,
                                            manualEntry = false
                                        )
                                    },
                                    label = { Text("+ ${part.nameEn.take(18)} (₹${part.sellingPrice.toInt()})") }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = invSearchQuery,
                            onValueChange = { invSearchQuery = it },
                            label = {
                                Text(
                                    S.t(
                                        lang,
                                        "Search Combined Inventory (Tap to Add to Cart)",
                                        "संयुक्त इन्वेंटरी खोजें (कार्ट में जोड़ने के लिए टैप करें)"
                                    )
                                )
                            },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (invSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { invSearchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = S.t(lang, "Clear", "साफ़ करें"))
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("assigned_job_item_search_${booking.bookingId}")
                        )
                        if (invSearchQuery.isNotBlank()) {
                            CombinedInventoryLookupSuggestions(
                                lang = lang,
                                query = invSearchQuery,
                                inventory = inventory,
                                showBuyingRate = false,
                                testTagPrefix = "assigned_job_suggest_${booking.bookingId}",
                                onSelectItem = { part ->
                                    serviceCart = serviceCart + CartLineItem(
                                        itemId = part.itemId,
                                        itemName = part.nameEn,
                                        itemNameHi = part.nameHi,
                                        unitName = part.unit.name,
                                        quantity = 1.0,
                                        rate = part.sellingPrice,
                                        rateLocked = part.isFixedPrice,
                                        manualEntry = false
                                    )
                                    invSearchQuery = ""
                                }
                            )
                        }

                        val inventoryCartLines = serviceCart.mapIndexedNotNull { idx, item ->
                            if (!item.isManualEntry) idx to item else null
                        }
                        if (inventoryCartLines.isNotEmpty()) {
                            inventoryCartLines.forEach { (idx, line) ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                if (line.isRateLocked) {
                                                    Icon(Icons.Default.Lock, contentDescription = "Locked rate", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                                    Spacer(Modifier.width(4.dp))
                                                }
                                                Text(
                                                    "${line.itemName} (${line.quantity} ${line.unit.code}) = ${S.formatCurrency(line.lineTotal)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontFamily = AyamMonoFontFamily,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(onClick = {
                                                    val nextQ = (line.quantity - 1.0).coerceAtLeast(1.0)
                                                    serviceCart = serviceCart.mapIndexed { i, old -> if (i == idx) old.copy(quantity = nextQ) else old }
                                                }) { Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp)) }
                                                IconButton(onClick = {
                                                    serviceCart = serviceCart.mapIndexed { i, old -> if (i == idx) old.copy(quantity = old.quantity + 1.0) else old }
                                                }) { Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp)) }
                                                IconButton(onClick = { serviceCart = serviceCart.filterIndexed { i, _ -> i != idx } }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete part", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(S.t(lang, "Unit:", "इकाई:"), style = MaterialTheme.typography.labelSmall)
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
                                                    serviceCart = serviceCart.mapIndexed { i, old ->
                                                        if (i == idx) old.copy(unitName = newUnit.name, rate = newRate) else old
                                                    }
                                                },
                                                testTagPrefix = "assigned_cart_unit_${booking.bookingId}_$idx"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // JOB CARD LIST 2: Manual Cart List
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("assigned_manual_cart_section_${booking.bookingId}")
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            S.t(
                                lang,
                                "Job Card List 2: Manual Cart List (Service, Storage & Vehicle)",
                                "जॉब कार्ड सूची 2: मैनुअल कार्ट सूची (सर्विस, स्टोरेज व वाहन)"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        val serviceTypeOptions = remember(lang, booking.bookingId) {
                            BookingCategory.entries.map { cat ->
                                SearchableDropdownOption(
                                    value = cat,
                                    primaryLabel = S.bookingCat(lang, cat),
                                    secondaryLabel = if (lang == AppLang.HI) cat.labelEn else cat.labelHi,
                                    searchKeywords = "${cat.name} ${cat.labelEn} ${cat.labelHi}"
                                )
                            }
                        }
                        SearchableDropdownField(
                            lang = lang,
                            label = S.t(lang, "Service Type", "सर्विस प्रकार"),
                            selectedLabel = S.bookingCat(lang, manualServiceType),
                            options = serviceTypeOptions,
                            selectedValue = manualServiceType,
                            onSelect = { manualServiceType = it },
                            searchPlaceholder = S.t(lang, "Search Service Type...", "सर्विस प्रकार खोजें..."),
                            testTagPrefix = "assigned_manual_service_type_${booking.bookingId}"
                        )

                        OutlinedTextField(
                            value = manualItemName,
                            onValueChange = { manualItemName = it },
                            label = { Text(S.t(lang, "Item / Service Work Name", "आइटम / कार्य का नाम")) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("assigned_manual_name_${booking.bookingId}")
                        )

                        MeasureUnitSearchableDropdown(
                            lang = lang,
                            selectedUnit = manualUnit,
                            onUnitSelected = { manualUnit = it },
                            testTagPrefix = "assigned_manual_unit_${booking.bookingId}"
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = manualQty,
                                onValueChange = { manualQty = it },
                                label = { Text(S.t(lang, "Qty", "मात्रा")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = manualStorageDays,
                                onValueChange = { raw -> manualStorageDays = raw.filter { it.isDigit() } },
                                label = { Text(S.t(lang, "Storage Days", "स्टोरेज दिन")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = manualDrivenKm,
                                onValueChange = { manualDrivenKm = it },
                                label = { Text(S.t(lang, "Driven Kilometre", "चली किमी (Km)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = manualDrivenHours,
                                onValueChange = { manualDrivenHours = it },
                                label = { Text(S.t(lang, "Driven Hours", "चले घंटे (Hrs)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = manualDrivenBetween,
                            onValueChange = { manualDrivenBetween = it },
                            label = { Text(S.t(lang, "Driven Between (e.g. From -> To)", "कहाँ से कहाँ तक (Route)")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = manualServiceCharge,
                                onValueChange = { manualServiceCharge = it },
                                label = { Text(S.t(lang, "Service Charges ₹", "सर्विस शुल्क ₹")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = manualPrice,
                                onValueChange = { manualPrice = it },
                                label = { Text(S.t(lang, "Price ₹", "मूल्य ₹")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("assigned_manual_total_preview_${booking.bookingId}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    S.t(lang, "Total Price Amount", "कुल मूल्य राशि"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    S.formatCurrency(manualPreviewTotal),
                                    fontFamily = AyamMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = {
                                val qty = (manualQty.toDoubleOrNull() ?: 1.0).coerceAtLeast(1.0)
                                val price = (manualPrice.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                                val sDays = manualStorageDays.toIntOrNull() ?: 0
                                val srvCharge = (manualServiceCharge.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                                val computed = ManualServiceCartCalculator.computeTotal(qty, price, sDays, srvCharge)
                                if (manualItemName.isNotBlank() && computed > 0.0) {
                                    val details = buildString {
                                        append(S.bookingCat(lang, manualServiceType))
                                        append(" • $qty ${manualUnit.code} × ₹${"%.2f".format(price)}")
                                        if (sDays > 0) append(" • ${sDays}d")
                                        if (manualDrivenKm.isNotBlank()) append(" • ${manualDrivenKm.trim()} km")
                                        if (manualDrivenBetween.isNotBlank()) append(" (${manualDrivenBetween.trim()})")
                                        if (manualDrivenHours.isNotBlank()) append(" • ${manualDrivenHours.trim()} hrs")
                                        if (srvCharge > 0) append(" • +Srv ₹${"%.2f".format(srvCharge)}")
                                    }
                                    val useUnitBreakdown = sDays <= 0 && srvCharge <= 0.0
                                    serviceCart = serviceCart + CartLineItem(
                                        itemId = "MAN-${System.currentTimeMillis().toString().takeLast(4)}",
                                        itemName = "${S.bookingCat(lang, manualServiceType)}: ${manualItemName.trim()}",
                                        itemNameHi = "${S.bookingCat(lang, manualServiceType)}: ${manualItemName.trim()}",
                                        unitName = manualUnit.name,
                                        quantity = if (useUnitBreakdown) qty else 1.0,
                                        rate = if (useUnitBreakdown) price else computed,
                                        rateLocked = false,
                                        manualEntry = true,
                                        notes = details
                                    )
                                    manualItemName = ""
                                    manualDrivenKm = ""
                                    manualDrivenBetween = ""
                                    manualDrivenHours = ""
                                    manualServiceCharge = "0"
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("assigned_add_manual_${booking.bookingId}")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(S.t(lang, "+ Add to Manual Cart List", "+ मैनुअल कार्ट में जोड़ें"))
                        }

                        val manualCartLines = serviceCart.mapIndexedNotNull { idx, item ->
                            if (item.isManualEntry) idx to item else null
                        }
                        manualCartLines.forEach { (idx, line) ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                line.itemName,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (line.notes.isNotBlank()) {
                                                Text(
                                                    line.notes,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                "${line.quantity} ${line.unit.code} = ${S.formatCurrency(line.lineTotal)}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontFamily = AyamMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { serviceCart = serviceCart.filterIndexed { i, _ -> i != idx } }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete manual item", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(S.t(lang, "Unit:", "इकाई:"), style = MaterialTheme.typography.labelSmall)
                                        MeasureUnitSelectorChip(
                                            lang = lang,
                                            selectedUnit = line.unit,
                                            onUnitSelected = { newUnit ->
                                                val newRate = UnitConversionHelper.convertRate(line.rate, line.unit, newUnit)
                                                serviceCart = serviceCart.mapIndexed { i, old ->
                                                    if (i == idx) old.copy(unitName = newUnit.name, rate = newRate) else old
                                                }
                                            },
                                            testTagPrefix = "assigned_manual_cart_unit_${booking.bookingId}_$idx"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = S.t(
                        lang,
                        "Tap \"Mark Job In Progress\" above to open Combined Inventory Cart & Manual Cart Lists (${serviceCart.size} pre-listed item(s)).",
                        "संयुक्त इन्वेंटरी कार्ट व मैनुअल कार्ट सूची खोलने के लिए ऊपर 'कार्य प्रगति पर चिह्नित करें' दबाएँ (${serviceCart.size} पूर्व-सूचीबद्ध आइटम)।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(S.t(lang, "Service Total", "कुल शुल्क"), fontWeight = FontWeight.Bold)
                Text(S.formatCurrency(jobTotal), fontFamily = AyamMonoFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(PaymentMode.CASH, PaymentMode.ONLINE_UPI, PaymentMode.QR_CODE, PaymentMode.ATM_CARD).forEach { pm ->
                    FilterChip(selected = paymentMode == pm, onClick = { paymentMode = pm }, label = { Text(S.payment(lang, pm)) })
                }
            }

            Button(
                onClick = {
                    val effectiveBooking = if (booking.category == BookingCategory.COLD_STORAGE) {
                        booking.copy(
                            exitDate = exitDateInput,
                            storageDays = (storageDaysInput.toIntOrNull() ?: booking.storageDays).coerceAtLeast(0)
                        )
                    } else booking
                    if (paymentMode == PaymentMode.QR_CODE) {
                        showQr = true
                    } else {
                        onCompleteJobPayment(effectiveBooking, serviceCart, work2, paymentMode)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("assigned_complete_job_${booking.bookingId}")
            ) {
                Text(S.t(lang, "Complete Job & Generate Invoice", "कार्य पूर्ण करें व बिल बनाएँ"))
            }
        }
    }

    if (showQr) {
        val effectiveBooking = if (booking.category == BookingCategory.COLD_STORAGE) {
            booking.copy(
                exitDate = exitDateInput,
                storageDays = (storageDaysInput.toIntOrNull() ?: booking.storageDays).coerceAtLeast(0)
            )
        } else booking
        DynamicUpiQrDialog(
            amount = jobTotal,
            reference = booking.bookingId,
            lang = lang,
            onDismiss = { showQr = false },
            onConfirmPaid = {
                showQr = false
                onCompleteJobPayment(effectiveBooking, serviceCart, work2, PaymentMode.QR_CODE)
            }
        )
    }
}

object CombinedInventorySearchHelper {
    fun filter(
        inventory: List<InventoryItemEntity>,
        query: String
    ): List<InventoryItemEntity> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return inventory
        return inventory.filter { item ->
            item.nameEn.lowercase().contains(q) ||
                item.nameHi.lowercase().contains(q) ||
                item.itemId.lowercase().contains(q) ||
                item.barcode.lowercase().contains(q) ||
                item.category.labelEn.lowercase().contains(q) ||
                item.category.labelHi.lowercase().contains(q)
        }
    }
}

@Composable
fun CombinedInventoryLookupSuggestions(
    lang: AppLang,
    query: String,
    inventory: List<InventoryItemEntity>,
    showBuyingRate: Boolean = false,
    testTagPrefix: String = "inv_lookup",
    onSelectItem: (InventoryItemEntity) -> Unit
) {
    val cleanQuery = query.trim()
    if (cleanQuery.isEmpty()) return
    val matches = remember(inventory, cleanQuery) {
        CombinedInventorySearchHelper.filter(inventory, cleanQuery)
    }
    if (matches.isEmpty()) {
        Surface(
            color = StatusWarningBg,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${testTagPrefix}_manual_hint")
        ) {
            Text(
                text = S.t(
                    lang,
                    "\"$cleanQuery\" not found in Combined Inventory — manual entry enabled.",
                    "\"$cleanQuery\" संयुक्त इन्वेंटरी में नहीं मिला — मैनुअल नाम प्रविष्टि सक्रिय है।"
                ),
                style = MaterialTheme.typography.labelMedium,
                color = StatusWarningText,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }
    } else {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${testTagPrefix}_matches")
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = S.t(
                        lang,
                        "Combined Inventory Matches (${matches.size}) — Tap to select",
                        "संयुक्त इन्वेंटरी मिलान (${matches.size}) — चुनने के लिए टैप करें"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                matches.take(6).forEach { item ->
                    val rate = if (showBuyingRate && item.buyingRate > 0.0) item.buyingRate else item.sellingPrice
                    Surface(
                        onClick = { onSelectItem(item) },
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_item_${item.itemId}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (lang == AppLang.HI && item.nameHi.isNotBlank()) "${item.nameHi} (${item.nameEn})" else item.nameEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${item.itemId} • ${S.category(lang, item.category)} • ${S.t(lang, "Stock", "स्टॉक")}: ${"%.1f".format(item.stockQty)} ${item.unit.code}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${S.formatCurrency(rate)}/${item.unit.code}",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = AyamMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteOwnAccountSectionCard(
    lang: AppLang,
    currentUser: UserEntity,
    onConfirmDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showConfirm by remember(currentUser.uniqueId) { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.28f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("delete_own_account_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = S.t(
                    lang,
                    "Account Management • ${currentUser.uniqueId}",
                    "खाता प्रबंधन • ${currentUser.uniqueId}"
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )
            Text(
                text = S.t(
                    lang,
                    "Remove your ${S.role(lang, currentUser.role)} profile permanently from this portal.",
                    "अपना ${S.role(lang, currentUser.role)} प्रोफ़ाइल इस पोर्टल से स्थायी रूप से हटाएँ।"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = { showConfirm = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("delete_own_account_btn")
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = S.t(lang, "Delete Account", "खाता हटाएँ"),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            modifier = Modifier.testTag("confirm_delete_own_account_dialog"),
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(
                    text = S.t(lang, "Delete Account?", "क्या खाता हटाएँ?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = S.t(
                        lang,
                        "This will permanently delete your ${S.role(lang, currentUser.role)} account (${currentUser.name} • ${currentUser.uniqueId}) and sign you out immediately.",
                        "इससे आपका ${S.role(lang, currentUser.role)} खाता (${currentUser.name} • ${currentUser.uniqueId}) स्थायी रूप से हट जाएगा और आप तुरंत लॉगआउट हो जाएँगे।"
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirm = false
                        onConfirmDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_delete_own_account_btn")
                ) {
                    Text(S.t(lang, "Yes, Delete", "हाँ, हटाएँ"))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showConfirm = false },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cancel_delete_own_account_btn")
                ) {
                    Text(S.t(lang, "Cancel", "रद्द करें"))
                }
            }
        )
    }
}
