package com.shilapi.xcertplay.ui.v2

import com.shilapi.xcertplay.ui.v2.data.MockDiplayRepository
import com.shilapi.xcertplay.ui.v2.data.SettingsBackend
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleCardVisibilityTest {
    @Test
    fun displaySettingControlsTheHomeVehicleCard() {
        val repository = MockDiplayRepository()

        assertTrue(repository.home.value.showVehicle)

        repository.toggle(SettingsBackend.ID_SHOW_CAR)
        assertFalse(repository.home.value.showVehicle)

        repository.toggle(SettingsBackend.ID_SHOW_CAR)
        assertTrue(repository.home.value.showVehicle)
    }
}