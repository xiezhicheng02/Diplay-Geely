package com.shilapi.xcertplay.ui.v2.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.ripple
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shilapi.xcertplay.ui.v2.design.LocalV2Colors
import com.shilapi.xcertplay.ui.v2.design.LocalV2Size
import com.shilapi.xcertplay.ui.v2.design.V2Icon
import com.shilapi.xcertplay.ui.v2.design.V2Icons
import com.shilapi.xcertplay.ui.v2.design.V2Size
import com.shilapi.xcertplay.ui.v2.model.RowKind
import com.shilapi.xcertplay.ui.v2.model.SegmentOption
import com.shilapi.xcertplay.ui.v2.model.SettingRow
import com.shilapi.xcertplay.ui.v2.model.SettingsGroup
import kotlin.math.roundToInt

// Inter font metrics used by the prototype are approximated with the platform font.
private val V2FontWeight = FontWeight.Normal

@Composable
fun rememberV2Tokens(): Pair<com.shilapi.xcertplay.ui.v2.design.V2Colors, V2Size> =
    LocalV2Colors.current to LocalV2Size.current

/** Card surface with the prototype's radius, tint and hairline border. */
@Composable
fun V2Panel(
    modifier: Modifier = Modifier,
    color: Color = LocalV2Colors.current.surface,
    radius: Dp = LocalV2Size.current.w(14f, 1.9f, 24f),
    borderColor: Color = LocalV2Colors.current.hairline,
    glow: Color? = null,
    fill: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalV2Colors.current
    val shape = RoundedCornerShape(radius)
    Box(
        modifier = modifier
            .drawBehind {
                if (glow != null) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(glow, Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.12f),
                            radius = size.maxDimension * 1.05f,
                        ),
                    )
                }
            }
            .clip(shape)
            .then(
                if (fill != null) Modifier.background(fill)
                else Modifier.background(Brush.verticalGradient(listOf(colors.glass, colors.glass2))),
            )
            .border(1.dp, borderColor, shape),
        content = content,
    )
}

/** Press feedback shared by the custom controls (scale + ripple). */
private class V2PressState(val source: MutableInteractionSource, val scale: Float)

@Composable
private fun rememberV2Press(): V2PressState {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, label = "v2Press")
    return V2PressState(source, scale)
}

@Composable
fun V2Text(
    text: String,
    size: Dp,
    color: Color = LocalV2Colors.current.text,
    weight: FontWeight = V2FontWeight,
    maxLines: Int = 1,
    letterSpacing: TextUnit = 0.sp,
    modifier: Modifier = Modifier,
) {
    Text(
        modifier = modifier,
        text = text,
        color = color,
        fontSize = size.value.sp,
        lineHeight = (size.value * 1.25f).sp,
        fontWeight = weight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        letterSpacing = letterSpacing,
    )
}

@Composable
fun V2WideText(
    text: String,
    size: Dp,
    color: Color = LocalV2Colors.current.text,
    weight: FontWeight = V2FontWeight,
    maxLines: Int = 2,
) {
    Text(
        text = text,
        color = color,
        fontSize = size.value.sp,
        lineHeight = (size.value * 1.4f).sp,
        fontWeight = weight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

/** The prototype brand block: gradient "D" mark, product name and the head-unit subtitle. */
@Composable
fun V2Brand(modifier: Modifier = Modifier) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val mark = size.w(24f, 2.6f, 34f)
    val gap = size.w(9f, 0.9f, 12f)
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(mark)
                .clip(RoundedCornerShape(mark * 0.28f))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF7CC4FF), colors.accent, colors.accent2),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            V2Text(
                text = "D",
                size = mark * 0.55f,
                color = Color.White,
                weight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(gap))
        V2Text(
            text = stringRes(com.shilapi.xcertplay.R.string.v2_brand_name),
            size = if (size.portraitLarge) size.w(19f, 2.2f, 28f) else size.w(13f, 1.35f, 17f),
            weight = FontWeight.SemiBold,
            letterSpacing = (-0.3).sp,
        )
        Box(
            Modifier
                .padding(start = size.w(10f, 1.0f, 14f), end = size.w(8f, 0.8f, 11f))
                .width(1.dp)
                .height(size.h(10f, 1.6f, 20f))
                .background(colors.stroke),
        )
        V2Text(
            text = stringRes(com.shilapi.xcertplay.R.string.v2_brand_sub),
            size = size.w(10.5f, 1.05f, 13f),
            color = colors.text2,
        )
    }
}

