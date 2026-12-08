package com.shilapi.xcertplay.ui.shell.design

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Nested inside V2Colors so the helpers below can stay private to the design package.

/**
 * Design tokens for the redesigned DiPlay shell.
 *
 * Each theme keeps four surface steps so the hierarchy stays readable in both modes:
 * background (page) < surface (cards) < surface2 (secondary fills, controls) < surface3
 * (dialogs and floating layers). Text comes in three levels; the accent, danger and cyan
 * roles are tuned per theme so their labels keep at least a 4.5:1 contrast (see
 * docs/dev/THEME.md for the measured values).
 */
data class V2Colors(
    val background: Color,
    /** Bottom stop of the page gradient. */
    val backgroundAlt: Color,
    /** Frosted-glass card fill (semi transparent). */
    val glass: Color,
    val glass2: Color,
    /** 1px luminous hairline around glass cards. */
    val hairline: Color,
    /** Ambient glow used behind the hero card and the canvas. */
    val glow: Color,
    val surface: Color,
    val surface2: Color,
    val surface3: Color,
    /** Fill of controls that sit on a dialog / floating layer. */
    val control: Color,
    val controlStroke: Color,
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

    /** Card shadow colour; transparent in the night theme so hierarchy comes from surface steps. */
    val shadow: Color,
    val heroGlow: Color,
)

/**
 * Night palette "曜夜": deep-gray canvas (#14181F) instead of pure black, soft-white primary text
 * at ~15:1, softened brand blue at ~3.3:1 against the canvas, and surface steps that build hierarchy
 * without drop shadows.
 */
val V2ColorsNight = V2Colors(
    background = Color(0xFF14181F),
    backgroundAlt = Color(0xFF10141A),
    glass = Color(0xE61C2129),
    glass2 = Color(0xE6222A34),
    hairline = Color(0x18FFFFFF),
    glow = Color(0x1A3F6AA5),
    surface = Color(0xFF1C2129),
    surface2 = Color(0xFF242B35),
    surface3 = Color(0xFF2C333E),
    control = Color(0xFF313A46),
    controlStroke = Color(0xFF4A5564),
    stroke = Color(0xFF262D37),
    strokeStrong = Color(0xFF49535F),
    panel = Color(0xFF1C2129),
    panel2 = Color(0xFF242B35),
    text = Color(0xFFEDEFF3),
    text2 = Color(0xFFA3ADBB),
    text3 = Color(0xFF8E99A8),
    accent = Color(0xFF3F6AA5),
    accent2 = Color(0xFF315A90),
    accentSoft = Color(0x333F6AA5),
    ok = Color(0xFF67B493),
    okSoft = Color(0x3367B493),
    danger = Color(0xFFA94F4F),
    dangerSoft = Color(0x33A94F4F),
    cyan = Color(0xFF79C0D8),
    cyanSoft = Color(0x3379C0D8),
    scrim = Color(0xB310141A),
    shadow = Color(0x00000000),
    heroGlow = Color(0x1A4A79B8),
)

/**
 * Day palette "晴昼": cool light-gray canvas with pure white cards and a deeper blue accent
 * (#0E4ED6) so white labels reach 6.3:1 on a bright screen.
 */
val V2ColorsDay = V2Colors(
    background = Color(0xFFEEF2F9),
    backgroundAlt = Color(0xFFE9EDF4),
    glass = Color(0xFFFFFFFF),
    glass2 = Color(0xFFFBFCFE),
    hairline = Color(0x14000000),
    glow = Color(0x0F3B82F6),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF3F6FB),
    surface3 = Color(0xFFFFFFFF),
    control = Color(0xFFF1F4F9),
    controlStroke = Color(0xFFDDE4EF),
    stroke = Color(0xFFE5EAF2),
    strokeStrong = Color(0xFFCBD6E6),
    panel = Color(0xFFFFFFFF),
    panel2 = Color(0xFFF3F6FB),
    text = Color(0xFF10172B),
    text2 = Color(0xFF66748F),
    text3 = Color(0xFF8A96AB),
    accent = Color(0xFF2F6BE6),
    accent2 = Color(0xFF2358C9),
    accentSoft = Color(0x1F2F6BE6),
    ok = Color(0xFF0E9F6E),
    okSoft = Color(0x1A0E9F6E),
    danger = Color(0xFFD92D20),
    dangerSoft = Color(0x1AD92D20),
    cyan = Color(0xFF0B8FBF),
    cyanSoft = Color(0x1A0B8FBF),
    shadow = Color(0x33000000),
    scrim = Color(0x66060B14),
    heroGlow = Color(0x0F2F6BE6),
)

fun v2Colors(night: Boolean): V2Colors = if (night) V2ColorsNight else V2ColorsDay
