package com.ipvio.stream

/**
 * TVMS (B-029): fixed entries of the Live TV category menu that the user can hide.
 * Only the row in the menu disappears; the views behind them keep working (e.g. "All channels" stays the fallback view).
 */
object LiveMenuLogic {
    /** Hideable menu keys, in menu order (same keys as the rows in LiveTab). */
    val KEYS = listOf("HOME", "GUIDE", "SEARCH", "MULTI", FAV_CAT, "REC", "NEW", "ALL")

    /** German text keys of the rows, same order as [KEYS]. */
    val LABELS = listOf("Start", "TV-Guide", "Sender suchen", "Mehrfachansicht", "Favoriten", "Aufnahmen", "Neue Senderliste", "Alle Sender")

    /** Menu rows that are actions or pickers, not a view of channels: never chosen as the view the tab opens on. */
    private val NOT_A_VIEW = setOf("PL", "SRC", "GUIDE", "SEARCH", "MULTI", "NEW", "HIDDEN")

    /** Menu without the hidden fixed entries. Categories and own lists are never removed here. */
    fun visible(names: List<String>, hidden: Set<String>): List<String> =
        if (hidden.isEmpty()) names else names.filter { it !in KEYS || it !in hidden }

    /** Stored value: only known keys, so an old or broken value never hides anything else. */
    fun clean(stored: Collection<String>?): Set<String> = stored.orEmpty().filter { it in KEYS }.toSet()

    fun toggle(hidden: Set<String>, key: String): Set<String> =
        if (key !in KEYS) hidden else if (key in hidden) hidden - key else hidden + key

    fun shownCount(hidden: Set<String>): Int = KEYS.count { it !in hidden }

    /**
     * B-029: the view Live TV opens on. Back from a stream ([fromPlayer]) goes to the category the channel was started from
     * ([stored]); without one, "All channels" (the watched channel is in it), not "Home". A normal visit opens on "Home".
     * Hidden entries are skipped. null = "Home" and "All channels" are both hidden: use [firstView].
     */
    fun startSel(fromPlayer: Boolean, stored: String?, hidden: Set<String>): String? {
        if (fromPlayer && stored != null && stored !in hidden) return stored
        return (if (fromPlayer) listOf("ALL", "HOME") else listOf("HOME", "ALL")).firstOrNull { it !in hidden }
    }

    /** "Start" shows recently watched channels and genre rows, not a channel list: its row has no channel count. */
    fun hasCount(key: String): Boolean = key != "HOME"

    /** First menu row that shows channels (a category, favourites, an own list), for when "Home" and "All channels" are hidden. */
    fun firstView(names: List<String>): String? = names.firstOrNull { it !in NOT_A_VIEW }
}
