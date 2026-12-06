package com.shilapi.xcertplay.ui.v2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.ui.v2.components.V2Brand
import com.shilapi.xcertplay.ui.v2.components.V2EntryCard
import com.shilapi.xcertplay.ui.v2.components.V2GhostButton
import com.shilapi.xcertplay.ui.v2.components.V2IconBadge
import com.shilapi.xcertplay.ui.v2.components.V2Panel
import com.shilapi.xcertplay.ui.v2.components.V2PrimaryButton
import com.shilapi.xcertplay.ui.v2.components.V2StatCell
import com.shilapi.xcertplay.ui.v2.components.V2StatusPill
import com.shilapi.xcertplay.ui.v2.design.LocalV2Colors
import com.shilapi.xcertplay.ui.v2.design.LocalV2Dimens
import com.shilapi.xcertplay.ui.v2.design.V2Icons
import com.shilapi.xcertplay.ui.v2.model.ConnectionKind
import com.shilapi.xcertplay.ui.v2.model.HomeUiState
import java.util.concurrent.TimeUnit

/** Home screen of the redesigned shell: status bar, hero, vehicle card and the 2x2 entries. */
@Composable
fun HomeContent(
    state: HomeUiState,
    night: Boolean,
    onToggleTheme: () -> Unit,
    onWireless: () -> Unit,
    onUsb: () -> Unit,
    onDisconnect: () -> Unit,
    onSettings: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    var confirmDisconnect by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(horizontal = dimens.gutter)) {
        HomeTopBar(state = state, night = night, onToggleTheme = onToggleTheme)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = dimens.sectionGap, bottom = dimens.sectionGap),
            verticalArrangement = Arrangement.spacedBy(dimens.sectionGap),
        ) {
            HeroCard(state = state)
            CarCard(state = state)
            EntryGrid(
                state = state,
                onWireless = onWireless,
                onUsb = onUsb,
                onDisconnect = { confirmDisconnect = true },
                onSettings = onSettings,
            )
        }
        HomeFooter(state = state)
    }

    if (confirmDisconnect) {
        ConfirmDisconnectDialog(
            onDismiss = { confirmDisconnect = false },
            onConfirm = {
                confirmDisconnect = false
                onDisconnect()
            },
        )
    }
}

