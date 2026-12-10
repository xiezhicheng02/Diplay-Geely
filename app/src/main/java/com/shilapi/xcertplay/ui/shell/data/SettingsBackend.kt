package com.shilapi.xcertplay.ui.shell.data

import android.annotation.SuppressLint
import android.content.Context
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.core.AirPlayPersistence
import com.shilapi.xcertplay.core.AppLocale
import com.shilapi.xcertplay.connection.DefaultConnectionMode
import com.shilapi.xcertplay.connection.DiPlayPreferences
import com.shilapi.xcertplay.engine.network.WifiP2pChannels
import com.shilapi.xcertplay.engine.orchestration.ManualHotspotBand
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.media.AudioManager
import android.os.Build
import android.os.StatFs
import androidx.core.content.edit
import com.shilapi.xcertplay.cluster.music.ClusterMusicSettings
import com.shilapi.xcertplay.session.video.CarPlayPicture
import com.shilapi.xcertplay.core.AppAppearance
import com.shilapi.xcertplay.ui.shell.model.SettingRow
import java.util.Locale
import kotlin.math.roundToInt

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

    /** Name of the iPhone saved by the pairing wizard, or null before the first pairing. */
    fun savedPhoneName(): String? =
        if (DiPlayPreferences.phoneAddress(context) == null) null else DiPlayPreferences.phoneName(context)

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
        ID_NIGHT_BRIGHT -> row.copy(progress = AirPlayPersistence.loadNightBrightness(context) / 100f)
        ID_DAY_BRIGHT -> row.copy(progress = AirPlayPersistence.loadDayBrightness(context) / 100f)
        ID_CONTRAST -> row.copy(progress = CarPlayPicture.value(picturePrefs(), CarPlayPicture.CONTRAST) / 200f)
        ID_TEMP -> row.copy(segmentValue = warmthKey())
        ID_ORIENTATION -> row.copy(segmentValue = AirPlayPersistence.loadUiOrientation(context))
        ID_SLEEP -> row.copy(segmentValue = sleepKey(AirPlayPersistence.loadScreenSleepMinutes(context)))
        ID_H24 -> row.copy(checked = AirPlayPersistence.loadClock24h(context))
        ID_DASH_MUSIC -> row.copy(checked = ClusterMusicSettings.enabled(context))
        ID_DEVICE_NAME -> row.copy(value = deviceName())
        ID_STORAGE -> row.copy(value = storageText())
        ID_THEME -> row.copy(segmentValue = appearanceKey())
        ID_AUTO_CONNECT -> row.copy(checked = DiPlayPreferences.autoConnect(context))
        ID_BACK_HOME -> row.copy(checked = AirPlayPersistence.loadBackHome(context))
        ID_VOLUME -> row.copy(progress = AirPlayPersistence.loadMediaVolumePercent(context) / 100f)
        ID_UI_SOUND -> row.copy(checked = AirPlayPersistence.loadUiSound(context))
        ID_BOOT_SOUND -> row.copy(checked = AirPlayPersistence.loadBootSound(context))
        ID_KEY_SOUND -> row.copy(checked = AirPlayPersistence.loadKeySound(context))
        ID_P2P -> row.copy(checked = AirPlayPersistence.loadWifiDirectEnabled(context))
        ID_BT -> row.copy(valueRes = if (bluetoothEnabled()) R.string.v2_value_on else R.string.v2_value_off)
        ID_BT_NAME -> row.copy(value = bluetoothName())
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
        ID_H24 -> {
            AirPlayPersistence.saveClock24h(context, checked)
            true
        }
        ID_DASH_MUSIC -> {
            ClusterMusicSettings.saveEnabled(context, checked)
            true
        }
        ID_AUTO_CONNECT -> {
            DiPlayPreferences.saveAutoConnect(context, checked)
            true
        }
        ID_BACK_HOME -> {
            AirPlayPersistence.saveBackHome(context, checked)
            true
        }
        ID_UI_SOUND -> {
            AirPlayPersistence.saveUiSound(context, checked)
            true
        }
        ID_BOOT_SOUND -> {
            AirPlayPersistence.saveBootSound(context, checked)
            true
        }
        ID_KEY_SOUND -> {
            AirPlayPersistence.saveKeySound(context, checked)
            true
        }
        ID_P2P -> {
            AirPlayPersistence.saveWifiDirectEnabled(context, checked)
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
        ID_TEMP -> {
            val warmth = when (value) {
                "warm" -> 40
                "cool" -> -40
                else -> 0
            }
            picturePrefs().edit { putInt(CarPlayPicture.WARMTH, warmth) }
            true
        }
        ID_ORIENTATION -> {
            AirPlayPersistence.saveUiOrientation(context, value)
            true
        }
        ID_SLEEP -> {
            AirPlayPersistence.saveScreenSleepMinutes(context, value.toIntOrNull() ?: 0)
            true
        }
        ID_THEME -> {
            AirPlayPersistence.saveAppAppearance(
                context,
                when (value) {
                    "light" -> AppAppearance.LIGHT
                    "dark" -> AppAppearance.DARK
                    else -> AppAppearance.AUTO
                },
            )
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

    /** Writes a slider change into CarPlayPicture and the display preferences. */
    fun setProgress(rowId: String, progress: Float): Boolean {
        val fraction = progress.coerceIn(0f, 1f)
        return when (rowId) {
            ID_NIGHT_BRIGHT -> {
                AirPlayPersistence.saveNightBrightness(context, (fraction * 100).roundToInt())
                true
            }
            ID_DAY_BRIGHT -> {
                AirPlayPersistence.saveDayBrightness(context, (fraction * 100).roundToInt())
                true
            }
            ID_CONTRAST -> {
                picturePrefs().edit {
                    putInt(CarPlayPicture.CONTRAST, (fraction * 200).roundToInt())
                }
                true
            }
            ID_VOLUME -> {
                val percent = (fraction * 100).roundToInt()
                AirPlayPersistence.saveMediaVolumePercent(context, percent)
                applyMediaVolume(percent)
                true
            }
            else -> false
        }
    }

    /** Applies the stored media volume to the music stream. */
    fun applyStoredMediaVolume() {
        applyMediaVolume(AirPlayPersistence.loadMediaVolumePercent(context))
    }

    /** Writes a literal value (currently the device name). */
    fun setValue(rowId: String, value: String): Boolean = when (rowId) {
        ID_DEVICE_NAME -> {
            AirPlayPersistence.saveDeviceName(context, value)
            true
        }
        ID_SSID -> {
            AirPlayPersistence.saveManualHotspotSsid(context, value.trim().take(32))
            true
        }
        ID_HOTSPOT_PASSWORD -> {
            AirPlayPersistence.saveManualHotspotPassphrase(context, value.trim().take(63))
            true
        }
        else -> false
    }

    fun clock24h(): Boolean = AirPlayPersistence.loadClock24h(context)

    fun deviceName(): String =
        AirPlayPersistence.loadDeviceName(context).ifBlank { Build.MODEL ?: "Diplay" }

    fun storageText(): String = try {
        val stat = StatFs(context.filesDir.path)
        val blockSize = stat.blockSizeLong
        val used = (stat.blockCountLong - stat.availableBlocksLong) * blockSize
        val total = stat.blockCountLong * blockSize
        val gb = 1024.0 * 1024.0 * 1024.0
        String.format(Locale.US, "%.1f GB / %d GB", used / gb, (total / gb).toInt())
    } catch (_: Exception) {
        "--"
    }

    /** Factory reset clears every local preference this app owns. */
    fun resetAll() {
        AirPlayPersistence.resetAllLocalPreferences(context)
    }

    private fun picturePrefs() = CarPlayPicture.preferences(context)

    /** "auto", "light" or "dark": the value the settings segment shows. */
    private fun appearanceKey(): String = when (AirPlayPersistence.loadAppAppearance(context)) {
        AppAppearance.DARK -> "dark"
        AppAppearance.LIGHT -> "light"
        else -> "auto"
    }

    private fun bluetoothAdapter(): BluetoothAdapter? =
        runCatching {
            context.getSystemService(BluetoothManager::class.java)?.adapter
                ?: BluetoothAdapter.getDefaultAdapter()
        }.getOrNull()

    private fun bluetoothEnabled(): Boolean =
        runCatching { bluetoothAdapter()?.isEnabled == true }.getOrDefault(false)

    @SuppressLint("MissingPermission")
    private fun bluetoothName(): String =
        runCatching { bluetoothAdapter()?.name }.getOrNull().orEmpty()

    private fun applyMediaVolume(percent: Int) {
        runCatching {
            val audio = context.getSystemService(AudioManager::class.java) ?: return
            val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val index = (max * (percent.coerceIn(0, 100) / 100f)).roundToInt()
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, index, 0)
        }
    }

    private fun warmthKey(): String = when {
        CarPlayPicture.value(picturePrefs(), CarPlayPicture.WARMTH) > 10 -> "warm"
        CarPlayPicture.value(picturePrefs(), CarPlayPicture.WARMTH) < -10 -> "cool"
        else -> "std"
    }

    private fun sleepKey(minutes: Int): String = if (minutes <= 0) "never" else minutes.toString()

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
        const val ID_NIGHT_BRIGHT = "nightBright"
        const val ID_DAY_BRIGHT = "dayBright"
        const val ID_CONTRAST = "contrast"
        const val ID_TEMP = "temp"
        const val ID_ORIENTATION = "orientation"
        const val ID_SLEEP = "sleep"
        const val ID_H24 = "h24"
        const val ID_DASH_MUSIC = "dashMusic"
        const val ID_DEVICE_NAME = "deviceName"
        const val ID_STORAGE = "storage"
        const val ID_THEME = "theme"
        const val ID_AUTO_CONNECT = "autoConnect"
        const val ID_BACK_HOME = "backHome"
        const val ID_VOLUME = "volume"
        const val ID_UI_SOUND = "uiSound"
        const val ID_BOOT_SOUND = "bootSound"
        const val ID_KEY_SOUND = "keySound"
        const val ID_P2P = "p2p"
        const val ID_BT = "bt"
        const val ID_BT_NAME = "btName"

        const val BAND_2_4 = "2.4"
        const val BAND_5 = "5"
        const val DEFAULT_P2P_CHANNEL = "6"
        const val MASK = "••••••"
    }
}
