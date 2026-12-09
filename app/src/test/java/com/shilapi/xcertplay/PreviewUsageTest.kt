package com.shilapi.xcertplay

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Android Studio renders a @Preview by calling the function with no arguments, so every parameter
 * must have a default value (or use @PreviewParameter). A preview annotation on a real composable
 * such as V2Theme(...) makes the whole preview surface red in the IDE while Gradle still builds,
 * which is easy to miss in CI. Keep the gallery in debug/V2Previews.kt and fail loudly here.
 */
class PreviewUsageTest {

    @Test
    fun everyPreviewFunctionCanBeCalledWithoutArguments() {
        val offenders = mutableListOf<String>()
        listOf("src/main/java", "src/debug/java").forEach { root ->
            File(root).walkTopDown()
                .filter { it.isFile && it.extension == "kt" }
                .forEach { file -> offenders += inspect(file) }
        }
        assertTrue(
            "Preview functions with non-default parameters:\n" + offenders.joinToString("\n"),
            offenders.isEmpty(),
        )
    }

    private fun inspect(file: File): List<String> {
        val text = file.readText()
        val found = mutableListOf<String>()
        var index = text.indexOf("@Preview")
        while (index >= 0) {
            val lineStart = text.lastIndexOf('\n', index) + 1
            val lineEnd = text.indexOf('\n', index).let { if (it < 0) text.length else it }
            val line = text.substring(lineStart, lineEnd).trim()
            val isAnnotation = !line.startsWith("//") && !line.startsWith("*") && !line.startsWith("/*")
            if (isAnnotation) {
                val funIndex = text.indexOf("fun ", index)
                if (funIndex >= 0) {
                    val nameEnd = text.indexOf('(', funIndex)
                    if (nameEnd > funIndex) {
                        val name = text.substring(funIndex + 4, nameEnd).trim()
                        val params = parameters(text, nameEnd)
                        val required = params.filter { param ->
                            param.isNotBlank() && !param.contains('=')
                        }
                        if (required.isNotEmpty()) {
                            val lineNo = text.substring(0, index).count { it == '\n' } + 1
                            found += "${file.path}:$lineNo fun $name -> ${required.joinToString(", ")}"
                        }
                    }
                }
            }
            index = text.indexOf("@Preview", index + 1)
        }
        return found
    }

    /** Reads the parenthesis group at [open] and splits its top-level comma separated parameters. */
    private fun parameters(text: String, open: Int): List<String> {
        var depth = 1
        var angle = 0
        val parts = mutableListOf<String>()
        val current = StringBuilder()
        var i = open + 1
        while (i < text.length) {
            val c = text[i]
            when {
                c == '(' || c == '[' || c == '{' -> depth++
                c == ')' || c == ']' || c == '}' -> {
                    depth--
                    if (depth == 0) {
                        if (current.isNotBlank()) parts += current.toString().trim()
                        return parts
                    }
                }
                c == '<' -> angle++
                c == '>' -> if (angle > 0) angle--
                c == ',' && depth == 1 && angle == 0 -> {
                    parts += current.toString().trim()
                    current.setLength(0)
                    i++
                    continue
                }
            }
            current.append(c)
            i++
        }
        return parts
    }
}
