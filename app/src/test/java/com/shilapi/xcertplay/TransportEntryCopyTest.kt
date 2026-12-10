package com.shilapi.xcertplay

import com.shilapi.xcertplay.ui.shell.screens.transportConnectedSubtitle
import com.shilapi.xcertplay.ui.shell.screens.transportEntryTitle
import org.junit.Assert.assertEquals
import org.junit.Test

class TransportEntryCopyTest {
    @Test
    fun idleCardsKeepTheConnectWording() {
        assertEquals("无线连接", transportEntryTitle(connected = false, wireless = true))
        assertEquals("有线 USB 连接", transportEntryTitle(connected = false, wireless = false))
    }

    @Test
    fun runningSessionTurnsTheCardsIntoReentryButtons() {
        assertEquals("无线投屏", transportEntryTitle(connected = true, wireless = true))
        assertEquals("USB 投屏", transportEntryTitle(connected = true, wireless = false))
        assertEquals("已连接 iPhone 15 Pro · 点击返回投屏", transportConnectedSubtitle("iPhone 15 Pro"))
    }
}
