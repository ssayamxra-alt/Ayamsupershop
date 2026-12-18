package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.local.PreferencesManager
import com.example.data.model.AmcContractEntity
import com.example.data.model.BankAccountEntity
import com.example.data.model.BookingCategory
import com.example.data.model.BookingStatus
import com.example.data.model.BuyingFromSource
import com.example.data.model.CartLineItem
import com.example.data.model.ColdStorageConstants
import com.example.data.model.ConnectionStatus
import com.example.data.model.DeliveryStatus
import com.example.data.model.FarmerSellListingEntity
import com.example.data.model.GstBillingCalculator
import com.example.data.model.HardwareDeviceEntity
import com.example.data.model.HomeDeliveryEntity
import com.example.data.model.InventoryItemEntity
import com.example.data.model.InvoiceRetentionHelper
import com.example.data.model.ItemCategory
import com.example.data.model.LoginPortal
import com.example.data.model.MeasureUnit
import com.example.data.model.PaymentMode
import com.example.data.model.PrintSettings
import com.example.data.model.ProduceStatus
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
import com.example.data.model.TimeSlot
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.UnitConversionHelper
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.VaultLedgerEntryEntity
import com.example.data.model.VehicleSubType
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AssignmentAlertPayload(
    val referenceId: String,
    val titleEn: String,
    val titleHi: String,
    val memberMobile: String,
    val memberName: String,
    val customerMobile: String,
    val customerName: String,
    val memberMessageEn: String,
    val memberMessageHi: String,
    val customerMessageEn: String,
    val customerMessageHi: String
)

class StoreCodeConflictException(val code: String) : IllegalStateException(
    "Shop Sync Code $code is already linked to another Google account."
)

