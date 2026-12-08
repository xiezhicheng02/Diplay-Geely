// Live vehicle readings for the home "车辆信息" card.
package com.shilapi.xcertplay.vehicle

import kotlin.math.roundToInt

/** Values the driver sees on the home card; null means the bridge did not return that field. */
data class HomeVehicle(
    val speedKmh: Int? = null,
    val rpm: Int? = null,
    val acOn: Boolean? = null,
    val cabinTemperatureC: Int? = null,
    val windowsOpen: Int? = null,
) {
    /** The card keeps its empty state until at least one of these readings arrives. */
    val available: Boolean
        get() = speedKmh != null || rpm != null || acOn != null || windowsOpen != null
}

/**
 * Converts the bridge's normalized readings into the card values.
 *
 * Pure (no Android types) so the mapping can be unit tested without a head unit. Window encoding
 * is the GD one: 1 = open, 0 = closed (`GD_WINDOW_OPEN` in the FX11 table). The HVAC status is a
 * raw firmware code; zero means off on the vehicles probed so far, any other code is treated as on
 * until the car run confirms the remaining values.
 */
object HomeVehicleMapper {
    const val FIELD_SPEED = "SPEED"
    const val FIELD_RPM = "RPM"
    const val FIELD_HVAC_STATUS = "TEMPERATURE_STATUS"
    const val FIELD_CABIN_TEMPERATURE = "CABIN_TEMPERATURE"
    val WINDOW_FIELDS = listOf(
        "WINDOW_FRONT_LEFT", "WINDOW_FRONT_RIGHT", "WINDOW_REAR_LEFT", "WINDOW_REAR_RIGHT",
    )

    /** Every field the card consumes; the projection reader polls this list in one batch. */
    val FIELDS: List<String> = listOf(
        FIELD_SPEED, FIELD_RPM, FIELD_HVAC_STATUS, FIELD_CABIN_TEMPERATURE,
    ) + WINDOW_FIELDS

    fun map(values: Map<String, Double>, units: Map<String, String> = emptyMap()): HomeVehicle {
        val speed = values[FIELD_SPEED]
            ?.let { raw ->
                if (units[FIELD_SPEED].orEmpty().lowercase().contains("m/s")) raw * 3.6 else raw
            }
            ?.takeIf { it.isFinite() && it >= 0.0 }
            ?.roundToInt()
        val rpm = values[FIELD_RPM]?.takeIf { it.isFinite() && it >= 0.0 }?.roundToInt()
        val hvacStatus = values[FIELD_HVAC_STATUS]?.takeIf { it.isFinite() }
        val acOn = hvacStatus?.let { it >= 0.5 }
        val cabinTemperature = values[FIELD_CABIN_TEMPERATURE]
            ?.takeIf { it.isFinite() && it > -50.0 && it < 80.0 }
            ?.roundToInt()
        val windows = WINDOW_FIELDS.mapNotNull { values[it]?.takeIf { value -> value.isFinite() } }
        val windowsOpen = if (windows.isEmpty()) null else windows.count { it >= 0.5 }
        return HomeVehicle(
            speedKmh = speed,
            rpm = rpm,
            acOn = acOn,
            cabinTemperatureC = cabinTemperature,
            windowsOpen = windowsOpen,
        )
    }
}
