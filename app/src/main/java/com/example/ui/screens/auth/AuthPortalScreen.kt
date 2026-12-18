package com.example.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.PreferencesManager
import com.example.data.model.AppLang
import com.example.data.model.LoginPortal
import com.example.data.model.OtpSessionState
import com.example.data.model.UserRole
import com.example.ui.components.AyamTopAppBar
import com.example.ui.components.StoreHeroBannerCard
import com.example.ui.theme.AyamMonoFontFamily
import com.example.util.S

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthPortalScreen(
    lang: AppLang,
    gstNumber: String,
    storeSyncCode: String = PreferencesManager.DEFAULT_STORE_CODE,
    loginOtpSession: OtpSessionState,
    regOtpSession: OtpSessionState,
    snackbarHostState: SnackbarHostState,
    cloudSyncError: String? = null,
    onDisconnectCloud: (() -> Unit)? = null,
    onToggleLang: () -> Unit,
    onRequestLoginOtp: (String, LoginPortal) -> Unit,
    onVerifyLoginOtp: (String) -> Unit,
    onResetLoginOtp: () -> Unit,
    onRequestRegOtp: (String) -> Unit,
    onCompleteRegistration: (String, String, String, UserRole, String, String) -> Unit
) {
    var selectedPortal by remember { mutableStateOf(LoginPortal.MASTER_ADMIN) }
    var isRegistrationMode by remember { mutableStateOf(false) }

    // Login state
    var loginIdentifier by remember { mutableStateOf("") }
    var loginOtpInput by remember { mutableStateOf("") }

    // Registration state
    var regName by remember { mutableStateOf("") }
    var regMobile by remember { mutableStateOf("") }
    var regAddress by remember { mutableStateOf("") }
    var regRole by remember { mutableStateOf(UserRole.CUSTOMER) }
    var regStoreCode by remember(storeSyncCode) { mutableStateOf(storeSyncCode) }
    var regOtpInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            AyamTopAppBar(
                title = S.t(lang, "Ayam Super Shop ERP", "अयम सुपर शॉप ERP"),
                subtitle = S.businessAddress(lang),
                lang = lang,
                onToggleLang = onToggleLang
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                StoreHeroBannerCard(lang = lang, gstNumber = gstNumber)

                if (onDisconnectCloud != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.CloudDone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = S.t(lang, "Cloud Firestore Connected", "क्लाउड फ़ायरस्टोर कनेक्टेड"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            TextButton(
                                onClick = onDisconnectCloud,
                                modifier = Modifier.testTag("disconnect_cloud_button")
                            ) {
                                Text(S.t(lang, "Switch Cloud", "क्लाउड बदलें"))
                            }
                        }
                    }
                }

                cloudSyncError?.let { err ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ui_error")
                    ) {
                        Text(
                            text = err,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Toggle between Portal Sign-In & Create New Profile
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isRegistrationMode) {
                        Button(
                            onClick = { isRegistrationMode = false },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_portal_signin")
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "Portal Sign In", "पोर्टल लॉगिन"))
                        }
                        OutlinedButton(
                            onClick = {
                                isRegistrationMode = true
                                onResetLoginOtp()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_create_profile")
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "Create New Profile", "नया प्रोफ़ाइल बनाएँ"))
                        }
                    } else {
                        OutlinedButton(
                            onClick = { isRegistrationMode = false },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_portal_signin")
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "Portal Sign In", "पोर्टल लॉगिन"))
                        }
                        Button(
                            onClick = { isRegistrationMode = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_create_profile")
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "Create New Profile", "नया प्रोफ़ाइल बनाएँ"))
                        }
                    }
                }

                if (!isRegistrationMode) {
                    // 3 Separate Login Portals Selector
                    Text(
                        text = S.t(lang, "Select Your Login Portal", "अपना लॉगिन पोर्टल चुनें"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PortalOptionCard(
                            selected = selectedPortal == LoginPortal.MASTER_ADMIN,
                            title = S.t(lang, "1. Master Admin Portal", "1. मास्टर एडमिन पोर्टल"),
                            subtitle = S.t(
                                lang,
                                "Exclusive store owner control • Mobile + 4-digit OTP",
                                "संपूर्ण व्यापार नियंत्रण • मोबाइल + 4-अंकीय OTP"
                            ),
                            icon = Icons.Default.AdminPanelSettings,
                            tag = "portal_admin_btn",
                            onClick = {
                                selectedPortal = LoginPortal.MASTER_ADMIN
                                loginOtpInput = ""
                                onResetLoginOtp()
                            }
                        )
                        PortalOptionCard(
                            selected = selectedPortal == LoginPortal.STAFF_TECH_MECH,
                            title = S.t(lang, "2. Staff, Tech, Mechanic & Driver Portal", "2. स्टाफ, टेक्नीशियन, मैकेनिक और ड्राइवर पोर्टल"),
                            subtitle = S.t(
                                lang,
                                "POS Billing, Deliveries, Driving & Repair Jobs • User ID or Mobile + OTP",
                                "POS बिलिंग, डिलीवरी, ड्राइविंग व मरम्मत कार्य • ID या मोबाइल + OTP"
                            ),
                            icon = Icons.Default.Build,
                            tag = "portal_staff_btn",
                            onClick = {
                                selectedPortal = LoginPortal.STAFF_TECH_MECH
                                loginOtpInput = ""
                                onResetLoginOtp()
                            }
                        )
                        PortalOptionCard(
                            selected = selectedPortal == LoginPortal.CUSTOMER_FARMER,
                            title = S.t(lang, "3. Customer, Farmer & Vendor Portal", "3. ग्राहक, किसान और विक्रेता पोर्टल"),
                            subtitle = S.t(
                                lang,
                                "Grocery Delivery, Produce/Supply Bills & My History • ID or Mobile + OTP",
                                "राशन डिलीवरी, उपज/सप्लाई बिल व माय हिस्ट्री • ID या मोबाइल + OTP"
                            ),
                            icon = Icons.Default.Storefront,
                            tag = "portal_customer_btn",
                            onClick = {
                                selectedPortal = LoginPortal.CUSTOMER_FARMER
                                loginOtpInput = ""
                                onResetLoginOtp()
                            }
                        )
                    }

                    // OTP Login Card
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val portalTitle = when (selectedPortal) {
                                LoginPortal.MASTER_ADMIN -> S.t(lang, "Master Admin Verification", "मास्टर एडमिन सत्यापन")
                                LoginPortal.STAFF_TECH_MECH -> S.t(lang, "Staff / Tech / Mechanic / Driver Login", "स्टाफ / टेक्नीशियन / मैकेनिक / ड्राइवर लॉगिन")
                                LoginPortal.CUSTOMER_FARMER -> S.t(lang, "Customer / Farmer / Vendor Login", "ग्राहक / किसान / विक्रेता लॉगिन")
                            }
                            Text(
                                text = portalTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            val fieldLabel = when (selectedPortal) {
                                LoginPortal.STAFF_TECH_MECH -> S.t(
                                    lang,
                                    "Unique ID (e.g. STF-001 / DRV-001) or 10-digit Mobile",
                                    "यूनिक ID (जैसे STF-001 / DRV-001) या 10-अंकीय मोबाइल"
                                )
                                LoginPortal.CUSTOMER_FARMER -> S.t(
                                    lang,
                                    "Unique ID (CUST/FARM/VND) or 10-digit Mobile",
                                    "यूनिक ID (CUST/FARM/VND) या 10-अंकीय मोबाइल"
                                )
                                LoginPortal.MASTER_ADMIN -> S.t(
                                    lang,
                                    "Registered 10-digit Mobile Number",
                                    "पंजीकृत 10-अंकीय मोबाइल नंबर"
                                )
                            }

                            OutlinedTextField(
                                value = loginIdentifier,
                                onValueChange = { loginIdentifier = it },
                                label = { Text(fieldLabel) },
                                leadingIcon = {
                                    Icon(
                                        if (selectedPortal == LoginPortal.MASTER_ADMIN) Icons.Default.PhoneAndroid else Icons.Default.Badge,
                                        contentDescription = null
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = if (selectedPortal == LoginPortal.MASTER_ADMIN) KeyboardType.Phone else KeyboardType.Text
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_identifier_input")
                            )

                            if (selectedPortal == LoginPortal.MASTER_ADMIN) {
                                Text(
                                    text = S.t(
                                        lang,
                                        "Registered Store Owner Contact: ${S.BUSINESS_MOBILE}",
                                        "पंजीकृत स्टोर संचालक मोबाइल: ${S.BUSINESS_MOBILE}"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = { onRequestLoginOtp(loginIdentifier, selectedPortal) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("send_login_otp_btn")
                            ) {
                                Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (loginOtpSession.isOtpSent)
                                        S.t(lang, "Resend 4-Digit OTP", "4-अंकीय OTP पुनः भेजें")
                                    else
                                        S.t(lang, "Send 4-Digit OTP", "4-अंकीय OTP भेजें")
                                )
                            }

                            AnimatedVisibility(visible = loginOtpSession.isOtpSent) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = loginOtpSession.dispatchNotice,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = AyamMonoFontFamily,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }

                                    OutlinedTextField(
                                        value = loginOtpInput,
                                        onValueChange = { if (it.length <= 4) loginOtpInput = it.filter { ch -> ch.isDigit() } },
                                        label = { Text(S.t(lang, "Enter 4-Digit OTP", "4-अंकीय OTP दर्ज करें")) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("login_otp_input")
                                    )

                                    Button(
                                        onClick = { onVerifyLoginOtp(loginOtpInput) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("verify_login_otp_btn")
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(S.t(lang, "Verify OTP & Sign In", "OTP सत्यापित करें और लॉगिन करें"))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Create New Profile Registration Flow
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = S.t(lang, "Create New Profile", "नया प्रोफ़ाइल पंजीकरण"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = S.t(
                                    lang,
                                    "Automatic Unique ID (CUST-001, FARM-001, TECH-001, MECH-001, DRV-001, VND-001) will be generated upon OTP verification. Staff (STF) accounts are added only by Master Admin.",
                                    "OTP सत्यापन के बाद स्वचालित यूनिक ID (CUST-001, FARM-001, TECH-001, MECH-001, DRV-001, VND-001) जनरेट होगी। स्टाफ (STF) खाता केवल मास्टर एडमिन द्वारा ही जोड़ा जाता है।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = S.t(lang, "Select Role", "भूमिका चुनें"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    UserRole.CUSTOMER,
                                    UserRole.FARMER,
                                    UserRole.TECHNICIAN,
                                    UserRole.MECHANIC,
                                    UserRole.DRIVER,
                                    UserRole.VENDOR
                                ).forEach { role ->
                                    FilterChip(
                                        selected = regRole == role,
                                        onClick = { regRole = role },
                                        label = { Text("${S.role(lang, role)} (${role.idPrefix})") },
                                        modifier = Modifier.testTag("reg_role_${role.name.lowercase()}")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = regName,
                                onValueChange = { regName = it },
                                label = { Text(S.t(lang, "Full Name", "पूरा नाम")) },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reg_name_input")
                            )

                            OutlinedTextField(
                                value = regMobile,
                                onValueChange = { if (it.length <= 10) regMobile = it.filter { c -> c.isDigit() } },
                                label = { Text(S.t(lang, "10-Digit Mobile Number", "10-अंकीय मोबाइल नंबर")) },
                                leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reg_mobile_input")
                            )

                            OutlinedTextField(
                                value = regAddress,
                                onValueChange = { regAddress = it },
                                label = { Text(S.t(lang, "Full Address (Village / Ward / Street)", "पूरा पता (गाँव / वार्ड / मोहल्ला)")) },
                                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                                minLines = 2,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reg_address_input")
                            )

                            OutlinedTextField(
                                value = regStoreCode,
                                onValueChange = { regStoreCode = it.uppercase().filter { ch -> ch.isLetterOrDigit() || ch == '_' || ch == '-' } },
                                label = { Text(S.t(lang, "Shop Sync Code (Admin Device Link)", "शॉप सिंक कोड (एडमिन डिवाइस लिंक)")) },
                                leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null) },
                                supportingText = {
                                    Text(
                                        S.t(
                                            lang,
                                            "Enter Master Admin's Shop Sync Code shown in Admin > Ledgers > Cust/Farm (default ${PreferencesManager.DEFAULT_STORE_CODE}).",
                                            "मास्टर एडमिन > खाता/टीम > ग्राहक/किसान में दिखने वाला शॉप सिंक कोड डालें (डिफ़ॉल्ट ${PreferencesManager.DEFAULT_STORE_CODE})।"
                                        )
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reg_store_sync_code_input")
                            )

                            HorizontalDivider()

                            Button(
                                onClick = { onRequestRegOtp(regMobile) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("send_reg_otp_btn")
                            ) {
                                Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(S.t(lang, "Send Mobile Verification OTP", "मोबाइल सत्यापन OTP भेजें"))
                            }

                            AnimatedVisibility(visible = regOtpSession.isOtpSent) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = regOtpSession.dispatchNotice,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = AyamMonoFontFamily,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }

                                    OutlinedTextField(
                                        value = regOtpInput,
                                        onValueChange = { if (it.length <= 4) regOtpInput = it.filter { c -> c.isDigit() } },
                                        label = { Text(S.t(lang, "Enter 4-Digit Registration OTP", "4-अंकीय पंजीकरण OTP दर्ज करें")) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("reg_otp_input")
                                    )

                                    Button(
                                        onClick = {
                                            onCompleteRegistration(
                                                regName,
                                                regMobile,
                                                regAddress,
                                                regRole,
                                                regOtpInput,
                                                regStoreCode
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("complete_reg_btn")
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(S.t(lang, "Verify OTP & Create Profile", "OTP सत्यापित करें और प्रोफ़ाइल बनाएँ"))
                                    }
                                }
                            }

                            TextButton(
                                onClick = { isRegistrationMode = false },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(S.t(lang, "Already registered? Back to Portal Sign In", "पहले से पंजीकृत हैं? लॉगिन पर वापस जाएँ"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PortalOptionCard(
    selected: Boolean,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = if (selected) null else CardDefaults.outlinedCardBorder(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
