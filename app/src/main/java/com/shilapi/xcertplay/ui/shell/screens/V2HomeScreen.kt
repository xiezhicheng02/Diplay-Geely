package com.shilapi.xcertplay.ui.shell.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shilapi.xcertplay.ui.shell.components.V2Brand
import com.shilapi.xcertplay.ui.shell.components.V2Dot
import com.shilapi.xcertplay.ui.shell.components.V2EntryTile
import com.shilapi.xcertplay.ui.shell.components.V2IconBadge
import com.shilapi.xcertplay.ui.shell.components.V2IconButton
import com.shilapi.xcertplay.ui.shell.components.V2Panel
import com.shilapi.xcertplay.ui.shell.components.V2Stat
import com.shilapi.xcertplay.ui.shell.components.V2StatusPill
import com.shilapi.xcertplay.ui.shell.components.V2Text
import com.shilapi.xcertplay.ui.shell.design.LocalV2Colors
import com.shilapi.xcertplay.ui.shell.design.LocalV2Size
import com.shilapi.xcertplay.ui.shell.design.V2Icon
import com.shilapi.xcertplay.ui.shell.design.V2Icons
import com.shilapi.xcertplay.ui.shell.model.ConnectionKind
import com.shilapi.xcertplay.ui.shell.model.HomeUiState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * The redesigned home screen, ported from `build/proto/portrait.js` (`render()`):
 * status bar, hero connection card, vehicle card, entry grid and footer.
 *
 * Layout follows the prototype container queries: a 2x2 tile grid on portrait screens, a single
 * row of four short tiles on wide landscape screens. Everything is scrollable when the window is
 * shorter than the content.
 */
@Composable
fun HomeContent(
    state: HomeUiState,
    night: Boolean,
    onToggleTheme: () -> Unit,
    onWireless: () -> Unit,
    onUsb: () -> Unit,
    onDisconnect: () -> Unit,
    onSettings: () -> Unit,
    onReopenSession: () -> Unit = {},
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val gutter = size.w(14f, 2.4f, 30f)
    val showFooter = size.portraitLarge || size.landscapeWide
    Column(Modifier.fillMaxSize()) {
        HomeStatusBar(state, night, onToggleTheme)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(
                    if (size.portraitLarge || size.landscapeWide) Modifier else Modifier.verticalScroll(
                        rememberScrollState()
                    )
                )
                .padding(horizontal = if (size.portraitLarge) size.w(22f, 2.8f, 42f) else gutter)
                .padding(
                    top = if (size.portraitLarge) size.h(18f, 2.2f, 26f) else size.h(
                        8f,
                        1.2f,
                        16f
                    )
                ),
            verticalArrangement = Arrangement.spacedBy(
                if (size.portraitLarge) size.h(16f, 2.2f, 24f) else size.h(10f, 1.6f, 18f)
            ),
        ) {
            HeroCard(state, onReopenSession)
            if (state.showVehicle) {
                VehicleCard(state)
            }
            EntryGrid(
                modifier = if (size.portraitLarge || size.landscapeWide) Modifier.weight(1f) else Modifier,
                fillHeight = size.landscapeWide,
                state = state,
                onWireless = onWireless,
                onUsb = onUsb,
                onDisconnect = onDisconnect,
                onSettings = onSettings,
            )
            if (!showFooter) Spacer(Modifier.height(size.h(4f, 0.8f, 10f)))
        }
        if (showFooter) {
            Footer(state, modifier = Modifier.padding(horizontal = gutter))
        }
    }
}

