package com.shilapi.xcertplay.ui.shell.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.shilapi.xcertplay.cluster.hud.GeelyHudProjection
import com.shilapi.xcertplay.cluster.hud.GeelyProjectionView
import com.shilapi.xcertplay.cluster.hud.ProjectionField
import com.shilapi.xcertplay.cluster.hud.ProjectionVehicleFrame
import com.shilapi.xcertplay.cluster.hud.ProjectionVehicleReader
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.ui.shell.components.V2GhostButton
import com.shilapi.xcertplay.ui.shell.components.V2IconButton
import com.shilapi.xcertplay.ui.shell.components.V2IconBadge
import com.shilapi.xcertplay.ui.shell.components.V2Panel
import com.shilapi.xcertplay.ui.shell.components.V2PrimaryButton
import com.shilapi.xcertplay.ui.shell.components.V2SectionHeader
import com.shilapi.xcertplay.ui.shell.components.V2Switch
import com.shilapi.xcertplay.ui.shell.components.V2Text
import com.shilapi.xcertplay.ui.shell.components.V2WideText
import com.shilapi.xcertplay.ui.shell.design.LocalV2Colors
import com.shilapi.xcertplay.ui.shell.design.LocalV2Size
import com.shilapi.xcertplay.ui.shell.design.V2Icon
import com.shilapi.xcertplay.ui.shell.design.V2Icons
import com.shilapi.xcertplay.ui.shell.vm.ProjectionEditorViewModel
import kotlinx.coroutines.delay

/**
 * Compose port of the secondary-display layout editor: drag elements on the live preview, or
 * type exact percentages for the selected element.
 */
