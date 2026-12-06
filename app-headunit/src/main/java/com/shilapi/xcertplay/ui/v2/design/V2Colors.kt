package com.shilapi.xcertplay.ui.v2.design

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Nested inside V2Colors so the helpers below can stay private to the design package.

/**
 * Design tokens for the redesigned DiPlay shell, ported from the prototype CSS variables.
 *
 * The prototype defines two palettes (night and day). Keep every color here so screens never
 * hard-code hex values; surface roles follow the prototype (background < surface < panel).
 */
data class V2Colors(
    val background: Color,
    val surface: Color,
    val surface2: Color,
    val surface3: Color,
    val stroke: Color,
    val strokeStrong: Color,
    val panel: Color,
    val panel2: Color,
    val text: Color,
    val text2: Color,
    val text3: Color,
    val accent: Color,
    val accent2: Color,
    val accentSoft: Color,
    val ok: Color,
    val okSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val cyan: Color,
    val cyanSoft: Color,
    val scrim: Color,
    val heroGlow: Color,
)

/** Night palette: deep neutral background with a soft blue accent. */
val V2ColorsNight = V2Colors(
    background = Color(0xFF07090D),
    surface = Color(0x0BFFFFFF),
    surface2 = Color(0x13FFFFFF),
    surface3 = Color(0x1CFFFFFF),
    stroke = Color(0x16FFFFFF),
    strokeStrong = Color(0x29FFFFFF),
    panel = Color(0xFF0E1219),
    panel2 = Color(0xFF141922),
    text = Color(0xFFF3F6FA),
    text2 = Color(0xFF9FABBA),
    text3 = Color(0xFF67717F),
    accent = Color(0xFF5AA9FF),
    accent2 = Color(0xFF3D7DFF),
    accentSoft = Color(0x215AA9FF),
    ok = Color(0xFF3DDC97),
    okSoft = Color(0x213DDC97),
    danger = Color(0xFFFF7070),
    dangerSoft = Color(0x1FFF7070),
    cyan = Color(0xFF4FE0D0),
    cyanSoft = Color(0x1F4FE0D0),
    scrim = Color(0xA804060A),
    heroGlow = Color(0x2E5AA9FF),
)

/** Day palette: light gray canvas with white cards and a stronger blue accent. */
val V2ColorsDay = V2Colors(
    background = Color(0xFFEDF0F5),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF7F9FC),
    surface3 = Color(0xFFEFF3F9),
    stroke = Color(0x160D1828),
    strokeStrong = Color(0x290D1828),
    panel = Color(0xFFFFFFFF),
    panel2 = Color(0xFFF5F8FC),
    text = Color(0xFF0D1622),
    text2 = Color(0xFF59677A),
    text3 = Color(0xFF8A96A8),
    accent = Color(0xFF0A6CFF),
    accent2 = Color(0xFF0049C6),
    accentSoft = Color(0x170A6CFF),
    ok = Color(0xFF0FA968),
    okSoft = Color(0x170FA968),
    danger = Color(0xFFE04242),
    dangerSoft = Color(0x17E04242),
    cyan = Color(0xFF0E9C97),
    cyanSoft = Color(0x170E9C97),
    scrim = Color(0xA8DFE5EE),
    heroGlow = Color(0x140A6CFF),
)

fun v2Colors(night: Boolean): V2Colors = if (night) V2ColorsNight else V2ColorsDay