@Composable
fun V2StatusPill(text: String, connected: Boolean, modifier: Modifier = Modifier) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val fg = if (connected) colors.ok else colors.text2
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(if (connected) colors.okSoft else colors.surface2)
            .border(1.dp, if (connected) colors.ok.copy(alpha = 0.24f) else colors.stroke, CircleShape)
            .padding(
                horizontal = if (size.portraitLarge) size.w(8f, 1.6f, 16f) else size.w(10f, 1.05f, 14f),
                vertical = if (size.portraitLarge) size.w(5f, 0.9f, 8f) else size.w(5f, 0.55f, 8f),
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(size.w(6f, 0.55f, 8f))
                .clip(CircleShape)
                .background(fg),
        )
        Spacer(Modifier.width(size.w(6f, 0.5f, 8f)))
        V2Text(text, size = if (size.portraitLarge) size.w(13f, 1.5f, 20f) else size.w(10.5f, 1.0f, 13f), color = fg)
    }
}

@Composable
fun V2IconButton(
    icon: V2Icon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LocalV2Colors.current.text,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val press = rememberV2Press()
    val button = if (size.portraitLarge) size.h(42f, 4.6f, 54f) else size.w(38f, 2.8f, 46f)
    Box(
        modifier = modifier
            .size(button)
            .graphicsLayer {
                scaleX = press.scale
                scaleY = press.scale
            }
            .clip(RoundedCornerShape(button * 0.34f))
            .background(colors.control)
            .border(1.dp, colors.controlStroke, RoundedCornerShape(button * 0.34f))
            .clickable(
                interactionSource = press.source,
                indication = ripple(color = colors.text),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = V2Icons.of(icon),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(button * if (size.portraitLarge) 0.42f else 0.47f),
        )
    }
}

