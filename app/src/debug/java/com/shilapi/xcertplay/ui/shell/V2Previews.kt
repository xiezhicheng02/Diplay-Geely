package com.shilapi.xcertplay.ui.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.ui.shell.components.V2ConfirmDialog
import com.shilapi.xcertplay.ui.shell.data.MockDiplayRepository
import com.shilapi.xcertplay.ui.shell.design.V2Canvas
import com.shilapi.xcertplay.ui.shell.design.V2Theme
import com.shilapi.xcertplay.ui.shell.model.CarInfo
import com.shilapi.xcertplay.ui.shell.model.ConnectionKind
import com.shilapi.xcertplay.ui.shell.model.ConnectionPhase
import com.shilapi.xcertplay.ui.shell.model.NetworkChoice
import com.shilapi.xcertplay.ui.shell.model.SettingsTab
import com.shilapi.xcertplay.ui.shell.model.WizardStep
import com.shilapi.xcertplay.ui.shell.screens.AdvancedContent
import com.shilapi.xcertplay.ui.shell.screens.HomeContent
import com.shilapi.xcertplay.ui.shell.screens.SettingsContent
import com.shilapi.xcertplay.ui.shell.screens.UsbOverlay
import com.shilapi.xcertplay.ui.shell.screens.WizardOverlay

/*
 * Android Studio @Preview gallery for the redesigned interface (Phase A).
 *
 * These composables only live in the debug source set, so they are not part of the shipped app.
 * Open this file and use the "Split"/"Design" editor panes, picking a preview from the list.
 */

private val PREVIEW_CAR = CarInfo(speedKmh = 68, rpm = 1850, acOn = true, acTemp = 23, windowsOpen = 0)

private const val PORTRAIT_WIDTH_DP = 540
private const val PORTRAIT_HEIGHT_DP = 960
private const val LANDSCAPE_WIDTH_DP = 960
private const val LANDSCAPE_HEIGHT_DP = 540

