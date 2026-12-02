package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.model.HardwareDeviceEntity
import com.example.data.model.HardwareInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DiscoveredSystemDevice(
    val name: String,
    val addressOrPort: String,
    val iface: HardwareInterface,
    val serialNumber: String
)

/**
 * Queries real Android BluetoothManager (paired devices) and UsbManager (attached OTG/USB devices)
 * for Thermal Printers, Barcode Scanners, and Digital Weighing Scales.
 */
object HardwareBridge {
    private val _liveScaleGrams = MutableStateFlow(0)
    val liveScaleGrams: StateFlow<Int> = _liveScaleGrams.asStateFlow()

    private val _scaleConnected = MutableStateFlow(false)
    val scaleConnected: StateFlow<Boolean> = _scaleConnected.asStateFlow()

    fun updateScaleSensorReading(grams: Int) {
        if (_scaleConnected.value) {
            _liveScaleGrams.value = grams.coerceAtLeast(0)
        }
    }

    fun setScaleConnection(connected: Boolean) {
        _scaleConnected.value = connected
        if (!connected) _liveScaleGrams.value = 0
    }

    @SuppressLint("MissingPermission")
    fun scanSystemDevices(context: Context): List<DiscoveredSystemDevice> {
        val discovered = mutableListOf<DiscoveredSystemDevice>()

        // 1. Scan USB Host attached devices (Printers, Scanners, Serial-to-USB Scales)
        val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
        usbManager?.deviceList?.values?.forEach { usb ->
            discovered += DiscoveredSystemDevice(
                name = usb.productName ?: usb.deviceName,
                addressOrPort = usb.deviceName,
                iface = HardwareInterface.USB_PORT,
                serialNumber = runCatching { usb.serialNumber ?: "USB-${usb.vendorId}-${usb.productId}" }
                    .getOrDefault("USB-${usb.vendorId}-${usb.productId}")
            )
        }

        // 2. Scan Paired Bluetooth devices if permission is granted
        val hasBtPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        if (hasBtPerm) {
            val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            btManager?.adapter?.bondedDevices?.forEach { bt ->
                discovered += DiscoveredSystemDevice(
                    name = bt.name ?: "Bluetooth Device",
                    addressOrPort = bt.address ?: "BT-MAC",
                    iface = HardwareInterface.BLUETOOTH,
                    serialNumber = "BT-${bt.address?.replace(":", "")?.takeLast(8) ?: "0000"}"
                )
            }
        }
        return discovered
    }

    fun hasBluetoothPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isDevicePhysicalPresent(context: Context, device: HardwareDeviceEntity): Boolean {
        val systemDevices = scanSystemDevices(context)
        return systemDevices.any {
            it.addressOrPort.equals(device.portOrMacAddress, ignoreCase = true) ||
                it.serialNumber.equals(device.machineSerialNumber, ignoreCase = true)
        }
    }
}
