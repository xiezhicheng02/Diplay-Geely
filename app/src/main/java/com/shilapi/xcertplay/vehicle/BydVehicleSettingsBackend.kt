package com.shilapi.xcertplay.vehicle

import android.content.Context
import com.shilapi.xcertplay.engine.hud.BydAdbAccess
import com.shilapi.xcertplay.engine.hud.BydVehicleCapabilityProbe
import com.shilapi.xcertplay.engine.hud.BydVehicleProbeOutcome

/** Test seam for the blocking ADB work launched by the host settings page. */
interface BydVehicleSettingsBackend {
    fun check(context: Context, mayAsk: Boolean): BydAdbAccess.Status
    fun checkState(context: Context, mayAsk: Boolean): BydAdbAccess.State
    fun probe(context: Context, persist: Boolean): BydVehicleProbeOutcome
    fun execute(name: String, block: () -> Unit)
}

object AndroidBydVehicleSettingsBackend : BydVehicleSettingsBackend {
    override fun check(context: Context, mayAsk: Boolean) = BydAdbAccess.check(context, mayAsk)

    override fun checkState(context: Context, mayAsk: Boolean) = BydAdbAccess.checkState(context, mayAsk)

    override fun probe(context: Context, persist: Boolean) =
        BydVehicleCapabilityProbe.probe(context, persist)

    override fun execute(name: String, block: () -> Unit) {
        Thread(block, name).start()
    }
}

/** Replaced only by Robolectric tests; production always uses [AndroidBydVehicleSettingsBackend]. */
object BydVehicleSettingsBackendProvider {
    @Volatile var current: BydVehicleSettingsBackend = AndroidBydVehicleSettingsBackend

    fun reset() {
        current = AndroidBydVehicleSettingsBackend
    }
}