@Composable
fun V2IconBadge(
    icon: V2Icon,
    tint: Color,
    modifier: Modifier = Modifier,
    sizeOverride: Dp? = null,
    iconOverride: Dp? = null,
) {
    val size = LocalV2Size.current
    val circle = sizeOverride ?: size.w(34f, 3.4f, 48f)
    val iconSize = iconOverride ?: (circle * 0.52f)
    val shape = RoundedCornerShape(circle * 0.32f)
    Box(
        modifier = modifier
            .size(circle)
            .clip(shape)
            .background(
                Brush.radialGradient(
                    colors = listOf(tint.copy(alpha = 0.40f), tint.copy(alpha = 0.10f)),
                ),
            )
            .border(1.dp, tint.copy(alpha = 0.42f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = V2Icons.of(icon),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun V2Stat(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    mono: Boolean = false,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Column(modifier = modifier) {
        V2Text(label, size = if (size.portraitLarge) size.w(12f, 1.4f, 20f) else size.w(10.5f, 0.95f, 13f), color = colors.text2)
        Spacer(Modifier.height(size.w(5f, 0.55f, 8f)))
        if (mono) {
            V2MonoText(
                value,
                size = if (size.portraitLarge) size.w(17f, 2.2f, 32f) else size.w(14f, 1.4f, 21f),
            )
        } else {
            V2Text(value, size = if (size.portraitLarge) size.w(16f, 2.1f, 30f) else size.w(14f, 1.35f, 20f), weight = FontWeight.Medium)
        }
    }
}

/** Tabular tech numerals for precision data readouts. */
@Composable
fun V2MonoText(text: String, modifier: Modifier = Modifier, size: Dp) {
    val colors = LocalV2Colors.current
    Text(
        text = text,
        modifier = modifier,
        color = colors.text,
        maxLines = 1,
        softWrap = false,
        style = TextStyle(
            fontSize = size.value.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.3.sp,
            // Tabular figures keep the readout from jittering without the wide mono glyphs.
            fontFeatureSettings = "tnum",
        ),
    )
}

@Composable
fun V2SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        V2Text(title, size = size.w(13f, 1.25f, 18f), weight = FontWeight.Medium)
        Spacer(Modifier.width(size.w(8f, 0.8f, 10f)))
        if (trailing != null) trailing() else Spacer(Modifier.weight(1f))
    }
}

/** A tinted dot used by section headers ("CAN 实时", chip labels, …). */
@Composable
fun V2Dot(color: Color, sizeDp: Dp = LocalV2Size.current.w(5f, 0.45f, 7f)) {
    Box(
        Modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(color),
    )
}

/**
 * A home entry tile. The prototype uses a vertical composition for the 2x2 portrait grid and a
 * horizontal, shorter tile for the four-across landscape row; [horizontal] selects that variant.
 */
@Composable
fun V2EntryTile(
    icon: V2Icon,
    title: String,
    subtitle: String,
    tint: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    badge: String? = null,
    highlight: Boolean = false,
    horizontal: Boolean = false,
    fillHeight: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val press = rememberV2Press()
    val large = size.portraitLarge && !horizontal
    val iconCircle = when {
        large -> size.w(64f, 6.8f, 104f)
        horizontal -> size.w(38f, 2.6f, 50f)
        else -> size.w(46f, 4.2f, 66f)
    }
    val radius = when {
        large -> size.w(24f, 2.6f, 34f)
        horizontal -> size.w(14f, 1.4f, 18f)
        else -> size.w(18f, 1.9f, 24f)
    }
    V2Panel(
        modifier = modifier
            .then(
                if (fillHeight) Modifier.fillMaxHeight()
                else Modifier.height(if (horizontal) size.h(64f, 11f, 132f) else size.h(64f, 15.5f, 140f)),
            )
            .graphicsLayer {
                scaleX = press.scale
                scaleY = press.scale
            }
            .clickable(
                interactionSource = press.source,
                indication = ripple(color = colors.text),
                enabled = enabled,
                onClick = onClick,
            ),
        radius = radius,
        borderColor = if (highlight) colors.accent.copy(alpha = 0.78f) else colors.hairline,
        glow = if (highlight) colors.accent.copy(alpha = 0.30f) else null,
    ) {
        if (large) {
            Box(Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = size.h(22f, 2.8f, 32f), horizontal = size.w(22f, 2.6f, 34f)),
                    verticalArrangement = Arrangement.spacedBy(size.h(12f, 1.5f, 20f), Alignment.CenterVertically),
                ) {
                    V2IconBadge(icon, tint, sizeOverride = iconCircle, iconOverride = iconCircle * 0.48f)
                    V2Text(title, size = size.w(23f, 2.9f, 40f), weight = FontWeight.SemiBold, maxLines = 1)
                    V2WideText(subtitle, size = size.w(12.5f, 1.6f, 24f), color = colors.text2, maxLines = 2)
                }
                if (badge != null) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = size.h(20f, 2.8f, 30f), end = size.w(20f, 2.6f, 30f)),
                    ) {
                        V2SmallBadge(badge, tint)
                    }
                }
            }
        } else if (horizontal) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(size.w(12f, 1.5f, 22f)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                V2IconBadge(icon, tint, sizeOverride = iconCircle, iconOverride = iconCircle * 0.48f)
                Spacer(Modifier.width(size.w(10f, 1.0f, 14f)))
                Column(Modifier.weight(1f)) {
                    V2Text(title, size = size.w(14f, 1.35f, 19f), weight = FontWeight.Medium)
                    Spacer(Modifier.height(size.w(3f, 0.3f, 4f)))
                    V2Text(subtitle, size = size.w(10.5f, 1.0f, 13f), color = colors.text3)
                }
                if (badge != null) {
                    Spacer(Modifier.width(size.w(8f, 0.7f, 10f)))
                    V2SmallBadge(badge, tint)
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(size.w(12f, 1.5f, 22f)),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    V2IconBadge(icon, tint, sizeOverride = iconCircle, iconOverride = iconCircle * 0.46f)
                    Spacer(Modifier.weight(1f))
                    if (badge != null) V2SmallBadge(badge, tint)
                }
                Column {
                    V2Text(title, size = size.w(16f, 1.5f, 24f), weight = FontWeight.SemiBold)
                    Spacer(Modifier.height(size.w(3f, 0.4f, 6f)))
                    V2WideText(subtitle, size = size.w(10.5f, 0.95f, 13f), color = colors.text2)
                }
            }
        }
    }
}


