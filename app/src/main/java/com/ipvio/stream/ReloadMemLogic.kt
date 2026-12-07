package com.ipvio.stream

/**
 * T-082 (maintainer, 7 Dec 2026): reloading a large playlist while the old one is shown. On the Streamer (heap 536 MB) the
 * app already used about 460 MB before the reload read anything, so the parse stopped for memory within seconds. Before
 * such a reload the app frees what it can rebuild, and a stop no longer asks for the languages again. Pure logic.
 */
object ReloadMemLogic {
    /** Free the rebuildable caches before the parse: only when a list is shown (a reload, not the first load). */
    fun freeBefore(listShown: Boolean): Boolean = listShown

    /**
     * After a stop for memory: ask for the languages on the next load only when no list was shown or the playlist is being
     * added. With a list shown the stop came from two lists side by side; the selection itself fits.
     */
    fun askAgainAfterStop(listShown: Boolean, adding: Boolean): Boolean = adding || !listShown

    /** Diagnostics line at the start of a reload (step 0: what the caches cost). Numbers only. */
    fun line(maxHeap: Long, usedBefore: Long, usedAfter: Long, titles: Int): String =
        "Reload memory: heap ${maxHeap / 1_000_000} MB, used ${usedBefore / 1_000_000} MB, after freeing caches " +
            "${usedAfter / 1_000_000} MB, $titles titles shown"

    const val STOP_LINE = "Reload stopped for memory: the new list did not fit next to the shown one; the shown list stays"

    /** T-082: rows whose kept scroll state was not asked for in playlist generation [gen] (not on screen with the new list). */
    fun staleRows(used: Map<String, Int>, keys: Collection<String>, gen: Int): List<String> = keys.filter { used[it] != gen }

    /** T-082: the scroll states of the home screen start new after a list change only when no home screen is composed. */
    fun renewScreenStates(homeComposed: Int): Boolean = homeComposed <= 0
}
