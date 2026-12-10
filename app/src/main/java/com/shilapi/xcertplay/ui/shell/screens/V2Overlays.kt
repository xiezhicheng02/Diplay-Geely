package com.shilapi.xcertplay.ui.shell.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.ui.shell.components.V2GhostButton
import com.shilapi.xcertplay.ui.shell.components.V2IconButton
import com.shilapi.xcertplay.ui.shell.components.V2IconBadge
import com.shilapi.xcertplay.ui.shell.components.V2ModalDialog
import com.shilapi.xcertplay.ui.shell.components.V2PrimaryButton
import com.shilapi.xcertplay.ui.shell.components.V2SmallBadge
import com.shilapi.xcertplay.ui.shell.components.V2Text
import com.shilapi.xcertplay.ui.shell.components.V2WideText
import com.shilapi.xcertplay.ui.shell.design.LocalV2Colors
import com.shilapi.xcertplay.ui.shell.design.LocalV2Size
import com.shilapi.xcertplay.ui.shell.design.V2Icon
import com.shilapi.xcertplay.ui.shell.design.V2Icons
import com.shilapi.xcertplay.ui.shell.model.BluetoothDevice
import com.shilapi.xcertplay.ui.shell.model.NetworkChoice
import com.shilapi.xcertplay.ui.shell.model.WizardOutcome
import com.shilapi.xcertplay.ui.shell.model.WizardStep
import com.shilapi.xcertplay.ui.shell.model.WizardUiState
import androidx.compose.ui.res.stringResource

/**
 * Wireless pairing flow: pick a phone, pick a network path, then watch the three connection
 * stages. Success replaces the body with the "connected" state. While stage three is running the
 * flow cannot be dismissed.
 */
@Composable
fun WizardOverlay(
    state: WizardUiState,
    onCancel: () -> Unit,
    onDevice: (String) -> Unit,
    onNetwork: (NetworkChoice) -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    onEnterCarPlay: () -> Unit,
    onRequestBluetooth: () -> Unit = {},
    onRefreshDevices: () -> Unit = {},
) {
    V2ModalDialog(onDismiss = if (state.connecting) null else onCancel) {
        if (state.outcome == WizardOutcome.CONNECTED) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                SuccessBody(state, onFinish, onEnterCarPlay)
            }
        } else {
            WizardBody(state, onCancel, onDevice, onNetwork, onNext, onRequestBluetooth, onRefreshDevices)
        }
    }
}

