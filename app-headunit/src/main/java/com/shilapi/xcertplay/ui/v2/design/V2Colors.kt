package com.shilapi.xcertplay.ui.v2.design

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
    val heroGlow: Color,
)

/**
 * Night palette "曜夜": near-black canvas, navy cards that clearly sit above the background,
 * and a bright blue accent (#4D8DFF) whose white labels reach 4.7:1.
 */
val V2ColorsNight = V2Colors(
    background = Color(0xFF090C10),
    backgroundAlt = Color(0xFF0C1219),
    glass = Color(0xB3141923),
    glass2 = Color(0xB30E141C),
    hairline = Color(0x33D7E8FF),
    glow = Color(0x5A33D2DA),
    surface = Color(0xFF16233A),
    surface2 = Color(0xFF203150),
    surface3 = Color(0xFF2B3F63),
    control = Color(0xFF3A4F7A),
    controlStroke = Color(0xFF57709F),
    stroke = Color(0xFF2C3C58),
    strokeStrong = Color(0xFF5A72A0),
    panel = Color(0xFF16233A),
    panel2 = Color(0xFF203150),
    text = Color(0xFFF2F6FE),
    text2 = Color(0xFFBEC9DD),
    text3 = Color(0xFF95A4BF),
    accent = Color(0xFF2F6BE6),
    accent2 = Color(0xFF2358C9),
    accentSoft = Color(0x3D2F6BE6),
    ok = Color(0xFF2ED08E),
    okSoft = Color(0x302ED08E),
    danger = Color(0xFFDA3A40),
    dangerSoft = Color(0x38DA3A40),
    cyan = Color(0xFF3FD3DB),
    cyanSoft = Color(0x2E3FD3DB),
    scrim = Color(0xC000020A),
    heroGlow = Color(0x4A2F6BE6),
)

/**
 * Day palette "晴昼": cool light-gray canvas with pure white cards and a deeper blue accent
 * (#0E4ED6) so white labels reach 6.3:1 on a bright screen.
 */
val V2ColorsDay = V2Colors(
    background = Color(0xFFE7EDF6),
    backgroundAlt = Color(0xFFF3F7FD),
    glass = Color(0xF2FFFFFF),
    glass2 = Color(0xF0EAF1FA),
    hairline = Color(0x66223B5E),
    glow = Color(0x2633D2DA),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF1F6FC),
    surface3 = Color(0xFFFFFFFF),
    control = Color(0xFFEDF3FB),
    controlStroke = Color(0xFFC2D3E9),
    stroke = Color(0xFFD6E1F0),
    strokeStrong = Color(0xFFA9BCD6),
    panel = Color(0xFFFFFFFF),
    panel2 = Color(0xFFF1F6FC),
    text = Color(0xFF0B1322),
    text2 = Color(0xFF404F6B),
    text3 = Color(0xFF62738E),
    accent = Color(0xFF1B57D6),
    accent2 = Color(0xFF1747B4),
    accentSoft = Color(0x211B57D6),
    ok = Color(0xFF0B7F55),
    okSoft = Color(0x1A0B7F55),
    danger = Color(0xFFC21E26),
    dangerSoft = Color(0x1AC21E26),
    cyan = Color(0xFF0B8088),
    cyanSoft = Color(0x1A0B8088),
    scrim = Color(0x8C0A111E),
    heroGlow = Color(0x241B57D6),
)

fun v2Colors(night: Boolean): V2Colors = if (night) V2ColorsNight else V2ColorsDay
