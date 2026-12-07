package com.shilapi.xcertplay.ui.nav

import android.content.Context
import android.content.Intent
import com.shilapi.xcertplay.core.AirPlayPersistence
import com.shilapi.xcertplay.ui.carplay.CarPlayHostActivity
import com.shilapi.xcertplay.ui.carplay.CarPlayVideoActivity
import com.shilapi.xcertplay.ui.carplay.SameTaskCarPlayHostActivity
import com.shilapi.xcertplay.ui.tools.GeelyProjectionEditorActivity
import com.shilapi.xcertplay.ui.tools.ImageCropActivity
import com.shilapi.xcertplay.ui.tools.SteeringControlsActivity
import com.shilapi.xcertplay.ui.tools.VehicleMapProjectionActivity
import com.shilapi.xcertplay.ui.shell.HomeShellActivity

/**
 * Typed entry points for the pages inside this module.
 *
 * The pages used to be addressed by class-name strings from the host library; now that the pages
 * and their callers share one module, the compiler checks every route.
 */
object PageIntents {
    /** The CarPlay screen the current setting asks for, in a new task. */
    fun carPlay(context: Context): Intent = Intent(
        context,
        if (AirPlayPersistence.loadCarPlaySameTask(context)) {
            SameTaskCarPlayHostActivity::class.java
        } else {
            CarPlayHostActivity::class.java
        },
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    /** DiPlay's home screen, in a new task. */
    fun home(context: Context): Intent =
        Intent(context, HomeShellActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun imageCrop(context: Context): Intent = Intent(context, ImageCropActivity::class.java)

    fun projectionEditor(context: Context): Intent =
        Intent(context, GeelyProjectionEditorActivity::class.java)

    fun vehicleMap(context: Context): Intent = Intent(context, VehicleMapProjectionActivity::class.java)

    fun steeringControls(context: Context): Intent = Intent(context, SteeringControlsActivity::class.java)

    fun carPlayVideo(context: Context): Intent =
        Intent(context, CarPlayVideoActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
