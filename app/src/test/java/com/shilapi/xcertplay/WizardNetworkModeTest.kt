package com.shilapi.xcertplay

import android.content.Context
import com.shilapi.xcertplay.engine.orchestration.WirelessHotspotMode
import com.shilapi.xcertplay.ui.shell.data.WizardBackend
import com.shilapi.xcertplay.ui.shell.model.NetworkChoice
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28, 33], manifest = Config.NONE)
class WizardNetworkModeTest {

    private val context: Context = RuntimeEnvironment.getApplication()

    @Test
    fun carHotspotStartsWithAnAppOwnedHotspot() {
        WizardBackend(context).saveNetwork(NetworkChoice.HOTSPOT)

        assertEquals(WirelessHotspotMode.LOCAL_ONLY_HOTSPOT, savedMode())
    }

    @Test
    fun directWifiUsesTheP2pGroup() {
        WizardBackend(context).saveNetwork(NetworkChoice.DIRECT)

        assertEquals(WirelessHotspotMode.WIFI_P2P, savedMode())
    }

    /** Reads the same preference AirPlayPersistence writes, without depending on its classpath. */
    private fun savedMode(): WirelessHotspotMode {
        val stored = context.getSharedPreferences("xcertplay_airplay", Context.MODE_PRIVATE)
            .getString("wireless_hotspot_mode", null)
        return WirelessHotspotMode.entries.first { it.name == stored }
    }
}