@Composable
private fun PreviewFrame(
    night: Boolean,
    widthDp: Int = PORTRAIT_WIDTH_DP,
    heightDp: Int = PORTRAIT_HEIGHT_DP,
    content: @Composable () -> Unit,
) {
    V2Theme(night = night, widthDp = widthDp.dp, heightDp = heightDp.dp) {
        V2Canvas {
            Box(Modifier.fillMaxSize()) { content() }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Home
// ---------------------------------------------------------------------------------------------

@Preview(name = "Home · disconnected · portrait · dark", widthDp = PORTRAIT_WIDTH_DP, heightDp = PORTRAIT_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewHomeDisconnectedDark() {
    val repo = remember { MockDiplayRepository(previewCar = PREVIEW_CAR) }
    PreviewFrame(night = true) {
        HomeContent(
            state = repo.home.collectAsState().value,
            night = true,
            onToggleTheme = {},
            onWireless = {},
            onUsb = {},
            onDisconnect = {},
            onSettings = {},
        )
    }
}

@Preview(name = "Home · disconnected · portrait · light", widthDp = PORTRAIT_WIDTH_DP, heightDp = PORTRAIT_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewHomeDisconnectedLight() {
    val repo = remember { MockDiplayRepository(previewCar = PREVIEW_CAR) }
    PreviewFrame(night = false) {
        HomeContent(
            state = repo.home.collectAsState().value,
            night = false,
            onToggleTheme = {},
            onWireless = {},
            onUsb = {},
            onDisconnect = {},
            onSettings = {},
        )
    }
}

@Preview(name = "Home · connected · wireless · portrait", widthDp = PORTRAIT_WIDTH_DP, heightDp = PORTRAIT_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewHomeConnected() {
    val state = remember {
        MockDiplayRepository(previewCar = PREVIEW_CAR).home.value.copy(
            phase = ConnectionPhase.CONNECTED,
            kind = ConnectionKind.WIRELESS,
            phoneName = "iPhone 15 Pro",
            connectedSinceMillis = System.currentTimeMillis() - 65_000L,
        )
    }
    PreviewFrame(night = true) {
        HomeContent(
            state = state,
            night = true,
            onToggleTheme = {},
            onWireless = {},
            onUsb = {},
            onDisconnect = {},
            onSettings = {},
        )
    }
}

@Preview(name = "Home · landscape · dark", widthDp = LANDSCAPE_WIDTH_DP, heightDp = LANDSCAPE_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewHomeLandscape() {
    val repo = remember { MockDiplayRepository(previewCar = PREVIEW_CAR) }
    PreviewFrame(night = true, widthDp = LANDSCAPE_WIDTH_DP, heightDp = LANDSCAPE_HEIGHT_DP) {
        HomeContent(
            state = repo.home.collectAsState().value,
            night = true,
            onToggleTheme = {},
            onWireless = {},
            onUsb = {},
            onDisconnect = {},
            onSettings = {},
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Settings
// ---------------------------------------------------------------------------------------------

@Composable
private fun PreviewSettings(night: Boolean, tab: SettingsTab, widthDp: Int, heightDp: Int) {
    val repo = remember { MockDiplayRepository(previewCar = PREVIEW_CAR).apply { openSettings(tab) } }
    PreviewFrame(night = night, widthDp = widthDp, heightDp = heightDp) {
        SettingsContent(
            state = repo.settings.collectAsState().value,
            onBack = {},
            onTab = {},
            onToggle = {},
            onSegment = { _, _ -> },
            onProgress = { _, _ -> },
            onAction = {},
        )
    }
}

@Preview(name = "Settings · display · portrait · dark", widthDp = PORTRAIT_WIDTH_DP, heightDp = PORTRAIT_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewSettingsDisplay() = PreviewSettings(true, SettingsTab.DISPLAY, PORTRAIT_WIDTH_DP, PORTRAIT_HEIGHT_DP)

@Preview(name = "Settings · network · portrait · light", widthDp = PORTRAIT_WIDTH_DP, heightDp = PORTRAIT_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewSettingsNetwork() = PreviewSettings(false, SettingsTab.NETWORK, PORTRAIT_WIDTH_DP, PORTRAIT_HEIGHT_DP)

@Preview(name = "Settings · system · landscape · dark", widthDp = LANDSCAPE_WIDTH_DP, heightDp = LANDSCAPE_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewSettingsSystemLandscape() = PreviewSettings(true, SettingsTab.SYSTEM, LANDSCAPE_WIDTH_DP, LANDSCAPE_HEIGHT_DP)

// ---------------------------------------------------------------------------------------------
// Wireless wizard / USB / confirmations
// ---------------------------------------------------------------------------------------------

@Preview(name = "Wizard · choose phone", widthDp = PORTRAIT_WIDTH_DP, heightDp = PORTRAIT_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewWizardChooseDevice() {
    val wizard = remember { MockDiplayRepository(previewCar = PREVIEW_CAR).apply { startWirelessWizard() }.wizard.value }
    PreviewFrame(night = true) {
        Box(Modifier.fillMaxSize()) {
            WizardOverlay(
                state = wizard,
                onCancel = {},
                onDevice = {},
                onNetwork = {},
                onNext = {},
                onFinish = {},
                onEnterCarPlay = {},
            )
        }
    }
}

@Preview(name = "Wizard · choose network", widthDp = PORTRAIT_WIDTH_DP, heightDp = PORTRAIT_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewWizardChooseNetwork() {
    val wizard = remember {
        val state = MockDiplayRepository(previewCar = PREVIEW_CAR).apply { startWirelessWizard() }.wizard.value
        state.copy(step = WizardStep.NETWORK, selectedDevice = state.devices.firstOrNull()?.name)
    }
    PreviewFrame(night = true) {
        Box(Modifier.fillMaxSize()) {
            WizardOverlay(
                state = wizard,
                onCancel = {},
                onDevice = {},
                onNetwork = {},
                onNext = {},
                onFinish = {},
                onEnterCarPlay = {},
            )
        }
    }
}

@Preview(name = "Wizard · connecting", widthDp = PORTRAIT_WIDTH_DP, heightDp = PORTRAIT_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewWizardConnecting() {
    val wizard = remember {
        val state = MockDiplayRepository(previewCar = PREVIEW_CAR).apply { startWirelessWizard() }.wizard.value
        state.copy(
            step = WizardStep.CONNECT,
            selectedDevice = state.devices.firstOrNull()?.name,
            network = NetworkChoice.HOTSPOT,
            progress = 2,
        )
    }
    PreviewFrame(night = true) {
        Box(Modifier.fillMaxSize()) {
            WizardOverlay(
                state = wizard,
                onCancel = {},
                onDevice = {},
                onNetwork = {},
                onNext = {},
                onFinish = {},
                onEnterCarPlay = {},
            )
        }
    }
}

@Preview(name = "USB startup", widthDp = PORTRAIT_WIDTH_DP, heightDp = PORTRAIT_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewUsbStartup() {
    PreviewFrame(night = true) { UsbOverlay(onCancel = {}) }
}

@Preview(name = "Confirm · disconnect", widthDp = PORTRAIT_WIDTH_DP, heightDp = PORTRAIT_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewConfirmDisconnect() {
    PreviewFrame(night = true) {
        Box(Modifier.fillMaxSize()) {
            V2ConfirmDialog(
                title = stringResource(R.string.v2_dialog_disconnect_title),
                body = stringResource(R.string.v2_dialog_disconnect_body),
                confirmText = stringResource(R.string.v2_dialog_disconnect_confirm),
                onConfirm = {},
                onCancel = {},
                danger = true,
            )
        }
    }
}

@Preview(name = "Confirm · factory reset", widthDp = PORTRAIT_WIDTH_DP, heightDp = PORTRAIT_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewConfirmReset() {
    PreviewFrame(night = true) {
        Box(Modifier.fillMaxSize()) {
            V2ConfirmDialog(
                title = stringResource(R.string.v2_dialog_reset_title),
                body = stringResource(R.string.v2_dialog_reset_body),
                confirmText = stringResource(R.string.v2_dialog_reset_confirm),
                onConfirm = {},
                onCancel = {},
                danger = true,
            )
        }
    }
}
// ---------------------------------------------------------------------------------------------
// Advanced
// ---------------------------------------------------------------------------------------------

@Composable
private fun PreviewAdvanced(night: Boolean, widthDp: Int, heightDp: Int) {
    PreviewFrame(night = night, widthDp = widthDp, heightDp = heightDp) {
        AdvancedContent(onBack = {}, onItem = {})
    }
}

@Preview(name = "Advanced · portrait · dark", widthDp = PORTRAIT_WIDTH_DP, heightDp = PORTRAIT_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewAdvancedPortraitDark() = PreviewAdvanced(true, PORTRAIT_WIDTH_DP, PORTRAIT_HEIGHT_DP)

@Preview(name = "Advanced · portrait · light", widthDp = PORTRAIT_WIDTH_DP, heightDp = PORTRAIT_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewAdvancedPortraitLight() = PreviewAdvanced(false, PORTRAIT_WIDTH_DP, PORTRAIT_HEIGHT_DP)

@Preview(name = "Advanced · landscape · dark", widthDp = LANDSCAPE_WIDTH_DP, heightDp = LANDSCAPE_HEIGHT_DP, showBackground = true)
@Composable
private fun PreviewAdvancedLandscape() = PreviewAdvanced(true, LANDSCAPE_WIDTH_DP, LANDSCAPE_HEIGHT_DP)