@Composable
private fun ColumnScope.WizardBody(
    state: WizardUiState,
    onCancel: () -> Unit,
    onDevice: (String) -> Unit,
    onNetwork: (NetworkChoice) -> Unit,
    onNext: () -> Unit,
    onRequestBluetooth: () -> Unit,
    onRefreshDevices: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Column(
        Modifier
            .fillMaxWidth()
            .weight(1f, fill = false)
            .verticalScroll(rememberScrollState()),
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            StepChips(state.step)
            if (!state.connecting) {
                V2IconButton(
                    icon = V2Icon.Close,
                    onClick = onCancel,
                    modifier = Modifier.align(Alignment.CenterEnd),
                    tint = colors.text2,
                )
            }
        }
        Spacer(Modifier.height(size.h(16f, 2.0f, 24f)))
        when (state.step) {
            WizardStep.DEVICE -> {
                V2Text("选择蓝牙设备", size = size.w(20f, 2.3f, 30f), weight = FontWeight.SemiBold)
                Spacer(Modifier.height(size.w(4f, 0.4f, 6f)))
                V2WideText(
                    "先与手机完成蓝牙配对，再建立投屏通道",
                    size = size.w(10.5f, 1.0f, 13.5f),
                    color = colors.text2,
                )
                Spacer(Modifier.height(size.h(10f, 1.3f, 16f)))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ScanPulse()
                    Spacer(Modifier.width(size.w(6f, 0.5f, 8f)))
                    V2Text("正在搜索附近可配对的设备…", size = size.w(10f, 0.95f, 13f), color = colors.accent)
                }
                Spacer(Modifier.height(size.h(8f, 1f, 12f)))
                if (!state.bluetoothPermission) {
                    BluetoothNotice(
                        text = stringResource(R.string.v2_bt_permission_missing),
                        action = stringResource(R.string.v2_bt_permission_action),
                        onAction = onRequestBluetooth,
                    )
                } else if (!state.bluetoothEnabled) {
                    BluetoothNotice(
                        text = stringResource(R.string.v2_bt_disabled),
                        action = null,
                        onAction = null,
                    )
                } else if (state.devices.isEmpty()) {
                    BluetoothNotice(
                        text = stringResource(R.string.v2_bt_empty),
                        hint = stringResource(R.string.v2_bt_empty_hint),
                        action = stringResource(R.string.v2_bt_refresh),
                        onAction = onRefreshDevices,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(size.w(6f, 0.6f, 9f))) {
                        state.devices.forEach { device ->
                            DeviceRow(
                                device = device,
                                selected = device.name == state.selectedDevice,
                                onClick = { onDevice(device.name) },
                            )
                        }
                    }
                }
            }
            WizardStep.NETWORK -> {
                V2Text("选择网络方式", size = size.w(20f, 2.3f, 30f), weight = FontWeight.SemiBold)
                Spacer(Modifier.height(size.w(4f, 0.4f, 6f)))
                V2WideText(
                    "蓝牙已配对：${state.selectedDevice.orEmpty()}",
                    size = size.w(10.5f, 1.0f, 13.5f),
                    color = colors.text2,
                )
                Spacer(Modifier.height(size.h(10f, 1.3f, 16f)))
                Column(verticalArrangement = Arrangement.spacedBy(size.w(6f, 0.6f, 9f))) {
                    NetworkRow(
                        title = "车载热点",
                        description = "由 Diplay 打开车机热点并自动识别，手机作为客户端接入。",
                        selected = state.network == NetworkChoice.HOTSPOT,
                        recommended = true,
                        onClick = { onNetwork(NetworkChoice.HOTSPOT) },
                    )
                    NetworkRow(
                        title = "WiFi 直连",
                        description = "手机与 Diplay 点对点直连，不经过路由器。",
                        selected = state.network == NetworkChoice.DIRECT,
                        recommended = false,
                        onClick = { onNetwork(NetworkChoice.DIRECT) },
                    )
                }
            }
            WizardStep.CONNECT -> {
                V2Text("正在建立连接", size = size.w(20f, 2.3f, 30f), weight = FontWeight.SemiBold)
                Spacer(Modifier.height(size.w(4f, 0.4f, 6f)))
                V2WideText(
                    if (state.network == NetworkChoice.HOTSPOT) {
                        "正在打开车机热点，随后通过蓝牙通知 iPhone"
                    } else {
                        "请勿关闭设备电源，此过程约需 3 秒"
                    },
                    size = size.w(10.5f, 1.0f, 13.5f),
                    color = colors.text2,
                )
                Spacer(Modifier.height(size.h(12f, 1.6f, 18f)))
                ProgressBar(fraction = state.progress / 3f)
                Spacer(Modifier.height(size.h(10f, 1.3f, 16f)))
                val stages = when (state.network) {
                    NetworkChoice.HOTSPOT -> listOf("打开车机系统热点", "自动识别热点信息", "通过蓝牙通知 iPhone")
                    NetworkChoice.DIRECT -> listOf("建立 Wi-Fi 直连", "交换网络信息", "启动 CarPlay 会话")
                    null -> listOf("蓝牙配对与身份校验", "建立网络通道", "启动 CarPlay 会话")
                }
                Column(verticalArrangement = Arrangement.spacedBy(size.w(8f, 0.8f, 12f))) {
                    stages.forEachIndexed { index, label ->
                        StageRow(
                            label = label,
                            done = state.progress > index,
                            active = state.progress == index,
                        )
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(size.h(16f, 1.9f, 22f)))
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(size.w(10f, 1.0f, 14f)),
    ) {
        V2GhostButton(
            text = "取消",
            modifier = Modifier.weight(1f),
            onClick = onCancel,
        )
        if (state.step != WizardStep.CONNECT) {
            V2PrimaryButton(
                text = "下一步",
                modifier = Modifier.weight(1f),
                enabled = when (state.step) {
                    WizardStep.DEVICE -> state.selectedDevice != null
                    WizardStep.NETWORK -> state.network != null
                    else -> false
                },
                onClick = onNext,
            )
        }
    }
}

@Composable
private fun StepChips(step: WizardStep) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val labels = listOf("选择手机", "网络方式", "连接")
    Row(horizontalArrangement = Arrangement.spacedBy(size.w(5f, 0.5f, 8f))) {
        labels.forEachIndexed { index, label ->
            val indexStep = when (index) {
                0 -> WizardStep.DEVICE
                1 -> WizardStep.NETWORK
                else -> WizardStep.CONNECT
            }
            val active = indexStep == step
            val done = index < step.ordinal
            val fg = when {
                active -> colors.accent
                done -> colors.ok
                else -> colors.text3
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        when {
                            active -> colors.accentSoft
                            done -> colors.okSoft
                            else -> colors.control
                        },
                    )
                    .padding(horizontal = size.w(8f, 0.8f, 12f), vertical = size.w(3f, 0.35f, 5f)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(size.w(16f, 1.5f, 20f))
                        .clip(CircleShape)
                        .background(fg.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (done) {
                        Icon(
                            imageVector = V2Icons.of(V2Icon.Check),
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(size.w(10f, 0.95f, 13f)),
                        )
                    } else {
                        V2Text("${index + 1}", size = size.w(9.5f, 0.9f, 12f), color = fg, weight = FontWeight.Medium)
                    }
                }
                Spacer(Modifier.width(size.w(5f, 0.5f, 7f)))
                V2Text(label, size = size.w(9.5f, 0.9f, 12f), color = fg)
            }
        }
    }
}
@Composable
private fun DeviceRow(device: BluetoothDevice, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(size.w(12f, 1.2f, 18f)))
            .background(if (selected) colors.accentSoft else colors.control)
            .border(
                1.dp,
                if (selected) colors.accent else colors.controlStroke,
                RoundedCornerShape(size.w(12f, 1.2f, 18f)),
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = size.w(12f, 1.3f, 18f),
                vertical = size.w(10f, 1.1f, 16f),
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        V2IconBadge(
            V2Icon.Bluetooth,
            colors.accent,
            sizeOverride = size.w(36f, 3.4f, 48f),
            iconOverride = size.w(18f, 1.7f, 24f),
        )
        Spacer(Modifier.width(size.w(10f, 1.0f, 14f)))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                V2Text(device.name, size = size.w(12f, 1.2f, 16f), weight = FontWeight.Medium)
                Spacer(Modifier.width(size.w(6f, 0.6f, 9f)))
            }
            Spacer(Modifier.height(size.w(2f, 0.25f, 4f)))
            Row(verticalAlignment = Alignment.CenterVertically) {
                V2Text(
                    stringRes(device.metaRes),
                    size = size.w(9.5f, 0.9f, 12f),
                    color = colors.text2,
                )
                Spacer(Modifier.width(size.w(6f, 0.5f, 8f)))
                V2Text(
                    stringRes(device.statusRes),
                    size = size.w(9.5f, 0.9f, 12f),
                    color = colors.text2,
                )
            }
        }
        if (device.last) {
            V2SmallBadge("上次连接", colors.accent)
            Spacer(Modifier.width(size.w(8f, 0.7f, 10f)))
        }
        Box(
            Modifier
                .size(size.w(18f, 1.7f, 24f))
                .clip(CircleShape)
                .border(
                    1.5.dp,
                    if (selected) colors.accent else colors.strokeStrong,
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    Modifier
                        .size(size.w(10f, 0.95f, 14f))
                        .clip(CircleShape)
                        .background(colors.accent),
                )
            }
        }
    }
}