@Composable
fun V2SmallBadge(text: String, tint: Color) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Box(
        Modifier
            .clip(RoundedCornerShape(size.w(5f, 0.5f, 7f)))
            .background(tint.copy(alpha = 0.22f))
            .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(size.w(5f, 0.5f, 7f)))
            .padding(horizontal = size.w(7f, 0.65f, 10f), vertical = size.w(3f, 0.3f, 5f)),
    ) {
        V2Text(text, size = size.w(9f, 0.8f, 11f), color = tint)
    }
}

@Composable
fun V2PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val press = rememberV2Press()
    val height = size.h(44f, 6.4f, 64f)
    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = press.scale
                scaleY = press.scale
                alpha = if (enabled) 1f else 0.45f
            }
            .clip(RoundedCornerShape(height * 0.32f))
            .background(Brush.verticalGradient(listOf(colors.accent, colors.accent2)))
            .clickable(
                interactionSource = press.source,
                indication = ripple(color = colors.text),
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        V2Text(
            text = text,
            size = size.h(13f, 1.85f, 17f),
            color = if (enabled) Color.White else colors.text3,
            weight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun V2GhostButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val press = rememberV2Press()
    val height = size.h(44f, 6.4f, 64f)
    Box(
        modifier = modifier
            .height(height)
            .widthIn(min = size.h(64f, 8.5f, 100f))
            .graphicsLayer {
                scaleX = press.scale
                scaleY = press.scale
                alpha = if (enabled) 1f else 0.45f
            }
            .clip(RoundedCornerShape(height * 0.32f))
            .background(colors.control)
            .border(1.5.dp, colors.controlStroke, RoundedCornerShape(height * 0.32f))
            .clickable(
                interactionSource = press.source,
                indication = ripple(color = colors.text),
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        V2Text(
            text,
            size = size.h(13f, 1.85f, 17f),
            color = colors.text,
            weight = FontWeight.Medium,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = size.h(12f, 1.6f, 18f)),
        )
    }
}

/** Pill switch matching the prototype (track 40x23, thumb inset 3). */
@Composable
fun V2Switch(checked: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val trackW = size.w(40f, 3.4f, 54f)
    val trackH = trackW * 0.58f
    val thumb = trackH - trackW * 0.115f * 2
    val offset by animateFloatAsState(if (checked) 1f else 0f, label = "switch")
    Box(
        modifier = modifier
            .size(trackW, trackH)
            .clip(CircleShape)
            .background(if (checked) colors.accent else colors.control)
            .border(
                1.dp,
                if (checked) Color.Transparent else colors.controlStroke,
                CircleShape,
            )
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .padding(horizontal = trackW * 0.115f)
                .size(thumb)
                .offset(x = (trackW - thumb - trackW * 0.23f) * offset)
                .clip(CircleShape)
                .background(if (checked) Color.White else colors.text3.copy(alpha = 0.85f)),
        )
    }
}


