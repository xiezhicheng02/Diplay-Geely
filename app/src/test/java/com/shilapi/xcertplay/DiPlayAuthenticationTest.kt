package com.shilapi.xcertplay

import android.content.Context
import android.os.Looper
import com.shilapi.xcertplay.engine.airplay.*
import com.shilapi.xcertplay.engine.orchestration.*
import com.shilapi.xcertplay.engine.transport.Iap2IdentificationConfig
import com.shilapi.xcertplay.engine.transport.UsbDeviceId
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.TimeUnit
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implements
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.LooperMode
import com.shilapi.xcertplay.connection.DiPlayBootstrap
import com.shilapi.xcertplay.core.AirPlayPersistence
import com.shilapi.xcertplay.session.core.CarPlayStatus
import com.shilapi.xcertplay.session.core.CarPlayController

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29], shadows = [DiPlayAuthenticationTest.NavigationOutputs::class])
@LooperMode(LooperMode.Mode.PAUSED)
class DiPlayAuthenticationTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private val directory get() = File(context.noBackupFilesDir, "offline-mfi")

    @Before fun setUp() {
        // The JVM test host has no vehicle SOME/IP gateway.
        shadowOf(context).declareActionUnbindable("com.ts.car.someip.SomeIpServerService")
        DiPlayBootstrap::class.java.getDeclaredField("ready").apply { isAccessible = true }
            .setBoolean(null, false)
    }

    @Test fun freshInstallStillDefaultsToLocalAuthentication() {
        assertEquals(MfiTarget.LOCAL, AirPlayPersistence.loadMfiTarget(context))
        if (hasBundledLocalIdentity(context)) {
            // A build with the beta identity stages it instead of failing.
            DiPlayBootstrap.ensure(context, MfiTarget.LOCAL)
            assertTrue(File(directory, "identity.pk8").exists())
            assertTrue(File(directory, "certificate.p7b").exists())
        } else {
            assertThrows(Exception::class.java) { DiPlayBootstrap.ensure(context, MfiTarget.LOCAL) }
        }
    }

    @Test fun savedUsbChoiceSurvivesBootstrapWithoutLocalAssets() {
        AirPlayPersistence.saveMfiTarget(context, MfiTarget.USB_CH341)
        DiPlayBootstrap.ensure(context, AirPlayPersistence.loadMfiTarget(context))
        assertEquals(MfiTarget.USB_CH341, AirPlayPersistence.loadMfiTarget(context))
        assertFalse(directory.exists())
        assertFalse(File(context.noBackupFilesDir, "offline-mfi-staging").exists())
    }

    @Test fun usbBootstrapDoesNotReadAnExistingBrokenLocalIdentity() {
        assertTrue(directory.mkdirs())
        File(directory, "identity.pk8").writeText("invalid local identity")
        DiPlayBootstrap.ensure(context, MfiTarget.USB_CH341)
        assertEquals("invalid local identity", File(directory, "identity.pk8").readText())
        assertFalse(File(directory, "certificate.p7b").exists())
        assertThrows(Exception::class.java) { DiPlayBootstrap.ensure(context, MfiTarget.LOCAL) }
    }

    @Test fun switchingFromUsbToLocalStillRequiresLocalIdentity() {
        DiPlayBootstrap.ensure(context, MfiTarget.USB_CH341)
        if (hasBundledLocalIdentity(context)) {
            // The bundled beta identity satisfies the switch; a source-only build does not.
            DiPlayBootstrap.ensure(context, MfiTarget.LOCAL)
            assertTrue(File(directory, "identity.pk8").exists())
        } else {
            assertThrows(Exception::class.java) { DiPlayBootstrap.ensure(context, MfiTarget.LOCAL) }
        }
    }

    @Test fun usbControllerWaitsForHardwareWithoutLocalAssets() {
        val statuses = startAuthentication(MfiTarget.USB_CH341)
        assertTrue(statuses.contains(CarPlayStatus.WaitingForMfi))
        assertFalse(statuses.any { it is CarPlayStatus.Failed })
        assertFalse(directory.exists())
    }

    @Test fun existingLocalDirectoryCannotOverrideUsbControllerSelection() {
        assertTrue(directory.mkdirs())
        File(directory, "identity.pk8").writeText("invalid local identity")
        val statuses = startAuthentication(MfiTarget.USB_CH341)
        assertTrue(statuses.contains(CarPlayStatus.WaitingForMfi))
        assertFalse(statuses.any { it is CarPlayStatus.Failed })
    }

    @Test fun missingLocalIdentityFailsWithoutFallingBackToUsb() {
        val statuses = startAuthentication(MfiTarget.LOCAL)
        assertTrue(statuses.any { it is CarPlayStatus.Failed })
        assertFalse(statuses.contains(CarPlayStatus.WaitingForMfi))
    }

    // Authentication tests do not have a real SOME/IP service. Avoid starting a periodic OEM
    // output worker that can bind again after Robolectric replaces the application context.
    @Implements(com.shilapi.xcertplay.engine.hud.BydNavigationOutputs::class, isInAndroidSdk = false)
    class NavigationOutputs {
        @Implementation fun start(context: Context) = Unit
    }

    private fun startAuthentication(target: MfiTarget): List<CarPlayStatus> {
        val statuses = mutableListOf<CarPlayStatus>()
        val controller = CarPlayController(context,
            CarPlayRuntimeConfig(mfiTarget = target,
                ch341Devices = if (target == MfiTarget.USB_CH341) listOf(UsbDeviceId(0x1a86, 0x5512)) else emptyList(),
                identification = Iap2IdentificationConfig("test", "test", "test", "test", "1", "1", 3)),
            AirPlayConfig("test", "02:00:00:00:00:02", "02:00:00:00:00:01", "1", AirPlayDisplayConfig(1920, 990)),
            AirPlayIdentity.generate(), PairingStore(), object : AirPlaySessionListener {}, object : AirPlayMediaHandler {},
            { statuses.add(it) },
        )
        try {
            controller.javaClass.getDeclaredMethod("startMfi").apply { isAccessible = true }.invoke(controller)
            val executor = controller.javaClass.getDeclaredField("executor").apply { isAccessible = true }
                .get(controller) as ExecutorService
            executor.submit {}.get(5, TimeUnit.SECONDS)
            shadowOf(Looper.getMainLooper()).idle()
            return statuses.toList()
        } finally {
            controller.close()
            assertTrue(controller.awaitClosed(2_000))
        }
    }
}
