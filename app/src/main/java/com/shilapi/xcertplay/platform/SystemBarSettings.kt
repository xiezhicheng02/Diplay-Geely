package com.shilapi.xcertplay.platform

import com.shilapi.xcertplay.R

fun addSystemBarControls(
    hideTopBar: Boolean,
    hideBottomBar: Boolean,
    onHideTopBarChanged: (Boolean) -> Unit,
    onHideBottomBarChanged: (Boolean) -> Unit,
    addSwitch: (label: Int, checked: Boolean, onChanged: (Boolean) -> Unit) -> Unit,
) {
    addSwitch(R.string.hide_the_status_bar, hideTopBar, onHideTopBarChanged)
    addSwitch(R.string.hide_the_navigation_bar, hideBottomBar, onHideBottomBarChanged)
}
