package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.data.model.AmcContractEntity
import com.example.data.model.AmcContractHelper
import com.example.data.model.AmcContractStatus
import com.example.data.model.AppLang
import com.example.data.model.BookingCategory
import com.example.data.model.ColdStorageDateHelper
import com.example.data.model.PaymentMode
import com.example.data.model.TransactionEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VehicleSubType
import com.example.ui.theme.AyamMonoFontFamily
import com.example.util.PdfPrintShareHelper
import com.example.util.S

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmcSectionHeaderAndList(
    lang: AppLang,
    currentUser: UserEntity,
    users: List<UserEntity>,
    contracts: List<AmcContractEntity>,
    transactions: List<TransactionEntity> = emptyList(),
    isMasterAdmin: Boolean,
    allowCustomerSwitch: Boolean,
    onSaveAmc: (AmcContractEntity, Boolean) -> Unit,
    onApproveAmc: ((AmcContractEntity) -> Unit)? = null,
    onGenerateAmcFeeInvoice: ((AmcContractEntity, PaymentMode) -> Unit)? = null,
    onViewInvoice: ((TransactionEntity) -> Unit)? = null,
    onPrintAmcTerms: ((AmcContractEntity) -> Unit)? = null,
    onShareAmcPdf: ((AmcContractEntity) -> Unit)? = null,
    onDeleteAmc: (String) -> Unit,
    testTagPrefix: String = "amc"
) {
    val context = LocalContext.current
    val todayIso = remember { ColdStorageDateHelper.todayIsoDate() }
    val visibleContracts = remember(contracts, isMasterAdmin, currentUser.uniqueId, currentUser.mobile) {
        if (isMasterAdmin) {
            contracts.filter { AmcContractHelper.isSubmittedToMasterAdmin(it) }
                .sortedByDescending { it.acceptedAt.ifBlank { it.startDate } }
        } else {
            AmcContractHelper.filterForUserAccount(contracts, currentUser)
                .sortedByDescending { it.startDate }
        }
    }
    val awaitingAcceptanceContracts = remember(contracts, isMasterAdmin) {
        if (isMasterAdmin) {
            contracts.filter { !AmcContractHelper.isSubmittedToMasterAdmin(it) }
        } else {
            emptyList()
        }
    }

    var dialogState by remember { mutableStateOf<AmcDialogDraft?>(null) }
    var viewingContract by remember { mutableStateOf<AmcContractEntity?>(null) }
    var feeInvoiceTarget by remember { mutableStateOf<AmcContractEntity?>(null) }
    var pickedFeePaymentMode by remember { mutableStateOf(PaymentMode.CASH) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isMasterAdmin) {
                        S.t(lang, "AMC Contract Management", "AMC अनुबंध प्रबंधन")
                    } else {
                        S.t(lang, "My Service AMC Contracts", "मेरे सर्विस AMC अनुबंध")
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isMasterAdmin) {
                        S.t(
                            lang,
                            "Customer-accepted AMCs appear here for Approval, Edit, Renew & Post-End Delete.",
                            "ग्राहक द्वारा शर्तें स्वीकार करने के बाद अनुबंध यहाँ स्वीकृति, संपादन व नवीनीकरण हेतु दिखते हैं।"
                        )
                    } else {
                        S.t(
                            lang,
                            "Select non-grocery service, accept bilingual T&C & submit to Master Admin.",
                            "किराना छोड़कर कोई भी सर्विस चुनें, शर्तें स्वीकार करें व मास्टर एडमिन को भेजें।"
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    val defaultCategory = BookingCategory.ELECTRICIAN
                    val start = todayIso
                    val end = ColdStorageDateHelper.plusDaysIso(start, 365)
                    val targetCustomer = if (allowCustomerSwitch) {
                        users.firstOrNull {
                            it.role in listOf(UserRole.CUSTOMER, UserRole.FARMER, UserRole.VENDOR)
                        } ?: currentUser
                    } else {
                        currentUser
                    }
                    dialogState = AmcDialogDraft(
                        contract = AmcContractEntity(
                            contractId = "",
                            customerId = if (allowCustomerSwitch) "" else currentUser.uniqueId,
                            customerName = if (allowCustomerSwitch) "" else currentUser.name,
                            customerMobile = if (allowCustomerSwitch) "" else currentUser.mobile,
                            customerAddress = if (allowCustomerSwitch) "" else currentUser.address,
                            equipmentOrService = defaultCategory.labelEn,
                            serviceCategoryName = defaultCategory.name,
                            startDate = start,
                            endDate = end,
                            routineServiceDate = start,
                            missedRoutineCount = 0,
                            contractValue = AmcContractHelper.defaultContractValue(defaultCategory),
                            active = false,
                            statusName = if (isMasterAdmin) {
                                AmcContractStatus.AWAITING_CUSTOMER_ACCEPTANCE.name
                            } else {
                                AmcContractStatus.PENDING_ADMIN_APPROVAL.name
                            },
                            termsAccepted = false,
                            createdByMemberId = currentUser.uniqueId
                        ).let { base ->
                            if (!allowCustomerSwitch) base else base.copy(
                                customerId = targetCustomer.uniqueId,
                                customerName = targetCustomer.name,
                                customerMobile = targetCustomer.mobile,
                                customerAddress = targetCustomer.address
                            )
                        },
                        isNew = true,
                        isRenewal = false
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("${testTagPrefix}_add_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(S.t(lang, "New AMC", "नया AMC"))
            }
        }

        if (visibleContracts.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.Description,
                title = if (isMasterAdmin) {
                    S.t(lang, "No Customer-Accepted AMCs Yet", "अभी कोई ग्राहक-स्वीकृत AMC नहीं")
                } else {
                    S.t(lang, "No AMC Contracts in Your Account", "आपके खाते में कोई AMC अनुबंध नहीं")
                },
                subtitle = if (isMasterAdmin) {
                    S.t(
                        lang,
                        "Contracts reach Master Admin once customers accept the bilingual Terms & Conditions.",
                        "ग्राहक द्वारा हिंदी/अंग्रेज़ी नियम व शर्तें स्वीकार करने के बाद अनुबंध यहाँ दिखेंगे।"
                    )
                } else {
                    S.t(
                        lang,
                        "Tap 'New AMC' to cover Electrician, Plumber, Appliance, Bicycle, Tent, Vehicle or Cold Storage.",
                        "इलेक्ट्रीशियन, प्लंबर, उपकरण, साइकिल, टेंट, वाहन या कोल्ड स्टोरेज के लिए 'नया AMC' जोड़ें।"
                    )
                }
            )
        } else {
            visibleContracts.forEach { contract ->
                val linkedFeeTx = transactions.firstOrNull {
                    contract.hasFeesInvoice && it.invoiceNo == contract.invoiceNo
                }
                val resolvedAddr = contract.customerAddress.ifBlank {
                    users.firstOrNull { u ->
                        (contract.customerId.isNotBlank() && u.uniqueId.equals(contract.customerId, true)) ||
                            (contract.customerMobile.isNotBlank() && u.mobile == contract.customerMobile)
                    }?.address.orEmpty()
                }
                val printAction: () -> Unit = {
                    if (onPrintAmcTerms != null) {
                        onPrintAmcTerms(contract)
                    } else {
                        PdfPrintShareHelper.printAmcWithTerms(
                            context = context,
                            contract = contract,
                            customerAddress = resolvedAddr,
                            gstNumber = "",
                            lang = lang
                        )
                    }
                }
                val sharePdfAction: () -> Unit = {
                    if (onShareAmcPdf != null) {
                        onShareAmcPdf(contract)
                    } else {
                        PdfPrintShareHelper.shareAmcWithTermsPdf(
                            context = context,
                            contract = contract,
                            customerAddress = resolvedAddr,
                            gstNumber = "",
                            lang = lang
                        )
                    }
                }
                val effectiveStatus = AmcContractHelper.effectiveStatus(contract, todayIso)
                if (isMasterAdmin && effectiveStatus == AmcContractStatus.APPROVED_ACTIVE) {
                    AmcApprovedActiveRow(
                        lang = lang,
                        contract = contract,
                        todayIso = todayIso,
                        linkedFeeTx = linkedFeeTx,
                        onBillOrViewInvoice = {
                            if (linkedFeeTx != null && onViewInvoice != null) {
                                onViewInvoice(linkedFeeTx)
                            } else if (onGenerateAmcFeeInvoice != null) {
                                pickedFeePaymentMode = contract.paymentMode
                                feeInvoiceTarget = contract
                            }
                        },
                        onRenew = {
                            val renewalDraft = AmcContractHelper.buildRenewalDraft(contract, todayIso)
                            dialogState = AmcDialogDraft(
                                contract = renewalDraft,
                                isNew = true,
                                isRenewal = true
                            )
                        },
                        onView = { viewingContract = contract },
                        testTagPrefix = testTagPrefix
                    )
                } else {
                    AmcContractCard(
                        lang = lang,
                        contract = contract,
                        resolvedCustomerAddress = resolvedAddr,
                        todayIso = todayIso,
                        isMasterAdmin = isMasterAdmin,
                        linkedFeeTx = linkedFeeTx,
                        onAccept = {
                            dialogState = AmcDialogDraft(
                                contract = contract,
                                isNew = false,
                                isRenewal = false
                            )
                        },
                        onApprove = onApproveAmc?.let { approve -> { approve(contract) } },
                        onBillFees = if (onGenerateAmcFeeInvoice != null) {
                            {
                                pickedFeePaymentMode = contract.paymentMode
                                feeInvoiceTarget = contract
                            }
                        } else null,
                        onViewFeeInvoice = linkedFeeTx?.let { tx ->
                            onViewInvoice?.let { view -> { view(tx) } }
                        },
                        onPrintApprovedAmc = printAction,
                        onShareApprovedAmcPdf = sharePdfAction,
                        onEdit = {
                            dialogState = AmcDialogDraft(
                                contract = contract,
                                isNew = false,
                                isRenewal = false
                            )
                        },
                        onRenew = {
                            val renewalDraft = AmcContractHelper.buildRenewalDraft(contract, todayIso)
                            dialogState = AmcDialogDraft(
                                contract = renewalDraft,
                                isNew = true,
                                isRenewal = true
                            )
                        },
                        onDelete = { onDeleteAmc(contract.contractId) },
                        testTagPrefix = testTagPrefix
                    )
                }
            }
        }

        if (isMasterAdmin && awaitingAcceptanceContracts.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = S.t(
                            lang,
                            "Drafts Awaiting Customer T&C Accept (${awaitingAcceptanceContracts.size})",
                            "ग्राहक नियम-स्वीकृति लंबित ड्राफ्ट (${awaitingAcceptanceContracts.size})"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = S.t(
                            lang,
                            "These AMCs are saved to the customer's account and will enter the Admin approval list once the customer accepts the Terms & Conditions.",
                            "ये अनुबंध ग्राहक के खाते में सेव हैं; ग्राहक के नियम स्वीकार करते ही एडमिन स्वीकृति सूची में आएँगे।"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    awaitingAcceptanceContracts.forEach { draft ->
                        val linkedDraftFeeTx = transactions.firstOrNull {
                            draft.hasFeesInvoice && it.invoiceNo == draft.invoiceNo
                        }
                        val draftAddr = draft.customerAddress.ifBlank {
                            users.firstOrNull { u ->
                                (draft.customerId.isNotBlank() && u.uniqueId.equals(draft.customerId, true)) ||
                                    (draft.customerMobile.isNotBlank() && u.mobile == draft.customerMobile)
                            }?.address.orEmpty()
                        }
                        AmcContractCard(
                            lang = lang,
                            contract = draft,
                            resolvedCustomerAddress = draftAddr,
                            todayIso = todayIso,
                            isMasterAdmin = true,
                            linkedFeeTx = linkedDraftFeeTx,
                            onAccept = {
                                dialogState = AmcDialogDraft(contract = draft, isNew = false, isRenewal = false)
                            },
                            onApprove = null,
                            onBillFees = if (onGenerateAmcFeeInvoice != null) {
                                {
                                    pickedFeePaymentMode = draft.paymentMode
                                    feeInvoiceTarget = draft
                                }
                            } else null,
                            onViewFeeInvoice = linkedDraftFeeTx?.let { tx ->
                                onViewInvoice?.let { view -> { view(tx) } }
                            },
                            onPrintApprovedAmc = null,
                            onShareApprovedAmcPdf = null,
                            onEdit = {
                                dialogState = AmcDialogDraft(contract = draft, isNew = false, isRenewal = false)
                            },
                            onRenew = {
                                dialogState = AmcDialogDraft(
                                    contract = AmcContractHelper.buildRenewalDraft(draft, todayIso),
                                    isNew = true,
                                    isRenewal = true
                                )
                            },
                            onDelete = { onDeleteAmc(draft.contractId) },
                            testTagPrefix = "${testTagPrefix}_draft"
                        )
                    }
                }
            }
        }
    }

    dialogState?.let { draft ->
        AmcEditorAndTermsDialog(
            lang = lang,
            initialContract = draft.contract,
            isNew = draft.isNew,
            isRenewal = draft.isRenewal,
            isMasterAdmin = isMasterAdmin,
            currentUser = currentUser,
            users = users,
            allowCustomerSwitch = allowCustomerSwitch,
            onDismiss = { dialogState = null },
            onSave = { updated ->
                onSaveAmc(updated, draft.isNew)
                dialogState = null
            }
        )
    }

    viewingContract?.let { target ->
        val resolvedAddr = target.customerAddress.ifBlank {
            users.firstOrNull { u ->
                (target.customerId.isNotBlank() && u.uniqueId.equals(target.customerId, true)) ||
                    (target.customerMobile.isNotBlank() && u.mobile == target.customerMobile)
            }?.address.orEmpty()
        }
        AmcContractViewDialog(
            lang = lang,
            contract = target,
            resolvedCustomerAddress = resolvedAddr,
            todayIso = todayIso,
            onDismiss = { viewingContract = null },
            onSave = { updated ->
                onSaveAmc(updated, false)
                viewingContract = updated
            },
            onDelete = {
                onDeleteAmc(target.contractId)
                viewingContract = null
            },
            onSharePdf = {
                if (onShareAmcPdf != null) {
                    onShareAmcPdf(target)
                } else {
                    PdfPrintShareHelper.shareAmcWithTermsPdf(
                        context = context,
                        contract = target,
                        customerAddress = resolvedAddr,
                        gstNumber = "",
                        lang = lang
                    )
                }
            },
            onPrint = {
                if (onPrintAmcTerms != null) {
                    onPrintAmcTerms(target)
                } else {
                    PdfPrintShareHelper.printAmcWithTerms(
                        context = context,
                        contract = target,
                        customerAddress = resolvedAddr,
                        gstNumber = "",
                        lang = lang
                    )
                }
            },
            onSendRenewalSms = {
                val daysLeft = AmcContractHelper.daysUntilEnd(target, todayIso)
                val expiryText = when {
                    daysLeft == null -> target.endDate
                    daysLeft < 0 -> "expired on ${target.endDate}"
                    daysLeft == 0 -> "expires TODAY (${target.endDate})"
                    else -> "expires in $daysLeft days (${target.endDate})"
                }
                val smsBody = S.t(
                    lang,
                    "Namaste ${target.customerName}, your AMC (${target.contractId}) for ${target.equipmentOrService} $expiryText. Please renew soon to continue uninterrupted service. - ${S.BUSINESS_NAME_EN}",
                    "नमस्ते ${target.customerName}, आपका AMC अनुबंध (${target.contractId}) - ${target.equipmentOrService}, ${target.endDate} को समाप्त हो रहा है। कृपया निर्बाध सेवा हेतु समय पर नवीनीकरण (Renew) कराएं। - ${S.BUSINESS_NAME_HI}"
                )
                PdfPrintShareHelper.openSms(context, target.customerMobile, smsBody)
            }
        )
    }

    feeInvoiceTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { feeInvoiceTarget = null },
            title = {
                Text(
                    S.t(
                        lang,
                        "Generate AMC Fee Bill & Invoice",
                        "AMC शुल्क बिल व इनवॉइस बनाएँ"
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${target.contractId} • ${target.customerName} (${target.customerMobile})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    val addr = target.customerAddress.ifBlank {
                        users.firstOrNull { u ->
                            (target.customerId.isNotBlank() && u.uniqueId.equals(target.customerId, true)) ||
                                (target.customerMobile.isNotBlank() && u.mobile == target.customerMobile)
                        }?.address.orEmpty()
                    }
                    if (addr.isNotBlank()) {
                        Text(
                            text = "${S.t(lang, "Address", "पता")}: $addr",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${S.t(lang, "AMC Fee Amount", "AMC शुल्क राशि")}: ${S.formatCurrency(target.contractValue)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = AyamMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = S.t(lang, "Select Payment Mode:", "भुगतान माध्यम चुनें:"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            PaymentMode.CASH,
                            PaymentMode.ONLINE_UPI,
                            PaymentMode.QR_CODE,
                            PaymentMode.ATM_CARD
                        ).forEach { pm ->
                            FilterChip(
                                selected = pickedFeePaymentMode == pm,
                                onClick = { pickedFeePaymentMode = pm },
                                label = { Text(S.payment(lang, pm)) },
                                modifier = Modifier.testTag("amc_fee_pm_${pm.name}")
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val contractToBill = target
                        feeInvoiceTarget = null
                        onGenerateAmcFeeInvoice?.invoke(contractToBill, pickedFeePaymentMode)
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("amc_fee_confirm_btn")
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(S.t(lang, "Generate Invoice", "बिल बनाएँ"))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { feeInvoiceTarget = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(S.t(lang, "Cancel", "रद्द"))
                }
            }
        )
    }
}

private data class AmcDialogDraft(
    val contract: AmcContractEntity,
    val isNew: Boolean,
    val isRenewal: Boolean
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AmcApprovedActiveRow(
    lang: AppLang,
    contract: AmcContractEntity,
    todayIso: String,
    linkedFeeTx: TransactionEntity?,
    onBillOrViewInvoice: () -> Unit,
    onRenew: () -> Unit,
    onView: () -> Unit,
    testTagPrefix: String = "amc"
) {
    val daysLeft = remember(contract.endDate, todayIso) {
        AmcContractHelper.daysUntilEnd(contract, todayIso)
    }
    val expiringSoon = remember(contract.endDate, todayIso) {
        AmcContractHelper.isExpiringSoon(contract, todayIso, withinDays = 15)
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_active_row_${contract.contractId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${contract.contractId} • ${contract.customerName}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${contract.equipmentOrService} • ${S.t(lang, "Ends", "समाप्ति")}: ${contract.endDate}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = AyamMonoFontFamily,
                        color = if (expiringSoon) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(6.dp))
                StatusBadge(
                    text = if (expiringSoon && daysLeft != null) {
                        S.t(lang, "${daysLeft}d left", "${daysLeft} दिन शेष")
                    } else {
                        S.t(lang, "Active", "सक्रिय")
                    },
                    tone = if (expiringSoon) BadgeTone.DANGER else BadgeTone.SUCCESS
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilledTonalButton(
                    onClick = onBillOrViewInvoice,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("${testTagPrefix}_row_bill_${contract.contractId}")
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (linkedFeeTx != null) {
                            S.t(lang, "AMC Invoice", "AMC बिल")
                        } else {
                            S.t(lang, "AMC Bill/Invoice", "AMC बिल/इनवॉइस")
                        }
                    )
                }

                Box {
                    FilledTonalButton(
                        onClick = onRenew,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_row_renew_${contract.contractId}")
                    ) {
                        Icon(Icons.Default.Autorenew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "Renew", "रिन्यू"))
                        if (expiringSoon) {
                            Spacer(Modifier.width(6.dp))
                            RedDotBadge(
                                count = 0,
                                showCount = false,
                                modifier = Modifier.testTag("${testTagPrefix}_renew_red_dot_${contract.contractId}")
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onView,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("${testTagPrefix}_row_view_${contract.contractId}")
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "View", "देखें"))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AmcContractViewDialog(
    lang: AppLang,
    contract: AmcContractEntity,
    resolvedCustomerAddress: String,
    todayIso: String,
    onDismiss: () -> Unit,
    onSave: (AmcContractEntity) -> Unit,
    onDelete: () -> Unit,
    onSharePdf: () -> Unit,
    onPrint: () -> Unit,
    onSendRenewalSms: () -> Unit
) {
    var isEditing by remember(contract.contractId) { mutableStateOf(false) }
    var serviceText by remember(contract) { mutableStateOf(contract.equipmentOrService) }
    var startDate by remember(contract) { mutableStateOf(contract.startDate) }
    var endDate by remember(contract) { mutableStateOf(contract.endDate) }
    var routineDate by remember(contract) { mutableStateOf(contract.routineServiceDate.ifBlank { contract.startDate }) }
    var valueText by remember(contract) { mutableStateOf(contract.contractValue.toString()) }
    var missedCount by remember(contract) { mutableIntStateOf(contract.missedRoutineCount) }
    var notesText by remember(contract) { mutableStateOf(contract.notes) }

    val daysLeft = remember(contract.endDate, todayIso) {
        AmcContractHelper.daysUntilEnd(contract, todayIso)
    }
    val expiringSoon = remember(contract.endDate, todayIso) {
        AmcContractHelper.isExpiringSoon(contract, todayIso, withinDays = 15)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = S.t(lang, "AMC Details (${contract.contractId})", "AMC विवरण (${contract.contractId})"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (expiringSoon) {
                    RedDotBadge(count = 0, showCount = false)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("${S.t(lang, "Customer", "ग्राहक")}: ${contract.customerName} (${contract.customerId})", fontWeight = FontWeight.Bold)
                        Text("${S.t(lang, "Mobile", "मोबाइल")}: ${contract.customerMobile}", style = MaterialTheme.typography.bodySmall)
                        if (resolvedCustomerAddress.isNotBlank()) {
                            Text("${S.t(lang, "Address", "पता")}: $resolvedCustomerAddress", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            text = "${S.t(lang, "Status", "स्थिति")}: ${S.amcStatus(lang, AmcContractHelper.effectiveStatus(contract, todayIso))}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (daysLeft != null) {
                            Text(
                                text = when {
                                    daysLeft < 0 -> S.t(lang, "Expired ${-daysLeft} days ago", "${-daysLeft} दिन पहले समाप्त")
                                    daysLeft == 0 -> S.t(lang, "Expires today!", "आज समाप्त हो रहा है!")
                                    else -> S.t(lang, "Expires in $daysLeft days", "$daysLeft दिन में समाप्त")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (expiringSoon || daysLeft < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (contract.hasFeesInvoice) {
                            Text(
                                text = "${S.t(lang, "Fee Invoice", "शुल्क बिल")}: ${contract.invoiceNo} (${S.payment(lang, contract.paymentMode)})",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = AyamMonoFontFamily
                            )
                        }
                        if (contract.renewalCount > 0) {
                            Text(
                                text = "${S.t(lang, "Renewals", "नवीनीकरण")}: #${contract.renewalCount}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                if (isEditing) {
                    OutlinedTextField(
                        value = serviceText,
                        onValueChange = { serviceText = it },
                        label = { Text(S.t(lang, "Covered Service / Equipment", "कवर की गई सर्विस / उपकरण")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    CalendarDatePickerField(
                        lang = lang,
                        label = S.t(lang, "Start Date", "प्रारंभ तिथि"),
                        selectedDate = startDate,
                        onDateSelected = { startDate = it },
                        testTag = "amc_view_start_date"
                    )
                    CalendarDatePickerField(
                        lang = lang,
                        label = S.t(lang, "End Date", "समाप्ति तिथि"),
                        selectedDate = endDate,
                        onDateSelected = { endDate = it },
                        testTag = "amc_view_end_date"
                    )
                    CalendarDatePickerField(
                        lang = lang,
                        label = S.t(lang, "Routine Service Date", "रूटीन सर्विस तिथि"),
                        selectedDate = routineDate,
                        onDateSelected = { routineDate = it },
                        testTag = "amc_view_routine_date"
                    )
                    OutlinedTextField(
                        value = valueText,
                        onValueChange = { valueText = it },
                        label = { Text(S.t(lang, "AMC Contract Value (₹)", "AMC मूल्य (₹)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(S.t(lang, "Missed Routine Count", "रूटीन चूक संख्या"), style = MaterialTheme.typography.bodySmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (missedCount > 0) missedCount-- }) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease")
                            }
                            Text("$missedCount", fontFamily = AyamMonoFontFamily, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { missedCount++ }) {
                                Icon(Icons.Default.Add, contentDescription = "Increase")
                            }
                        }
                    }
                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text(S.t(lang, "Notes", "टिप्पणी")) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text("${S.t(lang, "Service", "सर्विस")}: ${contract.equipmentOrService}", style = MaterialTheme.typography.bodySmall)
                    Text("${S.t(lang, "Validity", "वैधता")}: ${contract.startDate} → ${contract.endDate}", style = MaterialTheme.typography.bodySmall, fontFamily = AyamMonoFontFamily)
                    Text("${S.t(lang, "Routine Service Date", "रूटीन सर्विस तिथि")}: ${contract.routineServiceDate.ifBlank { contract.startDate }}", style = MaterialTheme.typography.bodySmall, fontFamily = AyamMonoFontFamily)
                    Text("${S.t(lang, "Contract Value", "अनुबंध राशि")}: ${S.formatCurrency(contract.contractValue)}", style = MaterialTheme.typography.bodyMedium, fontFamily = AyamMonoFontFamily, fontWeight = FontWeight.Bold)
                    Text("${S.t(lang, "Missed Routine Visits", "रूटीन चूक")}: ${contract.missedRoutineCount}/2", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = if (contract.termsAccepted) {
                            S.t(lang, "T&C Accepted (${contract.acceptedAt})", "शर्तें स्वीकृत (${contract.acceptedAt})")
                        } else {
                            S.t(lang, "T&C Pending", "शर्तें लंबित")
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (contract.notes.isNotBlank()) {
                        Text("${S.t(lang, "Notes", "टिप्पणी")}: ${contract.notes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                val termsList = remember(startDate, endDate, routineDate) {
                    AmcContractHelper.bilingualTermsAndConditions(
                        startDate = startDate.ifBlank { contract.startDate },
                        endDate = endDate.ifBlank { contract.endDate },
                        routineServiceDate = routineDate.ifBlank { contract.routineServiceDate.ifBlank { contract.startDate } }
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("amc_view_terms_section")
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = S.t(
                                lang,
                                "Terms & Conditions (English & Hindi)",
                                "नियम एवं शर्तें (अंग्रेज़ी एवं हिंदी)"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        termsList.forEach { pt ->
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = S.t(lang, pt.titleEn, pt.titleHi),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = S.t(lang, pt.bodyEn, pt.bodyHi),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(top = 6.dp))

                // Bottom action buttons: Edit, Save, Delete, Share AMC PDF, Print, Send SMS for Renewal
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { isEditing = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("amc_view_edit_btn")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "Edit", "संपादित"))
                    }
                    Button(
                        onClick = {
                            val updated = contract.copy(
                                equipmentOrService = serviceText.trim().ifBlank { contract.equipmentOrService },
                                startDate = startDate.trim().ifBlank { contract.startDate },
                                endDate = endDate.trim().ifBlank { contract.endDate },
                                routineServiceDate = routineDate.trim().ifBlank { startDate },
                                contractValue = valueText.toDoubleOrNull() ?: contract.contractValue,
                                missedRoutineCount = missedCount,
                                notes = notesText.trim()
                            )
                            onSave(updated)
                            isEditing = false
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("amc_view_save_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "Save", "सेव"))
                    }
                    OutlinedButton(
                        onClick = onDelete,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("amc_view_delete_btn")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "Delete", "हटाएँ"))
                    }
                    FilledTonalButton(
                        onClick = onSharePdf,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("amc_view_share_pdf_btn")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "Share AMC PDF", "AMC PDF शेयर"))
                    }
                    FilledTonalButton(
                        onClick = onPrint,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("amc_view_print_btn")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "Print", "प्रिंट"))
                    }
                    FilledTonalButton(
                        onClick = onSendRenewalSms,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("amc_view_send_sms_btn")
                    ) {
                        Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "Send SMS for Renewal", "रिन्यूअल SMS भेजें"))
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(S.t(lang, "Close", "बंद करें"))
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmcContractCard(
    lang: AppLang,
    contract: AmcContractEntity,
    resolvedCustomerAddress: String = contract.customerAddress,
    todayIso: String = ColdStorageDateHelper.todayIsoDate(),
    isMasterAdmin: Boolean,
    linkedFeeTx: TransactionEntity? = null,
    onAccept: () -> Unit,
    onApprove: (() -> Unit)? = null,
    onBillFees: (() -> Unit)? = null,
    onViewFeeInvoice: (() -> Unit)? = null,
    onPrintApprovedAmc: (() -> Unit)? = null,
    onShareApprovedAmcPdf: (() -> Unit)? = null,
    onEdit: () -> Unit,
    onRenew: () -> Unit,
    onDelete: () -> Unit,
    testTagPrefix: String = "amc"
) {
    val hasEnded = remember(contract.endDate, todayIso) {
        AmcContractHelper.hasContractEnded(contract, todayIso)
    }
    val effectiveStatus = remember(contract, todayIso) {
        AmcContractHelper.effectiveStatus(contract, todayIso)
    }
    val statusTone = when (effectiveStatus) {
        AmcContractStatus.APPROVED_ACTIVE -> BadgeTone.SUCCESS
        AmcContractStatus.PENDING_ADMIN_APPROVAL, AmcContractStatus.RENEWAL_PENDING -> BadgeTone.INFO
        AmcContractStatus.AWAITING_CUSTOMER_ACCEPTANCE -> BadgeTone.WARNING
        AmcContractStatus.EXPIRED -> BadgeTone.DANGER
    }
    val isApprovedForPrint = effectiveStatus == AmcContractStatus.APPROVED_ACTIVE || contract.active
    val effectiveRoutineDate = contract.routineServiceDate.ifBlank { contract.startDate }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_card_${contract.contractId}")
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${contract.contractId} • ${contract.customerName}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${contract.equipmentOrService} • ${contract.customerMobile}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (resolvedCustomerAddress.isNotBlank()) {
                        Text(
                            text = "${S.t(lang, "Address", "पता")}: $resolvedCustomerAddress",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                StatusBadge(S.amcStatus(lang, effectiveStatus), statusTone)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${contract.startDate} → ${contract.endDate}",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = AyamMonoFontFamily,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (effectiveRoutineDate.isNotBlank()) {
                        Text(
                            text = S.t(
                                lang,
                                "Routine Service Date: $effectiveRoutineDate",
                                "रूटीन सर्विस तिथि: $effectiveRoutineDate"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AyamMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = S.formatCurrency(contract.contractValue),
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = AyamMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusBadge(
                    text = if (contract.termsAccepted) {
                        S.t(
                            lang,
                            "T&C Accepted${if (contract.acceptedAt.isNotBlank()) " (${contract.acceptedAt})" else ""}",
                            "शर्तें स्वीकृत${if (contract.acceptedAt.isNotBlank()) " (${contract.acceptedAt})" else ""}"
                        )
                    } else {
                        S.t(lang, "Customer Accept Pending", "ग्राहक स्वीकृति शेष")
                    },
                    tone = if (contract.termsAccepted) BadgeTone.SUCCESS else BadgeTone.WARNING
                )
                StatusBadge(
                    text = if (contract.hasFeesInvoice) {
                        S.t(
                            lang,
                            "Fee Billed • ${contract.invoiceNo} (${S.payment(lang, contract.paymentMode)})",
                            "शुल्क बिल • ${contract.invoiceNo} (${S.payment(lang, contract.paymentMode)})"
                        )
                    } else {
                        S.t(lang, "Fee Invoice Pending", "शुल्क बिल शेष")
                    },
                    tone = if (contract.hasFeesInvoice) BadgeTone.SUCCESS else BadgeTone.NEUTRAL
                )
                if (contract.isAmcVoidedByMissedRoutine) {
                    StatusBadge(
                        text = S.t(
                            lang,
                            "AMC Void (Missed ${contract.missedRoutineCount}x)",
                            "AMC अमान्य (${contract.missedRoutineCount} बार चूक)"
                        ),
                        tone = BadgeTone.DANGER
                    )
                } else if (contract.missedRoutineCount > 0) {
                    StatusBadge(
                        text = S.t(
                            lang,
                            "Routine Missed: ${contract.missedRoutineCount}/2",
                            "रूटीन चूक: ${contract.missedRoutineCount}/2"
                        ),
                        tone = BadgeTone.WARNING
                    )
                }
                if (contract.renewalCount > 0) {
                    StatusBadge(
                        text = S.t(lang, "Renewal #${contract.renewalCount}", "नवीनीकरण #${contract.renewalCount}"),
                        tone = BadgeTone.INFO
                    )
                }
            }

            if (contract.isAmcVoidedByMissedRoutine) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = S.t(
                                lang,
                                "Routine service missed >2 times: AMC will NOT apply on failure. Standard Service Charges & Changeable Parts rates apply.",
                                "2 बार से अधिक रूटीन सर्विस नहीं कराने पर खराबी होने पर AMC मान्य नहीं होगा — स्टैंडर्ड सर्विस चार्ज व बदले गए पार्ट्स का बिल बनेगा।"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (contract.notes.isNotBlank()) {
                Text(
                    text = contract.notes,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider()

            // Bottom option buttons (replaced former T&C Point #8 + Fees Billing Invoice + Approved Print/PDF)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!isMasterAdmin && !contract.termsAccepted) {
                    Button(
                        onClick = onAccept,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_accept_btn_${contract.contractId}")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(S.t(lang, "Review & Accept T&C", "नियम देखें व स्वीकार करें"))
                    }
                }

                if (isMasterAdmin && contract.termsAccepted && !hasEnded && effectiveStatus != AmcContractStatus.APPROVED_ACTIVE && onApprove != null) {
                    Button(
                        onClick = onApprove,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_approve_btn_${contract.contractId}")
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(S.t(lang, "Approve AMC", "स्वीकृत करें"))
                    }
                }

                if (linkedFeeTx != null && onViewFeeInvoice != null) {
                    FilledTonalButton(
                        onClick = onViewFeeInvoice,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_view_fee_inv_btn_${contract.contractId}")
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(S.t(lang, "Fee Invoice (${contract.invoiceNo})", "शुल्क बिल (${contract.invoiceNo})"))
                    }
                } else if (onBillFees != null) {
                    FilledTonalButton(
                        onClick = onBillFees,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_bill_fee_btn_${contract.contractId}")
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(S.t(lang, "AMC Fee Bill & Invoice", "AMC शुल्क बिल व इनवॉइस"))
                    }
                }

                if (isApprovedForPrint && onPrintApprovedAmc != null) {
                    FilledTonalButton(
                        onClick = onPrintApprovedAmc,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_print_tc_btn_${contract.contractId}")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(S.t(lang, "Print AMC & T&C", "AMC व शर्तें प्रिंट"))
                    }
                }

                if (isApprovedForPrint && onShareApprovedAmcPdf != null) {
                    OutlinedButton(
                        onClick = onShareApprovedAmcPdf,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_pdf_tc_btn_${contract.contractId}")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(S.t(lang, "Share AMC PDF", "AMC PDF शेयर"))
                    }
                }

                if (isMasterAdmin || !contract.termsAccepted) {
                    OutlinedButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_edit_btn_${contract.contractId}")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(S.t(lang, "Edit", "संपादित"))
                    }
                }

                FilledTonalButton(
                    onClick = onRenew,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("${testTagPrefix}_renew_btn_${contract.contractId}")
                ) {
                    Icon(Icons.Default.Autorenew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(S.t(lang, "Renew AMC", "नवीनीकरण (Renew)"))
                }

                // Strictly show Delete button ONLY AFTER contract endDate has passed
                if (hasEnded && isMasterAdmin) {
                    OutlinedButton(
                        onClick = onDelete,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_delete_btn_${contract.contractId}")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = S.t(lang, "Delete Expired AMC", "समाप्त AMC हटाएँ"), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(S.t(lang, "Delete", "हटाएँ"))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmcEditorAndTermsDialog(
    lang: AppLang,
    initialContract: AmcContractEntity,
    isNew: Boolean,
    isRenewal: Boolean = false,
    isMasterAdmin: Boolean,
    currentUser: UserEntity,
    users: List<UserEntity>,
    allowCustomerSwitch: Boolean,
    onDismiss: () -> Unit,
    onSave: (AmcContractEntity) -> Unit
) {
    val todayIso = remember { ColdStorageDateHelper.todayIsoDate() }
    val serviceCategories = remember { AmcContractHelper.serviceBookingCategories() }
    val initialCat = remember(initialContract) {
        initialContract.serviceCategory
            ?: serviceCategories.firstOrNull { cat ->
                initialContract.equipmentOrService.contains(cat.labelEn, ignoreCase = true)
            }
            ?: BookingCategory.ELECTRICIAN
    }

    var selectedCustomerId by remember { mutableStateOf(initialContract.customerId) }
    var custName by remember { mutableStateOf(initialContract.customerName) }
    var custMobile by remember { mutableStateOf(initialContract.customerMobile) }
    var custAddress by remember {
        mutableStateOf(
            initialContract.customerAddress.ifBlank {
                users.firstOrNull { u ->
                    (initialContract.customerId.isNotBlank() && u.uniqueId.equals(initialContract.customerId, true)) ||
                        (initialContract.customerMobile.isNotBlank() && u.mobile == initialContract.customerMobile)
                }?.address.orEmpty().ifBlank {
                    if (!allowCustomerSwitch) currentUser.address else ""
                }
            }
        )
    }
    var selectedCategory by remember { mutableStateOf(initialCat) }
    var vehicleSubType by remember {
        mutableStateOf(
            VehicleSubType.entries.firstOrNull { sub ->
                sub != VehicleSubType.NONE && initialContract.equipmentOrService.contains(sub.labelEn, ignoreCase = true)
            } ?: VehicleSubType.TRACTOR_HAL
        )
    }
    var serviceUnitDetail by remember {
        mutableStateOf(
            initialContract.equipmentOrService.substringAfter(" — ", "").trim()
        )
    }
    var startDate by remember {
        mutableStateOf(initialContract.startDate.ifBlank { todayIso })
    }
    var endDate by remember {
        mutableStateOf(initialContract.endDate.ifBlank { ColdStorageDateHelper.plusDaysIso(todayIso, 365) })
    }
    var routineServiceDate by remember {
        mutableStateOf(initialContract.routineServiceDate.ifBlank { initialContract.startDate.ifBlank { todayIso } })
    }
    var missedRoutineCount by remember { mutableIntStateOf(initialContract.missedRoutineCount) }
    var paymentMode by remember { mutableStateOf(initialContract.paymentMode) }
    var valueStr by remember {
        val initVal = if (initialContract.contractValue > 0.0) {
            initialContract.contractValue
        } else {
            AmcContractHelper.defaultContractValue(initialCat)
        }
        mutableStateOf(initVal.toString())
    }
    var valueEditedManually by remember { mutableStateOf(!isNew) }
    var termsAccepted by remember { mutableStateOf(initialContract.termsAccepted) }

    val termsPoints = remember(startDate, endDate, routineServiceDate) {
        AmcContractHelper.bilingualTermsAndConditions(startDate, endDate, routineServiceDate)
    }
    val dateRangeValid = remember(startDate, endDate) {
        val sMs = ColdStorageDateHelper.isoToUtcMillis(startDate)
        val eMs = ColdStorageDateHelper.isoToUtcMillis(endDate)
        sMs != null && eMs != null && eMs >= sMs
    }
    val customerChoices = remember(users) {
        users.filter { it.role != UserRole.ADMIN }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when {
                    isRenewal -> S.t(lang, "Renew AMC Contract", "AMC अनुबंध नवीनीकरण (Renew)")
                    isNew -> S.t(lang, "New AMC Contract", "नया AMC अनुबंध")
                    else -> S.t(lang, "Edit ${initialContract.contractId}", "${initialContract.contractId} संपादित करें")
                }
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (allowCustomerSwitch && customerChoices.isNotEmpty()) {
                    val userOptions = remember(customerChoices, lang) {
                        customerChoices.map { u ->
                            SearchableDropdownOption(
                                value = u.uniqueId,
                                primaryLabel = "${u.name} (${u.uniqueId})",
                                secondaryLabel = "${S.role(lang, u.role)} • ${u.mobile}",
                                searchKeywords = "${u.uniqueId} ${u.name} ${u.mobile} ${u.address} ${u.role.labelEn}",
                                testTag = "amc_user_opt_${u.uniqueId}"
                            )
                        }
                    }
                    SearchableDropdownField(
                        lang = lang,
                        label = S.t(lang, "Select Member / Customer Account", "सदस्य / ग्राहक खाता चुनें"),
                        selectedLabel = if (custName.isNotBlank()) {
                            "$custName (${selectedCustomerId.ifBlank { custMobile }})"
                        } else {
                            S.t(lang, "Tap to select account", "खाता चुनने के लिए टैप करें")
                        },
                        options = userOptions,
                        selectedValue = selectedCustomerId,
                        onSelect = { uid ->
                            customerChoices.firstOrNull { it.uniqueId == uid }?.let { u ->
                                selectedCustomerId = u.uniqueId
                                custName = u.name
                                custMobile = u.mobile
                                custAddress = u.address
                            }
                        },
                        leadingIcon = Icons.Default.Person,
                        searchPlaceholder = S.t(lang, "Search Name, ID or Mobile...", "नाम, ID या मोबाइल खोजें..."),
                        testTagPrefix = "amc_customer_dropdown"
                    )
                    OutlinedTextField(
                        value = custName,
                        onValueChange = { custName = it },
                        label = { Text(S.t(lang, "Customer Name", "ग्राहक नाम")) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("amc_cust_name_input")
                    )
                    OutlinedTextField(
                        value = custMobile,
                        onValueChange = { custMobile = it },
                        label = { Text(S.t(lang, "Mobile Number", "मोबाइल नंबर")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("amc_cust_mobile_input")
                    )
                    OutlinedTextField(
                        value = custAddress,
                        onValueChange = { custAddress = it },
                        label = { Text(S.t(lang, "Customer Address (For AMC Print & Bill)", "ग्राहक का पता (AMC प्रिंट व बिल हेतु)")) },
                        leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("amc_cust_address_input")
                    )
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = S.t(lang, "Saving to Account", "खाते में सेव होगा"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${custName.ifBlank { currentUser.name }} (${selectedCustomerId.ifBlank { currentUser.uniqueId }})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = custMobile.ifBlank { currentUser.mobile },
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = AyamMonoFontFamily
                            )
                        }
                    }
                    OutlinedTextField(
                        value = custAddress,
                        onValueChange = { custAddress = it },
                        label = { Text(S.t(lang, "Service / Customer Address", "सेवा / ग्राहक पता")) },
                        leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("amc_cust_address_input")
                    )
                }

                // Service Booking Dropdown (ALL Bookable Services EXCEPT Grocery items)
                val serviceOptions = remember(lang, serviceCategories) {
                    serviceCategories.map { cat ->
                        SearchableDropdownOption(
                            value = cat,
                            primaryLabel = S.bookingCat(lang, cat),
                            secondaryLabel = if (lang == AppLang.HI) cat.labelEn else cat.labelHi,
                            searchKeywords = "${cat.name} ${cat.labelEn} ${cat.labelHi}",
                            testTag = "amc_service_cat_${cat.name}"
                        )
                    }
                }
                SearchableDropdownField(
                    lang = lang,
                    label = S.t(lang, "Equipment / Service Covered (Excl. Grocery)", "कवर सेवा / उपकरण (किराना छोड़कर)"),
                    selectedLabel = S.bookingCat(lang, selectedCategory),
                    options = serviceOptions,
                    selectedValue = selectedCategory,
                    onSelect = { cat ->
                        selectedCategory = cat
                        if (!valueEditedManually) {
                            valueStr = AmcContractHelper.defaultContractValue(cat).toString()
                        }
                    },
                    leadingIcon = Icons.Default.Build,
                    searchPlaceholder = S.t(lang, "Search Service (Electrician, Tent, Vehicle, Cold Storage...)", "सर्विस खोजें..."),
                    testTagPrefix = "amc_service_cat_dropdown"
                )

                if (selectedCategory == BookingCategory.VEHICLE_BOOKING) {
                    val vehicleOptions = remember(lang) {
                        VehicleSubType.entries.filter { it != VehicleSubType.NONE }.map { v ->
                            SearchableDropdownOption(
                                value = v,
                                primaryLabel = S.vehicleSub(lang, v),
                                secondaryLabel = if (lang == AppLang.HI) v.labelEn else v.labelHi,
                                searchKeywords = "${v.name} ${v.labelEn} ${v.labelHi}",
                                testTag = "amc_vehicle_${v.name}"
                            )
                        }
                    }
                    SearchableDropdownField(
                        lang = lang,
                        label = S.t(lang, "Vehicle / Tractor Type", "वाहन / ट्रैक्टर प्रकार"),
                        selectedLabel = S.vehicleSub(lang, vehicleSubType),
                        options = vehicleOptions,
                        selectedValue = vehicleSubType,
                        onSelect = { vehicleSubType = it },
                        leadingIcon = Icons.Default.DirectionsCar,
                        searchPlaceholder = S.t(lang, "Search Tractor / Thresher / Vehicle...", "ट्रैक्टर / थ्रेशर / वाहन खोजें..."),
                        testTagPrefix = "amc_vehicle_dropdown"
                    )
                }

                OutlinedTextField(
                    value = serviceUnitDetail,
                    onValueChange = { serviceUnitDetail = it },
                    label = {
                        Text(
                            S.t(
                                lang,
                                "Specific Equipment / Location Note (Optional)",
                                "विशेष उपकरण / स्थान विवरण (वैकल्पिक)"
                            )
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("amc_service_detail_input")
                )

                OutlinedTextField(
                    value = valueStr,
                    onValueChange = {
                        valueStr = it
                        valueEditedManually = true
                    },
                    label = { Text(S.t(lang, "Annual Contract Fee / Value (₹)", "वार्षिक AMC शुल्क राशि (₹)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("amc_value_input")
                )

                Text(
                    text = S.t(lang, "Fee Payment Mode", "शुल्क भुगतान माध्यम"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        PaymentMode.CASH,
                        PaymentMode.ONLINE_UPI,
                        PaymentMode.QR_CODE,
                        PaymentMode.ATM_CARD
                    ).forEach { pm ->
                        FilterChip(
                            selected = paymentMode == pm,
                            onClick = { paymentMode = pm },
                            label = { Text(S.payment(lang, pm)) },
                            modifier = Modifier.testTag("amc_dialog_pm_${pm.name}")
                        )
                    }
                }

                if (isMasterAdmin) {
                    Surface(
                        color = if (missedRoutineCount > 2) {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = S.t(
                                        lang,
                                        "Missed Routine Services",
                                        "छूटी हुई रूटीन सर्विस संख्या"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (missedRoutineCount > 0) missedRoutineCount-- },
                                        modifier = Modifier.testTag("amc_missed_dec_btn")
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = S.t(lang, "Decrease", "घटाएँ"))
                                    }
                                    Text(
                                        text = "$missedRoutineCount",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = AyamMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { missedRoutineCount++ },
                                        modifier = Modifier.testTag("amc_missed_inc_btn")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = S.t(lang, "Increase", "बढ़ाएँ"))
                                    }
                                }
                            }
                            if (missedRoutineCount > 2) {
                                Text(
                                    text = S.t(
                                        lang,
                                        "More than 2 routine services missed: AMC void on breakdown — standard Service Charges & Changeable Parts rates apply.",
                                        "2 बार से अधिक रूटीन सर्विस चूक: खराबी आने पर AMC मान्य नहीं — स्टैंडर्ड सर्विस चार्ज व पार्ट्स बिल बनेगा।"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Bilingual 7-Point Terms & Conditions (Point #2 Start/End Dates, Point #3 Routine Service Date & 2-Miss Rule; Point #8 moved to bottom buttons)
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("amc_terms_section")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Gavel,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = S.t(
                                    lang,
                                    "AMC Terms & Conditions (7 Points • EN / HI)",
                                    "AMC नियम एवं शर्तें (7 बिंदु • हिंदी / अंग्रेज़ी)"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        termsPoints.forEach { point ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("amc_tc_point_${point.number}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (lang == AppLang.HI) point.titleHi else point.titleEn,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (lang == AppLang.HI) point.titleEn else point.titleHi,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (lang == AppLang.HI) point.bodyHi else point.bodyEn,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = if (lang == AppLang.HI) point.bodyEn else point.bodyHi,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    if (point.isDateSelectionPoint) {
                                        Spacer(Modifier.size(4.dp))
                                        CalendarDatePickerField(
                                            lang = lang,
                                            label = S.t(lang, "Contract Start Date", "अनुबंध प्रारंभ तिथि"),
                                            selectedDate = startDate,
                                            onDateSelected = { pickedStart ->
                                                startDate = pickedStart
                                                val sMs = ColdStorageDateHelper.isoToUtcMillis(pickedStart)
                                                val eMs = ColdStorageDateHelper.isoToUtcMillis(endDate)
                                                if (sMs != null && (eMs == null || eMs < sMs)) {
                                                    endDate = ColdStorageDateHelper.plusDaysIso(pickedStart, 365)
                                                }
                                            },
                                            testTag = "amc_start_date_picker"
                                        )
                                        CalendarDatePickerField(
                                            lang = lang,
                                            label = S.t(lang, "Contract End Date", "अनुबंध समाप्ति तिथि"),
                                            selectedDate = endDate,
                                            onDateSelected = { pickedEnd ->
                                                endDate = pickedEnd
                                            },
                                            testTag = "amc_end_date_picker"
                                        )
                                        if (!dateRangeValid) {
                                            Text(
                                                text = S.t(
                                                    lang,
                                                    "End Date must be on or after Start Date.",
                                                    "समाप्ति तिथि प्रारंभ तिथि के बराबर या बाद की होनी चाहिए।"
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }

                                    if (point.isRoutineDatePoint) {
                                        Spacer(Modifier.size(4.dp))
                                        CalendarDatePickerField(
                                            lang = lang,
                                            label = S.t(lang, "Routine Service Date", "रूटीन सर्विस तिथि"),
                                            selectedDate = routineServiceDate,
                                            onDateSelected = { pickedRoutine ->
                                                routineServiceDate = pickedRoutine
                                            },
                                            testTag = "amc_routine_date_picker"
                                        )
                                        Surface(
                                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = S.t(
                                                    lang,
                                                    "Important: Missing routine service >2 times voids AMC on failure; Service Charges & Changeable Parts will be billed.",
                                                    "महत्वपूर्ण: 2 बार से अधिक रूटीन सर्विस नहीं कराने पर खराबी होने पर AMC मान्य नहीं होगा; सर्विस चार्ज व पार्ट्स बिल लागू होगा।"
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Customer / Member Terms Acceptance Checkbox
                Surface(
                    onClick = { termsAccepted = !termsAccepted },
                    shape = RoundedCornerShape(10.dp),
                    color = if (termsAccepted) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (termsAccepted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("amc_accept_terms_row")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = termsAccepted,
                            onCheckedChange = { termsAccepted = it },
                            modifier = Modifier.testTag("amc_accept_terms_checkbox")
                        )
                        Spacer(Modifier.width(4.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isMasterAdmin) {
                                    S.t(
                                        lang,
                                        "Customer Accepted All 7 Terms & Conditions",
                                        "ग्राहक द्वारा सभी 7 नियम एवं शर्तें स्वीकृत"
                                    )
                                } else {
                                    S.t(
                                        lang,
                                        "I Accept All 7 Terms & Conditions (Send to Master Admin)",
                                        "मैं सभी 7 नियम व शर्तों को स्वीकार करता/करती हूँ (मास्टर एडमिन को भेजें)"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lang == AppLang.HI) {
                                    "I accept all 7 bilingual Terms & Conditions for this AMC."
                                } else {
                                    "मैं इस AMC की सभी 7 नियम व शर्तों से सहमत हूँ।"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            val cleanName = custName.ifBlank { if (!allowCustomerSwitch) currentUser.name else "" }.trim()
            val cleanId = selectedCustomerId.ifBlank { if (!allowCustomerSwitch) currentUser.uniqueId else "" }.trim()
            val cleanMobile = custMobile.ifBlank { if (!allowCustomerSwitch) currentUser.mobile else "" }.trim()
            val cleanAddress = custAddress.ifBlank { if (!allowCustomerSwitch) currentUser.address else "" }.trim()
            val canSubmit = cleanName.isNotBlank() && dateRangeValid && (isMasterAdmin || termsAccepted)
            Button(
                enabled = canSubmit,
                onClick = {
                    val label = AmcContractHelper.formatCoveredServiceLabel(
                        category = selectedCategory,
                        vehicleSubType = if (selectedCategory == BookingCategory.VEHICLE_BOOKING) vehicleSubType else VehicleSubType.NONE,
                        extraDetail = serviceUnitDetail
                    )
                    val acceptedDate = if (termsAccepted) {
                        initialContract.acceptedAt.ifBlank { todayIso }
                    } else {
                        ""
                    }
                    val targetStatus = when {
                        !termsAccepted -> AmcContractStatus.AWAITING_CUSTOMER_ACCEPTANCE
                        isRenewal && !isMasterAdmin -> AmcContractStatus.RENEWAL_PENDING
                        isMasterAdmin && (initialContract.status == AmcContractStatus.APPROVED_ACTIVE || isNew) ->
                            AmcContractStatus.APPROVED_ACTIVE
                        else -> AmcContractStatus.PENDING_ADMIN_APPROVAL
                    }
                    val targetActive = targetStatus == AmcContractStatus.APPROVED_ACTIVE && termsAccepted
                    val notesSummary = if (termsAccepted) {
                        AmcContractHelper.buildAcceptedNotesSummary(
                            acceptedAtDate = acceptedDate,
                            startDate = startDate,
                            endDate = endDate,
                            routineServiceDate = routineServiceDate
                        )
                    } else {
                        S.t(lang, "Awaiting Customer T&C Acceptance", "ग्राहक नियम स्वीकृति लंबित")
                    }
                    onSave(
                        initialContract.copy(
                            customerId = cleanId,
                            customerName = cleanName,
                            customerMobile = cleanMobile,
                            customerAddress = cleanAddress,
                            equipmentOrService = label,
                            serviceCategoryName = selectedCategory.name,
                            startDate = startDate.trim(),
                            endDate = endDate.trim(),
                            routineServiceDate = routineServiceDate.trim().ifBlank { startDate.trim() },
                            missedRoutineCount = missedRoutineCount,
                            contractValue = valueStr.toDoubleOrNull() ?: AmcContractHelper.defaultContractValue(selectedCategory),
                            paymentModeName = paymentMode.name,
                            active = targetActive,
                            statusName = targetStatus.name,
                            termsAccepted = termsAccepted,
                            acceptedAt = acceptedDate,
                            createdByMemberId = initialContract.createdByMemberId.ifBlank { currentUser.uniqueId },
                            notes = notesSummary
                        )
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("amc_dialog_confirm_btn")
            ) {
                Text(
                    when {
                        isRenewal -> S.t(lang, "Accept & Renew", "स्वीकार कर नवीनीकरण करें")
                        isMasterAdmin -> S.t(lang, "Save AMC", "AMC सेव करें")
                        else -> S.t(lang, "Accept & Submit", "स्वीकार कर भेजें")
                    }
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(S.t(lang, "Cancel", "रद्द करें"))
            }
        }
    )
}
