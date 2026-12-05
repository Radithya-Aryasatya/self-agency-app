package com.selfagency.app.blocking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesTest {

    private val base = Rules(
        blockedApps = setOf("regular.app"),
        blockedSites = setOf("regular.com"),
        lockedApps = setOf("locked.app"),
        lockedSites = setOf("locked.com"),
    )

    @Test fun enabledMergesRegularAndUnblockable() {
        val e = base.effective()
        assertTrue(e.enabled)
        assertEquals(setOf("regular.app", "locked.app"), e.blockedApps)
        assertEquals(setOf("regular.com", "locked.com"), e.blockedSites)
        assertTrue(e.blockYoutubeShortsApp)
    }

    @Test fun pausedStillEnforcesUnblockable() {
        val e = base.copy(enabled = false).effective()
        assertTrue(e.enabled)
        assertEquals(setOf("locked.app"), e.blockedApps)
        assertEquals(setOf("locked.com"), e.blockedSites)
        assertFalse(e.blockYoutubeShortsApp)
        assertFalse(e.blockYoutubeShortsWeb)
        assertFalse(e.blockInstagramReelsApp)
        assertFalse(e.blockInstagramReelsWeb)
        assertEquals(UrlMatcher.Verdict.BlockedSite("locked.com"), UrlMatcher.evaluate("m.locked.com/x", e))
        assertEquals(UrlMatcher.Verdict.Allowed, UrlMatcher.evaluate("regular.com", e))
    }

    @Test fun pausedWithNothingUnblockableIsFullyOff() {
        val e = base.copy(enabled = false, lockedApps = emptySet(), lockedSites = emptySet()).effective()
        assertFalse(e.enabled)
    }
}
