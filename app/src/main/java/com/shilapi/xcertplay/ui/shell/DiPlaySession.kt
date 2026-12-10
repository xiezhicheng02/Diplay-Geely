package com.shilapi.xcertplay.ui.shell

import com.shilapi.xcertplay.ui.settings.DiPlayActivity
import android.app.Activity
import android.content.Intent
import com.shilapi.xcertplay.core.AirPlayPersistence
import com.shilapi.xcertplay.session.core.CarPlayBackgroundSession
import com.shilapi.xcertplay.ui.nav.CarPlayScreen
import com.shilapi.xcertplay.connection.DiPlayBootstrap
import com.shilapi.xcertplay.session.core.OwnScreenStart
import com.shilapi.xcertplay.engine.orchestration.WirelessHotspotMode

/**
 * Phase C bridge between the Compose shell and the real CarPlay session.
 *
 * The guards mirror [com.shilapi.xcertplay.ui.settings.DiPlayActivity.connect]: load the CarPlay
 * authentication bundle, refuse a manual hotspot without credentials, then remember the transport
 * and open the CarPlay screen. Prompts that still belong to the legacy pages (the BYD hotspot
 * dialog, the phone picker, the notification request) move here in later slices.
 */
object DiPlaySession {

    /** Why a connect attempt could not open the CarPlay screen. */
    sealed interface Outcome {
        data class Started(val wireless: Boolean) : Outcome
        data object Authentication : Outcome
        data object HotspotDetails : Outcome
    }

    fun start(activity: Activity, wireless: Boolean): Outcome {
        val authentication = runCatching {
            DiPlayBootstrap.ensure(activity, AirPlayPersistence.loadMfiTarget(activity))
        }.exceptionOrNull()
        if (authentication != null) return Outcome.Authentication

        if (wireless &&
            AirPlayPersistence.loadWirelessHotspotMode(activity) == WirelessHotspotMode.MANUAL
        ) {
            val ssid = AirPlayPersistence.loadManualHotspotSsid(activity)
            val passphrase = AirPlayPersistence.loadManualHotspotPassphrase(activity)
            if (ssid.isBlank() || passphrase.isBlank()) return Outcome.HotspotDetails
        }

        AirPlayPersistence.saveWirelessEnabled(activity, wireless)
        if (wireless) AirPlayPersistence.saveWirelessPairingSaved(activity, true)
        open(activity)
        return Outcome.Started(wireless)
    }

    /**
     * Brings a CarPlay session that is already running back to the front without restarting it.
     *
     * The host screen adopts a live background session in its own onCreate, so starting it again is
     * enough to show the video; the session itself is untouched. Returns false when no session is
     * running, so the caller can fall back to [start].
     */
    fun reopen(activity: Activity): Boolean {
        if (!CarPlayBackgroundSession.hasSession() && !CarPlayBackgroundSession.active) return false
        val screen = CarPlayScreen.current()
        val intent = if (screen != null) {
            Intent(activity, screen.javaClass)
        } else {
            CarPlayScreen.intent(activity)
        }
        OwnScreenStart.start(activity, intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT))
        return true
    }

    /** True once a wireless pairing completed, so the card can reconnect without the wizard. */
    fun hasSavedWirelessPairing(activity: Activity): Boolean =
        AirPlayPersistence.loadWirelessPairingSaved(activity)

    /** Stops the session in the background; [onStopped] runs on the main thread. */
    fun stop(activity: Activity, onStopped: () -> Unit) {
        if (!CarPlayBackgroundSession.hasSession()) {
            onStopped()
            return
        }
        CarPlayBackgroundSession.stop { activity.runOnUiThread(onStopped) }
    }

    private fun open(activity: Activity) {
        val launch = {
            OwnScreenStart.start(
                activity,
                CarPlayScreen.intent(activity).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT),
            )
            Unit
        }
        if (CarPlayBackgroundSession.hasSession()) {
            CarPlayBackgroundSession.stop { activity.runOnUiThread(launch) }
        } else {
            launch()
        }
    }
}
