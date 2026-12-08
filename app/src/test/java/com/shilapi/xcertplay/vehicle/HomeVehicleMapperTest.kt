package com.shilapi.xcertplay.vehicle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeVehicleMapperTest {
    @Test
    fun emptyReadingsKeepTheCardUnavailable() {
        val vehicle = HomeVehicleMapper.map(emptyMap())
        assertFalse(vehicle.available)
        assertNull(vehicle.speedKmh)
        assertNull(vehicle.rpm)
        assertNull(vehicle.acOn)
        assertNull(vehicle.windowsOpen)
    }

    @Test
    fun normalisedValuesBecomeCardValues() {
        val vehicle = HomeVehicleMapper.map(
            mapOf(
                HomeVehicleMapper.FIELD_SPEED to 68.4,
                HomeVehicleMapper.FIELD_RPM to 1849.6,
                HomeVehicleMapper.FIELD_HVAC_STATUS to 3.0,
                HomeVehicleMapper.FIELD_CABIN_TEMPERATURE to 23.4,
                "WINDOW_FRONT_LEFT" to 0.0,
                "WINDOW_FRONT_RIGHT" to 1.0,
                "WINDOW_REAR_LEFT" to 0.0,
                "WINDOW_REAR_RIGHT" to 0.0,
            ),
            mapOf(HomeVehicleMapper.FIELD_SPEED to "km/h"),
        )
        assertTrue(vehicle.available)
        assertEquals(68, vehicle.speedKmh)
        assertEquals(1850, vehicle.rpm)
        assertEquals(true, vehicle.acOn)
        assertEquals(23, vehicle.cabinTemperatureC)
        assertEquals(1, vehicle.windowsOpen)
    }

    @Test
    fun meterPerSecondSpeedIsConverted() {
        val vehicle = HomeVehicleMapper.map(
            mapOf(HomeVehicleMapper.FIELD_SPEED to 10.0),
            mapOf(HomeVehicleMapper.FIELD_SPEED to "m/s"),
        )
        assertEquals(36, vehicle.speedKmh)
    }

    @Test
    fun zeroHvacStatusMeansAirConditioningOff() {
        val vehicle = HomeVehicleMapper.map(mapOf(HomeVehicleMapper.FIELD_HVAC_STATUS to 0.0))
        assertEquals(false, vehicle.acOn)
        // The HVAC status itself is a real reading, so the card has something to show.
        assertTrue(vehicle.available)
    }

    @Test
    fun allWindowsClosedCountsAsZeroOpen() {
        val vehicle = HomeVehicleMapper.map(
            mapOf(
                "WINDOW_FRONT_LEFT" to 0.0,
                "WINDOW_FRONT_RIGHT" to 0.0,
                "WINDOW_REAR_LEFT" to 0.0,
                "WINDOW_REAR_RIGHT" to 0.0,
            ),
        )
        assertEquals(0, vehicle.windowsOpen)
        assertTrue(vehicle.available)
    }

    @Test
    fun implausibleReadingsAreDropped() {
        val vehicle = HomeVehicleMapper.map(
            mapOf(
                HomeVehicleMapper.FIELD_SPEED to -5.0,
                HomeVehicleMapper.FIELD_RPM to Double.NaN,
                HomeVehicleMapper.FIELD_CABIN_TEMPERATURE to 999.0,
            ),
        )
        assertNull(vehicle.speedKmh)
        assertNull(vehicle.rpm)
        assertNull(vehicle.cabinTemperatureC)
        assertFalse(vehicle.available)
    }
}
