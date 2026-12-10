package com.shilapi.xcertplay

import com.shilapi.xcertplay.connection.DiPlayPreferences
import com.shilapi.xcertplay.core.AirPlayPersistence
import com.shilapi.xcertplay.core.AppAppearance
import com.shilapi.xcertplay.ui.shell.data.MockDiplayRepository
import com.shilapi.xcertplay.ui.shell.data.SettingsBackend
import com.shilapi.xcertplay.ui.shell.model.SettingsTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SettingsPersistenceTest {
    private val context get() = RuntimeEnvironment.getApplication()

    private fun rows(repository: MockDiplayRepository, tab: SettingsTab): Map<String, com.shilapi.xcertplay.ui.shell.model.SettingRow> {
        repository.selectTab(tab)
        return repository.settings.value.groups.flatMap { it.rows }.associateBy { it.id }
    }

    @Test
    fun hotspotCredentialsAndSwitchesSurviveAReload() {
        AirPlayPersistence.saveManualHotspotSsid(context, "Garage-5G")
        AirPlayPersistence.saveManualHotspotPassphrase(context, "secret-123")
        AirPlayPersistence.saveBackHome(context, false)
        AirPlayPersistence.saveMediaVolumePercent(context, 35)
        AirPlayPersistence.saveUiSound(context, false)
        AirPlayPersistence.saveBootSound(context, true)
        AirPlayPersistence.saveKeySound(context, true)
        AirPlayPersistence.saveWifiDirectEnabled(context, false)

        assertEquals("Garage-5G", AirPlayPersistence.loadManualHotspotSsid(context))
        assertEquals("secret-123", AirPlayPersistence.loadManualHotspotPassphrase(context))
        assertFalse(AirPlayPersistence.loadBackHome(context))
        assertEquals(35, AirPlayPersistence.loadMediaVolumePercent(context))
        assertFalse(AirPlayPersistence.loadUiSound(context))
        assertTrue(AirPlayPersistence.loadBootSound(context))
        assertTrue(AirPlayPersistence.loadKeySound(context))
        assertFalse(AirPlayPersistence.loadWifiDirectEnabled(context))
    }

    @Test
    fun backendWritesEveryNewCategoryToPreferences() {
        val backend = SettingsBackend(context)
        backend.setValue(SettingsBackend.ID_SSID, "  CarHotspot  ")
        backend.setValue(SettingsBackend.ID_HOTSPOT_PASSWORD, "pass-1234")
        backend.setChecked(SettingsBackend.ID_BACK_HOME, false)
        backend.setProgress(SettingsBackend.ID_VOLUME, 0.42f)
        backend.setChecked(SettingsBackend.ID_UI_SOUND, false)
        backend.setChecked(SettingsBackend.ID_BOOT_SOUND, true)
        backend.setChecked(SettingsBackend.ID_KEY_SOUND, true)
        backend.setChecked(SettingsBackend.ID_P2P, false)
        backend.setChecked(SettingsBackend.ID_AUTO_CONNECT, true)
        backend.setSegment(SettingsBackend.ID_THEME, "light")

        assertEquals("CarHotspot", AirPlayPersistence.loadManualHotspotSsid(context))
        assertEquals("pass-1234", AirPlayPersistence.loadManualHotspotPassphrase(context))
        assertFalse(AirPlayPersistence.loadBackHome(context))
        assertEquals(42, AirPlayPersistence.loadMediaVolumePercent(context))
        assertFalse(AirPlayPersistence.loadUiSound(context))
        assertTrue(AirPlayPersistence.loadBootSound(context))
        assertTrue(AirPlayPersistence.loadKeySound(context))
        assertFalse(AirPlayPersistence.loadWifiDirectEnabled(context))
        assertTrue(DiPlayPreferences.autoConnect(context))
        assertEquals(AppAppearance.LIGHT, AirPlayPersistence.loadAppAppearance(context))
    }

    @Test
    fun repositoryShowsPersistedValuesAfterAReload() {
        val backend = SettingsBackend(context)
        backend.setChecked(SettingsBackend.ID_AUTO_CONNECT, true)
        backend.setProgress(SettingsBackend.ID_VOLUME, 0.33f)
        backend.setValue(SettingsBackend.ID_SSID, "CarHotspot")

        val repository = MockDiplayRepository(versionName = "1.2.0", backend = SettingsBackend(context))

        assertTrue(rows(repository, SettingsTab.BLUETOOTH).getValue("autoConnect").checked)
        assertTrue(rows(repository, SettingsTab.CONNECTION).getValue("autoReconnect").checked)
        assertEquals(0.33f, rows(repository, SettingsTab.SOUND).getValue("volume").progress, 0.001f)
        assertEquals("CarHotspot", rows(repository, SettingsTab.NETWORK).getValue("ssid").value)
    }

    @Test
    fun autoConnectSwitchStaysInSyncWithTheConnectionTab() {
        DiPlayPreferences.saveAutoConnect(context, true)
        val repository = MockDiplayRepository(versionName = "1.2.0", backend = SettingsBackend(context))
        assertTrue(rows(repository, SettingsTab.BLUETOOTH).getValue("autoConnect").checked)

        repository.toggle(SettingsBackend.ID_AUTO_CONNECT)

        assertFalse(rows(repository, SettingsTab.BLUETOOTH).getValue("autoConnect").checked)
        assertFalse(rows(repository, SettingsTab.CONNECTION).getValue("autoReconnect").checked)
        assertFalse(repository.home.value.autoReconnect)
        assertFalse(DiPlayPreferences.autoConnect(context))
    }

    @Test
    fun hotspotFieldsAreEditableAndStored() {
        val repository = MockDiplayRepository(versionName = "1.2.0", backend = SettingsBackend(context))

        repository.setValueSetting(SettingsBackend.ID_SSID, "MyCar-5G")
        repository.setValueSetting(SettingsBackend.ID_HOTSPOT_PASSWORD, "abcdefgh")

        assertEquals("MyCar-5G", AirPlayPersistence.loadManualHotspotSsid(context))
        assertEquals("abcdefgh", AirPlayPersistence.loadManualHotspotPassphrase(context))
        assertEquals("MyCar-5G", repository.home.value.hotspotSsid)
        assertEquals("••••••", rows(repository, SettingsTab.NETWORK).getValue("hotspotPwd").value)
    }
}