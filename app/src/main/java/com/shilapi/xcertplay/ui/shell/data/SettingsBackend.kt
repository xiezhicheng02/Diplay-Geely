package com.shilapi.xcertplay.ui.shell.data

import android.content.Context
import com.shilapi.xcertplay.core.AirPlayPersistence
import com.shilapi.xcertplay.core.AppLocale
import com.shilapi.xcertplay.connection.DefaultConnectionMode
import com.shilapi.xcertplay.connection.DiPlayPreferences
import com.shilapi.xcertplay.network.WifiP2pChannels
import com.shilapi.xcertplay.orchestration.ManualHotspotBand
import com.shilapi.xcertplay.ui.shell.model.SettingRow

/**
 * Real persistence behind the Compose settings, for the rows that already have a backend.
 *
 * Phase C migrates the settings one group at a time. Every row handled here reads and writes the
 * same [AirPlayPersistence] keys the legacy settings screen uses, so the two interfaces never
 * disagree about the driver's choices. Rows without a backend keep their mock value until their
 * feature is migrated.
 */
class SettingsBackend(context: Context) {

    private val context = context.applicationContext

    /** Overlays the persisted value onto [row] when this row already has a real backend. */
    /** Current value of the display switch that shows the vehicle card on Home. */
    fun showVehicleCard(): Boolean = AirPlayPersistence.loadShowVehicleCard(context)

    fun overlay(row: SettingRow): SettingRow = when (row.id) {
        ID_WIFI -> row.copy(checked = AirPlayPersistence.loadWirelessEnabled(context))
        ID_SSID -> row.copy(value = AirPlayPersistence.loadManualHotspotSsid(context).ifBlank { row.value })
        ID_HOTSPOT_PASSWORD -> row.copy(value = mask(AirPlayPersistence.loadManualHotspotPassphrase(context)).ifBlank { row.value })
        ID_BAND -> row.copy(segmentValue = bandKey(AirPlayPersistence.loadManualHotspotBand(context)))
        ID_P2P_CHANNEL -> row.copy(segmentValue = p2pChannelKey())
        ID_HUD -> row.copy(checked = AirPlayPersistence.loadGeelyHudEnabled(context))
        ID_DASH_NAV -> row.copy(checked = AirPlayPersistence.loadClusterMapEnabled(context))
        ID_DEFAULT_LINK -> row.copy(segmentValue = (if (defaultMode() == DefaultConnectionMode.USB) "usb" else "wireless"))
        ID_AUTO_RECONNECT -> row.copy(checked = DiPlayPreferences.autoConnect(context))
        ID_AUTO_CARPLAY -> row.copy(checked = DiPlayPreferences.connectOnPhoneBluetooth(context))
        ID_SHOW_CAR -> row.copy(checked = AirPlayPersistence.loadShowVehicleCard(context))
        ID_LANG -> row.copy(segmentValue = languageKey())
        else -> row
    }

    /** Writes a switch change; returns false when the row has no backend yet. */
    fun setChecked(rowId: String, checked: Boolean): Boolean = when (rowId) {
        ID_WIFI -> {
            AirPlayPersistence.saveWirelessEnabled(context, checked)
            true
        }
        ID_HUD -> {
            AirPlayPersistence.saveGeelyHudEnabled(context, checked)
            true
        }
        ID_DASH_NAV -> {
            AirPlayPersistence.saveClusterMapEnabled(context, checked)
            true
        }
        ID_SHOW_CAR -> {
            AirPlayPersistence.saveShowVehicleCard(context, checked)
            true
        }
        ID_AUTO_RECONNECT -> {
            DiPlayPreferences.saveAutoConnect(context, checked)
            true
        }
        ID_AUTO_CARPLAY -> {
            DiPlayPreferences.saveConnectOnPhoneBluetooth(context, checked)
            true
        }
        else -> false
    }

    /** Writes a segmented choice; returns false when the row has no backend yet. */
    fun setSegment(rowId: String, value: String): Boolean = when (rowId) {
        ID_BAND -> {
            AirPlayPersistence.saveManualHotspotBand(
                context,
                if (value == BAND_2_4) ManualHotspotBand.GHZ_2_4 else ManualHotspotBand.GHZ_5,
            )
            true
        }
        ID_P2P_CHANNEL -> {
            val channel = value.toIntOrNull()
            if (channel == null || !WifiP2pChannels.isValid(channel)) {
                false
            } else {
                AirPlayPersistence.saveWifiP2pPreferredChannel(context, channel)
                true
            }
        }
        ID_DEFAULT_LINK -> {
            DiPlayPreferences.saveDefaultConnectionMode(
                context,
                if (value == "usb") DefaultConnectionMode.USB else DefaultConnectionMode.WIRELESS,
            )
            true
        }
        ID_LANG -> {
            val language = if (value == "en") AppLocale.ENGLISH else AppLocale.SIMPLIFIED_CHINESE
            AppLocale.save(context, language)
            true
        }
        else -> false
    }

    /** The Wi-Fi hotspot switch as the legacy settings store it. */
    fun wifiEnabled(): Boolean = AirPlayPersistence.loadWirelessEnabled(context)

    /** The hotspot name the driver will see; blank until the connection setup has saved one. */
    fun hotspotSsid(): String = AirPlayPersistence.loadManualHotspotSsid(context)

    /** "2.4GHz" or "5GHz", matching the prototype's stat label. */
    fun hotspotBandLabel(): String = when (AirPlayPersistence.loadManualHotspotBand(context)) {
        ManualHotspotBand.GHZ_2_4 -> "2.4GHz"
        ManualHotspotBand.GHZ_5 -> "5GHz"
        ManualHotspotBand.AUTO -> "5GHz"
    }

    private fun bandKey(band: ManualHotspotBand): String =
        if (band == ManualHotspotBand.GHZ_2_4) BAND_2_4 else BAND_5

    private fun defaultMode(): DefaultConnectionMode = DiPlayPreferences.defaultConnectionMode(context)

    /** "zh" or "en": the prototype's language segment; every other language maps to Chinese copy. */
    private fun languageKey(): String {
        val preference = AppLocale.preference(context)
        if (preference != AppLocale.SYSTEM) {
            return if (preference == AppLocale.ENGLISH) "en" else "zh"
        }
        // Following the system: report the language the resources are actually in.
        val systemLanguage = context.resources.configuration.locales[0].language
        return if (systemLanguage == "en") "en" else "zh"
    }

    private fun p2pChannelKey(): String {
        val channel = AirPlayPersistence.loadWifiP2pPreferredChannel(context)
        return if (channel == 1 || channel == 6 || channel == 11) channel.toString() else DEFAULT_P2P_CHANNEL
    }

    private fun mask(secret: String): String = if (secret.isBlank()) "" else MASK

    companion object {
        const val ID_WIFI = "wifi"
        const val ID_SSID = "ssid"
        const val ID_HOTSPOT_PASSWORD = "hotspotPwd"
        const val ID_BAND = "band"
        const val ID_P2P_CHANNEL = "p2pChannel"
        const val ID_HUD = "hud"
        const val ID_DASH_NAV = "dashNav"
        const val ID_DEFAULT_LINK = "defaultLink"
        const val ID_AUTO_RECONNECT = "autoReconnect"
        const val ID_AUTO_CARPLAY = "autoCarplay"
        const val ID_LANG = "lang"
        const val ID_SHOW_CAR = "showCar"

        const val BAND_2_4 = "2.4"
        const val BAND_5 = "5"
        const val DEFAULT_P2P_CHANNEL = "6"
        const val MASK = "••••••••"
    }
}