@Composable
fun V2Segmented(
    options: List<SegmentOption>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(size.w(7f, 0.7f, 10f)))
            .background(colors.control)
            .border(1.dp, colors.controlStroke, RoundedCornerShape(size.w(7f, 0.7f, 10f)))
            .padding(size.w(2.5f, 0.25f, 3.5f)),
        horizontalArrangement = Arrangement.spacedBy(size.w(2f, 0.2f, 3f)),
    ) {
        options.forEach { option ->
            val active = option.value == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(size.w(5f, 0.5f, 7f)))
                    .background(if (active) colors.panel else Color.Transparent)
                    .border(
                        1.dp,
                        if (active) colors.controlStroke else Color.Transparent,
                        RoundedCornerShape(size.w(5f, 0.5f, 7f)),
                    )
                    .clickable { onSelect(option.value) }
                    .padding(
                        horizontal = size.w(10f, 0.9f, 14f),
                        vertical = size.w(5.5f, 0.5f, 8f),
                    ),
            ) {
                V2Text(
                    stringRes(option.labelRes),
                    size = size.w(11f, 1.02f, 14f),
                    color = if (active) colors.text else colors.text2,
                    weight = if (active) FontWeight.Medium else FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
fun V2Slider(progress: Float, onProgress: (Float) -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val density = LocalDensity.current
    val thumb = size.w(13f, 1.2f, 17f)
    val thumbPx = with(density) { thumb.toPx() }
    var widthPx by remember { mutableStateOf(0f) }
    Box(
        modifier = modifier
            .height(size.w(18f, 1.6f, 22f))
            .onSizeChanged { widthPx = it.width.toFloat() }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (widthPx > 0f) onProgress((offset.x / widthPx).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    if (widthPx > 0f) onProgress((change.position.x / widthPx).coerceIn(0f, 1f))
                }
            },
    ) {
        val trackHeight = size.w(4f, 0.35f, 5f)
        Box(
            Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .align(Alignment.CenterStart)
                .clip(CircleShape)
                .background(colors.control),
        )
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(trackHeight)
                .align(Alignment.CenterStart)
                .clip(CircleShape)
                .background(colors.accent),
        )
        val x = ((widthPx - thumbPx) * progress.coerceIn(0f, 1f)).roundToInt().coerceAtLeast(0)
        Box(
            Modifier
                .offset { IntOffset(x, 0) }
                .size(thumb)
                .align(Alignment.CenterStart)
                .clip(CircleShape)
                .background(colors.accent),
        )
    }
}

