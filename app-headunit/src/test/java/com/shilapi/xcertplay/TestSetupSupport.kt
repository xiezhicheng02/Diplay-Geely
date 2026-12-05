package com.shilapi.xcertplay

import android.content.Context
import org.robolectric.RuntimeEnvironment

/**
 * Pins the launch page to Home so a test does not depend on whether this build packages the beta
 * MFi identity. Locally the identity is injected from DIPLAY_AUTH_ASSETS_DIR; the CI build has no
 * authentication assets at all.
 */
internal fun markSetupGuideSeen(context: Context = RuntimeEnvironment.getApplication()) {
    context.getSharedPreferences("diplay", Context.MODE_PRIVATE).edit()
        .putBoolean("setup_guide_seen", true).commit()
}

/** Whether this build packages the beta local MFi identity staged by DiPlayBootstrap. */
internal fun hasBundledLocalIdentity(context: Context): Boolean =
    runCatching { context.assets.open("offline-mfi/identity.pk8").close() }.isSuccess
