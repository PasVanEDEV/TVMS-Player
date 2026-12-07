package com.ipvio.stream

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * T-083: one live-channel list object per shown playlist, used by the main screen and by the home data, so the
 * background preparation (genre rows, quality bundles, sport channels) and Live TV meet in the same caches. The
 * preparation runs after every list change, also when the TV guide is the start page and the home screen is not built.
 */
internal object LivePrep {
    private var src: List<Item>? = null
    private var live: List<Item> = emptyList()

    /** The live channels of [all] (same object for the same [all]); the previous list is let go at once. */
    @Synchronized
    fun liveOf(all: List<Item>): List<Item> {
        if (src !== all) { src = all; live = IdentityList.of(all.filter { it.kind == Kind.LIVE }) }
        return live
    }

    /** Genres, bundles and sport channels of [live] in the background (each keeps its result for this list object). */
    suspend fun prepare(live: List<Item>) = withContext(Dispatchers.Default) {
        runCatching { LiveGenre.split(live) }
        if (General.bundleLive) runCatching { LiveBundleLogic.bundle(live) }
        runCatching { SportWatch.prewarm(live) }
    }
}
