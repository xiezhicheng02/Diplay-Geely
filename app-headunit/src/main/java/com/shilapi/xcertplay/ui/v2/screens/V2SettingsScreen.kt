package com.shilapi.xcertplay.ui.v2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.ui.v2.components.V2IconBadge
import com.shilapi.xcertplay.ui.v2.components.V2IconButton
import com.shilapi.xcertplay.ui.v2.components.V2Panel
import com.shilapi.xcertplay.ui.v2.components.V2SettingRowView
import com.shilapi.xcertplay.ui.v2.components.V2SettingsGroupCard
import com.shilapi.xcertplay.ui.v2.components.V2Text
import com.shilapi.xcertplay.ui.v2.components.V2WideText
import com.shilapi.xcertplay.ui.v2.components.V2Panel
import com.shilapi.xcertplay.ui.v2.design.LocalV2Colors
import com.shilapi.xcertplay.ui.v2.design.LocalV2Size
import com.shilapi.xcertplay.ui.v2.design.V2Icon
import com.shilapi.xcertplay.ui.v2.design.V2Icons
import com.shilapi.xcertplay.ui.v2.model.SettingRow
import com.shilapi.xcertplay.ui.v2.model.SettingsTab
import com.shilapi.xcertplay.ui.v2.model.SettingsUiState

/**
 * Settings screen ported from `build/proto/portrait.js` (`viewSettings()`):
 * landscape keeps the sidebar navigation next to the panel, portrait switches to a horizontal
 * scrollable tab strip above the panel.
 */
@Preview
@Composable
fun SettingsContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onTab: (SettingsTab) -> Unit,
    onToggle: (String) -> Unit,
    onSegment: (String, String) -> Unit,
    onProgress: (String, Float) -> Unit,
    onAction: (SettingRow) -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val gutter = size.w(14f, 2.4f, 30f)
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = gutter)
            .padding(top = size.h(8f, 1.2f, 14f)),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            V2IconButton(V2Icon.Back, onBack)
            Spacer(Modifier.width(size.w(16f, 1.6f, 22f)))
            V2Text(
                androidx.compose.ui.res.stringResource(id = R.string.v2_settings_title),
                size = size.w(20f, 2.5f, 32f),
                weight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(size.h(10f, 1.6f, 18f)))
        if (size.portrait) {
            SettingsPortrait(state, onTab, onToggle, onSegment, onProgress, onAction)
        } else {
            SettingsLandscape(state, onTab, onToggle, onSegment, onProgress, onAction)
        }
    }
}

@Composable
private fun SettingsLandscape(
    state: SettingsUiState,
    onTab: (SettingsTab) -> Unit,
    onToggle: (String) -> Unit,
    onSegment: (String, String) -> Unit,
    onProgress: (String, Float) -> Unit,
    onAction: (SettingRow) -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val navWidth = size.w(150f, 15f, 230f)
    Row(Modifier.fillMaxSize()) {
        Column(Modifier.width(navWidth), verticalArrangement = Arrangement.spacedBy(size.w(6f, 0.6f, 9f))) {
            SettingsTab.entries.forEach { tab ->
                SettingsNavItem(tab, active = tab == state.tab, onClick = { onTab(tab) })
            }
        }
        Spacer(Modifier.width(size.w(14f, 1.4f, 22f)))
        SettingsPanel(
            state = state,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            onToggle = onToggle,
            onSegment = onSegment,
            onProgress = onProgress,
            onAction = onAction,
        )
    }
}

@Composable
private fun SettingsPortrait(
    state: SettingsUiState,
    onTab: (SettingsTab) -> Unit,
    onToggle: (String) -> Unit,
    onSegment: (String, String) -> Unit,
    onProgress: (String, Float) -> Unit,
    onAction: (SettingRow) -> Unit,
) {
    val size = LocalV2Size.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(size.w(6f, 0.7f, 10f)),
    ) {
        SettingsTab.entries.forEach { tab ->
            SettingsNavItem(tab, active = tab == state.tab, onClick = { onTab(tab) }, horizontal = true)
        }
    }
    Spacer(Modifier.height(size.h(10f, 1.4f, 16f)))
    SettingsPanel(
        state = state,
        modifier = Modifier.fillMaxSize(),
        onToggle = onToggle,
        onSegment = onSegment,
        onProgress = onProgress,
        onAction = onAction,
    )
}

@Composable
private fun SettingsNavItem(
    tab: SettingsTab,
    active: Boolean,
    onClick: () -> Unit,
    horizontal: Boolean = false,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val fg = if (active) colors.accent else colors.text2
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(size.w(8f, 0.8f, 12f)))
            .background(if (active) colors.accentSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = size.w(12f, 1.2f, 16f), vertical = size.w(8f, 0.9f, 13f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = V2Icons.of(tab.icon),
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(size.w(17f, 1.6f, 22f)),
        )
        Spacer(Modifier.width(size.w(8f, 0.7f, 11f)))
        V2Text(
            androidx.compose.ui.res.stringResource(id = tab.titleRes),
            size = size.w(13f, 1.3f, 18f),
            color = fg,
            weight = if (active) FontWeight.Medium else FontWeight.Normal,
        )
        if (horizontal) Spacer(Modifier.height(size.w(8f, 0.8f, 12f)))
    }
}

@Composable
private fun SettingsPanel(
    state: SettingsUiState,
    modifier: Modifier = Modifier,
    onToggle: (String) -> Unit,
    onSegment: (String, String) -> Unit,
    onProgress: (String, Float) -> Unit,
    onAction: (SettingRow) -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    V2Panel(modifier = modifier, color = colors.panel) {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = size.w(16f, 2.0f, 28f),
                        vertical = size.w(12f, 1.4f, 20f),
                    ),
            ) {
                V2Text(
                    androidx.compose.ui.res.stringResource(id = state.tab.titleRes),
                    size = size.w(17f, 2.0f, 28f),
                    weight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(size.w(3f, 0.35f, 5f)))
                V2WideText(
                    androidx.compose.ui.res.stringResource(id = state.tab.descriptionRes),
                    size = size.w(11f, 1.1f, 15f),
                    color = colors.text2,
                    maxLines = 2,
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.stroke),
            )
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = size.w(12f, 1.6f, 22f),
                        vertical = size.w(10f, 1.4f, 18f),
                    ),
                verticalArrangement = Arrangement.spacedBy(size.w(10f, 1.4f, 16f)),
            ) {
                state.groups.forEach { group ->
                    V2SettingsGroupCard(
                        group = group,
                        onToggle = onToggle,
                        onSegment = onSegment,
                        onProgress = onProgress,
                        onAction = onAction,
                    )
                }
                state.standaloneRows.forEach { row ->
                    V2Panel {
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
    }
}
