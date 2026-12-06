package com.shilapi.xcertplay.ui.v2.data

import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.ui.v2.model.BluetoothDevice
import com.shilapi.xcertplay.ui.v2.model.CarInfo
import com.shilapi.xcertplay.ui.v2.model.ConnectionKind
import com.shilapi.xcertplay.ui.v2.model.ConnectionPhase
import com.shilapi.xcertplay.ui.v2.model.HomeUiState
import com.shilapi.xcertplay.ui.v2.model.NetworkChoice
import com.shilapi.xcertplay.ui.v2.model.RowKind
import com.shilapi.xcertplay.ui.v2.model.SettingRow
import com.shilapi.xcertplay.ui.v2.model.SettingsGroup
import com.shilapi.xcertplay.ui.v2.model.SettingsTab
import com.shilapi.xcertplay.ui.v2.model.SettingsUiState
import com.shilapi.xcertplay.ui.v2.model.WizardOutcome
import com.shilapi.xcertplay.ui.v2.model.WizardStep
import com.shilapi.xcertplay.ui.v2.model.WizardUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * The data contract behind the redesigned shell.
 *
 * Phase A ships [MockDiplayRepository]; phase C replaces it with a repository backed by the
 * existing connection, hotspot and settings services. Kept in one interface so ViewModels do not
 * change when the implementation does.
 */
interface DiplayRepository {
    val home: StateFlow<HomeUiState>
    val settings: StateFlow<SettingsUiState>
    val wizard: StateFlow<WizardUiState>

    fun connect(kind: ConnectionKind)
    fun disconnect()
    fun openSettings(tab: SettingsTab)
    fun updateRow(id: String, checked: Boolean = false, progress: Float = -1f)

    fun startWirelessWizard()
    fun selectWizardDevice(name: String)
    fun selectWizardNetwork(choice: NetworkChoice)
    fun advanceWizard()
    fun updateWizardProgress(progress: Float, labelIndex: Int)
    fun cancelWizard()

    suspend fun simulateVehicleData() = Unit
}

/**
 * In-memory implementation used until the real services are wired in.
 *
 * Every behaviour here is intentionally deterministic: no Bluetooth or Wi-Fi calls, only state
 * transitions, so UI review does not depend on the car.
 */
