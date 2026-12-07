package com.shilapi.xcertplay.ui.shell.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** The icon set used by the redesigned shell; names mirror the prototype's inline SVGs. */
enum class V2Icon {
    Spark, Wifi, Usb, Power, Sliders, Sun, Moon, Chevron, Check, Close,
    Bluetooth, Hotspot, Link, Phone, Map, Music, Message, Clock, Back, Alert, Cloud,
    PlayPause, SkipNext, SkipPrevious, Mic,
}

/** Stroke icons ported 1:1 from the prototype (24dp viewport, 1.65 stroke, round caps). */
object V2Icons {

    private class P(val d: String, val fill: Boolean = false)

    private fun vector(name: String, vararg paths: P): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        paths.forEach { path ->
            val nodes = PathParser().parsePathString(path.d).toNodes()
            addPath(
                pathData = nodes,
                fill = if (path.fill) SolidColor(Color.White) else null,
                stroke = if (path.fill) null else SolidColor(Color.White),
                strokeLineWidth = 1.65f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()

    private fun circle(cx: Float, cy: Float, r: Float): String =
        "M${cx} ${cy - r}a$r $r 0 1 0 0 ${2 * r}a$r $r 0 1 0 0 ${-2 * r}"

    private fun rrect(x: Float, y: Float, w: Float, h: Float, r: Float): String =
        "M${x + r} $y H${x + w - r} a$r $r 0 0 1 $r $r V${y + h - r} " +
            "a$r $r 0 0 1 ${-r} $r H${x + r} a$r $r 0 0 1 ${-r} ${-r} V${y + r} " +
            "a$r $r 0 0 1 $r ${-r} Z"

    val Spark: ImageVector by lazy {
        vector(
            "spark",
            P("M12 3.2 13.9 9l5.9 1.9-5.9 1.9L12 18.7 10.1 12.8 4.2 10.9 10.1 9 12 3.2Z"),
        )
    }

    val Wifi: ImageVector by lazy {
        vector(
            "wifi",
            P("M2.6 8.6a15 15 0 0 1 18.8 0"),
            P("M6 12.4a10 10 0 0 1 12 0"),
            P("M9.4 16.2a5 5 0 0 1 5.2 0"),
            P(circle(12f, 19.4f, 1.15f), fill = true),
        )
    }

    val Usb: ImageVector by lazy {
        vector(
            "usb",
            P("M12 3.2v9.3"),
            P(circle(12f, 2.8f, 1.5f)),
            P("M12 9.6 7.7 12v2.9"),
            P(rrect(5.6f, 14.9f, 4.2f, 4.4f, 1.1f)),
            P("M12 9.6 16.3 12v3"),
            P(circle(16.3f, 17.4f, 2.1f)),
        )
    }

    val Power: ImageVector by lazy {
        vector(
            "power",
            P("M12 3.2v8.4"),
            P("M6.6 6.6a7.6 7.6 0 1 0 10.8 0"),
        )
    }

    val Sliders: ImageVector by lazy {
        vector(
            "sliders",
            P("M4 7h9.6"),
            P("M18.4 7H20"),
            P(circle(16f, 7f, 2.1f)),
            P("M4 17h3.6"),
            P("M12.4 17H20"),
            P(circle(9.8f, 17f, 2.1f)),
        )
    }

    val Sun: ImageVector by lazy {
        vector(
            "sun",
            P(circle(12f, 12f, 4.1f)),
            P("M12 2.6v2M12 19.4v2M2.6 12h2M19.4 12h2M5.4 5.4l1.4 1.4M17.2 17.2l1.4 1.4M18.6 5.4l-1.4 1.4M6.8 17.2l-1.4 1.4"),
        )
    }

    val Moon: ImageVector by lazy {
        vector("moon", P("M20.2 14.6A8.6 8.6 0 0 1 9.4 3.8a8.6 8.6 0 1 0 10.8 10.8Z"))
    }

    val Chevron: ImageVector by lazy {
        vector("chevron", P("M9 5.5 15.5 12 9 18.5"))
    }

    val Check: ImageVector by lazy {
        vector("check", P("M5 12.6l4.4 4.4L19 6.6"))
    }

    val Close: ImageVector by lazy {
        vector("close", P("M6.4 6.4 17.6 17.6M17.6 6.4 6.4 17.6"))
    }

    val Bluetooth: ImageVector by lazy {
        vector("bluetooth", P("M8.2 7.4 15.8 16 12 19.6V4.4L15.8 8 8.2 16.6"))
    }

    val Hotspot: ImageVector by lazy {
        vector(
            "hotspot",
            P(circle(12f, 12f, 2.1f)),
            P("M8.2 8.2a5.4 5.4 0 0 0 0 7.6"),
            P("M15.8 15.8a5.4 5.4 0 0 0 0-7.6"),
            P("M5.2 5.2a9.6 9.6 0 0 0 0 13.6"),
            P("M18.8 18.8a9.6 9.6 0 0 0 0-13.6"),
        )
    }

    val Link: ImageVector by lazy {
        vector(
            "link",
            P("M10.2 13.2a4.6 4.6 0 0 0 6.5 0l2-2a4.6 4.6 0 0 0-6.5-6.5l-1 1"),
            P("M13.8 10.8a4.6 4.6 0 0 0-6.5 0l-2 2a4.6 4.6 0 0 0 6.5 6.5l1-1"),
        )
    }

    val Phone: ImageVector by lazy {
        vector(
            "phone",
            P(rrect(6.4f, 2.4f, 11.2f, 19.2f, 3f)),
            P("M10.6 18.6h2.8"),
        )
    }

    val Map: ImageVector by lazy {
        vector(
            "map",
            P("M9 4 3 6.2v13.6L9 17.6l6 2.2 6-2.2V3.8l-6 2.2-6-2.2Z"),
            P("M9 4v13.6M15 6v13.8"),
        )
    }

    val Music: ImageVector by lazy {
        vector(
            "music",
            P("M9 17.6V5.2l10-1.8v12.4"),
            P(circle(6.6f, 18f, 2.5f)),
            P(circle(16.6f, 16f, 2.5f)),
        )
    }

    val Message: ImageVector by lazy {
        vector("message", P("M4.2 4.6h15.6v11.2H9.4L4.2 20V4.6Z"))
    }

    val Clock: ImageVector by lazy {
        vector(
            "clock",
            P(circle(12f, 12f, 8.6f)),
            P("M12 7.4V12l3.2 2"),
        )
    }

    val Back: ImageVector by lazy {
        vector("back", P("M15 5 8 12l7 7"))
    }

    val Alert: ImageVector by lazy {
        vector(
            "alert",
            P("M12 3.8 2.8 20h18.4L12 3.8Z"),
            P("M12 10v4.2"),
            P(circle(12f, 17.2f, 0.95f), fill = true),
        )
    }

    val Cloud: ImageVector by lazy {
        vector("cloud", P("M7.4 17.4h9a3.6 3.6 0 0 0 .4-7.2 5.2 5.2 0 0 0-10-1.2 4 4 0 0 0 .6 8.4Z"))
    }

    val PlayPause: ImageVector by lazy {
        vector(
            "play_pause",
            P("M8.4 5.4v13.2"),
            P("M11.2 6.2 18.8 12l-7.6 5.8Z"),
        )
    }

    val SkipNext: ImageVector by lazy {
        vector(
            "skip_next",
            P("M6.2 6.2 13.4 12l-7.2 5.8Z"),
            P("M16.8 5.4v13.2"),
        )
    }

    val SkipPrevious: ImageVector by lazy {
        vector(
            "skip_previous",
            P("M17.8 6.2 10.6 12l7.2 5.8Z"),
            P("M7.2 5.4v13.2"),
        )
    }

    val Mic: ImageVector by lazy {
        vector(
            "mic",
            P("M12 3.4a3.1 3.1 0 0 1 3.1 3.1v5.2a3.1 3.1 0 0 1-6.2 0V6.5A3.1 3.1 0 0 1 12 3.4Z"),
            P("M6.2 11.4a5.8 5.8 0 0 0 11.6 0"),
            P("M12 17.2v3.2"),
            P("M9.2 20.4h5.6"),
        )
    }

    fun of(icon: V2Icon): ImageVector = when (icon) {
        V2Icon.Spark -> Spark
        V2Icon.Wifi -> Wifi
        V2Icon.Usb -> Usb
        V2Icon.Power -> Power
        V2Icon.Sliders -> Sliders
        V2Icon.Sun -> Sun
        V2Icon.Moon -> Moon
        V2Icon.Chevron -> Chevron
        V2Icon.Check -> Check
        V2Icon.Close -> Close
        V2Icon.Bluetooth -> Bluetooth
        V2Icon.Hotspot -> Hotspot
        V2Icon.Link -> Link
        V2Icon.Phone -> Phone
        V2Icon.Map -> Map
        V2Icon.Music -> Music
        V2Icon.Message -> Message
        V2Icon.Clock -> Clock
        V2Icon.Back -> Back
        V2Icon.Alert -> Alert
        V2Icon.Cloud -> Cloud
        V2Icon.PlayPause -> PlayPause
        V2Icon.SkipNext -> SkipNext
        V2Icon.SkipPrevious -> SkipPrevious
        V2Icon.Mic -> Mic
    }
}
