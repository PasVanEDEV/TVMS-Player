package com.ipvio.stream

/**
 * B-043: playing a show from the archive (catchup). Positions are milliseconds from the start of the show, because the
 * archive address always starts at the show's start ([CatchupLogic.url]). Pure logic, no Android imports.
 */
object ArchivePlayLogic {
    /** Closer to live than this (seconds): the end of the recorded part goes live instead of asking again. */
    const val LIVE_GAP_SEC = 120L
    /** A new request must get at least this much further (seconds), otherwise the archive gives no more. */
    const val MIN_PROGRESS_SEC = 30L
    /** Shorter than this before the show's end (seconds) counts as "show seen to the end". */
    const val END_MARGIN_SEC = 60L

    /** Length of the show from the TV guide in ms (the server's duration can be far off). */
    fun lengthMs(prog: EpgEntry): Long = ((prog.end - prog.start) * 1000L).coerceAtLeast(0L)

    /**
     * Upper limit for a seek: the guide length, and where the player knows less (the recorded part of a running show),
     * that. One second before the end, so a seek does not end the show.
     */
    fun seekLimitMs(playerDurationMs: Long, prog: EpgEntry): Long {
        val len = lengthMs(prog)
        val lim = if (playerDurationMs in 1 until len) playerDurationMs else len
        return (lim - 1000L).coerceAtLeast(0L)
    }

    /**
     * Digit key [digit] (0-9) on an archive show: jump to that tenth of the show's guide length, but not past what the
     * player can play ([seekLimitMs]). The server's duration can be far off (seen: 26 hours), which jumped past the end.
     */
    fun digitTargetMs(digit: Int, playerDurationMs: Long, prog: EpgEntry): Long =
        (lengthMs(prog) * digit.coerceIn(0, 9) / 10).coerceAtMost(seekLimitMs(playerDurationMs, prog))

    sealed class End {
        /** Ask the archive again and continue at [atMs]. */
        data class Resume(val atMs: Long) : End()
        /** As before: the next show from the archive, otherwise live. */
        object NextOrLive : End()
    }

    /**
     * The archive stream ended at [posMs]. If the show is still on air and live is more than [LIVE_GAP_SEC] away, the
     * archive is asked again (it has recorded more meanwhile). [lastResumeMs] = position of the previous new request of
     * this show (null = none); without real progress since then the archive has nothing more.
     */
    fun onEnd(prog: EpgEntry, posMs: Long, nowSec: Long, lastResumeMs: Long?): End {
        val posSec = posMs / 1000L
        val len = prog.end - prog.start
        if (len <= 0 || posSec >= len - END_MARGIN_SEC) return End.NextOrLive
        if (nowSec - (prog.start + posSec) < LIVE_GAP_SEC) return End.NextOrLive
        if (lastResumeMs != null && posMs < lastResumeMs + MIN_PROGRESS_SEC * 1000L) return End.NextOrLive
        return End.Resume(posMs.coerceAtLeast(0L))
    }

    /** Watchdog: may it act? Not on an archive show before its first picture (its playlist can take long to come). */
    fun watchdogMayAct(archive: Boolean, readyOnce: Boolean): Boolean = !archive || readyOnce

    /** Watchdog: an archive show hanging in buffering is asked again at its position, at most this often. */
    const val MAX_STALL_RESUMES = 2
}