class MockDiplayRepository(
    private val versionName: String = "0.2.22.5",
) : DiplayRepository {

    private val homeState = MutableStateFlow(
        HomeUiState(
            phase = ConnectionPhase.DISCONNECTED,
            kind = ConnectionKind.NONE,
            hotspotName = "DiPlay-5G",
            versionName = versionName,
            hotspotActive = true,
            autoReconnect = true,
            lastUsedLabel = R.string.v2_entry_wireless,
            car = CarInfo(available = true, speedKmh = 0, rpm = 800, acOn = true, windowsClosed = true),
        ),
    )
    private val settingsState = MutableStateFlow(SettingsUiState(SettingsTab.DISPLAY, displayGroups()))
    private val wizardState = MutableStateFlow(WizardUiState())

    override val home: StateFlow<HomeUiState> = homeState.asStateFlow()
    override val settings: StateFlow<SettingsUiState> = settingsState.asStateFlow()
    override val wizard: StateFlow<WizardUiState> = wizardState.asStateFlow()

    override fun connect(kind: ConnectionKind) {
        homeState.update { it.copy(phase = ConnectionPhase.CONNECTING, kind = kind) }
    }

    override fun disconnect() {
        homeState.update {
            it.copy(
                phase = ConnectionPhase.DISCONNECTED,
                kind = ConnectionKind.NONE,
                phoneName = "",
                connectedSinceMillis = null,
                lastUsedLabel = if (it.kind == ConnectionKind.USB) {
                    R.string.v2_entry_usb
                } else {
                    R.string.v2_entry_wireless
                },
            )
        }
    }

    override fun openSettings(tab: SettingsTab) {
        settingsState.value = settingsState.value.copy(tab = tab, groups = groupsFor(tab))
    }

    override fun updateRow(id: String, checked: Boolean, progress: Float) {
        val current = settingsState.value
        val updated = current.groups.map { group ->
            group.copy(
                rows = group.rows.map { row ->
                    when {
                        row.id != id -> row
                        progress >= 0f -> row.copy(progress = progress, value = percent(progress))
                        else -> row.copy(checked = checked)
                    }
                },
            )
        }
        settingsState.value = current.copy(groups = updated)
    }

    override fun startWirelessWizard() {
        wizardState.value = WizardUiState(
            visible = true,
            step = WizardStep.CHOOSE_DEVICE,
            devices = listOf(
                BluetoothDevice("iPhone 15 Pro", "iPhone 15 Pro · iOS 18", lastConnected = true),
                BluetoothDevice("iPhone 13", "iPhone 13 · iOS 18"),
                BluetoothDevice("iPhone 14 Pro", "iPhone 14 Pro · iOS 17"),
            ),
        )
    }

    override fun selectWizardDevice(name: String) {
        wizardState.update { it.copy(selectedDevice = name) }
    }

    override fun selectWizardNetwork(choice: NetworkChoice) {
        wizardState.update { it.copy(network = choice) }
    }

    override fun advanceWizard() {
        val state = wizardState.value
        wizardState.value = when (state.step) {
            WizardStep.CHOOSE_DEVICE -> {
                if (state.selectedDevice == null) return
                state.copy(step = WizardStep.CHOOSE_NETWORK)
            }
            WizardStep.CHOOSE_NETWORK -> state.copy(step = WizardStep.CONNECTING, progress = 0f, progressLabelIndex = 0)
            WizardStep.CONNECTING -> state
        }
    }

    override fun updateWizardProgress(progress: Float, labelIndex: Int) {
        wizardState.update {
            if (it.step == WizardStep.CONNECTING) {
                it.copy(progress = progress, progressLabelIndex = labelIndex)
            } else {
                it
            }
        }
    }

    override fun cancelWizard() {
        wizardState.value = WizardUiState()
    }

    suspend fun completeWizard() {
        wizardState.update { it.copy(outcome = WizardOutcome.CONNECTED) }
        val device = wizardState.value.selectedDevice.orEmpty()
        homeState.update {
            it.copy(
                phase = ConnectionPhase.CONNECTED,
                kind = ConnectionKind.WIRELESS,
                phoneName = device,
                bluetoothConnected = true,
                signal = 4,
                battery = 82,
                connectedSinceMillis = System.currentTimeMillis(),
                lastUsedLabel = R.string.v2_entry_wireless,
            )
        }
    }

    private fun percent(progress: Float): String = "${(progress * 100).toInt()}%"

    private fun groupsFor(tab: SettingsTab): List<SettingsGroup> = when (tab) {
        SettingsTab.DISPLAY -> displayGroups()
        SettingsTab.NETWORK -> networkGroups()
        SettingsTab.BLUETOOTH -> bluetoothGroups()
        SettingsTab.CONNECTION -> connectionGroups()
        SettingsTab.SOUND -> soundGroups()
        SettingsTab.SYSTEM -> systemGroups()
    }

    private fun displayGroups(): List<SettingsGroup> = listOf(
        SettingsGroup(
            titleRes = R.string.v2_section_appearance,
            rows = listOf(
                SettingRow("brightness", R.string.v2_row_brightness, RowKind.SLIDER, min = 0, max = 100, progress = 0.68f, value = "68%"),
                SettingRow("contrast", R.string.v2_row_contrast, RowKind.SLIDER, min = 0, max = 100, progress = 0.5f, value = "50%"),
                SettingRow("saturation", R.string.v2_row_saturation, RowKind.SLIDER, min = 0, max = 100, progress = 0.6f, value = "60%"),
                SettingRow("theme", R.string.v2_row_theme, RowKind.SEGMENT, valueRes = R.string.v2_theme_dark),
                SettingRow("dayNight", R.string.v2_row_day_night, RowKind.VALUE, valueRes = R.string.v2_night_auto),
                SettingRow("rotation", R.string.v2_row_rotation, RowKind.VALUE, valueRes = R.string.v2_value_auto),
                SettingRow("dock", R.string.v2_row_dock, RowKind.SWITCH, checked = false),
            ),
        ),
    )

    private fun networkGroups(): List<SettingsGroup> = listOf(
        SettingsGroup(
            titleRes = R.string.v2_section_network,
            rows = listOf(
                SettingRow("wifiChannel", R.string.v2_row_wifi_channel, RowKind.VALUE, valueRes = R.string.v2_value_auto),
                SettingRow("wifiDirect", R.string.v2_row_wifi_direct, RowKind.SWITCH, checked = true),
            ),
        ),
        SettingsGroup(
            titleRes = R.string.v2_section_hotspot,
            rows = listOf(
                SettingRow("hotspotName", R.string.v2_row_hotspot_name, RowKind.VALUE, value = "DiPlay-5G"),
                SettingRow("hotspotPassword", R.string.v2_row_hotspot_password, RowKind.VALUE, value = "••••••••"),
                SettingRow("hotspotBand", R.string.v2_row_hotspot_band, RowKind.VALUE, value = "5 GHz"),
            ),
        ),
    )

    private fun bluetoothGroups(): List<SettingsGroup> = listOf(
        SettingsGroup(
            titleRes = R.string.v2_section_devices,
            rows = listOf(
                SettingRow("btEnabled", R.string.v2_row_bt_enabled, RowKind.SWITCH, checked = true),
                SettingRow("btDevice", R.string.v2_row_bt_device, RowKind.VALUE, value = "iPhone 15 Pro"),
                SettingRow("btAuto", R.string.v2_row_bt_auto, RowKind.SWITCH, checked = true),
            ),
        ),
    )

    private fun connectionGroups(): List<SettingsGroup> = listOf(
        SettingsGroup(
            titleRes = R.string.v2_section_connection,
            rows = listOf(
                SettingRow("connectMode", R.string.v2_row_connect_mode, RowKind.VALUE, valueRes = R.string.v2_entry_wireless),
                SettingRow("usbPermission", R.string.v2_row_usb_permission, RowKind.VALUE, valueRes = R.string.v2_value_allowed),
            ),
        ),
        SettingsGroup(
            titleRes = R.string.v2_section_startup,
            rows = listOf(
                SettingRow("startWithCar", R.string.v2_row_start_with_car, RowKind.SWITCH, checked = true),
                SettingRow("connectOnOpen", R.string.v2_row_connect_on_open, RowKind.SWITCH, checked = false),
            ),
        ),
    )

    private fun soundGroups(): List<SettingsGroup> = listOf(
        SettingsGroup(
            titleRes = R.string.v2_section_audio,
            rows = listOf(
                SettingRow("mediaVolume", R.string.v2_row_media_volume, RowKind.SLIDER, progress = 0.7f, value = "70%"),
                SettingRow("navVolume", R.string.v2_row_nav_volume, RowKind.SLIDER, progress = 0.45f, value = "45%"),
                SettingRow("audioBuffer", R.string.v2_row_audio_buffer, RowKind.VALUE, valueRes = R.string.v2_value_standard),
                SettingRow("audioChannel", R.string.v2_row_audio_channel, RowKind.VALUE, valueRes = R.string.v2_value_auto),
            ),
        ),
    )

    private fun systemGroups(): List<SettingsGroup> = listOf(
        SettingsGroup(
            titleRes = R.string.v2_section_about,
            rows = listOf(
                SettingRow("version", R.string.v2_row_version, RowKind.VALUE, value = versionName),
                SettingRow("update", R.string.v2_row_update, RowKind.ACTION),
                SettingRow("language", R.string.v2_row_language, RowKind.VALUE, valueRes = R.string.v2_value_system_language),
                SettingRow("diagnostics", R.string.v2_row_diagnostics, RowKind.ACTION),
                SettingRow("reset", R.string.v2_row_reset, RowKind.DANGER, danger = true),
            ),
        ),
    )

    @Suppress("unused")
    private suspend fun tickVehicle() {
        homeState.update {
            it.copy(car = it.car.copy(speedKmh = (it.car.speedKmh + 3) % 120))
        }
        delay(1_000)
    }
}