@Composable
private fun HomeStatusBar(state: HomeUiState, night: Boolean, onToggleTheme: () -> Unit) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val gutter = size.w(14f, 2.4f, 30f)
    // Status pill and theme button share one height so the bar reads as a single row.
    val controlHeight = when {
        size.portraitLarge -> size.h(52f, 6.2f, 66f)
        size.landscapeWide -> size.h(42f, 5.0f, 52f)
        else -> size.h(38f, 4.6f, 48f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (size.portraitLarge) size.h(66f, 7.4f, 92f) else size.h(46f, 7.2f, 62f))
            .padding(horizontal = if (size.portraitLarge) size.w(22f, 2.8f, 40f) else gutter)
            .padding(top = size.h(6f, 1.0f, 12f), bottom = size.h(2f, 0.4f, 6f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        V2Brand()
        Spacer(Modifier.weight(1f))
        val connected = state.connected
        V2StatusPill(
            text = when {
                connected && state.kind == ConnectionKind.USB -> "CarPlay · USB"
                connected -> "CarPlay · 无线"
                state.connecting -> "正在连接"
                else -> "等待连接"
            },
            connected = connected,
            height = controlHeight,
        )
        Spacer(Modifier.width(size.w(8f, 0.8f, 12f)))
        V2IconButton(
            icon = if (night) V2Icon.Sun else V2Icon.Moon,
            onClick = onToggleTheme,
            height = controlHeight,
        )
        Spacer(Modifier.width(size.w(8f, 0.8f, 12f)))
        ClockLabels(state.clock24h)
    }
}

@Composable
private fun ClockLabels(use24h: Boolean) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    // The status bar used to read the wall clock only when something else recomposed the screen,
    // which froze the time while Home sat idle. A one-second tick keeps minute changes exact.
    val now by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            value = System.currentTimeMillis()
            delay(1_000)
        }
    }
    Column(horizontalAlignment = Alignment.End) {
        V2Text(
            clockText(use24h, now),
            size = if (size.portraitLarge) size.w(19f, 2.2f, 30f) else size.w(13f, 1.3f, 18f),
            weight = FontWeight.SemiBold,
        )
        V2Text(
            clockDateText(now),
            size = if (size.portraitLarge) size.w(11f, 1.25f, 16f) else size.w(9.5f, 0.95f, 12f),
            color = colors.text2,
        )
    }
}

