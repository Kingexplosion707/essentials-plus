package com.sameerasw.essentials.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVersionPlusTest {
    @Test
    fun aHigherPlusBuildIsNewer() {
        assertTrue(AppVersion.isNewer("21.3-beta.1-plus.9", "21.3-beta.1-plus.10"))
        assertTrue(AppVersion.isNewer("21.3-beta.9-plus.3", "21.3-beta.10-plus.4"))
        assertFalse(AppVersion.isNewer("22.0-plus.4", "v22.0-plus.4"))
        assertFalse(AppVersion.isNewer("22.0-plus.4", "21.3-beta.1-plus.3"))
    }

    @Test
    fun originalVersionsStillCompareAsBefore() {
        assertTrue(AppVersion.isNewer("21.3-beta.1", "21.3"))
        assertFalse(AppVersion.isNewer("21.3", "21.3-beta.1"))
        assertTrue(AppVersion.isNewer("1.2.0", "1.10.0"))
    }

    @Test
    fun aPlusBuildIsNotAPreReleaseByItself() {
        assertFalse(AppVersion.isPreRelease("22.0-plus.4"))
        assertTrue(AppVersion.isPreRelease("21.3-beta.1-plus.1"))
        assertFalse(AppVersion.isPreRelease("22.0"))
    }

    @Test
    fun theNewestReleaseIsPickedByBuildNumber() {
        val tags = listOf("v21.3-beta.9-plus.9", "v22.0-plus.11", "v21.3-beta.10-plus.10")
        assertEquals("v22.0-plus.11", tags.maxWithOrNull(AppVersion.versionOrder))
    }
}
