package com.shilapi.xcertplay

import com.shilapi.xcertplay.ui.shell.data.MockDiplayRepository
import com.shilapi.xcertplay.ui.shell.model.RowKind
import com.shilapi.xcertplay.ui.shell.model.SettingsTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The redesigned shell keeps tools that are not daily driver settings on a separate Advanced page.
 * The System tab has to expose a clickable entry for it (before the factory reset row), otherwise
 * those tools would only be reachable from the legacy activity.
 */
class AdvancedSettingsEntryTest {

    @Test
    fun systemTabExposesTheAdvancedEntryAboveFactoryReset() {
        val repository = MockDiplayRepository()
        repository.openSettings(SettingsTab.SYSTEM)

        val rows = repository.settings.value.groups.flatMap { it.rows }
        val advanced = rows.firstOrNull { it.id == "advanced" }
        assertNotNull("System tab is missing the Advanced entry", advanced)
        assertEquals(RowKind.ACTION, advanced!!.kind)
        assertTrue("The Advanced entry has to show the chevron affordance", advanced.chevron)

        val ids = rows.map { it.id }
        assertTrue(
            "Advanced is a tool entry and must not sit below the factory reset danger row",
            ids.indexOf("advanced") < ids.indexOf("reset"),
        )
    }
}
