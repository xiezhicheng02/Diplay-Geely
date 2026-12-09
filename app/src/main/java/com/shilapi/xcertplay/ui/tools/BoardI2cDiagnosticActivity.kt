package com.shilapi.xcertplay.ui.tools
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shilapi.xcertplay.engine.mfi.MfiProtocolMajorResult
import com.shilapi.xcertplay.engine.mfi.MfiSelfCheck
import com.shilapi.xcertplay.engine.mfi.MfiSelfCheckResult
import com.shilapi.xcertplay.engine.transport.LinuxI2cTransport
import com.shilapi.xcertplay.ui.theme.XcertplayTheme
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

import com.shilapi.xcertplay.core.resolveAppNightNow
import com.shilapi.xcertplay.core.AppAppearanceRuntime
import com.shilapi.xcertplay.ui.nav.PageIntents
/**
 * Board-level I2C/MFi self-check for Linux single-board builds that attach an Apple authentication
 * coprocessor to `/dev/i2c-N` (or drive it through a CH341 USB-to-I2C adapter).
 *
 * It is not part of the head-unit UI flow: there is no launcher entry, it is not exported, and it
 * only makes sense on builds that grant the app access to an I2C device node. Car head units do not
 * have that node, so a normal build never reaches this screen. Keep it for the DIY/board bring-up
 * path and open it with an explicit component (see `PageIntents.home`).
 */
class BoardI2cDiagnosticActivity : ComponentActivity() {
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private var status by mutableStateOf<DiagnosticStatus>(DiagnosticStatus.Idle)
    private var appNight by mutableStateOf(true)
    private var stopObservingAppearance: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appNight = resolveAppNightNow()
        enableEdgeToEdge()
        setContent {
            XcertplayTheme(darkTheme = appNight) {
                var devicePath by remember { mutableStateOf("/dev/i2c-1") }
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    Column(
                        modifier = Modifier.padding(padding).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("Board I2C diagnostic")
                        OutlinedTextField(
                            value = devicePath,
                            onValueChange = { devicePath = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Linux I2C device") },
                            singleLine = true,
                            enabled = status !is DiagnosticStatus.Running,
                        )
                        Button(
                            onClick = { runSelfCheck(devicePath) },
                            enabled = status !is DiagnosticStatus.Running,
                        ) {
                            Text("Run MFi self-check")
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(status.message())
                        Text("CH341 requires deployment-specific VID/PID configuration.")
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        appNight = resolveAppNightNow()
        stopObservingAppearance?.invoke()
        stopObservingAppearance = AppAppearanceRuntime.observeHost {
            runOnUiThread {
                if (!isFinishing && !isDestroyed) appNight = resolveAppNightNow()
            }
        }
    }

    override fun onPause() {
        stopObservingAppearance?.invoke()
        stopObservingAppearance = null
        super.onPause()
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    private fun runSelfCheck(devicePath: String) {
        status = DiagnosticStatus.Running
        executor.execute {
            val next = try {
                LinuxI2cTransport.open(devicePath).use { MfiSelfCheck(it).run() }
                    .let { DiagnosticStatus.Result(it) }
            } catch (error: LinkageError) {
                DiagnosticStatus.Failure(error.message ?: "I2C native library is unavailable")
            } catch (error: Exception) {
                DiagnosticStatus.Failure(error.message ?: error.javaClass.simpleName)
            }
            runOnUiThread {
                if (!isFinishing && !isDestroyed) status = next
            }
        }
    }
}

private sealed class DiagnosticStatus {
    data object Idle : DiagnosticStatus()
    data object Running : DiagnosticStatus()
    data class Result(val selfCheck: MfiSelfCheckResult) : DiagnosticStatus()
    data class Failure(val message: String) : DiagnosticStatus()

    fun message(): String = when (this) {
        Idle -> "Idle"
        Running -> "Running…"
        is Failure -> "Failed: $message"
        is Result -> {
            val chip = selfCheck.chip ?: return if (selfCheck.discovery.interrupted) {
                "MFi scan interrupted"
            } else {
                "Found: none"
            }
            val major = when (val result = chip.protocolMajor) {
                is MfiProtocolMajorResult.Value -> "%d".format(result.major)
                is MfiProtocolMajorResult.MfiFailure -> result.error.message ?: result.error.javaClass.simpleName
                is MfiProtocolMajorResult.TransportFailure -> result.error.message ?: result.error.javaClass.simpleName
            }
            "Found: 0x%02X; device version: 0x%02X; protocol major (raw): %s".format(
                chip.address7Bit,
                chip.deviceVersion,
                major,
            )
        }
    }
}
