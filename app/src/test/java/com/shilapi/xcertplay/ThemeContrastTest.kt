package com.shilapi.xcertplay

import androidx.compose.ui.graphics.Color
import com.shilapi.xcertplay.ui.shell.design.V2ColorsDay
import com.shilapi.xcertplay.ui.shell.design.V2ColorsNight
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The night theme is tuned for long drives: a deep-gray canvas instead of pure black, soft-white
 * body copy at ~15:1, a softened brand blue at ~3.3:1, and hierarchy from surface steps rather
 * than drop shadows. These numbers are easy to break while iterating on colours, so pin them.
 */
class ThemeContrastTest {

    private fun channel(v: Float): Double {
        val c = v.toDouble()
        return if (c <= 0.04045) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
    }

    private fun luminance(color: Color): Double =
        0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)

    private fun ratio(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        val hi = maxOf(la, lb)
        val lo = minOf(la, lb)
        return (hi + 0.05) / (lo + 0.05)
    }

    @Test
    fun nightPrimaryTextLandsNearFifteenToOne() {
        val r = ratio(V2ColorsNight.text, V2ColorsNight.background)
        assertTrue("primary text contrast was $r", r in 14.5..16.5)
    }

    @Test
    fun nightBrandBlueIsSoftenedToAboutThreePointThree() {
        val r = ratio(V2ColorsNight.accent, V2ColorsNight.background)
        assertTrue("accent contrast was $r", r in 3.0..3.6)
    }

    @Test
    fun labelOnAccentAndDangerStaysReadable() {
        val onAccent = ratio(V2ColorsNight.text, V2ColorsNight.accent)
        val onDanger = ratio(V2ColorsNight.text, V2ColorsNight.danger)
        assertTrue("on accent $onAccent", onAccent >= 4.5)
        assertTrue("on danger $onDanger", onDanger >= 4.5)
    }

    @Test
    fun nightTextTiersDescendInContrast() {
        val first = ratio(V2ColorsNight.text, V2ColorsNight.background)
        val second = ratio(V2ColorsNight.text2, V2ColorsNight.background)
        val third = ratio(V2ColorsNight.text3, V2ColorsNight.background)
        assertTrue("$first > $second > $third", first > second && second > third)
        assertTrue("tertiary too dim: $third", third >= 4.5)
    }

    @Test
    fun nightSurfaceStepsGetLighterFromCanvasToFloat() {
        val steps = listOf(
            V2ColorsNight.background,
            V2ColorsNight.surface,
            V2ColorsNight.surface2,
            V2ColorsNight.surface3,
            V2ColorsNight.control,
        ).map(::luminance)
        steps.zipWithNext().forEach { (lower, higher) ->
            assertTrue("surface steps must be strictly lighter: $lower vs $higher", higher > lower)
        }
    }

    @Test
    fun hierarchyComesFromSurfaceStepsNotShadowsInNight() {
        assertTrue("night should not draw card shadows", V2ColorsNight.shadow.alpha == 0f)
        assertTrue("day keeps its soft shadow", V2ColorsDay.shadow.alpha > 0f)
    }
}
