package com.shilapi.xcertplay

import com.shilapi.xcertplay.connection.DiPlayPreferences
import com.shilapi.xcertplay.core.AirPlayPersistence
import com.shilapi.xcertplay.ui.shell.data.MockDiplayRepository
import com.shilapi.xcertplay.ui.shell.data.SettingsBackend
import com.shilapi.xcertplay.ui.shell.model.ConnectionKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The wireless card must remember the phone and transport of the first pairing. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class SavedWirelessPairingTest {

    private val context get() = RuntimeEnvironment.getApplication()

    @Test
    fun pairingMarkerStartsEmptyAndSurvivesSaving() {
        assertFalse(AirPlayPersistence.loadWirelessPairingSaved(context))
        AirPlayPersistence.saveWirelessPairingSaved(context, true)
        assertTrue(AirPlayPersistence.loadWirelessPairingSaved(context))
    }

    @Test
    fun savedPhoneFeedsTheHomeCard() {
        assertNull(SettingsBackend(context).savedPhoneName())

        DiPlayPreferences.savePhone(context, "AA:BB:CC:DD:EE:FF", "xiezciPhone")

        assertEquals("xiezciPhone", SettingsBackend(context).savedPhoneName())
        val repository = MockDiplayRepository(backend = SettingsBackend(context))
        assertEquals("xiezciPhone", repository.home.value.lastPhone)
    }

    @Test
    fun disconnectingKeepsThePhoneAsLastUsed() {
        val repository = MockDiplayRepository()
        repository.connect(ConnectionKind.WIRELESS)
        repository.completeConnection(ConnectionKind.WIRELESS)
        repository.disconnect()

        assertEquals("iPhone 15 Pro", repository.home.value.lastPhone)
        assertFalse(repository.home.value.connected)
    }
}
