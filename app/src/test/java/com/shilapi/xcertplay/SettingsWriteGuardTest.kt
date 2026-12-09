package com.shilapi.xcertplay

import com.shilapi.xcertplay.ui.shell.data.MockDiplayRepository
import com.shilapi.xcertplay.ui.shell.data.SettingsBackend
import com.shilapi.xcertplay.ui.shell.model.SettingsTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.mockito.Answers
import org.mockito.Mockito.mock
import org.mockito.invocation.InvocationOnMock

/**
 * The shell used to update a row before the real store was asked to persist it, so a row could look
 * saved while nothing reached the preferences. The repository now writes first and only mirrors the
 * new value after a successful write, reporting the row when the store refuses it.
 */
class SettingsWriteGuardTest {

    @Test
    fun aRefusedWriteKeepsTheRowAndReportsIt() {
        // SettingsBackend is a final class; Mockito's default answer lets us keep the real read
        // methods harmless while making the dashMusic write fail.
        val store = mock(SettingsBackend::class.java) { invocation: InvocationOnMock ->
            when (invocation.method.name) {
                "overlay" -> invocation.arguments[0]
                "showVehicleCard", "clock24h" -> true
                "hotspotSsid" -> ""
                "hotspotBandLabel" -> "5GHz"
                "setChecked" -> false
                else -> Answers.RETURNS_DEFAULTS.answer(invocation)
            }
        }

        val repository = MockDiplayRepository(backend = store)
        repository.openSettings(SettingsTab.DISPLAY)

        val before = repository.settings.value.groups
            .flatMap { group -> group.rows }
            .first { row -> row.id == "dashMusic" }
        assertFalse("dashMusic starts off", before.checked)

        repository.toggle("dashMusic")

        val after = repository.settings.value.groups
            .flatMap { group -> group.rows }
            .first { row -> row.id == "dashMusic" }
        assertFalse("a refused write must not flip the row", after.checked)
        assertEquals(
            "the refused row is reported once",
            R.string.v2_setting_not_saved,
            repository.notices.replayCache.firstOrNull(),
        )
    }
}
