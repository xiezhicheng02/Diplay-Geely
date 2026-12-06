package com.shilapi.xcertplay.ui

import android.content.Context
import android.content.Intent
import com.shilapi.xcertplay.AirPlayPersistence

/**
 * Addresses the head-unit pages that live in `:app-headunit` from `host` code.
 *
 * `host` must not depend on `:app-headunit`, so a page is named as an explicit component inside the
 * application's own package: the class strings below resolve against the app that ships them, which
 * lets a page move to another module without changing the callers here. These entry points never
 * leave the app, so they need no exported flag on the activity and no intent filter.
 *
 * Keep the class names in sync with the page declarations in `:app-headunit` and its manifest.
 */
object UiRoutes {
    const val DIPLAY_MAIN = "com.shilapi.xcertplay.ui.settings.DiPlayActivity"
    const val CARPLAY_HOST = "com.shilapi.xcertplay.ui.carplay.CarPlayHostActivity"
    const val CARPLAY_SAME_TASK = "com.shilapi.xcertplay.ui.carplay.SameTaskCarPlayHostActivity"
    const val IMAGE_CROP = "com.shilapi.xcertplay.ui.tools.ImageCropActivity"
    const val CARPLAY_VIDEO = "com.shilapi.xcertplay.ui.carplay.CarPlayVideoActivity"
    const val PROJECTION_EDITOR = "com.shilapi.xcertplay.ui.tools.GeelyProjectionEditorActivity"
    const val VEHICLE_MAP = "com.shilapi.xcertplay.ui.tools.VehicleMapProjectionActivity"
    const val STEERING_CONTROLS = "com.shilapi.xcertplay.ui.tools.SteeringControlsActivity"
    const val ADB_CLUSTER = "com.shilapi.xcertplay.ui.tools.AdbClusterActivity"
    const val BOARD_I2C_DIAGNOSTIC = "com.shilapi.xcertplay.ui.tools.BoardI2cDiagnosticActivity"

    /** An explicit component for one page; add flags at the call site that needs them. */
    fun page(context: Context, className: String): Intent =
        Intent().setClassName(context.packageName, className)

    /** The CarPlay screen the current setting asks for, in a new task. */
    fun carPlay(context: Context): Intent =
        page(context, if (AirPlayPersistence.loadCarPlaySameTask(context)) CARPLAY_SAME_TASK else CARPLAY_HOST)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    /** DiPlay's home screen, in a new task. The launcher intent follows whichever UI ships. */
    fun diPlay(context: Context): Intent =
        (context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?: page(context, DIPLAY_MAIN))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun imageCrop(context: Context): Intent = page(context, IMAGE_CROP)

    fun projectionEditor(context: Context): Intent = page(context, PROJECTION_EDITOR)

    fun vehicleMap(context: Context): Intent = page(context, VEHICLE_MAP)

    fun steeringControls(context: Context): Intent = page(context, STEERING_CONTROLS)

    fun adbCluster(context: Context): Intent = page(context, ADB_CLUSTER)

    fun boardI2cDiagnostic(context: Context): Intent = page(context, BOARD_I2C_DIAGNOSTIC)

    fun carPlayVideo(context: Context): Intent = page(context, CARPLAY_VIDEO).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
