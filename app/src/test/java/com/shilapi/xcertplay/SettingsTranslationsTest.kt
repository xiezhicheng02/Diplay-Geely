package com.shilapi.xcertplay

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * The v2 settings copy lives in `strings_v2.xml` (`v2_setting_*` keys) and ships in the locales that
 * provide that file. The legacy `settings_*` strings belong to the pages that are being removed.
 */
class SettingsTranslationsTest {
    private val res = File("src/main/res")
    private val translation = File("src/main/res/values/strings_v2.xml")
    private val placeholder = Regex("%\\d+\\$[sd]")

    @Test fun everyV2SettingsStringIsTranslatedWithTheSamePlaceholders() {
        val base = strings(translation).filterKeys { it.startsWith("v2_setting_") }
        val locales = res.listFiles { file -> file.isDirectory && File(file, "strings_v2.xml").isFile }!!
        assertEquals(true, locales.isNotEmpty())
        for (locale in locales) {
            if (locale.name == "values") continue
            val translated = strings(File(locale, "strings_v2.xml"))
            assertEquals(locale.name, emptySet<String>(), base.keys - translated.keys)
            for ((name, text) in base) {
                assertEquals("${locale.name}/$name", placeholders(text), placeholders(translated.getValue(name)))
            }
        }
    }

    private fun placeholders(text: String) = placeholder.findAll(text).map { it.value }.toSet()

    private fun strings(file: File): Map<String, String> =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).getElementsByTagName("string")
            .let { nodes -> (0 until nodes.length).map { nodes.item(it) }
                .map { it.attributes.getNamedItem("name").nodeValue to it.textContent } }
            .toMap()
}