@Composable
private fun NetworkRow(
    title: String,
    description: String,
    selected: Boolean,
    recommended: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(size.w(12f, 1.2f, 18f)))
            .background(if (selected) colors.surface2 else colors.surface)
            .border(
                1.dp,
                if (selected) colors.accent.copy(alpha = 0.45f) else colors.stroke,
                RoundedCornerShape(size.w(12f, 1.2f, 18f)),
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = size.w(12f, 1.3f, 18f),
                vertical = size.w(10f, 1.1f, 16f),
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                V2Text(title, size = size.w(12f, 1.2f, 16f), weight = FontWeight.Medium)
                if (recommended) {
                    Spacer(Modifier.width(size.w(6f, 0.6f, 9f)))
                    V2SmallBadge("推荐", colors.ok)
                }
            }
            Spacer(Modifier.height(size.w(3f, 0.3f, 5f)))
            V2WideText(description, size = size.w(9.5f, 0.9f, 12.5f), color = colors.text2, maxLines = 2)
        }
        Spacer(Modifier.width(size.w(8f, 0.8f, 12f)))
        Box(
            Modifier
                .size(size.w(18f, 1.7f, 24f))
                .clip(CircleShape)
                .border(1.5.dp, if (selected) colors.accent else colors.strokeStrong, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    V2Icons.of(V2Icon.Check),
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(size.w(12f, 1.1f, 15f)),
                )
            }
        }
    }
}

