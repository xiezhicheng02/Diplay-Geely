package com.shilapi.xcertplay.ui.v2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.shilapi.xcertplay.AirPlayPersistence
import com.shilapi.xcertplay.AppAppearance
import com.shilapi.xcertplay.resolveAppNightNow
import com.shilapi.xcertplay.ui.applyVehicleSystemBars
import com.shilapi.xcertplay.ui.v2.design.V2Canvas
import com.shilapi.xcertplay.ui.v2.design.V2Theme
import com.shilapi.xcertplay.ui.v2.screens.HomeContent
import com.shilapi.xcertplay.ui.v2.screens.SettingsContent
import com.shilapi.xcertplay.ui.v2.screens.UsbOverlay
import com.shilapi.xcertplay.ui.v2.screens.WizardOverlay
import com.shilapi.xcertplay.ui.v2.vm.DiplayViewModel

/**
 * Primary DiPlay interface: the Compose redesign, launched from the home screen.
 *
 * The screens only talk to [DiplayViewModel], so phase C can swap the mock repository for the real
 * connection/settings services without touching the screens. The legacy DiPlayActivity stays
 * declared for the settings/connection flows that are not ported to the redesign yet.
 */
class HomeShellActivity : ComponentActivity() {

    private val viewModel: DiplayViewModel by viewModels { DiplayViewModel.factory(application) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyImmersiveMode(resolveAppNightNow())
        setContent {
            val context = LocalContext.current
            val configuration = LocalConfiguration.current
            val nightState = remember { mutableStateOf(this@HomeShellActivity.resolveAppNightNow()) }
            val night by nightState
            LaunchedEffect(night) { applyImmersiveMode(night) }
            val home by viewModel.home.collectAsState()
            val settings by viewModel.settings.collectAsState()
            val wizard by viewModel.wizard.collectAsState()
            var screen by rememberSaveable { mutableStateOf(ShellScreen.HOME) }
            var usbVisible by rememberSaveable { mutableStateOf(false) }

            BackHandler(enabled = wizard.visible || usbVisible || screen != ShellScreen.HOME) {
                when {
                    wizard.visible -> viewModel.closeWizard()
                    usbVisible -> {
                        usbVisible = false
                        viewModel.disconnect()
                    }
                    else -> screen = ShellScreen.HOME
                }
            }

            V2Theme(
                night = night,
                widthDp = configuration.screenWidthDp.toFloat(),
                heightDp = configuration.screenHeightDp.toFloat(),
            ) {
                V2Canvas(night = night) {
                    Box(Modifier.fillMaxSize()) {
                        when (screen) {
                            ShellScreen.HOME -> HomeContent(
                                state = home,
                                night = night,
                                onToggleTheme = {
                                    val target = if (night) AppAppearance.LIGHT else AppAppearance.DARK
                                    AirPlayPersistence.saveAppAppearance(context, target)
                                    nightState.value = target == AppAppearance.DARK
                                },
                                onWireless = viewModel::connectWireless,
                                onUsb = {
                                    usbVisible = true
                                    viewModel.connectUsb()
                                },
                                onDisconnect = viewModel::disconnect,
                                onSettings = {
                                    viewModel.openSettings()
                                    screen = ShellScreen.SETTINGS
                                },
                            )
                            ShellScreen.SETTINGS -> SettingsContent(
                                state = settings,
                                onBack = { screen = ShellScreen.HOME },
                                onTab = viewModel::selectTab,
                                onRow = { id, checked, progress ->
                                    viewModel.onSettingRow(id, checked, progress)
                                },
                            )
                        }

                        if (wizard.visible) {
                            WizardOverlay(
                                state = wizard,
                                onClose = viewModel::closeWizard,
                                onDevice = viewModel::onWizardDevice,
                                onNetwork = viewModel::onWizardNetwork,
                                onAdvance = viewModel::onWizardAdvance,
                            )
                        }
                        if (usbVisible) {
                            UsbOverlay(
                                onClose = {
                                    usbVisible = false
                                    viewModel.disconnect()
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    private enum class ShellScreen { HOME, SETTINGS }

    /**
     * The redesigned shell draws its own status row, so it owns the whole display: the vehicle
     * immersive flags hide the system bars exactly like the car build does, and the Compose canvas
     * is not inset by the system bars.
     */
    private fun applyImmersiveMode(night: Boolean) {
        applyVehicleSystemBars(this, hideTopBar = true, hideBottomBar = true)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !night
            isAppearanceLightNavigationBars = !night
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        ViewCompat.requestApplyInsets(window.decorView)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applyImmersiveMode(resolveAppNightNow())
    }
}
