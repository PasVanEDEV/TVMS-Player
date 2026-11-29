package com.ipvio.stream

/**
 * TVMS (B-029): fixed entries of the Live TV category menu that the user can hide.
 * Only the row in the menu disappears; the views behind them keep working (e.g. "All channels" stays the fallback view).
 */
object LiveMenuLogic {
    /** Hideable menu keys, in menu order (same keys as the rows in LiveTab). */
    val KEYS = listOf("GUIDE", "SEARCH", "MULTI", FAV_CAT, "REC", "NEW", "ALL")

    /** German text keys of the rows, same order as [KEYS]. */
    val LABELS = listOf("TV-Guide", "Sender suchen", "Mehrfachansicht", "Favoriten", "Aufnahmen", "Neue Senderliste", "Alle Sender")

    /** Menu without the hidden fixed entries. Categories and own lists are never removed here. */
    fun visible(names: List<String>, hidden: Set<String>): List<String> =
        if (hidden.isEmpty()) names else names.filter { it !in KEYS || it !in hidden }

    /** Stored value: only known keys, so an old or broken value never hides anything else. */
    fun clean(stored: Collection<String>?): Set<String> = stored.orEmpty().filter { it in KEYS }.toSet()

    fun toggle(hidden: Set<String>, key: String): Set<String> =
        if (key !in KEYS) hidden else if (key in hidden) hidden - key else hidden + key

    fun shownCount(hidden: Set<String>): Int = KEYS.count { it !in hidden }
}
