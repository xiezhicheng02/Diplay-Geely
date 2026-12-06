package com.shilapi.xcertplay.ui.v2.vm

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shilapi.xcertplay.ui.v2.data.DiplayRepository
import com.shilapi.xcertplay.ui.v2.data.MockDiplayRepository
import com.shilapi.xcertplay.ui.v2.model.ConnectionKind
import com.shilapi.xcertplay.ui.v2.model.ConnectionPhase
import com.shilapi.xcertplay.ui.v2.model.HomeUiState
import com.shilapi.xcertplay.ui.v2.model.NetworkChoice
import com.shilapi.xcertplay.ui.v2.model.SettingsTab
import com.shilapi.xcertplay.ui.v2.model.SettingsUiState
import com.shilapi.xcertplay.ui.v2.model.WizardStep
import com.shilapi.xcertplay.ui.v2.model.WizardUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for the redesigned shell.
 *
 * The prototype only needs one shell with three screens, so one ViewModel keeps the repository
 * instance shared. If the screens grow independent state (e.g. a saved wizard draft), split it
 * into Home/Settings/Wizard ViewModels backed by the same repository.
 */
class DiplayViewModel(private val repository: DiplayRepository) : ViewModel() {

    val home: StateFlow<HomeUiState> = repository.home
    val settings: StateFlow<SettingsUiState> = repository.settings
    val wizard: StateFlow<WizardUiState> = repository.wizard

    private var wizardJob: Job? = null

    fun openSettings() = repository.openSettings(SettingsTab.DISPLAY)

    fun selectTab(tab: SettingsTab) = repository.openSettings(tab)

    fun onSettingRow(id: String, checked: Boolean = false, progress: Float = -1f) {
        repository.updateRow(id, checked, progress)
    }

    fun connectWireless() = repository.startWirelessWizard()

    fun connectUsb() {
        repository.connect(ConnectionKind.USB)
        viewModelScope.launch {
            delay(1_400)
            if (repository.home.value.phase == ConnectionPhase.CONNECTING) {
                repository.disconnect()
            }
        }
    }

    fun disconnect() = repository.disconnect()

    fun onWizardDevice(name: String) = repository.selectWizardDevice(name)

    fun onWizardNetwork(choice: NetworkChoice) = repository.selectWizardNetwork(choice)

    fun onWizardAdvance() {
        repository.advanceWizard()
        if (repository.wizard.value.step == WizardStep.CONNECTING) {
            startConnecting()
        }
    }

    private fun startConnecting() {
        wizardJob?.cancel()
        wizardJob = viewModelScope.launch {
            listOf(0.15f, 0.45f, 0.72f, 0.9f, 1f).forEach { progress ->
                delay(650)
                if (repository.wizard.value.step != WizardStep.CONNECTING) return@launch
                val label = when {
                    progress <= 0.33f -> 0
                    progress <= 0.66f -> 1
                    else -> 2
                }
                repository.updateWizardProgress(progress, label)
            }
            (repository as? MockDiplayRepository)?.completeWizard()
        }
    }

    fun closeWizard() {
        wizardJob?.cancel()
        repository.cancelWizard()
    }

    fun dismissWizardSuccess() {
        wizardJob?.cancel()
        repository.cancelWizard()
    }

    override fun onCleared() {
        wizardJob?.cancel()
        super.onCleared()
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val versionName = runCatching {
                        application.packageManager
                            .getPackageInfo(application.packageName, 0)
                            .versionName
                    }.getOrNull().orEmpty()
                    return DiplayViewModel(MockDiplayRepository(versionName)) as T
                }
            }
    }
}
