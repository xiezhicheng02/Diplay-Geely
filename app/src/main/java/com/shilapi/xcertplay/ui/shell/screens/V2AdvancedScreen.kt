package com.shilapi.xcertplay.ui.shell.screens

import androidx.annotation.StringRes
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.ui.shell.components.V2IconBadge
import com.shilapi.xcertplay.ui.shell.components.V2IconButton
import com.shilapi.xcertplay.ui.shell.components.V2Panel
import com.shilapi.xcertplay.ui.shell.components.V2SectionHeader
import com.shilapi.xcertplay.ui.shell.components.V2Text
import com.shilapi.xcertplay.ui.shell.components.V2WideText
import com.shilapi.xcertplay.ui.shell.design.LocalV2Colors
import com.shilapi.xcertplay.ui.shell.design.LocalV2Size
import com.shilapi.xcertplay.ui.shell.design.V2Icon
import com.shilapi.xcertplay.ui.shell.design.V2Icons

/**
 * One row on the Advanced page. [id] is the key the shell uses to open the tool, so the page
 * itself stays free of legacy activity types.
 */
private data class AdvancedItem(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val icon: V2Icon,
)

private val vehicleTools = listOf(
    AdvancedItem("steering", R.string.v2_advanced_steering, R.string.v2_advanced_steering_desc, V2Icon.Sliders),
    AdvancedItem("hud", R.string.v2_advanced_hud, R.string.v2_advanced_hud_desc, V2Icon.Sun),
    AdvancedItem("projection", R.string.v2_advanced_projection, R.string.v2_advanced_projection_desc, V2Icon.Map),
)

private val serviceTools = listOf(
    AdvancedItem("diagnostics", R.string.v2_advanced_diagnostics, R.string.v2_advanced_diagnostics_desc, V2Icon.Message),
    AdvancedItem("update", R.string.v2_advanced_update, R.string.v2_advanced_update_desc, V2Icon.Cloud),
    AdvancedItem("icon", R.string.v2_advanced_icon, R.string.v2_advanced_icon_desc, V2Icon.Spark),
)

/** Tools that the redesigned shell keeps out of the six everyday settings tabs. */
@Composable
fun AdvancedContent(
    onBack: () -> Unit,
    onItem: (String) -> Unit,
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
            Column {
                V2Text(
                    stringResource(R.string.v2_advanced_title),
                    size = size.w(20f, 2.5f, 32f),
                    weight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(size.h(2f, 0.3f, 5f)))
                V2WideText(
                    stringResource(R.string.v2_advanced_desc),
                    size = size.w(11f, 1.15f, 15f),
                    color = colors.text2,
                    maxLines = 2,
                )
            }
        }
        Spacer(Modifier.height(size.h(12f, 1.8f, 20f)))
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(size.h(10f, 1.4f, 16f)),
        ) {
            AdvancedGroup(
                labelRes = R.string.v2_advanced_group_vehicle,
                items = vehicleTools,
                onItem = onItem,
            )
            AdvancedGroup(
                labelRes = R.string.v2_advanced_group_service,
                items = serviceTools,
                onItem = onItem,
            )
        }
    }
}

@Composable
private fun AdvancedGroup(
    @StringRes labelRes: Int,
    items: List<AdvancedItem>,
    onItem: (String) -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    V2SectionHeader(stringResource(labelRes))
    Spacer(Modifier.height(size.h(6f, 0.8f, 10f)))
    V2Panel(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                AdvancedRow(item = item, onClick = { onItem(item.id) })
                if (index != items.lastIndex) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = size.w(14f, 1.9f, 26f))
                            .height(1.dp)
                            .background(colors.stroke),
                    )
                }
            }
        }
    }
}

@Composable
private fun AdvancedRow(
    item: AdvancedItem,
    onClick: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = size.w(14f, 1.9f, 26f),
                vertical = size.w(14f, 2.0f, 22f),
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        V2IconBadge(item.icon, colors.accent)
        Spacer(Modifier.width(size.w(12f, 1.2f, 18f)))
        Column(Modifier.weight(1f)) {
            V2Text(
                stringResource(item.titleRes),
                size = size.w(14f, 1.5f, 20f),
                weight = FontWeight.Medium,
            )
            Spacer(Modifier.height(size.w(2f, 0.25f, 4f)))
            V2WideText(
                stringResource(item.descriptionRes),
                size = size.w(10.5f, 1.1f, 14f),
                color = colors.text2,
                maxLines = 2,
            )
        }
        Spacer(Modifier.width(size.w(8f, 0.8f, 12f)))
        Icon(
            imageVector = V2Icons.of(V2Icon.Chevron),
            contentDescription = null,
            tint = colors.text2,
            modifier = Modifier.size(size.w(12f, 1.1f, 15f)),
        )
    }
}