@Composable
private fun HeroCard(state: HomeUiState, onReopenSession: () -> Unit) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val accent = if (state.connected) colors.ok else colors.accent
    val elapsed by produceState(
        initialValue = elapsedLabel(state.connectedSinceMillis),
        key1 = state.connectedSinceMillis,
        key2 = state.connected,
    ) {
        while (state.connected) {
            value = elapsedLabel(state.connectedSinceMillis)
            delay(1_000)
        }
    }
    V2Panel(
        modifier = Modifier.clickable(enabled = state.connected) { onReopenSession() },
        glow = colors.cyan.copy(alpha = 0.42f),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(
                    vertical = if (size.portraitLarge) size.h(26f, 3.6f, 40f) else size.w(
                        16f,
                        2.4f,
                        30f
                    ),
                    horizontal = if (size.portraitLarge) size.w(26f, 3.0f, 42f) else size.w(
                        16f,
                        2.4f,
                        30f
                    ),
                ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                V2IconBadge(
                    icon = V2Icon.Spark,
                    tint = accent,
                    sizeOverride = if (size.portraitLarge) size.w(60f, 6.6f, 88f) else size.w(
                        44f,
                        5f,
                        78f
                    ),
                    iconOverride = if (size.portraitLarge) size.w(30f, 3.3f, 44f) else size.w(
                        22f,
                        2.4f,
                        40f
                    ),
                )
                Spacer(Modifier.width(size.w(12f, 1.2f, 18f)))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        V2Dot(
                            color = if (state.connected) colors.ok else colors.text3,
                            sizeDp = if (size.portraitLarge) size.w(6f, 0.55f, 8f) else size.w(
                                5f,
                                0.45f,
                                7f
                            ),
                        )
                        Spacer(Modifier.width(size.w(6f, 0.5f, 8f)))
                        V2Text(
                            if (state.connected) "CARPLAY · 已连接" else "尚未连接设备",
                            size = if (size.portraitLarge) size.w(
                                12f,
                                1.45f,
                                20f
                            ) else size.w(10.5f, 0.95f, 13f),
                            color = if (state.connected) colors.ok else colors.text3,
                            weight = FontWeight.Medium,
                            letterSpacing = 1.2.sp,
                        )
                    }
                    Spacer(Modifier.height(size.w(4f, 0.4f, 7f)))
                    V2Text(
                        if (state.connected && state.phoneName.isNotBlank()) state.phoneName else "未连接设备",
                        size = if (size.portraitLarge) size.w(34f, 4.4f, 60f) else size.w(
                            24f,
                            3.4f,
                            46f
                        ),
                        weight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
                if (state.connected) {
                    Spacer(Modifier.weight(1f))
                    V2Text(
                        "进入投屏",
                        size = if (size.portraitLarge) size.w(12f, 1.45f, 20f) else size.w(10.5f, 0.95f, 13f),
                        color = colors.ok,
                        weight = FontWeight.Medium,
                    )
                    Spacer(Modifier.width(size.w(4f, 0.4f, 6f)))
                    Icon(
                        V2Icons.of(V2Icon.Chevron),
                        contentDescription = null,
                        tint = colors.ok,
                        modifier = Modifier.size(size.w(11f, 0.95f, 14f)),
                    )
                }
            }
            Spacer(Modifier.height(size.w(8f, 0.9f, 14f)))
            Text(
                text = if (state.connected) {
                    buildAnnotatedString {
                        append(connectionLabel(state.kind))
                        append(" · 已连接 ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Medium, color = colors.text)) {
                            append(elapsed)
                        }
                    }
                } else {
                    buildAnnotatedString {
                        append("从下方选择一种方式开始连接 · 上次使用 ")
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.SemiBold,
                                color = colors.text
                            )
                        ) {
                            append(state.lastPhone)
                        }
                    }
                },
                color = colors.text2,
                fontSize = (if (size.portraitLarge) size.w(14f, 1.85f, 26f) else size.w(
                    10.5f,
                    1.05f,
                    14f
                )).value.sp,
                maxLines = 2,
            )
            Spacer(Modifier.height(size.w(14f, 1.6f, 24f)))
            val stats = if (state.connected) {
                listOf(
                    "热点名称" to state.hotspotSsid,
                    "蓝牙" to "已连接",
                    "连接手机" to state.phoneName.ifBlank { state.lastPhone },
                    "信号 · 电量" to "${signalBars(state.signal)} · ${state.battery}%",
                )
            } else {
                listOf(
                    "热点名称" to "${state.hotspotSsid} · ${state.hotspotBand}",
                    "蓝牙" to "已配对",
                    "连接手机" to "未连接",
                    "上次连接" to "${state.lastPhone} · ${lastConnectedLabel(state)}",
                )
            }
            if (size.aspect <= 1f) {
                Column(verticalArrangement = Arrangement.spacedBy(size.w(10f, 1.1f, 16f))) {
                    Row(horizontalArrangement = Arrangement.spacedBy(size.w(10f, 1.1f, 16f))) {
                        V2Stat(Modifier.weight(1f), stats[0].first, stats[0].second)
                        V2Stat(Modifier.weight(1f), stats[1].first, stats[1].second)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(size.w(10f, 1.1f, 16f))) {
                        V2Stat(Modifier.weight(1f), stats[2].first, stats[2].second)
                        V2Stat(Modifier.weight(1f), stats[3].first, stats[3].second)
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(size.w(10f, 1.1f, 16f))) {
                    stats.forEach { (label, value) ->
                        V2Stat(Modifier.weight(1f), label, value)
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleCard(state: HomeUiState) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    V2Panel {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(
                    vertical = if (size.portraitLarge) size.h(20f, 2.8f, 30f) else size.w(
                        14f,
                        1.9f,
                        24f
                    ),
                    horizontal = if (size.portraitLarge) size.w(22f, 2.6f, 36f) else size.w(
                        14f,
                        1.9f,
                        24f
                    ),
                ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                V2Text(
                    "车辆信息",
                    size = if (size.portraitLarge) size.w(14f, 1.7f, 26f) else size.w(
                        13f,
                        1.25f,
                        18f
                    ),
                    weight = FontWeight.Medium,
                )
                Spacer(Modifier.width(size.w(8f, 0.8f, 10f)))
                Box(
                    Modifier
                        .size(size.w(5f, 0.45f, 7f))
                        .clip(CircleShape)
                        .background(colors.ok),
                )
                Spacer(Modifier.width(size.w(5f, 0.45f, 7f)))
                V2Text(
                    "CAN 实时",
                    size = if (size.portraitLarge) size.w(11f, 1.35f, 19f) else size.w(
                        9f,
                        0.85f,
                        12f
                    ),
                    color = colors.text2
                )
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    V2Text("更多", size = size.w(10f, 0.95f, 13f), color = colors.text2)
                    Spacer(Modifier.width(size.w(3f, 0.3f, 4f)))
                    Icon(
                        V2Icons.of(V2Icon.Chevron),
                        contentDescription = null,
                        tint = colors.text2,
                        modifier = Modifier.size(size.w(11f, 0.95f, 14f))
                    )
                }
            }
            Spacer(Modifier.height(size.w(12f, 1.3f, 18f)))
            val car = state.car
            if (car == null || !car.available) {
                V2Text("车辆信息未连接", size = size.w(10.5f, 1.0f, 13f), color = colors.text2)
            } else {
                val stats = listOf(
                    "车速" to (car.speedKmh?.let { "$it km/h" } ?: "--"),
                    "转速" to (car.rpm?.let { "$it rpm" } ?: "--"),
                    "空调" to when {
                        car.acOn == null -> "--"
                        car.acOn == false -> "关"
                        car.acTemp != null -> "开 · ${car.acTemp}°C"
                        else -> "开"
                    },
                    "车窗" to when (val open = car.windowsOpen) {
                        null -> "--"
                        0 -> "全部关闭"
                        else -> "$open 扇开启"
                    },
                )
                if (size.portrait) {
                    Column(verticalArrangement = Arrangement.spacedBy(size.w(10f, 1.1f, 16f))) {
                        Row(horizontalArrangement = Arrangement.spacedBy(size.w(10f, 1.1f, 16f))) {
                            V2Stat(Modifier.weight(1f), stats[0].first, stats[0].second, mono = true)
                            V2Stat(Modifier.weight(1f), stats[1].first, stats[1].second, mono = true)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(size.w(10f, 1.1f, 16f))) {
                            V2Stat(Modifier.weight(1f), stats[2].first, stats[2].second, mono = true)
                            V2Stat(Modifier.weight(1f), stats[3].first, stats[3].second, mono = true)
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(size.w(10f, 1.1f, 16f))) {
                        stats.forEach { (label, value) ->
                            V2Stat(
                                Modifier.weight(1f),
                                label,
                                value,
                                mono = true,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EntryGrid(
    modifier: Modifier = Modifier,
    fillHeight: Boolean = false,
    state: HomeUiState,
    onWireless: () -> Unit,
    onUsb: () -> Unit,
    onDisconnect: () -> Unit,
    onSettings: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val gap = size.w(10f, 1.5f, 16f)
    val connected = state.connected
    val wirelessTitle = transportEntryTitle(connected, wireless = true)
    val usbTitle = transportEntryTitle(connected, wireless = false)
    val wirelessSub = if (connected) {
        transportConnectedSubtitle(state.phoneName)
    } else {
        "上次：${state.lastPhone} · ${lastConnectedLabel(state)}"
    }
    val usbSub = if (connected) {
        transportConnectedSubtitle(state.phoneName)
    } else {
        "插入数据线，自动启动 CarPlay"
    }
    if (size.portraitLarge) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(gap)) {
                V2EntryTile(
                    icon = V2Icon.Wifi,
                    title = wirelessTitle,
                    subtitle = wirelessSub,
                    tint = colors.accent,
                    modifier = Modifier.weight(1f),
                    fillHeight = true,
                    badge = if (connected) "已连接" else "推荐",
                    highlight = !connected || state.kind != ConnectionKind.USB,
                    onClick = onWireless,
                )
                V2EntryTile(
                    icon = V2Icon.Usb,
                    title = usbTitle,
                    subtitle = usbSub,
                    tint = colors.cyan,
                    modifier = Modifier.weight(1f),
                    fillHeight = true,
                    badge = if (connected && state.kind == ConnectionKind.USB) "已连接" else null,
                    highlight = connected && state.kind == ConnectionKind.USB,
                    onClick = onUsb,
                )
            }
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(gap)) {
                V2EntryTile(
                    icon = V2Icon.Power,
                    title = "断开连接",
                    subtitle = if (state.connected) "断开 ${state.phoneName} 的投屏会话" else "当前没有连接中的设备",
                    tint = colors.danger,
                    modifier = Modifier.weight(1f),
                    fillHeight = true,
                    enabled = state.connected,
                    onClick = onDisconnect,
                )
                V2EntryTile(
                    icon = V2Icon.Sliders,
                    title = "设置",
                    subtitle = "显示 · 网络 · 蓝牙 · 声音 · 系统",
                    tint = colors.accent,
                    modifier = Modifier.weight(1f),
                    fillHeight = true,
                    onClick = onSettings,
                )
            }
        }
    } else if (size.landscapeWide) {
        Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            V2EntryTile(
                icon = V2Icon.Wifi,
                title = wirelessTitle,
                subtitle = wirelessSub,
                tint = colors.accent,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                fillHeight = fillHeight,
                badge = if (connected) "已连接" else "上次连接",
                highlight = connected && state.kind != ConnectionKind.USB,
                onClick = onWireless,
            )
            V2EntryTile(
                icon = V2Icon.Usb,
                title = usbTitle,
                subtitle = usbSub,
                tint = colors.cyan,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                fillHeight = fillHeight,
                badge = if (connected && state.kind == ConnectionKind.USB) "已连接" else null,
                highlight = connected && state.kind == ConnectionKind.USB,
                onClick = onUsb,
            )
            V2EntryTile(
                icon = V2Icon.Power,
                title = "断开连接",
                subtitle = if (state.connected) "断开 ${state.phoneName} 的投屏会话" else "当前没有连接中的设备",
                tint = colors.danger,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                fillHeight = fillHeight,
                enabled = state.connected,
                onClick = onDisconnect,
            )
            V2EntryTile(
                icon = V2Icon.Sliders,
                title = "设置",
                subtitle = "显示 · 网络 · 蓝牙 · 声音 · 系统",
                tint = colors.accent,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                fillHeight = fillHeight,
                onClick = onSettings,
            )
        }
    } else {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
            V2EntryTile(
                icon = V2Icon.Wifi,
                title = wirelessTitle,
                subtitle = wirelessSub,
                tint = colors.accent,
                modifier = Modifier.fillMaxWidth(),
                horizontal = true,
                fillHeight = fillHeight,
                badge = if (connected) "已连接" else "上次连接",
                highlight = connected && state.kind != ConnectionKind.USB,
                onClick = onWireless,
            )
            V2EntryTile(
                icon = V2Icon.Usb,
                title = usbTitle,
                subtitle = usbSub,
                tint = colors.cyan,
                modifier = Modifier.fillMaxWidth(),
                horizontal = true,
                fillHeight = fillHeight,
                badge = if (connected && state.kind == ConnectionKind.USB) "已连接" else null,
                highlight = connected && state.kind == ConnectionKind.USB,
                onClick = onUsb,
            )
            V2EntryTile(
                icon = V2Icon.Power,
                title = "断开连接",
                subtitle = if (state.connected) "断开 ${state.phoneName} 的投屏会话" else "当前没有连接中的设备",
                tint = colors.danger,
                modifier = Modifier.fillMaxWidth(),
                horizontal = true,
                fillHeight = fillHeight,
                enabled = state.connected,
                onClick = onDisconnect,
            )
            V2EntryTile(
                icon = V2Icon.Sliders,
                title = "设置",
                subtitle = "显示 · 网络 · 蓝牙 · 声音 · 系统",
                tint = colors.accent,
                modifier = Modifier.fillMaxWidth(),
                horizontal = true,
                fillHeight = fillHeight,
                onClick = onSettings,
            )
        }
    }
}

@Composable
private fun Footer(state: HomeUiState, modifier: Modifier = Modifier) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = size.h(6f, 1.0f, 12f))
            .padding(bottom = if (size.landscapeWide) size.h(4f, 0.6f, 8f) else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        V2Text(
            "DiplayOS 1.2.0",
            size = if (size.portraitLarge) size.w(11f, 1.35f, 19f) else size.w(9f, 0.85f, 12f),
            color = colors.text2
        )
        FooterDot(size)
        V2Text(
            "热点 ${state.hotspotSsid} · ${state.hotspotBand}",
            size = if (size.portraitLarge) size.w(11f, 1.35f, 19f) else size.w(9f, 0.85f, 12f),
            color = colors.text2
        )
        FooterDot(size)
        V2Text(
            if (state.autoReconnect) "自动重连已开启" else "自动重连已关闭",
            size = size.w(9f, 0.85f, 12f),
            color = colors.text2,
        )
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun FooterDot(size: com.shilapi.xcertplay.ui.shell.design.V2Size) {
    V2Text("·", size = size.w(9f, 0.85f, 12f), color = LocalV2Colors.current.text3)
}

// ---------------------------------------------------------------------------------------------

private fun connectionLabel(kind: ConnectionKind): String = when (kind) {
    ConnectionKind.USB -> "USB 连接"
    else -> "无线连接"
}

private fun lastConnectedLabel(state: HomeUiState): String =
    if (state.lastConnectedToday) "今天 ${state.lastConnectedClock}" else state.lastConnectedClock

private fun elapsedLabel(sinceMillis: Long): String {
    if (sinceMillis <= 0L) return "00:00"
    val seconds = ((System.currentTimeMillis() - sinceMillis) / 1000).coerceAtLeast(0)
    val minutes = seconds / 60
    val hours = minutes / 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes % 60, seconds % 60)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds % 60)
    }
}

private fun signalBars(bars: Int): String = when (bars) {
    4 -> "▂▄▆█"
    3 -> "▂▄▆░"
    2 -> "▂▄░░"
    else -> "▂░░░"
}

private fun clockText(use24h: Boolean, at: Long = System.currentTimeMillis()): String {
    val pattern = if (use24h) "HH:mm" else "hh:mm a"
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(at))
}

private fun clockDateText(at: Long = System.currentTimeMillis()): String {
    val calendar = Calendar.getInstance().apply { timeInMillis = at }
    val week = when (calendar.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> "周一"
        Calendar.TUESDAY -> "周二"
        Calendar.WEDNESDAY -> "周三"
        Calendar.THURSDAY -> "周四"
        Calendar.FRIDAY -> "周五"
        Calendar.SATURDAY -> "周六"
        else -> "周日"
    }
    return week + " " + SimpleDateFormat("MM/dd", Locale.getDefault()).format(Date(at))
}


/** Title of a transport card: while a session runs the card re-opens the video. */
internal fun transportEntryTitle(connected: Boolean, wireless: Boolean): String = when {
    connected && wireless -> "无线投屏"
    connected -> "USB 投屏"
    wireless -> "无线连接"
    else -> "有线 USB 连接"
}

/** Subtitle shown on both transport cards while a session is running. */
internal fun transportConnectedSubtitle(phoneName: String): String =
    "已连接 ${phoneName} · 点击返回投屏"
