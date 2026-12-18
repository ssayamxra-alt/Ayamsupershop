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

  // Store Sync Code update (e.g. personal store code AYAM-OWNER1)
  await assertSucceeds(
    storeRef.update({
      storeSyncCode: "AYAM-OWNER1",
      updatedAt: pastTime(600),
    })
  );
  await assertFails(
    storeRef.update({
      storeSyncCode: "THIS_SYNC_CODE_IS_WAY_TOO_LONG_AND_EXCEEDS_FORTY_CHARS",
      updatedAt: pastTime(550),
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

  // AMC Contracts (service category dropdown, routine date, fees billing invoice, T&C acceptance, approval, renewal, negative checks)
  const amcRef = ownerDb.collection("users").doc(OWNER_UID).collection("amc_contracts").doc("AMC-10001");
  await assertSucceeds(
    amcRef.set({
      customerId: "CUST-001",
      customerName: "Ramesh Yadav",
      customerMobile: "9876543210",
      customerAddress: "Mahuli Chauk Ward 3",
      equipmentOrService: "Electrician Service",
      serviceCategoryName: "ELECTRICIAN",
      startDate: "2026-11-28",
      endDate: "2027-11-27",
      routineServiceDate: "2027-02-28",
      missedRoutineCount: 0,
      contractValue: 2500.0,
      active: false,
      statusName: "PENDING_ADMIN_APPROVAL",
      termsAccepted: true,
      acceptedAt: "2026-11-28",
      createdByMemberId: "CUST-001",
      renewalCount: 0,
      invoiceNo: "",
      paymentModeName: "CASH",
      feesPaid: false,
      notes: "T&C (7 Bilingual Points) Accepted on 2026-11-28",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    amcRef.update({
      active: true,
      statusName: "APPROVED_ACTIVE",
      invoiceNo: "AMCINV-20261128-0001",
      paymentModeName: "ONLINE_UPI",
      feesPaid: true,
      updatedAt: pastTime(2000),
    })
  );
  await assertFails(
    amcRef.update({
      serviceCategoryName: "GROCERY",
      updatedAt: pastTime(1000),
    })
  );
  await assertFails(
    amcRef.update({
      statusName: "INVALID_STATUS",
      updatedAt: pastTime(1000),
    })
  );
  await assertFails(
    amcRef.update({
      missedRoutineCount: -1,
      updatedAt: pastTime(1000),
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

test("Cross-device store directory & shared registrations: supports multi-device customer registration sync with zero-trust isolation", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const phoneBDb = testEnv.authenticatedContext("phone_b_cust_uid").firestore();
  const intruderDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const created = pastTime(10000);

  // Admin publishes store directory pointer for code AYAM497225
  const dirRef = ownerDb.collection("store_directory").doc("AYAM497225");
  await assertSucceeds(
    dirRef.set({
      storeName: "AYAM SUPER SHOP AND SERVICE CENTRE MAHULI CHAUK",
      ownerUid: OWNER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Another smartphone can read directory by exact ID (get) to resolve ownerUid, but cannot list directory
  await assertSucceeds(phoneBDb.collection("store_directory").doc("AYAM497225").get());
  await assertFails(phoneBDb.collection("store_directory").get());
  // Another device cannot hijack existing store directory
  await assertFails(
    phoneBDb.collection("store_directory").doc("AYAM497225").update({
      ownerUid: "phone_b_cust_uid",
      updatedAt: pastTime(5000),
    })
  );

  // Phone B submits a new customer registration for storeOwnerUid = OWNER_UID using per-store docId
  const regDocId = "REG-AYAM497225-9876500011-phone_";
  const regRef = phoneBDb.collection("shared_store_registrations").doc(regDocId);
  await assertSucceeds(
    regRef.set({
      storeCode: "AYAM497225",
      storeOwnerUid: OWNER_UID,
      submittedByUid: "phone_b_cust_uid",
      profileId: "CUST-009",
      name: "Sunita Devi",
      mobile: "9876500011",
      address: "Mahuli Chauk Ward 5",
      roleName: "CUSTOMER",
      syncedByAdmin: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Admin queries incoming registrations matching storeOwnerUid and marks syncedByAdmin = true
  await assertSucceeds(
    ownerDb.collection("shared_store_registrations").where("storeOwnerUid", "==", OWNER_UID).get()
  );
  await assertSucceeds(
    ownerDb.collection("shared_store_registrations").doc(regDocId).update({
      profileId: "CUST-015",
      name: "Sunita Devi Updated",
      address: "Mahuli Ward 6",
      roleName: "FARMER",
      syncedByAdmin: true,
      updatedAt: pastTime(2000),
    })
  );

  // Admin cannot hijack immutable storeOwnerUid or submittedByUid on update
  await assertFails(
    ownerDb.collection("shared_store_registrations").doc(regDocId).update({
      storeOwnerUid: OTHER_UID,
      updatedAt: pastTime(1500),
    })
  );

  // Intruder cannot list all registrations or read/delete Phone B's registration
  await assertFails(intruderDb.collection("shared_store_registrations").get());
  await assertFails(intruderDb.collection("shared_store_registrations").doc(regDocId).get());
  await assertFails(intruderDb.collection("shared_store_registrations").doc(regDocId).delete());
});

test("CRM Rewards: reward_options and reward_items CRUD, validation rejections, and cross-user isolation", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const intruderDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const created = pastTime(10000);
  const updated = pastTime(2000);

  const optsCol = ownerDb.collection("users").doc(OWNER_UID).collection("reward_options");
  const itemsCol = ownerDb.collection("users").doc(OWNER_UID).collection("reward_items");

  // Create valid reward option
  await assertSucceeds(
    optsCol.doc("RWD-OPT-1").set({
      title: "Silver Slab",
      minAmount: 500,
      minKg: 5,
      rewardBenefit: "Free 100g Sugar",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Update reward option
  await assertSucceeds(
    optsCol.doc("RWD-OPT-1").update({
      title: "Silver Plus",
      minAmount: 600,
      minKg: 6,
      rewardBenefit: "Free 200g Sugar",
      active: false,
      updatedAt: updated,
    })
  );

  // List reward options
  await assertSucceeds(optsCol.get());

  // Reject invalid reward option (empty title, negative minAmount, extra field)
  await assertFails(
    optsCol.doc("RWD-OPT-BAD1").set({
      title: "",
      minAmount: 100,
      minKg: 0,
      rewardBenefit: "None",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    optsCol.doc("RWD-OPT-BAD2").set({
      title: "Negative",
      minAmount: -50,
      minKg: 0,
      rewardBenefit: "",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    optsCol.doc("RWD-OPT-BAD3").set({
      optionId: "RWD-OPT-BAD3",
      title: "Extra ID",
      minAmount: 100,
      minKg: 1,
      rewardBenefit: "",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Create valid reward item
  await assertSucceeds(
    itemsCol.doc("RWD-ITM-1").set({
      itemName: "Steel Spoon Set",
      note: "1 Set",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Update & list reward items
  await assertSucceeds(
    itemsCol.doc("RWD-ITM-1").update({
      itemName: "Steel Spoon Set (6 pcs)",
      note: "Free gift",
      active: true,
      updatedAt: updated,
    })
  );
  await assertSucceeds(itemsCol.get());

  // Reject invalid reward item (empty itemName, extra field)
  await assertFails(
    itemsCol.doc("RWD-ITM-BAD1").set({
      itemName: "",
      note: "Oops",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    itemsCol.doc("RWD-ITM-BAD2").set({
      itemId: "RWD-ITM-BAD2",
      itemName: "Bad",
      note: "",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user isolation
  await assertFails(intruderDb.collection("users").doc(OWNER_UID).collection("reward_options").get());
  await assertFails(intruderDb.collection("users").doc(OWNER_UID).collection("reward_items").get());
  await assertFails(
    intruderDb.collection("users").doc(OWNER_UID).collection("reward_options").doc("RWD-OPT-1").delete()
  );
  await assertFails(
    intruderDb.collection("users").doc(OWNER_UID).collection("reward_items").doc("RWD-ITM-1").delete()
  );

  // Owner can delete
  await assertSucceeds(optsCol.doc("RWD-OPT-1").delete());
  await assertSucceeds(itemsCol.doc("RWD-ITM-1").delete());
});

