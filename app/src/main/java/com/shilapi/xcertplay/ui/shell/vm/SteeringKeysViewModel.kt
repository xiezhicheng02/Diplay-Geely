package com.shilapi.xcertplay.ui.shell.vm

import android.app.Activity
import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shilapi.xcertplay.input.carplay.CarPlayMediaKeys
import com.shilapi.xcertplay.input.steering.SteeringBinding
import com.shilapi.xcertplay.input.steering.SteeringLogAccess
import com.shilapi.xcertplay.input.steering.SteeringObservedKey
import com.shilapi.xcertplay.input.steering.SteeringProfile
import com.shilapi.xcertplay.input.steering.SteeringProfiles
import com.shilapi.xcertplay.R as HostR
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** One row of the steering page; the host owns the four action keys. */
data class SteeringRowUi(
    val operation: String,
    @StringRes val titleRes: Int,
    val assigned: Boolean,
)

/** A status line: the host already owns all the steering copy in every locale. */
data class SteeringMessage(@StringRes val res: Int, val args: List<Any> = emptyList())

data class SteeringKeysUiState(
    val carModel: String = "",
    val headUnitModel: String = "",
    val rows: List<SteeringRowUi> = emptyList(),
    val learningOperation: String? = null,
    val message: SteeringMessage? = null,
    val showAccess: Boolean = false,
    val showRestore: Boolean = false,
    @StringRes val cloudStateRes: Int = HostR.string.steering_cloud_after_save,
)

/**
 * Compose port of the legacy steering panel. It keeps the same host contract:
 * [SteeringProfiles] stores the profile, [CarPlayMediaKeys] captures a key and applies it,
 * and [SteeringLogAccess] grants the log reader that makes capture possible.
 */
class SteeringKeysViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.applicationContext
    private var draft: SteeringProfile = SteeringProfiles.load(app) ?: SteeringProfile.draft()
    private var message: SteeringMessage? = null
    private var learningOperation: String? = null
    private var learningOwner: Activity? = null
    private var requestingAccess = false

    private val _state = MutableStateFlow(SteeringKeysUiState())
    val state: StateFlow<SteeringKeysUiState> = _state.asStateFlow()

    init {
        publish()
    }

    /** Re-reads access and cloud state after the panel became visible again. */
    fun onResume() = publish()

    fun setCarModel(value: String) {
        draft = draft.copy(carModel = value)
        message = null
        publish()
    }

    fun setHeadUnitModel(value: String) {
        draft = draft.copy(headUnitModel = value)
        message = null
        publish()
    }

    fun identify(owner: Activity, operation: String) {
        if (learningOperation != null) return
        learningOperation = operation
        learningOwner = owner
        message = SteeringMessage(HostR.string.steering_press_button, listOf(operationName(operation)))
        publish()
        runCatching {
            CarPlayMediaKeys.startSteeringLearning(app, owner) { observed -> observe(operation, observed) }
        }.onFailure { failure ->
            android.util.Log.w(TAG, "Could not start steering learning", failure)
            stopLearning()
            message = SteeringMessage(HostR.string.steering_no_key)
            publish()
        }
    }

    fun cancelLearning() {
        if (learningOperation == null) return
        stopLearning()
        message = SteeringMessage(HostR.string.steering_choose_button)
        publish()
    }

    fun save() {
        val profile = draft.copy(savedAt = System.currentTimeMillis())
        when {
            profile.carModel.isBlank() -> {
                message = SteeringMessage(HostR.string.steering_enter_car_model)
                publish()
                return
            }

            profile.headUnitModel.isBlank() -> {
                message = SteeringMessage(HostR.string.steering_enter_head_unit)
                publish()
                return
            }

            profile.bindings.isEmpty() -> {
                message = SteeringMessage(HostR.string.steering_identify_first)
                publish()
                return
            }
        }
        runCatching {
            SteeringProfiles.save(app, profile)
            CarPlayMediaKeys.reloadSteeringProfile(app)
        }.onSuccess {
            draft = profile
            message = SteeringMessage(HostR.string.steering_applied)
        }.onFailure { failure ->
            android.util.Log.w(TAG, "Could not save steering profile", failure)
            message = SteeringMessage(HostR.string.steering_save_failed)
        }
        publish()
    }

    fun restoreDefaults() {
        runCatching {
            SteeringProfiles.disable(app)
            CarPlayMediaKeys.reloadSteeringProfile(app)
        }.onSuccess {
            message = SteeringMessage(HostR.string.steering_default_restored)
        }.onFailure { failure ->
            android.util.Log.w(TAG, "Could not restore steering defaults", failure)
            message = SteeringMessage(HostR.string.steering_save_failed)
        }
        publish()
    }

    fun requestAccess() {
        if (requestingAccess) return
        requestingAccess = true
        message = SteeringMessage(HostR.string.steering_access_connecting)
        publish()
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { SteeringLogAccess.request(app) }
            requestingAccess = false
            message = SteeringMessage(
                when (result) {
                    SteeringLogAccess.Result.READY -> HostR.string.steering_choose_button
                    SteeringLogAccess.Result.APPROVAL_REQUIRED -> HostR.string.steering_access_approval
                    SteeringLogAccess.Result.UNAVAILABLE -> HostR.string.steering_access_unavailable
                    SteeringLogAccess.Result.DENIED -> HostR.string.steering_access_denied
                },
            )
            publish()
        }
    }

    override fun onCleared() {
        stopLearning()
        super.onCleared()
    }

    private fun observe(operation: String, observed: SteeringObservedKey?) {
        viewModelScope.launch(Dispatchers.Main.immediate) {
            if (learningOperation != operation) return@launch
            if (observed == null) {
                stopLearning()
                message = SteeringMessage(HostR.string.steering_no_key)
                publish()
                return@launch
            }
            if (observed.keyCode == 0) {
                if (observed.broadcastAction.isNotBlank()) {
                    message = SteeringMessage(
                        HostR.string.steering_press_again,
                        listOf(operationName(operation)),
                    )
                    publish()
                }
                return@launch
            }
            if (observed.event !in 0..4) {
                message = SteeringMessage(HostR.string.steering_event_incomplete)
                publish()
                return@launch
            }
            val captured = SteeringBinding(
                operation = operation,
                keyCode = observed.keyCode,
                event = observed.event,
                source = observed.source,
                logTag = observed.logTag,
                broadcastAction = observed.broadcastAction,
                keyExtra = observed.keyExtra,
                eventExtra = observed.eventExtra,
                logContains = observed.logContains,
            )
            val duplicate = draft.bindings.firstOrNull {
                it.operation != operation && it.inputId == captured.inputId
            }
            draft = draft.copy(
                bindings = draft.bindings.filterNot {
                    it.operation == operation || it.inputId == captured.inputId
                } + captured,
            )
            stopLearning()
            message = if (duplicate == null) {
                SteeringMessage(HostR.string.steering_filled, listOf(operationName(operation)))
            } else {
                SteeringMessage(
                    HostR.string.steering_reassigned,
                    listOf(operationName(duplicate.operation), operationName(operation)),
                )
            }
            publish()
        }
    }

    private fun stopLearning() {
        val owner = learningOwner
        learningOperation = null
        learningOwner = null
        if (owner != null) CarPlayMediaKeys.stopSteeringLearning(owner)
    }

    private fun publish() {
        val assigned = draft.bindings.associateBy { it.operation }
        _state.value = SteeringKeysUiState(
            carModel = draft.carModel,
            headUnitModel = draft.headUnitModel,
            rows = SteeringBinding.operations.map { operation ->
                SteeringRowUi(
                    operation = operation,
                    titleRes = operationTitle(operation),
                    assigned = assigned[operation] != null,
                )
            },
            learningOperation = learningOperation,
            message = message,
            showAccess = !SteeringLogAccess.granted(app) && !CarPlayMediaKeys.steeringDirectReady(),
            showRestore = SteeringProfiles.enabled(app) && SteeringProfiles.load(app) != null,
            cloudStateRes = when (SteeringProfiles.uploadState(app)) {
                "uploaded" -> HostR.string.steering_cloud_received
                "pending" -> HostR.string.steering_cloud_pending
                "failed" -> HostR.string.steering_cloud_failed
                else -> HostR.string.steering_cloud_after_save
            },
        )
    }

    private fun operationTitle(operation: String): Int = when (operation) {
        "next" -> HostR.string.steering_next
        "previous" -> HostR.string.steering_previous
        "siri" -> HostR.string.steering_voice
        else -> HostR.string.steering_play_pause
    }

    private fun operationName(operation: String): String = app.getString(operationTitle(operation))

    private companion object {
        const val TAG = "DiPlay-SteeringKeys"
    }
}