/** A settings row. Rows that open a sub-screen show the chevron affordance. */
@Composable
fun V2SettingRowView(
    row: SettingRow,
    onToggle: () -> Unit,
    onSegment: (String) -> Unit,
    onProgress: (Float) -> Unit,
    onAction: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val showChevron = row.chevron && (row.kind == RowKind.VALUE || row.kind == RowKind.ACTION)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = row.kind == RowKind.VALUE || row.kind == RowKind.ACTION || row.kind == RowKind.DANGER,
                onClick = {
                    if (row.kind == RowKind.ACTION || row.kind == RowKind.DANGER) onAction()
                },
            )
            .padding(
                horizontal = size.w(14f, 1.9f, 26f),
                vertical = size.w(16f, 2.4f, 26f),
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            V2Text(stringRes(row.titleRes), size = size.w(14f, 1.5f, 20f), weight = FontWeight.Medium, maxLines = 1)
            if (row.descriptionRes != 0) {
                Spacer(Modifier.height(size.w(2f, 0.25f, 4f)))
                V2WideText(
                    stringRes(row.descriptionRes),
                    size = size.w(10.5f, 1.1f, 14f),
                    color = colors.text2,
                    maxLines = 3,
                )
            }
        }
        Spacer(Modifier.width(size.w(10f, 0.9f, 14f)))
        when (row.kind) {
            RowKind.SWITCH -> V2Switch(row.checked, onToggle)
            RowKind.SEGMENT -> V2Segmented(row.options, row.segmentValue, onSegment)
            RowKind.SLIDER -> Row(verticalAlignment = Alignment.CenterVertically) {
                V2Slider(
                    row.progress,
                    onProgress,
                    Modifier.widthIn(min = size.w(84f, 9f, 150f), max = size.w(84f, 11f, 300f)),
                )
                Spacer(Modifier.width(size.w(6f, 0.5f, 8f)))
                V2Text(
                    "${(row.progress * 100).toInt()}%",
                    size = size.w(10.5f, 1.0f, 13f),
                    color = colors.text2,
                )
            }
            RowKind.VALUE, RowKind.ACTION -> {
                V2Text(
                    text = row.value.ifBlank { if (row.valueRes != 0) stringRes(row.valueRes) else "" },
                    size = size.w(11.5f, 1.05f, 15f),
                    color = colors.text,
                    maxLines = 1,
                    modifier = Modifier.widthIn(max = size.w(120f, 26f, 380f)),
                )
                if (showChevron) {
                    Spacer(Modifier.width(size.w(5f, 0.45f, 7f)))
                    Icon(
                        imageVector = V2Icons.of(V2Icon.Chevron),
                        contentDescription = null,
                        tint = colors.text2,
                        modifier = Modifier.size(size.w(12f, 1.1f, 15f)),
                    )
                }
            }
            RowKind.DANGER -> {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(size.w(7f, 0.7f, 10f)))
                        .background(colors.dangerSoft)
                        .border(1.dp, colors.danger.copy(alpha = 0.32f), RoundedCornerShape(size.w(7f, 0.7f, 10f)))
                        .clickable(onClick = onAction)
                        .padding(horizontal = size.w(10f, 1.0f, 14f), vertical = size.w(5f, 0.55f, 8f)),
                ) {
                    V2Text(
                        stringRes(row.actionRes),
                        size = size.w(11f, 1.05f, 14f),
                        color = colors.danger,
                        weight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

/** A titled settings group (icon + title + optional status chip). */
@Composable
fun V2SettingsGroupCard(
    group: SettingsGroup,
    onToggle: (String) -> Unit,
    onSegment: (String, String) -> Unit,
    onProgress: (String, Float) -> Unit,
    onAction: (SettingRow) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    V2Panel(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = size.w(14f, 1.9f, 26f),
                        vertical = size.w(11f, 1.35f, 18f),
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                V2IconBadge(
                    group.icon,
                    colors.accent,
                    sizeOverride = size.w(30f, 2.6f, 40f),
                    iconOverride = size.w(16f, 1.4f, 21f),
                )
                Spacer(Modifier.width(size.w(8f, 0.8f, 12f)))
                Column(Modifier.weight(1f)) {
                    V2Text(stringRes(group.titleRes), size = size.w(14f, 1.45f, 20f), weight = FontWeight.SemiBold)
                    Spacer(Modifier.height(size.w(2f, 0.25f, 4f)))
                    V2WideText(
                        stringRes(group.descriptionRes),
                        size = size.w(10f, 0.98f, 13f),
                        color = colors.text2,
                        maxLines = 3,
                    )
                }
                if (group.chipRes != 0) {
                    V2SmallBadge(
                        stringRes(group.chipRes),
                        if (group.chipOk) colors.ok else colors.text3,
                    )
                }
            }
            group.rows.forEachIndexed { index, row ->
                if (index > 0) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = size.w(14f, 1.9f, 26f))
                            .height(1.dp)
                            .background(colors.stroke),
                    )
                }
                V2SettingRowView(
                    row = row,
                    onToggle = { onToggle(row.id) },
                    onSegment = { onSegment(row.id, it) },
                    onProgress = { onProgress(row.id, it) },
                    onAction = { onAction(row) },
                )
            }
        }
    }
}

