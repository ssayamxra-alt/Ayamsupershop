const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_ayam_001";
const OTHER_UID = "intruder_999";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users: cannot read or write any store collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = pastTime();

  await assertFails(unauthDb.collection("users").doc(OWNER_UID).collection("inventory_items").get());
  await assertFails(unauthDb.collection("users").doc(OWNER_UID).collection("profiles").doc("ADM-001").get());
  await assertFails(
    unauthDb.collection("users").doc(OWNER_UID).collection("config").doc("store").set({
      gstNumber: "22AAAAA0000A1Z5",
      pinSet: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    unauthDb.collection("top_level_unconfigured").doc("doc1").set({ hello: "world" })
  );
});

test("Cross-user isolation: authenticated user cannot read, list, create, update, or delete another owner's store", async () => {
  const created = pastTime(10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("users").doc(OWNER_UID).collection("profiles").doc("ADM-001").set({
      name: "Master Admin",
      mobile: "9340232886",
      address: "MAHULI CHAUK",
      email: "",
      roleName: "ADMIN",
      createdAt: created,
      updatedAt: created,
    });
  });

  const intruderDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  await assertFails(intruderDb.collection("users").doc(OWNER_UID).collection("profiles").get());
  await assertFails(intruderDb.collection("users").doc(OWNER_UID).collection("profiles").doc("ADM-001").get());
  await assertFails(
    intruderDb.collection("users").doc(OWNER_UID).collection("profiles").doc("ADM-001").update({
      name: "Hijacked Admin",
      updatedAt: pastTime(1000),
    })
  );
  await assertFails(
    intruderDb.collection("users").doc(OWNER_UID).collection("profiles").doc("CUST-999").set({
      name: "Fake Customer",
      mobile: "9876543210",
      address: "Somewhere",
      email: "",
      roleName: "CUSTOMER",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(intruderDb.collection("users").doc(OWNER_UID).collection("profiles").doc("ADM-001").delete());
});

test("Store Config & Financial Vault: mirrors initializeStore, updateGstNumber, setupVaultPin, and saveBankDetails", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const created = pastTime(10000);
  const storeRef = ownerDb.collection("users").doc(OWNER_UID).collection("config").doc("store");

  await assertSucceeds(
    storeRef.set({
      gstNumber: "22AAAAA0000A1Z5",
      pinSet: false,
      vaultPinHash: "",
      accountNumber: "",
      accountHolderName: "",
      ifscCode: "",
      linkedMobile: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    storeRef.update({
      gstNumber: "22BBBBB1111B1Z2",
      updatedAt: pastTime(3000),
    })
  );

  await assertSucceeds(
    storeRef.update({
      pinSet: true,
      vaultPinHash: "03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4",
      updatedAt: pastTime(2000),
    })
  );

  await assertSucceeds(
    storeRef.update({
      accountNumber: "123456789012",
      accountHolderName: "AYAM SUPER SHOP",
      ifscCode: "SBIN0001234",
      linkedMobile: "9340232886",
      updatedAt: pastTime(1000),
    })
  );

  // Print machine & page size settings update
  await assertSucceeds(
    storeRef.update({
      billPrinterId: "HW-20001",
      billPrinterName: "Office Normal Paper Printer",
      billPageSizeName: "PAPER_A4",
      barcodePrinterId: "HW-20002",
      barcodePrinterName: "TSC Barcode Printer",
      barcodePageSizeName: "LABEL_50_25",
      updatedAt: pastTime(800),
    })
  );
  await assertFails(
    storeRef.update({
      billPageSizeName: "INVALID_PAGE_SIZE",
      updatedAt: pastTime(700),
    })
  );

  // Reject mutating createdAt or adding ghost fields
  await assertFails(
    storeRef.update({
      createdAt: pastTime(500),
      updatedAt: pastTime(500),
    })
  );
  await assertFails(
    storeRef.update({
      unknownExtraKey: "evil",
      updatedAt: pastTime(500),
    })
  );
});

test("User Profiles: mirrors Mobile-OTP registration, mobile query, update, and validation rejections", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const created = pastTime(10000);
  const profilesCol = ownerDb.collection("users").doc(OWNER_UID).collection("profiles");

  await assertSucceeds(
    profilesCol.doc("CUST-001").set({
      name: "Ramesh Yadav",
      mobile: "9876543210",
      address: "Mahuli Chauk Ward 3",
      email: "",
      roleName: "CUSTOMER",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    profilesCol.doc("DRV-001").set({
      name: "Suresh Driver",
      mobile: "9876543299",
      address: "Mahuli Bus Stand",
      email: "",
      roleName: "DRIVER",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Replicate ErpRepository.getUserByMobile query
  await assertSucceeds(
    profilesCol.where("mobile", "==", "9876543210").limit(1).get()
  );

  // Reject invalid role escalation / invalid enum or short mobile or @DocumentId field leakage
  await assertFails(
    profilesCol.doc("CUST-002").set({
      uniqueId: "CUST-002", // forbidden extra field
      name: "Bad Payload",
      mobile: "9876543211",
      address: "Mahuli",
      email: "",
      roleName: "CUSTOMER",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    profilesCol.doc("CUST-003").set({
      name: "Short Mobile",
      mobile: "12345",
      address: "Mahuli",
      email: "",
      roleName: "CUSTOMER",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    profilesCol.doc("CUST-004").set({
      name: "Future Timestamp",
      mobile: "9876543212",
      address: "Mahuli",
      email: "",
      roleName: "CUSTOMER",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Inventory Items: mirrors create, POS stock deduction + soldCount increment, buying source/GST, new categories/units, and procurement merge", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const created = pastTime(10000);
  const invRef = ownerDb.collection("users").doc(OWNER_UID).collection("inventory_items").doc("ITEM-001");

  await assertSucceeds(
    invRef.set({
      barcode: "8901001000011",
      nameEn: "Sharbati Wheat (Gehu)",
      nameHi: "शरबती गेहूँ",
      categoryName: "GRAINS",
      unitName: "KILOGRAMS",
      sellingPrice: 34.0,
      buyingRate: 26.5,
      buyingFromSourceName: "FARMER",
      buyingFromPartyName: "Kisan Lal",
      purchaseWithGst: false,
      purchaseGstRatePercent: 0.0,
      stockQty: 850.0,
      lowStockThreshold: 100.0,
      fixedPrice: true,
      soldCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mirror ELECTRONIC_ELECTRICAL + METRE + purchase GST item
  const wireRef = ownerDb.collection("users").doc(OWNER_UID).collection("inventory_items").doc("ITEM-099");
  await assertSucceeds(
    wireRef.set({
      barcode: "8901001000998",
      nameEn: "Copper Electric Cable",
      nameHi: "कॉपर बिजली तार",
      categoryName: "ELECTRONIC_ELECTRICAL",
      unitName: "METRE",
      sellingPrice: 45.0,
      buyingRate: 32.0,
      buyingFromSourceName: "VENDOR",
      buyingFromPartyName: "Mahuli Electricals",
      purchaseWithGst: true,
      purchaseGstRatePercent: 18.0,
      stockQty: 200.0,
      lowStockThreshold: 25.0,
      fixedPrice: true,
      soldCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mirror GENERAL_ITEMS + DOZEN / HALF_DOZEN / NO
  const genRef = ownerDb.collection("users").doc(OWNER_UID).collection("inventory_items").doc("ITEM-100");
  await assertSucceeds(
    genRef.set({
      barcode: "8901001001001",
      nameEn: "Steel Hook Pack",
      nameHi: "स्टील हुक पैक",
      categoryName: "GENERAL_ITEMS",
      unitName: "DOZEN",
      sellingPrice: 120.0,
      buyingRate: 90.0,
      buyingFromSourceName: "CUSTOMER",
      buyingFromPartyName: "Walk-in Return",
      purchaseWithGst: false,
      purchaseGstRatePercent: 0.0,
      stockQty: 15.0,
      lowStockThreshold: 5.0,
      fixedPrice: true,
      soldCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    genRef.update({
      unitName: "HALF_DOZEN",
      updatedAt: pastTime(3000),
    })
  );
  await assertSucceeds(
    genRef.update({
      unitName: "NO",
      updatedAt: pastTime(2500),
    })
  );

  // Mirror deductSoldItemsFromInventory
  await assertSucceeds(
    invRef.update({
      stockQty: 845.0,
      soldCount: 1,
      updatedAt: pastTime(2000),
    })
  );

  // Mirror mergePurchasedItemsIntoInventory
  await assertSucceeds(
    invRef.update({
      stockQty: 945.0,
      buyingRate: 27.0,
      buyingFromSourceName: "VENDOR",
      buyingFromPartyName: "Mahuli Mandi",
      purchaseWithGst: true,
      purchaseGstRatePercent: 5.0,
      updatedAt: pastTime(1000),
    })
  );

  // Reject negative stock or invalid buyingFromSourceName
  await assertFails(
    invRef.update({
      stockQty: -5.0,
      updatedAt: pastTime(500),
    })
  );
  await assertFails(
    invRef.update({
      buyingFromSourceName: "UNKNOWN_SOURCE",
      updatedAt: pastTime(500),
    })
  );
});

test("Transactions, Home Deliveries, Service Bookings, Farmer Listings, AMC, Hardware & Vault Ledger", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const created = pastTime(10000);
  const sampleLine = {
    itemId: "ITEM-001",
    itemName: "Sharbati Wheat (Gehu)",
    itemNameHi: "शरबती गेहूँ",
    unitName: "KILOGRAMS",
    quantity: 5.0,
    rate: 34.0,
    rateLocked: true,
    manualEntry: false,
    notes: "",
  };

  // Transactions: Without GSTN & GST Tax
  const txRef = ownerDb.collection("users").doc(OWNER_UID).collection("transactions").doc("INV-20261128-0001");
  await assertSucceeds(
    txRef.set({
      typeName: "CUSTOMER_SELL",
      partyId: "CUST-001",
      partyName: "Ramesh Yadav",
      partyMobile: "9876543210",
      partyAddress: "Mahuli Chauk",
      handledById: "STF-001",
      handledByName: "Staff Operator",
      items: [sampleLine],
      subtotal: 170.0,
      gstAmount: 0.0,
      totalAmount: 170.0,
      gstEnabled: false,
      gstRatePercent: 0.0,
      storeGstinSnapshot: "",
      partyGstin: "",
      paymentModeName: "CASH",
      notes: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Transactions: With GSTN & GST Tax (18% GST)
  const gstTxRef = ownerDb.collection("users").doc(OWNER_UID).collection("transactions").doc("INV-20261128-0002");
  await assertSucceeds(
    gstTxRef.set({
      typeName: "CUSTOMER_SELL",
      partyId: "CUST-001",
      partyName: "Ramesh Yadav",
      partyMobile: "9876543210",
      partyAddress: "Mahuli Chauk",
      handledById: "STF-001",
      handledByName: "Staff Operator",
      items: [sampleLine],
      subtotal: 170.0,
      gstAmount: 30.6,
      totalAmount: 200.6,
      gstEnabled: true,
      gstRatePercent: 18.0,
      storeGstinSnapshot: "22AAAAA0000A1Z5",
      partyGstin: "22BBBBB1111B1Z2",
      paymentModeName: "ONLINE_UPI",
      notes: "GST Tax Invoice",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Assigned delivery member settling an existing transaction updates handler + payment mode + notes
  await assertSucceeds(
    txRef.update({
      paymentModeName: "ONLINE_UPI",
      handledById: "DRV-001",
      handledByName: "Suresh Driver",
      notes: "Home Delivery ORD-123456 • Delivered by Suresh Driver (DRV-001)",
      updatedAt: pastTime(2000),
    })
  );
  await assertFails(
    txRef.update({
      totalAmount: 9999.0,
      updatedAt: pastTime(1500),
    })
  );

  // Reject out-of-range GST percentage (> 100%)
  await assertFails(
    ownerDb.collection("users").doc(OWNER_UID).collection("transactions").doc("INV-BAD-GST").set({
      typeName: "CUSTOMER_SELL",
      partyId: "CUST-001",
      partyName: "Ramesh Yadav",
      partyMobile: "9876543210",
      partyAddress: "Mahuli Chauk",
      handledById: "STF-001",
      handledByName: "Staff Operator",
      items: [sampleLine],
      subtotal: 170.0,
      gstAmount: 255.0,
      totalAmount: 425.0,
      gstEnabled: true,
      gstRatePercent: 150.0,
      storeGstinSnapshot: "22AAAAA0000A1Z5",
      partyGstin: "",
      paymentModeName: "CASH",
      notes: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Home Deliveries
  const delRef = ownerDb.collection("users").doc(OWNER_UID).collection("home_deliveries").doc("ORD-123456");
  await assertSucceeds(
    delRef.set({
      customerId: "CUST-001",
      customerName: "Ramesh Yadav",
      customerMobile: "9876543210",
      deliveryAddress: "Mahuli Chauk",
      items: [sampleLine],
      totalAmount: 170.0,
      paymentModeName: "COD",
      homeDelivery: true,
      statusName: "PENDING",
      assignedStaffId: "",
      assignedStaffName: "",
      assignedStaffMobile: "",
      estimatedTime: "35 - 50 mins",
      invoiceNo: "",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    delRef.update({
      statusName: "DELIVERED",
      paymentModeName: "ONLINE_UPI",
      assignedStaffId: "STF-001",
      assignedStaffName: "Staff One",
      assignedStaffMobile: "9876500001",
      estimatedTime: "Delivered",
      invoiceNo: "DEL-20261128-0002",
      updatedAt: pastTime(1000),
    })
  );

  // Service Bookings (empty preview items + orderBy rowNumber query + immutable rowNumber guard)
  const bkgCol = ownerDb.collection("users").doc(OWNER_UID).collection("service_bookings");
  const bkgRef = bkgCol.doc("BKG-0001");
  await assertSucceeds(
    bkgRef.set({
      rowNumber: 1,
      customerId: "CUST-001",
      customerName: "Ramesh Yadav",
      customerMobile: "9876543210",
      customerAddress: "Mahuli Chauk",
      categoryName: "ELECTRICIAN",
      vehicleSubTypeName: "NONE",
      workDetailsNo1: "Submersible motor starter tripping",
      workDetailsNo2: "",
      preferredDate: "2026-11-29",
      timeSlotName: "MORNING",
      homeService: true,
      items: [],
      estimatedAmount: 0.0,
      finalAmount: 0.0,
      paymentModeName: "CASH",
      statusName: "PENDING",
      assignedMemberId: "",
      assignedMemberName: "",
      assignedMemberMobile: "",
      invoiceNo: "",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    bkgCol.doc("BKG-0002").set({
      rowNumber: 2,
      customerId: "FARM-001",
      customerName: "Kisan Lal",
      customerMobile: "9876511111",
      customerAddress: "Mahuli Chauk",
      categoryName: "COLD_STORAGE",
      vehicleSubTypeName: "NONE",
      workDetailsNo1: "Cold Storage [2°C to 8°C]: Potato • 10.0 quintal × 20 days",
      workDetailsNo2: "",
      preferredDate: "2026-11-29",
      exitDate: "2026-12-19",
      storageDays: 20,
      timeSlotName: "MORNING",
      homeService: true,
      items: [sampleLine],
      estimatedAmount: 5000.0,
      finalAmount: 0.0,
      paymentModeName: "CASH",
      statusName: "PENDING",
      assignedMemberId: "",
      assignedMemberName: "",
      assignedMemberMobile: "",
      openColdStoragePool: false,
      invoiceNo: "",
      createdAt: created,
      updatedAt: created,
    })
  );
  // Cold storage No Assign -> All Staff Pool + Staff Exit Date update
  await assertSucceeds(
    bkgCol.doc("BKG-0002").update({
      statusName: "APPROVED_ASSIGNED",
      assignedMemberId: "POOL_ALL_STAFF",
      assignedMemberName: "All Staff (Cold Storage Pool)",
      assignedMemberMobile: "",
      openColdStoragePool: true,
      exitDate: "2026-12-21",
      storageDays: 22,
      updatedAt: pastTime(600),
    })
  );
  // Reject negative storageDays or non-bool openColdStoragePool
  await assertFails(
    bkgCol.doc("BKG-0002").update({
      storageDays: -5,
      updatedAt: pastTime(550),
    })
  );
  await assertSucceeds(bkgCol.orderBy("rowNumber", "desc").limit(1).get());
  await assertFails(
    bkgRef.update({
      rowNumber: 99, // immutable!
      updatedAt: pastTime(500),
    })
  );

  // Farmer Sell Listings
  const listRef = ownerDb.collection("users").doc(OWNER_UID).collection("farmer_sell_listings").doc("SELL-123456");
  await assertSucceeds(
    listRef.set({
      farmerId: "FARM-001",
      farmerName: "Kisan Lal",
      farmerMobile: "9876511111",
      farmerAddress: "Village Mahuli",
      items: [sampleLine],
      totalAmount: 170.0,
      takenFromHome: true,
      paymentModeName: "CASH",
      statusName: "PENDING",
      assignedStaffId: "",
      assignedStaffName: "",
      invoiceNo: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // AMC Contracts
  const amcRef = ownerDb.collection("users").doc(OWNER_UID).collection("amc_contracts").doc("AMC-10001");
  await assertSucceeds(
    amcRef.set({
      customerId: "CUST-001",
      customerName: "Ramesh Yadav",
      customerMobile: "9876543210",
      equipmentOrService: "Solar Water Pump",
      startDate: "2026-11-28",
      endDate: "2027-11-27",
      contractValue: 2500.0,
      active: true,
      notes: "Quarterly checkup",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Hardware Devices (multiple printers including Normal Paper Printer + Wi-Fi interface)
  const hwCol = ownerDb.collection("users").doc(OWNER_UID).collection("hardware_devices");
  const hwRef = hwCol.doc("HW-10001");
  await assertSucceeds(
    hwRef.set({
      deviceName: "Digital Scale 30kg",
      hardwareTypeName: "WEIGHING_SCALE",
      connectionInterfaceName: "RS232_SERIAL",
      machineSerialNumber: "SN-WS-301",
      portOrMacAddress: "COM3",
      statusName: "CONNECTED",
      defaultPageSizeName: "",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    hwCol.doc("HW-20001").set({
      deviceName: "HP LaserJet Normal Paper Printer",
      hardwareTypeName: "NORMAL_PAPER_PRINTER",
      connectionInterfaceName: "WIFI_NETWORK",
      machineSerialNumber: "SN-HP-1020",
      portOrMacAddress: "192.168.1.50:9100",
      statusName: "CONNECTED",
      defaultPageSizeName: "PAPER_A4",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    hwCol.doc("HW-20002").set({
      deviceName: "Counter Thermal 80mm Printer",
      hardwareTypeName: "THERMAL_PRINTER",
      connectionInterfaceName: "BLUETOOTH",
      machineSerialNumber: "SN-TH-80",
      portOrMacAddress: "00:11:22:33:44:55",
      statusName: "CONNECTED",
      defaultPageSizeName: "THERMAL_80MM",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    hwCol.doc("HW-BAD").set({
      deviceName: "Bad Printer",
      hardwareTypeName: "NORMAL_PAPER_PRINTER",
      connectionInterfaceName: "WIFI_NETWORK",
      machineSerialNumber: "SN-BAD",
      portOrMacAddress: "192.168.1.99",
      statusName: "CONNECTED",
      defaultPageSizeName: "BAD_PAGE_SIZE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Vault Ledger
  const vltRef = ownerDb.collection("users").doc(OWNER_UID).collection("vault_ledger").doc("VLT-10001");
  await assertSucceeds(
    vltRef.set({
      invoiceNo: "INV-20261128-0001",
      credit: true,
      amount: 170.0,
      paymentModeName: "CASH",
      description: "Customer Sale: Ramesh Yadav (CUST-001)",
      settledToAccount: "Store Cash & Ledger",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    vltRef.update({
      amount: 175.0,
      description: "Adjusted total",
      paymentModeName: "ONLINE_UPI",
      settledToAccount: "A/C ****9012 (SBIN0001234)",
      updatedAt: pastTime(500),
    })
  );
  await assertSucceeds(vltRef.delete());
});

test("Vault Bank Accounts: supports multi-bank CRUD, primary switching, validation & cross-user isolation", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const intruderDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const created = pastTime(10000);
  const banksCol = ownerDb.collection("users").doc(OWNER_UID).collection("bank_accounts");

  const bank1 = banksCol.doc("BNK-1001");
  const bank2 = banksCol.doc("BNK-1002");

  await assertSucceeds(
    bank1.set({
      bankName: "State Bank of India",
      accountNumber: "123456789012",
      accountHolderName: "AYAM SUPER SHOP",
      ifscCode: "SBIN0001234",
      linkedMobile: "9340232886",
      upiId: "9340232886@upi",
      primary: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    bank2.set({
      bankName: "HDFC Bank",
      accountNumber: "50100099887766",
      accountHolderName: "AYAM SUPER SHOP",
      ifscCode: "HDFC0004321",
      linkedMobile: "9340232886",
      upiId: "ayamshop@okhdfcbank",
      primary: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Switch primary bank
  await assertSucceeds(
    bank1.update({
      primary: false,
      updatedAt: pastTime(2000),
    })
  );
  await assertSucceeds(
    bank2.update({
      primary: true,
      upiId: "ayam.mahuli@hdfcbank",
      updatedAt: pastTime(1000),
    })
  );

  // Reject empty bankName or mutating createdAt or cross-user access
  await assertFails(
    banksCol.doc("BNK-BAD").set({
      bankName: "",
      accountNumber: "111",
      accountHolderName: "Test",
      ifscCode: "SBIN0001",
      linkedMobile: "",
      upiId: "",
      primary: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    bank1.update({
      createdAt: pastTime(500),
      updatedAt: pastTime(500),
    })
  );
  await assertFails(intruderDb.collection("users").doc(OWNER_UID).collection("bank_accounts").get());
  await assertFails(intruderDb.collection("users").doc(OWNER_UID).collection("bank_accounts").doc("BNK-1001").delete());

  await assertSucceeds(bank1.delete());
});
