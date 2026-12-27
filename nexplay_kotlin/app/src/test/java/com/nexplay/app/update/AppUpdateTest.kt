package com.nexplay.app.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateTest {
    @Test
    fun releaseIsNewerThanDevBuild() {
        assertTrue(AppUpdater.isNewer("2.0", "2.0-dev"))
    }

    @Test
    fun bugfixIsNewerThanMajor() {
        assertTrue(AppUpdater.isNewer("2.1", "2.0"))
    }

    @Test
    fun hotfixIsNewerThanBugfix() {
        assertTrue(AppUpdater.isNewer("2.1.1", "2.1"))
    }

    @Test
    fun sameVersionIsNotNewer() {
        assertFalse(AppUpdater.isNewer("2.0", "2.0"))
    }

    @Test
    fun olderVersionIsNotNewer() {
        assertFalse(AppUpdater.isNewer("1.0.0", "2.0"))
    }
}
