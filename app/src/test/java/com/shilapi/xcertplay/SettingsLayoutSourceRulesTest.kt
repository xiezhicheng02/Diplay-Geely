package com.shilapi.xcertplay

import com.shilapi.xcertplay.ui.carplay.CarPlayHostActivity
import com.shilapi.xcertplay.ui.settings.DiPlayActivity
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

/** Source scan for the "Settings layout" rules in AGENTS.md. */
class SettingsLayoutSourceRulesTest {
    private val sources = File("src/main/java/com/shilapi/xcertplay/ui")
        .walkTopDown()
        .filter { it.isFile && it.extension == "kt" }
        .toList()

    @Test fun blockGapsUseTheNamedConstant() {
        val literal = Regex("""(bottom|top)Margin = dp\((16|18|20)\)""")
        assertEquals(emptyList<String>(), hits(sources.first { it.name == "DiPlayActivity.kt" }, literal))
    }

    @Test fun sizesAreNotPixelConstants() {
        val pixelConstant = Regex("""\b[A-Z][A-Z0-9_]*_PX\b""")
        // CarPlayHostActivity keeps the legacy dp constants it was moved with from host.
        assertEquals(emptyList<String>(), sources.filterNot { it.name == "CarPlayHostActivity.kt" }
            .flatMap { hits(it, pixelConstant) })
    }

    private fun hits(file: File, pattern: Regex) = file.readLines().withIndex()
        .filter { pattern.containsMatchIn(it.value) }
        .map { "${file.name}:${it.index + 1}: ${it.value.trim()}" }
}
