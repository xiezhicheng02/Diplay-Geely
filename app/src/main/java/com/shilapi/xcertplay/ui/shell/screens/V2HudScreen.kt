package com.shilapi.xcertplay.ui.shell.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.cluster.display.GeelyClusterDisplay
import com.shilapi.xcertplay.core.AirPlayPersistence
import com.shilapi.xcertplay.engine.hud.DimNaviClient
import com.shilapi.xcertplay.ui.shell.components.V2GhostButton
import com.shilapi.xcertplay.ui.shell.components.V2IconBadge
import com.shilapi.xcertplay.ui.shell.components.V2IconButton
import com.shilapi.xcertplay.ui.shell.components.V2Panel
import com.shilapi.xcertplay.ui.shell.components.V2PrimaryButton
import com.shilapi.xcertplay.ui.shell.components.V2SectionHeader
import com.shilapi.xcertplay.ui.shell.components.V2Switch
import com.shilapi.xcertplay.ui.shell.components.V2Text
import com.shilapi.xcertplay.ui.shell.components.V2WideText
import com.shilapi.xcertplay.ui.shell.design.LocalV2Colors
import com.shilapi.xcertplay.ui.shell.design.LocalV2Size
import com.shilapi.xcertplay.ui.shell.design.V2Icon
import kotlinx.coroutines.delay

/**
 * Instrument cluster / HUD diagnostics for the Geely DIM navigation channel.
 *
 * The FX11 cluster is not an Android display, so the card is pushed through the DIM interaction
 * service. This page shows whether that channel is bound, lets the driver toggle both cards and
 * sends a synthetic card so the channel can be checked on a real car before navigation starts.
 */
