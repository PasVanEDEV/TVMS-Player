package com.ipvio.stream

/**
 * B-040: the TV guide remembers the category chosen on the left. The guide is a new composition each time it opens
 * (after a channel was picked, Back in the player opens it again; the menu entry starts the player anew), so the
 * choice is kept here, by a stable key and not by index: the category list changes between openings ("Current list"
 * comes and goes). It is also stored per profile, so it survives a restart. Pure logic, no Android imports.
 */
object GuideCatLogic {
    /** Fixed category keys; own lists and provider groups get a prefix so a group cannot collide with them. */
    const val CURRENT = "cur"
    const val ALL = "all"
    const val FAVS = "fav"
    fun listKey(id: Int): String = "l:$id"
    fun groupKey(name: String): String = "g:$name"

    /** Key of the category last chosen in the guide (loaded from and saved to `ipvio_guide` "cat", see [GuidePrefs]). */
    @Volatile var remembered: String? = null

    /** Longest stored key accepted (group names are short; the value may come from a restored backup). */
    const val MAX_KEY = 300

    /**
     * Stored key → remembered key, or null when it is not a valid category key. "Current list" is not restored: it
     * stands for the list the guide was opened with, which does not exist after a restart.
     */
    fun restore(raw: String?): String? {
        if (raw.isNullOrBlank() || raw.length > MAX_KEY) return null
        return when {
            raw == ALL || raw == FAVS -> raw
            raw.startsWith("l:") && raw.length > 2 && raw.substring(2).all { it.isDigit() } && raw.length < 14 -> raw
            raw.startsWith("g:") -> raw
            else -> null
        }
    }

    /**
     * First row of the category list when the guide opens: two rows above the chosen category, so the chosen one is
     * on screen (its focus requester is only attached when the row is composed; Back and Left need it).
     */
    fun firstRow(catIdx: Int): Int = maxOf(catIdx - 2, 0)

    /**
     * Category index when the guide opens. [keys] are the categories in order, [hasCur] tells whether the category at an
     * index contains the playing channel, [explicitList] is true when the guide was opened with a list of its own
     * (first category "Current list", e.g. a Live TV category). The remembered category wins, except when an explicit
     * list was passed and the remembered category does not contain the playing channel: then that list is meant.
     */
    fun initialIndex(keys: List<String>, remembered: String?, explicitList: Boolean, hasCur: (Int) -> Boolean): Int {
        val i = if (remembered == null) -1 else keys.indexOf(remembered)
        if (i < 0) return 0
        if (explicitList && !hasCur(i)) return 0
        return i
    }
}