class ErpRepository(
    private val db: FirebaseFirestore,
    val prefs: PreferencesManager,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context, prefs: PreferencesManager) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        prefs
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun userRoot(uid: String) = db.collection("users").document(uid)

    private fun <T> observeSubcollection(
        uid: String,
        collectionName: String,
        mapper: (com.google.firebase.firestore.QuerySnapshot) -> List<T>
    ): Flow<List<T>> = flow {
        val cleanUid = uid.takeIf { it.isNotBlank() } ?: requireUserId()
        val path = "users/$cleanUid/$collectionName"
        emitAll(
            userRoot(cleanUid).collection(collectionName)
                .snapshots()
                .map(mapper)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == cleanUid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeStoreConfig(uid: String): Flow<StoreConfigEntity> = flow {
        val cleanUid = uid.takeIf { it.isNotBlank() } ?: requireUserId()
        val path = "users/$cleanUid/config/store"
        emitAll(
            userRoot(cleanUid).collection("config").document("store")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(StoreConfigEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: StoreConfigEntity()
                    } else {
                        StoreConfigEntity()
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == cleanUid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeUsers(uid: String): Flow<List<UserEntity>> =
        observeSubcollection(uid, "profiles") { snap ->
            snap.toObjects(UserEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAtMillis }
        }

    fun observeInventory(uid: String): Flow<List<InventoryItemEntity>> =
        observeSubcollection(uid, "inventory_items") { snap ->
            snap.toObjects(InventoryItemEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedBy { it.itemId }
        }

    fun observeTransactions(uid: String): Flow<List<TransactionEntity>> =
        observeSubcollection(uid, "transactions") { snap ->
            snap.toObjects(TransactionEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAtMillis }
        }

    fun observeHomeDeliveries(uid: String): Flow<List<HomeDeliveryEntity>> =
        observeSubcollection(uid, "home_deliveries") { snap ->
            snap.toObjects(HomeDeliveryEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAtMillis }
        }

    fun observeServiceBookings(uid: String): Flow<List<ServiceBookingEntity>> =
        observeSubcollection(uid, "service_bookings") { snap ->
            snap.toObjects(ServiceBookingEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedBy { it.rowNumber }
        }

    fun observeFarmerListings(uid: String): Flow<List<FarmerSellListingEntity>> =
        observeSubcollection(uid, "farmer_sell_listings") { snap ->
            snap.toObjects(FarmerSellListingEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAtMillis }
        }

    fun observeAmcContracts(uid: String): Flow<List<AmcContractEntity>> =
        observeSubcollection(uid, "amc_contracts") { snap ->
            snap.toObjects(AmcContractEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedBy { it.contractId }
        }

    fun observeHardwareDevices(uid: String): Flow<List<HardwareDeviceEntity>> =
        observeSubcollection(uid, "hardware_devices") { snap ->
            snap.toObjects(HardwareDeviceEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedBy { it.deviceName }
        }

    fun observeVaultLedger(uid: String): Flow<List<VaultLedgerEntryEntity>> =
        observeSubcollection(uid, "vault_ledger") { snap ->
            snap.toObjects(VaultLedgerEntryEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAtMillis }
        }

    fun observeBankAccounts(uid: String): Flow<List<BankAccountEntity>> =
        observeSubcollection(uid, "bank_accounts") { snap ->
            snap.toObjects(BankAccountEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedWith(compareByDescending<BankAccountEntity> { it.primary }.thenBy { it.createdAtMillis })
        }

    fun observeRewardOptions(uid: String): Flow<List<RewardOptionEntity>> =
        observeSubcollection(uid, "reward_options") { snap ->
            snap.toObjects(RewardOptionEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedWith(compareBy<RewardOptionEntity> { it.minAmount }.thenBy { it.minKg }.thenBy { it.createdAtMillis })
        }

    fun observeRewardItems(uid: String): Flow<List<RewardItemEntity>> =
        observeSubcollection(uid, "reward_items") { snap ->
            snap.toObjects(RewardItemEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedWith(compareBy<RewardItemEntity> { it.itemName.lowercase() }.thenBy { it.createdAtMillis })
        }

    suspend fun initializeStore(uid: String): Result<Unit> {
        var path = "users/$uid/config/store"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid) { "Signed-in user changed." }

            val configRef = userRoot(activeUid).collection("config").document("store")
            path = configRef.path
            if (!configRef.get().await().exists()) {
                configRef.set(
                    mapOf(
                        "gstNumber" to "22AAAAA0000A1Z5",
                        "pinSet" to false,
                        "vaultPinHash" to "",
                        "accountNumber" to "",
                        "accountHolderName" to "",
                        "ifscCode" to "",
                        "linkedMobile" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val adminRef = userRoot(activeUid).collection("profiles").document("ADM-001")
            path = adminRef.path
            if (!adminRef.get().await().exists()) {
                val adminUser = UserEntity(
                    uniqueId = "ADM-001",
                    name = "Ayam Super Shop Master Admin",
                    mobile = "9340232886",
                    address = "MAHULI CHAUK, PIN Code: 497225",
                    email = "",
                    roleName = UserRole.ADMIN.name
                )
                adminRef.set(adminUser.toCreateMap()).await()
            }

            val invCol = userRoot(activeUid).collection("inventory_items")
            path = invCol.path
            if (invCol.limit(1).get().await().isEmpty) {
                val batch = db.batch()
                starterCatalog().forEach { item ->
                    val docRef = invCol.document(item.itemId)
                    batch.set(docRef, item.toCreateMap())
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private val validDocIdRegex = Regex("^[a-zA-Z0-9_\\-]{1,128}$")

    private fun normalizeProfileId(raw: String): String =
        raw.trim().replace(Regex("\\s+"), "").uppercase(Locale.US)

    suspend fun getUserById(id: String): UserEntity? {
        val uid = auth.currentUser?.uid ?: return null
        val clean = normalizeProfileId(id)
        if (clean.isBlank() || !validDocIdRegex.matches(clean)) return null
        val path = "users/$uid/profiles/$clean"
        val docRef = userRoot(uid).collection("profiles").document(clean)
        return try {
            val snap = withTimeoutOrNull(2500L) { docRef.get().await() }
                ?: runCatching { docRef.get(Source.CACHE).await() }.getOrNull()
            if (snap != null && snap.exists()) {
                snap.toObject(UserEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = runCatching { docRef.get(Source.CACHE).await() }.getOrNull()
            if (cached != null && cached.exists()) {
                cached.toObject(UserEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                handleFirestoreError(e, OperationType.GET, path)
                null
            }
        }
    }

    suspend fun getUserByMobile(mobile: String): UserEntity? {
        val uid = auth.currentUser?.uid ?: return null
        val clean = mobile.trim()
        if (clean.isBlank()) return null
        val path = "users/$uid/profiles"
        return try {
            val snaps = userRoot(uid).collection("profiles")
                .whereEqualTo("mobile", clean)
                .limit(1)
                .get()
                .await()
            snaps.toObjects(UserEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).firstOrNull()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            null
        }
    }

    suspend fun findUserForPortal(identifier: String, portal: LoginPortal): UserEntity? {
        val clean = identifier.trim()
        if (clean.isBlank()) return null
        val user = getUserByMobile(clean) ?: getUserById(normalizeProfileId(clean)) ?: return null
        val allowed = when (portal) {
            LoginPortal.MASTER_ADMIN -> user.role == UserRole.ADMIN
            LoginPortal.STAFF_TECH_MECH -> user.role in listOf(
                UserRole.STAFF,
                UserRole.TECHNICIAN,
                UserRole.MECHANIC,
                UserRole.DRIVER
            )
            LoginPortal.CUSTOMER_FARMER -> user.role in listOf(
                UserRole.CUSTOMER,
                UserRole.FARMER,
                UserRole.VENDOR
            )
        }
        return if (allowed) user else null
    }

    suspend fun generateNextUniqueId(role: UserRole): String {
        val uid = requireUserId()
        val prefix = role.idPrefix
        val col = userRoot(uid).collection("profiles")
        val snaps = runCatching { col.get(Source.SERVER).await() }.getOrElse { col.get().await() }
        val maxNum = snaps.documents.mapNotNull { doc ->
            doc.id.takeIf { it.startsWith("$prefix-") }?.substringAfter("$prefix-", "")?.toIntOrNull()
        }.maxOrNull() ?: 0
        return "$prefix-${(maxNum + 1).toString().padStart(3, '0')}"
    }

    suspend fun generateNextItemId(): String {
        val uid = requireUserId()
        val snaps = userRoot(uid).collection("inventory_items").get().await()
        val maxNum = snaps.documents.mapNotNull { doc ->
            doc.id.substringAfter("ITEM-", "").toIntOrNull()
        }.maxOrNull() ?: 0
        return "ITEM-${(maxNum + 1).toString().padStart(3, '0')}"
    }

    suspend fun generateNextInvoiceNo(prefix: String = "INV"): String {
        val uid = requireUserId()
        val dateStamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        val count = userRoot(uid).collection("transactions").get().await().size() + 1
        val seq = count.toString().padStart(4, '0')
        return "$prefix-$dateStamp-$seq"
    }

    suspend fun upsertUser(user: UserEntity): Result<Unit> {
        val cleanId = normalizeProfileId(user.uniqueId)
        val normalizedUser = if (cleanId == user.uniqueId) user else user.copy(uniqueId = cleanId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/profiles/$cleanId"
        return try {
            val uid = requireUserId()
            require(cleanId.isNotBlank() && validDocIdRegex.matches(cleanId)) { "Valid Profile ID required" }
            require(normalizedUser.name.isNotBlank()) { "Name required" }
            require(normalizedUser.mobile.length in 10..15) { "Valid 10-digit mobile required" }
            val ref = userRoot(uid).collection("profiles").document(cleanId)
            docPath = ref.path
            if (ref.get().await().exists()) {
                ref.update(normalizedUser.toUpdateMap()).await()
            } else {
                ref.set(normalizedUser.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun registerUser(
        name: String,
        mobile: String,
        address: String,
        role: UserRole,
        storeCode: String? = null
    ): Result<UserEntity> = registerUserWithSyncOutcome(
        name = name,
        mobile = mobile,
        address = address,
        role = role,
        storeCode = storeCode
    ).map { it.user }

    suspend fun registerUserWithSyncOutcome(
        name: String,
        mobile: String,
        address: String,
        role: UserRole,
        storeCode: String? = null
    ): Result<RegistrationOutcome> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/profiles"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            val cleanMob = mobile.trim()
            require(cleanName.isNotBlank()) { "Name cannot be blank" }
            require(cleanMob.length in 10..15) { "Valid 10-digit mobile required" }

            val id = generateNextUniqueId(role)
            val user = UserEntity(
                uniqueId = id,
                name = cleanName,
                mobile = cleanMob,
                address = address.trim(),
                email = "",
                roleName = role.name
            )
            val ref = userRoot(uid).collection("profiles").document(id)
            docPath = ref.path
            ref.set(user.toCreateMap()).await()

            val targetCode = StoreSyncCodeHelper.normalize(
                storeCode ?: runCatching { prefs.storeSyncCodeFlow.first() }.getOrDefault(PreferencesManager.DEFAULT_STORE_CODE)
            )
            val syncResult = if (role == UserRole.ADMIN) {
                Result.success(Unit)
            } else {
                submitSharedRegistration(user = user, storeCode = targetCode)
            }
            Result.success(
                RegistrationOutcome(
                    user = user,
                    sharedSynced = syncResult.isSuccess,
                    resolvedStoreCode = targetCode,
                    syncWarning = syncResult.exceptionOrNull()?.localizedMessage
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun saveStoreSyncCodeToConfig(uid: String, cleanCode: String) {
        val ref = userRoot(uid).collection("config").document("store")
        val snap = runCatching { ref.get(Source.SERVER).await() }.getOrElse { ref.get().await() }
        if (snap.exists()) {
            ref.update(
                mapOf(
                    "storeSyncCode" to cleanCode.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            ref.set(
                mapOf(
                    "gstNumber" to "22AAAAA0000A1Z5",
                    "pinSet" to false,
                    "storeSyncCode" to cleanCode.take(40),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun publishStoreDirectoryAsAdmin(
        storeCode: String,
        storeName: String = "AYAM SUPER SHOP AND SERVICE CENTRE MAHULI CHAUK",
        allowAutoSwitchOnDefaultConflict: Boolean = false
    ): Result<String> {
        val cleanCode = StoreSyncCodeHelper.normalize(storeCode)
        var docPath = "store_directory/$cleanCode"
        return try {
            val uid = requireUserId()
            suspend fun claimOrUpdateCode(candidateCode: String): Result<String> {
                val ref = db.collection("store_directory").document(candidateCode)
                docPath = ref.path
                val snap = runCatching { ref.get(Source.SERVER).await() }.getOrElse { ref.get().await() }
                if (!snap.exists()) {
                    val entry = StoreDirectoryEntity(
                        storeCode = candidateCode,
                        storeName = storeName,
                        ownerUid = uid
                    )
                    ref.set(entry.toCreateMap()).await()
                    runCatching { saveStoreSyncCodeToConfig(uid, candidateCode) }
                    prefs.setStoreSyncCode(candidateCode)
                    return Result.success(candidateCode)
                }
                val existingOwner = snap.getString("ownerUid") ?: ""
                if (existingOwner == uid) {
                    ref.update(
                        mapOf(
                            "storeName" to storeName.take(150),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    runCatching { saveStoreSyncCodeToConfig(uid, candidateCode) }
                    prefs.setStoreSyncCode(candidateCode)
                    return Result.success(candidateCode)
                }
                return Result.failure(StoreCodeConflictException(candidateCode))
            }

            val primaryResult = claimOrUpdateCode(cleanCode)
            if (primaryResult.isSuccess) {
                return primaryResult
            }
            if (allowAutoSwitchOnDefaultConflict && cleanCode == StoreSyncCodeHelper.DEFAULT_CODE) {
                val personalCode = StoreSyncCodeHelper.buildPersonalStoreCode(uid)
                val fallbackResult = claimOrUpdateCode(personalCode)
                if (fallbackResult.isSuccess) {
                    return fallbackResult
                }
            }
            primaryResult
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resolveStoreOwnerUid(storeCode: String): String? {
        val cleanCode = StoreSyncCodeHelper.normalize(storeCode)
        val docPath = "store_directory/$cleanCode"
        return try {
            requireUserId()
            val ref = db.collection("store_directory").document(cleanCode)
            val snap = withTimeoutOrNull(6000L) {
                runCatching { ref.get(Source.SERVER).await() }.getOrElse { ref.get().await() }
            }
            snap?.takeIf { it.exists() }?.getString("ownerUid")?.takeIf { it.isNotBlank() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            null
        }
    }

    fun observeIncomingSharedRegistrations(ownerUid: String): Flow<List<SharedStoreRegistrationEntity>> = flow {
        val cleanUid = ownerUid.takeIf { it.isNotBlank() } ?: requireUserId()
        val path = "shared_store_registrations"
        emitAll(
            db.collection("shared_store_registrations")
                .whereEqualTo("storeOwnerUid", cleanUid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SharedStoreRegistrationEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .retryWhen { error, attempt ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == cleanUid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    val isPermissionDenied = firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                    if (isPermissionDenied || auth.currentUser?.uid != cleanUid) {
                        false
                    } else {
                        delay(2000L * (attempt + 1).coerceAtMost(5))
                        true
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        )
    }

    suspend fun fetchPendingSharedRegistrations(ownerUid: String): Result<List<SharedStoreRegistrationEntity>> {
        val path = "shared_store_registrations"
        return try {
            val uid = requireUserId()
            check(uid == ownerUid) { "Admin UID mismatch" }
            val query = db.collection("shared_store_registrations")
                .whereEqualTo("storeOwnerUid", uid)
            val snap = runCatching { query.get(Source.SERVER).await() }.getOrElse { query.get().await() }
            val items = snap.toObjects(SharedStoreRegistrationEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .filter { !it.syncedByAdmin }
                .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            Result.success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun submitSharedRegistration(
        user: UserEntity,
        storeCode: String
    ): Result<Unit> {
        val cleanCode = StoreSyncCodeHelper.normalize(storeCode)
        var docPath = "shared_store_registrations"
        return try {
            val uid = requireUserId()
            val ownerUid = resolveStoreOwnerUid(cleanCode)
                ?: return Result.failure(
                    IllegalStateException(
                        "Shop Sync Code '$cleanCode' is not linked to any Master Admin store yet."
                    )
                )
            if (ownerUid == uid || user.role == UserRole.ADMIN) {
                return Result.success(Unit)
            }
            val digits = user.mobile.filter { it.isDigit() }.takeLast(10)
            require(digits.length == 10) { "Valid 10-digit mobile required for sync" }
            val regId = "REG-$cleanCode-$digits-${uid.take(6)}"
            val payload = SharedStoreRegistrationEntity(
                registrationId = regId,
                storeCode = cleanCode,
                storeOwnerUid = ownerUid,
                submittedByUid = uid,
                profileId = user.uniqueId,
                name = user.name,
                mobile = user.mobile,
                address = user.address,
                roleName = user.roleName,
                syncedByAdmin = false
            )
            val ref = db.collection("shared_store_registrations").document(regId)
            docPath = ref.path
            val snap = runCatching { ref.get(Source.SERVER).await() }.getOrElse { ref.get().await() }
            if (snap.exists() && snap.getString("storeOwnerUid") == ownerUid) {
                ref.update(
                    mapOf(
                        "profileId" to user.uniqueId.take(64),
                        "name" to user.name.ifBlank { "Customer" }.take(120),
                        "address" to user.address.take(300),
                        "roleName" to user.role.name,
                        "syncedByAdmin" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(payload.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncIncomingSharedRegistrations(
        ownerUid: String,
        registrations: List<SharedStoreRegistrationEntity>
    ): Result<SharedSyncResult> {
        val pending = registrations.filter { !it.syncedByAdmin }
        if (pending.isEmpty()) return Result.success(SharedSyncResult())
        var docPath = "users/$ownerUid/profiles"
        return try {
            val uid = requireUserId()
            check(uid == ownerUid) { "Admin UID mismatch" }
            val profilesCol = userRoot(uid).collection("profiles")
            val existingProfiles = runCatching { profilesCol.get(Source.SERVER).await() }
                .getOrElse { profilesCol.get().await() }
                .toObjects(UserEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .toMutableList()
            var importedCount = 0
            var linkedExistingCount = 0

            for (reg in pending) {
                val regDigits = reg.mobile.filter { it.isDigit() }.takeLast(10)
                val existingMatch = existingProfiles.firstOrNull { p ->
                    val existingDigits = p.mobile.filter { it.isDigit() }.takeLast(10)
                    regDigits.length >= 10 && existingDigits == regDigits
                }
                val targetId = if (existingMatch != null) {
                    if ((existingMatch.address.isBlank() && reg.address.isNotBlank()) ||
                        (existingMatch.name.isBlank() && reg.name.isNotBlank())
                    ) {
                        val updatedExisting = existingMatch.copy(
                            name = existingMatch.name.ifBlank { reg.name },
                            address = existingMatch.address.ifBlank { reg.address }
                        )
                        val profRef = profilesCol.document(existingMatch.uniqueId)
                        docPath = profRef.path
                        profRef.update(updatedExisting.toUpdateMap()).await()
                    }
                    linkedExistingCount++
                    existingMatch.uniqueId
                } else {
                    val newId = generateNextUniqueId(reg.role)
                    val newUser = UserEntity(
                        uniqueId = newId,
                        name = reg.name,
                        mobile = reg.mobile,
                        address = reg.address,
                        email = "",
                        roleName = reg.role.name
                    )
                    val profRef = profilesCol.document(newId)
                    docPath = profRef.path
                    profRef.set(newUser.toCreateMap()).await()
                    existingProfiles += newUser
                    importedCount++
                    newId
                }
                val regRef = db.collection("shared_store_registrations").document(reg.registrationId)
                docPath = regRef.path
                regRef.update(reg.toAdminSyncedUpdateMap(targetId)).await()
            }
            Result.success(
                SharedSyncResult(
                    importedCount = importedCount,
                    linkedExistingCount = linkedExistingCount,
                    pendingBeforeSync = pending.size
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteUser(uniqueId: String): Result<Unit> {
        val cleanId = normalizeProfileId(uniqueId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/profiles/$cleanId"
        return try {
            val uid = requireUserId()
            require(cleanId.isNotBlank() && validDocIdRegex.matches(cleanId)) { "Valid Profile ID required" }
            val ref = userRoot(uid).collection("profiles").document(cleanId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun generateBarcode(seedOffset: Int = 0): String {
        val raw = (System.currentTimeMillis() + seedOffset).toString().takeLast(10).padStart(10, '0')
        return "890$raw"
    }

    suspend fun upsertInventoryItem(item: InventoryItemEntity): Result<Unit> {
        val resolvedItem = if (item.barcode.isBlank()) {
            item.copy(barcode = generateBarcode())
        } else {
            item
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/inventory_items/${resolvedItem.itemId}"
        return try {
            val uid = requireUserId()
            require(resolvedItem.itemId.isNotBlank()) { "Item ID required" }
            require(resolvedItem.nameEn.isNotBlank()) { "Item name required" }
            val ref = userRoot(uid).collection("inventory_items").document(resolvedItem.itemId)
            docPath = ref.path
            if (ref.get().await().exists()) {
                ref.update(resolvedItem.toUpdateMap()).await()
            } else {
                ref.set(resolvedItem.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteInventoryItem(itemId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/inventory_items/$itemId"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank()) { "Item ID required" }
            val ref = userRoot(uid).collection("inventory_items").document(itemId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun getInventoryByIdOrName(uid: String, itemId: String, itemName: String): InventoryItemEntity? {
        val invCol = userRoot(uid).collection("inventory_items")
        if (itemId.isNotBlank()) {
            val byId = invCol.document(itemId).get().await()
            if (byId.exists()) {
                return byId.toObject(InventoryItemEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }
        val byName = invCol.whereEqualTo("nameEn", itemName).limit(1).get().await()
        return byName.toObjects(InventoryItemEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).firstOrNull()
    }

    private suspend fun mergePurchasedItemsIntoInventory(
        uid: String,
        items: List<CartLineItem>,
        defaultCategory: ItemCategory = ItemCategory.GRAINS,
        buyingFromSource: BuyingFromSource = BuyingFromSource.VENDOR,
        buyingFromPartyName: String = "",
        purchaseWithGst: Boolean = false,
        purchaseGstRatePercent: Double = 0.0
    ) {
        val invCol = userRoot(uid).collection("inventory_items")
        val cleanGstRate = if (purchaseWithGst) purchaseGstRatePercent.coerceIn(0.0, 100.0) else 0.0
        for ((index, line) in items.withIndex()) {
            val existing = getInventoryByIdOrName(uid, line.itemId, line.itemName)
            if (existing != null) {
                val addedQty = convertToTargetUnit(line.quantity, line.unit, existing.unit)
                val convertedRate = if (line.rate > 0) {
                    UnitConversionHelper.convertRate(line.rate, line.unit, existing.unit)
                } else {
                    existing.buyingRate
                }
                invCol.document(existing.itemId).update(
                    mapOf(
                        "stockQty" to (existing.stockQty + addedQty).coerceAtLeast(0.0),
                        "buyingRate" to convertedRate,
                        "buyingFromSourceName" to buyingFromSource.name,
                        "buyingFromPartyName" to buyingFromPartyName.trim().take(120),
                        "purchaseWithGst" to purchaseWithGst,
                        "purchaseGstRatePercent" to cleanGstRate,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val newId = generateNextItemId()
                val newItem = InventoryItemEntity(
                    itemId = newId,
                    barcode = generateBarcode(index + 1),
                    nameEn = line.itemName.ifBlank { "Produce Item" },
                    nameHi = line.itemNameHi.ifBlank { line.itemName.ifBlank { "उपज" } },
                    categoryName = defaultCategory.name,
                    unitName = line.unit.name,
                    sellingPrice = (line.rate * 1.15).coerceAtLeast(line.rate),
                    buyingRate = line.rate.coerceAtLeast(0.0),
                    buyingFromSourceName = buyingFromSource.name,
                    buyingFromPartyName = buyingFromPartyName.trim().take(120),
                    purchaseWithGst = purchaseWithGst,
                    purchaseGstRatePercent = cleanGstRate,
                    stockQty = line.quantity.coerceAtLeast(0.0),
                    lowStockThreshold = 10.0,
                    fixedPrice = true
                )
                invCol.document(newId).set(newItem.toCreateMap()).await()
            }
        }
    }

    private suspend fun deductSoldItemsFromInventory(uid: String, items: List<CartLineItem>) {
        val invCol = userRoot(uid).collection("inventory_items")
        for (line in items) {
            val existing = getInventoryByIdOrName(uid, line.itemId, line.itemName)
            if (existing != null) {
                val deductQty = convertToTargetUnit(line.quantity, line.unit, existing.unit)
                invCol.document(existing.itemId).update(
                    mapOf(
                        "stockQty" to (existing.stockQty - deductQty).coerceAtLeast(0.0),
                        "soldCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    private fun convertToTargetUnit(qty: Double, from: MeasureUnit, to: MeasureUnit): Double {
        return UnitConversionHelper.convertQuantity(qty, from, to)
    }

    private suspend fun recordVaultSettlement(
        uid: String,
        invoiceNo: String,
        isCredit: Boolean,
        amount: Double,
        paymentMode: PaymentMode,
        description: String
    ) {
        val configSnap = userRoot(uid).collection("config").document("store").get().await()
        val config = configSnap.toObject(StoreConfigEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val acctLabel = if (config != null && config.accountNumber.isNotBlank()) {
            "A/C ****${config.accountNumber.takeLast(4)} (${config.ifscCode})"
        } else {
            "Store Cash & Ledger"
        }
        val entryId = "VLT-${System.currentTimeMillis()}-${(100..999).random()}"
        val entry = VaultLedgerEntryEntity(
            entryId = entryId,
            invoiceNo = invoiceNo,
            credit = isCredit,
            amount = amount.coerceAtLeast(0.0),
            paymentModeName = paymentMode.name,
            description = description,
            settledToAccount = acctLabel
        )
        userRoot(uid).collection("vault_ledger").document(entryId).set(entry.toCreateMap()).await()
    }

    suspend fun completePosTransaction(
        type: TransactionType,
        party: UserEntity,
        handledBy: UserEntity,
        items: List<CartLineItem>,
        paymentMode: PaymentMode,
        notes: String = "",
        gstEnabled: Boolean = false,
        gstRatePercent: Double = 0.0,
        storeGstin: String = "",
        partyGstin: String = ""
    ): Result<TransactionEntity> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/transactions"
        return try {
            val uid = requireUserId()
            require(items.isNotEmpty()) { "Cart cannot be empty" }
            val invoiceNo = generateNextInvoiceNo(if (type == TransactionType.FARMER_BUY) "PROC" else "INV")
            val rawSubtotal = items.sumOf { it.lineTotal }
            val breakdown = GstBillingCalculator.calculate(rawSubtotal, gstEnabled, gstRatePercent)
            val cleanStoreGst = if (gstEnabled) storeGstin.trim().take(30) else ""
            val cleanPartyGst = if (gstEnabled) partyGstin.trim().uppercase().take(30) else ""

            if (type == TransactionType.CUSTOMER_SELL) {
                deductSoldItemsFromInventory(uid, items)
            } else if (type == TransactionType.FARMER_BUY || type == TransactionType.VENDOR_BUY) {
                val buySource = when {
                    party.role == UserRole.FARMER || type == TransactionType.FARMER_BUY -> BuyingFromSource.FARMER
                    party.role == UserRole.CUSTOMER -> BuyingFromSource.CUSTOMER
                    else -> BuyingFromSource.VENDOR
                }
                mergePurchasedItemsIntoInventory(
                    uid = uid,
                    items = items,
                    defaultCategory = ItemCategory.GRAINS,
                    buyingFromSource = buySource,
                    buyingFromPartyName = party.name,
                    purchaseWithGst = gstEnabled,
                    purchaseGstRatePercent = breakdown.gstRatePercent
                )
            }

            val tx = TransactionEntity(
                invoiceNo = invoiceNo,
                typeName = type.name,
                partyId = party.uniqueId,
                partyName = party.name,
                partyMobile = party.mobile,
                partyAddress = party.address,
                handledById = handledBy.uniqueId,
                handledByName = handledBy.name,
                items = items.take(100),
                subtotal = breakdown.subtotal,
                gstAmount = breakdown.gstAmount,
                totalAmount = breakdown.grandTotal,
                gstEnabled = gstEnabled,
                gstRatePercent = breakdown.gstRatePercent,
                storeGstinSnapshot = cleanStoreGst,
                partyGstin = cleanPartyGst,
                paymentModeName = paymentMode.name,
                notes = notes
            )
            val txRef = userRoot(uid).collection("transactions").document(invoiceNo)
            docPath = txRef.path
            txRef.set(tx.toCreateMap()).await()

            val isCredit = type == TransactionType.CUSTOMER_SELL ||
                type == TransactionType.DELIVERY_ORDER ||
                type == TransactionType.SERVICE_BILL
            val gstTag = if (gstEnabled) " (GST ${breakdown.gstRatePercent}%)" else " (Non-GST)"
            recordVaultSettlement(
                uid = uid,
                invoiceNo = invoiceNo,
                isCredit = isCredit,
                amount = breakdown.grandTotal,
                paymentMode = paymentMode,
                description = "${type.labelEn}$gstTag: ${party.name} (${party.uniqueId})"
            )
            Result.success(tx)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun placeHomeDeliveryOrder(
        customer: UserEntity,
        address: String,
        items: List<CartLineItem>,
        paymentMode: PaymentMode,
        isHomeDelivery: Boolean,
        rewardNote: String = ""
    ): Result<Pair<HomeDeliveryEntity, TransactionEntity>> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/home_deliveries"
        return try {
            val uid = requireUserId()
            require(items.isNotEmpty()) { "Order items cannot be empty" }
            val orderId = "ORD-${System.currentTimeMillis().toString().takeLast(6)}"
            val txType = if (isHomeDelivery) TransactionType.DELIVERY_ORDER else TransactionType.CUSTOMER_SELL
            val invoiceNo = generateNextInvoiceNo(if (isHomeDelivery) "DEL" else "INV")
            val total = items.sumOf { it.lineTotal }
            val resolvedAddress = address.ifBlank { customer.address }.ifBlank { "MAHULI CHAUK" }

            deductSoldItemsFromInventory(uid, items)

            val baseNote = if (isHomeDelivery) "Home Delivery Order $orderId" else "Shop Order $orderId"
            val combinedNote = if (rewardNote.isNotBlank()) "$baseNote • $rewardNote".take(500) else baseNote

            val tx = TransactionEntity(
                invoiceNo = invoiceNo,
                typeName = txType.name,
                partyId = customer.uniqueId,
                partyName = customer.name,
                partyMobile = customer.mobile,
                partyAddress = resolvedAddress,
                handledById = customer.uniqueId,
                handledByName = customer.name,
                items = items.take(100),
                subtotal = total,
                totalAmount = total,
                paymentModeName = paymentMode.name,
                notes = combinedNote
            )
            val txRef = userRoot(uid).collection("transactions").document(invoiceNo)
            docPath = txRef.path
            txRef.set(tx.toCreateMap()).await()

            val delivery = HomeDeliveryEntity(
                orderId = orderId,
                customerId = customer.uniqueId,
                customerName = customer.name,
                customerMobile = customer.mobile,
                deliveryAddress = resolvedAddress,
                items = items.take(100),
                totalAmount = total,
                paymentModeName = paymentMode.name,
                homeDelivery = isHomeDelivery,
                statusName = DeliveryStatus.PENDING.name,
                invoiceNo = invoiceNo
            )
            val ref = userRoot(uid).collection("home_deliveries").document(orderId)
            docPath = ref.path
            ref.set(delivery.toCreateMap()).await()

            recordVaultSettlement(
                uid = uid,
                invoiceNo = invoiceNo,
                isCredit = true,
                amount = total,
                paymentMode = paymentMode,
                description = "${if (isHomeDelivery) "Home Delivery" else "Shop Order"} $orderId - ${customer.name}"
            )
            Result.success(delivery to tx)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateHomeDelivery(delivery: HomeDeliveryEntity): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/home_deliveries/${delivery.orderId}"
        return try {
            val uid = requireUserId()
            require(delivery.orderId.isNotBlank()) { "Order ID required" }
            val ref = userRoot(uid).collection("home_deliveries").document(delivery.orderId)
            docPath = ref.path
            ref.update(delivery.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteHomeDelivery(orderId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/home_deliveries/$orderId"
        return try {
            val uid = requireUserId()
            require(orderId.isNotBlank()) { "Order ID required" }
            val ref = userRoot(uid).collection("home_deliveries").document(orderId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun buildDeliveryAssignmentPayload(
        delivery: HomeDeliveryEntity,
        member: UserEntity
    ): AssignmentAlertPayload = AssignmentAlertPayload(
        referenceId = delivery.orderId,
        titleEn = "Delivery Order ${delivery.orderId} Assigned",
        titleHi = "डिलीवरी ऑर्डर ${delivery.orderId} असाइन",
        memberMobile = member.mobile,
        memberName = member.name,
        customerMobile = delivery.customerMobile,
        customerName = delivery.customerName,
        memberMessageEn = "AYAM DELIVERY ALERT: Order ${delivery.orderId} (₹${"%.2f".format(delivery.totalAmount)}) assigned to you. Customer: ${delivery.customerName} (${delivery.customerMobile}), Address: ${delivery.deliveryAddress}.",
        memberMessageHi = "अयम डिलीवरी अलर्ट: ऑर्डर ${delivery.orderId} (₹${"%.2f".format(delivery.totalAmount)}) आपको असाइन किया गया। ग्राहक: ${delivery.customerName} (${delivery.customerMobile}), पता: ${delivery.deliveryAddress}.",
        customerMessageEn = "AYAM SUPER SHOP: Your order ${delivery.orderId} is Approved & Assigned to ${member.name} (Mob: ${member.mobile}). ETA: ${delivery.estimatedTime}.",
        customerMessageHi = "अयम सुपर शॉप: आपका ऑर्डर ${delivery.orderId} स्वीकृत होकर ${member.name} (मो: ${member.mobile}) को असाइन हुआ। समय: ${delivery.estimatedTime}."
    )

    suspend fun completeHomeDeliveryPayment(
        delivery: HomeDeliveryEntity,
        handledBy: UserEntity,
        paymentMode: PaymentMode
    ): Result<TransactionEntity> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/home_deliveries/${delivery.orderId}"
        return try {
            val uid = requireUserId()
            val items = delivery.items
            val invoiceNo = delivery.invoiceNo.ifBlank { generateNextInvoiceNo("DEL") }
            val txRef = userRoot(uid).collection("transactions").document(invoiceNo)
            val existingTxSnap = txRef.get().await()

            val tx: TransactionEntity = if (existingTxSnap.exists()) {
                val settledNotes = "Home Delivery ${delivery.orderId} • Delivered by ${handledBy.name} (${handledBy.uniqueId})"
                docPath = txRef.path
                txRef.update(
                    mapOf(
                        "paymentModeName" to paymentMode.name,
                        "handledById" to handledBy.uniqueId.take(64),
                        "handledByName" to handledBy.name.ifBlank { "Delivery Member" }.take(120),
                        "notes" to settledNotes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                val existingTx = existingTxSnap.toObject(TransactionEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                (existingTx ?: TransactionEntity(
                    invoiceNo = invoiceNo,
                    typeName = TransactionType.DELIVERY_ORDER.name,
                    partyId = delivery.customerId,
                    partyName = delivery.customerName,
                    partyMobile = delivery.customerMobile,
                    partyAddress = delivery.deliveryAddress,
                    handledById = handledBy.uniqueId,
                    handledByName = handledBy.name,
                    items = items.take(100),
                    subtotal = delivery.totalAmount,
                    totalAmount = delivery.totalAmount
                )).copy(
                    paymentModeName = paymentMode.name,
                    handledById = handledBy.uniqueId,
                    handledByName = handledBy.name,
                    notes = settledNotes
                )
            } else {
                deductSoldItemsFromInventory(uid, items)
                val createdTx = TransactionEntity(
                    invoiceNo = invoiceNo,
                    typeName = TransactionType.DELIVERY_ORDER.name,
                    partyId = delivery.customerId,
                    partyName = delivery.customerName,
                    partyMobile = delivery.customerMobile,
                    partyAddress = delivery.deliveryAddress,
                    handledById = handledBy.uniqueId,
                    handledByName = handledBy.name,
                    items = items.take(100),
                    subtotal = delivery.totalAmount,
                    totalAmount = delivery.totalAmount,
                    paymentModeName = paymentMode.name,
                    notes = "Home Delivery ${delivery.orderId}"
                )
                docPath = txRef.path
                txRef.set(createdTx.toCreateMap()).await()
                recordVaultSettlement(
                    uid = uid,
                    invoiceNo = invoiceNo,
                    isCredit = true,
                    amount = delivery.totalAmount,
                    paymentMode = paymentMode,
                    description = "Home Delivery ${delivery.orderId} - ${delivery.customerName}"
                )
                createdTx
            }

            val updatedDelivery = delivery.copy(
                statusName = DeliveryStatus.DELIVERED.name,
                paymentModeName = paymentMode.name,
                invoiceNo = invoiceNo
            )
            val delRef = userRoot(uid).collection("home_deliveries").document(delivery.orderId)
            docPath = delRef.path
            delRef.update(updatedDelivery.toUpdateMap()).await()

            Result.success(tx)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createServiceBooking(
        customer: UserEntity,
        category: BookingCategory,
        vehicleSubType: VehicleSubType,
        workDetailsNo1: String,
        preferredDate: String,
        timeSlot: TimeSlot,
        isHomeService: Boolean,
        previewItems: List<CartLineItem>,
        exitDate: String = "",
        storageDays: Int = 0
    ): Result<ServiceBookingEntity> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/service_bookings"
        return try {
            val uid = requireUserId()
            require(workDetailsNo1.isNotBlank()) { "Work Details No-1 required" }
            val existing = userRoot(uid).collection("service_bookings")
                .orderBy("rowNumber", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .await()
            val maxRow = existing.documents.firstOrNull()?.getLong("rowNumber") ?: 0L
            val nextRow = maxRow + 1L
            val bookingId = "BKG-${nextRow.toString().padStart(4, '0')}"
            val estimated = previewItems.sumOf { it.lineTotal }
            val booking = ServiceBookingEntity(
                bookingId = bookingId,
                rowNumber = nextRow,
                customerId = customer.uniqueId,
                customerName = customer.name,
                customerMobile = customer.mobile,
                customerAddress = customer.address,
                categoryName = category.name,
                vehicleSubTypeName = vehicleSubType.name,
                workDetailsNo1 = workDetailsNo1.trim(),
                preferredDate = preferredDate,
                exitDate = exitDate.trim(),
                storageDays = storageDays.coerceAtLeast(0),
                timeSlotName = timeSlot.name,
                homeService = isHomeService,
                items = previewItems.take(100),
                estimatedAmount = estimated,
                finalAmount = estimated,
                statusName = BookingStatus.PENDING.name
            )
            val ref = userRoot(uid).collection("service_bookings").document(bookingId)
            docPath = ref.path
            ref.set(booking.toCreateMap()).await()
            Result.success(booking)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateServiceBooking(booking: ServiceBookingEntity): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/service_bookings/${booking.bookingId}"
        return try {
            val uid = requireUserId()
            require(booking.bookingId.isNotBlank()) { "Booking ID required" }
            val ref = userRoot(uid).collection("service_bookings").document(booking.bookingId)
            docPath = ref.path
            ref.update(booking.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteServiceBooking(bookingId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/service_bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(bookingId.isNotBlank()) { "Booking ID required" }
            val ref = userRoot(uid).collection("service_bookings").document(bookingId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun assignServiceBooking(
        booking: ServiceBookingEntity,
        member: UserEntity
    ): Result<AssignmentAlertPayload> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/service_bookings/${booking.bookingId}"
        return try {
            val uid = requireUserId()
            val updated = booking.copy(
                assignedMemberId = member.uniqueId,
                assignedMemberName = member.name,
                assignedMemberMobile = member.mobile,
                openColdStoragePool = false,
                statusName = BookingStatus.APPROVED_ASSIGNED.name
            )
            val ref = userRoot(uid).collection("service_bookings").document(booking.bookingId)
            docPath = ref.path
            ref.update(updated.toUpdateMap()).await()
            Result.success(
                AssignmentAlertPayload(
                    referenceId = updated.bookingId,
                    titleEn = "Service Booking #${updated.rowNumber} Assigned",
                    titleHi = "सर्विस बुकिंग #${updated.rowNumber} असाइन",
                    memberMobile = member.mobile,
                    memberName = member.name,
                    customerMobile = booking.customerMobile,
                    customerName = booking.customerName,
                    memberMessageEn = "AYAM SERVICE ALERT: Job #${updated.rowNumber} (${updated.bookingId}) - ${updated.category.labelEn} assigned to you. Customer: ${updated.customerName} (${updated.customerMobile}), Addr: ${updated.customerAddress}, Date: ${updated.preferredDate} ${updated.timeSlot.labelEn}.",
                    memberMessageHi = "अयम सर्विस अलर्ट: जॉब #${updated.rowNumber} (${updated.bookingId}) - ${updated.category.labelHi} आपको असाइन किया गया। ग्राहक: ${updated.customerName} (${updated.customerMobile}), पता: ${updated.customerAddress}, दिनांक: ${updated.preferredDate}.",
                    customerMessageEn = "AYAM SUPER SHOP: Your booking #${updated.rowNumber} (${updated.bookingId}) is Approved! Assigned ${member.name} (Mob: ${member.mobile}).",
                    customerMessageHi = "अयम सुपर शॉप: आपकी बुकिंग #${updated.rowNumber} (${updated.bookingId}) स्वीकृत! असाइन कर्मी: ${member.name} (मो: ${member.mobile})."
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun assignColdStorageToAllStaffPool(booking: ServiceBookingEntity): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/service_bookings/${booking.bookingId}"
        return try {
            val uid = requireUserId()
            require(booking.category == BookingCategory.COLD_STORAGE) {
                "Open staff pool assignment is only available for Cold Storage bookings."
            }
            val updated = booking.copy(
                assignedMemberId = ColdStorageConstants.UNASSIGNED_POOL_ID,
                assignedMemberName = "All Staff (Cold Storage Pool)",
                assignedMemberMobile = "",
                openColdStoragePool = true,
                statusName = BookingStatus.APPROVED_ASSIGNED.name
            )
            val ref = userRoot(uid).collection("service_bookings").document(booking.bookingId)
            docPath = ref.path
            ref.update(updated.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun completeServiceBookingPayment(
        booking: ServiceBookingEntity,
        handledBy: UserEntity,
        finalItems: List<CartLineItem>,
        workDetailsNo2: String,
        paymentMode: PaymentMode
    ): Result<TransactionEntity> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/service_bookings/${booking.bookingId}"
        return try {
            val uid = requireUserId()
            val safeItems = finalItems.ifEmpty {
                listOf(
                    CartLineItem(
                        itemId = "SRV",
                        itemName = booking.category.labelEn,
                        itemNameHi = booking.category.labelHi,
                        unitName = MeasureUnit.QTY.name,
                        quantity = 1.0,
                        rate = booking.estimatedAmount.coerceAtLeast(150.0),
                        rateLocked = false,
                        manualEntry = true
                    )
                )
            }
            val invoiceNo = booking.invoiceNo.ifBlank { generateNextInvoiceNo("SRV") }
            val total = safeItems.sumOf { it.lineTotal }
            deductSoldItemsFromInventory(uid, safeItems.filter { !it.isManualEntry })

            val tx = TransactionEntity(
                invoiceNo = invoiceNo,
                typeName = TransactionType.SERVICE_BILL.name,
                partyId = booking.customerId,
                partyName = booking.customerName,
                partyMobile = booking.customerMobile,
                partyAddress = booking.customerAddress,
                handledById = handledBy.uniqueId,
                handledByName = handledBy.name,
                items = safeItems.take(100),
                subtotal = total,
                totalAmount = total,
                paymentModeName = paymentMode.name,
                notes = "${booking.category.labelEn} | Work: $workDetailsNo2"
            )
            val txRef = userRoot(uid).collection("transactions").document(invoiceNo)
            docPath = txRef.path
            txRef.set(tx.toCreateMap()).await()

            val updatedBooking = booking.copy(
                workDetailsNo2 = workDetailsNo2,
                items = safeItems.take(100),
                finalAmount = total,
                paymentModeName = paymentMode.name,
                statusName = BookingStatus.COMPLETED.name,
                invoiceNo = invoiceNo,
                assignedMemberId = if (booking.isOpenColdStoragePool) handledBy.uniqueId else booking.assignedMemberId,
                assignedMemberName = if (booking.isOpenColdStoragePool) handledBy.name else booking.assignedMemberName,
                assignedMemberMobile = if (booking.isOpenColdStoragePool) handledBy.mobile else booking.assignedMemberMobile,
                openColdStoragePool = false
            )
            val bkgRef = userRoot(uid).collection("service_bookings").document(booking.bookingId)
            docPath = bkgRef.path
            bkgRef.update(updatedBooking.toUpdateMap()).await()

            recordVaultSettlement(
                uid = uid,
                invoiceNo = invoiceNo,
                isCredit = true,
                amount = total,
                paymentMode = paymentMode,
                description = "Service ${booking.bookingId} (${booking.category.labelEn})"
            )
            Result.success(tx)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteExpiredTransactions(uid: String, nowMillis: Long = System.currentTimeMillis()): Int {
        val cleanUid = uid.takeIf { it.isNotBlank() } ?: auth.currentUser?.uid ?: return 0
        val colPath = "users/$cleanUid/transactions"
        return try {
            val cutoff = InvoiceRetentionHelper.cutoffMillis(nowMillis)
            val snaps = userRoot(cleanUid).collection("transactions").get().await()
            val expiredDocs = snaps.documents.filter { doc ->
                val ts = doc.getTimestamp("createdAt")?.toDate()?.time
                ts != null && ts < cutoff
            }
            if (expiredDocs.isEmpty()) return 0
            expiredDocs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            expiredDocs.size
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, colPath)
            0
        }
    }

    suspend fun deleteTransaction(invoiceNo: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/transactions/$invoiceNo"
        return try {
            val uid = requireUserId()
            val cleanInvoiceNo = invoiceNo.trim()
            require(cleanInvoiceNo.isNotBlank()) { "Invoice number required" }
            val ref = userRoot(uid).collection("transactions").document(cleanInvoiceNo)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitFarmerSellListing(
        farmer: UserEntity,
        items: List<CartLineItem>,
        takenFromHome: Boolean,
        paymentMode: PaymentMode
    ): Result<FarmerSellListingEntity> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/farmer_sell_listings"
        return try {
            val uid = requireUserId()
            require(items.isNotEmpty()) { "Produce items cannot be empty" }
            val listingId = "SELL-${System.currentTimeMillis().toString().takeLast(6)}"
            val total = items.sumOf { it.lineTotal }
            val listing = FarmerSellListingEntity(
                listingId = listingId,
                farmerId = farmer.uniqueId,
                farmerName = farmer.name,
                farmerMobile = farmer.mobile,
                farmerAddress = farmer.address,
                items = items.take(100),
                totalAmount = total,
                takenFromHome = takenFromHome,
                paymentModeName = paymentMode.name,
                statusName = ProduceStatus.PENDING.name
            )
            val ref = userRoot(uid).collection("farmer_sell_listings").document(listingId)
            docPath = ref.path
            ref.set(listing.toCreateMap()).await()
            Result.success(listing)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun approveAndBuyFarmerListing(
        listing: FarmerSellListingEntity,
        handledBy: UserEntity
    ): Result<TransactionEntity> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/farmer_sell_listings/${listing.listingId}"
        return try {
            val uid = requireUserId()
            val items = listing.items
            val invoiceNo = listing.invoiceNo.ifBlank { generateNextInvoiceNo("PROC") }
            mergePurchasedItemsIntoInventory(
                uid = uid,
                items = items,
                defaultCategory = ItemCategory.GRAINS,
                buyingFromSource = BuyingFromSource.FARMER,
                buyingFromPartyName = listing.farmerName,
                purchaseWithGst = false,
                purchaseGstRatePercent = 0.0
            )

            val tx = TransactionEntity(
                invoiceNo = invoiceNo,
                typeName = TransactionType.FARMER_BUY.name,
                partyId = listing.farmerId,
                partyName = listing.farmerName,
                partyMobile = listing.farmerMobile,
                partyAddress = listing.farmerAddress,
                handledById = handledBy.uniqueId,
                handledByName = handledBy.name,
                items = items.take(100),
                subtotal = listing.totalAmount,
                totalAmount = listing.totalAmount,
                paymentModeName = listing.paymentMode.name,
                notes = "Farmer Sell Listing ${listing.listingId}" +
                    if (listing.takenFromHome) " (Pickup from Home)" else ""
            )
            val txRef = userRoot(uid).collection("transactions").document(invoiceNo)
            docPath = txRef.path
            txRef.set(tx.toCreateMap()).await()

            val updatedListing = listing.copy(
                statusName = ProduceStatus.BUY_COMPLETED.name,
                assignedStaffId = handledBy.uniqueId,
                assignedStaffName = handledBy.name,
                invoiceNo = invoiceNo
            )
            val listRef = userRoot(uid).collection("farmer_sell_listings").document(listing.listingId)
            docPath = listRef.path
            listRef.update(updatedListing.toUpdateMap()).await()

            recordVaultSettlement(
                uid = uid,
                invoiceNo = invoiceNo,
                isCredit = false,
                amount = listing.totalAmount,
                paymentMode = listing.paymentMode,
                description = "Produce Buy ${listing.listingId} - ${listing.farmerName}"
            )
            Result.success(tx)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun assignFarmerListingPickup(
        listing: FarmerSellListingEntity,
        member: UserEntity
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/farmer_sell_listings/${listing.listingId}"
        return try {
            val uid = requireUserId()
            require(listing.listingId.isNotBlank()) { "Listing ID required" }
            val updated = listing.copy(
                assignedStaffId = member.uniqueId,
                assignedStaffName = member.name
            )
            val listRef = userRoot(uid).collection("farmer_sell_listings").document(listing.listingId)
            docPath = listRef.path
            listRef.update(updated.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFarmerListing(listingId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/farmer_sell_listings/$listingId"
        return try {
            val uid = requireUserId()
            require(listingId.isNotBlank()) { "Listing ID required" }
            val ref = userRoot(uid).collection("farmer_sell_listings").document(listingId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertAmcContract(contract: AmcContractEntity): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/amc_contracts/${contract.contractId}"
        return try {
            val uid = requireUserId()
            require(contract.contractId.isNotBlank()) { "Contract ID required" }
            val ref = userRoot(uid).collection("amc_contracts").document(contract.contractId)
            docPath = ref.path
            if (ref.get().await().exists()) {
                ref.update(contract.toUpdateMap()).await()
            } else {
                ref.set(contract.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun generateAmcFeeInvoice(
        contract: AmcContractEntity,
        resolvedCustomerAddress: String,
        handledBy: UserEntity,
        paymentMode: PaymentMode,
        storeGstin: String,
        extraNotes: String = ""
    ): Result<TransactionEntity> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/amc_contracts/${contract.contractId}"
        return try {
            val uid = requireUserId()
            require(contract.contractId.isNotBlank()) { "Contract ID required" }
            if (contract.invoiceNo.isNotBlank()) {
                val existingSnap = userRoot(uid).collection("transactions").document(contract.invoiceNo).get().await()
                val existingTx = existingSnap.takeIf { it.exists() }
                    ?.toObject(TransactionEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existingTx != null) {
                    return Result.success(existingTx)
                }
            }

            val invoiceNo = contract.invoiceNo.ifBlank { generateNextInvoiceNo("AMCINV") }
            val feeAmount = contract.contractValue.coerceAtLeast(0.0)
            val routineDate = contract.routineServiceDate.ifBlank { contract.startDate }
            val cleanAddress = resolvedCustomerAddress.ifBlank { contract.customerAddress }.ifBlank { "Mahuli Chauk" }

            val lineItem = CartLineItem(
                itemId = contract.contractId,
                itemName = "AMC Annual Fee: ${contract.equipmentOrService}",
                itemNameHi = "AMC वार्षिक शुल्क: ${contract.equipmentOrService}",
                unitName = MeasureUnit.QTY.name,
                quantity = 1.0,
                rate = feeAmount,
                rateLocked = false,
                manualEntry = true,
                notes = "Valid ${contract.startDate} → ${contract.endDate} | Routine Date: $routineDate"
            )

            val tx = TransactionEntity(
                invoiceNo = invoiceNo,
                typeName = TransactionType.SERVICE_BILL.name,
                partyId = contract.customerId.ifBlank { contract.contractId },
                partyName = contract.customerName,
                partyMobile = contract.customerMobile,
                partyAddress = cleanAddress,
                handledById = handledBy.uniqueId,
                handledByName = handledBy.name,
                items = listOf(lineItem),
                subtotal = feeAmount,
                gstAmount = 0.0,
                totalAmount = feeAmount,
                gstEnabled = false,
                gstRatePercent = 0.0,
                storeGstinSnapshot = storeGstin.trim().take(30),
                partyGstin = "",
                paymentModeName = paymentMode.name,
                notes = extraNotes.ifBlank {
                    "AMC ${contract.contractId} Fee Invoice • ${contract.startDate} → ${contract.endDate} • Routine: $routineDate"
                }.take(500)
            )
            val txRef = userRoot(uid).collection("transactions").document(invoiceNo)
            docPath = txRef.path
            txRef.set(tx.toCreateMap()).await()

            recordVaultSettlement(
                uid = uid,
                invoiceNo = invoiceNo,
                isCredit = true,
                amount = feeAmount,
                paymentMode = paymentMode,
                description = "AMC Fee ${contract.contractId} - ${contract.customerName}"
            )

            val updatedContract = contract.copy(
                customerAddress = cleanAddress,
                invoiceNo = invoiceNo,
                paymentModeName = paymentMode.name,
                feesPaid = true
            )
            val amcRef = userRoot(uid).collection("amc_contracts").document(contract.contractId)
            docPath = amcRef.path
            if (amcRef.get().await().exists()) {
                amcRef.update(updatedContract.toUpdateMap()).await()
            } else {
                amcRef.set(updatedContract.toCreateMap()).await()
            }
            Result.success(tx)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAmcContract(contractId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/amc_contracts/$contractId"
        return try {
            val uid = requireUserId()
            require(contractId.isNotBlank()) { "Contract ID required" }
            val ref = userRoot(uid).collection("amc_contracts").document(contractId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertHardwareDevice(device: HardwareDeviceEntity): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/hardware_devices/${device.deviceId}"
        return try {
            val uid = requireUserId()
            require(device.deviceId.isNotBlank()) { "Device ID required" }
            val ref = userRoot(uid).collection("hardware_devices").document(device.deviceId)
            docPath = ref.path
            if (ref.get().await().exists()) {
                ref.update(device.toUpdateMap()).await()
            } else {
                ref.set(device.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteHardwareDevice(deviceId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/hardware_devices/$deviceId"
        return try {
            val uid = requireUserId()
            require(deviceId.isNotBlank()) { "Device ID required" }
            val ref = userRoot(uid).collection("hardware_devices").document(deviceId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setHardwareStatus(device: HardwareDeviceEntity, status: ConnectionStatus): Result<Unit> {
        return upsertHardwareDevice(device.copy(statusName = status.name))
    }

    suspend fun upsertVaultEntry(entry: VaultLedgerEntryEntity): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/vault_ledger/${entry.entryId}"
        return try {
            val uid = requireUserId()
            require(entry.entryId.isNotBlank()) { "Vault Entry ID required" }
            val ref = userRoot(uid).collection("vault_ledger").document(entry.entryId)
            docPath = ref.path
            if (ref.get().await().exists()) {
                ref.update(entry.toUpdateMap()).await()
            } else {
                ref.set(entry.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteVaultEntry(entryId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/vault_ledger/$entryId"
        return try {
            val uid = requireUserId()
            require(entryId.isNotBlank()) { "Vault Entry ID required" }
            val ref = userRoot(uid).collection("vault_ledger").document(entryId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStoreGstNumber(gst: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/config/store"
        return try {
            val uid = requireUserId()
            val ref = userRoot(uid).collection("config").document("store")
            docPath = ref.path
            val clean = gst.trim().uppercase().take(30)
            if (ref.get().await().exists()) {
                ref.update(mapOf("gstNumber" to clean, "updatedAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.set(
                    mapOf(
                        "gstNumber" to clean,
                        "pinSet" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setupVaultPin(pin: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/config/store"
        return try {
            val uid = requireUserId()
            val ref = userRoot(uid).collection("config").document("store")
            docPath = ref.path
            val hash = prefs.sha256(pin)
            if (ref.get().await().exists()) {
                ref.update(
                    mapOf(
                        "pinSet" to true,
                        "vaultPinHash" to hash,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "gstNumber" to "22AAAAA0000A1Z5",
                        "pinSet" to true,
                        "vaultPinHash" to hash,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun verifyVaultPin(pin: String): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        return try {
            val snap = userRoot(uid).collection("config").document("store").get().await()
            val stored = snap.getString("vaultPinHash") ?: return false
            stored.isNotBlank() && stored == prefs.sha256(pin)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$uid/config/store")
            false
        }
    }

    suspend fun saveBankDetails(
        accountNumber: String,
        holderName: String,
        ifsc: String,
        linkedMobile: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/config/store"
        return try {
            val uid = requireUserId()
            val ref = userRoot(uid).collection("config").document("store")
            docPath = ref.path
            val updates = mapOf(
                "accountNumber" to accountNumber.trim().take(40),
                "accountHolderName" to holderName.trim().take(120),
                "ifscCode" to ifsc.trim().uppercase().take(20),
                "linkedMobile" to linkedMobile.trim().take(20),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (ref.get().await().exists()) {
                ref.update(updates).await()
            } else {
                ref.set(
                    updates + mapOf(
                        "gstNumber" to "22AAAAA0000A1Z5",
                        "pinSet" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun savePrintSettings(settings: PrintSettings): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/config/store"
        return try {
            val uid = requireUserId()
            val ref = userRoot(uid).collection("config").document("store")
            docPath = ref.path
            val updates = mapOf(
                "billPrinterId" to settings.billPrinterId.trim().take(80),
                "billPrinterName" to settings.billPrinterName.trim().take(120),
                "billPageSizeName" to settings.billPageSize.name,
                "barcodePrinterId" to settings.barcodePrinterId.trim().take(80),
                "barcodePrinterName" to settings.barcodePrinterName.trim().take(120),
                "barcodePageSizeName" to settings.barcodePageSize.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (ref.get().await().exists()) {
                ref.update(updates).await()
            } else {
                ref.set(
                    updates + mapOf(
                        "gstNumber" to "22AAAAA0000A1Z5",
                        "pinSet" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertBankAccount(account: BankAccountEntity): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/bank_accounts"
        return try {
            val uid = requireUserId()
            require(account.bankName.isNotBlank()) { "Bank name is required" }
            require(account.accountNumber.isNotBlank()) { "Account number is required" }
            require(account.accountHolderName.isNotBlank()) { "Account holder name is required" }
            require(account.ifscCode.isNotBlank()) { "IFSC code is required" }

            val col = userRoot(uid).collection("bank_accounts")
            val existingDocs = col.get().await()
            val bankId = account.bankId.ifBlank { "BNK-${System.currentTimeMillis()}-${(100..999).random()}" }
            val makePrimary = account.primary || existingDocs.isEmpty || (existingDocs.size() == 1 && existingDocs.documents.first().id == bankId)
            val finalAccount = account.copy(bankId = bankId, primary = makePrimary)
            val targetRef = col.document(bankId)
            docPath = targetRef.path

            val batch = db.batch()
            if (makePrimary) {
                existingDocs.documents.forEach { doc ->
                    if (doc.id != bankId && doc.getBoolean("primary") == true) {
                        batch.update(doc.reference, mapOf("primary" to false, "updatedAt" to FieldValue.serverTimestamp()))
                    }
                }
            }
            val exists = existingDocs.documents.any { it.id == bankId }
            if (exists) {
                batch.update(targetRef, finalAccount.toUpdateMap())
            } else {
                batch.set(targetRef, finalAccount.toCreateMap())
            }
            batch.commit().await()

            if (makePrimary) {
                saveBankDetails(
                    accountNumber = finalAccount.accountNumber,
                    holderName = finalAccount.accountHolderName,
                    ifsc = finalAccount.ifscCode,
                    linkedMobile = finalAccount.linkedMobile
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setPrimaryBankAccount(bankId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/bank_accounts/$bankId"
        return try {
            val uid = requireUserId()
            require(bankId.isNotBlank()) { "Bank ID required" }
            val col = userRoot(uid).collection("bank_accounts")
            val snaps = col.get().await()
            val targetSnap = snaps.documents.firstOrNull { it.id == bankId }
                ?: return Result.failure(IllegalArgumentException("Bank account not found"))
            val targetEntity = targetSnap.toObject(BankAccountEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalArgumentException("Bank account invalid"))

            val batch = db.batch()
            snaps.documents.forEach { doc ->
                val shouldBePrimary = doc.id == bankId
                if (doc.getBoolean("primary") != shouldBePrimary) {
                    batch.update(doc.reference, mapOf("primary" to shouldBePrimary, "updatedAt" to FieldValue.serverTimestamp()))
                }
            }
            batch.commit().await()

            saveBankDetails(
                accountNumber = targetEntity.accountNumber,
                holderName = targetEntity.accountHolderName,
                ifsc = targetEntity.ifscCode,
                linkedMobile = targetEntity.linkedMobile
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBankAccount(bankId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/bank_accounts/$bankId"
        return try {
            val uid = requireUserId()
            require(bankId.isNotBlank()) { "Bank ID required" }
            val col = userRoot(uid).collection("bank_accounts")
            val ref = col.document(bankId)
            docPath = ref.path
            val snap = ref.get().await()
            val wasPrimary = snap.getBoolean("primary") == true
            ref.delete().await()

            if (wasPrimary) {
                val remaining = col.get().await().toObjects(BankAccountEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .firstOrNull()
                if (remaining != null) {
                    col.document(remaining.bankId).update(
                        mapOf("primary" to true, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                    saveBankDetails(
                        accountNumber = remaining.accountNumber,
                        holderName = remaining.accountHolderName,
                        ifsc = remaining.ifscCode,
                        linkedMobile = remaining.linkedMobile
                    )
                } else {
                    saveBankDetails("", "", "", "")
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ==================== CRM REWARD OPTIONS & REWARD ITEMS ====================

    suspend fun saveRewardOption(option: RewardOptionEntity, isNew: Boolean): Result<RewardOptionEntity> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/reward_options"
        return try {
            val uid = requireUserId()
            val cleanTitle = option.title.trim().take(160)
            require(cleanTitle.isNotEmpty()) { "Reward option title is required" }
            require(option.minAmount >= 0.0) { "Amount cannot be negative" }
            require(option.minKg >= 0.0) { "Weight (Kg) cannot be negative" }

            val col = userRoot(uid).collection("reward_options")
            val targetId = if (isNew || option.optionId.isBlank()) {
                "RWD-${System.currentTimeMillis().toString().takeLast(8)}"
            } else {
                option.optionId
            }
            val ref = col.document(targetId)
            docPath = ref.path
            val normalized = option.copy(optionId = targetId, title = cleanTitle)
            if (isNew || option.optionId.isBlank()) {
                ref.set(normalized.toCreateMap()).await()
            } else {
                ref.update(normalized.toUpdateMap()).await()
            }
            Result.success(normalized)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteRewardOption(optionId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/reward_options/$optionId"
        return try {
            val uid = requireUserId()
            require(optionId.isNotBlank()) { "Reward option ID required" }
            val ref = userRoot(uid).collection("reward_options").document(optionId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveRewardItem(item: RewardItemEntity, isNew: Boolean): Result<RewardItemEntity> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/reward_items"
        return try {
            val uid = requireUserId()
            val cleanName = item.itemName.trim().take(160)
            require(cleanName.isNotEmpty()) { "Reward item name is required" }

            val col = userRoot(uid).collection("reward_items")
            val targetId = if (isNew || item.itemId.isBlank()) {
                "RWI-${System.currentTimeMillis().toString().takeLast(8)}"
            } else {
                item.itemId
            }
            val ref = col.document(targetId)
            docPath = ref.path
            val normalized = item.copy(itemId = targetId, itemName = cleanName)
            if (isNew || item.itemId.isBlank()) {
                ref.set(normalized.toCreateMap()).await()
            } else {
                ref.update(normalized.toUpdateMap()).await()
            }
            Result.success(normalized)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteRewardItem(itemId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/reward_items/$itemId"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank()) { "Reward item ID required" }
            val ref = userRoot(uid).collection("reward_items").document(itemId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun replaceRewardOptionsFromCsv(rawCsv: String): Result<Int> {
        val docPath = "users/${auth.currentUser?.uid ?: "unauth"}/reward_options"
        return try {
            val uid = requireUserId()
            val col = userRoot(uid).collection("reward_options")
            val parsed = RewardCartSelectionHelper.parseCommaSeparated(rawCsv)
            val existing = col.get().await().documents
            val batch = db.batch()
            existing.forEach { doc -> batch.delete(doc.reference) }
            val stamp = System.currentTimeMillis()
            parsed.forEachIndexed { idx, label ->
                val docId = "RWD-${(idx + 1).toString().padStart(3, '0')}-${(stamp % 100000)}"
                val entity = RewardOptionEntity(
                    optionId = docId,
                    title = label,
                    minAmount = 0.0,
                    minKg = 0.0,
                    rewardBenefit = "",
                    active = true
                )
                batch.set(col.document(docId), entity.toCreateMap())
            }
            batch.commit().await()
            Result.success(parsed.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun replaceRewardItemsFromCsv(rawCsv: String): Result<Int> {
        val docPath = "users/${auth.currentUser?.uid ?: "unauth"}/reward_items"
        return try {
            val uid = requireUserId()
            val col = userRoot(uid).collection("reward_items")
            val parsed = RewardCartSelectionHelper.parseCommaSeparated(rawCsv)
            val existing = col.get().await().documents
            val batch = db.batch()
            existing.forEach { doc -> batch.delete(doc.reference) }
            val stamp = System.currentTimeMillis()
            parsed.forEachIndexed { idx, label ->
                val docId = "RWI-${(idx + 1).toString().padStart(3, '0')}-${(stamp % 100000)}"
                val entity = RewardItemEntity(
                    itemId = docId,
                    itemName = label,
                    note = "",
                    active = true
                )
                batch.set(col.document(docId), entity.toCreateMap())
            }
            batch.commit().await()
            Result.success(parsed.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private fun starterCatalog(): List<InventoryItemEntity> = listOf(
        InventoryItemEntity(
            itemId = "ITEM-001",
            barcode = "8901001000011",
            nameEn = "Sharbati Wheat (Gehu)",
            nameHi = "शरबती गेहूँ",
            categoryName = ItemCategory.GRAINS.name,
            unitName = MeasureUnit.KILOGRAMS.name,
            sellingPrice = 34.0,
            buyingRate = 26.5,
            buyingFromSourceName = BuyingFromSource.FARMER.name,
            buyingFromPartyName = "Mahuli Farmer Mandi",
            purchaseWithGst = false,
            purchaseGstRatePercent = 0.0,
            stockQty = 850.0,
            lowStockThreshold = 100.0,
            fixedPrice = true
        ),
        InventoryItemEntity(
            itemId = "ITEM-002",
            barcode = "8901001000028",
            nameEn = "Jeera Rice (Swarna)",
            nameHi = "जीरा चावल (स्वर्णा)",
            categoryName = ItemCategory.GRAINS.name,
            unitName = MeasureUnit.KILOGRAMS.name,
            sellingPrice = 48.0,
            buyingRate = 38.0,
            buyingFromSourceName = BuyingFromSource.FARMER.name,
            buyingFromPartyName = "Mahuli Kisan Sangh",
            purchaseWithGst = false,
            purchaseGstRatePercent = 0.0,
            stockQty = 620.0,
            lowStockThreshold = 80.0,
            fixedPrice = true
        ),
        InventoryItemEntity(
            itemId = "ITEM-003",
            barcode = "8901001000035",
            nameEn = "Toor Dal (Arhar)",
            nameHi = "अरहर / तुअर दाल",
            categoryName = ItemCategory.GRAINS.name,
            unitName = MeasureUnit.KILOGRAMS.name,
            sellingPrice = 148.0,
            buyingRate = 122.0,
            buyingFromSourceName = BuyingFromSource.VENDOR.name,
            buyingFromPartyName = "Ambikapur Grain Traders",
            purchaseWithGst = true,
            purchaseGstRatePercent = 5.0,
            stockQty = 180.0,
            lowStockThreshold = 25.0,
            fixedPrice = true
        ),
        InventoryItemEntity(
            itemId = "ITEM-004",
            barcode = "8901001000042",
            nameEn = "Kachi Ghani Mustard Oil",
            nameHi = "कच्ची घानी सरसों तेल",
            categoryName = ItemCategory.LIQUIDS.name,
            unitName = MeasureUnit.LTR.name,
            sellingPrice = 165.0,
            buyingRate = 140.0,
            buyingFromSourceName = BuyingFromSource.VENDOR.name,
            buyingFromPartyName = "Chhattisgarh Agro Mills",
            purchaseWithGst = true,
            purchaseGstRatePercent = 5.0,
            stockQty = 120.0,
            lowStockThreshold = 20.0,
            fixedPrice = true
        ),
        InventoryItemEntity(
            itemId = "ITEM-005",
            barcode = "8901001000059",
            nameEn = "Refined Soybean Oil",
            nameHi = "रिफाइंड सोयाबीन तेल",
            categoryName = ItemCategory.LIQUIDS.name,
            unitName = MeasureUnit.ML.name,
            sellingPrice = 0.14,
            buyingRate = 0.11,
            buyingFromSourceName = BuyingFromSource.VENDOR.name,
            buyingFromPartyName = "Chhattisgarh Agro Mills",
            purchaseWithGst = true,
            purchaseGstRatePercent = 5.0,
            stockQty = 50000.0,
            lowStockThreshold = 5000.0,
            fixedPrice = true
        ),
        InventoryItemEntity(
            itemId = "ITEM-006",
            barcode = "8901001000066",
            nameEn = "Tata Salt Iodized (1 kg)",
            nameHi = "टाटा आयोडीन नमक (1 किग्रा)",
            categoryName = ItemCategory.GROCERY.name,
            unitName = MeasureUnit.PKT.name,
            sellingPrice = 28.0,
            buyingRate = 23.0,
            buyingFromSourceName = BuyingFromSource.VENDOR.name,
            buyingFromPartyName = "Mahuli Kirana Wholesale",
            purchaseWithGst = false,
            purchaseGstRatePercent = 0.0,
            stockQty = 140.0,
            lowStockThreshold = 25.0,
            fixedPrice = true
        ),
        InventoryItemEntity(
            itemId = "ITEM-007",
            barcode = "8901001000073",
            nameEn = "Sugar (Chini)",
            nameHi = "चीनी / शक्कर",
            categoryName = ItemCategory.GROCERY.name,
            unitName = MeasureUnit.KILOGRAMS.name,
            sellingPrice = 44.0,
            buyingRate = 38.5,
            buyingFromSourceName = BuyingFromSource.VENDOR.name,
            buyingFromPartyName = "Mahuli Kirana Wholesale",
            purchaseWithGst = true,
            purchaseGstRatePercent = 5.0,
            stockQty = 300.0,
            lowStockThreshold = 40.0,
            fixedPrice = true
        ),
        InventoryItemEntity(
            itemId = "ITEM-008",
            barcode = "8901001000080",
            nameEn = "Fresh Farm Potato",
            nameHi = "ताज़ा खेत आलू",
            categoryName = ItemCategory.VEGETABLES.name,
            unitName = MeasureUnit.KILOGRAMS.name,
            sellingPrice = 30.0,
            buyingRate = 21.0,
            buyingFromSourceName = BuyingFromSource.FARMER.name,
            buyingFromPartyName = "Local Vegetable Growers",
            purchaseWithGst = false,
            purchaseGstRatePercent = 0.0,
            stockQty = 210.0,
            lowStockThreshold = 30.0,
            fixedPrice = true
        ),
        InventoryItemEntity(
            itemId = "ITEM-009",
            barcode = "8901001000097",
            nameEn = "Mahua & Desi Maize",
            nameHi = "देसी मक्का",
            categoryName = ItemCategory.GRAINS.name,
            unitName = MeasureUnit.QUINTAL.name,
            sellingPrice = 2450.0,
            buyingRate = 2150.0,
            buyingFromSourceName = BuyingFromSource.FARMER.name,
            buyingFromPartyName = "Surguja Farmers Co-op",
            purchaseWithGst = false,
            purchaseGstRatePercent = 0.0,
            stockQty = 18.0,
            lowStockThreshold = 5.0,
            fixedPrice = true
        ),
        InventoryItemEntity(
            itemId = "ITEM-010",
            barcode = "8901001000103",
            nameEn = "Electric Motor Winding Copper Wire",
            nameHi = "मोटर वाइंडिंग कॉपर वायर",
            categoryName = ItemCategory.ELECTRONIC_ELECTRICAL.name,
            unitName = MeasureUnit.KILOGRAMS.name,
            sellingPrice = 890.0,
            buyingRate = 760.0,
            buyingFromSourceName = BuyingFromSource.VENDOR.name,
            buyingFromPartyName = "Raipur Electrical Hub",
            purchaseWithGst = true,
            purchaseGstRatePercent = 18.0,
            stockQty = 14.0,
            lowStockThreshold = 5.0,
            fixedPrice = true
        ),
        InventoryItemEntity(
            itemId = "ITEM-011",
            barcode = "8901001000110",
            nameEn = "Bicycle Tube & Valve Kit",
            nameHi = "साइकिल ट्यूब और वाल्व किट",
            categoryName = ItemCategory.SPARE_PARTS.name,
            unitName = MeasureUnit.PCS.name,
            sellingPrice = 145.0,
            buyingRate = 105.0,
            buyingFromSourceName = BuyingFromSource.VENDOR.name,
            buyingFromPartyName = "Ambikapur Auto & Cycle Parts",
            purchaseWithGst = true,
            purchaseGstRatePercent = 18.0,
            stockQty = 35.0,
            lowStockThreshold = 8.0,
            fixedPrice = true
        ),
        InventoryItemEntity(
            itemId = "ITEM-012",
            barcode = "8901001000127",
            nameEn = "LED Bulb 12W & Holder Set",
            nameHi = "LED बल्ब 12W और होल्डर सेट",
            categoryName = ItemCategory.ELECTRONIC_ELECTRICAL.name,
            unitName = MeasureUnit.SET.name,
            sellingPrice = 135.0,
            buyingRate = 95.0,
            buyingFromSourceName = BuyingFromSource.VENDOR.name,
            buyingFromPartyName = "Raipur Electrical Hub",
            purchaseWithGst = true,
            purchaseGstRatePercent = 18.0,
            stockQty = 48.0,
            lowStockThreshold = 10.0,
            fixedPrice = true
        ),
        InventoryItemEntity(
            itemId = "ITEM-013",
            barcode = "8901001000134",
            nameEn = "Standard Service Inspection Charge",
            nameHi = "स्टैंडर्ड सर्विस निरीक्षण शुल्क",
            categoryName = ItemCategory.SERVICE_CHARGE.name,
            unitName = MeasureUnit.QTY.name,
            sellingPrice = 150.0,
            buyingRate = 0.0,
            buyingFromSourceName = BuyingFromSource.CUSTOMER.name,
            buyingFromPartyName = "In-House Service Desk",
            purchaseWithGst = false,
            purchaseGstRatePercent = 0.0,
            stockQty = 999.0,
            lowStockThreshold = 0.0,
            fixedPrice = false
        ),
        InventoryItemEntity(
            itemId = "ITEM-014",
            barcode = "8901001000141",
            nameEn = "Fresh Banana",
            nameHi = "ताज़ा केला",
            categoryName = ItemCategory.FRUITS.name,
            unitName = MeasureUnit.DOZEN.name,
            sellingPrice = 60.0,
            buyingRate = 42.0,
            buyingFromSourceName = BuyingFromSource.FARMER.name,
            buyingFromPartyName = "Local Fruit Growers",
            purchaseWithGst = false,
            purchaseGstRatePercent = 0.0,
            stockQty = 25.0,
            lowStockThreshold = 5.0,
            fixedPrice = true
        ),
        InventoryItemEntity(
            itemId = "ITEM-015",
            barcode = "8901001000158",
            nameEn = "PVC House Wiring Cable",
            nameHi = "PVC हाउस वायरिंग केबल",
            categoryName = ItemCategory.GENERAL_ITEMS.name,
            unitName = MeasureUnit.METRE.name,
            sellingPrice = 24.0,
            buyingRate = 18.0,
            buyingFromSourceName = BuyingFromSource.VENDOR.name,
            buyingFromPartyName = "Raipur Electrical Hub",
            purchaseWithGst = true,
            purchaseGstRatePercent = 18.0,
            stockQty = 400.0,
            lowStockThreshold = 50.0,
            fixedPrice = true
        )
    )
}
