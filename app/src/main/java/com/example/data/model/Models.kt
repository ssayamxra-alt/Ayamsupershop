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
    val equipmentOrService: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val contractValue: Double = 0.0,
    val active: Boolean = true,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val isActive: Boolean
        get() = active

    fun toCreateMap(): Map<String, Any> = mapOf(
        "customerId" to customerId.take(64),
        "customerName" to customerName.ifBlank { "Customer" }.take(120),
        "customerMobile" to customerMobile.take(20),
        "equipmentOrService" to equipmentOrService.ifBlank { "AMC Service" }.take(200),
        "startDate" to startDate.ifBlank { "2026-11-28" }.take(40),
        "endDate" to endDate.ifBlank { "2027-11-27" }.take(40),
        "contractValue" to contractValue.coerceAtLeast(0.0),
        "active" to active,
        "notes" to notes.take(500),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "customerId" to customerId.take(64),
        "customerName" to customerName.ifBlank { "Customer" }.take(120),
        "customerMobile" to customerMobile.take(20),
        "equipmentOrService" to equipmentOrService.ifBlank { "AMC Service" }.take(200),
        "startDate" to startDate.ifBlank { "2026-11-28" }.take(40),
        "endDate" to endDate.ifBlank { "2027-11-27" }.take(40),
        "contractValue" to contractValue.coerceAtLeast(0.0),
        "active" to active,
        "notes" to notes.take(500),
        "updatedAt" to FieldValue.serverTimestamp()
    )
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

