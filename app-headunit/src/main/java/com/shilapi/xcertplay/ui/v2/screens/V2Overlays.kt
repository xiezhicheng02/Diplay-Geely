package com.shilapi.xcertplay.ui.v2.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.ui.v2.components.V2GhostButton
import com.shilapi.xcertplay.ui.v2.components.V2IconBadge
import com.shilapi.xcertplay.ui.v2.components.V2Panel
import com.shilapi.xcertplay.ui.v2.components.V2PrimaryButton
import com.shilapi.xcertplay.ui.v2.design.LocalV2Colors
import com.shilapi.xcertplay.ui.v2.design.LocalV2Dimens
import com.shilapi.xcertplay.ui.v2.design.V2Icons
import com.shilapi.xcertplay.ui.v2.model.BluetoothDevice
import com.shilapi.xcertplay.ui.v2.model.NetworkChoice
import com.shilapi.xcertplay.ui.v2.model.WizardOutcome
import com.shilapi.xcertplay.ui.v2.model.WizardStep
import com.shilapi.xcertplay.ui.v2.model.WizardUiState

/** Wireless connection wizard: choose device, choose network, connect. */
@Composable
fun WizardOverlay(
    state: WizardUiState,
    onClose: () -> Unit,
    onDevice: (String) -> Unit,
    onNetwork: (NetworkChoice) -> Unit,
    onAdvance: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.scrim)
            .clickable(onClick = onClose),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .clickable(enabled = false) {},
            color = colors.panel,
            shape = RoundedCornerShape(topStart = dimens.cardRadius, topEnd = dimens.cardRadius),
            border = BorderStroke(1.dp, colors.stroke),
        ) {
            Column(Modifier.padding(dimens.cardPadding)) {
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(dimens.sheetHandleWidth)
                        .height(4.dp)
                        .background(colors.strokeStrong, CircleShape),
                )
                Spacer(Modifier.height(14.dp))
                if (state.outcome == WizardOutcome.CONNECTED) {
                    SuccessBody(state)
                } else {
                    WizardBody(state = state, onDevice = onDevice, onNetwork = onNetwork)
                }
                Spacer(Modifier.height(16.dp))
                if (state.outcome == WizardOutcome.CONNECTED) {
                    V2PrimaryButton(
                        text = stringResource(R.string.v2_wizard_done),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onClose,
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        V2GhostButton(stringResource(R.string.v2_cancel), Modifier.weight(1f), onClick = onClose)
                        if (state.step != WizardStep.CONNECTING) {
                            V2PrimaryButton(
                                text = stringResource(R.string.v2_wizard_next),
                                modifier = Modifier.weight(1f),
                                enabled = when (state.step) {
                                    WizardStep.CHOOSE_DEVICE -> state.selectedDevice != null
                                    WizardStep.CHOOSE_NETWORK -> state.network != null
                                    else -> true
                                },
                                onClick = onAdvance,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WizardBody(
    state: WizardUiState,
    onDevice: (String) -> Unit,
    onNetwork: (NetworkChoice) -> Unit,
) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.v2_wizard_step, state.step.ordinal + 1, 3),
            color = colors.text3,
            fontSize = dimens.fontSmall.value.sp,
        )
        Spacer(Modifier.weight(1f))
        state.selectedDevice?.let {
            Text(it, color = colors.text3, fontSize = dimens.fontSmall.value.sp)
        }
    }
    Spacer(Modifier.height(8.dp))
    when (state.step) {
        WizardStep.CHOOSE_DEVICE -> {
            Text(
                stringResource(R.string.v2_wizard_step_choose_device),
                color = colors.text,
                fontSize = dimens.fontTitle.value.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                stringResource(R.string.v2_wizard_desc_device),
                color = colors.text2,
                fontSize = dimens.fontSmall.value.sp,
            )
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.devices.forEach { device ->
                    DeviceRow(device, selected = state.selectedDevice == device.name) { onDevice(device.name) }
                }
            }
        }
        WizardStep.CHOOSE_NETWORK -> {
            Text(
                stringResource(R.string.v2_wizard_step_choose_network),
                color = colors.text,
                fontSize = dimens.fontTitle.value.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                stringResource(R.string.v2_wizard_desc_network),
                color = colors.text2,
                fontSize = dimens.fontSmall.value.sp,
            )
            Spacer(Modifier.height(12.dp))
            NetworkRow(
                icon = V2Icons.Hotspot,
                title = stringResource(R.string.v2_wizard_network_hotspot),
                subtitle = stringResource(R.string.v2_wizard_network_hotspot_desc),
                selected = state.network == NetworkChoice.CAR_HOTSPOT,
            ) { onNetwork(NetworkChoice.CAR_HOTSPOT) }
            Spacer(Modifier.height(8.dp))
            NetworkRow(
                icon = V2Icons.Wifi,
                title = stringResource(R.string.v2_wizard_network_direct),
                subtitle = stringResource(R.string.v2_wizard_network_direct_desc),
                selected = state.network == NetworkChoice.WIFI_DIRECT,
            ) { onNetwork(NetworkChoice.WIFI_DIRECT) }
        }
        WizardStep.CONNECTING -> {
            Text(
                stringResource(R.string.v2_wizard_step_connect),
                color = colors.text,
                fontSize = dimens.fontTitle.value.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                stringResource(R.string.v2_wizard_connecting, state.selectedDevice.orEmpty()),
                color = colors.text2,
                fontSize = dimens.fontSmall.value.sp,
            )
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = colors.accent,
                trackColor = colors.surface3,
            )
            Spacer(Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    R.string.v2_wizard_progress_bt,
                    R.string.v2_wizard_progress_network,
                    R.string.v2_wizard_progress_session,
                ).forEachIndexed { index, label ->
                    val done = index < state.progressLabelIndex
                    val active = index == state.progressLabelIndex
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(
                                    if (done) colors.okSoft else if (active) colors.accentSoft else colors.surface3,
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (done) {
                                Icon(
                                    V2Icons.Check,
                                    contentDescription = null,
                                    tint = colors.ok,
                                    modifier = Modifier.size(14.dp),
                                )
                            } else {
                                Box(
                                    Modifier
                                        .size(6.dp)
                                        .background(if (active) colors.accent else colors.text3, CircleShape),
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            stringResource(label),
                            color = if (done || active) colors.text else colors.text3,
                            fontSize = dimens.fontSmall.value.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceRow(device: BluetoothDevice, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    V2Panel(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = if (selected) colors.accentSoft else colors.surface,
        border = selected,
    ) {
        Row(Modifier.padding(horizontal = dimens.cardPadding, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            V2IconBadge(icon = V2Icons.Bluetooth, tint = if (selected) colors.accent else colors.text2)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(device.name, color = colors.text, fontSize = dimens.fontBody.value.sp, fontWeight = FontWeight.SemiBold)
                Text(device.detail, color = colors.text3, fontSize = dimens.fontTiny.value.sp)
            }
            if (device.lastConnected) {
                Text(
                    stringResource(R.string.v2_wizard_device_last),
                    color = colors.accent,
                    fontSize = dimens.fontTiny.value.sp,
                )
            }
        }
    }
}

@Composable
private fun NetworkRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    V2Panel(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = if (selected) colors.accentSoft else colors.surface,
        border = selected,
    ) {
        Row(Modifier.padding(horizontal = dimens.cardPadding, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            V2IconBadge(icon = icon, tint = if (selected) colors.accent else colors.text2)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = colors.text, fontSize = dimens.fontBody.value.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = colors.text3, fontSize = dimens.fontTiny.value.sp)
            }
            if (selected) {
                Icon(V2Icons.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun SuccessBody(state: WizardUiState) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(dimens.iconCircle * 1.6f)
                .background(colors.okSoft, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(V2Icons.Check, contentDescription = null, tint = colors.ok, modifier = Modifier.size(dimens.iconCircle))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.v2_wizard_success),
            color = colors.text,
            fontSize = dimens.fontTitle.value.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            state.selectedDevice.orEmpty() + " · " + stringResource(R.string.v2_wizard_success_desc),
            color = colors.text2,
            fontSize = dimens.fontSmall.value.sp,
            textAlign = TextAlign.Center,
        )
    }
}

/** USB launch screen shown while the cable link comes up. */
@Composable
fun UsbOverlay(onClose: () -> Unit) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    Box(
        modifier = Modifier.fillMaxSize().background(colors.scrim).clickable(onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        V2Panel(modifier = Modifier.widthIn(max = 480.dp).clickable(enabled = false) {}) {
            Column(Modifier.padding(dimens.heroPadding), horizontalAlignment = Alignment.CenterHorizontally) {
                V2IconBadge(icon = V2Icons.Usb, tint = colors.cyan)
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.v2_usb_title),
                    color = colors.text,
                    fontSize = dimens.fontTitle.value.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.v2_usb_desc),
                    color = colors.text2,
                    fontSize = dimens.fontSmall.value.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = colors.accent,
                    trackColor = colors.surface3,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(R.string.v2_usb_hint),
                    color = colors.text3,
                    fontSize = dimens.fontTiny.value.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))
                V2GhostButton(stringResource(R.string.v2_cancel), Modifier.fillMaxWidth(), onClick = onClose)
            }
        }
    }
}
