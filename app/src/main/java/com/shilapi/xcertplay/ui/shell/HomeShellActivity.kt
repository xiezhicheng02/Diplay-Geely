package com.shilapi.xcertplay.ui.shell

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.StringRes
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
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.shilapi.xcertplay.R
import com.shilapi.xcertplay.core.AirPlayPersistence
import com.shilapi.xcertplay.core.AppAppearance
import com.shilapi.xcertplay.core.resolveAppNightNow
import com.shilapi.xcertplay.platform.applyVehicleSystemBars
import com.shilapi.xcertplay.session.core.CarPlayBackgroundSession
import com.shilapi.xcertplay.session.core.OwnScreenStart
import com.shilapi.xcertplay.ui.nav.CarPlayScreen
import com.shilapi.xcertplay.ui.nav.PageIntents
import com.shilapi.xcertplay.ui.shell.components.V2ConfirmDialog
import com.shilapi.xcertplay.ui.shell.design.V2Canvas
import com.shilapi.xcertplay.ui.shell.design.V2Theme
import com.shilapi.xcertplay.ui.shell.model.SettingsTab
import com.shilapi.xcertplay.ui.shell.model.WizardOutcome
import com.shilapi.xcertplay.ui.shell.model.WizardStep
import com.shilapi.xcertplay.ui.shell.screens.AdvancedContent
import com.shilapi.xcertplay.ui.shell.screens.HomeContent
import com.shilapi.xcertplay.ui.shell.screens.HudTuningContent
import com.shilapi.xcertplay.ui.shell.screens.ProjectionContent
import com.shilapi.xcertplay.ui.shell.screens.SettingsContent
import com.shilapi.xcertplay.ui.shell.screens.SteeringKeysContent
import com.shilapi.xcertplay.ui.shell.screens.UsbOverlay
import com.shilapi.xcertplay.ui.shell.screens.WizardOverlay
import com.shilapi.xcertplay.ui.shell.vm.DiplayViewModel
import com.shilapi.xcertplay.ui.shell.vm.ProjectionEditorViewModel
import com.shilapi.xcertplay.ui.shell.vm.SteeringKeysViewModel
import com.shilapi.xcertplay.ui.tools.GeelyProjectionEditorActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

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
    private val steeringViewModel: SteeringKeysViewModel by viewModels()
    private val projectionViewModel: ProjectionEditorViewModel by viewModels()

    /**
     * A "page" extra asks for one screen, the way the legacy activity did: CarPlay sends
     * `settings`, and the connection cards send `connection`. The shell only knows the settings and
     * home screens; other legs (setup, recovery) stay in the legacy activity until they move over.
     */
    private val requestedPage = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedPage.value = intent?.getStringExtra("page")
        val night = this@HomeShellActivity.resolveAppNightNow()
        applyImmersiveMode(night)
        setContent {
            var nightState by remember { mutableStateOf(night) }
            val home by viewModel.home.collectAsState()
            val settings by viewModel.settings.collectAsState()
            val wizard by viewModel.wizard.collectAsState()
            val steering by steeringViewModel.state.collectAsState()
            val projection by projectionViewModel.state.collectAsState()

            var screen by rememberSaveable { mutableStateOf(V2Screen.HOME) }
            var confirmDisconnect by rememberSaveable { mutableStateOf(false) }
            var confirmReset by rememberSaveable { mutableStateOf(false) }

            val pendingPage by requestedPage
            LaunchedEffect(pendingPage) {
                when (pendingPage) {
                    "settings" -> {
                        viewModel.openSettings()
                        screen = V2Screen.SETTINGS
                    }

                    "connection", "network" -> {
                        viewModel.openSettings(SettingsTab.NETWORK)
                        screen = V2Screen.SETTINGS
                    }
                }
                if (pendingPage != null) requestedPage.value = null
            }

            // The wizard's last step starts the real CarPlay session; the session decides success.
            LaunchedEffect(wizard.visible, wizard.step) {
                if (wizard.visible &&
                    wizard.step == WizardStep.CONNECT &&
                    wizard.outcome == WizardOutcome.NONE
                ) {
                    // Both wizard transports (car hotspot and Wi-Fi Direct) are wireless sessions.
                    launchSession(wireless = true) {
                        // The manual hotspot has no credentials yet: close the wizard and send the
                        // driver to the Network page that owns those fields.
                        viewModel.cancelWizard()
                        viewModel.openSettings(SettingsTab.NETWORK)
                        screen = V2Screen.SETTINGS
                    }
                }
            }
            LaunchedEffect(wizard.connecting) {
                if (!wizard.connecting) return@LaunchedEffect
                while (isActive) {
                    if (CarPlayBackgroundSession.active) {
                        viewModel.completeWizardFromSession()
                        break
                    }
                    delay(400)
                }
            }

            val configuration = LocalConfiguration.current
            LaunchedEffect(nightState) { applyImmersiveMode(nightState) }

            BackHandler(
                enabled = screen != V2Screen.HOME || wizard.visible || home.connecting,
            ) {
                when {
                    wizard.visible -> cancelWizardAttempt()
                    home.connecting -> viewModel.disconnect()
                    screen == V2Screen.STEERING -> {
                        steeringViewModel.cancelLearning()
                        screen = V2Screen.ADVANCED
                    }

                    screen == V2Screen.PROJECTION -> screen = V2Screen.ADVANCED
                            screen == V2Screen.HUD -> screen = V2Screen.ADVANCED
                    screen == V2Screen.ADVANCED -> screen = V2Screen.SETTINGS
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
                                // The wireless card opens the pairing wizard; its last step starts CarPlay.
                                onWireless = { viewModel.connectWireless() },
                                onUsb = { launchSession(wireless = false) {} },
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
                                    if (rowId == "theme") applyThemeSegment(
                                        value,
                                        nightState
                                    ) { nightState = it }
                                    viewModel.onSegment(rowId, value)
                                    // The language resource configuration only changes after recreation.
                                    if (rowId == "lang") recreate()
                                },
                                onProgress = viewModel::onProgress,
                                onAction = { row ->
                                    when (row.id) {
                                        "advanced" -> screen = V2Screen.ADVANCED
                                        "reset" -> confirmReset = true
                                    }
                                },
                            )

                            V2Screen.ADVANCED -> AdvancedContent(
                                onBack = { screen = V2Screen.SETTINGS },
                                onItem = { id ->
                                    when (id) {
                                        "steering" -> screen = V2Screen.STEERING
                                        "projection" -> screen = V2Screen.PROJECTION
                                        "hud" -> screen = V2Screen.HUD
                                        else -> openAdvancedTool(id)
                                    }
                                },
                            )

                            V2Screen.PROJECTION -> ProjectionContent(
                                state = projection,
                                onBack = { screen = V2Screen.ADVANCED },
                                onSelect = projectionViewModel::select,
                                onInput = projectionViewModel::updateInput,
                                onApply = { projectionViewModel.applyGeometry() },
                                onToggleVisible = projectionViewModel::toggleVisible,
                                onAdd = projectionViewModel::add,
                                onRemove = projectionViewModel::removeSelected,
                                onRestore = projectionViewModel::restoreDefaults,
                                onSave = {
                                    projectionViewModel.save {
                                        screen = V2Screen.ADVANCED
                                        toast(R.string.v2_projection_saved)
                                    }
                                },
                                onElementsChanged = projectionViewModel::syncElements,
                            )

                            V2Screen.HUD -> HudTuningContent(
                                onBack = { screen = V2Screen.ADVANCED },
                            )

                            V2Screen.STEERING -> SteeringKeysContent(
                                state = steering,
                                onBack = {
                                    steeringViewModel.cancelLearning()
                                    screen = V2Screen.ADVANCED
                                },
                                onCarModel = steeringViewModel::setCarModel,
                                onHeadUnit = steeringViewModel::setHeadUnitModel,
                                onIdentify = { operation ->
                                    steeringViewModel.identify(this@HomeShellActivity, operation)
                                },
                                onCancelLearning = steeringViewModel::cancelLearning,
                                onSave = steeringViewModel::save,
                                onRestore = steeringViewModel::restoreDefaults,
                                onRequestAccess = steeringViewModel::requestAccess,
                            )
                        }

                        if (home.connecting && home.kind == com.shilapi.xcertplay.ui.shell.model.ConnectionKind.USB) {
                            UsbOverlay(onCancel = viewModel::disconnect)
                        }
                        if (wizard.visible) {
                            WizardOverlay(
                                state = wizard,
                                onCancel = { cancelWizardAttempt() },
                                onDevice = viewModel::selectDevice,
                                onNetwork = viewModel::selectNetwork,
                                onNext = viewModel::advanceWizard,
                                onFinish = {
                                    // Returning home keeps the running session in the background.
                                    viewModel.cancelWizard()
                                },
                                onEnterCarPlay = { enterCarPlay() },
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
                                    DiPlaySession.stop(this@HomeShellActivity) {
                                        viewModel.disconnect()
                                    }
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedPage.value = intent.getStringExtra("page")
    }

    override fun onResume() {
        super.onResume()
        // The CarPlay screen runs in its own task; when it closes the session state is the truth.
        viewModel.syncSession(CarPlayBackgroundSession.active)
        steeringViewModel.onResume()
    }

    override fun onStop() {
        steeringViewModel.cancelLearning()
        super.onStop()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applyImmersiveMode(this@HomeShellActivity.resolveAppNightNow())
    }

    /** Closing the wizard mid-attempt must not leave a CarPlay session running behind it. */
    private fun cancelWizardAttempt() {
        if (viewModel.wizard.value.connecting) {
            DiPlaySession.stop(this) { viewModel.cancelWizard() }
        } else {
            viewModel.cancelWizard()
        }
    }

    /** Bring the already running CarPlay screen back to the front, or start it when it stopped. */
    private fun enterCarPlay() {
        viewModel.cancelWizard()
        if (CarPlayBackgroundSession.active) {
            OwnScreenStart.start(
                this,
                CarPlayScreen.intent(this).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT),
            )
        } else {
            launchSession(wireless = true) {}
        }
    }

    private fun launchSession(wireless: Boolean, onHotspotDetails: () -> Unit) {
        when (DiPlaySession.start(this, wireless)) {
            is DiPlaySession.Outcome.Started -> Unit
            DiPlaySession.Outcome.Authentication -> toast(R.string.v2_toast_session_auth)
            DiPlaySession.Outcome.HotspotDetails -> {
                toast(R.string.v2_toast_session_hotspot)
                onHotspotDetails()
            }
        }
    }

    private fun toast(@StringRes id: Int) {
        Toast.makeText(this, id, Toast.LENGTH_SHORT).show()
    }

    private val advancedIconPicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                advancedIconCrop.launch(
                    PageIntents.imageCrop(this)
                        .setData(uri)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
                )
            }
        }
    private val advancedIconCrop =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) toast(R.string.v2_advanced_icon_saved)
        }

    /**
     * Advanced tools that already exist keep their own screen for now; the redesigned page only
     * routes to them. Tools that are not ported yet say so instead of opening the legacy screen.
     */
    private fun openAdvancedTool(id: String) {
        when (id) {
            "projection" -> startActivity(Intent(this, GeelyProjectionEditorActivity::class.java))
            "icon" -> advancedIconPicker.launch("image/*")
            else -> toast(R.string.v2_advanced_soon)
        }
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
    V2ConfirmDialog(
        title = title,
        body = body,
        confirmText = confirmText,
        onConfirm = onConfirm,
        onCancel = onCancel,
        danger = danger,
    )
}

private enum class V2Screen { HOME, SETTINGS, ADVANCED, STEERING, PROJECTION, HUD }

private val Int.dp get() = androidx.compose.ui.unit.Dp(this.toFloat())
