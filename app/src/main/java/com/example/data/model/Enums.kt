package com.example.data.model

enum class AppLang {
    EN, HI;

    fun toggle(): AppLang = if (this == EN) HI else EN
}

enum class LoginPortal {
    MASTER_ADMIN,
    STAFF_TECH_MECH,
    CUSTOMER_FARMER
}

enum class UserRole(
    val idPrefix: String,
    val labelEn: String,
    val labelHi: String
) {
    ADMIN("ADM", "Master Admin", "मास्टर एडमिन"),
    STAFF("STF", "Staff", "स्टाफ"),
    TECHNICIAN("TECH", "Technician", "टेक्नीशियन"),
    MECHANIC("MECH", "Mechanic", "मैकेनिक"),
    DRIVER("DRV", "Driver", "ड्राइवर"),
    CUSTOMER("CUST", "Customer", "ग्राहक"),
    FARMER("FARM", "Farmer", "किसान"),
    VENDOR("VND", "Vendor", "विक्रेता / सप्लायर")
}

enum class ItemCategory(val labelEn: String, val labelHi: String) {
    GROCERY("Grocery", "किराना / राशन"),
    GRAINS("Grains", "अनाज और दालें"),
    VEGETABLES("Vegetables", "सब्ज़ियाँ"),
    FRUITS("Fruits", "फल"),
    ELECTRONIC_ELECTRICAL("Electronic & Electrical", "इलेक्ट्रॉनिक और इलेक्ट्रिकल"),
    SPARE_PARTS("Spare Parts", "स्पेयर पार्ट्स"),
    GENERAL_ITEMS("General Items", "जनरल आइटम"),
    LIQUIDS("Oils & Liquids", "तेल और तरल पदार्थ"),
    AGRI_INPUTS("Seeds & Agri Inputs", "बीज और कृषि सामग्री"),
    SERVICE_CHARGE("Service & Repair", "सर्विस और मरम्मत")
}

enum class MeasureUnit(val code: String, val labelEn: String, val labelHi: String) {
    GRAM("gram", "gram", "ग्राम"),
    KILOGRAMS("kilograms", "kilograms", "किलोग्राम"),
    QUINTAL("quintal", "quintal", "क्विंटल"),
    ML("ml", "ml", "मिली"),
    LTR("Ltr", "Ltr", "लीटर"),
    METRE("metre", "metre", "मीटर"),
    KILOMETRES("kilometres", "kilometres", "किलोमीटर"),
    PKT("Pkt", "Pkt", "पैकेट"),
    PCS("Pcs", "Pcs", "पीस"),
    SET("Set", "Set", "सेट"),
    QTY("Qty", "Qty", "मात्रा"),
    HALF_DOZEN("half dozen", "half dozen", "आधा दर्जन"),
    DOZEN("dozen", "dozen", "दर्जन"),
    NO("No", "No", "संख्या"),
    BUNDLE("bundle", "bundle", "बंडल");

    val isWeighingScaleUnit: Boolean
        get() = this == GRAM || this == KILOGRAMS || this == QUINTAL
}

enum class BuyingFromSource(val labelEn: String, val labelHi: String) {
    VENDOR("Vendor", "विक्रेता"),
    FARMER("Farmer", "किसान"),
    CUSTOMER("Customer", "ग्राहक")
}

enum class PaymentMode(val labelEn: String, val labelHi: String) {
    CASH("Cash", "नकद"),
    ONLINE_UPI("Online UPI", "ऑनलाइन UPI"),
    QR_CODE("Dynamic UPI QR", "डायनामिक UPI QR"),
    ATM_CARD("ATM / Debit Card", "ATM / डेबिट कार्ड"),
    COD("Cash on Delivery", "कैश ऑन डिलीवरी")
}

enum class TransactionType(val labelEn: String, val labelHi: String) {
    CUSTOMER_SELL("Customer Sale", "ग्राहक बिक्री"),
    FARMER_BUY("Farmer Purchase", "किसान खरीदी"),
    VENDOR_BUY("Vendor Purchase", "विक्रेता खरीदी"),
    SERVICE_BILL("Service Invoice", "सर्विस बिल"),
    DELIVERY_ORDER("Home Delivery", "होम डिलीवरी")
}