@Composable
private fun StageRow(label: String, done: Boolean, active: Boolean) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(size.w(16f, 1.5f, 20f))
                .clip(CircleShape)
                .background(
                    when {
                        done -> colors.okSoft
                        active -> colors.accentSoft
                        else -> colors.control
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            when {
                done -> Icon(
                    V2Icons.of(V2Icon.Check),
                    contentDescription = null,
                    tint = colors.ok,
                    modifier = Modifier.size(size.w(10f, 0.95f, 12f)),
                )
                active -> ScanPulse(size.w(8f, 0.7f, 10f))
                else -> Box(
                    Modifier
                        .size(size.w(5f, 0.45f, 6f))
                        .clip(CircleShape)
                        .background(colors.text3),
                )
            }
        }
        Spacer(Modifier.width(size.w(8f, 0.8f, 12f)))
        V2Text(
            label,
            size = size.w(11f, 1.05f, 14f),
            color = if (done || active) colors.text else colors.text3,
        )
    }
}

@Composable
private fun ProgressBar(fraction: Float) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Box(
        Modifier
            .fillMaxWidth()
            .height(size.w(5f, 0.5f, 7f))
            .clip(CircleShape)
            .background(colors.control),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(size.w(5f, 0.5f, 7f))
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(colors.accent, colors.cyan))),
        )
    }
}

@Composable
private fun ScanPulse(size: androidx.compose.ui.unit.Dp = LocalV2Size.current.w(6f, 0.55f, 8f)) {
    val colors = LocalV2Colors.current
    val transition = rememberInfiniteTransition(label = "pulse")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse-alpha",
    )
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.accent.copy(alpha = alpha)),
    )
}

