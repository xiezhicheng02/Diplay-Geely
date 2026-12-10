package com.shilapi.xcertplay.ui.shell.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Geometry helper that mirrors the prototype's container-query maths.
 *
 * The prototype sizes everything with `clamp(min, Ncqw/cqh, max)` where the min/max values are CSS
 * pixels authored against a 1440x1920 (portrait) or 1920x1080 (landscape) artboard. Instead of
 * repeating those numbers as dp (which changes with display density), every value is converted to a
 * fraction of the artboard before it becomes dp. The result is the same relative layout on a phone,
 * a tablet and the 13.2" Boyue L screen.
 */
class V2Size internal constructor(val width: Dp, val height: Dp) {

    val portrait: Boolean get() = width < height
    val aspect: Float get() = width.value / height.value

    /** Boyue L style portrait (13.2", 3:4 and narrower). */
    val portraitLarge: Boolean get() = portrait && aspect <= 0.8f

    /** Landscape car screens wide enough for the four-across entry row. */
    val landscapeWide: Boolean get() = !portrait && aspect >= 1.2f

    /**
     * Car screens are viewed from a distance while driving, so the whole layout is drawn a bit
     * larger than the phone/tablet reference. The factor is applied to every size helper.
     */
    private val readability: Float
        get() = when {
            portraitLarge -> 1.16f
            landscapeWide -> 1.08f
            aspect <= 1.05f -> 1.06f
            else -> 1.0f
        }

    /**
     * Extra scale for text only. Car screens are read at a glance from the driver seat while the
     * layout geometry (gaps, paddings, icon boxes) must stay as authored, so typography gets its own
     * multiplier: fonts grow while the surrounding layout does not.
     */
    val fontScale: Float
        get() = when {
            portraitLarge -> 1.22f
            landscapeWide -> 1.10f
            aspect <= 1.05f -> 1.08f
            else -> 1.02f
        }

    /**
     * Text-only boost that grows the small copy (labels, subtitles, badges) more than headlines.
     *
     * Drivers read the 9-14dp labels from the seat, while the hero title is already large enough;
     * scaling everything by the same factor made small text stay small and big text overflow.
     */
    fun fontBoost(sizeDp: Float): Float = when {
        sizeDp <= 12f -> 1.42f
        sizeDp <= 16f -> 1.36f
        sizeDp <= 20f -> 1.30f
        sizeDp <= 28f -> 1.26f
        else -> 1.22f
    }

    private val refWidth = if (portrait) 1440f else 1920f
    private val refHeight = if (portrait) 1920f else 1080f
    private val xScale = width.value / refWidth
    private val yScale = height.value / refHeight

    /** clamp(minPx, cqw * width, maxPx) in the prototype, returned as dp. */
    fun w(minPx: Float, cqw: Float, maxPx: Float): Dp =
        ((cqw * width.value / 100f).coerceIn(minPx * xScale, maxPx * xScale) * readability).dp

    /** clamp(minPx, cqh * height, maxPx) in the prototype, returned as dp. */
    fun h(minPx: Float, cqh: Float, maxPx: Float): Dp =
        ((cqh * height.value / 100f).coerceIn(minPx * yScale, maxPx * yScale) * readability).dp

    /** A plain CSS px value scaled to this screen (no clamp). */
    fun px(value: Float): Dp = (value * xScale * readability).dp

    /** Same as [px] but for values authored against the artboard height. */
    fun py(value: Float): Dp = (value * yScale * readability).dp

    /** Font size helper: clamp() expressed in sp (1dp == 1sp at fontScale 1). */
    fun font(minPx: Float, cqw: Float, maxPx: Float) = w(minPx, cqw, maxPx).value.sp
}

@Composable
fun rememberV2Size(): V2Size {
    val configuration = LocalConfiguration.current
    return remember(configuration.screenWidthDp, configuration.screenHeightDp) {
        V2Size(
            width = configuration.screenWidthDp.dp,
            height = configuration.screenHeightDp.dp,
        )
    }
}
