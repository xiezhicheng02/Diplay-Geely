package com.shilapi.xcertplay

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class JapaneseTranslationsTest {
    private val placeholder = Regex("%(?:\\d+\\$)?[dsf]")

    @Test fun everyEnglishStringHasAJapaneseTranslationWithMatchingArguments() {
        val english = load("values")
        val japanese = load("values-ja")
        assertEquals("Japanese resource keys", english.keys, japanese.keys)
        for ((name, source) in english) {
            assertEquals(name, placeholders(source), placeholders(japanese.getValue(name)))
        }
    }

    private fun placeholders(value: String) = placeholder.findAll(value).map { it.value }.toList().sorted()

    private fun load(locale: String): Map<String, String> {
        // Strings live in the host and protocol modules; the app module only carries app_name.
        // Merge like the resource merger: protocol first, host wins on a duplicate key.
        val result = mutableMapOf<String, String>()
        for (root in listOf(File("../protocol/src/main/res"), File("../host/src/main/res"))) {
            val files = root.resolve(locale).listFiles { file -> file.extension == "xml" }?.sortedBy { it.name }
                ?: continue
            for (file in files) {
                val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
                val nodes = document.getElementsByTagName("string")
                for (index in 0 until nodes.length) {
                    val node = nodes.item(index)
                    result[node.attributes.getNamedItem("name").nodeValue] = node.textContent
                }
            }
        }
        check(result.isNotEmpty()) { "Missing locale resources: $locale" }
        return result
    }
}