@Composable
private fun SuccessBody(state: WizardUiState, onFinish: () -> Unit, onEnterCarPlay: () -> Unit) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(size.h(10f, 1.4f, 18f)))
        V2IconBadge(
            V2Icon.Check,
            colors.ok,
            sizeOverride = size.w(58f, 6f, 86f),
            iconOverride = size.w(28f, 2.8f, 40f),
        )
        Spacer(Modifier.height(size.h(10f, 1.3f, 16f)))
        V2Text("连接成功", size = size.w(18f, 2.1f, 28f), weight = FontWeight.SemiBold)
        Spacer(Modifier.height(size.w(4f, 0.4f, 6f)))
        V2WideText(
            "CarPlay 会话已就绪，可以开始投屏",
            size = size.w(10.5f, 1.0f, 13.5f),
            color = colors.text2,
        )
        Spacer(Modifier.height(size.h(10f, 1.3f, 16f)))
        Row(horizontalArrangement = Arrangement.spacedBy(size.w(6f, 0.6f, 9f))) {
            InfoChip("${state.selectedDevice.orEmpty()} 已就绪")
            InfoChip(if (state.network == NetworkChoice.DIRECT) "WiFi 直连" else "热点 ${state.hotspotSsid}")
        }
        Spacer(Modifier.height(size.h(14f, 1.8f, 20f)))
        Row(horizontalArrangement = Arrangement.spacedBy(size.w(10f, 1.0f, 14f))) {
            V2GhostButton("返回首页", Modifier.weight(1f), onClick = onFinish)
            V2PrimaryButton("进入 CarPlay", Modifier.weight(1f), onClick = onEnterCarPlay)
        }
    }
}

@Composable
private fun InfoChip(text: String) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Box(
        Modifier
            .clip(CircleShape)
            .background(colors.control)
            .padding(horizontal = size.w(8f, 0.8f, 12f), vertical = size.w(4f, 0.45f, 6f)),
    ) {
        V2Text(text, size = size.w(9.5f, 0.9f, 12f), color = colors.text2)
    }
}

/** USB boot state: shown while the wired session is being negotiated. */
@Composable
fun UsbOverlay(onCancel: () -> Unit) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    V2ModalDialog(onDismiss = onCancel) {
        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            V2IconBadge(
                V2Icon.Usb,
                colors.cyan,
                sizeOverride = size.w(74f, 7.6f, 120f),
                iconOverride = size.w(36f, 3.6f, 58f),
            )
            Spacer(Modifier.height(size.h(14f, 1.8f, 24f)))
            V2Text("正在启动 CarPlay", size = size.w(20f, 2.4f, 32f), weight = FontWeight.SemiBold)
            Spacer(Modifier.height(size.w(5f, 0.5f, 8f)))
            V2Text(
                "已识别 iPhone 15 Pro · USB 3.0 · 供电正常",
                size = size.w(10.5f, 1.0f, 13.5f),
                color = colors.text2,
            )
            Spacer(Modifier.height(size.h(12f, 1.6f, 20f)))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(size.w(220f, 24f, 380f))
                    .height(size.w(4f, 0.4f, 6f))
                    .clip(CircleShape),
                color = colors.accent,
                trackColor = colors.control,
            )
            Spacer(Modifier.height(size.h(10f, 1.4f, 18f)))
            V2Text(
                "请保持数据线连接，启动过程中断开将重新握手",
                size = size.w(9.5f, 0.9f, 12.5f),
                color = colors.text2,
            )
        }
        V2GhostButton(
            text = "取消",
            modifier = Modifier.fillMaxWidth(),
            onClick = onCancel,
        )
    }
}

@Composable
private fun stringRes(id: Int): String =
    androidx.compose.ui.res.stringResource(id = id)




/**
 * Empty / permission / radio-off notice for the pairing wizard. The driver gets one concrete
 * action instead of a dead list, and the sample list is never shown on device.
 */
@Composable
private fun BluetoothNotice(
    text: String,
    hint: String? = null,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(size.w(12f, 1.4f, 18f)))
            .background(colors.surface2)
            .border(1.dp, colors.hairline, RoundedCornerShape(size.w(12f, 1.4f, 18f)))
            .padding(horizontal = size.w(14f, 1.6f, 20f), vertical = size.h(14f, 1.6f, 20f)),
        verticalArrangement = Arrangement.spacedBy(size.h(8f, 0.9f, 12f)),
    ) {
        V2WideText(text, size = size.w(12f, 1.1f, 15f), color = colors.text)
        hint?.let { V2WideText(it, size = size.w(10.5f, 1.0f, 13.5f), color = colors.text2) }
        if (action != null && onAction != null) {
            V2GhostButton(text = action, modifier = Modifier.fillMaxWidth(), onClick = onAction)
        }
    }
}
