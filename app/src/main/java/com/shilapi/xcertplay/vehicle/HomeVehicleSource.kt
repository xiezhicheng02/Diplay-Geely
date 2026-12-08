// Bridges the shared projection vehicle poller to the home card.
package com.shilapi.xcertplay.vehicle

import android.content.Context
import com.shilapi.xcertplay.cluster.hud.ProjectionVehicleFrame
import com.shilapi.xcertplay.cluster.hud.ProjectionVehicleReader
import java.io.Closeable

/**
 * Fans the bridge's one-second readings out to the home card.
 *
 * Binding the bridge and polling properties is shared with the HUD and the projection editor
 * through [ProjectionVehicleReader]; this class only maps the fields and keeps the listener list.
 * Without the bridge every field is missing, so the card keeps its empty state instead of zeros.
 */
class HomeVehicleSource(context: Context) : Closeable {
    private val app = context.applicationContext
    private val listeners = LinkedHashSet<(HomeVehicle) -> Unit>()
    private var reader: ProjectionVehicleReader? = null
    private var last: HomeVehicle = HomeVehicle()

    fun start(listener: (HomeVehicle) -> Unit) {
        synchronized(this) {
            listeners += listener
            if (reader == null) {
                last = HomeVehicle()
                reader = ProjectionVehicleReader(app) { frame -> dispatch(frame) }
            }
        }
        listener(last)
    }

    fun stop(listener: (HomeVehicle) -> Unit) {
        synchronized(this) {
            listeners -= listener
            if (listeners.isEmpty()) {
                reader?.close()
                reader = null
            }
        }
    }

    private fun dispatch(frame: ProjectionVehicleFrame) {
        val values = LinkedHashMap<String, Double>()
        val units = LinkedHashMap<String, String>()
        for (name in HomeVehicleMapper.FIELDS) {
            val reading = frame.value(name) ?: continue
            values[name] = reading.number
            units[name] = reading.unit
        }
        val vehicle = HomeVehicleMapper.map(values, units)
        synchronized(this) {
            last = vehicle
            listeners.toList().forEach { it(vehicle) }
        }
    }

    override fun close() {
        synchronized(this) {
            listeners.clear()
            reader?.close()
            reader = null
        }
    }
}
