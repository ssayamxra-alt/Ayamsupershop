package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Keep
@IgnoreExtraProperties
data class CartLineItem(
    val itemId: String = "",
    val itemName: String = "",
    val itemNameHi: String = "",
    val unitName: String = MeasureUnit.QTY.name,
    val quantity: Double = 0.0,
    val rate: Double = 0.0,
    val rateLocked: Boolean = true,
    val manualEntry: Boolean = false,
    val notes: String = ""
) {
    @get:Exclude
    val unit: MeasureUnit
        get() = enumValues<MeasureUnit>().firstOrNull { it.name == unitName } ?: MeasureUnit.QTY

    @get:Exclude
    val isRateLocked: Boolean
        get() = rateLocked

    @get:Exclude
    val isManualEntry: Boolean
        get() = manualEntry

    @get:Exclude
    val lineTotal: Double
        get() = quantity * rate

    fun toMap(): Map<String, Any> = mapOf(
        "itemId" to itemId,
        "itemName" to itemName,
        "itemNameHi" to itemNameHi,
        "unitName" to unitName,
        "quantity" to quantity,
        "rate" to rate,
        "rateLocked" to rateLocked,
        "manualEntry" to manualEntry,
        "notes" to notes
    )
}

@Keep
@IgnoreExtraProperties
data class StoreConfigEntity(
    @DocumentId val configId: String = "store",
    val gstNumber: String = "22AAAAA0000A1Z5",
    val pinSet: Boolean = false,
    val vaultPinHash: String = "",
    val accountNumber: String = "",
    val accountHolderName: String = "",
    val ifscCode: String = "",
    val linkedMobile: String = "",
    val billPrinterId: String = "",
    val billPrinterName: String = "",
    val billPageSizeName: String = PrintPageSize.PAPER_A4.name,
    val barcodePrinterId: String = "",
    val barcodePrinterName: String = "",
    val barcodePageSizeName: String = PrintPageSize.LABEL_50_25.name,
    val storeSyncCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val isPinSet: Boolean
        get() = pinSet

    fun toBankVaultConfig(): BankVaultConfig = BankVaultConfig(
        isPinSet = pinSet,
        accountNumber = accountNumber,
        accountHolderName = accountHolderName,
        ifscCode = ifscCode,
        linkedMobile = linkedMobile
    )

    fun toPrintSettings(): PrintSettings = PrintSettings(
        billPrinterId = billPrinterId,
        billPrinterName = billPrinterName,
        billPageSizeName = billPageSizeName.ifBlank { PrintPageSize.PAPER_A4.name },
        barcodePrinterId = barcodePrinterId,
        barcodePrinterName = barcodePrinterName,
        barcodePageSizeName = barcodePageSizeName.ifBlank { PrintPageSize.LABEL_50_25.name }
    )
}

data class PrintSettings(
    val billPrinterId: String = "",
    val billPrinterName: String = "",
    val billPageSizeName: String = PrintPageSize.PAPER_A4.name,
    val barcodePrinterId: String = "",
    val barcodePrinterName: String = "",
    val barcodePageSizeName: String = PrintPageSize.LABEL_50_25.name
) {
    val billPageSize: PrintPageSize
        get() = enumValues<PrintPageSize>().firstOrNull { it.name == billPageSizeName } ?: PrintPageSize.PAPER_A4

    val barcodePageSize: PrintPageSize
        get() = enumValues<PrintPageSize>().firstOrNull { it.name == barcodePageSizeName } ?: PrintPageSize.LABEL_50_25
}

