package com.shilapi.xcertplay.ui.v2.vm

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shilapi.xcertplay.ui.v2.data.DiplayRepository
import com.shilapi.xcertplay.ui.v2.data.MockDiplayRepository
import com.shilapi.xcertplay.ui.v2.data.SettingsBackend
import com.shilapi.xcertplay.ui.v2.data.WizardBackend
import com.shilapi.xcertplay.ui.v2.model.ConnectionKind
import com.shilapi.xcertplay.ui.v2.model.HomeUiState
import com.shilapi.xcertplay.ui.v2.model.NetworkChoice
import com.shilapi.xcertplay.ui.v2.model.SettingsTab
import com.shilapi.xcertplay.ui.v2.model.SettingsUiState
import com.shilapi.xcertplay.ui.v2.model.WizardUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Shell view model for the redesigned UI.
 *
 * Phase A talks to [MockDiplayRepository]; the composables only ever observe these state flows, so
 * swapping in the real bridge is a single constructor change (Phase C).
 */
class DiplayViewModel(
    private val repository: DiplayRepository,
) : ViewModel() {

    val home: StateFlow<HomeUiState> = repository.home
    val settings: StateFlow<SettingsUiState> = repository.settings
    val wizard: StateFlow<WizardUiState> = repository.wizard

    private var usbJob: Job? = null
    private var wizardJob: Job? = null

    fun openSettings(tab: SettingsTab = SettingsTab.DISPLAY) = repository.openSettings(tab)

    fun selectTab(tab: SettingsTab) = repository.selectTab(tab)

    fun onToggle(rowId: String) = repository.toggle(rowId)

    fun onSegment(rowId: String, value: String) = repository.selectSegment(rowId, value)

    fun onProgress(rowId: String, progress: Float) = repository.setProgress(rowId, progress)

    fun resetAll() = repository.resetAll()

    fun connectWireless() {
        repository.startWirelessWizard()
    }

    fun connectUsb() {
        if (usbJob?.isActive == true) return
        repository.connect(ConnectionKind.USB)
        usbJob = viewModelScope.launch {
            delay(USB_BOOT_MILLIS)
            repository.completeConnection(ConnectionKind.USB)
        }
    }

    fun syncSession(active: Boolean) = repository.syncSession(active)

    fun disconnect() = repository.disconnect()

    fun selectDevice(name: String) = repository.selectDevice(name)

    fun selectNetwork(choice: NetworkChoice) = repository.selectNetwork(choice)

    fun advanceWizard() {
        val before = repository.wizard.value
        repository.advanceWizard()
        val after = repository.wizard.value
        if (before.step == com.shilapi.xcertplay.ui.v2.model.WizardStep.NETWORK &&
            after.step == com.shilapi.xcertplay.ui.v2.model.WizardStep.CONNECT
        ) {
            startWizardProgress()
        }
    }

    fun cancelWizard() {
        repository.cancelWizard()
        wizardJob?.cancel()
    }

    /** Accept the successful pairing; the next home frame shows the connected state. */
    fun finishWizard() {
        repository.completeWizard()
    }

    private fun startWizardProgress() {
        wizardJob?.cancel()
        repository.setWizardStage(0)
        wizardJob = viewModelScope.launch {
            delay(700)
            repository.setWizardStage(1)
            delay(900)
            repository.setWizardStage(2)
            // Stage 3 and the success page wait for the real CarPlay session instead of a timer.
        }
    }

    /** The real session is up; turn the wizard into its success page. */
    fun completeWizardFromSession() = repository.completeWizard()

    override fun onCleared() {
        usbJob?.cancel()
        wizardJob?.cancel()
        super.onCleared()
    }

    companion object {
        private const val USB_BOOT_MILLIS = 2_600L

        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val versionName = runCatching {
                        application.packageManager
                            .getPackageInfo(application.packageName, 0)
                            .versionName
                    }.getOrNull().orEmpty()
                    return DiplayViewModel(
                        MockDiplayRepository(
                            wizardBackend = WizardBackend(application.applicationContext),
                    versionName = if (versionName.isBlank()) "1.2.0" else versionName,
                    backend = SettingsBackend(application.applicationContext),
                ),
                    ) as T
                }
            }
    }
}
