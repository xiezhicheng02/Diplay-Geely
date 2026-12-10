package com.shilapi.xcertplay.ui.shell.data

import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.ui.shell.design.V2Icon
import com.shilapi.xcertplay.ui.shell.model.BluetoothDevice
import com.shilapi.xcertplay.ui.shell.model.CarInfo
import com.shilapi.xcertplay.vehicle.HomeVehicle
import com.shilapi.xcertplay.ui.shell.model.ConnectionKind
import com.shilapi.xcertplay.ui.shell.model.ConnectionPhase
import com.shilapi.xcertplay.ui.shell.model.HomeUiState
import com.shilapi.xcertplay.ui.shell.model.NetworkChoice
import com.shilapi.xcertplay.ui.shell.model.RowKind
import com.shilapi.xcertplay.ui.shell.model.SegmentOption
import com.shilapi.xcertplay.ui.shell.model.SettingRow
import com.shilapi.xcertplay.ui.shell.model.SettingsGroup
import com.shilapi.xcertplay.ui.shell.model.SettingsTab
import com.shilapi.xcertplay.ui.shell.model.SettingsUiState
import com.shilapi.xcertplay.ui.shell.model.WizardOutcome
import com.shilapi.xcertplay.ui.shell.model.WizardStep
import com.shilapi.xcertplay.ui.shell.model.WizardUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Everything the redesigned shell needs to read and change.
 *
 * Phase A ships a [MockDiplayRepository] backed by in-memory state so the UI can be built and
 * reviewed without touching the CarPlay session. Phase C will provide an implementation that
 * bridges the existing [com.shilapi.xcertplay.session.core.CarPlayController] and settings stores.
 */
interface DiplayRepository {
    val home: StateFlow<HomeUiState>
    val settings: StateFlow<SettingsUiState>
    val wizard: StateFlow<WizardUiState>

    /** One-shot UI messages, for example a setting the real store refused to save. */
    val notices: SharedFlow<Int>

    fun connect(kind: ConnectionKind)
    fun disconnect()
    fun completeConnection(kind: ConnectionKind)

    /** Mirrors the live CarPlay session so the shell does not invent a connected state. */
    fun syncSession(active: Boolean)

    /** Replaces the home car card values with the bridge's latest reading. */
    fun setVehicle(vehicle: HomeVehicle)

    fun openSettings(tab: SettingsTab)
    fun selectTab(tab: SettingsTab)
    fun toggle(rowId: String)
    fun selectSegment(rowId: String, value: String)
    fun setProgress(rowId: String, progress: Float)
    fun setValueSetting(rowId: String, value: String)
    fun resetAll()

    fun startWirelessWizard()
    fun selectDevice(name: String)
    fun selectNetwork(choice: NetworkChoice)
    fun advanceWizard()
    fun setWizardStage(stage: Int)
    fun completeWizard()
    fun cancelWizard()

    /** Re-reads Bluetooth permission, adapter state and bonded phones for step one. */
    fun refreshWizardDevices()
}

/**
 * Mock implementation with the prototype's defaults. Every row is modelled after
 * `build/proto/portrait.js`; values that will be read from real preferences in Phase C are kept in
 * [mutableSettings] so the UI interactions feel alive.
 */
