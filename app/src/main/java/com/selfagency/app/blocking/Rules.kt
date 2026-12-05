package com.selfagency.app.blocking

/** Immutable snapshot of everything the user has chosen to block. */
data class Rules(
    val enabled: Boolean = true,
    val blockedApps: Set<String> = emptySet(),
    val blockedSites: Set<String> = emptySet(),
    /** "Unblockable" apps: can never be removed, and stay blocked even while blocking is paused. */
    val lockedApps: Set<String> = emptySet(),
    /** "Unblockable" websites: same rules as [lockedApps]. */
    val lockedSites: Set<String> = emptySet(),
    val blockYoutubeShortsApp: Boolean = true,
    val blockYoutubeShortsWeb: Boolean = true,
    val blockInstagramReelsApp: Boolean = true,
    val blockInstagramReelsWeb: Boolean = true,
) {
    /**
     * The rules the blocker should actually enforce right now.
     * Unblockable items are always included; everything else only applies while blocking is enabled.
     */
    fun effective(): Rules {
        val paused = !enabled
        return copy(
            enabled = !paused || lockedApps.isNotEmpty() || lockedSites.isNotEmpty(),
            blockedApps = (if (paused) emptySet() else blockedApps) + lockedApps,
            blockedSites = (if (paused) emptySet() else blockedSites) + lockedSites,
            blockYoutubeShortsApp = blockYoutubeShortsApp && !paused,
            blockYoutubeShortsWeb = blockYoutubeShortsWeb && !paused,
            blockInstagramReelsApp = blockInstagramReelsApp && !paused,
            blockInstagramReelsWeb = blockInstagramReelsWeb && !paused,
        )
    }
}

object KnownApps {
    const val YOUTUBE = "com.google.android.youtube"
    const val INSTAGRAM = "com.instagram.android"
}