@Keep
@IgnoreExtraProperties
data class UserEntity(
    @DocumentId val uniqueId: String = "",
    val name: String = "",
    val mobile: String = "",
    val address: String = "",
    val email: String = "",
    val roleName: String = UserRole.CUSTOMER.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val role: UserRole
        get() = enumValues<UserRole>().firstOrNull { it.name == roleName } ?: UserRole.CUSTOMER

    @get:Exclude
    val createdAtMillis: Long
        get() = (createdAt ?: updatedAt)?.toDate()?.time ?: System.currentTimeMillis()

    fun toCreateMap(): Map<String, Any> = mapOf(
        "name" to name.trim().take(120),
        "mobile" to mobile.trim().take(15),
        "address" to address.trim().take(300),
        "email" to email.trim().take(120),
        "roleName" to roleName,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "name" to name.trim().take(120),
        "mobile" to mobile.trim().take(15),
        "address" to address.trim().take(300),
        "email" to email.trim().take(120),
        "roleName" to roleName,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class InventoryItemEntity(
    @DocumentId val itemId: String = "",
    val barcode: String = "",
    val nameEn: String = "",
    val nameHi: String = "",
    val categoryName: String = ItemCategory.GROCERY.name,
    val unitName: String = MeasureUnit.KILOGRAMS.name,
    val sellingPrice: Double = 0.0,
    val buyingRate: Double = 0.0,
    val buyingFromSourceName: String = BuyingFromSource.VENDOR.name,
    val buyingFromPartyName: String = "",
    val purchaseWithGst: Boolean = false,
    val purchaseGstRatePercent: Double = 0.0,
    val stockQty: Double = 0.0,
    val lowStockThreshold: Double = 10.0,
    val fixedPrice: Boolean = true,
    val soldCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val category: ItemCategory
        get() = enumValues<ItemCategory>().firstOrNull { it.name == categoryName } ?: ItemCategory.GROCERY

    @get:Exclude
    val unit: MeasureUnit
        get() = enumValues<MeasureUnit>().firstOrNull { it.name == unitName } ?: MeasureUnit.KILOGRAMS

    @get:Exclude
    val isFixedPrice: Boolean
        get() = fixedPrice

    @get:Exclude
    val buyingFromSource: BuyingFromSource
        get() = enumValues<BuyingFromSource>().firstOrNull { it.name == buyingFromSourceName } ?: BuyingFromSource.VENDOR

    @get:Exclude
    val isPurchaseWithGst: Boolean
        get() = purchaseWithGst || purchaseGstRatePercent > 0.0

    fun toCreateMap(): Map<String, Any> {
        val cleanGstEnabled = purchaseWithGst
        val cleanGstRate = if (cleanGstEnabled) purchaseGstRatePercent.coerceIn(0.0, 100.0) else 0.0
        return mapOf(
            "barcode" to barcode.trim().take(64),
            "nameEn" to nameEn.trim().take(150),
            "nameHi" to nameHi.trim().ifBlank { nameEn.trim() }.take(150),
            "categoryName" to categoryName,
            "unitName" to unitName,
            "sellingPrice" to sellingPrice.coerceAtLeast(0.0),
            "buyingRate" to buyingRate.coerceAtLeast(0.0),
            "buyingFromSourceName" to buyingFromSource.name,
            "buyingFromPartyName" to buyingFromPartyName.trim().take(120),
            "purchaseWithGst" to cleanGstEnabled,
            "purchaseGstRatePercent" to cleanGstRate,
            "stockQty" to stockQty.coerceAtLeast(0.0),
            "lowStockThreshold" to lowStockThreshold.coerceAtLeast(0.0),
            "fixedPrice" to fixedPrice,
            "soldCount" to soldCount.coerceAtLeast(0L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    fun toUpdateMap(): Map<String, Any> {
        val cleanGstEnabled = purchaseWithGst
        val cleanGstRate = if (cleanGstEnabled) purchaseGstRatePercent.coerceIn(0.0, 100.0) else 0.0
        return mapOf(
            "barcode" to barcode.trim().take(64),
            "nameEn" to nameEn.trim().take(150),
            "nameHi" to nameHi.trim().ifBlank { nameEn.trim() }.take(150),
            "categoryName" to categoryName,
            "unitName" to unitName,
            "sellingPrice" to sellingPrice.coerceAtLeast(0.0),
            "buyingRate" to buyingRate.coerceAtLeast(0.0),
            "buyingFromSourceName" to buyingFromSource.name,
            "buyingFromPartyName" to buyingFromPartyName.trim().take(120),
            "purchaseWithGst" to cleanGstEnabled,
            "purchaseGstRatePercent" to cleanGstRate,
            "stockQty" to stockQty.coerceAtLeast(0.0),
            "lowStockThreshold" to lowStockThreshold.coerceAtLeast(0.0),
            "fixedPrice" to fixedPrice,
            "soldCount" to soldCount.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

object UnitConversionHelper {
    private val weightGrams = mapOf(
        MeasureUnit.GRAM to 1.0,
        MeasureUnit.KILOGRAMS to 1000.0,
        MeasureUnit.QUINTAL to 100000.0
    )
    private val volumeMl = mapOf(
        MeasureUnit.ML to 1.0,
        MeasureUnit.LTR to 1000.0
    )
    private val lengthMetres = mapOf(
        MeasureUnit.METRE to 1.0,
        MeasureUnit.KILOMETRES to 1000.0
    )
    private val countPieces = mapOf(
        MeasureUnit.NO to 1.0,
        MeasureUnit.PCS to 1.0,
        MeasureUnit.QTY to 1.0,
        MeasureUnit.HALF_DOZEN to 6.0,
        MeasureUnit.DOZEN to 12.0
    )

    fun convertQuantity(qty: Double, from: MeasureUnit, to: MeasureUnit): Double {
        if (from == to) return qty
        val groups = listOf(weightGrams, volumeMl, lengthMetres, countPieces)
        for (group in groups) {
            val fromFactor = group[from]
            val toFactor = group[to]
            if (fromFactor != null && toFactor != null) {
                return qty * (fromFactor / toFactor)
            }
        }
        return qty
    }

    fun convertRate(ratePerBaseUnit: Double, baseUnit: MeasureUnit, targetUnit: MeasureUnit): Double {
        if (baseUnit == targetUnit) return ratePerBaseUnit
        val factor = convertQuantity(1.0, targetUnit, baseUnit)
        return GstBillingCalculator.round2(ratePerBaseUnit * factor)
    }
}

@Keep
data class GstBillBreakdown(
    val gstEnabled: Boolean,
    val gstRatePercent: Double,
    val subtotal: Double,
    val gstAmount: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val grandTotal: Double
)

object GstBillingCalculator {
    fun round2(value: Double): Double = kotlin.math.round(value * 100.0) / 100.0

    fun calculate(subtotal: Double, gstEnabled: Boolean, gstRatePercent: Double): GstBillBreakdown {
        val cleanSub = round2(subtotal.coerceAtLeast(0.0))
        val cleanRate = if (gstEnabled) round2(gstRatePercent.coerceIn(0.0, 100.0)) else 0.0
        val gst = if (gstEnabled && cleanRate > 0.0) round2(cleanSub * cleanRate / 100.0) else 0.0
        val cgst = round2(gst / 2.0)
        val sgst = round2(gst - cgst)
        val grandTotal = round2(cleanSub + gst)
        return GstBillBreakdown(
            gstEnabled = gstEnabled,
            gstRatePercent = cleanRate,
            subtotal = cleanSub,
            gstAmount = gst,
            cgstAmount = cgst,
            sgstAmount = sgst,
            grandTotal = grandTotal
        )
    }
}

@Keep
@IgnoreExtraProperties
data class TransactionEntity(
    @DocumentId val invoiceNo: String = "",
    val typeName: String = TransactionType.CUSTOMER_SELL.name,
    val partyId: String = "",
    val partyName: String = "",
    val partyMobile: String = "",
    val partyAddress: String = "",
    val handledById: String = "",
    val handledByName: String = "",
    val items: List<CartLineItem> = emptyList(),
    val subtotal: Double = 0.0,
    val gstAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val gstEnabled: Boolean = false,
    val gstRatePercent: Double = 0.0,
    val storeGstinSnapshot: String = "",
    val partyGstin: String = "",
    val paymentModeName: String = PaymentMode.CASH.name,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val type: TransactionType
        get() = enumValues<TransactionType>().firstOrNull { it.name == typeName } ?: TransactionType.CUSTOMER_SELL

    @get:Exclude
    val paymentMode: PaymentMode
        get() = enumValues<PaymentMode>().firstOrNull { it.name == paymentModeName } ?: PaymentMode.CASH

    @get:Exclude
    val isGstInvoice: Boolean
        get() = gstEnabled || gstAmount > 0.0

    @get:Exclude
    val cgstAmount: Double
        get() = if (isGstInvoice) GstBillingCalculator.round2(gstAmount / 2.0) else 0.0

    @get:Exclude
    val sgstAmount: Double
        get() = if (isGstInvoice) GstBillingCalculator.round2(gstAmount - cgstAmount) else 0.0

    fun resolvedStoreGstin(fallbackStoreGst: String): String =
        if (!isGstInvoice) "" else storeGstinSnapshot.ifBlank { fallbackStoreGst.trim() }

    @get:Exclude
    val createdAtMillis: Long
        get() = (createdAt ?: updatedAt)?.toDate()?.time ?: System.currentTimeMillis()

    fun toCreateMap(): Map<String, Any> = mapOf(
        "typeName" to typeName,
        "partyId" to partyId.take(64),
        "partyName" to partyName.ifBlank { "Walk-in Party" }.take(120),
        "partyMobile" to partyMobile.take(20),
        "partyAddress" to partyAddress.take(300),
        "handledById" to handledById.take(64),
        "handledByName" to handledByName.ifBlank { "Store Operator" }.take(120),
        "items" to items.take(100).map { it.toMap() },
        "subtotal" to subtotal.coerceAtLeast(0.0),
        "gstAmount" to gstAmount.coerceAtLeast(0.0),
        "totalAmount" to totalAmount.coerceAtLeast(0.0),
        "gstEnabled" to gstEnabled,
        "gstRatePercent" to gstRatePercent.coerceIn(0.0, 100.0),
        "storeGstinSnapshot" to storeGstinSnapshot.trim().take(30),
        "partyGstin" to partyGstin.trim().uppercase().take(30),
        "paymentModeName" to paymentModeName,
        "notes" to notes.take(500),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class HomeDeliveryEntity(
    @DocumentId val orderId: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerMobile: String = "",
    val deliveryAddress: String = "",
    val items: List<CartLineItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val paymentModeName: String = PaymentMode.COD.name,
    val homeDelivery: Boolean = true,
    val statusName: String = DeliveryStatus.PENDING.name,
    val assignedStaffId: String = "",
    val assignedStaffName: String = "",
    val assignedStaffMobile: String = "",
    val estimatedTime: String = "35 - 50 mins",
    val invoiceNo: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val paymentMode: PaymentMode
        get() = enumValues<PaymentMode>().firstOrNull { it.name == paymentModeName } ?: PaymentMode.COD

    @get:Exclude
    val status: DeliveryStatus
        get() = enumValues<DeliveryStatus>().firstOrNull { it.name == statusName } ?: DeliveryStatus.PENDING

    @get:Exclude
    val isHomeDelivery: Boolean
        get() = homeDelivery

    @get:Exclude
    val createdAtMillis: Long
        get() = (createdAt ?: updatedAt)?.toDate()?.time ?: System.currentTimeMillis()

    fun toCreateMap(): Map<String, Any> = mapOf(
        "customerId" to customerId.take(64),
        "customerName" to customerName.ifBlank { "Customer" }.take(120),
        "customerMobile" to customerMobile.take(20),
        "deliveryAddress" to deliveryAddress.take(300),
        "items" to items.take(100).map { it.toMap() },
        "totalAmount" to totalAmount.coerceAtLeast(0.0),
        "paymentModeName" to paymentModeName,
        "homeDelivery" to homeDelivery,
        "statusName" to statusName,
        "assignedStaffId" to assignedStaffId.take(64),
        "assignedStaffName" to assignedStaffName.take(120),
        "assignedStaffMobile" to assignedStaffMobile.take(20),
        "estimatedTime" to estimatedTime.take(80),
        "invoiceNo" to invoiceNo.take(64),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "statusName" to statusName,
        "paymentModeName" to paymentModeName,
        "assignedStaffId" to assignedStaffId.take(64),
        "assignedStaffName" to assignedStaffName.take(120),
        "assignedStaffMobile" to assignedStaffMobile.take(20),
        "estimatedTime" to estimatedTime.take(80),
        "invoiceNo" to invoiceNo.take(64),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ServiceBookingEntity(
    @DocumentId val bookingId: String = "",
    val rowNumber: Long = 1L,
    val customerId: String = "",
    val customerName: String = "",
    val customerMobile: String = "",
    val customerAddress: String = "",
    val categoryName: String = BookingCategory.ELECTRICIAN.name,
    val vehicleSubTypeName: String = VehicleSubType.NONE.name,
    val workDetailsNo1: String = "",
    val workDetailsNo2: String = "",
    val preferredDate: String = "",
    val exitDate: String = "",
    val storageDays: Int = 0,
    val timeSlotName: String = TimeSlot.MORNING.name,
    val homeService: Boolean = true,
    val items: List<CartLineItem> = emptyList(),
    val estimatedAmount: Double = 0.0,
    val finalAmount: Double = 0.0,
    val paymentModeName: String = PaymentMode.CASH.name,
    val statusName: String = BookingStatus.PENDING.name,
    val assignedMemberId: String = "",
    val assignedMemberName: String = "",
    val assignedMemberMobile: String = "",
    val openColdStoragePool: Boolean = false,
    val invoiceNo: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val category: BookingCategory
        get() = enumValues<BookingCategory>().firstOrNull { it.name == categoryName } ?: BookingCategory.ELECTRICIAN

    @get:Exclude
    val vehicleSubType: VehicleSubType
        get() = enumValues<VehicleSubType>().firstOrNull { it.name == vehicleSubTypeName } ?: VehicleSubType.NONE

    @get:Exclude
    val timeSlot: TimeSlot
        get() = enumValues<TimeSlot>().firstOrNull { it.name == timeSlotName } ?: TimeSlot.MORNING

    @get:Exclude
    val paymentMode: PaymentMode
        get() = enumValues<PaymentMode>().firstOrNull { it.name == paymentModeName } ?: PaymentMode.CASH

    @get:Exclude
    val status: BookingStatus
        get() = enumValues<BookingStatus>().firstOrNull { it.name == statusName } ?: BookingStatus.PENDING

    @get:Exclude
    val isHomeService: Boolean
        get() = homeService

    @get:Exclude
    val isOpenColdStoragePool: Boolean
        get() = openColdStoragePool || assignedMemberId == ColdStorageConstants.UNASSIGNED_POOL_ID

    @get:Exclude
    val createdAtMillis: Long
        get() = (createdAt ?: updatedAt)?.toDate()?.time ?: System.currentTimeMillis()

    fun toCreateMap(): Map<String, Any> = mapOf(
        "rowNumber" to rowNumber.coerceAtLeast(1L),
        "customerId" to customerId.take(64),
        "customerName" to customerName.ifBlank { "Customer" }.take(120),
        "customerMobile" to customerMobile.take(20),
        "customerAddress" to customerAddress.take(300),
        "categoryName" to categoryName,
        "vehicleSubTypeName" to vehicleSubTypeName,
        "workDetailsNo1" to workDetailsNo1.ifBlank { "Service request" }.take(1000),
        "workDetailsNo2" to workDetailsNo2.take(1000),
        "preferredDate" to preferredDate.ifBlank { ColdStorageDateHelper.todayIsoDate() }.take(40),
        "exitDate" to exitDate.take(40),
        "storageDays" to storageDays.coerceAtLeast(0),
        "timeSlotName" to timeSlotName,
        "homeService" to homeService,
        "items" to items.take(100).map { it.toMap() },
        "estimatedAmount" to estimatedAmount.coerceAtLeast(0.0),
        "finalAmount" to finalAmount.coerceAtLeast(0.0),
        "paymentModeName" to paymentModeName,
        "statusName" to statusName,
        "assignedMemberId" to assignedMemberId.take(64),
        "assignedMemberName" to assignedMemberName.take(120),
        "assignedMemberMobile" to assignedMemberMobile.take(20),
        "openColdStoragePool" to openColdStoragePool,
        "invoiceNo" to invoiceNo.take(64),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "categoryName" to categoryName,
        "vehicleSubTypeName" to vehicleSubTypeName,
        "workDetailsNo1" to workDetailsNo1.ifBlank { "Service request" }.take(1000),
        "workDetailsNo2" to workDetailsNo2.take(1000),
        "preferredDate" to preferredDate.ifBlank { ColdStorageDateHelper.todayIsoDate() }.take(40),
        "exitDate" to exitDate.take(40),
        "storageDays" to storageDays.coerceAtLeast(0),
        "timeSlotName" to timeSlotName,
        "homeService" to homeService,
        "items" to items.take(100).map { it.toMap() },
        "estimatedAmount" to estimatedAmount.coerceAtLeast(0.0),
        "finalAmount" to finalAmount.coerceAtLeast(0.0),
        "paymentModeName" to paymentModeName,
        "statusName" to statusName,
        "assignedMemberId" to assignedMemberId.take(64),
        "assignedMemberName" to assignedMemberName.take(120),
        "assignedMemberMobile" to assignedMemberMobile.take(20),
        "openColdStoragePool" to openColdStoragePool,
        "invoiceNo" to invoiceNo.take(64),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class FarmerSellListingEntity(
    @DocumentId val listingId: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val farmerMobile: String = "",
    val farmerAddress: String = "",
    val items: List<CartLineItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val takenFromHome: Boolean = false,
    val paymentModeName: String = PaymentMode.CASH.name,
    val statusName: String = ProduceStatus.PENDING.name,
    val assignedStaffId: String = "",
    val assignedStaffName: String = "",
    val invoiceNo: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val paymentMode: PaymentMode
        get() = enumValues<PaymentMode>().firstOrNull { it.name == paymentModeName } ?: PaymentMode.CASH

    @get:Exclude
    val status: ProduceStatus
        get() = enumValues<ProduceStatus>().firstOrNull { it.name == statusName } ?: ProduceStatus.PENDING

    @get:Exclude
    val createdAtMillis: Long
        get() = (createdAt ?: updatedAt)?.toDate()?.time ?: System.currentTimeMillis()

    fun toCreateMap(): Map<String, Any> = mapOf(
        "farmerId" to farmerId.take(64),
        "farmerName" to farmerName.ifBlank { "Farmer" }.take(120),
        "farmerMobile" to farmerMobile.take(20),
        "farmerAddress" to farmerAddress.take(300),
        "items" to items.take(100).map { it.toMap() },
        "totalAmount" to totalAmount.coerceAtLeast(0.0),
        "takenFromHome" to takenFromHome,
        "paymentModeName" to paymentModeName,
        "statusName" to statusName,
        "assignedStaffId" to assignedStaffId.take(64),
        "assignedStaffName" to assignedStaffName.take(120),
        "invoiceNo" to invoiceNo.take(64),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "statusName" to statusName,
        "paymentModeName" to paymentModeName,
        "assignedStaffId" to assignedStaffId.take(64),
        "assignedStaffName" to assignedStaffName.take(120),
        "invoiceNo" to invoiceNo.take(64),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class AmcContractEntity(
    @DocumentId val contractId: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerMobile: String = "",
    val customerAddress: String = "",
    val equipmentOrService: String = "",
    val serviceCategoryName: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val routineServiceDate: String = "",
    val missedRoutineCount: Int = 0,
    val contractValue: Double = 0.0,
    val active: Boolean = true,
    val statusName: String = AmcContractStatus.PENDING_ADMIN_APPROVAL.name,
    val termsAccepted: Boolean = false,
    val acceptedAt: String = "",
    val createdByMemberId: String = "",
    val renewalCount: Int = 0,
    val invoiceNo: String = "",
    val paymentModeName: String = PaymentMode.CASH.name,
    val feesPaid: Boolean = false,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val isActive: Boolean
        get() = active

    @get:Exclude
    val serviceCategory: BookingCategory?
        get() = enumValues<BookingCategory>().firstOrNull { it.name == serviceCategoryName }

    @get:Exclude
    val status: AmcContractStatus
        get() = enumValues<AmcContractStatus>().firstOrNull { it.name == statusName }
            ?: if (active) AmcContractStatus.APPROVED_ACTIVE else AmcContractStatus.PENDING_ADMIN_APPROVAL

    @get:Exclude
    val paymentMode: PaymentMode
        get() = enumValues<PaymentMode>().firstOrNull { it.name == paymentModeName } ?: PaymentMode.CASH

    @get:Exclude
    val hasFeesInvoice: Boolean
        get() = invoiceNo.isNotBlank()

    @get:Exclude
    val isAmcVoidedByMissedRoutine: Boolean
        get() = missedRoutineCount > 2

    fun toCreateMap(): Map<String, Any> = mapOf(
        "customerId" to customerId.take(64),
        "customerName" to customerName.ifBlank { "Customer" }.take(120),
        "customerMobile" to customerMobile.take(20),
        "customerAddress" to customerAddress.take(300),
        "equipmentOrService" to equipmentOrService.ifBlank { BookingCategory.ELECTRICIAN.labelEn }.take(200),
        "serviceCategoryName" to (serviceCategory?.name ?: ""),
        "startDate" to startDate.ifBlank { ColdStorageDateHelper.todayIsoDate() }.take(40),
        "endDate" to endDate.ifBlank { ColdStorageDateHelper.plusDaysIso(ColdStorageDateHelper.todayIsoDate(), 365) }.take(40),
        "routineServiceDate" to routineServiceDate.ifBlank { startDate.ifBlank { ColdStorageDateHelper.todayIsoDate() } }.take(40),
        "missedRoutineCount" to missedRoutineCount.coerceAtLeast(0),
        "contractValue" to contractValue.coerceAtLeast(0.0),
        "active" to active,
        "statusName" to status.name,
        "termsAccepted" to termsAccepted,
        "acceptedAt" to acceptedAt.take(40),
        "createdByMemberId" to createdByMemberId.take(64),
        "renewalCount" to renewalCount.coerceAtLeast(0),
        "invoiceNo" to invoiceNo.take(64),
        "paymentModeName" to paymentMode.name,
        "feesPaid" to feesPaid,
        "notes" to notes.take(1500),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "customerId" to customerId.take(64),
        "customerName" to customerName.ifBlank { "Customer" }.take(120),
        "customerMobile" to customerMobile.take(20),
        "customerAddress" to customerAddress.take(300),
        "equipmentOrService" to equipmentOrService.ifBlank { BookingCategory.ELECTRICIAN.labelEn }.take(200),
        "serviceCategoryName" to (serviceCategory?.name ?: ""),
        "startDate" to startDate.ifBlank { ColdStorageDateHelper.todayIsoDate() }.take(40),
        "endDate" to endDate.ifBlank { ColdStorageDateHelper.plusDaysIso(ColdStorageDateHelper.todayIsoDate(), 365) }.take(40),
        "routineServiceDate" to routineServiceDate.ifBlank { startDate.ifBlank { ColdStorageDateHelper.todayIsoDate() } }.take(40),
        "missedRoutineCount" to missedRoutineCount.coerceAtLeast(0),
        "contractValue" to contractValue.coerceAtLeast(0.0),
        "active" to active,
        "statusName" to status.name,
        "termsAccepted" to termsAccepted,
        "acceptedAt" to acceptedAt.take(40),
        "createdByMemberId" to createdByMemberId.take(64),
        "renewalCount" to renewalCount.coerceAtLeast(0),
        "invoiceNo" to invoiceNo.take(64),
        "paymentModeName" to paymentMode.name,
        "feesPaid" to feesPaid,
        "notes" to notes.take(1500),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class StoreDirectoryEntity(
    @DocumentId val storeCode: String = "",
    val storeName: String = "",
    val ownerUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "storeName" to storeName.ifBlank { "Ayam Super Shop" }.take(150),
        "ownerUid" to ownerUid.take(128),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "storeName" to storeName.ifBlank { "Ayam Super Shop" }.take(150),
        "ownerUid" to ownerUid.take(128),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SharedStoreRegistrationEntity(
    @DocumentId val registrationId: String = "",
    val storeCode: String = "",
    val storeOwnerUid: String = "",
    val submittedByUid: String = "",
    val profileId: String = "",
    val name: String = "",
    val mobile: String = "",
    val address: String = "",
    val roleName: String = UserRole.CUSTOMER.name,
    val syncedByAdmin: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val role: UserRole
        get() = enumValues<UserRole>().firstOrNull { it.name == roleName } ?: UserRole.CUSTOMER

    fun toCreateMap(): Map<String, Any> = mapOf(
        "storeCode" to storeCode.trim().uppercase().take(40),
        "storeOwnerUid" to storeOwnerUid.take(128),
        "submittedByUid" to submittedByUid.take(128),
        "profileId" to profileId.take(64),
        "name" to name.ifBlank { "Customer" }.take(120),
        "mobile" to mobile.take(15),
        "address" to address.take(300),
        "roleName" to role.name,
        "syncedByAdmin" to syncedByAdmin,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toAdminSyncedUpdateMap(assignedProfileId: String): Map<String, Any> = mapOf(
        "profileId" to assignedProfileId.take(64),
        "syncedByAdmin" to true,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

enum class StoreSyncLinkStatus {
    LINKING,
    LINKED,
    CONFLICT,
    ERROR
}

data class StoreSyncLinkState(
    val status: StoreSyncLinkStatus = StoreSyncLinkStatus.LINKING,
    val activeCode: String = "",
    val message: String = ""
)

data class SharedSyncResult(
    val importedCount: Int = 0,
    val linkedExistingCount: Int = 0,
    val pendingBeforeSync: Int = 0
)

data class RegistrationOutcome(
    val user: UserEntity,
    val sharedSynced: Boolean,
    val resolvedStoreCode: String,
    val syncWarning: String? = null
)

object StoreSyncCodeHelper {
    const val DEFAULT_CODE = "AYAM497225"

    fun normalize(raw: String): String {
        val clean = raw.trim().uppercase().replace(Regex("[^A-Z0-9_-]"), "").take(32)
        return if (clean.length >= 3) clean else DEFAULT_CODE
    }

    fun buildPersonalStoreCode(ownerUid: String): String {
        val alphaNum = ownerUid.trim().uppercase().filter { it.isLetterOrDigit() }
        val suffix = alphaNum.take(6).ifBlank { "STORE1" }
        return "AYAM-$suffix"
    }
}

@Keep
@IgnoreExtraProperties
data class HardwareDeviceEntity(
    @DocumentId val deviceId: String = "",
    val deviceName: String = "",
    val hardwareTypeName: String = HardwareType.WEIGHING_SCALE.name,
    val connectionInterfaceName: String = HardwareInterface.RS232_SERIAL.name,
    val machineSerialNumber: String = "",
    val portOrMacAddress: String = "",
    val statusName: String = ConnectionStatus.STANDBY.name,
    val defaultPageSizeName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val hardwareType: HardwareType
        get() = enumValues<HardwareType>().firstOrNull { it.name == hardwareTypeName } ?: HardwareType.WEIGHING_SCALE

    @get:Exclude
    val connectionInterface: HardwareInterface
        get() = enumValues<HardwareInterface>().firstOrNull { it.name == connectionInterfaceName } ?: HardwareInterface.RS232_SERIAL

    @get:Exclude
    val status: ConnectionStatus
        get() = enumValues<ConnectionStatus>().firstOrNull { it.name == statusName } ?: ConnectionStatus.STANDBY

    @get:Exclude
    val defaultPageSize: PrintPageSize?
        get() = enumValues<PrintPageSize>().firstOrNull { it.name == defaultPageSizeName }

    fun toCreateMap(): Map<String, Any> = mapOf(
        "deviceName" to deviceName.ifBlank { "POS Device" }.take(120),
        "hardwareTypeName" to hardwareTypeName,
        "connectionInterfaceName" to connectionInterfaceName,
        "machineSerialNumber" to machineSerialNumber.ifBlank { "SN-001" }.take(80),
        "portOrMacAddress" to portOrMacAddress.take(120),
        "statusName" to statusName,
        "defaultPageSizeName" to defaultPageSizeName.take(64),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "deviceName" to deviceName.ifBlank { "POS Device" }.take(120),
        "hardwareTypeName" to hardwareTypeName,
        "connectionInterfaceName" to connectionInterfaceName,
        "machineSerialNumber" to machineSerialNumber.ifBlank { "SN-001" }.take(80),
        "portOrMacAddress" to portOrMacAddress.take(120),
        "statusName" to statusName,
        "defaultPageSizeName" to defaultPageSizeName.take(64),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class VaultLedgerEntryEntity(
    @DocumentId val entryId: String = "",
    val invoiceNo: String = "",
    val credit: Boolean = true,
    val amount: Double = 0.0,
    val paymentModeName: String = PaymentMode.CASH.name,
    val description: String = "",
    val settledToAccount: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val isCredit: Boolean
        get() = credit

    @get:Exclude
    val paymentMode: PaymentMode
        get() = enumValues<PaymentMode>().firstOrNull { it.name == paymentModeName } ?: PaymentMode.CASH

    @get:Exclude
    val createdAtMillis: Long
        get() = (createdAt ?: updatedAt)?.toDate()?.time ?: System.currentTimeMillis()

    fun toCreateMap(): Map<String, Any> = mapOf(
        "invoiceNo" to invoiceNo.ifBlank { "TXN" }.take(64),
        "credit" to credit,
        "amount" to amount.coerceAtLeast(0.0),
        "paymentModeName" to paymentModeName,
        "description" to description.take(300),
        "settledToAccount" to settledToAccount.take(120),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "amount" to amount.coerceAtLeast(0.0),
        "description" to description.take(300),
        "paymentModeName" to paymentModeName,
        "settledToAccount" to settledToAccount.take(120),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class BankAccountEntity(
    @DocumentId val bankId: String = "",
    val bankName: String = "",
    val accountNumber: String = "",
    val accountHolderName: String = "",
    val ifscCode: String = "",
    val linkedMobile: String = "",
    val upiId: String = "",
    val primary: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val isPrimary: Boolean
        get() = primary

    @get:Exclude
    val createdAtMillis: Long
        get() = (createdAt ?: updatedAt)?.toDate()?.time ?: System.currentTimeMillis()

    fun toCreateMap(): Map<String, Any> = mapOf(
        "bankName" to bankName.trim().take(120),
        "accountNumber" to accountNumber.trim().take(40),
        "accountHolderName" to accountHolderName.trim().take(120),
        "ifscCode" to ifscCode.trim().uppercase().take(20),
        "linkedMobile" to linkedMobile.trim().take(20),
        "upiId" to upiId.trim().take(100),
        "primary" to primary,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "bankName" to bankName.trim().take(120),
        "accountNumber" to accountNumber.trim().take(40),
        "accountHolderName" to accountHolderName.trim().take(120),
        "ifscCode" to ifscCode.trim().uppercase().take(20),
        "linkedMobile" to linkedMobile.trim().take(20),
        "upiId" to upiId.trim().take(100),
        "primary" to primary,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

data class BankVaultConfig(
    val isPinSet: Boolean = false,
    val accountNumber: String = "",
    val accountHolderName: String = "",
    val ifscCode: String = "",
    val linkedMobile: String = ""
)

data class VaultMethodBreakdown(
    val sellingAmount: Double = 0.0,
    val buyingAmount: Double = 0.0
) {
    val profitAmount: Double
        get() = GstBillingCalculator.round2((sellingAmount - buyingAmount).coerceAtLeast(0.0))

    val lossAmount: Double
        get() = GstBillingCalculator.round2((buyingAmount - sellingAmount).coerceAtLeast(0.0))
}

data class VaultFinancialSummary(
    val sellingInvoices: List<TransactionEntity> = emptyList(),
    val buyingInvoices: List<TransactionEntity> = emptyList(),
    val cash: VaultMethodBreakdown = VaultMethodBreakdown(),
    val upi: VaultMethodBreakdown = VaultMethodBreakdown(),
    val atmCard: VaultMethodBreakdown = VaultMethodBreakdown(),
    val totalSellingCredit: Double = 0.0,
    val totalBuyingDebit: Double = 0.0
) {
    val totalProfitAmount: Double
        get() = GstBillingCalculator.round2((totalSellingCredit - totalBuyingDebit).coerceAtLeast(0.0))

    val totalLossAmount: Double
        get() = GstBillingCalculator.round2((totalBuyingDebit - totalSellingCredit).coerceAtLeast(0.0))
}

object VaultSummaryCalculator {
    private val sellingTypes = setOf(
        TransactionType.CUSTOMER_SELL,
        TransactionType.DELIVERY_ORDER,
        TransactionType.SERVICE_BILL
    )

    private val buyingTypes = setOf(
        TransactionType.FARMER_BUY,
        TransactionType.VENDOR_BUY
    )

    fun isSellingInvoice(tx: TransactionEntity): Boolean = tx.type in sellingTypes

    fun isBuyingInvoice(tx: TransactionEntity): Boolean = tx.type in buyingTypes

    fun compute(
        transactions: List<TransactionEntity>,
        startMillis: Long = 0L
    ): VaultFinancialSummary {
        val periodTx = if (startMillis <= 0L) {
            transactions
        } else {
            transactions.filter { it.createdAtMillis >= startMillis }
        }
        val selling = periodTx.filter { isSellingInvoice(it) }
        val buying = periodTx.filter { isBuyingInvoice(it) }

        fun breakdownFor(modes: Set<PaymentMode>): VaultMethodBreakdown {
            val s = GstBillingCalculator.round2(
                selling.filter { it.paymentMode in modes }.sumOf { it.totalAmount }
            )
            val b = GstBillingCalculator.round2(
                buying.filter { it.paymentMode in modes }.sumOf { it.totalAmount }
            )
            return VaultMethodBreakdown(sellingAmount = s, buyingAmount = b)
        }

        val cash = breakdownFor(setOf(PaymentMode.CASH, PaymentMode.COD))
        val upi = breakdownFor(setOf(PaymentMode.ONLINE_UPI, PaymentMode.QR_CODE))
        val atm = breakdownFor(setOf(PaymentMode.ATM_CARD))

        val totalSelling = GstBillingCalculator.round2(selling.sumOf { it.totalAmount })
        val totalBuying = GstBillingCalculator.round2(buying.sumOf { it.totalAmount })

        return VaultFinancialSummary(
            sellingInvoices = selling,
            buyingInvoices = buying,
            cash = cash,
            upi = upi,
            atmCard = atm,
            totalSellingCredit = totalSelling,
            totalBuyingDebit = totalBuying
        )
    }
}

data class OtpSessionState(
    val identifier: String = "",
    val resolvedUser: UserEntity? = null,
    val generatedOtp: String = "",
    val expiresAtMillis: Long = 0L,
    val isOtpSent: Boolean = false,
    val dispatchNotice: String = ""
)

object ColdStorageConstants {
    const val UNASSIGNED_POOL_ID = "POOL_ALL_STAFF"
}

object ColdStorageDateHelper {
    private const val ONE_DAY_MILLIS = 86_400_000L

    private fun utcDateFormat(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }

    fun todayIsoDate(nowMillis: Long = System.currentTimeMillis()): String {
        val localCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0
            )
            set(Calendar.MILLISECOND, 0)
        }
        return utcDateFormat().format(utcCal.time)
    }

    fun utcMillisToIsoDate(utcMillis: Long): String =
        utcDateFormat().format(Date(utcMillis))

    fun isoToUtcMillis(isoDate: String): Long? {
        val clean = isoDate.trim()
        if (clean.isEmpty()) return null
        return runCatching { utcDateFormat().parse(clean)?.time }.getOrNull()
    }

    fun plusDaysIso(startIso: String, days: Int): String {
        val startMs = isoToUtcMillis(startIso) ?: return ""
        return utcMillisToIsoDate(startMs + days.coerceAtLeast(0) * ONE_DAY_MILLIS)
    }

    fun calculateDaysBetween(startIso: String, endIso: String): Int {
        val startMs = isoToUtcMillis(startIso) ?: return 0
        val endMs = isoToUtcMillis(endIso) ?: return 0
        if (endMs < startMs) return 0
        val diffDays = ((endMs - startMs) / ONE_DAY_MILLIS).toInt()
        return diffDays.coerceAtLeast(1)
    }

    fun extractRatePerDay(line: CartLineItem, fallbackRatePerDay: Double = ColdStorageChamberType.CHILLED_PRODUCE.ratePerDay): Double {
        val marker = "CS_RATE:"
        val idx = line.notes.indexOf(marker)
        if (idx >= 0) {
            val raw = line.notes.substring(idx + marker.length).substringBefore("|").trim()
            raw.toDoubleOrNull()?.takeIf { it > 0.0 }?.let { return it }
        }
        val daysMarker = "CS_DAYS:"
        val dIdx = line.notes.indexOf(daysMarker)
        if (dIdx >= 0) {
            val dRaw = line.notes.substring(dIdx + daysMarker.length).substringBefore("|").trim()
            val d = dRaw.toIntOrNull()?.takeIf { it > 0 }
            if (d != null && line.rate > 0.0) {
                return GstBillingCalculator.round2(line.rate / d)
            }
        }
        return fallbackRatePerDay
    }

    fun recalculateColdStorageItems(
        items: List<CartLineItem>,
        days: Int,
        fallbackRatePerDay: Double = ColdStorageChamberType.CHILLED_PRODUCE.ratePerDay
    ): List<CartLineItem> {
        val safeDays = days.coerceAtLeast(1)
        return items.map { line ->
            if (line.itemId.startsWith("COLD-")) {
                val perDay = extractRatePerDay(line, fallbackRatePerDay)
                val baseTitle = line.itemName.substringBeforeLast(" (").ifBlank { line.itemName }
                val tempHint = line.itemName.substringAfterLast(" (", "").substringBefore(",").trim()
                val updatedTitle = if (tempHint.isNotBlank() && line.itemName.contains("(")) {
                    "$baseTitle ($tempHint, ${safeDays}d)"
                } else {
                    line.itemName
                }
                line.copy(
                    itemName = updatedTitle,
                    rate = GstBillingCalculator.round2(perDay * safeDays),
                    notes = "CS_DAYS:$safeDays|CS_RATE:$perDay"
                )
            } else {
                line
            }
        }
    }
}

object InvoiceRetentionHelper {
    fun cutoffMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.MONTH, -2)
        }
        return cal.timeInMillis
    }

    fun isExpired(tx: TransactionEntity, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val ts = tx.createdAt?.toDate()?.time ?: return false
        return ts < cutoffMillis(nowMillis)
    }

    fun filterActive(
        transactions: List<TransactionEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<TransactionEntity> = transactions.filter { !isExpired(it, nowMillis) }
}

data class LowStockDraftEntry(
    val itemId: String,
    val itemName: String,
    val itemNameHi: String,
    val category: ItemCategory,
    val baseUnit: MeasureUnit,
    val baseRate: Double,
    val qty: Double,
    val selectedUnit: MeasureUnit,
    val currentStockQty: Double,
    val threshold: Double
) {
    val unitRate: Double
        get() = UnitConversionHelper.convertRate(baseRate, baseUnit, selectedUnit)

    val lineTotal: Double
        get() = GstBillingCalculator.round2(qty.coerceAtLeast(0.0) * unitRate)
}

object LowStockReportHelper {
    fun buildDefaultEntries(inventory: List<InventoryItemEntity>): List<LowStockDraftEntry> =
        inventory
            .filter { it.stockQty <= it.lowStockThreshold && it.lowStockThreshold > 0.0 }
            .sortedWith(compareBy<InventoryItemEntity> { it.category.ordinal }.thenBy { it.nameEn.lowercase() })
            .map { item ->
                val suggestedQty = (item.lowStockThreshold - item.stockQty).coerceAtLeast(1.0)
                val rate = if (item.buyingRate > 0.0) item.buyingRate else item.sellingPrice
                LowStockDraftEntry(
                    itemId = item.itemId,
                    itemName = item.nameEn,
                    itemNameHi = item.nameHi,
                    category = item.category,
                    baseUnit = item.unit,
                    baseRate = rate,
                    qty = suggestedQty,
                    selectedUnit = item.unit,
                    currentStockQty = item.stockQty,
                    threshold = item.lowStockThreshold
                )
            }

    fun groupByCategory(entries: List<LowStockDraftEntry>): Map<ItemCategory, List<LowStockDraftEntry>> =
        entries.groupBy { it.category }

    fun categorySubtotal(entries: List<LowStockDraftEntry>): Double =
        GstBillingCalculator.round2(entries.sumOf { it.lineTotal })

    fun grandTotal(entries: List<LowStockDraftEntry>): Double =
        GstBillingCalculator.round2(entries.sumOf { it.lineTotal })
}

object ManualServiceCartCalculator {
    fun computeTotal(
        quantity: Double,
        price: Double,
        storageDays: Int,
        serviceCharges: Double
    ): Double {
        val qty = quantity.coerceAtLeast(1.0)
        val daysFactor = if (storageDays > 0) storageDays else 1
        val baseTotal = qty * price.coerceAtLeast(0.0) * daysFactor
        return GstBillingCalculator.round2(baseTotal + serviceCharges.coerceAtLeast(0.0))
    }
}

data class BarcodePrintSpec(
    val item: InventoryItemEntity,
    val quantity: Double = 1.0,
    val selectedUnit: MeasureUnit = item.unit,
    val copies: Int = 1
) {
    val safeQuantity: Double
        get() = quantity.coerceAtLeast(0.0)

    val safeCopies: Int
        get() = copies.coerceIn(1, 100)

    val rawUnitRate: Double
        get() = BarcodeLabelCalculator.calculateRawUnitRate(item.sellingPrice, item.unit, selectedUnit)

    val calculatedPrice: Double
        get() = BarcodeLabelCalculator.calculateLabelPrice(item, safeQuantity, selectedUnit)
}

object BarcodeLabelCalculator {
    const val MAX_BATCH_LABELS = 500

    fun formatQuantity(qty: Double): String {
        val clean = qty.coerceAtLeast(0.0)
        return if (kotlin.math.abs(clean - kotlin.math.round(clean)) < 0.0001) {
            kotlin.math.round(clean).toLong().toString()
        } else {
            String.format(Locale.US, "%.3f", clean).trimEnd('0').trimEnd('.')
        }
    }

    fun formatRateDisplay(rate: Double): String {
        val clean = rate.coerceAtLeast(0.0)
        return if (clean in 0.0001..0.9999) {
            String.format(Locale.US, "%.4f", clean).trimEnd('0').trimEnd('.')
        } else {
            String.format(Locale.US, "%.2f", GstBillingCalculator.round2(clean))
        }
    }

    fun calculateRawUnitRate(
        sellingPrice: Double,
        baseUnit: MeasureUnit,
        targetUnit: MeasureUnit
    ): Double {
        val cleanSelling = sellingPrice.coerceAtLeast(0.0)
        if (baseUnit == targetUnit) return cleanSelling
        val factor = UnitConversionHelper.convertQuantity(1.0, targetUnit, baseUnit)
        return (cleanSelling * factor).coerceAtLeast(0.0)
    }

    fun calculateLabelPrice(
        item: InventoryItemEntity,
        quantity: Double,
        targetUnit: MeasureUnit
    ): Double {
        val cleanQty = quantity.coerceAtLeast(0.0)
        val baseEquivalentQty = UnitConversionHelper.convertQuantity(cleanQty, targetUnit, item.unit)
        return GstBillingCalculator.round2(baseEquivalentQty * item.sellingPrice.coerceAtLeast(0.0))
    }

    fun buildLabelQuantityPriceText(line: CartLineItem): String {
        val qtyStr = formatQuantity(line.quantity)
        val totalPrice = GstBillingCalculator.round2(line.lineTotal)
        return "$qtyStr ${line.unit.code} | ₹${String.format(Locale.US, "%.2f", totalPrice)}"
    }

    fun expandBatchToCartLines(
        specs: List<BarcodePrintSpec>,
        maxTotalLabels: Int = MAX_BATCH_LABELS
    ): List<CartLineItem> {
        val result = mutableListOf<CartLineItem>()
        for (spec in specs) {
            if (result.size >= maxTotalLabels) break
            val qty = spec.safeQuantity.takeIf { it > 0.0 } ?: 1.0
            val totalPrice = calculateLabelPrice(spec.item, qty, spec.selectedUnit)
            val effectiveRate = if (qty > 0.0) totalPrice / qty else spec.item.sellingPrice.coerceAtLeast(0.0)
            val copies = spec.safeCopies.coerceAtMost(maxTotalLabels - result.size)
            val priceTag = String.format(Locale.US, "%.2f", totalPrice)
            repeat(copies) {
                result.add(
                    CartLineItem(
                        itemId = spec.item.itemId,
                        itemName = spec.item.nameEn,
                        itemNameHi = spec.item.nameHi,
                        unitName = spec.selectedUnit.name,
                        quantity = qty,
                        rate = effectiveRate,
                        rateLocked = spec.item.isFixedPrice,
                        manualEntry = false,
                        notes = "LBL_QTY:${formatQuantity(qty)} ${spec.selectedUnit.code}|LBL_PRICE:$priceTag"
                    )
                )
            }
        }
        return result
    }
}

data class AmcTermConditionPoint(
    val number: Int,
    val titleEn: String,
    val titleHi: String,
    val bodyEn: String,
    val bodyHi: String,
    val isDateSelectionPoint: Boolean = false,
    val isRoutineDatePoint: Boolean = false
)

object AmcContractHelper {
    /**
     * All bookable Service categories covered by AMC.
     * Grocery / retail shop delivery items are explicitly excluded.
     */
    fun serviceBookingCategories(): List<BookingCategory> = BookingCategory.entries.toList()

    fun defaultContractValue(category: BookingCategory): Double = when (category) {
        BookingCategory.ELECTRICIAN -> 1200.0
        BookingCategory.PLUMBER -> 1200.0
        BookingCategory.APPLIANCE_REPAIR -> 1500.0
        BookingCategory.BICYCLE_SERVICE -> 600.0
        BookingCategory.TENT_HOUSE -> 3500.0
        BookingCategory.VEHICLE_BOOKING -> 4500.0
        BookingCategory.COLD_STORAGE -> 2500.0
    }

    fun formatCoveredServiceLabel(
        category: BookingCategory,
        vehicleSubType: VehicleSubType = VehicleSubType.NONE,
        extraDetail: String = ""
    ): String {
        val base = category.labelEn
        val subPart = if (category == BookingCategory.VEHICLE_BOOKING && vehicleSubType != VehicleSubType.NONE) {
            " (${vehicleSubType.labelEn})"
        } else {
            ""
        }
        val cleanExtra = extraDetail.trim()
        return if (cleanExtra.isNotEmpty()) "$base$subPart — $cleanExtra" else "$base$subPart"
    }

    fun bilingualTermsAndConditions(
        startDate: String,
        endDate: String,
        routineServiceDate: String = startDate
    ): List<AmcTermConditionPoint> {
        val daysCount = ColdStorageDateHelper.calculateDaysBetween(startDate, endDate).coerceAtLeast(1)
        val safeRoutineDate = routineServiceDate.ifBlank { startDate }
        return listOf(
            AmcTermConditionPoint(
                number = 1,
                titleEn = "1. Covered Services Scope (Non-Grocery Only)",
                titleHi = "1. अनुबंध सेवा क्षेत्र (केवल सर्विस — किराना व राशन शामिल नहीं)",
                bodyEn = "This AMC covers annual preventive maintenance, inspection, and servicing under the selected Service Booking category (Electrician, Plumber, Electric Appliance Repair, Bicycle Service, Tent House Booking, Vehicle & Tractor Booking, or Cold Storage). Retail grocery/kirana orders are strictly excluded.",
                bodyHi = "यह AMC चयनित सर्विस बुकिंग श्रेणी (इलेक्ट्रीशियन, प्लंबर, विद्युत उपकरण मरम्मत, साइकिल सर्विस, टेंट हाउस, वाहन व ट्रैक्टर बुकिंग या कोल्ड स्टोरेज) की वार्षिक जाँच व रखरखाव के लिए है। किराना व राशन आइटम ऑर्डर इसमें शामिल नहीं हैं।"
            ),
            AmcTermConditionPoint(
                number = 2,
                titleEn = "2. Contract Start Date & End Date ($startDate → $endDate • $daysCount days)",
                titleHi = "2. अनुबंध प्रारंभ व समाप्ति तिथि ($startDate → $endDate • $daysCount दिन)",
                bodyEn = "Select exact Contract Start Date and End Date below. AMC priority coverage remains valid strictly within these selected dates.",
                bodyHi = "नीचे अनुबंध की प्रारंभ तिथि और समाप्ति तिथि चुनें। AMC की प्राथमिकता सेवा इन्हीं चयनित तिथियों के बीच मान्य रहेगी।",
                isDateSelectionPoint = true
            ),
            AmcTermConditionPoint(
                number = 3,
                titleEn = "3. Routine Service Date ($safeRoutineDate) & 2-Miss Exclusion Rule",
                titleHi = "3. रूटीन सर्विस तिथि ($safeRoutineDate) व 2 बार से अधिक चूक नियम",
                bodyEn = "Select the scheduled Routine Service Date below ($safeRoutineDate). If routine servicing is missed more than 2 times and any covered item or equipment breaks down, AMC benefits will NOT be valid; in that situation, the repair bill will be charged as per standard Service Charges & Changeable Parts rates.",
                bodyHi = "नीचे निर्धारित रूटीन सर्विस तिथि ($safeRoutineDate) चुनें। दो (2) बार से अधिक रूटीन सर्विस नहीं कराने पर यदि आइटम/उपकरण में कोई खराबी आती है तो AMC मान्य नहीं होगा; उस स्थिति में स्टैंडर्ड सर्विस चार्ज और बदले जाने वाले पार्ट्स (Changeable Parts) के हिसाब से बिल बनेगा।",
                isRoutineDatePoint = true
            ),
            AmcTermConditionPoint(
                number = 4,
                titleEn = "4. Routine Inspection & Technician Labour Coverage",
                titleHi = "4. नियमित निरीक्षण व टेक्नीशियन लेबर कवरेज",
                bodyEn = "Routine inspection, wiring/plumbing safety checkups, appliance tuning, bicycle oiling/alignment, and breakdown labour visits are covered within active AMC limits. New replacement spare parts, wires, pipes, or consumables are billed separately at standard store rates.",
                bodyHi = "सक्रिय AMC के अंतर्गत नियमित निरीक्षण, वायरिंग/प्लंबिंग जाँच, उपकरण ट्यूनिंग, साइकिल सर्विस व लेबर विज़िट कवर हैं। नए स्पेयर पार्ट्स, तार, पाइप व अन्य सामग्री का शुल्क स्टोर दर से अलग देय होगा।"
            ),
            AmcTermConditionPoint(
                number = 5,
                titleEn = "5. Priority Time Slots & Dispatch",
                titleHi = "5. प्राथमिकता समय स्लॉट व त्वरित सेवा",
                bodyEn = "AMC holders receive priority assignment for Electrician, Plumber, Mechanic, and Driver slots (Morning, Afternoon, Evening, Full-Day, or Night) within Ayam Super Shop & Service Centre Mahuli Chauk coverage limits.",
                bodyHi = "अयम सुपर शॉप एंड सर्विस सेंटर महुली चौक क्षेत्र में AMC धारकों को सुबह, दोपहर, शाम, पूरे दिन या रात के स्लॉट में इलेक्ट्रीशियन, प्लंबर, मैकेनिक व ड्राइवर की प्राथमिकता मिलेगी।"
            ),
            AmcTermConditionPoint(
                number = 6,
                titleEn = "6. Tent House, Tractor, Vehicle & Cold Storage Terms",
                titleHi = "6. टेंट हाउस, ट्रैक्टर, वाहन व कोल्ड स्टोरेज शर्तें",
                bodyEn = "For Tent House, Tractor/Thresher/Rotavator/Vehicle, and Cold Storage chambers (2°C–8°C, 10°C–15°C, -18°C–0°C), periodic inspection and priority slot booking are covered; event rentals, fuel/diesel, driver trip charges, and daily commodity storage rent remain payable separately.",
                bodyHi = "टेंट हाउस, ट्रैक्टर/थ्रेशर/रोटावेटर/वाहन व कोल्ड स्टोरेज चैंबर (2°C–8°C, 10°C–15°C, -18°C–0°C) में नियमित जाँच व प्राथमिकता बुकिंग कवर है; कार्यक्रम किराया, डीज़ल, चालक शुल्क व प्रति दिन भंडारण किराया अलग देय होगा।"
            ),
            AmcTermConditionPoint(
                number = 7,
                titleEn = "7. Misuse, Natural Calamity & Third-Party Exclusions",
                titleHi = "7. दुरुपयोग, प्राकृतिक आपदा व बाहरी मरम्मत अपवाद",
                bodyEn = "Damage from physical mishandling, flood/lightning/voltage surge negligence, commercial overload, or unauthorized third-party repair voids AMC labour benefits.",
                bodyHi = "लापरवाही, ओवरलोड, बाढ़/बिजली गिरने/हाई-वोल्टेज या किसी बाहरी अनधिकृत व्यक्ति से मरम्मत कराने पर AMC लाभ समाप्त माना जाएगा।"
            )
        )
    }

    fun buildAcceptedNotesSummary(
        acceptedAtDate: String,
        startDate: String,
        endDate: String,
        routineServiceDate: String = startDate
    ): String {
        val safeRoutine = routineServiceDate.ifBlank { startDate }
        return "T&C (7 Bilingual Points) Accepted on $acceptedAtDate • Valid $startDate → $endDate • Routine Service: $safeRoutine"
    }

    fun hasContractEnded(
        contract: AmcContractEntity,
        todayIso: String = ColdStorageDateHelper.todayIsoDate()
    ): Boolean {
        val endMillis = ColdStorageDateHelper.isoToUtcMillis(contract.endDate) ?: return false
        val todayMillis = ColdStorageDateHelper.isoToUtcMillis(todayIso) ?: return false
        return endMillis < todayMillis
    }

    fun daysUntilEnd(
        contract: AmcContractEntity,
        todayIso: String = ColdStorageDateHelper.todayIsoDate()
    ): Int? {
        val endMillis = ColdStorageDateHelper.isoToUtcMillis(contract.endDate) ?: return null
        val todayMillis = ColdStorageDateHelper.isoToUtcMillis(todayIso) ?: return null
        val diffMs = endMillis - todayMillis
        return (diffMs / 86_400_000L).toInt()
    }

    fun isExpiringSoon(
        contract: AmcContractEntity,
        todayIso: String = ColdStorageDateHelper.todayIsoDate(),
        withinDays: Int = 15
    ): Boolean {
        val remaining = daysUntilEnd(contract, todayIso) ?: return false
        return remaining in 0..withinDays
    }

    fun effectiveStatus(
        contract: AmcContractEntity,
        todayIso: String = ColdStorageDateHelper.todayIsoDate()
    ): AmcContractStatus = when {
        hasContractEnded(contract, todayIso) -> AmcContractStatus.EXPIRED
        !contract.termsAccepted && contract.status == AmcContractStatus.AWAITING_CUSTOMER_ACCEPTANCE ->
            AmcContractStatus.AWAITING_CUSTOMER_ACCEPTANCE
        else -> contract.status
    }

    /**
     * Only contracts accepted by the customer (or already active legacy records) appear in Master Admin's
     * submitted review/approval queue.
     */
    fun isSubmittedToMasterAdmin(contract: AmcContractEntity): Boolean =
        contract.termsAccepted ||
            contract.status == AmcContractStatus.APPROVED_ACTIVE ||
            contract.status == AmcContractStatus.PENDING_ADMIN_APPROVAL ||
            contract.status == AmcContractStatus.RENEWAL_PENDING

    fun filterForUserAccount(
        contracts: List<AmcContractEntity>,
        user: UserEntity
    ): List<AmcContractEntity> {
        val cleanId = user.uniqueId.trim()
        val cleanMobile = user.mobile.filter { it.isDigit() }.takeLast(10)
        return contracts.filter { c ->
            val matchCustId = cleanId.isNotBlank() && c.customerId.trim().equals(cleanId, ignoreCase = true)
            val matchCreatorId = cleanId.isNotBlank() && c.createdByMemberId.trim().equals(cleanId, ignoreCase = true)
            val cMobile = c.customerMobile.filter { it.isDigit() }.takeLast(10)
            val matchMobile = cleanMobile.length == 10 && cMobile == cleanMobile
            matchCustId || matchCreatorId || matchMobile
        }
    }

    fun buildRenewalDraft(
        contract: AmcContractEntity,
        todayIso: String = ColdStorageDateHelper.todayIsoDate()
    ): AmcContractEntity {
        val nextDayAfterEnd = ColdStorageDateHelper.plusDaysIso(contract.endDate, 1)
        val todayMs = ColdStorageDateHelper.isoToUtcMillis(todayIso) ?: 0L
        val nextMs = ColdStorageDateHelper.isoToUtcMillis(nextDayAfterEnd) ?: 0L
        val renewStart = if (nextDayAfterEnd.isNotBlank() && nextMs >= todayMs) nextDayAfterEnd else todayIso
        val renewEnd = ColdStorageDateHelper.plusDaysIso(renewStart, 365)
            .ifBlank { ColdStorageDateHelper.plusDaysIso(todayIso, 365) }
        return contract.copy(
            contractId = "",
            startDate = renewStart,
            endDate = renewEnd,
            routineServiceDate = renewStart,
            missedRoutineCount = 0,
            active = false,
            statusName = AmcContractStatus.RENEWAL_PENDING.name,
            termsAccepted = false,
            acceptedAt = "",
            invoiceNo = "",
            feesPaid = false,
            renewalCount = contract.renewalCount + 1
        )
    }
}

@Keep
@IgnoreExtraProperties
data class RewardOptionEntity(
    @DocumentId val optionId: String = "",
    val title: String = "",
    val minAmount: Double = 0.0,
    val minKg: Double = 0.0,
    val rewardBenefit: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val createdAtMillis: Long
        get() = (createdAt ?: updatedAt)?.toDate()?.time ?: 0L

    @get:Exclude
    val criteriaSummary: String
        get() = buildList {
            if (minAmount > 0.0) {
                val amtStr = if (minAmount % 1.0 == 0.0) "₹${minAmount.toInt()}" else "₹${"%.2f".format(minAmount)}"
                add(amtStr)
            }
            if (minKg > 0.0) {
                val kgStr = if (minKg % 1.0 == 0.0) "${minKg.toInt()} kg" else "${"%.2f".format(minKg)} kg"
                add(kgStr)
            }
        }.joinToString(" / ")

    @get:Exclude
    val displayLabel: String
        get() = buildList {
            if (title.isNotBlank()) add(title.trim())
            if (criteriaSummary.isNotBlank()) add("($criteriaSummary)")
            if (rewardBenefit.isNotBlank()) add("→ ${rewardBenefit.trim()}")
        }.joinToString(" ")

    fun isEligible(cartAmount: Double, cartKg: Double): Boolean {
        if (!active) return false
        val amountOk = minAmount <= 0.0 || cartAmount >= minAmount
        val kgOk = minKg <= 0.0 || cartKg >= minKg
        return amountOk && kgOk
    }

    fun toCreateMap(): Map<String, Any> = mapOf(
        "title" to title.trim().ifBlank { "Reward Offer" }.take(160),
        "minAmount" to minAmount.coerceAtLeast(0.0),
        "minKg" to minKg.coerceAtLeast(0.0),
        "rewardBenefit" to rewardBenefit.trim().take(200),
        "active" to active,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "title" to title.trim().ifBlank { "Reward Offer" }.take(160),
        "minAmount" to minAmount.coerceAtLeast(0.0),
        "minKg" to minKg.coerceAtLeast(0.0),
        "rewardBenefit" to rewardBenefit.trim().take(200),
        "active" to active,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class RewardItemEntity(
    @DocumentId val itemId: String = "",
    val itemName: String = "",
    val note: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val createdAtMillis: Long
        get() = (createdAt ?: updatedAt)?.toDate()?.time ?: 0L

    @get:Exclude
    val displayLabel: String
        get() = if (note.isNotBlank()) "${itemName.trim()} (${note.trim()})" else itemName.trim()

    fun toCreateMap(): Map<String, Any> = mapOf(
        "itemName" to itemName.trim().ifBlank { "Reward Item" }.take(160),
        "note" to note.trim().take(200),
        "active" to active,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "itemName" to itemName.trim().ifBlank { "Reward Item" }.take(160),
        "note" to note.trim().take(200),
        "active" to active,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

object RewardCartSelectionHelper {
    fun computeTotalKg(items: List<CartLineItem>): Double = items.sumOf { line ->
        when (line.unit) {
            MeasureUnit.GRAM -> line.quantity / 1000.0
            MeasureUnit.KILOGRAMS -> line.quantity
            MeasureUnit.QUINTAL -> line.quantity * 100.0
            else -> 0.0
        }
    }

    fun buildRewardNote(
        option: RewardOptionEntity?,
        item: RewardItemEntity?
    ): String = buildList {
        if (option != null) add("Reward: ${option.displayLabel}")
        if (item != null) add("Reward Item: ${item.displayLabel}")
    }.joinToString(" | ").take(240)

    data class ParsedRewardNote(
        val rewardOption: String = "",
        val rewardItem: String = ""
    ) {
        val hasAny: Boolean get() = rewardOption.isNotBlank() || rewardItem.isNotBlank()
    }

    fun parseRewardNote(notes: String): ParsedRewardNote {
        var opt = ""
        var item = ""
        notes.split("|")
            .map { it.trim() }
            .forEach { part ->
                when {
                    part.startsWith("Reward Item:", ignoreCase = true) ->
                        item = part.substringAfter(":").trim()
                    part.startsWith("Reward:", ignoreCase = true) ->
                        opt = part.substringAfter(":").trim()
                }
            }
        return ParsedRewardNote(rewardOption = opt, rewardItem = item)
    }

    fun parseCommaSeparated(raw: String): List<String> {
        val seen = LinkedHashSet<String>()
        raw.split(",", "，", "\n")
            .map { it.trim().take(160) }
            .filter { it.isNotEmpty() }
            .forEach { entry ->
                if (seen.none { it.equals(entry, ignoreCase = true) }) {
                    seen.add(entry)
                }
            }
        return seen.toList()
    }
}


