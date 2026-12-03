package com.ipvio.stream

/**
 * Pure rules for the navigation menu (without Android) so they can be tested.
 * Guarantees: every area occurs exactly once and "Settings" (5) can never be hidden. "Start" (0) can be hidden since TVMS
 * B-031 (maintainer, 29 Nov 2026); the first visible area of [homeTab] then takes its place (start page, Home key, Back).
 */
object MenuLogic {
    const val COUNT = 12
    const val HOME = 0
    const val SEARCH = 4
    const val SETTINGS = 5
    /** Since round 13 (draft): TV guide, favorites (channels), "Meine Liste" (movies/series). */
    const val EPG = 6
    const val FAVS = 7
    const val MYLIST = 8
    /** Round 15 (addendum 17): History – recently watched, movies and series separate. */
    const val VERLAUF = 9
    /** Round 20: Sports – running and upcoming sports shows, sports channels. */
    const val SPORT = 10
    /** T-052a: sidebar tab with the downloads (queue, delete). */
    const val DOWNLOADS = 11
    /** As in the draft: Home, Live TV, movies, series, EPG, favorites, "Meine Liste", (search), settings. */
    val DEFAULT_ORDER = listOf(0, 3, 1, 2, SPORT, EPG, FAVS, MYLIST, VERLAUF, SEARCH, DOWNLOADS, 5)
    /**
     * Search sits at the top in the header, not in the sidebar: hidden by default. It can be shown under Settings > Menu.
     * TVMS B-049: the TV guide is shown by default, because it is the default start page (B-034) and leaving it goes to
     * its menu entry (B-037). Before, "4,6" hid it, so after a reset the start page had no menu entry.
     */
    const val DEFAULT_HIDDEN = "4"

    /**
     * Round 14 hid the TV guide once in menus stored before it ("menu_ver" < 2). B-049: only for such an old stored menu;
     * a new or reset menu (no stored "menu_hidden") keeps [DEFAULT_HIDDEN].
     */
    fun hideGuideOnUpgrade(storedVersion: Int, hasStoredHidden: Boolean): Boolean = storedVersion < 2 && hasStoredHidden

    fun parseOrder(raw: String?): List<Int> {
        val order = (raw ?: DEFAULT_ORDER.joinToString(",")).split(",").mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 0 until COUNT }.distinct().toMutableList()
        for (id in 0 until COUNT) if (id !in order) {
            // New area (saved order from before): insert before "Settings", not after
            val s = order.indexOf(SETTINGS)
            if (id >= EPG && s >= 0) order.add(s, id) else order.add(id)
        }
        return order
    }

    fun parseHidden(raw: String?): List<Int> =
        (raw ?: "").split(",").mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 0 until COUNT && it != SETTINGS }.distinct()

    /** Areas that cannot replace "Start": the TV guide opens as an overlay, Downloads shows only with downloads, Settings. */
    private val NOT_HOME = setOf(EPG, DOWNLOADS, SETTINGS)

    /**
     * B-031: the area that acts as "Start" (start page fallback, Home key, Back from the menu, exit): "Start" itself, or when
     * it is hidden the first visible area in menu order. When nothing else qualifies, "Start" stays (and stays shown).
     */
    fun homeTab(order: List<Int>, hidden: List<Int>): Int =
        if (HOME !in hidden) HOME else order.firstOrNull { it !in hidden && it !in NOT_HOME } ?: HOME

    fun move(order: List<Int>, id: Int, delta: Int): List<Int> {
        val i = order.indexOf(id)
        val j = i + delta
        if (i < 0 || j < 0 || j >= order.size) return order
        val m = order.toMutableList()
        m.removeAt(i); m.add(j, id)
        return m
    }

    fun toggle(hidden: List<Int>, id: Int): List<Int> {
        if (id == SETTINGS || id !in 0 until COUNT) return hidden
        return if (id in hidden) hidden - id else hidden + id
    }

    /** "Start" stays in the menu while it is the only area that can act as "Start" (see [homeTab]). */
    fun visible(order: List<Int>, hidden: List<Int>): List<Int> {
        val keepHome = homeTab(order, hidden) == HOME
        return order.filter { it !in hidden || (it == HOME && keepHome) }
    }
}
