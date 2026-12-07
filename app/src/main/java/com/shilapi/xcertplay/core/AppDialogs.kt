package com.shilapi.xcertplay.core

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.view.ContextThemeWrapper
import com.shilapi.xcertplay.R

interface AppAppearanceOwner {
    val currentAppNight: Boolean
}

fun Context.appDialogTheme(): Int = if (
    (this as? AppAppearanceOwner)?.currentAppNight ?: resolveAppNightNow()
) {
    R.style.Theme_Xcertplay_Dialog_Dark
} else {
    R.style.Theme_Xcertplay_Dialog_Light
}

fun Context.appDialogContext(): Context = ContextThemeWrapper(this, appDialogTheme())

fun Context.appDialogBuilder(): AlertDialog.Builder = AlertDialog.Builder(this, appDialogTheme())

fun Context.appDialog(): Dialog = Dialog(this, appDialogTheme())