/** Bottom-sheet handle bar. */
@Composable
fun V2SheetHandle(modifier: Modifier = Modifier) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Box(
        modifier = modifier
            .width(size.w(42f, 4.6f, 64f))
            .height(size.w(4f, 0.4f, 5f))
            .clip(CircleShape)
            .background(colors.strokeStrong),
    )
}

/**
 * Shared centred modal: a dimming scrim plus a card sized against the artboard.
 *
 * The card keeps a stable minimum height so multi-step flows do not jump, and grows up to 86% of
 * the screen; callers put any long content in a scrollable child so a large font scale still fits.
 */
@Composable
fun V2ModalDialog(
    modifier: Modifier = Modifier,
    minHeightFraction: Float = 0f,
    onDismiss: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) { entrance.animateTo(1f, tween(durationMillis = 180)) }
    val width = when {
        size.portrait -> size.w(320f, 74f, 1100f)
        size.aspect <= 1.05f -> size.w(340f, 72f, 1000f)
        else -> size.w(560f, 46f, 1100f)
    }
    val padH = size.w(22f, 2.4f, 34f)
    val padV = size.w(18f, 2.0f, 28f)
    val maxHeight = size.height * 0.86f
    val minHeight = size.height * minHeightFraction
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.scrim.copy(alpha = colors.scrim.alpha * entrance.value))
            .clickable(enabled = onDismiss != null) { onDismiss?.invoke() },
        contentAlignment = Alignment.Center,
    ) {
        V2Panel(
            fill = colors.surface3,
            borderColor = colors.strokeStrong.copy(alpha = 0.42f),
            modifier = modifier
                .width(width)
                .heightIn(max = maxHeight)
                .animateContentSize()
                .graphicsLayer {
                    scaleX = 0.96f + 0.04f * entrance.value
                    scaleY = scaleX
                    alpha = entrance.value
                }
                .shadow(
                    elevation = size.w(22f, 2.6f, 34f),
                    shape = RoundedCornerShape(size.w(20f, 2.4f, 34f)),
                    clip = false,
                ),
            radius = size.w(20f, 2.4f, 34f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight, max = maxHeight - padV * 2)
                    .padding(horizontal = padH, vertical = padV),
                verticalArrangement = Arrangement.SpaceBetween,
                content = content,
            )
        }
    }
}

/** Confirmation dialog used for disconnect / factory reset. */
@Composable
fun V2ConfirmDialog(
    title: String,
    body: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    V2ModalDialog(modifier = modifier, minHeightFraction = 0f, onDismiss = onCancel) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            V2Text(title, size = size.w(18f, 2.0f, 26f), weight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            V2IconButton(V2Icon.Close, onCancel, tint = colors.text2)
        }
        V2WideText(body, size = size.w(11.5f, 1.1f, 15f), color = colors.text2, maxLines = 3)
        Row(horizontalArrangement = Arrangement.spacedBy(size.w(10f, 1.0f, 14f))) {
            V2GhostButton(
                text = stringRes(com.shilapi.xcertplay.R.string.v2_action_cancel),
                modifier = Modifier.weight(1f),
                onClick = onCancel,
            )
            Box(Modifier.weight(1f)) {
                if (danger) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(size.w(44f, 6.4f, 64f))
                            .clip(RoundedCornerShape(size.w(10f, 1.1f, 14f)))
                            .background(colors.danger)
                            .clickable(onClick = onConfirm),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            confirmText,
                            color = Color.White,
                            fontSize = size.w(12f, 1.1f, 15f).value.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                } else {
                    V2PrimaryButton(
                        text = confirmText,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onConfirm,
                    )
                }
            }
        }
    }
}

@Composable
private fun stringRes(id: Int): String =
    androidx.compose.ui.res.stringResource(id = id)
