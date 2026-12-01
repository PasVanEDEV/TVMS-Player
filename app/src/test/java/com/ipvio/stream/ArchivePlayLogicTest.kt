package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** B-043: time bar, end of the recorded part and stall recovery of archive shows. */
class ArchivePlayLogicTest {

    private val start = 1_796_115_300L // a show of 110 minutes
    private val show = EpgEntry("Coureur", "", start, start + 110 * 60)

    @Test
    fun lengthComesFromTheGuide() {
        assertEquals(110 * 60_000L, ArchivePlayLogic.lengthMs(show))
        assertEquals(0L, ArchivePlayLogic.lengthMs(EpgEntry("x", "", start, start - 5)))
    }

    @Test
    fun seekStopsAtTheRecordedPartOfARunningShow() {
        // player knows 50 minutes (recorded so far)
        assertEquals(50 * 60_000L - 1000, ArchivePlayLogic.seekLimitMs(50 * 60_000L, show))
    }

    @Test
    fun seekIgnoresAWrongServerDuration() {
        // server reported 26 hours, or nothing at all
        assertEquals(110 * 60_000L - 1000, ArchivePlayLogic.seekLimitMs(26 * 3_600_000L, show))
        assertEquals(110 * 60_000L - 1000, ArchivePlayLogic.seekLimitMs(-1L, show))
    }

    @Test
    fun endOfRecordedPartOfRunningShowAsksAgain() {
        // started from the beginning 20 minutes after the start, recorded part (20 min) watched; now 40 minutes in
        val end = ArchivePlayLogic.onEnd(show, 20 * 60_000L, start + 40 * 60, null)
        assertEquals(ArchivePlayLogic.End.Resume(20 * 60_000L), end)
    }

    @Test
    fun closeToLiveGoesLive() {
        val end = ArchivePlayLogic.onEnd(show, 39 * 60_000L, start + 40 * 60, null)
        assertEquals(ArchivePlayLogic.End.NextOrLive, end)
    }

    @Test
    fun showSeenToTheEndGoesToTheNextShow() {
        assertEquals(ArchivePlayLogic.End.NextOrLive, ArchivePlayLogic.onEnd(show, 110 * 60_000L - 30_000, start + 5 * 3600, null))
    }

    @Test
    fun noProgressSinceLastRequestGoesLive() {
        // asked again at 20:00, ended again at 20:10 without new picture
        assertEquals(ArchivePlayLogic.End.NextOrLive, ArchivePlayLogic.onEnd(show, 20 * 60_000L + 10_000, start + 40 * 60, 20 * 60_000L))
        // real progress: ask again
        assertEquals(ArchivePlayLogic.End.Resume(25 * 60_000L), ArchivePlayLogic.onEnd(show, 25 * 60_000L, start + 40 * 60, 20 * 60_000L))
    }

    @Test
    fun brokenGuideEntryGoesOnAsBefore() {
        assertEquals(ArchivePlayLogic.End.NextOrLive, ArchivePlayLogic.onEnd(EpgEntry("x", "", start, start), 0L, start + 60, null))
    }

    @Test
    fun watchdogWaitsForTheFirstPictureOfAnArchiveShow() {
        assertEquals(false, ArchivePlayLogic.watchdogMayAct(archive = true, readyOnce = false))
        assertEquals(true, ArchivePlayLogic.watchdogMayAct(archive = true, readyOnce = true))
        // live and movies as before
        assertEquals(true, ArchivePlayLogic.watchdogMayAct(archive = false, readyOnce = false))
    }

    @Test
    fun archivePlaylistWaitsLongerThanTheOtherRequests() {
        assertEquals(true, ArchiveHlsLogic.PLAYLIST_READ_TIMEOUT_MS > 30_000)
    }

    @Test
    fun digitKeyUsesTheGuideLengthNotAWrongServerDuration() {
        // past show, server reports 26 hours: 5 = half of the 110-minute show, not 13 hours
        assertEquals(55 * 60_000L, ArchivePlayLogic.digitTargetMs(5, 26 * 3_600_000L, show))
        // running show, 50 minutes recorded: 9 = 99 minutes would be beyond, so the recorded end
        assertEquals(50 * 60_000L - 1000, ArchivePlayLogic.digitTargetMs(9, 50 * 60_000L, show))
        assertEquals(0L, ArchivePlayLogic.digitTargetMs(0, 50 * 60_000L, show))
    }
}
