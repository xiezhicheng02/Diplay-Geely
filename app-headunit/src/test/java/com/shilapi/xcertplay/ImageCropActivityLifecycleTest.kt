package com.shilapi.xcertplay

import com.shilapi.xcertplay.ui.tools.ImageCropActivity
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The crop page may be opened without an image; it must finish cleanly instead of crashing in onDestroy. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28, 33], manifest = Config.NONE)
class ImageCropActivityLifecycleTest {

    @Test
    fun openingWithoutAnImageFinishesAndDestroysCleanly() {
        val controller = Robolectric.buildActivity(ImageCropActivity::class.java)
        controller.create()
        assertTrue(controller.get().isFinishing)
        controller.pause().stop().destroy()
    }
}
