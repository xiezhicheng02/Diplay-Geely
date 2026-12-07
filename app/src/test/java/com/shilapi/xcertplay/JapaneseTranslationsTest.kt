package com.shilapi.xcertplay

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * The engine module owns the protocol strings that ship in every locale. The merged app resources
 * still carry the legacy app/host pages, whose translations are incomplete and will disappear with
 * those pages, so only the engine resources are enforced here.
 */
class JapaneseTranslationsTest {
    private val placeholder = Regex("%(?:\\d+\\$)?[dsf]")

    @Test fun everyEnglishStringHasAJapaneseTranslationWithMatchingArguments() {
        val root = File("../engine/src/main/res")
        val english = load(root, "values")
        val japanese = load(root, "values-ja")
        assertEquals("Japanese resource keys", english.keys, japanese.keys)
        for ((name, source) in english) {
            assertEquals(name, placeholders(source), placeholders(japanese.getValue(name)))
        }
    }

    private fun placeholders(value: String) = placeholder.findAll(value).map { it.value }.toList().sorted()

    private fun load(root: File, locale: String): Map<String, String> {
        val files = root.resolve(locale).listFiles { file -> file.extension == "xml" }?.sortedBy { it.name }
            ?: error("Missing locale resources: ${root.name}/$locale")
        val result = mutableMapOf<String, String>()
        for (file in files) {
            val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).getElementsByTagName("string")
            for (index in 0 until nodes.length) {
                val node = nodes.item(index)
                result[node.attributes.getNamedItem("name").nodeValue] = node.textContent
            }
        }
        return result
    }
}
