package com.ipvio.stream

/**
 * B-040: the TV guide remembers the category chosen on the left. The guide is a new composition each time it opens
 * (after a channel was picked, Back in the player opens it again; the menu entry starts the player anew), so the
 * choice is kept here, by a stable key and not by index: the category list changes between openings ("Current list"
 * comes and goes). Pure logic, no Android imports.
 */
object GuideCatLogic {
    /** Fixed category keys; own lists and provider groups get a prefix so a group cannot collide with them. */
    const val CURRENT = "cur"
    const val ALL = "all"
    const val FAVS = "fav"
    fun listKey(id: Int): String = "l:$id"
    fun groupKey(name: String): String = "g:$name"

    /** Key of the category last chosen in the guide (lives as long as the app process). */
    @Volatile var remembered: String? = null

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
