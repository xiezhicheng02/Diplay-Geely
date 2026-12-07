package com.shilapi.xcertplay.input.wheel

import android.content.Context
import com.shilapi.xcertplay.input.accessibility.WheelKeyService

/** Opt-in key routing shares the existing wheel accessibility service and authorization. */
object NavigationWheelSettings {
    private fun prefs(context: Context) = context.getSharedPreferences("diplay_navigation_wheel", Context.MODE_PRIVATE)
    fun enabled(context: Context): Boolean = prefs(context).getBoolean("enabled", false)
    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean("enabled", enabled).apply()
        WheelKeyService.settingsChanged()
        if (enabled) WheelKeyService.restoreIfNeeded(context)
    }
    fun recordAuthorization(context: Context) {
        prefs(context).edit().putBoolean("authorized", true).apply()
    }
    fun restoreAllowed(context: Context): Boolean =
        enabled(context) && prefs(context).getBoolean("authorized", false)
}
