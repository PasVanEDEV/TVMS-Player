package com.ipvio.stream

/**
 * Technical debt (2026-12-07, after T-082): a Movies/Series categories page that was open during a reload kept the
 * categories of the previous list (about 94,000 series titles in the emulator) until it was left. Now the page is closed
 * when the shown list changes and opened again by the home screen (the W-002 path, `AppNav.pendingVodCats`) as soon as
 * its data was built from the new list; the selected category is restored by name ([CatMemory]). Pure rules, no Android.
 */
object CatReloadLogic {
    /**
     * Close the page on a list change? Only a movie or series categories page ([area] set) without a title list on top:
     * Back from that list must still lead to the categories page (it keeps the old categories until then).
     */
    fun closeOnListChange(catsOpen: Boolean, browseOpen: Boolean, area: String?): Boolean = catsOpen && !browseOpen && area != null

    /** True while [AppNav.pendingVodCats] was set by a list change (main thread); a new area choice resets it. */
    var afterListChange = false

    /**
     * Open the categories page of [pending] now: that area is shown and has titles; after a list change also only when
     * its data was built from the shown list (not the previous result that stays visible while the new one is computed).
     */
    fun openNow(pending: Int, tab: Int, hasTitles: Boolean, afterListChange: Boolean, dataOfShownList: Boolean): Boolean =
        pending == tab && tab in 1..2 && hasTitles && (!afterListChange || dataOfShownList)
}
