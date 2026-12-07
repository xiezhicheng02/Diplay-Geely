package com.shilapi.xcertplay.ui.shell

import com.shilapi.xcertplay.ui.shell.data.MockDiplayRepository
import com.shilapi.xcertplay.ui.shell.data.SettingsBackend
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