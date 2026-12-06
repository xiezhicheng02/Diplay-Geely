package com.shilapi.xcertplay.ui.v2.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp

val LocalV2Colors = staticCompositionLocalOf { V2ColorsNight }

/** Resolved geometry for the current window, provided by [V2Theme]. */
val LocalV2Size = staticCompositionLocalOf<V2Size> {
    error("V2Size is only available inside V2Theme")
}

/**
 * Applies the prototype's dark/light palette and hands the responsive geometry to descendants.
 *
 * [widthDp]/[heightDp] normally come from `LocalConfiguration`; passing them in explicitly keeps
 * previews and the emulator consistent with the design's container-query maths (see [V2Size]).
 */
@Preview
@Composable
fun V2Theme(
    night: Boolean,
    widthDp: Dp,
    heightDp: Dp,
    content: @Composable () -> Unit,
) {
    val colors = if (night) V2ColorsNight else V2ColorsDay
    val scheme = if (night) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = Color.White,
            secondary = colors.ok,
            background = colors.background,
            onBackground = colors.text,
            surface = colors.panel,
            onSurface = colors.text,
            surfaceVariant = colors.surface2,
            onSurfaceVariant = colors.text2,
            outline = colors.strokeStrong,
            error = colors.danger,
            onError = Color.White,
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = Color.White,
            secondary = colors.ok,
            background = colors.background,
            onBackground = colors.text,
            surface = colors.panel,
            onSurface = colors.text,
            surfaceVariant = colors.surface2,
            onSurfaceVariant = colors.text2,
            outline = colors.strokeStrong,
            error = colors.danger,
            onError = Color.White,
        )
    }
    val size = V2Size(widthDp, heightDp)
    CompositionLocalProvider(LocalV2Colors provides colors, LocalV2Size provides size) {
        MaterialTheme(colorScheme = scheme) { content() }
    }
}

/**
 * Full-screen background that mirrors the prototype's `body::before` radial glow: a soft accent
 * wash from the top-centre fading into the base colour.
 */
@Preview
@Composable
fun V2Canvas(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val colors = LocalV2Colors.current
    val glow = colors.heroGlow
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.background, colors.backgroundAlt)))
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(glow, Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.10f),
                        radius = size.maxDimension * 0.95f,
                    ),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(glow.copy(alpha = glow.alpha * 0.45f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.62f),
                        radius = size.maxDimension * 0.75f,
                    ),
                )
            },
        content = content,
    )
}
