package com.shilapi.xcertplay.ui.v2.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Wraps the redesigned shell in its tokens and a matching Material 3 color scheme.
 *
 * Material 3 still provides text fields, sheets and ripples; the DiPlay palette drives those
 * defaults so stray Material widgets never look foreign.
 */
@Composable
fun V2Theme(
    night: Boolean,
    widthDp: Float,
    heightDp: Float,
    content: @Composable () -> Unit,
) {
    val colors = v2Colors(night)
    val animationSpec = tween<Color>(durationMillis = 260)
    val background by animateColorAsState(colors.background, animationSpec, label = "v2-background")
    val accent by animateColorAsState(colors.accent, animationSpec, label = "v2-accent")
    val panel by animateColorAsState(colors.panel, animationSpec, label = "v2-panel")
    val onPanel by animateColorAsState(colors.text, animationSpec, label = "v2-on-panel")

    val scheme = if (night) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color(0xFF04121F),
            primaryContainer = colors.accentSoft,
            onPrimaryContainer = colors.text,
            background = background,
            onBackground = colors.text,
            surface = panel,
            onSurface = onPanel,
            surfaceVariant = colors.surface2,
            onSurfaceVariant = colors.text2,
            outline = colors.strokeStrong,
            error = colors.danger,
            onError = Color(0xFF1B0606),
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = colors.accentSoft,
            onPrimaryContainer = colors.text,
            background = background,
            onBackground = colors.text,
            surface = panel,
            onSurface = onPanel,
            surfaceVariant = colors.surface2,
            onSurfaceVariant = colors.text2,
            outline = colors.strokeStrong,
            error = colors.danger,
            onError = Color.White,
        )
    }

    CompositionLocalProvider(
        LocalV2Colors provides colors,
        LocalV2Dimens provides V2Dimens(widthDp.dp, heightDp.dp),
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

/** Full-screen DiPlay canvas: flat base color plus the prototype's soft radial glow. */
@Composable
fun V2Canvas(night: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = v2Colors(night)
    Box(
        modifier = modifier.fillMaxSize().background(
            Brush.radialGradient(
                colors = listOf(colors.heroGlow, Color.Transparent),
                radius = 1400f,
            ),
        ).background(colors.background),
    ) {
        content()
    }
}