@Composable
fun ProjectionContent(
    state: ProjectionEditorViewModel.UiState,
    onBack: () -> Unit,
    onSelect: (ProjectionField) -> Unit,
    onInput: (Int, String) -> Unit,
    onApply: () -> Unit,
    onToggleVisible: () -> Unit,
    onAdd: (ProjectionField) -> Unit,
    onRemove: () -> Unit,
    onRestore: () -> Unit,
    onSave: () -> Unit,
    onElementsChanged: (List<com.shilapi.xcertplay.cluster.hud.ProjectionElement>) -> Unit,
) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val gutter = size.w(14f, 2.4f, 30f)
    var guidance by remember { mutableStateOf(GeelyHudProjection.currentGuidance()) }
    var vehicle by remember { mutableStateOf(GeelyHudProjection.currentVehicleFrame()) }
    var addOpen by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val reader = runCatching { ProjectionVehicleReader(context) { frame -> vehicle = frame } }.getOrNull()
        onDispose { reader?.close() }
    }
    LaunchedEffect(Unit) {
        while (true) {
            guidance = GeelyHudProjection.currentGuidance()
            delay(1_000L)
        }
    }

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
                V2Text(stringResource(R.string.v2_projection_title), size = size.w(20f, 2.5f, 32f), weight = FontWeight.SemiBold)
                V2WideText(
                    stringResource(R.string.v2_projection_desc),
                    size = size.w(11f, 1.05f, 15f),
                    color = colors.text2,
                    maxLines = 2,
                )
            }
        }
        Spacer(Modifier.height(size.h(10f, 1.4f, 16f)))
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(size.w(10f, 1.3f, 18f)),
        ) {
            V2Panel(modifier = Modifier.fillMaxWidth(), color = colors.surface) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = size.w(14f, 1.7f, 24f), vertical = size.w(10f, 1.1f, 16f)),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        V2IconBadge(V2Icon.Map, colors.accent, sizeOverride = size.w(26f, 2.3f, 34f), iconOverride = size.w(14f, 1.2f, 18f))
                        Spacer(Modifier.width(size.w(9f, 0.85f, 12f)))
                        Column(Modifier.weight(1f)) {
                            V2Text(stringResource(R.string.v2_projection_group_preview), size = size.w(13f, 1.3f, 18f), weight = FontWeight.SemiBold)
                            V2WideText(
                                state.display?.let { "${it.name} · ${it.width}×${it.height}" }
                                    ?: stringResource(R.string.v2_projection_no_display),
                                size = size.w(10f, 0.95f, 13f),
                                color = colors.text2,
                                maxLines = 2,
                            )
                        }
                    }
                    val aspect = state.display?.let { it.width.toFloat() / it.height.coerceAtLeast(1) } ?: 3f
                    val previewHeight = with(density) {
                        val available = size.w(320f, 68f, 1200f)
                        (available / aspect.coerceIn(0.5f, 16f)).coerceIn(size.w(90f, 9f, 320f), size.w(220f, 22f, 420f))
                    }
                    AndroidView(
                        factory = { ctx ->
                            GeelyProjectionView(ctx).apply {
                                editing = true
                                previewAspect = aspect
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = size.w(12f, 1.5f, 22f))
                            .height(previewHeight)
                            .clip(RoundedCornerShape(size.w(12f, 1.4f, 18f))),
                        update = { view ->
                            view.elements = state.elements
                            view.selected = state.selected
                            view.guidance = guidance
                            view.vehicle = vehicle
                            view.previewAspect = aspect
                            view.onSelection = { field ->
                                onSelect(field)
                                true
                            }
                            view.onGeometryChanged = { onElementsChanged(view.elements) }
                        },
                    )
                    Spacer(Modifier.height(size.w(10f, 1.0f, 14f)))
                }
            }

            V2SectionHeader(stringResource(R.string.v2_projection_group_elements))
            V2Panel(modifier = Modifier.fillMaxWidth(), color = colors.surface) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = size.w(10f, 1.1f, 16f)),
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = size.w(14f, 1.7f, 24f)),
                        horizontalArrangement = Arrangement.spacedBy(size.w(6f, 0.7f, 10f)),
                    ) {
                        state.elements.forEach { element ->
                            val active = element.field == state.selected
                            val label = stringResource(element.field.label)
                            Row(
                                Modifier
                                    .clip(CircleShape)
                                    .background(if (active) colors.accent else colors.control)
                                    .clickable { onSelect(element.field) }
                                    .padding(horizontal = size.w(12f, 1.1f, 16f), vertical = size.w(7f, 0.7f, 10f)),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (!element.visible) {
                                    Icon(
                                        V2Icons.of(V2Icon.Alert),
                                        contentDescription = null,
                                        tint = if (active) Color.White else colors.text3,
                                        modifier = Modifier.size(size.w(12f, 1.1f, 15f)),
                                    )
                                    Spacer(Modifier.width(size.w(4f, 0.4f, 6f)))
                                }
                                V2Text(
                                    label,
                                    size = size.w(11.5f, 1.1f, 15f),
                                    color = if (active) Color.White else colors.text2,
                                    weight = if (active) FontWeight.Medium else FontWeight.Normal,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(size.w(10f, 1.1f, 14f)))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = size.w(14f, 1.7f, 24f)),
                        horizontalArrangement = Arrangement.spacedBy(size.w(8f, 0.9f, 12f)),
                    ) {
                        Box(Modifier.weight(1f)) {
                            V2GhostButton(
                                stringResource(R.string.v2_projection_add),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { addOpen = true },
                            )
                            DropdownMenu(expanded = addOpen, onDismissRequest = { addOpen = false }) {
                                ProjectionField.entries
                                    .filter { field -> state.elements.none { it.field == field } }
                                    .forEach { field ->
                                        DropdownMenuItem(
                                            text = { V2Text(stringResource(field.label), size = size.w(11.5f, 1.1f, 15f)) },
                                            onClick = {
                                                addOpen = false
                                                onAdd(field)
                                            },
                                        )
                                    }
                            }
                        }
                        V2GhostButton(
                            stringResource(R.string.v2_projection_remove),
                            modifier = Modifier.weight(1f),
                            onClick = onRemove,
                        )
                    }
                }
            }

            V2SectionHeader(stringResource(R.string.v2_projection_group_geometry))
            V2Panel(modifier = Modifier.fillMaxWidth(), color = colors.surface) {
                Column(Modifier.fillMaxWidth()) {
                    val labels = listOf(
                        R.string.v2_projection_x,
                        R.string.v2_projection_y,
                        R.string.v2_projection_width,
                        R.string.v2_projection_height,
                    )
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = size.w(14f, 1.7f, 24f), vertical = size.w(8f, 0.9f, 12f)),
                        horizontalArrangement = Arrangement.spacedBy(size.w(8f, 0.9f, 12f)),
                    ) {
                        labels.forEachIndexed { index, labelRes ->
                            Column(Modifier.weight(1f)) {
                                V2Text(stringResource(labelRes), size = size.w(10f, 0.95f, 13f), color = colors.text2)
                                Spacer(Modifier.height(size.w(4f, 0.4f, 6f)))
                                GeometryField(
                                    value = state.inputs[index],
                                    onValueChange = { onInput(index, it) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = size.w(14f, 1.7f, 24f), vertical = size.w(6f, 0.7f, 10f)),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        V2Text(stringResource(R.string.v2_projection_visible), size = size.w(12.5f, 1.2f, 18f), modifier = Modifier.weight(1f))
                        V2Switch(state.elements.firstOrNull { it.field == state.selected }?.visible == true, onToggleVisible)
                    }
                    if (state.errorRes != 0) {
                        Row(Modifier.padding(horizontal = size.w(14f, 1.7f, 24f))) {
                            V2WideText(
                                stringResource(state.errorRes),
                                size = size.w(10.5f, 1.0f, 14f),
                                color = colors.danger,
                                maxLines = 2,
                            )
                        }
                        Spacer(Modifier.height(size.w(6f, 0.6f, 9f)))
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = size.w(14f, 1.7f, 24f))
                            .padding(bottom = size.w(10f, 1.0f, 14f)),
                        horizontalArrangement = Arrangement.spacedBy(size.w(8f, 0.9f, 12f)),
                    ) {
                        V2GhostButton(
                            stringResource(R.string.v2_projection_apply),
                            modifier = Modifier.weight(1f),
                            onClick = onApply,
                        )
                        V2GhostButton(
                            stringResource(R.string.v2_projection_restore),
                            modifier = Modifier.weight(1f),
                            onClick = onRestore,
                        )
                    }
                }
            }

            if (state.messageRes != 0) {
                Row(Modifier.padding(horizontal = size.w(4f, 0.4f, 6f))) {
                    V2WideText(
                        stringResource(state.messageRes),
                        size = size.w(10.5f, 1.0f, 14f),
                        color = colors.ok,
                        maxLines = 2,
                    )
                }
            }
            V2PrimaryButton(stringResource(R.string.v2_projection_save), modifier = Modifier.fillMaxWidth(), onClick = onSave)
            Spacer(Modifier.height(size.h(10f, 1.2f, 18f)))
        }
    }
}

@Composable
private fun GeometryField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalV2Colors.current
    val size = LocalV2Size.current
    Box(
        modifier
            .heightIn(min = size.w(44f, 4.6f, 60f))
            .clip(RoundedCornerShape(size.w(10f, 1.1f, 16f)))
            .background(colors.control)
            .border(1.dp, colors.controlStroke, RoundedCornerShape(size.w(10f, 1.1f, 16f)))
            .padding(horizontal = size.w(10f, 1.0f, 14f)),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(color = colors.text, fontSize = size.w(13f, 1.4f, 20f).value.sp),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