@Composable
fun HudTuningContent(onBack: () -> Unit) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val context = LocalContext.current

    var supported by remember { mutableStateOf(GeelyClusterDisplay.supported()) }
    var dimReady by remember { mutableStateOf(DimNaviClient.serviceReady()) }
    var dimBinding by remember { mutableStateOf(DimNaviClient.bindingInFlight()) }
    var lastPush by remember { mutableStateOf(DimNaviClient.lastPushSummary()) }
    var navCard by remember { mutableStateOf(AirPlayPersistence.loadClusterMapEnabled(context)) }
    var hud by remember { mutableStateOf(AirPlayPersistence.loadGeelyHudEnabled(context)) }
    var messageRes by remember { mutableStateOf<Int?>(null) }

    fun refresh() {
        supported = GeelyClusterDisplay.supported()
        dimReady = DimNaviClient.serviceReady()
        dimBinding = DimNaviClient.bindingInFlight()
        lastPush = DimNaviClient.lastPushSummary()
        navCard = AirPlayPersistence.loadClusterMapEnabled(context)
        hud = AirPlayPersistence.loadGeelyHudEnabled(context)
    }

    LaunchedEffect(Unit) {
        while (true) {
            refresh()
            delay(1_000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = size.w(22f, 2.4f, 34f), vertical = size.w(18f, 2.0f, 28f)),
        verticalArrangement = Arrangement.spacedBy(size.w(12f, 1.4f, 20f)),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            V2IconButton(V2Icon.Back, onBack)
            Spacer(Modifier.width(size.w(12f, 1.2f, 18f)))
            Column {
                V2Text(stringResource(R.string.v2_hud_title), size.w(19f, 2.1f, 28f), weight = FontWeight.SemiBold)
                Spacer(Modifier.height(size.w(2f, 0.3f, 5f)))
                V2Text(stringResource(R.string.v2_hud_desc), size.w(10.5f, 1.1f, 14f), color = colors.text2)
            }
        }

        V2SectionHeader(stringResource(R.string.v2_hud_group_display))
        V2Panel(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = size.w(2f, 0.3f, 5f))) {
                ToggleRow(
                    icon = V2Icon.Map,
                    title = stringResource(R.string.v2_setting_dash_nav),
                    note = stringResource(R.string.v2_setting_dash_nav_desc),
                    checked = navCard,
                    onToggle = {
                        navCard = !navCard
                        AirPlayPersistence.saveClusterMapEnabled(context, navCard)
                        refresh()
                    },
                )
                RowDivider()
                ToggleRow(
                    icon = V2Icon.Sun,
                    title = stringResource(R.string.v2_setting_hud),
                    note = stringResource(R.string.v2_setting_hud_desc),
                    checked = hud,
                    onToggle = {
                        hud = !hud
                        AirPlayPersistence.saveGeelyHudEnabled(context, hud)
                        refresh()
                    },
                )
            }
        }

        V2SectionHeader(stringResource(R.string.v2_hud_group_status))
        V2Panel(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = size.w(2f, 0.3f, 5f))) {
                StatusRow(
                    stringResource(R.string.v2_hud_supported),
                    if (supported) stringResource(R.string.v2_hud_supported_yes)
                    else stringResource(R.string.v2_hud_supported_no),
                )
                RowDivider()
                StatusRow(
                    stringResource(R.string.v2_hud_dim_service),
                    when {
                        dimReady -> stringResource(R.string.v2_hud_dim_ready)
                        dimBinding -> stringResource(R.string.v2_hud_dim_binding)
                        else -> stringResource(R.string.v2_hud_dim_missing)
                    },
                )
                RowDivider()
                StatusRow(
                    stringResource(R.string.v2_hud_last_push),
                    lastPush ?: stringResource(R.string.v2_hud_no_push),
                )
            }
        }

        val message = messageRes
        if (message != null) {
            V2WideText(stringResource(message), size.w(10.5f, 1.1f, 14f), color = colors.accent)
        }

        V2PrimaryButton(
            text = stringResource(R.string.v2_hud_send_test),
            modifier = Modifier.fillMaxWidth(),
            enabled = supported,
            onClick = {
                if (!DimNaviClient.serviceReady()) {
                    DimNaviClient.attach(context)
                    messageRes = R.string.v2_hud_dim_missing
                } else {
                    DimNaviClient.pushTest(context)
                    messageRes = R.string.v2_hud_test_sent
                }
                refresh()
            },
        )
        V2GhostButton(
            text = stringResource(R.string.v2_hud_end_nav),
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                DimNaviClient.clear()
                refresh()
            },
        )
        V2WideText(stringResource(R.string.v2_hud_note), size.w(9.5f, 1.0f, 13f), color = colors.text3)
    }
}

@Composable
private fun ToggleRow(
    icon: V2Icon,
    title: String,
    note: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = size.w(14f, 1.6f, 20f), vertical = size.w(10f, 1.1f, 14f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        V2IconBadge(icon, tint = colors.accent, sizeOverride = size.w(28f, 2.6f, 36f))
        Spacer(Modifier.width(size.w(10f, 1.0f, 14f)))
        Column(Modifier.weight(1f)) {
            V2Text(title, size.w(12.5f, 1.2f, 18f), weight = FontWeight.Medium)
            Spacer(Modifier.height(size.w(1.5f, 0.2f, 4f)))
            V2Text(note, size.w(9.5f, 1.0f, 13f), color = colors.text2, maxLines = 2)
        }
        V2Switch(checked = checked, onToggle = onToggle)
    }
}

@Composable
private fun StatusRow(label: String, value: String) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = size.w(14f, 1.6f, 20f), vertical = size.w(8f, 0.9f, 12f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        V2Text(label, size.w(11.5f, 1.15f, 16f), color = colors.text2, modifier = Modifier.weight(1f))
        V2Text(value, size.w(11.5f, 1.15f, 16f), weight = FontWeight.Medium)
    }
}

@Composable
private fun RowDivider() {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Box(
        Modifier
            .padding(horizontal = size.w(14f, 1.6f, 20f))
            .fillMaxWidth()
            .height(1.dp)
            .background(colors.stroke),
    )
}
