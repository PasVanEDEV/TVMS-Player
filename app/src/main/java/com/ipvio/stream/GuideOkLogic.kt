package com.ipvio.stream

/**
 * B-041: what OK does on a show in the TV guide. A running show on a channel with archive (catchup) offers a choice
 * between the live picture and "From the beginning"; everything else keeps its direct action. Pure logic, no Android.
 */
object GuideOkLogic {
    enum class Action { REMIND, ARCHIVE, CHOOSE, WATCH }

    /**
     * [start]/[end] of the show and [now] in seconds, [archive] = archive details of the channel (null = none).
     * Later show: reminder. Past show in the archive: play it. Running show the archive can play from its start: choose.
     * Otherwise: watch the channel live.
     */
    fun action(start: Long, end: Long, now: Long, archive: CatchupInfo?): Action = when {
        ReminderLogic.canRemind(start, now) -> Action.REMIND
        !CatchupLogic.canPlay(archive, start, end, now) -> Action.WATCH
        end <= now -> Action.ARCHIVE
        else -> Action.CHOOSE
    }

    /** Options of the choice, in this order; the first one has the focus (live stays one OK away). */
    val CHOICES = listOf("Live ansehen", "Von Anfang an")
    const val LIVE = 0
    const val FROM_START = 1
}