enum class DeliveryStatus(val labelEn: String, val labelHi: String) {
    PENDING("Pending", "लंबित"),
    APPROVED_ASSIGNED("Approved & Assigned", "स्वीकृत और असाइन"),
    OUT_FOR_DELIVERY("Out for Delivery", "डिलीवरी के लिए निकला"),
    DELIVERED("Delivered", "डिलीवर हो गया"),
    DENIED("Denied", "अस्वीकृत")
}

enum class BookingCategory(val labelEn: String, val labelHi: String) {
    ELECTRICIAN("Electrician Service", "इलेक्ट्रीशियन सेवा"),
    PLUMBER("Plumber Service", "प्लंबर सेवा"),
    APPLIANCE_REPAIR("Electric Appliance Repair", "विद्युत उपकरण मरम्मत"),
    BICYCLE_SERVICE("Bicycle Service", "साइकिल सर्विस"),
    TENT_HOUSE("Tent House Booking", "टेंट हाउस बुकिंग"),
    VEHICLE_BOOKING("Vehicle & Tractor Booking", "वाहन और ट्रैक्टर बुकिंग"),
    COLD_STORAGE("Cold Storage Service", "कोल्ड स्टोरेज सेवा")
}

enum class ColdStorageChamberType(
    val labelEn: String,
    val labelHi: String,
    val tempRange: String,
    val ratePerDay: Double
) {
    CHILLED_PRODUCE(
        "Fruits & Vegetables Chamber (2°C - 8°C)",
        "फल व सब्ज़ी चैंबर (2°C - 8°C)",
        "2°C to 8°C",
        25.0
    ),
    DRY_GRAIN_SEED(
        "Grains, Pulses & Seed Chamber (10°C - 15°C)",
        "अनाज, दाल व बीज चैंबर (10°C - 15°C)",
        "10°C to 15°C",
        15.0
    ),
    DEEP_FREEZER(
        "Deep Freezer / Dairy & Frozen (-18°C - 0°C)",
        "डीप फ्रीज़र / डेयरी व फ्रोज़न (-18°C - 0°C)",
        "-18°C to 0°C",
        45.0
    )
}

enum class VehicleSubType(val labelEn: String, val labelHi: String) {
    NONE("N/A", "लागू नहीं"),
    TRACTOR_HAL("Farming Tractor (Hal / Ploughing)", "कृषि ट्रैक्टर (हल / जुताई)"),
    GRAIN_THRESHER("Grain Thresher", "अनाज थ्रेशर"),
    ROTAVATOR("Rotavator", "रोटावेटर"),
    PASSENGER_SMALL("Passenger Small Vehicle", "यात्री छोटा वाहन")
}

enum class TimeSlot(val labelEn: String, val labelHi: String) {
    MORNING("Morning (6 AM - 12 PM)", "सुबह (6 AM - 12 PM)"),
    AFTERNOON("Afternoon (12 PM - 4 PM)", "दोपहर (12 PM - 4 PM)"),
    EVENING("Evening (4 PM - 8 PM)", "शाम (4 PM - 8 PM)"),
    FULL_DAY("Full Day (6 AM - 8 PM)", "पूरा दिन (6 AM - 8 PM)"),
    NIGHT("Night (8 PM - 6 AM)", "रात (8 PM - 6 AM)")
}

enum class BookingStatus(val labelEn: String, val labelHi: String) {
    PENDING("Assign / Approve Pending", "स्वीकृति / असाइन लंबित"),
    APPROVED_ASSIGNED("Approved & Assigned", "स्वीकृत और असाइन"),
    IN_PROGRESS("In Progress", "कार्य प्रगति पर"),
    COMPLETED("Completed", "पूर्ण"),
    DENIED("Denied", "अस्वीकृत"),
    CANCELLED("Cancelled", "रद्द")
}

enum class ProduceStatus(val labelEn: String, val labelHi: String) {
    PENDING("Assign & Approve Pending", "स्वीकृति और असाइन लंबित"),
    APPROVED_ASSIGNED("Approved / Assigned", "स्वीकृत / असाइन"),
    BUY_COMPLETED("Buy Completed", "खरीदी पूर्ण"),
    DENIED("Denied", "अस्वीकृत")
}

enum class AmcContractStatus(val labelEn: String, val labelHi: String) {
    AWAITING_CUSTOMER_ACCEPTANCE("Awaiting Customer Accept", "ग्राहक स्वीकृति लंबित"),
    PENDING_ADMIN_APPROVAL("Pending Master Admin Approval", "मास्टर एडमिन स्वीकृति लंबित"),
    APPROVED_ACTIVE("Approved & Active", "स्वीकृत व सक्रिय"),
    RENEWAL_PENDING("Renewal Pending Approval", "नवीनीकरण स्वीकृति लंबित"),
    EXPIRED("Contract Ended", "अनुबंध समाप्त")
}

