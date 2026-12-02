package com.ipvio.stream

/** Which computed home result may be shown (without Android, testable). */
object HomeDataLogic {
    /**
     * A result computed while the playlist was still empty (start-up, before the stored list is read) is stale once the
     * list is there: shown, it made Live TV say "No channels" with the content-mode hint for a few seconds.
     * [resultEmpty] = the result holds no titles, [listEmpty] = the current list is empty.
     */
    fun usable(resultEmpty: Boolean, listEmpty: Boolean): Boolean = !resultEmpty || listEmpty
}
