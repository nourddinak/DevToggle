package com.devtoggle.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreTest {
    @Test fun independentStates() {
        val s = DevStates(dev = false, usb = true, wifi = true)
        assertFalse(s[DevSetting.DEV_OPTIONS])
        assertTrue(s[DevSetting.USB_DEBUGGING])
        assertTrue(s[DevSetting.WIRELESS_DEBUGGING])
        assertEquals(2, s.activeCount(wifiSupported = true))
        assertEquals(1, s.activeCount(wifiSupported = false))
    }

    @Test fun versions() {
        assertTrue(isNewer("2.0.0", "1.0.1"))
        assertTrue(isNewer("v2.10", "2.9.9"))
        assertFalse(isNewer("2.0.0", "2.0.0"))
        assertFalse(isNewer("2.0.0-beta", "2.0.0"))
    }

    @Test fun notes() = assertEquals(
        "DevToggle 2.0\nInstant switches\n•  One-tap setup\nSee the README",
        plainNotes("# DevToggle 2.0\n\nInstant **switches**\n- One-tap `setup`\nSee the [README](https://x.y)"),
    )

    @Test fun fixItIssues() {
        assertEquals(emptyList<Issue>(), issues(hasPermission = true))
        assertEquals(listOf(Issue.NO_PERMISSION), issues(hasPermission = false))
    }
}
