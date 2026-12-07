package com.shilapi.xcertplay.ui.shell.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.R as HostR
import com.shilapi.xcertplay.ui.shell.components.V2GhostButton
import com.shilapi.xcertplay.ui.shell.components.V2IconBadge
import com.shilapi.xcertplay.ui.shell.components.V2IconButton
import com.shilapi.xcertplay.ui.shell.components.V2Panel
import com.shilapi.xcertplay.ui.shell.components.V2PrimaryButton
import com.shilapi.xcertplay.ui.shell.components.V2SectionHeader
import com.shilapi.xcertplay.ui.shell.components.V2Text
import com.shilapi.xcertplay.ui.shell.components.V2WideText
import com.shilapi.xcertplay.ui.shell.design.LocalV2Colors
import com.shilapi.xcertplay.ui.shell.design.LocalV2Size
import com.shilapi.xcertplay.ui.shell.design.V2Icon
import com.shilapi.xcertplay.ui.shell.design.V2Icons
import com.shilapi.xcertplay.ui.shell.vm.SteeringKeysUiState
import com.shilapi.xcertplay.ui.shell.vm.SteeringRowUi

/**
 * Steering wheel key mapping, ported from the legacy panel. The shell owns the view model; this
 * composable only renders state and forwards intents.
 */
@Composable
fun SteeringKeysContent(
    state: SteeringKeysUiState,
    onBack: () -> Unit,
    onCarModel: (String) -> Unit,
    onHeadUnit: (String) -> Unit,
    onIdentify: (String) -> Unit,
    onCancelLearning: () -> Unit,
    onSave: () -> Unit,
    onRestore: () -> Unit,
    onRequestAccess: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val learning = state.learningOperation
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = size.w(14f, 2.4f, 30f))
            .padding(top = size.h(8f, 1.2f, 14f)),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            V2IconButton(V2Icon.Back, onBack)
            Spacer(Modifier.width(size.w(16f, 1.6f, 22f)))
            Column {
                V2Text(
                    stringResource(R.string.v2_steering_title),
                    size = size.w(20f, 2.3f, 28f),
                    weight = FontWeight.SemiBold,
                )
                V2Text(
                    stringResource(R.string.v2_steering_desc),
                    size = size.w(12f, 1.4f, 16f),
                    color = colors.text2,
                )
            }
        }
        Spacer(Modifier.height(size.h(10f, 1.4f, 16f)))
        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            V2SectionHeader(stringResource(R.string.v2_steering_group_car))
            Spacer(Modifier.height(size.h(8f, 1f, 10f)))
            V2Panel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(size.w(18f, 2.2f, 26f)),
                ) {
                    SteeringField(
                        label = stringResource(HostR.string.steering_car_model),
                        value = state.carModel,
                        hint = stringResource(HostR.string.steering_car_model_hint),
                        enabled = learning == null,
                        onValueChange = onCarModel,
                    )
                    Spacer(Modifier.height(size.h(12f, 1.5f, 18f)))
                    SteeringField(
                        label = stringResource(HostR.string.steering_head_unit),
                        value = state.headUnitModel,
                        hint = stringResource(HostR.string.steering_head_unit),
                        enabled = learning == null,
                        onValueChange = onHeadUnit,
                    )
                }
            }
            Spacer(Modifier.height(size.h(14f, 1.8f, 22f)))
            V2SectionHeader(stringResource(R.string.v2_steering_group_keys))
            Spacer(Modifier.height(size.h(8f, 1f, 10f)))
            V2Panel(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(horizontal = size.w(18f, 2.2f, 26f))) {
                    state.rows.forEachIndexed { index, row ->
                        SteeringRow(
                            row = row,
                            learning = learning == row.operation,
                            locked = learning != null && learning != row.operation,
                            onIdentify = { onIdentify(row.operation) },
                            onCancel = onCancelLearning,
                        )
                        if (index != state.rows.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth(),
                                thickness = 1.dp,
                                color = colors.stroke,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(size.h(12f, 1.5f, 18f)))
            state.message?.let { message ->
                V2WideText(
                    stringResource(message.res, *message.args.toTypedArray()),
                    size = size.w(12.5f, 1.5f, 17f),
                    color = if (learning != null) colors.accent else colors.text2,
                    maxLines = 3,
                )
                Spacer(Modifier.height(size.h(12f, 1.5f, 18f)))
            }
            V2PrimaryButton(
                text = stringResource(HostR.string.steering_save_and_upload),
                modifier = Modifier.fillMaxWidth(),
                enabled = learning == null,
                onClick = onSave,
            )
            if (state.showAccess) {
                Spacer(Modifier.height(size.h(10f, 1.2f, 14f)))
                V2GhostButton(
                    text = stringResource(HostR.string.steering_allow_access),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = learning == null,
                    onClick = onRequestAccess,
                )
            }
            if (state.showRestore) {
                Spacer(Modifier.height(size.h(10f, 1.2f, 14f)))
                V2GhostButton(
                    text = stringResource(HostR.string.steering_restore_defaults),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = learning == null,
                    onClick = onRestore,
                )
            }
            Spacer(Modifier.height(size.h(10f, 1.2f, 14f)))
            V2WideText(
                stringResource(state.cloudStateRes),
                size = size.w(11.5f, 1.35f, 15f),
                color = colors.text2,
                maxLines = 2,
            )
            Spacer(Modifier.height(size.h(16f, 2f, 24f)))
        }
    }
}