enum class HardwareType(val labelEn: String, val labelHi: String) {
    THERMAL_PRINTER("Thermal Receipt Printer", "थर्मल रसीद प्रिंटर"),
    BARCODE_PRINTER("Barcode Label Printer", "बारकोड लेबल प्रिंटर"),
    NORMAL_PAPER_PRINTER("Normal Paper Printer", "सामान्य पेपर प्रिंटर"),
    BARCODE_SCANNER("Barcode Scanner", "बारकोड स्कैनर"),
    WEIGHING_SCALE("Digital Weighing Scale", "डिजिटल वजन काँटा");

    val isPrinter: Boolean
        get() = this == THERMAL_PRINTER || this == BARCODE_PRINTER || this == NORMAL_PAPER_PRINTER
}

enum class HardwareInterface(val labelEn: String, val labelHi: String) {
    BLUETOOTH("Bluetooth", "ब्लूटूथ"),
    USB_PORT("USB Port", "USB पोर्ट"),
    RS232_SERIAL("RS232 / RJ232 Serial Port", "RS232 / RJ232 सीरियल पोर्ट"),
    WIFI_NETWORK("Wi-Fi / Network (IP)", "वाई-फ़ाई / नेटवर्क (IP)")
}

enum class PrintPaperCategory(val labelEn: String, val labelHi: String) {
    BARCODE_LABEL("Barcode Label", "बारकोड लेबल"),
    THERMAL_ROLL("Thermal Receipt Roll", "थर्मल रसीद रोल"),
    NORMAL_PAPER("Normal Bill Paper", "सामान्य बिल पेपर")
}

