package com.humantype.keyboard.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AppInfoTest {

    @Test
    fun formatVersion_combinesNameAndCode() {
        assertEquals("0.1.0 (1)", AppInfo.formatVersion("0.1.0", 1L))
    }

    @Test
    fun formatVersion_blankNameFallsBackToUnknown() {
        assertEquals("Unknown (3)", AppInfo.formatVersion("  ", 3L))
    }

    @Test
    fun formatVersion_nullCodeShowsNameOnly() {
        assertEquals("0.1.0", AppInfo.formatVersion("0.1.0", null))
    }

    @Test
    fun displayVersion_usesVersionNameAndCode() {
        val info = AppInfo(
            versionName = "1.2.3",
            versionCode = 42L,
            packageName = "com.humantype.keyboard",
            minSdk = 26,
            targetSdk = 37,
        )
        assertEquals("1.2.3 (42)", info.displayVersion)
    }
}
