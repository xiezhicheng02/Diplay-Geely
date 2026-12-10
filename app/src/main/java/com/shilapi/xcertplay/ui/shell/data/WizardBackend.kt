package com.shilapi.xcertplay.ui.shell.data

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.shilapi.xcertplay.core.AirPlayPersistence
import com.shilapi.xcertplay.connection.DiPlayPreferences
import com.shilapi.xcertplay.engine.orchestration.WirelessHotspotMode
import com.shilapi.xcertplay.ui.shell.model.NetworkChoice

/**
 * Real Bluetooth and connection facts behind the pairing wizard.
 *
 * The wizard lists the phones this head unit is already bonded to, remembers the one the driver
 * picks the same way the legacy setup guide did, and stores the chosen network mode, so the
 * CarPlay screen starts with the transport the driver picked.
 */
class WizardBackend(context: Context) {

    private val context = context.applicationContext

    data class BondedPhone(val name: String, val address: String)

    /** Phones bonded to this head unit, the last used phone first. */
    fun bondedPhones(): List<BondedPhone> {
        val adapter = runCatching {
            context.getSystemService(BluetoothManager::class.java)?.adapter
                ?: BluetoothAdapter.getDefaultAdapter()
        }.getOrNull() ?: return emptyList()
        val lastUsed = DiPlayPreferences.phoneName(context)
        return bondedDevicesOf(adapter)
            .mapNotNull(::bondInfoOf)
            .sortedByDescending { it.name == lastUsed }
            .take(MAX_PHONES)
    }

    @SuppressLint("MissingPermission") // BLUETOOTH_CONNECT is declared in the manifest and checked in bondedDevicesOf.
    private fun bondInfoOf(device: android.bluetooth.BluetoothDevice): BondedPhone? {
        val name = device.name?.takeIf { it.isNotBlank() } ?: return null
        return BondedPhone(name, device.address)
    }

    @SuppressLint("MissingPermission") // BLUETOOTH_CONNECT is declared in the manifest and checked here.
    private fun bondedDevicesOf(adapter: BluetoothAdapter): List<android.bluetooth.BluetoothDevice> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
        ) {
            return emptyList()
        }
        return runCatching { adapter.bondedDevices.orEmpty().toList() }.getOrDefault(emptyList())
    }

    /** True when this process may read the bonded device list. */
    fun hasBluetoothPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED

    /** True when the head unit Bluetooth radio is switched on. */
    fun bluetoothEnabled(): Boolean {
        val adapter = runCatching {
            context.getSystemService(BluetoothManager::class.java)?.adapter
                ?: BluetoothAdapter.getDefaultAdapter()
        }.getOrNull() ?: return false
        @SuppressLint("MissingPermission") // Read-only state; SecurityException is caught below.
        val enabled = runCatching { adapter.isEnabled }.getOrDefault(false)
        return enabled
    }

    /** Remembers the picked phone; the legacy activity reads the same record for auto-connect. */
    fun savePhone(phone: BondedPhone) {
        DiPlayPreferences.savePhone(context, phone.address, phone.name)
    }

    /** Resolves a wizard entry (a display name) back to the bonded phone and stores it. */
    fun savePhoneByName(name: String) {
        bondedPhones().firstOrNull { it.name == name }?.let(::savePhone)
    }

    /**
     * True when the saved phone can still be used for a direct reconnect.
     *
     * A missing Bluetooth permission cannot be answered here, so it returns true and lets the
     * normal connect path ask for it instead of sending the driver through the wizard again.
     */
    fun savedPhoneIsBonded(): Boolean {
        if (!hasBluetoothPermission()) return true
        val address = DiPlayPreferences.phoneAddress(context) ?: return false
        return bondedPhones().any { it.address == address }
    }

    /** Stores the network transport the CarPlay screen should use. */
    fun saveNetwork(choice: NetworkChoice) {
        AirPlayPersistence.saveWirelessHotspotMode(
            context,
            when (choice) {
                NetworkChoice.HOTSPOT -> WirelessHotspotMode.LOCAL_ONLY_HOTSPOT
                NetworkChoice.DIRECT -> WirelessHotspotMode.WIFI_P2P
            },
        )
    }

    private companion object {
        const val MAX_PHONES = 5
    }
}
