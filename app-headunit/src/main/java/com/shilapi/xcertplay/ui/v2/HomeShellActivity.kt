package com.shilapi.xcertplay.ui.v2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.shilapi.xcertplay.AirPlayPersistence
import com.shilapi.xcertplay.AppAppearance
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.resolveAppNightNow
import com.shilapi.xcertplay.ui.applyVehicleSystemBars
import com.shilapi.xcertplay.ui.v2.components.V2ConfirmDialog
import com.shilapi.xcertplay.ui.v2.design.V2Canvas
import com.shilapi.xcertplay.ui.v2.design.V2Theme
import com.shilapi.xcertplay.ui.v2.screens.HomeContent
import com.shilapi.xcertplay.ui.v2.screens.SettingsContent
import com.shilapi.xcertplay.ui.v2.screens.UsbOverlay
import com.shilapi.xcertplay.ui.v2.screens.WizardOverlay
import com.shilapi.xcertplay.ui.v2.vm.DiplayViewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.shilapi.xcertplay.ui.v2.design.LocalV2Size

/**
 * Primary DiPlay interface: the Compose redesign, launched from the home screen.
 *
 * The activity is deliberately thin: it owns window chrome (immersive, day/night), navigation and
 * transient dialog state, while all data comes from [DiplayViewModel].
 *
 * Phase A keeps the legacy DiPlayActivity declared for flows that are not ported yet; once every
 * flow is wired the legacy activity can be deleted and this one renamed.
 */
class HomeShellActivity : ComponentActivity() {

    private val viewModel: DiplayViewModel by viewModels { DiplayViewModel.factory(application) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var night = this@HomeShellActivity.resolveAppNightNow()
        applyImmersiveMode(night)
        setContent {
            var nightState by remember { mutableStateOf(night) }
            val home by viewModel.home.collectAsState()
            val settings by viewModel.settings.collectAsState()
            val wizard by viewModel.wizard.collectAsState()

            var screen by rememberSaveable { mutableStateOf(V2Screen.HOME) }
            var confirmDisconnect by rememberSaveable { mutableStateOf(false) }
            var confirmReset by rememberSaveable { mutableStateOf(false) }

            val configuration = LocalConfiguration.current
            LaunchedEffect(nightState) { applyImmersiveMode(nightState) }

            BackHandler(
                enabled = screen != V2Screen.HOME || wizard.visible || home.connecting,
            ) {
                when {
                    wizard.visible -> viewModel.cancelWizard()
                    home.connecting -> viewModel.disconnect()
                    screen == V2Screen.SETTINGS -> screen = V2Screen.HOME
                }
            }

            V2Theme(
                night = nightState,
                widthDp = configuration.screenWidthDp.dp,
                heightDp = configuration.screenHeightDp.dp,
            ) {
                V2Canvas {
                    Box(Modifier.fillMaxSize()) {
                        when (screen) {
                            V2Screen.HOME -> HomeContent(
                                state = home,
                                night = nightState,
                                onToggleTheme = {
                                    nightState = !nightState
                                    AirPlayPersistence.saveAppAppearance(
                                        this@HomeShellActivity,
                                        if (nightState) AppAppearance.DARK else AppAppearance.LIGHT,
                                    )
                                },
                                onWireless = viewModel::connectWireless,
                                onUsb = viewModel::connectUsb,
                                onDisconnect = { confirmDisconnect = true },
                                onSettings = {
                                    viewModel.openSettings()
                                    screen = V2Screen.SETTINGS
                                },
                            )
                            V2Screen.SETTINGS -> SettingsContent(
                                state = settings,
                                onBack = { screen = V2Screen.HOME },
                                onTab = viewModel::selectTab,
                                onToggle = viewModel::onToggle,
                                onSegment = { rowId, value ->
                                    if (rowId == "theme") applyThemeSegment(value, nightState) { nightState = it }
                                    viewModel.onSegment(rowId, value)
                                },
                                onProgress = viewModel::onProgress,
                                onAction = { row ->
                                    if (row.id == "reset") confirmReset = true
                                },
                            )
                        }

                        if (home.connecting && home.kind == com.shilapi.xcertplay.ui.v2.model.ConnectionKind.USB) {
                            UsbOverlay(onCancel = viewModel::disconnect)
                        }
                        if (wizard.visible) {
                            WizardOverlay(
                                state = wizard,
                                onCancel = viewModel::cancelWizard,
                                onDevice = viewModel::selectDevice,
                                onNetwork = viewModel::selectNetwork,
                                onNext = viewModel::advanceWizard,
                                onFinish = {
                                    viewModel.finishWizard()
                                    viewModel.cancelWizard()
                                },
                                onEnterCarPlay = {
                                    viewModel.finishWizard()
                                    viewModel.cancelWizard()
                                },
                            )
                        }

                        if (confirmDisconnect) {
                            ConfirmOverlay(
                                title = getString(R.string.v2_dialog_disconnect_title),
                                body = getString(R.string.v2_dialog_disconnect_body),
                                confirmText = getString(R.string.v2_dialog_disconnect_confirm),
                                danger = true,
                                onConfirm = {
                                    confirmDisconnect = false
                                    viewModel.disconnect()
                                },
                                onCancel = { confirmDisconnect = false },
                            )
                        }
                        if (confirmReset) {
                            ConfirmOverlay(
                                title = getString(R.string.v2_dialog_reset_title),
                                body = getString(R.string.v2_dialog_reset_body),
                                confirmText = getString(R.string.v2_dialog_reset_confirm),
                                danger = true,
                                onConfirm = {
                                    confirmReset = false
                                    viewModel.resetAll()
                                    screen = V2Screen.HOME
                                },
                                onCancel = { confirmReset = false },
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applyImmersiveMode(this@HomeShellActivity.resolveAppNightNow())
    }

    private fun applyThemeSegment(value: String, night: Boolean, onNight: (Boolean) -> Unit) {
        when (value) {
            "light" -> {
                AirPlayPersistence.saveAppAppearance(this, AppAppearance.LIGHT)
                onNight(false)
            }
            "dark" -> {
                AirPlayPersistence.saveAppAppearance(this, AppAppearance.DARK)
                onNight(true)
            }
            else -> {
                AirPlayPersistence.saveAppAppearance(this, AppAppearance.AUTO)
                onNight(this@HomeShellActivity.resolveAppNightNow())
            }
        }
    }

    /** Hide the system bars and tint their icons to match the prototype's chrome. */
    private fun applyImmersiveMode(night: Boolean) {
        applyVehicleSystemBars(this, hideTopBar = true, hideBottomBar = true)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !night
            isAppearanceLightNavigationBars = !night
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        ViewCompat.requestApplyInsets(window.decorView)
    }
}

@Composable
private fun ConfirmOverlay(
    title: String,
    body: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    danger: Boolean = false,
) {
    val size = LocalV2Size.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(com.shilapi.xcertplay.ui.v2.design.LocalV2Colors.current.scrim),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(size.w(12f, 2.2f, 30f)),
        ) {
            V2ConfirmDialog(
                title = title,
                body = body,
                confirmText = confirmText,
                onConfirm = onConfirm,
                onCancel = onCancel,
                danger = danger,
            )
        }
    }
}

private enum class V2Screen { HOME, SETTINGS }

private val Int.dp get() = androidx.compose.ui.unit.Dp(this.toFloat())