enum class PrintPageSize(
    val labelEn: String,
    val labelHi: String,
    val widthMm: Int,
    val heightMm: Int,
    val category: PrintPaperCategory
) {
    LABEL_38_25("38 × 25 mm (1.5\" × 1\") Barcode Label", "38 × 25 मिमी बारकोड लेबल", 38, 25, PrintPaperCategory.BARCODE_LABEL),
    LABEL_40_25("40 × 25 mm Barcode Label", "40 × 25 मिमी बारकोड लेबल", 40, 25, PrintPaperCategory.BARCODE_LABEL),
    LABEL_50_25("50 × 25 mm (2\" × 1\") Barcode Label", "50 × 25 मिमी बारकोड लेबल", 50, 25, PrintPaperCategory.BARCODE_LABEL),
    LABEL_50_30("50 × 30 mm Barcode / Price Tag", "50 × 30 मिमी बारकोड / प्राइस टैग", 50, 30, PrintPaperCategory.BARCODE_LABEL),
    LABEL_50_40("50 × 40 mm Retail Sticker", "50 × 40 मिमी खुदरा स्टिकर", 50, 40, PrintPaperCategory.BARCODE_LABEL),
    LABEL_60_40("60 × 40 mm Product Label", "60 × 40 मिमी उत्पाद लेबल", 60, 40, PrintPaperCategory.BARCODE_LABEL),
    LABEL_75_50("75 × 50 mm (3\" × 2\") Barcode Label", "75 × 50 मिमी बारकोड लेबल", 75, 50, PrintPaperCategory.BARCODE_LABEL),
    LABEL_100_50("100 × 50 mm (4\" × 2\") Large Label", "100 × 50 मिमी बड़ा लेबल", 100, 50, PrintPaperCategory.BARCODE_LABEL),
    LABEL_100_75("100 × 75 mm (4\" × 3\") Warehouse Label", "100 × 75 मिमी गोदाम लेबल", 100, 75, PrintPaperCategory.BARCODE_LABEL),
    LABEL_100_150("100 × 150 mm (4\" × 6\") Shipping Label", "100 × 150 मिमी शिपिंग लेबल", 100, 150, PrintPaperCategory.BARCODE_LABEL),
    THERMAL_58MM("58 mm (2 inch) Thermal Roll", "58 मिमी (2 इंच) थर्मल रोल", 58, 210, PrintPaperCategory.THERMAL_ROLL),
    THERMAL_76MM("76 mm (3 inch) Receipt Roll", "76 मिमी (3 इंच) रसीद रोल", 76, 250, PrintPaperCategory.THERMAL_ROLL),
    THERMAL_80MM("80 mm (3.15 inch) Thermal Roll", "80 मिमी (3.15 इंच) थर्मल रोल", 80, 297, PrintPaperCategory.THERMAL_ROLL),
    THERMAL_110MM("110 mm (4 inch) Wide Thermal Roll", "110 मिमी (4 इंच) चौड़ा थर्मल रोल", 110, 297, PrintPaperCategory.THERMAL_ROLL),
    PAPER_A6("A6 (105 × 148 mm) Pocket Bill", "A6 (105 × 148 मिमी) पॉकेट बिल", 105, 148, PrintPaperCategory.NORMAL_PAPER),
    PAPER_A5("A5 (148 × 210 mm) Half-Page Bill", "A5 (148 × 210 मिमी) हाफ़-पेज बिल", 148, 210, PrintPaperCategory.NORMAL_PAPER),
    PAPER_HALF_LETTER("Half Letter (140 × 216 mm / 5.5\" × 8.5\")", "हाफ़ लेटर (140 × 216 मिमी)", 140, 216, PrintPaperCategory.NORMAL_PAPER),
    PAPER_B5("B5 (176 × 250 mm) Invoice Sheet", "B5 (176 × 250 मिमी) बिल शीट", 176, 250, PrintPaperCategory.NORMAL_PAPER),
    PAPER_A4("A4 (210 × 297 mm) Full Normal Paper", "A4 (210 × 297 मिमी) सामान्य पेपर", 210, 297, PrintPaperCategory.NORMAL_PAPER),
    PAPER_LETTER("Letter (216 × 279 mm / 8.5\" × 11\")", "लेटर (216 × 279 मिमी)", 216, 279, PrintPaperCategory.NORMAL_PAPER),
    PAPER_LEGAL("Legal (216 × 356 mm / 8.5\" × 14\")", "लीगल (216 × 356 मिमी)", 216, 356, PrintPaperCategory.NORMAL_PAPER),
    PAPER_A3("A3 (297 × 420 mm) Large Ledger Sheet", "A3 (297 × 420 मिमी) बड़ा पेपर", 297, 420, PrintPaperCategory.NORMAL_PAPER);

    val widthPt: Int
        get() = kotlin.math.round(widthMm * 72.0 / 25.4).toInt().coerceAtLeast(72)

    val heightPt: Int
        get() = kotlin.math.round(heightMm * 72.0 / 25.4).toInt().coerceAtLeast(54)

    val widthMils: Int
        get() = kotlin.math.round(widthMm * 1000.0 / 25.4).toInt().coerceAtLeast(1000)

    val heightMils: Int
        get() = kotlin.math.round(heightMm * 1000.0 / 25.4).toInt().coerceAtLeast(750)

    val isSingleLabelPerPage: Boolean
        get() = category == PrintPaperCategory.BARCODE_LABEL && this != LABEL_100_150

    val isThermalRoll: Boolean
        get() = category == PrintPaperCategory.THERMAL_ROLL
}

enum class ConnectionStatus(val labelEn: String, val labelHi: String) {
    CONNECTED("Connected", "कनेक्टेड"),
    STANDBY("Standby", "स्टैंडबाय"),
    DISCONNECTED("Disconnected", "डिस्कनेक्टेड")
}

enum class BroadcastCampaign(val labelEn: String, val labelHi: String) {
    NEW_OFFERS("New Offers", "नए ऑफ़र"),
    NEW_ARRIVALS("New Arrivals", "नया स्टॉक आया"),
    CUSTOMER_REWARDS("Customer Rewards", "ग्राहक इनाम / रिवॉर्ड्स")
}

enum class RankPeriod(val labelEn: String, val labelHi: String) {
    DAY("Today", "आज"),
    MONTH("This Month", "इस माह"),
    YEAR("This Year", "इस वर्ष")
}

enum class RankMetric(val labelEn: String, val labelHi: String) {
    HIGHEST_SALES("Highest Sales Count", "सर्वाधिक बिक्री संख्या"),
    HIGHEST_AMOUNT("Highest Amount (₹)", "सर्वाधिक राशि (₹)")
}

enum class VaultReportPeriod(val labelEn: String, val labelHi: String) {
    ALL("All Time", "सभी समय"),
    DAY("Today", "आज"),
    MONTH("This Month", "इस माह"),
    YEAR("This Year", "इस वर्ष")
}
