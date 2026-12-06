package com.shilapi.xcertplay.ui.v2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.ui.v2.components.V2SettingsGroupCard
import com.shilapi.xcertplay.ui.v2.design.LocalV2Colors
import com.shilapi.xcertplay.ui.v2.design.LocalV2Dimens
import com.shilapi.xcertplay.ui.v2.design.V2Icons
import com.shilapi.xcertplay.ui.v2.model.SettingsTab
import com.shilapi.xcertplay.ui.v2.model.SettingsUiState

/** Settings screen of the redesigned shell: six tabs and grouped rows. */
@Composable
fun SettingsContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onTab: (SettingsTab) -> Unit,
    onRow: (String, Boolean, Float) -> Unit,
) {
    val colors = LocalV2Colors.current
    val dimens = LocalV2Dimens.current
    Column(Modifier.fillMaxSize().padding(horizontal = dimens.gutter)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(dimens.statusBarHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(dimens.iconCircle)
                    .background(colors.surface, CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = V2Icons.Back,
                    contentDescription = stringResource(R.string.v2_action_back),
                    tint = colors.text2,
                    modifier = Modifier.size(dimens.iconSize),
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                stringResource(R.string.v2_settings_title),
                color = colors.text,
                fontSize = dimens.fontTitle.value.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SettingsTab.entries.forEach { tab ->
                val selected = state.tab == tab
                Text(
                    text = stringResource(tab.titleRes),
                    color = if (selected) colors.text else colors.text2,
                    fontSize = dimens.fontSmall.value.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    modifier = Modifier
                        .background(
                            if (selected) colors.accentSoft else colors.surface,
                            CircleShape,
                        )
                        .clickable { onTab(tab) }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                )
            }
        }
        Text(
            text = stringResource(state.tab.descriptionRes),
            color = colors.text3,
            fontSize = dimens.fontSmall.value.sp,
            modifier = Modifier.padding(top = 2.dp, bottom = dimens.sectionGap),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = dimens.sectionGap),
        ) {
            state.groups.forEach { group ->
                V2SettingsGroupCard(group) { id, checked, progress -> onRow(id, checked, progress) }
            }
        }
    }
}
