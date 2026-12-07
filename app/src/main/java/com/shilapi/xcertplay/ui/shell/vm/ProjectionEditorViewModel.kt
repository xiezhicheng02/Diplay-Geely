package com.shilapi.xcertplay.ui.shell.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.shilapi.xcertplay.cluster.hud.GeelyHudDisplay
import com.shilapi.xcertplay.cluster.hud.GeelyHudProjection
import com.shilapi.xcertplay.cluster.hud.GeelyProjectionLayout
import com.shilapi.xcertplay.cluster.hud.ProjectionElement
import com.shilapi.xcertplay.cluster.hud.ProjectionField
import com.shilapi.xcertplay.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

/** Keeps the projection draft, the field selection and the four geometry inputs in sync. */
class ProjectionEditorViewModel(application: Application) : AndroidViewModel(application) {

    data class UiState(
        val elements: List<ProjectionElement> = emptyList(),
        val selected: ProjectionField = ProjectionField.NAVIGATION,
        val inputs: List<String> = List(4) { "" },
        val display: GeelyHudDisplay? = null,
        val errorRes: Int = 0,
        val messageRes: Int = 0,
    )

    private val _state = MutableStateFlow(
        UiState(
            elements = GeelyProjectionLayout.load(application),
            display = GeelyHudProjection.selectedDisplay(application),
        ),
    )
    val state: StateFlow<UiState> = _state

    init {
        refreshInputs()
        _state.update { it.copy(selected = it.elements.firstOrNull()?.field ?: ProjectionField.NAVIGATION) }
        refreshInputs()
    }

    fun select(field: ProjectionField) {
        if (_state.value.selected == field) return
        if (!applyGeometry(showErrors = false)) return
        _state.update { it.copy(selected = field) }
        refreshInputs()
    }

    fun syncElements(elements: List<ProjectionElement>) {
        _state.update { it.copy(elements = elements) }
        refreshInputs()
    }

    fun updateInput(index: Int, text: String) {
        _state.update { current ->
            current.copy(inputs = current.inputs.toMutableList().also { it[index] = text }, errorRes = 0)
        }
    }

    fun toggleVisible() {
        val selected = _state.value.selected
        val elements = _state.value.elements.map {
            if (it.field == selected) it.copy(visible = !it.visible) else it
        }
        _state.update { it.copy(elements = elements, messageRes = 0) }
    }

    fun applyGeometry(showErrors: Boolean = true): Boolean {
        val current = _state.value
        val item = current.elements.firstOrNull { it.field == current.selected } ?: return true
        val numbers = current.inputs.map { it.trim().replace(',', '.').toFloatOrNull()?.div(100f) }
        if (numbers.any { it == null || !it.isFinite() }) {
            if (showErrors) _state.update { it.copy(errorRes = R.string.v2_projection_invalid) }
            return false
        }
        val updated = item.copy(
            x = numbers[0]!!,
            y = numbers[1]!!,
            width = numbers[2]!!,
            height = numbers[3]!!,
        )
        if (runCatching { updated.validated() }.isFailure) {
            if (showErrors) _state.update { it.copy(errorRes = R.string.v2_projection_invalid) }
            return false
        }
        _state.update { it.copy(elements = it.elements.map { old -> if (old.field == updated.field) updated else old }, errorRes = 0) }
        return true
    }

    fun add(field: ProjectionField) {
        val current = _state.value
        if (current.elements.any { it.field == field }) return
        val defaults = ProjectionElement(field, 0.05f, 0.1f, 0.25f, 0.4f)
        _state.update {
            it.copy(elements = it.elements + defaults, selected = field, errorRes = 0, messageRes = 0)
        }
        refreshInputs()
    }

    fun removeSelected() {
        val current = _state.value
        val remaining = current.elements.filterNot { it.field == current.selected }
        val next = remaining.firstOrNull()?.field ?: ProjectionField.NAVIGATION
        _state.update { it.copy(elements = remaining, selected = next, errorRes = 0, messageRes = 0) }
        refreshInputs()
    }

    fun restoreDefaults() {
        _state.update {
            it.copy(
                elements = GeelyProjectionLayout.defaults(),
                selected = ProjectionField.NAVIGATION,
                errorRes = 0,
                messageRes = 0,
            )
        }
        refreshInputs()
    }

    /** Persists the draft and asks the running projection window to re-apply it. */
    fun save(onSaved: () -> Unit) {
        if (!applyGeometry()) return
        val app = getApplication<Application>()
        runCatching {
            GeelyProjectionLayout.save(app, _state.value.elements)
            GeelyHudProjection.applyLayout()
        }.onSuccess {
            _state.update { it.copy(messageRes = R.string.v2_projection_saved, errorRes = 0) }
            // Re-read so a clamps/rounding done by the host shows up in the editor.
            _state.update { it.copy(elements = GeelyProjectionLayout.load(app)) }
            refreshInputs()
            onSaved()
        }.onFailure {
            _state.update { it.copy(errorRes = R.string.v2_projection_save_failed) }
        }
    }

    private fun refreshInputs() {
        val current = _state.value
        val item = current.elements.firstOrNull { it.field == current.selected }
        val numbers = item?.let { listOf(it.x, it.y, it.width, it.height) }
        _state.update {
            it.copy(inputs = (0 until 4).map { index ->
                numbers?.get(index)?.let { value -> String.format(Locale.US, "%.2f", value * 100f) }.orEmpty()
            })
        }
    }
}
