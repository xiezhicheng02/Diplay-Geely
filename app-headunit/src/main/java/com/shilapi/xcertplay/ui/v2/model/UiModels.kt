package com.shilapi.xcertplay.ui.v2.model

import androidx.annotation.StringRes
import com.shilapi.xcertplay.R

/** How the head unit is currently linked to the phone. */
enum class ConnectionKind { NONE, WIRELESS, USB }

/** Coarse connection state used by the home hero and the status pill. */
enum class ConnectionPhase { DISCONNECTED, CONNECTING, CONNECTED }

/** Vehicle telemetry shown on the home screen; [available] keeps the card hidden when unsupported. */
data class CarInfo(
    val available: Boolean = false,
    val speedKmh: Int = 0,
    val rpm: Int = 0,
    val acOn: Boolean = false,
    val windowsClosed: Boolean = true,
)

/** Everything the redesigned home screen needs, exposed as one immutable snapshot. */
data class HomeUiState(
    val phase: ConnectionPhase = ConnectionPhase.DISCONNECTED,
    val kind: ConnectionKind = ConnectionKind.NONE,
    val phoneName: String = "",
    val hotspotName: String = "",
    val bluetoothConnected: Boolean = false,
    val signal: Int = 0,
    val battery: Int = 0,
    val connectedSinceMillis: Long? = null,
    @StringRes val lastUsedLabel: Int? = null,
    val car: CarInfo = CarInfo(),
    val versionName: String = "",
    val hotspotActive: Boolean = false,
    val autoReconnect: Boolean = false,
) {
    val connected: Boolean get() = phase == ConnectionPhase.CONNECTED

    val connecting: Boolean get() = phase == ConnectionPhase.CONNECTING
}

/** Rows the settings screen can render. */
enum class RowKind { SWITCH, SEGMENT, SLIDER, VALUE, ACTION, DANGER }

/** One settings row. Values are display strings so the UI stays free of formatting rules. */
data class SettingRow(
    val id: String,
    @StringRes val titleRes: Int,
    val kind: RowKind,
    val checked: Boolean = false,
    val value: String = "",
    @StringRes val valueRes: Int? = null,
    val min: Int = 0,
    val max: Int = 100,
    val progress: Float = 0f,
    val danger: Boolean = false,
    val chip: String? = null,
)

/** A titled group of rows inside one tab. */
data class SettingsGroup(
    @StringRes val titleRes: Int,
    val rows: List<SettingRow>,
    val startExpanded: Boolean = true,
)

/** One settings tab. The prototype shows a short description under the tab title. */
data class SettingsTabState(
    val tab: SettingsTab,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val groups: List<SettingsGroup>,
)

enum class SettingsTab(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
) {
    DISPLAY(R.string.v2_tab_display, R.string.v2_tab_display_desc),
    NETWORK(R.string.v2_tab_network, R.string.v2_tab_network_desc),
    BLUETOOTH(R.string.v2_tab_bluetooth, R.string.v2_tab_bluetooth_desc),
    CONNECTION(R.string.v2_tab_connection, R.string.v2_tab_connection_desc),
    SOUND(R.string.v2_tab_sound, R.string.v2_tab_sound_desc),
    SYSTEM(R.string.v2_tab_system, R.string.v2_tab_system_desc),
}

data class SettingsUiState(
    val tab: SettingsTab = SettingsTab.DISPLAY,
    val groups: List<SettingsGroup> = emptyList(),
)

/** A candidate iPhone in the wireless wizard. */
data class BluetoothDevice(
    val name: String,
    val detail: String,
    val lastConnected: Boolean = false,
)

enum class NetworkChoice { CAR_HOTSPOT, WIFI_DIRECT }

enum class WizardStep { CHOOSE_DEVICE, CHOOSE_NETWORK, CONNECTING }

enum class WizardOutcome { NONE, CONNECTED, FAILED }

data class WizardUiState(
    val visible: Boolean = false,
    val step: WizardStep = WizardStep.CHOOSE_DEVICE,
    val devices: List<BluetoothDevice> = emptyList(),
    val selectedDevice: String? = null,
    val network: NetworkChoice = NetworkChoice.CAR_HOTSPOT,
    val progress: Float = 0f,
    val outcome: WizardOutcome = WizardOutcome.NONE,
    val progressLabelIndex: Int = 0,
)
