package com.shilapi.xcertplay.ui.v2.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.ui.v2.design.LocalV2Colors
import com.shilapi.xcertplay.ui.v2.design.LocalV2Dimens
import com.shilapi.xcertplay.ui.v2.design.V2Icons
import com.shilapi.xcertplay.ui.v2.model.RowKind
import com.shilapi.xcertplay.ui.v2.model.SettingRow
import com.shilapi.xcertplay.ui.v2.model.SettingsGroup

/** Rounded DiPlay panel: the basic card of the redesigned shell. */
@Composable
fun V2Panel(
    modifier: Modifier = Modifier,
    color: Color = LocalV2Colors.current.surface,
    radius: Dp? = null,
    border: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimens = LocalV2Dimens.current
    val colors = LocalV2Colors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(radius ?: dimens.cardRadius),
        color = color,
        border = if (border) BorderStroke(1.dp, colors.stroke) else null,
        tonalElevation = 0.dp,
        content = { Column(content = content) },
    )
}

/** Circular icon badge with the prototype's tinted 13% fill. */
@Composable
fun V2IconBadge(
    icon: ImageVector,
    tint: Color,
    size: Dp? = null,
    iconSize: Dp? = null,
) {
    val dimens = LocalV2Dimens.current
    Box(
        modifier = Modifier
            .size(size ?: dimens.iconCircle)
            .background(tint.copy(alpha = 0.14f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize ?: dimens.iconSize),
        )
    }
}

@Composable
fun V2Brand(mark: String = "D") {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(dimens.brandMark)
                .background(
                    Brush.linearGradient(listOf(colors.accent, colors.accent2)),
                    RoundedCornerShape(9.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(mark, color = Color.White, fontSize = (dimens.brandName.value * 0.85f).sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = stringResource(R.string.v2_brand_name),
                color = colors.text,
                fontSize = dimens.brandName.value.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.v2_brand_sub),
                color = colors.text3,
                fontSize = dimens.brandSub.value.sp,
            )
        }
    }
}

/** Slim status pill used by the top bar. */
@Composable
fun V2StatusPill(text: String, connected: Boolean, modifier: Modifier = Modifier) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    val tint = if (connected) colors.ok else colors.text2
    Row(
        modifier = modifier
            .background(tint.copy(alpha = 0.12f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).background(tint, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(text, color = tint, fontSize = dimens.fontTiny.value.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun V2SectionHeader(title: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title,
            color = colors.text3,
            fontSize = dimens.fontSmall.value.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.weight(1f))
        action?.invoke()
    }
}

/** A stat cell inside the hero card: label above, value below. */
@Composable
fun V2StatCell(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    Column(modifier) {
        Text(label, color = colors.text3, fontSize = dimens.fontTiny.value.sp)
        Spacer(Modifier.height(2.dp))
        Text(
            value,
            color = colors.text,
            fontSize = dimens.fontBody.value.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 2x2 home entry card: icon, title, subtitle and optional badge. */
@Composable
fun V2EntryCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    badge: String? = null,
    onClick: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    V2Panel(modifier = modifier.height(dimens.entryHeight)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = dimens.cardPadding, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            V2IconBadge(icon = icon, tint = if (enabled) tint else colors.text3)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        color = if (enabled) colors.text else colors.text3,
                        fontSize = dimens.fontBody.value.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (badge != null) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            badge,
                            color = colors.accent,
                            fontSize = dimens.fontTiny.value.sp,
                            modifier = Modifier
                                .background(colors.accentSoft, CircleShape)
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    color = colors.text3,
                    fontSize = dimens.fontTiny.value.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Primary filled action button. */
@Composable
fun V2PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = if (enabled) colors.accent else colors.surface3,
        border = null,
        onClick = onClick,
        enabled = enabled,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text,
                color = if (enabled) Color.White else colors.text3,
                fontSize = dimens.fontBody.value.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Secondary ghost button used in sheets and wizards. */
@Composable
fun V2GhostButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.stroke),
        onClick = onClick,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text,
                color = colors.text2,
                fontSize = dimens.fontBody.value.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
            )
        }
    }
}

/** One settings group card: header label plus rows. */
@Composable
fun V2SettingsGroupCard(group: SettingsGroup, onRow: (String, Boolean, Float) -> Unit) {
    val dimens = LocalV2Dimens.current
    Column {
        V2SectionHeader(stringResource(group.titleRes))
        Spacer(Modifier.height(6.dp))
        V2Panel {
            group.rows.forEachIndexed { index, row ->
                SettingRowView(row, onRow)
                if (index != group.rows.lastIndex) {
                    androidx.compose.material3.HorizontalDivider(color = LocalV2Colors.current.stroke)
                }
            }
        }
        Spacer(Modifier.height(dimens.sectionGap))
    }
}

@Composable
private fun SettingRowView(row: SettingRow, onRow: (String, Boolean, Float) -> Unit) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    val valueText = row.valueRes?.let { stringResource(it) } ?: row.value
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = row.kind != RowKind.SLIDER) { onRow(row.id, !row.checked, -1f) }
            .padding(horizontal = dimens.cardPadding, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(row.titleRes),
                    color = if (row.danger) colors.danger else colors.text,
                    fontSize = dimens.fontRow.value.sp,
                    fontWeight = FontWeight.Medium,
                )
                row.chip?.let {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        it,
                        color = colors.accent,
                        fontSize = dimens.fontTiny.value.sp,
                        modifier = Modifier
                            .background(colors.accentSoft, CircleShape)
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                }
            }
            when (row.kind) {
                RowKind.SWITCH -> Switch(
                    checked = row.checked,
                    onCheckedChange = { onRow(row.id, it, -1f) },
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.accent),
                )
                RowKind.VALUE, RowKind.ACTION, RowKind.DANGER -> Row(verticalAlignment = Alignment.CenterVertically) {
                    if (valueText.isNotEmpty()) {
                        Text(
                            valueText,
                            color = colors.text3,
                            fontSize = dimens.fontSmall.value.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    Icon(
                        imageVector = V2Icons.ChevronRight,
                        contentDescription = null,
                        tint = colors.text3,
                        modifier = Modifier.size(18.dp),
                    )
                }
                RowKind.SEGMENT -> Row {
                    listOf(
                        stringResource(R.string.v2_theme_light),
                        stringResource(R.string.v2_theme_dark),
                    ).forEachIndexed { index, option ->
                        val selected = (valueText == option)
                        Text(
                            option,
                            color = if (selected) Color.White else colors.text2,
                            fontSize = dimens.fontSmall.value.sp,
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .background(
                                    if (selected) colors.accent else colors.surface2,
                                    CircleShape,
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                RowKind.SLIDER -> {
                    Slider(
                        value = row.progress,
                        onValueChange = { onRow(row.id, false, it) },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(28.dp),
                        colors = androidx.compose.material3.SliderDefaults.colors(
                            thumbColor = colors.accent,
                            activeTrackColor = colors.accent,
                            inactiveTrackColor = colors.surface3,
                        ),
                    )
                }
            }
        }
        if (row.kind == RowKind.SLIDER) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("0", color = colors.text3, fontSize = dimens.fontTiny.value.sp)
                Text(valueText, color = colors.text3, fontSize = dimens.fontTiny.value.sp)
                Text("100", color = colors.text3, fontSize = dimens.fontTiny.value.sp)
            }
        }
    }
}
