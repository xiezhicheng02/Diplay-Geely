package com.shilapi.xcertplay

import com.shilapi.xcertplay.ui.shell.data.DiplayRepository
import com.shilapi.xcertplay.ui.shell.data.MockDiplayRepository
import com.shilapi.xcertplay.ui.shell.data.WizardBackend
import com.shilapi.xcertplay.ui.shell.model.WizardStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

/**
 * The pairing wizard must show the head unit's real bonds and never fall back to the sample list
 * once a [WizardBackend] is attached.
 */
class WizardDeviceListTest {

    private fun backend(
        bonded: List<WizardBackend.BondedPhone>,
        permission: Boolean = true,
        enabled: Boolean = true,
    ): WizardBackend = mock(WizardBackend::class.java).also {
        `when`(it.bondedPhones()).thenReturn(bonded)
        `when`(it.hasBluetoothPermission()).thenReturn(permission)
        `when`(it.bluetoothEnabled()).thenReturn(enabled)
    }

    private fun repository(backend: WizardBackend) =
        MockDiplayRepository(wizardBackend = backend) as DiplayRepository

    @Test
    fun realBackendWithNoBondsShowsAnEmptyList() {
        val repository = repository(backend(emptyList()))
        repository.startWirelessWizard()

        val state = repository.wizard.value
        assertTrue(state.visible)
        assertEquals(WizardStep.DEVICE, state.step)
        assertTrue(state.bluetoothPermission)
        assertTrue(state.bluetoothEnabled)
        assertTrue("must not invent phones on device", state.devices.isEmpty())
    }

    @Test
    fun realBondsAreListedWithTheNearestFirst() {
        val repository = repository(
            backend(
                listOf(
                    WizardBackend.BondedPhone("xiezciPhone", "78:FB:D8:BB:E6:70"),
                    WizardBackend.BondedPhone("Car Kit", "11:22:33:44:55:66"),
                ),
            ),
        )
        repository.startWirelessWizard()

        val devices = repository.wizard.value.devices
        assertEquals(listOf("xiezciPhone", "Car Kit"), devices.map { it.name })
        assertTrue(devices.first().last)
        assertFalse(devices.last().last)
    }

    @Test
    fun permissionAndRadioStateReachTheWizard() {
        val repository = repository(backend(emptyList(), permission = false, enabled = false))
        repository.startWirelessWizard()

        val state = repository.wizard.value
        assertFalse(state.bluetoothPermission)
        assertFalse(state.bluetoothEnabled)
    }

    @Test
    fun refreshReReadsBondsWhileTheWizardIsOpen() {
        val backend = mock(WizardBackend::class.java)
        // The repository reads the bonds once in its constructor, once when the wizard opens and
        // once more on refresh, so the sample list appears only after the explicit refresh.
        `when`(backend.bondedPhones())
            .thenReturn(emptyList())
            .thenReturn(emptyList())
            .thenReturn(listOf(WizardBackend.BondedPhone("xiezciPhone", "78:FB:D8:BB:E6:70")))
        `when`(backend.hasBluetoothPermission()).thenReturn(true)
        `when`(backend.bluetoothEnabled()).thenReturn(true)
        val repository = repository(backend)

        repository.startWirelessWizard()
        assertTrue(repository.wizard.value.devices.isEmpty())

        repository.refreshWizardDevices()
        assertEquals(listOf("xiezciPhone"), repository.wizard.value.devices.map { it.name })
    }
}
