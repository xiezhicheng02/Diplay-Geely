package com.shilapi.xcertplay

import com.shilapi.xcertplay.cluster.music.ClusterMusicSettings
import com.shilapi.xcertplay.core.AirPlayPersistence
import com.shilapi.xcertplay.session.video.CarPlayPicture
import com.shilapi.xcertplay.ui.shell.data.SettingsBackend
import com.shilapi.xcertplay.ui.shell.model.RowKind
import com.shilapi.xcertplay.ui.shell.model.SettingRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The Display and System tabs must read and write the real preferences, not mock values. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class SettingsBackendDisplayTest {

    private val context get() = RuntimeEnvironment.getApplication()
    private lateinit var backend: SettingsBackend

    private fun row(id: String, kind: RowKind = RowKind.SLIDER) =
        SettingRow(id = id, titleRes = R.string.v2_setting_theme, kind = kind)

    @Before
    fun setUp() {
        backend = SettingsBackend(context)
    }

    @Test
    fun brightnessSlidersPersistPercentages() {
        backend.setProgress(SettingsBackend.ID_NIGHT_BRIGHT, 0.61f)
        backend.setProgress(SettingsBackend.ID_DAY_BRIGHT, 0.83f)

        assertEquals(61, AirPlayPersistence.loadNightBrightness(context))
        assertEquals(83, AirPlayPersistence.loadDayBrightness(context))
        assertEquals(0.61f, backend.overlay(row(SettingsBackend.ID_NIGHT_BRIGHT)).progress, 0.001f)
        assertEquals(0.83f, backend.overlay(row(SettingsBackend.ID_DAY_BRIGHT)).progress, 0.001f)
    }

    @Test
    fun contrastSliderWritesCarPlayPicture() {
        backend.setProgress(SettingsBackend.ID_CONTRAST, 0.55f)

        val prefs = CarPlayPicture.preferences(context)
        assertEquals(110, CarPlayPicture.value(prefs, CarPlayPicture.CONTRAST))
        assertEquals(0.55f, backend.overlay(row(SettingsBackend.ID_CONTRAST)).progress, 0.001f)
    }

    @Test
    fun temperatureMapsToCarPlayWarmth() {
        backend.setSegment(SettingsBackend.ID_TEMP, "warm")
        assertEquals(40, CarPlayPicture.value(CarPlayPicture.preferences(context), CarPlayPicture.WARMTH))
        assertEquals("warm", backend.overlay(row(SettingsBackend.ID_TEMP, RowKind.SEGMENT)).segmentValue)

        backend.setSegment(SettingsBackend.ID_TEMP, "cool")
        assertEquals(-40, CarPlayPicture.value(CarPlayPicture.preferences(context), CarPlayPicture.WARMTH))
        assertEquals("cool", backend.overlay(row(SettingsBackend.ID_TEMP, RowKind.SEGMENT)).segmentValue)
    }

    @Test
    fun orientationSleepAndClockPersist() {
        backend.setSegment(SettingsBackend.ID_ORIENTATION, "landscape")
        backend.setSegment(SettingsBackend.ID_SLEEP, "10")
        backend.setChecked(SettingsBackend.ID_H24, false)

        assertEquals("landscape", AirPlayPersistence.loadUiOrientation(context))
        assertEquals(10, AirPlayPersistence.loadScreenSleepMinutes(context))
        assertFalse(AirPlayPersistence.loadClock24h(context))
        assertFalse(backend.overlay(row(SettingsBackend.ID_H24, RowKind.SWITCH)).checked)
    }

    @Test
    fun deviceNameWritesAndShowsFallback() {
        assertTrue(backend.setValue(SettingsBackend.ID_DEVICE_NAME, "Boyue L"))
        assertEquals("Boyue L", AirPlayPersistence.loadDeviceName(context))
        assertEquals("Boyue L", backend.overlay(row(SettingsBackend.ID_DEVICE_NAME, RowKind.VALUE)).value)

        AirPlayPersistence.saveDeviceName(context, "")
        assertTrue(backend.overlay(row(SettingsBackend.ID_DEVICE_NAME, RowKind.VALUE)).value.isNotBlank())
    }

    @Test
    fun musicCardSwitchPersists() {
        backend.setChecked(SettingsBackend.ID_DASH_MUSIC, true)

        assertTrue(ClusterMusicSettings.enabled(context))
        assertTrue(backend.overlay(row(SettingsBackend.ID_DASH_MUSIC, RowKind.SWITCH)).checked)
    }

    @Test
    fun storageTextIsReal() {
        val storage = backend.overlay(row(SettingsBackend.ID_STORAGE, RowKind.VALUE)).value
        assertTrue(storage.contains("GB"))
    }

    @Test
    fun factoryResetClearsLocalPreferences() {
        backend.setProgress(SettingsBackend.ID_NIGHT_BRIGHT, 0.2f)
        backend.setChecked(SettingsBackend.ID_DASH_MUSIC, true)
        backend.setValue(SettingsBackend.ID_DEVICE_NAME, "Temporary")

        backend.resetAll()

        assertEquals(38, AirPlayPersistence.loadNightBrightness(context))
        assertFalse(ClusterMusicSettings.enabled(context))
        assertTrue(AirPlayPersistence.loadDeviceName(context).isBlank())
    }
}