class MockDiplayRepository(
    private val versionName: String = "1.2.0",
    private val backend: SettingsBackend? = null,
    private val wizardBackend: WizardBackend? = null,
    /** Preview-only sample so @Preview builds render a populated card without a bridge. */
    private val previewCar: CarInfo? = null,
) : DiplayRepository {

    private val mutableHome = MutableStateFlow(
        HomeUiState(
            lastPhone = "iPhone 15 Pro",
            lastConnectedClock = "08:42",
            car = previewCar,
        ),
    )
    private val mutableSettings = MutableStateFlow(SettingsUiState())

    init {
        backend?.let { store ->
            mutableHome.update {
                it.copy(
                    hotspotSsid = store.hotspotSsid().ifBlank { it.hotspotSsid },
                    hotspotBand = store.hotspotBandLabel(),
                    showVehicle = store.showVehicleCard(),
                    clock24h = store.clock24h(),
                    lastPhone = store.savedPhoneName() ?: it.lastPhone,
                )
            }
        }
    }
    private val mutableWizard = MutableStateFlow(WizardUiState(devices = wizardDevices()))
    private val mutableNotices = MutableSharedFlow<Int>(replay = 1, extraBufferCapacity = 8)
    private val warnedRows = mutableSetOf<String>()

    override val home: StateFlow<HomeUiState> = mutableHome.asStateFlow()
    override val settings: StateFlow<SettingsUiState> = mutableSettings.asStateFlow()
    override val wizard: StateFlow<WizardUiState> = mutableWizard.asStateFlow()
    override val notices: SharedFlow<Int> = mutableNotices.asSharedFlow()

    init {
        mutableSettings.value = mutableSettings.value.copy(
            tab = SettingsTab.DISPLAY,
            groups = displayGroups(),
            standaloneRows = emptyList(),
        )
    }

    // ---------------------------------------------------------------------------------------
    // Home
    // ---------------------------------------------------------------------------------------

    override fun connect(kind: ConnectionKind) {
        mutableHome.update {
            it.copy(
                phase = ConnectionPhase.CONNECTING,
                kind = kind,
                phoneName = wizard.value.selectedDevice ?: it.lastPhone,
            )
        }
    }

    override fun completeConnection(kind: ConnectionKind) {
        mutableHome.update {
            val phone = it.phoneName.ifBlank { it.lastPhone }
            it.copy(
                phase = ConnectionPhase.CONNECTED,
                kind = kind,
                phoneName = phone,
                lastPhone = phone,
                connectedSinceMillis = System.currentTimeMillis(),
            )
        }
    }

    override fun disconnect() {
        mutableHome.update {
            it.copy(
                phase = ConnectionPhase.DISCONNECTED,
                kind = ConnectionKind.NONE,
                phoneName = "",
                lastPhone = it.phoneName.ifBlank { it.lastPhone },
                connectedSinceMillis = 0L,
            )
        }
    }

    override fun syncSession(active: Boolean) {
        mutableHome.update {
            when {
                active && it.phase == ConnectionPhase.CONNECTED -> it
                active -> it.copy(
                    phase = ConnectionPhase.CONNECTED,
                    phoneName = it.phoneName.ifBlank { it.lastPhone },
                    connectedSinceMillis = if (it.connectedSinceMillis == 0L) {
                        System.currentTimeMillis()
                    } else {
                        it.connectedSinceMillis
                    },
                )
                it.phase == ConnectionPhase.CONNECTED -> it.copy(
                    phase = ConnectionPhase.DISCONNECTED,
                    kind = ConnectionKind.NONE,
                    phoneName = "",
                    connectedSinceMillis = 0L,
                )
                else -> it
            }
        }
    }

    // ---------------------------------------------------------------------------------------
    // Settings
    // ---------------------------------------------------------------------------------------

    override fun openSettings(tab: SettingsTab) {
        selectTab(tab)
    }

    override fun selectTab(tab: SettingsTab) {
        val groups = when (tab) {
            SettingsTab.DISPLAY -> displayGroups()
            SettingsTab.NETWORK -> networkGroups()
            SettingsTab.BLUETOOTH -> bluetoothGroups()
            SettingsTab.CONNECTION -> connectionGroups()
            SettingsTab.SOUND -> soundGroups()
            SettingsTab.SYSTEM -> systemGroups()
        }
        val visibleGroups = backend?.let { store ->
            groups.map { group -> group.copy(rows = group.rows.map(store::overlay)) }
        } ?: groups
        mutableSettings.update { it.copy(tab = tab, groups = visibleGroups, standaloneRows = emptyList()) }
    }

    override fun setVehicle(vehicle: HomeVehicle) {
        mutableHome.update {
            it.copy(
                car = CarInfo(
                    speedKmh = vehicle.speedKmh,
                    rpm = vehicle.rpm,
                    acOn = vehicle.acOn,
                    acTemp = vehicle.cabinTemperatureC,
                    windowsOpen = vehicle.windowsOpen,
                ),
            )
        }
    }

    /**
     * Persists a write and reports rows that have no backend yet.
     *
     * Previews and unit tests construct the repository without a backend, so they keep the
     * in-memory behaviour; the shipped app always has one and must not pretend a write landed.
     */
    private fun persist(rowId: String, write: (SettingsBackend) -> Boolean): Boolean {
        val store = backend ?: return true
        val saved = runCatching { write(store) }.getOrDefault(false)
        if (!saved && warnedRows.add(rowId)) {
            mutableNotices.tryEmit(R.string.v2_setting_not_saved)
        }
        return saved
    }

    override fun toggle(rowId: String) {
        val row = row(rowId) ?: return
        val next = !row.checked
        if (!persist(rowId) { it.setChecked(rowId, next) }) return
        updateRow(rowId) { it.copy(checked = next) }
        when (rowId) {
            SettingsBackend.ID_SHOW_CAR -> mutableHome.update { it.copy(showVehicle = next) }
            SettingsBackend.ID_H24 -> mutableHome.update { it.copy(clock24h = next) }
            SettingsBackend.ID_AUTO_RECONNECT, SettingsBackend.ID_AUTO_CONNECT -> {
                // The Bluetooth tab and the Connection tab edit the same auto-connect preference.
                val other = if (rowId == SettingsBackend.ID_AUTO_CONNECT) {
                    SettingsBackend.ID_AUTO_RECONNECT
                } else {
                    SettingsBackend.ID_AUTO_CONNECT
                }
                updateRow(other) { it.copy(checked = next) }
                mutableHome.update { it.copy(autoReconnect = next) }
            }
        }
    }

    override fun selectSegment(rowId: String, value: String) {
        if (!persist(rowId) { it.setSegment(rowId, value) }) return
        updateRow(rowId) { row -> row.copy(segmentValue = value) }
    }

    override fun setProgress(rowId: String, progress: Float) {
        if (!persist(rowId) { it.setProgress(rowId, progress) }) return
        updateRow(rowId) { row -> row.copy(progress = progress.coerceIn(0f, 1f)) }
    }

    override fun setValueSetting(rowId: String, value: String) {
        if (!persist(rowId) { it.setValue(rowId, value) }) return
        updateRow(rowId) { row ->
            if (rowId == SettingsBackend.ID_HOTSPOT_PASSWORD) row.copy(value = "••••••") else row.copy(value = value)
        }
        if (rowId == SettingsBackend.ID_SSID) {
            mutableHome.update { it.copy(hotspotSsid = value) }
        }
    }

    override fun resetAll() {
        backend?.resetAll()
        mutableHome.value = HomeUiState(
            lastPhone = "iPhone 15 Pro",
            lastConnectedClock = "08:42",
            car = previewCar,
            clock24h = true,
        )
        mutableSettings.value = SettingsUiState()
        selectTab(SettingsTab.DISPLAY)
        mutableWizard.update { it.copy(visible = false, step = WizardStep.DEVICE, outcome = WizardOutcome.NONE, progress = 0) }
    }

    private fun updateRow(rowId: String, transform: (SettingRow) -> SettingRow) {
        mutableSettings.update { state ->
            state.copy(
                groups = state.groups.map { group ->
                    group.copy(rows = group.rows.map { if (it.id == rowId) transform(it) else it })
                },
                standaloneRows = state.standaloneRows.map { if (it.id == rowId) transform(it) else it },
            )
        }
    }

    // ---------------------------------------------------------------------------------------
    // Wizard
    // ---------------------------------------------------------------------------------------

    override fun startWirelessWizard() {
        if (mutableHome.value.connected) return
        mutableWizard.update {
            it.copy(
                visible = true,
                step = WizardStep.DEVICE,
                devices = wizardDevices(),
                bluetoothPermission = wizardBackend?.hasBluetoothPermission() ?: true,
                bluetoothEnabled = wizardBackend?.bluetoothEnabled() ?: true,
                selectedDevice = null,
                network = null,
                progress = 0,
                outcome = WizardOutcome.NONE,
            )
        }
    }

    override fun selectDevice(name: String) {
        mutableWizard.update { it.copy(selectedDevice = name) }
        wizardBackend?.savePhoneByName(name)
    }

    override fun selectNetwork(choice: NetworkChoice) {
        mutableWizard.update { it.copy(network = choice) }
    }

    override fun advanceWizard() {
        val before = mutableWizard.value
        mutableWizard.update {
            when (it.step) {
                WizardStep.DEVICE -> if (it.selectedDevice == null) it else it.copy(step = WizardStep.NETWORK)
                WizardStep.NETWORK -> if (it.network == null) it else it.copy(step = WizardStep.CONNECT, progress = 0)
                WizardStep.CONNECT -> it
            }
        }
        val after = mutableWizard.value
        if (before.step == WizardStep.NETWORK && after.step == WizardStep.CONNECT) {
            after.network?.let { wizardBackend?.saveNetwork(it) }
        }
    }

    override fun setWizardStage(stage: Int) {
        mutableWizard.update { it.copy(progress = stage.coerceIn(0, 3)) }
    }

    override fun completeWizard() {
        val device = mutableWizard.value.selectedDevice ?: return
        mutableHome.update {
            it.copy(
                phase = ConnectionPhase.CONNECTED,
                kind = ConnectionKind.WIRELESS,
                phoneName = device,
                lastPhone = device,
                connectedSinceMillis = System.currentTimeMillis(),
            )
        }
        mutableWizard.update { it.copy(outcome = WizardOutcome.CONNECTED, progress = 3) }
    }

    override fun cancelWizard() {
        mutableWizard.update { it.copy(visible = false, progress = 0, outcome = WizardOutcome.NONE) }
    }

    override fun refreshWizardDevices() {
        val current = mutableWizard.value
        if (!current.visible || current.step != WizardStep.DEVICE) return
        mutableWizard.update {
            it.copy(
                devices = wizardDevices(),
                bluetoothPermission = wizardBackend?.hasBluetoothPermission() ?: true,
                bluetoothEnabled = wizardBackend?.bluetoothEnabled() ?: true,
                selectedDevice = null,
            )
        }
    }

    // ---------------------------------------------------------------------------------------
    // Wizard device list
    // ---------------------------------------------------------------------------------------

    /**
     * Phones this head unit is already bonded to, the last used phone first. The emulator has no
     * Bluetooth bonds, so the prototype list stays as the demo fallback until we design an empty
     * state for the pairing list.
     */
    private fun wizardDevices(): List<BluetoothDevice> {
        // The wizard must never invent phones: only previews (no backend) use the sample list.
        val backend = wizardBackend ?: return mockWizardDevices()
        val bonded = backend.bondedPhones()
        return bonded.mapIndexed { index, phone ->
            BluetoothDevice(
                name = phone.name,
                metaRes = R.string.v2_bt_meta_bonded,
                statusRes = R.string.v2_bt_signal_strong,
                last = index == 0,
            )
        }
    }

    private fun mockWizardDevices(): List<BluetoothDevice> = listOf(
        BluetoothDevice(
            name = "iPhone 15 Pro",
            metaRes = R.string.v2_bt_meta_ios,
            statusRes = R.string.v2_bt_signal_strong,
            last = true,
        ),
        BluetoothDevice(
            name = "iPhone 13",
            metaRes = R.string.v2_bt_meta_paired,
            statusRes = R.string.v2_bt_signal_medium,
        ),
        BluetoothDevice(
            name = "HUAWEI Mate 60",
            metaRes = R.string.v2_bt_meta_new,
            statusRes = R.string.v2_bt_signal_weak,
        ),
    )

    // ---------------------------------------------------------------------------------------
    // Settings content (mirrors build/proto/portrait.js)
    // ---------------------------------------------------------------------------------------

    private fun switchRow(id: String, title: Int, description: Int, checked: Boolean) =
        SettingRow(
            id = id,
            titleRes = title,
            descriptionRes = description,
            kind = RowKind.SWITCH,
            checked = checked,
        )

    private fun valueRow(
        id: String,
        title: Int,
        value: String,
        description: Int = 0,
        chevron: Boolean = true,
    ) = SettingRow(
        id = id,
        titleRes = title,
        descriptionRes = description,
        kind = RowKind.VALUE,
        value = value,
        chevron = chevron,
    )

    private fun resValueRow(
        id: String,
        title: Int,
        valueRes: Int,
        description: Int = 0,
        chevron: Boolean = true,
    ) = SettingRow(
        id = id,
        titleRes = title,
        descriptionRes = description,
        kind = RowKind.VALUE,
        valueRes = valueRes,
        chevron = chevron,
    )

    /** A read-only value row: no chevron, so it does not look editable. */
    private fun statusRow(id: String, title: Int, valueRes: Int) = SettingRow(
        id = id,
        titleRes = title,
        kind = RowKind.VALUE,
        valueRes = valueRes,
    )

    private fun sliderRow(id: String, title: Int, progress: Float) =
        SettingRow(id = id, titleRes = title, kind = RowKind.SLIDER, progress = progress)

    private fun segmentRow(
        id: String,
        title: Int,
        selected: String,
        options: List<SegmentOption>,
        description: Int = 0,
    ) = SettingRow(
        id = id,
        titleRes = title,
        descriptionRes = description,
        kind = RowKind.SEGMENT,
        segmentValue = selected,
        options = options,
    )

    private fun actionRow(id: String, title: Int, description: Int) = SettingRow(
        id = id,
        titleRes = title,
        descriptionRes = description,
        kind = RowKind.ACTION,
        chevron = true,
    )

    private fun displayGroups(): List<SettingsGroup> = listOf(
        SettingsGroup(
            titleRes = R.string.v2_group_screen,
            descriptionRes = R.string.v2_group_screen_desc,
            icon = V2Icon.Sun,
            chipOk = true,
            rows = listOf(
                segmentRow(
                    id = "theme",
                    title = R.string.v2_setting_theme,
                    selected = "dark",
                    options = listOf(
                        SegmentOption("auto", R.string.v2_value_follow_stock),
                        SegmentOption("light", R.string.v2_value_day),
                        SegmentOption("dark", R.string.v2_value_night),
                    ),
                ),
                sliderRow("nightBright", R.string.v2_setting_night_bright, 0.38f),
                sliderRow("dayBright", R.string.v2_setting_day_bright, 0.92f),
                sliderRow("contrast", R.string.v2_setting_contrast, 0.60f),
                segmentRow(
                    id = "temp",
                    title = R.string.v2_setting_temp,
                    selected = "std",
                    options = listOf(
                        SegmentOption("warm", R.string.v2_value_warm),
                        SegmentOption("std", R.string.v2_value_standard),
                        SegmentOption("cool", R.string.v2_value_cool),
                    ),
                ),
                segmentRow(
                    id = "orientation",
                    title = R.string.v2_setting_orientation,
                    selected = "auto",
                    options = listOf(
                        SegmentOption("auto", R.string.v2_value_auto),
                        SegmentOption("landscape", R.string.v2_value_landscape),
                        SegmentOption("portrait", R.string.v2_value_portrait),
                    ),
                ),
                segmentRow(
                    id = "sleep",
                    title = R.string.v2_setting_sleep,
                    selected = "5",
                    options = listOf(
                        SegmentOption("never", R.string.v2_value_never),
                        SegmentOption("1", R.string.v2_value_1min),
                        SegmentOption("5", R.string.v2_value_5min),
                        SegmentOption("10", R.string.v2_value_10min),
                    ),
                ),
                switchRow("showCar", R.string.v2_setting_show_car, R.string.v2_setting_show_car_desc, true),
            ),
        ),
        SettingsGroup(
            titleRes = R.string.v2_group_cluster,
            descriptionRes = R.string.v2_group_cluster_desc,
            icon = V2Icon.Map,
            rows = listOf(
                switchRow("hud", R.string.v2_setting_hud, R.string.v2_setting_hud_desc, true),
                switchRow("dashNav", R.string.v2_setting_dash_nav, R.string.v2_setting_dash_nav_desc, true),
                switchRow("dashMusic", R.string.v2_setting_dash_music, R.string.v2_setting_dash_music_desc, false),
                actionRow("hudTuning", R.string.v2_advanced_hud, R.string.v2_advanced_hud_desc),
                actionRow(
                    "projectionLayout",
                    R.string.v2_advanced_projection,
                    R.string.v2_advanced_projection_desc,
                ),
            ),
        ),
    )

    private fun networkGroups(): List<SettingsGroup> {
        val hotspotOn = backend?.wifiEnabled() ?: row("wifi")?.checked ?: true
        return listOf(
            SettingsGroup(
                titleRes = R.string.v2_group_hotspot,
                descriptionRes = R.string.v2_group_hotspot_desc,
                icon = V2Icon.Hotspot,
                chipRes = if (hotspotOn) R.string.v2_chip_running else R.string.v2_chip_off,
                chipOk = hotspotOn,
                rows = listOf(
                    switchRow("wifi", R.string.v2_setting_wifi, R.string.v2_setting_wifi_desc, hotspotOn),
                    valueRow("ssid", R.string.v2_setting_ssid, "Diplay-5G-A1B2"),
                    valueRow("hotspotPwd", R.string.v2_setting_hotspot_pwd, "••••••••"),
                    segmentRow(
                        id = "band",
                        title = R.string.v2_setting_band,
                        selected = "5",
                        options = listOf(
                            SegmentOption("2.4", R.string.v2_value_band_24),
                            SegmentOption("5", R.string.v2_value_band_5),
                        ),
                    ),
                    resValueRow(
                        id = "hotspotClients",
                        title = R.string.v2_setting_clients,
                        valueRes = if (mutableHome.value.connected) R.string.v2_value_one else R.string.v2_value_zero,
                    ),
                    valueRow("gateway", R.string.v2_setting_gateway, "192.168.4.1", chevron = false),
                ),
            ),
            SettingsGroup(
                titleRes = R.string.v2_group_direct,
                descriptionRes = R.string.v2_group_direct_desc,
                icon = V2Icon.Wifi,
                chipRes = R.string.v2_chip_available,
                chipOk = true,
                rows = listOf(
                    switchRow("p2p", R.string.v2_setting_p2p, R.string.v2_setting_p2p_desc, true),
                    statusRow("p2pName", R.string.v2_setting_p2p_name, R.string.v2_value_system_assigned),
                    statusRow("p2pPwd", R.string.v2_setting_p2p_pwd, R.string.v2_value_system_assigned),
                    segmentRow(
                        id = "p2pChannel",
                        title = R.string.v2_setting_channel,
                        selected = "6",
                        options = listOf(
                            SegmentOption("1", R.string.v2_value_channel_1),
                            SegmentOption("6", R.string.v2_value_channel_6),
                            SegmentOption("11", R.string.v2_value_channel_11),
                        ),
                    ),
                    resValueRow(
                        id = "p2pClients",
                        title = R.string.v2_setting_clients,
                        valueRes = if (mutableHome.value.connected) R.string.v2_value_one else R.string.v2_value_zero,
                    ),
                    resValueRow(
                        id = "coexist",
                        title = R.string.v2_setting_coexist,
                        valueRes = R.string.v2_value_allowed,
                        chevron = false,
                    ),
                ),
            ),
        )
    }

    private fun bluetoothGroups(): List<SettingsGroup> = listOf(
        SettingsGroup(
            titleRes = R.string.v2_group_bt,
            descriptionRes = R.string.v2_group_bt_desc,
            icon = V2Icon.Bluetooth,
            chipRes = R.string.v2_chip_connected,
            chipOk = true,
            rows = listOf(
                    SettingRow(
                    id = "bt",
                    titleRes = R.string.v2_setting_bt,
                    kind = RowKind.VALUE,
                    valueRes = R.string.v2_value_off,
                ),
                valueRow("btName", R.string.v2_setting_bt_name, "", chevron = false),
                resValueRow("btPaired", R.string.v2_setting_paired, R.string.v2_value_paired_count, chevron = false),
                switchRow("autoConnect", R.string.v2_setting_auto_connect, R.string.v2_setting_auto_connect_desc, true),
            ),
        ),
    )

    private fun connectionGroups(): List<SettingsGroup> {
        val connected = mutableHome.value.connected
        return listOf(
            SettingsGroup(
                titleRes = R.string.v2_group_link,
                descriptionRes = R.string.v2_group_link_desc,
                icon = V2Icon.Link,
                rows = listOf(
                    segmentRow(
                        id = "defaultLink",
                        title = R.string.v2_setting_default_link,
                        selected = "wireless",
                        options = listOf(
                            SegmentOption("wireless", R.string.v2_value_wireless),
                            SegmentOption("usb", R.string.v2_value_usb),
                        ),
                    ),
                    switchRow("autoReconnect", R.string.v2_setting_auto_reconnect, R.string.v2_setting_auto_reconnect_desc, true),
                    switchRow("autoCarplay", R.string.v2_setting_auto_carplay, R.string.v2_setting_auto_carplay_desc, true),
                    switchRow("backHome", R.string.v2_setting_back_home, R.string.v2_setting_back_home_desc, true),
                    SettingRow(
                        id = "session",
                        titleRes = R.string.v2_setting_session,
                        kind = RowKind.VALUE,
                        valueRes = if (connected) R.string.v2_value_session_live else R.string.v2_value_none,
                    ),
                ),
            ),
        )
    }

    private fun soundGroups(): List<SettingsGroup> = listOf(
        SettingsGroup(
            titleRes = R.string.v2_group_volume,
            descriptionRes = R.string.v2_group_volume_desc,
            icon = V2Icon.Music,
            rows = listOf(
                sliderRow("volume", R.string.v2_setting_volume, 0.62f),
                switchRow("uiSound", R.string.v2_setting_ui_sound, R.string.v2_setting_ui_sound_desc, true),
                switchRow("bootSound", R.string.v2_setting_boot_sound, R.string.v2_setting_boot_sound_desc, false),
                switchRow("keySound", R.string.v2_setting_key_sound, R.string.v2_setting_key_sound_desc, false),
            ),
        ),
    )

    private fun systemGroups(): List<SettingsGroup> = listOf(
        SettingsGroup(
            titleRes = R.string.v2_group_system,
            descriptionRes = R.string.v2_group_system_desc,
            icon = V2Icon.Sliders,
            rows = listOf(
                segmentRow(
                    id = "lang",
                    title = R.string.v2_setting_lang,
                    selected = "zh",
                    options = listOf(
                        SegmentOption("zh", R.string.v2_value_lang_zh),
                        SegmentOption("en", R.string.v2_value_lang_en),
                    ),
                ),
                switchRow("h24", R.string.v2_setting_24h, R.string.v2_setting_24h_desc, true),
                SettingRow(
                    id = "deviceName",
                    titleRes = R.string.v2_setting_device_name,
                    kind = RowKind.VALUE,
                    chevron = true,
                ),
                valueRow("firmware", R.string.v2_setting_firmware, "v$versionName (build 308)", chevron = false),
                resValueRow(
                    "storage",
                    R.string.v2_setting_storage,
                    R.string.v2_value_storage,
                    chevron = false,
                ),
                SettingRow(
                    id = "advanced",
                    titleRes = R.string.v2_setting_advanced,
                    descriptionRes = R.string.v2_setting_advanced_desc,
                    kind = RowKind.ACTION,
                    chevron = true,
                ),
                SettingRow(
                    id = "reset",
                    titleRes = R.string.v2_setting_reset,
                    descriptionRes = R.string.v2_setting_reset_desc,
                    kind = RowKind.DANGER,
                    actionRes = R.string.v2_action_reset,
                ),
            ),
        ),
    )

    private fun row(id: String): SettingRow? =
        mutableSettings.value.groups.flatMap { it.rows }.firstOrNull { it.id == id }
}
