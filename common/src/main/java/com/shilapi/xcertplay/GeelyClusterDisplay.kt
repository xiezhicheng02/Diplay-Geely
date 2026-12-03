package com.shilapi.xcertplay

import android.os.Build
import android.view.Display
import com.shilapi.xcertplay.airplay.AirPlayDisplayConfig
import com.shilapi.xcertplay.airplay.AirPlaySafeArea
import com.shilapi.xcertplay.airplay.CarPlayClusterDisplay
import com.shilapi.xcertplay.airplay.SafeAreaRect

/**
 * Geely 博越L 23款 (FX11 / FX11_LOW) head unit: the instrument cluster is an ordinary
 * 2880x1080 presentation display (displayId 2, external HDMI), owned by no projection app.
 * Any app may show a Presentation on it; there is no BYD-style projection display, no
 * projection command to issue and no DiLink side-layer layout.
 *
 * Measured on this head unit (`ecarx` / `ecarx` / `FX11_LOW`, Android 11): the cluster is
 * displayId 2, 2880x1080, with `FLAG_PRESENTATION`, and an ordinary third-party
 * `Presentation` becomes that display's focused window and renders.
 *
 * The earlier 星越L 25款 (CS11_A4 / msmnile_gvmq / 1920x720) route is a different head unit.
 * This car reports `ecarx` / `FX11_LOW`, so selection is gated to the identifiers below.
 * The identifiers only admit the route; the display still has to look like this cluster.
 */
internal object GeelyClusterDisplay {

    /** Device name this head unit reports (`ro.product.device`). */
    private const val DEVICE = "ecarx"

    /** Product name this head unit reports (`ro.product.name`). */
    private const val PRODUCT = "ecarx"

    /** Model name that head unit reports. */
    private const val MODEL = "FX11_LOW"

    /** The cluster stream is the panel's own size: the cluster scales nothing. */
    const val STREAM_WIDTH = 2880
    const val STREAM_HEIGHT = 1080

    /**
     * The car where this cluster route has been measured: 博越L 23款 (FX11_LOW), reporting
     * `ecarx` / `ecarx` / `FX11_LOW`. All three identifiers are required because `ecarx` alone is
     * not unique across Qualcomm-based head units; the product and model pin the car, the same
     * identifiers the wheel-key support uses (`GeelyHeadUnit`). Values are compared without case,
     * because the build fields are not guaranteed to be lower case.
     */
    fun supported(
        device: String = Build.DEVICE,
        product: String = Build.PRODUCT,
        model: String = Build.MODEL,
    ): Boolean = device.equals(DEVICE, ignoreCase = true) &&
            product.equals(PRODUCT, ignoreCase = true) &&
            model.equals(MODEL, ignoreCase = true)

    /**
     * The cluster is the non-default presentation panel at the stream size. Its name is a
     * localized system string ("HDMI 屏幕"), so the name is deliberately not part of the match.
     */
    fun matches(displayId: Int, width: Int, height: Int, flags: Int): Boolean =
        displayId != Display.DEFAULT_DISPLAY &&
                (flags and Display.FLAG_PRESENTATION) != 0 &&
                width == STREAM_WIDTH && height == STREAM_HEIGHT

    fun matches(display: Display, width: Int, height: Int): Boolean =
        matches(display.displayId, width, height, display.flags)

    /**
     * A full-panel 2880x1080 stream. The cluster keeps its own readouts outside
     * [safeAreaRect], which the cluster-map settings editor produces.
     */
    fun streamConfig(
        content: CarPlayClusterDisplay.Content,
        safeAreaRect: SafeAreaRect? = null,
        markerXPercent: Int? = null,
        markerYPercent: Int? = null,
    ): AirPlayDisplayConfig {
        val config = CarPlayClusterDisplay.config(
            STREAM_WIDTH,
            STREAM_HEIGHT,
            scalePercent = 100,
            horizontalStep = 0,
            verticalStep = 0,
            content = content,
            markerXPercent = markerXPercent,
            markerYPercent = markerYPercent,
        )
        return if (safeAreaRect == null) config else config.copy(
            safeArea = AirPlaySafeArea.toInsets(
                safeAreaRect, STREAM_WIDTH,
                STREAM_HEIGHT, STREAM_WIDTH, STREAM_HEIGHT
            )
        )
    }
}