@Composable
private fun HomeTopBar(state: HomeUiState, night: Boolean, onToggleTheme: () -> Unit) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    val pillText = when {
        state.connected -> if (state.kind == ConnectionKind.USB) {
            stringResource(R.string.v2_status_usb)
        } else {
            stringResource(R.string.v2_status_wireless)
        }
        state.connecting -> stringResource(R.string.v2_usb_connecting)
        else -> stringResource(R.string.v2_status_waiting)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimens.statusBarHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        V2Brand()
        Spacer(Modifier.weight(1f))
        V2StatusPill(text = pillText, connected = state.connected)
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(dimens.iconCircle)
                .background(colors.surface, CircleShape)
                .clickable(onClick = onToggleTheme),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (night) V2Icons.Sun else V2Icons.Moon,
                contentDescription = stringResource(
                    if (night) R.string.v2_toggle_theme_day else R.string.v2_toggle_theme_night,
                ),
                tint = colors.text2,
                modifier = Modifier.size(dimens.iconSize),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = currentClock(),
                color = colors.text,
                fontSize = dimens.fontBody.value.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun HeroCard(state: HomeUiState) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    PanelWithGlow {
        if (state.connected) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.v2_hero_connected_label),
                    color = colors.accent,
                    fontSize = dimens.fontTiny.value.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.v2_hero_connected_status),
                    color = colors.ok,
                    fontSize = dimens.fontTiny.value.sp,
                    modifier = Modifier
                        .background(colors.okSoft, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = state.phoneName.ifBlank { stringResource(R.string.v2_value_unknown) },
                color = colors.text,
                fontSize = dimens.heroTitle.value.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            val kindLabel = if (state.kind == ConnectionKind.USB) {
                stringResource(R.string.v2_entry_usb)
            } else {
                stringResource(R.string.v2_entry_wireless)
            }
            Text(
                stringResource(R.string.v2_hero_connected_meta, kindLabel, elapsed(state.connectedSinceMillis)),
                color = colors.text2,
                fontSize = dimens.fontSmall.value.sp,
            )
            Spacer(Modifier.height(dimens.sectionGap))
            Row(horizontalArrangement = Arrangement.spacedBy(dimens.entryGap)) {
                V2StatCell(stringResource(R.string.v2_stat_hotspot), state.hotspotName.ifBlank { "—" }, Modifier.weight(1f))
                V2StatCell(
                    stringResource(R.string.v2_stat_bluetooth),
                    stringResource(if (state.bluetoothConnected) R.string.v2_value_on else R.string.v2_value_off),
                    Modifier.weight(1f),
                )
                V2StatCell(stringResource(R.string.v2_stat_phone), state.phoneName.ifBlank { "—" }, Modifier.weight(1f))
                V2StatCell(stringResource(R.string.v2_stat_battery), "${state.battery}%", Modifier.weight(1f))
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                V2IconBadge(icon = V2Icons.Spark, tint = colors.accent)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.v2_hero_disconnected_title),
                        color = colors.text,
                        fontSize = dimens.heroTitle.value.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.v2_hero_disconnected_sub),
                        color = colors.text2,
                        fontSize = dimens.fontSmall.value.sp,
                    )
                }
            }
            Spacer(Modifier.height(dimens.sectionGap))
            Row(horizontalArrangement = Arrangement.spacedBy(dimens.entryGap)) {
                V2StatCell(stringResource(R.string.v2_stat_hotspot), state.hotspotName.ifBlank { "—" }, Modifier.weight(1f))
                V2StatCell(
                    stringResource(R.string.v2_stat_last_connection),
                    state.lastUsedLabel?.let { stringResource(it) } ?: stringResource(R.string.v2_value_unknown),
                    Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CarCard(state: HomeUiState) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    V2Panel {
        Column(Modifier.padding(dimens.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.v2_car_title),
                    color = colors.text,
                    fontSize = dimens.fontRow.value.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    stringResource(R.string.v2_car_more),
                    color = colors.text3,
                    fontSize = dimens.fontSmall.value.sp,
                )
                Icon(
                    imageVector = V2Icons.ChevronRight,
                    contentDescription = null,
                    tint = colors.text3,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            if (!state.car.available) {
                Text(
                    stringResource(R.string.v2_car_hidden),
                    color = colors.text3,
                    fontSize = dimens.fontSmall.value.sp,
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(dimens.entryGap)) {
                    V2StatCell(
                        stringResource(R.string.v2_car_speed),
                        "${state.car.speedKmh} ${stringResource(R.string.v2_car_kmh)}",
                        Modifier.weight(1f),
                    )
                    V2StatCell(
                        stringResource(R.string.v2_car_rpm),
                        "${state.car.rpm} ${stringResource(R.string.v2_car_rpm_unit)}",
                        Modifier.weight(1f),
                    )
                    V2StatCell(
                        stringResource(R.string.v2_car_ac),
                        stringResource(if (state.car.acOn) R.string.v2_value_on else R.string.v2_car_ac_off),
                        Modifier.weight(1f),
                    )
                    V2StatCell(
                        stringResource(R.string.v2_car_window),
                        stringResource(if (state.car.windowsClosed) R.string.v2_car_window_closed else R.string.v2_value_off),
                        Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun EntryGrid(
    state: HomeUiState,
    onWireless: () -> Unit,
    onUsb: () -> Unit,
    onDisconnect: () -> Unit,
    onSettings: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    Column(verticalArrangement = Arrangement.spacedBy(dimens.entryGap)) {
        Row(horizontalArrangement = Arrangement.spacedBy(dimens.entryGap)) {
            V2EntryCard(
                icon = V2Icons.Wifi,
                title = stringResource(R.string.v2_entry_wireless),
                subtitle = stringResource(R.string.v2_entry_wireless_sub),
                tint = colors.accent,
                modifier = Modifier.weight(1f),
                enabled = !state.connected,
                onClick = onWireless,
            )
            V2EntryCard(
                icon = V2Icons.Usb,
                title = stringResource(R.string.v2_entry_usb),
                subtitle = stringResource(R.string.v2_entry_usb_sub),
                tint = colors.cyan,
                modifier = Modifier.weight(1f),
                enabled = !state.connected,
                onClick = onUsb,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(dimens.entryGap)) {
            V2EntryCard(
                icon = V2Icons.Power,
                title = stringResource(R.string.v2_entry_disconnect),
                subtitle = stringResource(R.string.v2_entry_disconnect_sub),
                tint = colors.danger,
                modifier = Modifier.weight(1f),
                enabled = state.connected || state.connecting,
                onClick = onDisconnect,
            )
            V2EntryCard(
                icon = V2Icons.Sliders,
                title = stringResource(R.string.v2_entry_settings),
                subtitle = stringResource(R.string.v2_entry_settings_sub),
                tint = colors.accent,
                modifier = Modifier.weight(1f),
                onClick = onSettings,
            )
        }
    }
}

@Composable
private fun HomeFooter(state: HomeUiState) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimens.footerHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        FooterDot(
            label = stringResource(R.string.v2_footer_version, state.versionName),
            color = colors.text3,
        )
        FooterDot(
            label = "${stringResource(R.string.v2_footer_hotspot)} · " +
                stringResource(if (state.hotspotActive) R.string.v2_value_on else R.string.v2_value_off),
            color = if (state.hotspotActive) colors.ok else colors.text3,
        )
        FooterDot(
            label = "${stringResource(R.string.v2_footer_autoreconnect)} · " +
                stringResource(if (state.autoReconnect) R.string.v2_value_on else R.string.v2_value_off),
            color = colors.text3,
        )
    }
}

@Composable
private fun FooterDot(label: String, color: Color) {
    val dimens = LocalV2Dimens.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(4.dp).background(color, CircleShape))
        Spacer(Modifier.width(5.dp))
        Text(label, color = color, fontSize = dimens.fontTiny.value.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PanelWithGlow(content: @Composable () -> Unit) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    V2Panel(color = colors.panel) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(colors.heroGlow, Color.Transparent)),
                    RoundedCornerShape(dimens.cardRadius),
                )
                .padding(dimens.heroPadding),
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun ConfirmDisconnectDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.scrim)
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        V2Panel(modifier = Modifier.widthIn(max = 380.dp).clickable(enabled = false) {}) {
            Column(Modifier.padding(dimens.cardPadding)) {
                Text(
                    stringResource(R.string.v2_disconnect_title),
                    color = colors.text,
                    fontSize = dimens.fontTitle.value.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.v2_disconnect_message),
                    color = colors.text2,
                    fontSize = dimens.fontSmall.value.sp,
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    V2GhostButton(stringResource(R.string.v2_cancel), Modifier.weight(1f), onClick = onDismiss)
                    V2PrimaryButton(
                        stringResource(R.string.v2_disconnect_confirm),
                        Modifier.weight(1f),
                        onClick = onConfirm,
                    )
                }
            }
        }
    }
}

private fun currentClock(): String {
    val now = java.util.Calendar.getInstance()
    val hour = now.get(java.util.Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
    val minute = now.get(java.util.Calendar.MINUTE).toString().padStart(2, '0')
    return "$hour:$minute"
}

private fun elapsed(since: Long?): String {
    if (since == null) return "00:00"
    val millis = (System.currentTimeMillis() - since).coerceAtLeast(0)
    val hours = TimeUnit.MILLISECONDS.toHours(millis)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
    return if (hours > 0) {
        String.format(java.util.Locale.US, "%02d:%02d", hours, minutes)
    } else {
        String.format(java.util.Locale.US, "00:%02d", minutes)
    }
}
