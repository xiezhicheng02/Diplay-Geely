package com.shilapi.xcertplay.ui.v2.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Vector icons drawn for the DiPlay shell.
 *
 * Material's core icon set is small (no Wi-Fi, USB or Bluetooth), so these are self-contained
 * 24dp vectors with the prototype's 1.65 stroke. Black is intentional: callers tint via
 * `Icon(tint = ...)`.
 */
object V2Icons {

    private fun filled(name: String, vararg data: String): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            data.forEach { addPath(addPathNodes(it), fill = SolidColor(Color.Black)) }
        }.build()

    private fun stroked(name: String, vararg data: String): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            data.forEach {
                addPath(
                    addPathNodes(it),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.65f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()

    val Wifi: ImageVector by lazy {
        filled(
            "v2-wifi",
            "M1 9l2 2c4.97-4.97 13.03-4.97 18 0l2-2C16.93 2.93 7.08 2.93 1 9z",
            "M9 17l3 3 3-3c-1.65-1.66-4.34-1.66-6 0z",
            "M5 13l2 2c2.76-2.76 7.24-2.76 10 0l2-2C15.14 9.14 8.87 9.14 5 13z",
        )
    }

    val Usb: ImageVector by lazy {
        filled(
            "v2-usb",
            "M15 7v4h1v2h-3V5h2l-3-4-3 4h2v8H8v-2.07c.7-.37 1.2-1.1 1.2-1.93 0-1.21-.99-2.2-2.2-2.2S4.8 7.79 4.8 9c0 .83.5 1.56 1.2 1.93V13c0 1.11.89 2 2 2h3v3.05c-.71.37-1.2 1.1-1.2 1.95 0 1.22.99 2.2 2.2 2.2s2.2-.98 2.2-2.2c0-.85-.49-1.58-1.2-1.95V15h3c1.11 0 2-.89 2-2v-2h1V7h-4z",
        )
    }

    val Bluetooth: ImageVector by lazy {
        filled(
            "v2-bluetooth",
            "M17.71 7.71L12 2h-1v7.59L6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 11 14.41V22h1l5.71-5.71-4.3-4.29 4.3-4.29z" +
                "M13 5.83l1.88 1.88L13 9.59V5.83zM14.88 16.29L13 18.17v-3.76l1.88 1.88z",
        )
    }

    val Power: ImageVector by lazy {
        filled(
            "v2-power",
            "M13 3h-2v10h2V3z",
            "M17.83 5.17l-1.42 1.42A6.92 6.92 0 0 1 19 12c0 3.87-3.13 7-7 7A6.995 6.995 0 0 1 7.58 6.58L6.17 5.17A8.932 8.932 0 0 0 3 12a9 9 0 0 0 18 0c0-2.74-1.23-5.18-3.17-6.83z",
        )
    }

    val Sun: ImageVector by lazy {
        stroked(
            "v2-sun",
            "M12 6.5a5.5 5.5 0 1 0 0 11 5.5 5.5 0 1 0 0-11z",
            "M12 2v2.5M12 19.5V22M2 12h2.5M19.5 12H22",
            "M4.9 4.9l1.8 1.8M17.3 17.3l1.8 1.8M19.1 4.9l-1.8 1.8M6.7 17.3l-1.8 1.8",
        )
    }

    val Moon: ImageVector by lazy {
        filled(
            "v2-moon",
            "M12 3a9 9 0 1 0 9 9c0-.46-.04-.92-.1-1.36a5.389 5.389 0 0 1-4.4 2.26 5.403 5.403 0 0 1-3.14-9.8c-.44-.06-.9-.1-1.36-.1z",
        )
    }

    val Hotspot: ImageVector by lazy {
        filled(
            "v2-hotspot",
            "M12 11c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z",
            "M18 13c0-3.31-2.69-6-6-6s-6 2.69-6 6c0 2.22 1.21 4.15 3 5.19l1-1.74c-1.19-.7-2-1.97-2-3.45 0-2.21 1.79-4 4-4s4 1.79 4 4c0 1.48-.81 2.75-2 3.45l1 1.74c1.79-1.04 3-2.97 3-5.19z",
            "M12 3C7.03 3 3 7.03 3 12c0 3.03 1.5 5.71 3.8 7.36l1.03-1.7C6.09 16.43 5 14.35 5 12c0-3.87 3.13-7 7-7s7 3.13 7 7c0 2.35-1.09 4.43-2.83 5.66l1.03 1.7C19.5 17.71 21 15.03 21 12c0-4.97-4.03-9-9-9z",
        )
    }

    val Link: ImageVector by lazy {
        filled(
            "v2-link",
            "M3.9 12c0-1.71 1.39-3.1 3.1-3.1h4V7H7c-2.76 0-5 2.24-5 5s2.24 5 5 5h4v-1.9H7c-1.71 0-3.1-1.39-3.1-3.1zM8 13h8v-2H8v2z",
            "M17 7h-4v1.9h4c1.71 0 3.1 1.39 3.1 3.1s-1.39 3.1-3.1 3.1h-4V17h4c2.76 0 5-2.24 5-5s-2.24-5-5-5z",
        )
    }

    val Music: ImageVector by lazy {
        filled(
            "v2-music",
            "M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z",
        )
    }

    val Clock: ImageVector by lazy {
        stroked(
            "v2-clock",
            "M12 3a9 9 0 1 0 0 18 9 9 0 1 0 0-18z",
            "M12 7v5l3.2 2",
        )
    }

    val Alert: ImageVector by lazy {
        filled(
            "v2-alert",
            "M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z",
        )
    }

    val Spark: ImageVector by lazy {
        filled(
            "v2-spark",
            "M12 2l2.2 6.9L21 11l-6.8 2.1L12 20l-2.2-6.9L3 11l6.8-2.1z",
        )
    }

    val Cloud: ImageVector by lazy {
        filled(
            "v2-cloud",
            "M19.35 10.04C18.67 6.59 15.64 4 12 4 9.11 4 6.6 5.64 5.35 8.04 2.34 8.36 0 10.91 0 14c0 3.31 2.69 6 6 6h13c2.76 0 5-2.24 5-5 0-2.64-2.05-4.78-4.65-4.96z",
        )
    }

    val Sliders: ImageVector by lazy {
        stroked(
            "v2-sliders",
            "M4 7h6M18 7h2M4 17h2M12 17h8",
            "M14 5a2 2 0 1 0 0 4 2 2 0 1 0 0-4z",
            "M10 15a2 2 0 1 0 0 4 2 2 0 1 0 0-4z",
        )
    }

    val ChevronRight: ImageVector by lazy {
        filled(
            "v2-chevron-right",
            "M9.29 6.71a.996.996 0 0 0 0 1.41L13.17 12l-3.88 3.88a.996.996 0 1 0 1.41 1.41l4.59-4.59a.996.996 0 0 0 0-1.41L10.7 6.7a.996.996 0 0 0-1.41.01z",
        )
    }

    val Back: ImageVector by lazy {
        filled(
            "v2-back",
            "M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z",
        )
    }

    val Check: ImageVector by lazy {
        filled(
            "v2-check",
            "M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z",
        )
    }

    val Close: ImageVector by lazy {
        filled(
            "v2-close",
            "M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41l5.59 5.59L19 17.59 13.41 12z",
        )
    }
}
