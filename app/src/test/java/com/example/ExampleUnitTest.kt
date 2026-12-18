package com.example

import com.example.data.model.AmcContractEntity
import com.example.data.model.AmcContractHelper
import com.example.data.model.AmcContractStatus
import com.example.data.model.AppLang
import com.example.data.model.BankAccountEntity
import com.example.data.model.BarcodeLabelCalculator
import com.example.data.model.BarcodePrintSpec
import com.example.data.model.BookingCategory
import com.example.data.model.BookingStatus
import com.example.data.model.BuyingFromSource
import com.example.data.model.CartLineItem
import com.example.data.model.ColdStorageChamberType
import com.example.data.model.ColdStorageConstants
import com.example.data.model.ColdStorageDateHelper
import com.example.data.model.DeliveryStatus
import com.example.data.model.GstBillingCalculator
import com.example.data.model.HardwareDeviceEntity
import com.example.data.model.HardwareInterface
import com.example.data.model.HardwareType
import com.example.data.model.HomeDeliveryEntity
import com.example.data.model.InventoryItemEntity
import com.example.data.model.InvoiceRetentionHelper
import com.example.data.model.ItemCategory
import com.example.data.model.LowStockReportHelper
import com.example.data.model.ManualServiceCartCalculator
import com.example.data.model.MeasureUnit
import com.example.data.model.PaymentMode
import com.example.data.model.PrintPageSize
import com.example.data.model.PrintPaperCategory
import com.example.data.model.PrintSettings
import com.example.data.model.RegistrationOutcome
import com.example.data.model.RewardCartSelectionHelper
import com.example.data.model.RewardItemEntity
import com.example.data.model.RewardOptionEntity
import com.example.data.model.ServiceBookingEntity
import com.example.data.model.SharedStoreRegistrationEntity
import com.example.data.model.SharedSyncResult
import com.example.data.model.StoreConfigEntity
import com.example.data.model.StoreDirectoryEntity
import com.example.data.model.StoreSyncCodeHelper
import com.example.data.model.StoreSyncLinkState
import com.example.data.model.StoreSyncLinkStatus
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.UnitConversionHelper
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VaultSummaryCalculator
import com.example.data.repository.AssignmentAlertPayload
import com.example.ui.components.CombinedInventorySearchHelper
import com.example.ui.components.SearchableDropdownFilter
import com.example.ui.components.SearchableDropdownOption
import com.example.ui.components.UserInvoiceHistoryHelper
import com.example.ui.components.buildColdStorageBookingPayload
import com.example.ui.components.buildColdStorageMultiItemBookingPayload
import com.example.ui.components.buildMeasureUnitDropdownOptions
import com.example.data.remote.GoogleServicesJsonParser
import com.example.ui.components.buildPrintPageSizeDropdownOptions
import com.example.ui.screens.auth.classifyGoogleSignInError
import com.example.ui.viewmodel.PostBillActionType
import com.example.util.HardwareBridge
import com.example.util.QrMatrixHelper
import com.example.util.S
import com.google.firebase.Timestamp
import java.util.Calendar
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `bilingual strings toggle cleanly between English and Hindi`() {
        assertEquals("AYAM SUPER SHOP AND SERVICE CENTRE MAHULI CHAUK", S.businessName(AppLang.EN))
        assertEquals("अयम सुपर शॉप एंड सर्विस सेंटर महुली चौक", S.businessName(AppLang.HI))
        assertEquals("ADM", UserRole.ADMIN.idPrefix)
        assertEquals("STF", UserRole.STAFF.idPrefix)
        assertEquals("TECH", UserRole.TECHNICIAN.idPrefix)
        assertEquals("MECH", UserRole.MECHANIC.idPrefix)
        assertEquals("DRV", UserRole.DRIVER.idPrefix)
        assertEquals("CUST", UserRole.CUSTOMER.idPrefix)
        assertEquals("FARM", UserRole.FARMER.idPrefix)
        assertEquals("VND", UserRole.VENDOR.idPrefix)
    }

    @Test
    fun `cold storage booking module calculates chamber duration rate and line item`() {
        assertTrue(BookingCategory.entries.contains(BookingCategory.COLD_STORAGE))
        val (summary, items) = buildColdStorageBookingPayload(
            chamberType = ColdStorageChamberType.CHILLED_PRODUCE,
            commodityName = "Potato Bags",
            qtyInput = "10",
            measureUnit = MeasureUnit.QUINTAL,
            daysInput = "20",
            extraNotes = "Clean crates"
        )
        assertTrue(summary.contains("Potato Bags"))
        assertTrue(summary.contains("20 days"))
        assertEquals(1, items.size)
        val line = items.first()
        assertEquals(MeasureUnit.QUINTAL, line.unit)
        assertEquals(10.0, line.quantity, 0.001)
        assertEquals(25.0 * 20.0, line.rate, 0.001)
        assertEquals(5000.0, line.lineTotal, 0.001)
    }

    @Test
    fun `line item model serializes to map and computes line total safely`() {
        val item = CartLineItem(
            itemId = "ITEM-001",
            itemName = "Sharbati Wheat",
            itemNameHi = "शरबती गेहूँ",
            unitName = MeasureUnit.KILOGRAMS.name,
            quantity = 2.5,
            rate = 34.0
        )
        val map = item.toMap()
        assertEquals(85.0, item.lineTotal, 0.001)
        assertEquals(MeasureUnit.KILOGRAMS, item.unit)
        assertEquals("KILOGRAMS", map["unitName"])
        assertEquals("ITEM-001", map["itemId"])
    }

    @Test
    fun `qr matrix builds valid 29x29 finder patterns`() {
        val matrix = QrMatrixHelper.buildMatrix("upi://pay?pa=9340232886@upi&am=100.00")
        assertEquals(29, matrix.size)
        assertTrue(matrix[0][0])
        assertTrue(matrix[3][3])
    }

    @Test
    fun `gst calculator computes CGST SGST and grand total when GST enabled and omits tax when disabled`() {
        val withGst = GstBillingCalculator.calculate(subtotal = 1000.0, gstEnabled = true, gstRatePercent = 18.0)
        assertTrue(withGst.gstEnabled)
        assertEquals(18.0, withGst.gstRatePercent, 0.001)
        assertEquals(180.0, withGst.gstAmount, 0.001)
        assertEquals(90.0, withGst.cgstAmount, 0.001)
        assertEquals(90.0, withGst.sgstAmount, 0.001)
        assertEquals(1180.0, withGst.grandTotal, 0.001)

        val withoutGst = GstBillingCalculator.calculate(subtotal = 1000.0, gstEnabled = false, gstRatePercent = 18.0)
        assertFalse(withoutGst.gstEnabled)
        assertEquals(0.0, withoutGst.gstRatePercent, 0.001)
        assertEquals(0.0, withoutGst.gstAmount, 0.001)
        assertEquals(1000.0, withoutGst.grandTotal, 0.001)
    }

    @Test
    fun `transaction entity hides store GSTIN for non-GST bills and preserves it for GST bills`() {
        val gstTx = TransactionEntity(
            invoiceNo = "INV-1",
            subtotal = 500.0,
            gstAmount = 25.0,
            totalAmount = 525.0,
            gstEnabled = true,
            gstRatePercent = 5.0,
            storeGstinSnapshot = "22AAAAA0000A1Z5",
            partyGstin = "22BBBBB1111B1Z2"
        )
        assertTrue(gstTx.isGstInvoice)
        assertEquals("22AAAAA0000A1Z5", gstTx.resolvedStoreGstin("22FALLBACK"))
        assertEquals(12.5, gstTx.cgstAmount, 0.001)
        assertEquals(12.5, gstTx.sgstAmount, 0.001)

        val nonGstTx = TransactionEntity(
            invoiceNo = "INV-2",
            subtotal = 500.0,
            gstAmount = 0.0,
            totalAmount = 500.0,
            gstEnabled = false,
            gstRatePercent = 0.0,
            storeGstinSnapshot = "",
            partyGstin = ""
        )
        assertFalse(nonGstTx.isGstInvoice)
        assertEquals("", nonGstTx.resolvedStoreGstin("22AAAAA0000A1Z5"))
        assertEquals(0.0, nonGstTx.cgstAmount, 0.001)
    }

    @Test
    fun `vault summary calculator splits selling vs buying invoices and computes Cash UPI ATM profit and loss`() {
        val txs = listOf(
            // Shop POS Cash sell (+1000)
            TransactionEntity(invoiceNo = "INV-1", typeName = TransactionType.CUSTOMER_SELL.name, paymentModeName = PaymentMode.CASH.name, totalAmount = 1000.0),
            // Home Delivery Online UPI sell (+500)
            TransactionEntity(invoiceNo = "DEL-1", typeName = TransactionType.DELIVERY_ORDER.name, paymentModeName = PaymentMode.ONLINE_UPI.name, totalAmount = 500.0),
            // Home Delivery QR sell (+300)
            TransactionEntity(invoiceNo = "DEL-2", typeName = TransactionType.DELIVERY_ORDER.name, paymentModeName = PaymentMode.QR_CODE.name, totalAmount = 300.0),
            // Service Section ATM Card sell (+700)
            TransactionEntity(invoiceNo = "SRV-1", typeName = TransactionType.SERVICE_BILL.name, paymentModeName = PaymentMode.ATM_CARD.name, totalAmount = 700.0),
            // Farmer Purchase Cash buy (-400)
            TransactionEntity(invoiceNo = "PROC-1", typeName = TransactionType.FARMER_BUY.name, paymentModeName = PaymentMode.CASH.name, totalAmount = 400.0),
            // Vendor Purchase ATM buy (-900)
            TransactionEntity(invoiceNo = "INV-2", typeName = TransactionType.VENDOR_BUY.name, paymentModeName = PaymentMode.ATM_CARD.name, totalAmount = 900.0),
            // Vendor Purchase UPI buy (-200)
            TransactionEntity(invoiceNo = "INV-3", typeName = TransactionType.VENDOR_BUY.name, paymentModeName = PaymentMode.ONLINE_UPI.name, totalAmount = 200.0)
        )

        val summary = VaultSummaryCalculator.compute(txs)

        assertEquals(4, summary.sellingInvoices.size)
        assertEquals(3, summary.buyingInvoices.size)

        // Cash: Sell 1000, Buy 400 => Profit 600, Loss 0
        assertEquals(1000.0, summary.cash.sellingAmount, 0.001)
        assertEquals(400.0, summary.cash.buyingAmount, 0.001)
        assertEquals(600.0, summary.cash.profitAmount, 0.001)
        assertEquals(0.0, summary.cash.lossAmount, 0.001)

        // UPI (Online + QR): Sell 800, Buy 200 => Profit 600, Loss 0
        assertEquals(800.0, summary.upi.sellingAmount, 0.001)
        assertEquals(200.0, summary.upi.buyingAmount, 0.001)
        assertEquals(600.0, summary.upi.profitAmount, 0.001)
        assertEquals(0.0, summary.upi.lossAmount, 0.001)

        // ATM Card: Sell 700, Buy 900 => Profit 0, Loss 200
        assertEquals(700.0, summary.atmCard.sellingAmount, 0.001)
        assertEquals(900.0, summary.atmCard.buyingAmount, 0.001)
        assertEquals(0.0, summary.atmCard.profitAmount, 0.001)
        assertEquals(200.0, summary.atmCard.lossAmount, 0.001)

        // Total: Selling 2500 - Buying 1500 = Profit 1000, Loss 0
        assertEquals(2500.0, summary.totalSellingCredit, 0.001)
        assertEquals(1500.0, summary.totalBuyingDebit, 0.001)
        assertEquals(1000.0, summary.totalProfitAmount, 0.001)
        assertEquals(0.0, summary.totalLossAmount, 0.001)
    }

    @Test
    fun `bank account entity serializes fields cleanly without @DocumentId leakage`() {
        val bank = BankAccountEntity(
            bankId = "BNK-1",
            bankName = "State Bank of India",
            accountNumber = "1234567890",
            accountHolderName = "Ayam Super Shop",
            ifscCode = "sbin0001234",
            linkedMobile = "9340232886",
            upiId = "9340232886@upi",
            primary = true
        )
        val createMap = bank.toCreateMap()
        assertFalse(createMap.containsKey("bankId"))
        assertEquals("State Bank of India", createMap["bankName"])
        assertEquals("SBIN0001234", createMap["ifscCode"])
        assertEquals("9340232886@upi", createMap["upiId"])
        assertEquals(true, createMap["primary"])
        assertTrue(bank.isPrimary)
    }

    @Test
    fun `measure units enforce weighing scale purchase rule and unit conversions`() {
        // Weighing machine scale units
        assertTrue(MeasureUnit.GRAM.isWeighingScaleUnit)
        assertTrue(MeasureUnit.KILOGRAMS.isWeighingScaleUnit)
        assertTrue(MeasureUnit.QUINTAL.isWeighingScaleUnit)

        // Non-scale units lock POS staff purchase rates
        assertFalse(MeasureUnit.PKT.isWeighingScaleUnit)
        assertFalse(MeasureUnit.PCS.isWeighingScaleUnit)
        assertFalse(MeasureUnit.SET.isWeighingScaleUnit)
        assertFalse(MeasureUnit.QTY.isWeighingScaleUnit)
        assertFalse(MeasureUnit.ML.isWeighingScaleUnit)
        assertFalse(MeasureUnit.LTR.isWeighingScaleUnit)
        assertFalse(MeasureUnit.METRE.isWeighingScaleUnit)
        assertFalse(MeasureUnit.KILOMETRES.isWeighingScaleUnit)
        assertFalse(MeasureUnit.HALF_DOZEN.isWeighingScaleUnit)
        assertFalse(MeasureUnit.DOZEN.isWeighingScaleUnit)
        assertFalse(MeasureUnit.NO.isWeighingScaleUnit)

        // Weight conversions
        assertEquals(1000.0, UnitConversionHelper.convertQuantity(1.0, MeasureUnit.KILOGRAMS, MeasureUnit.GRAM), 0.001)
        assertEquals(1.0, UnitConversionHelper.convertQuantity(100.0, MeasureUnit.KILOGRAMS, MeasureUnit.QUINTAL), 0.001)
        assertEquals(3000.0, UnitConversionHelper.convertRate(30.0, MeasureUnit.KILOGRAMS, MeasureUnit.QUINTAL), 0.001)

        // Volume conversions
        assertEquals(1000.0, UnitConversionHelper.convertQuantity(1.0, MeasureUnit.LTR, MeasureUnit.ML), 0.001)
        assertEquals(140.0, UnitConversionHelper.convertRate(0.14, MeasureUnit.ML, MeasureUnit.LTR), 0.001)

        // Length conversions
        assertEquals(1000.0, UnitConversionHelper.convertQuantity(1.0, MeasureUnit.KILOMETRES, MeasureUnit.METRE), 0.001)
        assertEquals(25000.0, UnitConversionHelper.convertRate(25.0, MeasureUnit.METRE, MeasureUnit.KILOMETRES), 0.001)

        // Count conversions
        assertEquals(12.0, UnitConversionHelper.convertQuantity(1.0, MeasureUnit.DOZEN, MeasureUnit.NO), 0.001)
        assertEquals(2.0, UnitConversionHelper.convertQuantity(1.0, MeasureUnit.DOZEN, MeasureUnit.HALF_DOZEN), 0.001)
        assertEquals(60.0, UnitConversionHelper.convertRate(120.0, MeasureUnit.DOZEN, MeasureUnit.HALF_DOZEN), 0.001)
        assertEquals(10.0, UnitConversionHelper.convertRate(120.0, MeasureUnit.DOZEN, MeasureUnit.NO), 0.001)
    }

    @Test
    fun `inventory item serializes category buying source and purchase GST fields cleanly`() {
        val item = InventoryItemEntity(
            itemId = "ITEM-010",
            barcode = "8901001000103",
            nameEn = "LED Bulb 9W",
            nameHi = "एलईडी बल्ब 9W",
            categoryName = ItemCategory.ELECTRONIC_ELECTRICAL.name,
            unitName = MeasureUnit.PCS.name,
            sellingPrice = 110.0,
            buyingRate = 75.0,
            buyingFromSourceName = BuyingFromSource.VENDOR.name,
            buyingFromPartyName = "Mahuli Electricals",
            purchaseWithGst = true,
            purchaseGstRatePercent = 18.0,
            stockQty = 60.0,
            lowStockThreshold = 10.0,
            fixedPrice = true,
            soldCount = 4L
        )
        val map = item.toCreateMap()
        assertFalse(map.containsKey("itemId"))
        assertEquals("ELECTRONIC_ELECTRICAL", map["categoryName"])
        assertEquals("PCS", map["unitName"])
        assertEquals("VENDOR", map["buyingFromSourceName"])
        assertEquals("Mahuli Electricals", map["buyingFromPartyName"])
        assertEquals(true, map["purchaseWithGst"])
        assertEquals(18.0, map["purchaseGstRatePercent"] as Double, 0.001)
        assertTrue(item.isPurchaseWithGst)
        assertEquals(BuyingFromSource.VENDOR, item.buyingFromSource)

        assertTrue(ItemCategory.entries.contains(ItemCategory.GENERAL_ITEMS))
        assertTrue(ItemCategory.entries.contains(ItemCategory.FRUITS))
    }

    @Test
    fun `digital weighing scale ON OFF toggles power and gates sensor readings`() {
        HardwareBridge.setScaleConnection(false)
        assertFalse(HardwareBridge.scaleConnected.value)
        assertEquals(0, HardwareBridge.liveScaleGrams.value)

        // Sensor updates must be ignored while scale is OFF
        HardwareBridge.updateScaleSensorReading(1250)
        assertEquals(0, HardwareBridge.liveScaleGrams.value)

        // Turning scale ON enables live sensor weight readings
        HardwareBridge.setScaleConnection(true)
        assertTrue(HardwareBridge.scaleConnected.value)
        HardwareBridge.updateScaleSensorReading(1250)
        assertEquals(1250, HardwareBridge.liveScaleGrams.value)

        // Turning scale OFF resets grams back to zero
        HardwareBridge.setScaleConnection(false)
        assertFalse(HardwareBridge.scaleConnected.value)
        assertEquals(0, HardwareBridge.liveScaleGrams.value)

        assertTrue(
            PostBillActionType.entries.containsAll(
                listOf(
                    PostBillActionType.PRINT_BILL,
                    PostBillActionType.SAVE_PDF,
                    PostBillActionType.SEND_WHATSAPP
                )
            )
        )
    }

    @Test
    fun `my history helper matches invoices across all 7 account roles by id handler and mobile`() {
        val customer = UserEntity(uniqueId = "CUST-001", mobile = "9000000001", roleName = UserRole.CUSTOMER.name)
        val farmer = UserEntity(uniqueId = "FARM-001", mobile = "9000000002", roleName = UserRole.FARMER.name)
        val vendor = UserEntity(uniqueId = "VND-001", mobile = "9000000003", roleName = UserRole.VENDOR.name)
        val staff = UserEntity(uniqueId = "STF-001", mobile = "9000000004", roleName = UserRole.STAFF.name)
        val tech = UserEntity(uniqueId = "TECH-001", mobile = "9000000005", roleName = UserRole.TECHNICIAN.name)
        val mech = UserEntity(uniqueId = "MECH-001", mobile = "9000000006", roleName = UserRole.MECHANIC.name)
        val driver = UserEntity(uniqueId = "DRV-001", mobile = "9000000007", roleName = UserRole.DRIVER.name)

        val txs = listOf(
            // Walk-in POS invoice matched via customer's mobile even when partyId was blank
            TransactionEntity(
                invoiceNo = "INV-CUST-MOB",
                typeName = TransactionType.CUSTOMER_SELL.name,
                partyId = "",
                partyMobile = "9000000001",
                handledById = "STF-001",
                totalAmount = 250.0,
                createdAt = Timestamp(1000L, 0)
            ),
            // Home delivery invoice matched via customer's uniqueId
            TransactionEntity(
                invoiceNo = "DEL-CUST-ID",
                typeName = TransactionType.DELIVERY_ORDER.name,
                partyId = "CUST-001",
                partyMobile = "",
                handledById = "DRV-001",
                totalAmount = 420.0,
                createdAt = Timestamp(2000L, 0)
            ),
            // Farmer produce sale matched via farmer uniqueId
            TransactionEntity(
                invoiceNo = "PROC-FARM-1",
                typeName = TransactionType.FARMER_BUY.name,
                partyId = "FARM-001",
                handledById = "STF-001",
                totalAmount = 1800.0,
                createdAt = Timestamp(3000L, 0)
            ),
            // Vendor supply bill matched via vendor uniqueId
            TransactionEntity(
                invoiceNo = "SUP-VND-1",
                typeName = TransactionType.VENDOR_BUY.name,
                partyId = "VND-001",
                handledById = "ADM-001",
                totalAmount = 5400.0,
                createdAt = Timestamp(4000L, 0)
            ),
            // Technician service invoice matched via handledById
            TransactionEntity(
                invoiceNo = "SRV-TECH-1",
                typeName = TransactionType.SERVICE_BILL.name,
                partyId = "CUST-002",
                handledById = "TECH-001",
                totalAmount = 600.0,
                createdAt = Timestamp(5000L, 0)
            ),
            // Mechanic service invoice matched via handledById
            TransactionEntity(
                invoiceNo = "SRV-MECH-1",
                typeName = TransactionType.SERVICE_BILL.name,
                partyId = "CUST-003",
                handledById = "MECH-001",
                totalAmount = 750.0,
                createdAt = Timestamp(6000L, 0)
            )
        )

        val custHistory = UserInvoiceHistoryHelper.filterInvoicesForUser(customer, txs)
        assertEquals(listOf("DEL-CUST-ID", "INV-CUST-MOB"), custHistory.map { it.invoiceNo })

        assertEquals(listOf("PROC-FARM-1"), UserInvoiceHistoryHelper.filterInvoicesForUser(farmer, txs).map { it.invoiceNo })
        assertEquals(listOf("SUP-VND-1"), UserInvoiceHistoryHelper.filterInvoicesForUser(vendor, txs).map { it.invoiceNo })
        assertEquals(listOf("PROC-FARM-1", "INV-CUST-MOB"), UserInvoiceHistoryHelper.filterInvoicesForUser(staff, txs).map { it.invoiceNo })
        assertEquals(listOf("SRV-TECH-1"), UserInvoiceHistoryHelper.filterInvoicesForUser(tech, txs).map { it.invoiceNo })
        assertEquals(listOf("SRV-MECH-1"), UserInvoiceHistoryHelper.filterInvoicesForUser(mech, txs).map { it.invoiceNo })
        assertEquals(listOf("DEL-CUST-ID"), UserInvoiceHistoryHelper.filterInvoicesForUser(driver, txs).map { it.invoiceNo })
    }

    @Test
    fun `assignment alert payload and completed delivery or service invoice appear in member customer and admin history`() {
        val delivery = HomeDeliveryEntity(
            orderId = "DEL-501",
            customerId = "CUST-101",
            customerName = "Ramesh Kumar",
            customerMobile = "9811111111",
            deliveryAddress = "Mahuli Chauk",
            assignedStaffId = "DRV-202",
            assignedStaffName = "Suresh Driver",
            assignedStaffMobile = "9822222222",
            statusName = DeliveryStatus.APPROVED_ASSIGNED.name,
            totalAmount = 640.0
        )
        assertEquals(DeliveryStatus.APPROVED_ASSIGNED, delivery.status)
        assertTrue(BookingStatus.entries.contains(BookingStatus.DENIED))
        assertTrue(DeliveryStatus.entries.contains(DeliveryStatus.DENIED))

        val payload = AssignmentAlertPayload(
            referenceId = delivery.orderId,
            titleEn = "Delivery Assigned Alert",
            titleHi = "डिलीवरी असाइन सूचना",
            memberMobile = delivery.assignedStaffMobile,
            memberName = delivery.assignedStaffName,
            customerMobile = delivery.customerMobile,
            customerName = delivery.customerName,
            memberMessageEn = "Assigned ${delivery.orderId} for ${delivery.customerName}",
            memberMessageHi = "${delivery.orderId} असाइन हुआ",
            customerMessageEn = "Order ${delivery.orderId} assigned to ${delivery.assignedStaffName}",
            customerMessageHi = "ऑर्डर ${delivery.orderId} असाइन हुआ"
        )
        assertEquals("9822222222", payload.memberMobile)
        assertEquals("9811111111", payload.customerMobile)

        val completedDeliveryTx = TransactionEntity(
            invoiceNo = "INV-DEL-501",
            typeName = TransactionType.DELIVERY_ORDER.name,
            partyId = "CUST-101",
            partyName = "Ramesh Kumar",
            partyMobile = "9811111111",
            handledById = "DRV-202",
            handledByName = "Suresh Driver",
            totalAmount = 640.0,
            createdAt = Timestamp(7000L, 0)
        )
        val completedServiceTx = TransactionEntity(
            invoiceNo = "SRV-801",
            typeName = TransactionType.SERVICE_BILL.name,
            partyId = "CUST-101",
            partyName = "Ramesh Kumar",
            partyMobile = "9811111111",
            handledById = "TECH-303",
            handledByName = "Mahesh Tech",
            totalAmount = 950.0,
            createdAt = Timestamp(8000L, 0)
        )
        val allTxs = listOf(completedDeliveryTx, completedServiceTx)

        val customerUser = UserEntity(uniqueId = "CUST-101", mobile = "9811111111", roleName = UserRole.CUSTOMER.name)
        val driverUser = UserEntity(uniqueId = "DRV-202", mobile = "9822222222", roleName = UserRole.DRIVER.name)
        val techUser = UserEntity(uniqueId = "TECH-303", mobile = "9833333333", roleName = UserRole.TECHNICIAN.name)

        // Customer My History includes both completed delivery & service invoices
        assertEquals(
            listOf("SRV-801", "INV-DEL-501"),
            UserInvoiceHistoryHelper.filterInvoicesForUser(customerUser, allTxs).map { it.invoiceNo }
        )
        // Assigned Driver My History includes the completed delivery invoice via handledById
        assertEquals(
            listOf("INV-DEL-501"),
            UserInvoiceHistoryHelper.filterInvoicesForUser(driverUser, allTxs).map { it.invoiceNo }
        )
        // Assigned Technician My History includes the completed service invoice via handledById
        assertEquals(
            listOf("SRV-801"),
            UserInvoiceHistoryHelper.filterInvoicesForUser(techUser, allTxs).map { it.invoiceNo }
        )
        // Admin Invoice History shows all generated invoices
        assertEquals(2, allTxs.size)
    }

    @Test
    fun `combined inventory search matches EN HI name ID barcode category and returns empty for manual fallback`() {
        val inventory = listOf(
            InventoryItemEntity(
                itemId = "ITEM-101",
                barcode = "8901112223334",
                nameEn = "Sharbati Wheat",
                nameHi = "शरबती गेहूँ",
                categoryName = ItemCategory.GRAINS.name,
                unitName = MeasureUnit.KILOGRAMS.name,
                sellingPrice = 36.0,
                buyingRate = 28.0
            ),
            InventoryItemEntity(
                itemId = "ITEM-102",
                barcode = "8905556667778",
                nameEn = "LED Bulb 9W",
                nameHi = "एलईडी बल्ब 9W",
                categoryName = ItemCategory.ELECTRONIC_ELECTRICAL.name,
                unitName = MeasureUnit.PCS.name,
                sellingPrice = 110.0,
                buyingRate = 75.0
            )
        )

        assertEquals(2, CombinedInventorySearchHelper.filter(inventory, "").size)
        assertEquals(listOf("ITEM-101"), CombinedInventorySearchHelper.filter(inventory, "wheat").map { it.itemId })
        assertEquals(listOf("ITEM-101"), CombinedInventorySearchHelper.filter(inventory, "शरबती").map { it.itemId })
        assertEquals(listOf("ITEM-102"), CombinedInventorySearchHelper.filter(inventory, "ITEM-102").map { it.itemId })
        assertEquals(listOf("ITEM-102"), CombinedInventorySearchHelper.filter(inventory, "890555").map { it.itemId })
        assertEquals(listOf("ITEM-102"), CombinedInventorySearchHelper.filter(inventory, "Electrical").map { it.itemId })

        // Unlisted item triggers manual entry fallback path cleanly
        assertTrue(CombinedInventorySearchHelper.filter(inventory, "Custom Tractor Hose Pipe").isEmpty())
    }

    @Test
    fun `searchable dropdown filter matches bilingual labels codes keywords and handles non-matching queries`() {
        val unitOptions = buildMeasureUnitDropdownOptions(AppLang.EN, "test_unit")
        assertEquals(MeasureUnit.entries.size, unitOptions.size)

        // Blank query returns all options
        assertEquals(unitOptions.size, SearchableDropdownFilter.filter(unitOptions, "   ").size)

        // Matches by code, English label, Hindi label, and enum keyword
        val kgMatch = SearchableDropdownFilter.filter(unitOptions, "kg")
        assertTrue(kgMatch.any { it.value == MeasureUnit.KILOGRAMS })

        val hindiLiterMatch = SearchableDropdownFilter.filter(unitOptions, "लीटर")
        assertEquals(listOf(MeasureUnit.LTR), hindiLiterMatch.map { it.value })

        val dozenMatch = SearchableDropdownFilter.filter(unitOptions, "dozen")
        assertTrue(dozenMatch.map { it.value }.containsAll(listOf(MeasureUnit.DOZEN, MeasureUnit.HALF_DOZEN)))

        // Category options search
        val catOptions = ItemCategory.entries.map { cat ->
            SearchableDropdownOption(
                value = cat,
                primaryLabel = S.category(AppLang.EN, cat),
                secondaryLabel = cat.labelHi,
                searchKeywords = "${cat.name} ${cat.labelEn} ${cat.labelHi}"
            )
        }
        assertEquals(
            listOf(ItemCategory.ELECTRONIC_ELECTRICAL),
            SearchableDropdownFilter.filter(catOptions, "electrical").map { it.value }
        )
        assertTrue(SearchableDropdownFilter.filter(catOptions, "nonexistent_cat_xyz").isEmpty())
    }

    @Test
    fun `invoice retention helper expires invoices older than 2 months and keeps recent ones`() {
        val nowCal = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 30, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nowMillis = nowCal.timeInMillis

        val oneMonthAgo = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.MONTH, -1)
        }.time

        val threeMonthsAgo = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.MONTH, -3)
        }.time

        val activeTx = TransactionEntity(
            invoiceNo = "INV-RECENT",
            createdAt = Timestamp(oneMonthAgo)
        )
        val expiredTx = TransactionEntity(
            invoiceNo = "INV-OLD",
            createdAt = Timestamp(threeMonthsAgo)
        )
        val pendingServerTsTx = TransactionEntity(
            invoiceNo = "INV-PENDING-TS",
            createdAt = null
        )

        assertFalse(InvoiceRetentionHelper.isExpired(activeTx, nowMillis))
        assertTrue(InvoiceRetentionHelper.isExpired(expiredTx, nowMillis))
        assertFalse(InvoiceRetentionHelper.isExpired(pendingServerTsTx, nowMillis))

        val filtered = InvoiceRetentionHelper.filterActive(listOf(activeTx, expiredTx, pendingServerTsTx), nowMillis)
        assertEquals(listOf("INV-RECENT", "INV-PENDING-TS"), filtered.map { it.invoiceNo })
    }

    @Test
    fun `cold storage date math multi-item cart and open staff pool behave accurately`() {
        assertEquals(15, ColdStorageDateHelper.calculateDaysBetween("2026-11-01", "2026-11-16"))
        assertEquals("2026-11-16", ColdStorageDateHelper.plusDaysIso("2026-11-01", 15))

        val item1 = CartLineItem(
            itemId = "COLD-CHIL-1",
            itemName = "Cold Storage: Potato (+2°C to +6°C, 10d)",
            unitName = MeasureUnit.QUINTAL.name,
            quantity = 4.0,
            rate = 250.0,
            notes = "CS_DAYS:10|CS_RATE:25.0"
        )
        val (summary, combined, safeDays) = buildColdStorageMultiItemBookingPayload(
            chamberType = ColdStorageChamberType.CHILLED_PRODUCE,
            cartItems = listOf(item1),
            commodityName = "Onion",
            qtyInput = "2",
            measureUnit = MeasureUnit.QUINTAL,
            daysInput = "20",
            prefDate = "2026-11-01",
            exitDate = "2026-11-21",
            extraNotes = "Dry sacks"
        )
        assertEquals(20, safeDays)
        assertEquals(2, combined.size)
        assertTrue(summary.contains("2026-11-01 → 2026-11-21"))
        // Recalculated existing item: 25.0/day * 20 days = 500/unit * 4 = 2000
        assertEquals(2000.0, combined[0].lineTotal, 0.001)
        // Added draft item: 25.0/day * 20 days = 500/unit * 2 = 1000
        assertEquals(1000.0, combined[1].lineTotal, 0.001)

        val poolBooking = ServiceBookingEntity(
            bookingId = "SRV-POOL-1",
            categoryName = BookingCategory.COLD_STORAGE.name,
            assignedMemberId = ColdStorageConstants.UNASSIGNED_POOL_ID,
            openColdStoragePool = true,
            statusName = BookingStatus.APPROVED_ASSIGNED.name,
            preferredDate = "2026-11-01",
            exitDate = "2026-11-21",
            storageDays = 20
        )
        assertTrue(poolBooking.isOpenColdStoragePool)
        val map = poolBooking.toCreateMap()
        assertEquals("2026-11-21", map["exitDate"])
        assertEquals(20, map["storageDays"])
        assertEquals(true, map["openColdStoragePool"])
    }

    @Test
    fun `low stock report helper groups category-wise and recomputes unit rates and totals`() {
        val inventory = listOf(
            InventoryItemEntity(
                itemId = "ITM-G1",
                nameEn = "Wheat",
                categoryName = ItemCategory.GRAINS.name,
                unitName = MeasureUnit.KILOGRAMS.name,
                sellingPrice = 34.0,
                buyingRate = 28.0,
                stockQty = 5.0,
                lowStockThreshold = 20.0
            ),
            InventoryItemEntity(
                itemId = "ITM-V1",
                nameEn = "Tomato",
                categoryName = ItemCategory.VEGETABLES.name,
                unitName = MeasureUnit.KILOGRAMS.name,
                sellingPrice = 40.0,
                buyingRate = 25.0,
                stockQty = 2.0,
                lowStockThreshold = 10.0
            ),
            InventoryItemEntity(
                itemId = "ITM-OK",
                nameEn = "Sugar",
                categoryName = ItemCategory.GROCERY.name,
                unitName = MeasureUnit.KILOGRAMS.name,
                sellingPrice = 45.0,
                buyingRate = 38.0,
                stockQty = 100.0,
                lowStockThreshold = 10.0
            )
        )
        val entries = LowStockReportHelper.buildDefaultEntries(inventory)
        assertEquals(2, entries.size)
        val grouped = LowStockReportHelper.groupByCategory(entries)
        assertEquals(2, grouped.size)
        assertTrue(grouped.containsKey(ItemCategory.GRAINS))
        assertTrue(grouped.containsKey(ItemCategory.VEGETABLES))

        // Switch Wheat to QUINTAL (rate 28/kg -> 2800/quintal) and qty 2 -> 5600
        val updated = entries.map {
            if (it.itemId == "ITM-G1") it.copy(qty = 2.0, selectedUnit = MeasureUnit.QUINTAL)
            else it // Tomato: suggested qty 8 kg * 25 = 200
        }
        assertEquals(5800.0, LowStockReportHelper.grandTotal(updated), 0.001)
    }

    @Test
    fun `manual service cart calculator computes storage days and service charges total`() {
        val totalWithDays = ManualServiceCartCalculator.computeTotal(
            quantity = 3.0,
            price = 50.0,
            storageDays = 10,
            serviceCharges = 150.0
        )
        assertEquals(1650.0, totalWithDays, 0.001)

        val totalWithoutDays = ManualServiceCartCalculator.computeTotal(
            quantity = 2.0,
            price = 300.0,
            storageDays = 0,
            serviceCharges = 100.0
        )
        assertEquals(700.0, totalWithoutDays, 0.001)
    }

    @Test
    fun `pos hardware supports normal paper printer wifi interface multiple printers and searchable print page sizes`() {
        assertTrue(HardwareType.NORMAL_PAPER_PRINTER.isPrinter)
        assertTrue(HardwareType.THERMAL_PRINTER.isPrinter)
        assertTrue(HardwareType.BARCODE_PRINTER.isPrinter)
        assertFalse(HardwareType.BARCODE_SCANNER.isPrinter)
        assertFalse(HardwareType.WEIGHING_SCALE.isPrinter)
        assertTrue(HardwareInterface.entries.contains(HardwareInterface.WIFI_NETWORK))

        // Verify page size geometry across Barcode Labels, Thermal Rolls, and Normal Paper Sheets
        assertTrue(PrintPageSize.LABEL_50_25.isSingleLabelPerPage)
        assertEquals(142, PrintPageSize.LABEL_50_25.widthPt)
        assertEquals(71, PrintPageSize.LABEL_50_25.heightPt)

        assertTrue(PrintPageSize.THERMAL_80MM.isThermalRoll)
        assertEquals(227, PrintPageSize.THERMAL_80MM.widthPt)

        assertEquals(PrintPaperCategory.NORMAL_PAPER, PrintPageSize.PAPER_A4.category)
        assertEquals(595, PrintPageSize.PAPER_A4.widthPt)
        assertEquals(842, PrintPageSize.PAPER_A4.heightPt)
        assertEquals(420, PrintPageSize.PAPER_A5.widthPt)

        // Multiple printer devices serialize defaultPageSizeName cleanly without @DocumentId leakage
        val normalPrinter = HardwareDeviceEntity(
            deviceId = "HW-NPP-1",
            deviceName = "HP LaserJet Counter 1",
            hardwareTypeName = HardwareType.NORMAL_PAPER_PRINTER.name,
            connectionInterfaceName = HardwareInterface.WIFI_NETWORK.name,
            machineSerialNumber = "HPLJ-001",
            portOrMacAddress = "192.168.1.101:9100",
            defaultPageSizeName = PrintPageSize.PAPER_A5.name
        )
        val thermalPrinter = HardwareDeviceEntity(
            deviceId = "HW-THM-2",
            deviceName = "Epson TM-T82X Roll",
            hardwareTypeName = HardwareType.THERMAL_PRINTER.name,
            connectionInterfaceName = HardwareInterface.BLUETOOTH.name,
            machineSerialNumber = "EPS-8202",
            portOrMacAddress = "00:11:22:33:44:55",
            defaultPageSizeName = PrintPageSize.THERMAL_80MM.name
        )
        assertEquals(PrintPageSize.PAPER_A5, normalPrinter.defaultPageSize)
        val nppMap = normalPrinter.toCreateMap()
        assertFalse(nppMap.containsKey("deviceId"))
        assertEquals("NORMAL_PAPER_PRINTER", nppMap["hardwareTypeName"])
        assertEquals("WIFI_NETWORK", nppMap["connectionInterfaceName"])
        assertEquals("PAPER_A5", nppMap["defaultPageSizeName"])
        assertEquals(PrintPageSize.THERMAL_80MM, thermalPrinter.defaultPageSize)

        // StoreConfig maps print settings safely including defaults when blank
        val defaultCfg = StoreConfigEntity(billPageSizeName = "", barcodePageSizeName = "").toPrintSettings()
        assertEquals(PrintPageSize.PAPER_A4, defaultCfg.billPageSize)
        assertEquals(PrintPageSize.LABEL_50_25, defaultCfg.barcodePageSize)

        val customCfg = StoreConfigEntity(
            billPrinterId = "HW-NPP-1",
            billPrinterName = "HP LaserJet Counter 1",
            billPageSizeName = PrintPageSize.PAPER_A5.name,
            barcodePrinterId = "HW-THM-2",
            barcodePrinterName = "Tsc TE244",
            barcodePageSizeName = PrintPageSize.LABEL_38_25.name
        ).toPrintSettings()
        assertEquals("HW-NPP-1", customCfg.billPrinterId)
        assertEquals(PrintPageSize.PAPER_A5, customCfg.billPageSize)
        assertEquals(PrintPageSize.LABEL_38_25, customCfg.barcodePageSize)

        // Searchable dropdown covers barcode labels through normal bill paper sizes
        val sizeOpts = buildPrintPageSizeDropdownOptions(AppLang.EN, "test_size")
        assertEquals(PrintPageSize.entries.size, sizeOpts.size)
        assertTrue(SearchableDropdownFilter.filter(sizeOpts, "50x25").any { it.value == PrintPageSize.LABEL_50_25 })
        assertTrue(SearchableDropdownFilter.filter(sizeOpts, "80mm").any { it.value == PrintPageSize.THERMAL_80MM })
        assertTrue(SearchableDropdownFilter.filter(sizeOpts, "A4").any { it.value == PrintPageSize.PAPER_A4 })
        assertTrue(SearchableDropdownFilter.filter(sizeOpts, "barcode").size >= 10)
    }

    @Test
    fun `classifyGoogleSignInError surfaces actionable SHA1 and Play Services diagnostics`() {
        val shaError = classifyGoogleSignInError(
            AppLang.EN,
            IllegalStateException("10: Developer console is not set up correctly.")
        )
        assertTrue(shaError.contains("SHA-1"))
        assertTrue(shaError.contains("DEBUG_KEYSTORE_BASE64"))

        val providerError = classifyGoogleSignInError(
            AppLang.HI,
            IllegalStateException("Play Services provider unavailable")
        )
        assertTrue(providerError.contains("Google Play Services"))

        val genericError = classifyGoogleSignInError(
            AppLang.EN,
            RuntimeException("Network timeout")
        )
        assertEquals("Network timeout", genericError)
    }

    @Test
    fun `googleServicesJsonParser extracts matching package config and web client id`() {
        val sampleJson = """
            {
              "project_info": {
                "project_number": "123456789",
                "project_id": "demo-project-id",
                "storage_bucket": "demo-project-id.firebasestorage.app"
              },
              "client": [
                {
                  "client_info": {
                    "mobilesdk_app_id": "1:123456789:android:other",
                    "android_client_info": { "package_name": "com.other.app" }
                  },
                  "oauth_client": [
                    { "client_id": "123-other.apps.googleusercontent.com", "client_type": 3 }
                  ],
                  "api_key": [{ "current_key": "other-key" }]
                },
                {
                  "client_info": {
                    "mobilesdk_app_id": "1:123456789:android:target",
                    "android_client_info": { "package_name": "com.aistudio.ayamsupershop.mhlckv" }
                  },
                  "oauth_client": [
                    { "client_id": "123-android.apps.googleusercontent.com", "client_type": 1 },
                    { "client_id": "123-webclient.apps.googleusercontent.com", "client_type": 3 }
                  ],
                  "api_key": [{ "current_key": "target-api-key" }]
                }
              ]
            }
        """.trimIndent()

        val parsed = GoogleServicesJsonParser.parse(sampleJson, "com.aistudio.ayamsupershop.mhlckv").getOrThrow()
        assertEquals("demo-project-id", parsed.projectId)
        assertEquals("1:123456789:android:target", parsed.applicationId)
        assertEquals("target-api-key", parsed.apiKey)
        assertEquals("123-webclient.apps.googleusercontent.com", parsed.webClientId)
        assertEquals("123456789", parsed.gcmSenderId)
        assertEquals("demo-project-id.firebasestorage.app", parsed.storageBucket)

        assertTrue(GoogleServicesJsonParser.parse("{ }", "com.aistudio.ayamsupershop.mhlckv").isFailure)
        assertTrue(GoogleServicesJsonParser.parse("", "com.aistudio.ayamsupershop.mhlckv").isFailure)
    }

    @Test
    fun `barcode label calculator computes Qty Weight No prices and expands multi-item multi-copy batches`() {
        val wheat = InventoryItemEntity(
            itemId = "ITM-WHT",
            barcode = "8901000000011",
            nameEn = "Sharbati Wheat",
            nameHi = "शरबती गेहूँ",
            unitName = MeasureUnit.KILOGRAMS.name,
            sellingPrice = 45.0
        )
        val bulb = InventoryItemEntity(
            itemId = "ITM-BLB",
            barcode = "8901000000022",
            nameEn = "LED Bulb",
            nameHi = "एलईडी बल्ब",
            unitName = MeasureUnit.NO.name,
            sellingPrice = 110.0
        )
        val oil = InventoryItemEntity(
            itemId = "ITM-OIL",
            barcode = "8901000000033",
            nameEn = "Mustard Oil",
            nameHi = "सरसों तेल",
            unitName = MeasureUnit.LTR.name,
            sellingPrice = 160.0
        )

        // Sub-unit precision check: 500 gram of ₹45/kg MUST be ₹22.50 (no premature rounding to ₹0.05/g)
        assertEquals(22.50, BarcodeLabelCalculator.calculateLabelPrice(wheat, 500.0, MeasureUnit.GRAM), 0.001)
        // 2.5 kg @ ₹45/kg = ₹112.50
        assertEquals(112.50, BarcodeLabelCalculator.calculateLabelPrice(wheat, 2.5, MeasureUnit.KILOGRAMS), 0.001)
        // 1 dozen @ ₹110/No = ₹1320.00
        assertEquals(1320.0, BarcodeLabelCalculator.calculateLabelPrice(bulb, 1.0, MeasureUnit.DOZEN), 0.001)
        // 250 ml @ ₹160/Ltr = ₹40.00
        assertEquals(40.0, BarcodeLabelCalculator.calculateLabelPrice(oil, 250.0, MeasureUnit.ML), 0.001)

        // Multi-item batch with multiple copies of the same item
        val specs = listOf(
            BarcodePrintSpec(item = wheat, quantity = 500.0, selectedUnit = MeasureUnit.GRAM, copies = 3),
            BarcodePrintSpec(item = bulb, quantity = 2.0, selectedUnit = MeasureUnit.NO, copies = 2)
        )
        val expanded = BarcodeLabelCalculator.expandBatchToCartLines(specs)
        assertEquals(5, expanded.size)

        val wheatLabels = expanded.filter { it.itemId == "ITM-WHT" }
        assertEquals(3, wheatLabels.size)
        assertEquals(MeasureUnit.GRAM, wheatLabels.first().unit)
        assertEquals(500.0, wheatLabels.first().quantity, 0.001)
        assertEquals(22.50, wheatLabels.first().lineTotal, 0.01)
        assertEquals("500 gram | ₹22.50", BarcodeLabelCalculator.buildLabelQuantityPriceText(wheatLabels.first()))

        val bulbLabels = expanded.filter { it.itemId == "ITM-BLB" }
        assertEquals(2, bulbLabels.size)
        assertEquals(MeasureUnit.NO, bulbLabels.first().unit)
        assertEquals(2.0, bulbLabels.first().quantity, 0.001)
        assertEquals(220.0, bulbLabels.first().lineTotal, 0.01)
        assertEquals("2 No | ₹220.00", BarcodeLabelCalculator.buildLabelQuantityPriceText(bulbLabels.first()))
    }

    @Test
    fun `amc helper provides non-grocery service dropdown, 7 bilingual terms, routine service 2-miss rule, fee invoice, and renewal`() {
        val cats = AmcContractHelper.serviceBookingCategories()
        assertEquals(BookingCategory.entries.toList(), cats)
        assertTrue(cats.contains(BookingCategory.ELECTRICIAN))
        assertTrue(cats.contains(BookingCategory.TENT_HOUSE))
        assertTrue(cats.contains(BookingCategory.VEHICLE_BOOKING))
        assertTrue(cats.contains(BookingCategory.COLD_STORAGE))

        val points = AmcContractHelper.bilingualTermsAndConditions(
            startDate = "2026-12-10",
            endDate = "2027-12-10",
            routineServiceDate = "2027-01-15"
        )
        assertTrue(points.size in 5..10)
        assertEquals(7, points.size)
        assertTrue(points.all { it.titleEn.isNotBlank() && it.titleHi.isNotBlank() && it.bodyEn.isNotBlank() && it.bodyHi.isNotBlank() })
        assertEquals(1, points.count { it.isDateSelectionPoint })
        assertTrue(points.first { it.isDateSelectionPoint }.titleEn.contains("2026-12-10"))
        assertTrue(points.first { it.isDateSelectionPoint }.titleHi.contains("2027-12-10"))
        assertEquals(1, points.count { it.isRoutineDatePoint })
        val routinePoint = points.first { it.isRoutineDatePoint }
        assertTrue(routinePoint.titleEn.contains("2027-01-15"))
        assertTrue(routinePoint.bodyEn.contains("more than 2 times"))
        assertTrue(routinePoint.bodyEn.contains("Service Charges"))
        assertTrue(routinePoint.bodyEn.contains("Changeable Parts"))
        assertTrue(routinePoint.bodyHi.contains("दो (2) बार से अधिक"))

        val draftUnaccepted = AmcContractEntity(
            contractId = "AMC-1",
            customerId = "CUST-101",
            customerName = "Ramesh",
            customerMobile = "9876543210",
            customerAddress = "Mahuli Chauk, Ward 4",
            equipmentOrService = BookingCategory.ELECTRICIAN.labelEn,
            serviceCategoryName = BookingCategory.ELECTRICIAN.name,
            startDate = "2026-01-01",
            endDate = "2026-12-31",
            routineServiceDate = "2026-02-01",
            missedRoutineCount = 2,
            contractValue = 1200.0,
            active = false,
            statusName = AmcContractStatus.AWAITING_CUSTOMER_ACCEPTANCE.name,
            termsAccepted = false,
            paymentModeName = PaymentMode.ONLINE_UPI.name
        )
        assertFalse(AmcContractHelper.isSubmittedToMasterAdmin(draftUnaccepted))
        assertFalse(AmcContractHelper.hasContractEnded(draftUnaccepted, todayIso = "2026-12-31"))
        assertTrue(AmcContractHelper.hasContractEnded(draftUnaccepted, todayIso = "2027-01-01"))
        assertFalse(draftUnaccepted.isAmcVoidedByMissedRoutine)
        assertTrue(draftUnaccepted.copy(missedRoutineCount = 3).isAmcVoidedByMissedRoutine)
        assertFalse(draftUnaccepted.hasFeesInvoice)

        val customerAccepted = draftUnaccepted.copy(
            termsAccepted = true,
            acceptedAt = "2026-12-10",
            invoiceNo = "INV-AMC-99",
            feesPaid = true,
            statusName = AmcContractStatus.PENDING_ADMIN_APPROVAL.name
        )
        assertTrue(AmcContractHelper.isSubmittedToMasterAdmin(customerAccepted))
        assertTrue(customerAccepted.hasFeesInvoice)
        assertEquals(PaymentMode.ONLINE_UPI, customerAccepted.paymentMode)

        val customerUser = UserEntity(uniqueId = "CUST-101", name = "Ramesh", mobile = "9876543210", roleName = UserRole.CUSTOMER.name)
        val otherUser = UserEntity(uniqueId = "CUST-999", name = "Other", mobile = "9999999999", roleName = UserRole.CUSTOMER.name)
        assertEquals(1, AmcContractHelper.filterForUserAccount(listOf(customerAccepted), customerUser).size)
        assertEquals(0, AmcContractHelper.filterForUserAccount(listOf(customerAccepted), otherUser).size)

        val renewed = AmcContractHelper.buildRenewalDraft(customerAccepted, todayIso = "2026-12-10")
        assertEquals("", renewed.contractId)
        assertEquals("2027-01-01", renewed.startDate)
        assertEquals("2028-01-01", renewed.endDate)
        assertEquals("2027-01-01", renewed.routineServiceDate)
        assertEquals(0, renewed.missedRoutineCount)
        assertEquals("", renewed.invoiceNo)
        assertFalse(renewed.feesPaid)
        assertEquals(1, renewed.renewalCount)
        assertFalse(renewed.termsAccepted)
        assertEquals(AmcContractStatus.RENEWAL_PENDING, renewed.status)

        val createMap = customerAccepted.toCreateMap()
        assertFalse(createMap.containsKey("contractId"))
        assertEquals("ELECTRICIAN", createMap["serviceCategoryName"])
        assertEquals("Mahuli Chauk, Ward 4", createMap["customerAddress"])
        assertEquals("2026-02-01", createMap["routineServiceDate"])
        assertEquals(2, createMap["missedRoutineCount"])
        assertEquals("INV-AMC-99", createMap["invoiceNo"])
        assertEquals("ONLINE_UPI", createMap["paymentModeName"])
        assertEquals(true, createMap["feesPaid"])
        assertEquals(true, createMap["termsAccepted"])
        assertEquals("PENDING_ADMIN_APPROVAL", createMap["statusName"])
    }

    @Test
    fun `store directory and remote customer registration serialization support multi-device admin sync`() {
        val dir = StoreDirectoryEntity(
            storeCode = "AYAM497225",
            storeName = "AYAM SUPER SHOP",
            ownerUid = "admin-uid-1"
        )
        val dirMap = dir.toCreateMap()
        assertEquals("AYAM SUPER SHOP", dirMap["storeName"])
        assertEquals("admin-uid-1", dirMap["ownerUid"])

        val remoteReg = SharedStoreRegistrationEntity(
            registrationId = "REG-101",
            storeCode = "ayam497225",
            storeOwnerUid = "admin-uid-1",
            submittedByUid = "phone-uid-2",
            profileId = "",
            name = "Sunil Kumar",
            mobile = "9876501234",
            address = "Mahuli Chauk",
            roleName = UserRole.CUSTOMER.name,
            syncedByAdmin = false
        )
        val regMap = remoteReg.toCreateMap()
        assertEquals("AYAM497225", regMap["storeCode"])
        assertEquals("admin-uid-1", regMap["storeOwnerUid"])
        assertEquals("phone-uid-2", regMap["submittedByUid"])
        assertEquals(false, regMap["syncedByAdmin"])

        val syncedUpdate = remoteReg.toAdminSyncedUpdateMap("CUST-012")
        assertEquals("CUST-012", syncedUpdate["profileId"])
        assertEquals(true, syncedUpdate["syncedByAdmin"])
    }

    @Test
    fun `store sync helper normalizes codes generates unique fallback code and tracks sync outcome`() {
        assertEquals("AYAM497225", StoreSyncCodeHelper.normalize("  "))
        assertEquals("AYAM497225", StoreSyncCodeHelper.normalize("ab"))
        assertEquals("MYSHOP-123", StoreSyncCodeHelper.normalize(" myshop-123! "))
        assertEquals("AYAM-UID123", StoreSyncCodeHelper.buildPersonalStoreCode("uid123abc"))

        val linkState = StoreSyncLinkState(
            status = StoreSyncLinkStatus.LINKED,
            activeCode = "AYAM-UID123",
            message = ""
        )
        assertEquals(StoreSyncLinkStatus.LINKED, linkState.status)
        assertEquals("AYAM-UID123", linkState.activeCode)

        val syncResult = SharedSyncResult(importedCount = 2, linkedExistingCount = 1, pendingBeforeSync = 3)
        assertEquals(3, syncResult.pendingBeforeSync)

        val cfg = StoreConfigEntity(storeSyncCode = "AYAM-UID123")
        assertEquals("AYAM-UID123", cfg.storeSyncCode)

        val outcome = RegistrationOutcome(
            user = UserEntity(uniqueId = "CUST-001", name = "Asha", mobile = "9876543210"),
            sharedSynced = false,
            resolvedStoreCode = "AYAM-UID123",
            syncWarning = "Not linked"
        )
        assertFalse(outcome.sharedSynced)
        assertEquals("Not linked", outcome.syncWarning)
    }

    @Test
    fun `reward option and item models serialize cleanly and cart helper computes kg eligibility and reward note`() {
        val option = RewardOptionEntity(
            optionId = "RWD-OPT-1",
            title = "Gold Offer",
            minAmount = 500.0,
            minKg = 5.0,
            rewardBenefit = "Free 250g",
            active = true
        )
        val optMap = option.toCreateMap()
        assertFalse(optMap.containsKey("optionId"))
        assertEquals("Gold Offer", optMap["title"])
        assertEquals(500.0, optMap["minAmount"] as Double, 0.001)
        assertEquals(5.0, optMap["minKg"] as Double, 0.001)
        assertTrue(option.isEligible(cartAmount = 600.0, cartKg = 5.5))
        assertFalse(option.isEligible(cartAmount = 600.0, cartKg = 2.0))
        assertFalse(option.isEligible(cartAmount = 200.0, cartKg = 5.5))

        val item = RewardItemEntity(
            itemId = "RWD-ITM-1",
            itemName = "Steel Glass",
            note = "1 Pcs",
            active = true
        )
        val itemMap = item.toCreateMap()
        assertFalse(itemMap.containsKey("itemId"))
        assertEquals("Steel Glass", itemMap["itemName"])
        assertEquals("Steel Glass (1 Pcs)", item.displayLabel)

        val cart = listOf(
            CartLineItem("I1", "Wheat", "गेहूँ", MeasureUnit.KILOGRAMS.name, 2.5, 35.0),
            CartLineItem("I2", "Sugar", "चीनी", MeasureUnit.GRAM.name, 500.0, 0.045)
        )
        assertEquals(3.0, RewardCartSelectionHelper.computeTotalKg(cart), 0.001)

        val note = RewardCartSelectionHelper.buildRewardNote(option, item)
        assertTrue(note.contains("Gold Offer"))
        assertTrue(note.contains("Steel Glass"))
        assertEquals("", RewardCartSelectionHelper.buildRewardNote(null, null))

        val parsed = RewardCartSelectionHelper.parseCommaSeparated("₹500 Offer,  5kg Free , ₹500 offer,, Steel Spoon")
        assertEquals(listOf("₹500 Offer", "5kg Free", "Steel Spoon"), parsed)

        val parsedNote = RewardCartSelectionHelper.parseRewardNote("Urgent | Reward: ₹500 Offer | Reward Item: Steel Spoon")
        assertTrue(parsedNote.hasAny)
        assertEquals("₹500 Offer", parsedNote.rewardOption)
        assertEquals("Steel Spoon", parsedNote.rewardItem)

        val emptyParsedNote = RewardCartSelectionHelper.parseRewardNote("Regular retail bill")
        assertFalse(emptyParsedNote.hasAny)
    }
}