@Composable
private fun SteeringRow(
    row: SteeringRowUi,
    learning: Boolean,
    locked: Boolean,
    onIdentify: () -> Unit,
    onCancel: () -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = size.h(12f, 1.5f, 18f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        V2IconBadge(
            icon = operationIcon(row.operation),
            tint = if (row.assigned) colors.accent else colors.cyan,
        )
        Spacer(Modifier.width(size.w(14f, 1.6f, 20f)))
        Column(Modifier.weight(1f)) {
            V2Text(
                stringResource(row.titleRes),
                size = size.w(15f, 1.7f, 20f),
                weight = FontWeight.Medium,
            )
            V2Text(
                stringResource(
                    if (row.assigned) HostR.string.steering_assigned
                    else HostR.string.steering_unassigned,
                ),
                size = size.w(11.5f, 1.3f, 15f),
                color = if (row.assigned) colors.accent else colors.text3,
            )
        }
        Spacer(Modifier.width(size.w(10f, 1.2f, 16f)))
        if (learning) {
            V2GhostButton(
                text = stringResource(R.string.v2_action_cancel),
                onClick = onCancel,
            )
        } else {
            V2GhostButton(
                text = stringResource(HostR.string.steering_identify),
                enabled = !locked,
                onClick = onIdentify,
            )
        }
    }
}

@Composable
private fun SteeringField(
    label: String,
    value: String,
    hint: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val shape = RoundedCornerShape(size.w(12f, 1.4f, 18f))
    Column(Modifier.fillMaxWidth()) {
        V2Text(label, size = size.w(12f, 1.4f, 16f), color = colors.text2)
        Spacer(Modifier.height(size.h(7f, 0.9f, 10f)))
        Box(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.control)
                .border(1.dp, colors.controlStroke, shape)
                .padding(horizontal = size.w(16f, 1.8f, 24f), vertical = size.h(12f, 1.4f, 16f)),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = true,
                textStyle = TextStyle(
                    color = if (enabled) colors.text else colors.text3,
                    fontSize = size.w(15f, 1.6f, 19f).value.sp,
                ),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) {
                            V2Text(
                                hint,
                                size = size.w(15f, 1.6f, 19f),
                                color = colors.text2,
                            )
                        }
                        inner()
                    }
                },
            )
        }
    }
}

private fun operationIcon(operation: String): V2Icon = when (operation) {
    "next" -> V2Icon.SkipNext
    "previous" -> V2Icon.SkipPrevious
    "siri" -> V2Icon.Mic
    else -> V2Icon.PlayPause
}