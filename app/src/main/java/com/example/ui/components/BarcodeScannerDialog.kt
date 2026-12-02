package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.AppLang
import com.example.data.model.InventoryItemEntity
import com.example.ui.theme.AyamMonoFontFamily
import com.example.util.S
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
fun BarcodeScannerDialog(
    lang: AppLang,
    inventory: List<InventoryItemEntity> = emptyList(),
    onDismiss: () -> Unit,
    onBarcodeScanned: (String) -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequested by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var manualBarcode by remember { mutableStateOf("") }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    val scanDispatched = remember { AtomicBoolean(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission && !permissionRequested) {
            permissionRequested = true
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .imePadding()
                .testTag("barcode_scanner_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = S.t(lang, "Barcode & QR Scanner", "बारकोड व QR स्कैनर"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (hasCameraPermission && cameraError == null) {
                            IconButton(
                                onClick = {
                                    torchEnabled = !torchEnabled
                                    runCatching { activeCamera?.cameraControl?.enableTorch(torchEnabled) }
                                },
                                modifier = Modifier.testTag("barcode_torch_toggle")
                            ) {
                                Icon(
                                    imageVector = if (torchEnabled) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                                    contentDescription = S.t(lang, "Toggle Flash", "फ़्लैशलाइट")
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("barcode_scanner_close")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = S.t(lang, "Close", "बंद करें"))
                        }
                    }
                }

                if (hasCameraPermission && cameraError == null) {
                    CameraBarcodePreviewBox(
                        onCameraBound = { camera ->
                            activeCamera = camera
                            runCatching { camera.cameraControl.enableTorch(torchEnabled) }
                        },
                        onCameraError = { err -> cameraError = err },
                        onBarcodeDetected = { raw ->
                            if (scanDispatched.compareAndSet(false, true)) {
                                onBarcodeScanned(raw.trim())
                                onDismiss()
                            }
                        }
                    )
                    Text(
                        text = S.t(
                            lang,
                            "Point camera at product barcode or QR code. USB/Bluetooth scanner input also works below.",
                            "कैमरे को प्रोडक्ट बारकोड या QR पर रखें। USB/ब्लूटूथ स्कैनर से नीचे भी स्कैन कर सकते हैं।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = cameraError ?: S.t(
                                    lang,
                                    "Camera permission required for live lens scanning",
                                    "लाइव कैमरे से स्कैन करने के लिए कैमरा अनुमति आवश्यक है"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!hasCameraPermission) {
                                OutlinedButton(
                                    onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(S.t(lang, "Allow Camera", "कैमरा अनुमति दें"))
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                Text(
                    text = S.t(
                        lang,
                        "USB / Handheld Scanner or Manual Barcode Entry",
                        "USB / हैंडहेल्ड स्कैनर या मैनुअल बारकोड प्रविष्टि"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = manualBarcode,
                        onValueChange = { manualBarcode = it },
                        label = { Text(S.t(lang, "Barcode / Item ID", "बारकोड / आइटम ID")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                val clean = manualBarcode.trim()
                                if (clean.isNotEmpty() && scanDispatched.compareAndSet(false, true)) {
                                    onBarcodeScanned(clean)
                                    onDismiss()
                                }
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("barcode_manual_input")
                    )
                    Button(
                        enabled = manualBarcode.isNotBlank(),
                        onClick = {
                            val clean = manualBarcode.trim()
                            if (clean.isNotEmpty() && scanDispatched.compareAndSet(false, true)) {
                                onBarcodeScanned(clean)
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("barcode_manual_apply_btn")
                    ) {
                        Text(S.t(lang, "Find", "खोजें"))
                    }
                }

                val quickBarcodes = remember(inventory) {
                    inventory.filter { it.barcode.isNotBlank() }.take(6)
                }
                if (quickBarcodes.isNotEmpty()) {
                    Text(
                        text = S.t(lang, "Quick Catalog Barcodes", "त्वरित कैटलॉग बारकोड"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickBarcodes.forEach { item ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    if (scanDispatched.compareAndSet(false, true)) {
                                        onBarcodeScanned(item.barcode)
                                        onDismiss()
                                    }
                                },
                                label = {
                                    val title = if (lang == AppLang.HI && item.nameHi.isNotBlank()) item.nameHi else item.nameEn
                                    Text(
                                        text = "${title.take(14)} • ${item.barcode.takeLast(6)}",
                                        fontFamily = AyamMonoFontFamily
                                    )
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(S.t(lang, "Cancel", "रद्द करें"))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraBarcodePreviewBox(
    onCameraBound: (Camera) -> Unit,
    onCameraError: (String) -> Unit,
    onBarcodeDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .build()
        BarcodeScanning.getClient(options)
    }
    var cameraProviderRef by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { cameraProviderRef?.unbindAll() }
            runCatching { barcodeScanner.close() }
            analysisExecutor.shutdown()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(14.dp))
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                }
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener(
                    {
                        try {
                            val provider = cameraProviderFuture.get()
                            cameraProviderRef = provider

                            val preview = Preview.Builder().build().also { p ->
                                p.surfaceProvider = previewView.surfaceProvider
                            }

                            val imageAnalysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also { analysis ->
                                    analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                                        val mediaImage = imageProxy.image
                                        if (mediaImage != null) {
                                            val inputImage = InputImage.fromMediaImage(
                                                mediaImage,
                                                imageProxy.imageInfo.rotationDegrees
                                            )
                                            barcodeScanner.process(inputImage)
                                                .addOnSuccessListener { barcodes ->
                                                    val value = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                                                    if (!value.isNullOrBlank()) {
                                                        onBarcodeDetected(value)
                                                    }
                                                }
                                                .addOnFailureListener { e ->
                                                    Log.w("BarcodeScanner", "Scan frame failed", e)
                                                }
                                                .addOnCompleteListener {
                                                    imageProxy.close()
                                                }
                                        } else {
                                            imageProxy.close()
                                        }
                                    }
                                }

                            val selector = if (provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                                CameraSelector.DEFAULT_BACK_CAMERA
                            } else {
                                CameraSelector.DEFAULT_FRONT_CAMERA
                            }

                            provider.unbindAll()
                            val camera = provider.bindToLifecycle(
                                lifecycleOwner,
                                selector,
                                preview,
                                imageAnalysis
                            )
                            onCameraBound(camera)
                        } catch (e: Exception) {
                            Log.e("BarcodeScanner", "Camera bind failed", e)
                            onCameraError(e.localizedMessage ?: "Camera unavailable")
                        }
                    },
                    ContextCompat.getMainExecutor(ctx)
                )
                previewView
            }
        )

        // Crisp Viewfinder Frame Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val frameW = size.width * 0.72f
            val frameH = size.height * 0.52f
            val left = (size.width - frameW) / 2f
            val top = (size.height - frameH) / 2f
            drawRoundRect(
                color = Color(0xFF22C55E),
                topLeft = Offset(left, top),
                size = Size(frameW, frameH),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(width = 2.5.dp.toPx())
            )
            drawLine(
                color = Color(0xCCEF4444),
                start = Offset(left + 12f, top + frameH / 2f),
                end = Offset(left + frameW - 12f, top + frameH / 2f),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}
