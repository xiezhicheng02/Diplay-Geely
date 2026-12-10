package com.shilapi.xcertplay.ui.shell.model

import androidx.annotation.StringRes
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.ui.shell.design.V2Icon

// ---------------------------------------------------------------------------------------------
// Connection / home
// ---------------------------------------------------------------------------------------------

enum class ConnectionKind { NONE, WIRELESS, USB }

enum class ConnectionPhase { DISCONNECTED, CONNECTING, CONNECTED }

/** Live vehicle data surfaced by the "车辆信息" card; null means the bridge had no reading. */
data class CarInfo(
    val speedKmh: Int? = null,
    val rpm: Int? = null,
    val acOn: Boolean? = null,
    val acTemp: Int? = null,
    val windowsOpen: Int? = null,
) {
    /** True once at least one real reading arrived; until then the card shows its empty state. */
    val available: Boolean
        get() = speedKmh != null || rpm != null || acOn != null || windowsOpen != null
}

data class HomeUiState(
    val phase: ConnectionPhase = ConnectionPhase.DISCONNECTED,
    val kind: ConnectionKind = ConnectionKind.NONE,
    val phoneName: String = "",
    val lastPhone: String = "iPhone 15 Pro",
    val lastConnectedClock: String = "08:42",
    val lastConnectedToday: Boolean = true,
    val hotspotSsid: String = "Diplay-5G-A1B2",
    val hotspotBand: String = "5GHz",
    val bluetoothName: String = "Diplay-A1B2",
    val connectedSinceMillis: Long = 0L,
    val signal: Int = 3,
    val battery: Int = 82,
    val car: CarInfo? = null,
    val autoReconnect: Boolean = true,
    val showVehicle: Boolean = true,
    val clock24h: Boolean = true,
) {
    val connected: Boolean get() = phase == ConnectionPhase.CONNECTED
    val connecting: Boolean get() = phase == ConnectionPhase.CONNECTING
}

// ---------------------------------------------------------------------------------------------
// Settings
// ---------------------------------------------------------------------------------------------

enum class RowKind { SWITCH, SEGMENT, SLIDER, VALUE, ACTION, DANGER }

data class SegmentOption(val value: String, @StringRes val labelRes: Int)

/**
 * One settings row. [value] is used for literal values such as device names; [valueRes] wins when
 * set so localised values (`2 台`, `允许`, …) stay translatable. Rows with [chevron] open a detail
 * screen; [RowKind.ACTION] rows are clickable and dispatch through the screen's action handler.
 */
data class SettingRow(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int = 0,
    val kind: RowKind = RowKind.VALUE,
    val checked: Boolean = false,
    val value: String = "",
    @StringRes val valueRes: Int = 0,
    val segmentValue: String = "",
    val options: List<SegmentOption> = emptyList(),
    val progress: Float = 0f,
    val chevron: Boolean = false,
    @StringRes val actionRes: Int = 0,
)

data class SettingsGroup(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val icon: V2Icon,
    @StringRes val chipRes: Int = 0,
    val chipOk: Boolean = false,
    val rows: List<SettingRow>,
)

enum class SettingsTab(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val icon: V2Icon,
) {
    DISPLAY(R.string.v2_tab_display, R.string.v2_tab_display_desc, V2Icon.Sun),
    NETWORK(R.string.v2_tab_network, R.string.v2_tab_network_desc, V2Icon.Hotspot),
    BLUETOOTH(R.string.v2_tab_bluetooth, R.string.v2_tab_bluetooth_desc, V2Icon.Bluetooth),
    CONNECTION(R.string.v2_tab_connection, R.string.v2_tab_connection_desc, V2Icon.Link),
    SOUND(R.string.v2_tab_sound, R.string.v2_tab_sound_desc, V2Icon.Music),
    SYSTEM(R.string.v2_tab_system, R.string.v2_tab_system_desc, V2Icon.Sliders),
}

data class SettingsUiState(
    val tab: SettingsTab = SettingsTab.DISPLAY,
    val groups: List<SettingsGroup> = emptyList(),
    val standaloneRows: List<SettingRow> = emptyList(),
)

// ---------------------------------------------------------------------------------------------
// Wireless pairing wizard
// ---------------------------------------------------------------------------------------------

data class BluetoothDevice(
    val name: String,
    @StringRes val metaRes: Int,
    @StringRes val statusRes: Int,
    val last: Boolean = false,
)

enum class WizardStep { DEVICE, NETWORK, CONNECT }

enum class NetworkChoice { HOTSPOT, DIRECT }

enum class WizardOutcome { NONE, CONNECTED }

data class WizardUiState(
    val visible: Boolean = false,
    val step: WizardStep = WizardStep.DEVICE,
    val devices: List<BluetoothDevice> = emptyList(),
    val selectedDevice: String? = null,
    val network: NetworkChoice? = null,
    /** Number of completed connection stages, 0..3. */
    val progress: Int = 0,
    val outcome: WizardOutcome = WizardOutcome.NONE,
    /** False when the app has not been granted BLUETOOTH_CONNECT (Android 12+). */
    val bluetoothPermission: Boolean = true,
    /** False when the head unit Bluetooth adapter is off. */
    val bluetoothEnabled: Boolean = true,
    val hotspotSsid: String = "Diplay-5G-A1B2",
) {
    val connecting: Boolean get() = step == WizardStep.CONNECT && outcome == WizardOutcome.NONE
    val done: Boolean get() = outcome == WizardOutcome.CONNECTED
}
