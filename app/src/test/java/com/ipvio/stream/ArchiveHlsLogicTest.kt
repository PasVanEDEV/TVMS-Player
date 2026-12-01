package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

/** B-042: archive of a running show as HLS with discontinuity tags. */
class ArchiveHlsLogicTest {

    // Shape of the provider's playlist (1 Dec 2026): one-minute pieces, no discontinuity tag
    private val playlist = listOf(
        "#EXTM3U", "#EXT-X-VERSION:3", "#EXT-X-TARGETDURATION:60", "#EXT-X-MEDIA-SEQUENCE:0", "#EXT-X-PLAYLIST-TYPE:VOD",
        "#EXTINF:60.0,", "seg/0.ts?token=a", "#EXTINF:60.0,", "seg/1.ts?token=b", "#EXTINF:60.0,", "seg/2.ts?token=c",
        "#EXT-X-ENDLIST"
    ).joinToString("\n")

    @Test
    fun tagBeforeEveryPieceButTheFirst() {
        val out = ArchiveHlsLogic.addDiscontinuities(playlist).lines()
        assertEquals(2, out.count { it == "#EXT-X-DISCONTINUITY" })
        assertEquals("#EXT-X-DISCONTINUITY", out[out.indexOf("seg/0.ts?token=a") + 1])
        assertEquals("#EXT-X-DISCONTINUITY", out[out.indexOf("seg/1.ts?token=b") + 1])
        assertEquals("#EXTINF:60.0,", out[out.indexOf("#EXT-X-PLAYLIST-TYPE:VOD") + 1])
    }

    @Test
    fun piecesAndTagsStayInOrder() {
        val out = ArchiveHlsLogic.addDiscontinuities(playlist)
        assertEquals(playlist.lines().filter { !it.startsWith("#") }, out.lines().filter { !it.startsWith("#") })
        assertTrue(out.endsWith("#EXT-X-ENDLIST"))
    }

    @Test
    fun existingTagsAreNotDoubled() {
        val once = ArchiveHlsLogic.addDiscontinuities(playlist)
        assertEquals(once, ArchiveHlsLogic.addDiscontinuities(once))
    }

    @Test
    fun windowsLineEndsWork() {
        val out = ArchiveHlsLogic.addDiscontinuities(playlist.replace("\n", "\r\n"))
        assertEquals(2, out.lines().count { it.trim() == "#EXT-X-DISCONTINUITY" })
    }

    @Test
    fun notAPlaylistStaysUnchanged() {
        assertEquals("<html>403</html>", ArchiveHlsLogic.addDiscontinuities("<html>403</html>"))
        assertEquals("", ArchiveHlsLogic.addDiscontinuities(""))
    }

    @Test
    fun onlyArchivePlaylistsAreRewritten() {
        assertTrue(ArchiveHlsLogic.isArchivePlaylist("http://h.tv/timeshift/u/p/110/2026-12-01:09-55/7.m3u8"))
        assertTrue(ArchiveHlsLogic.isArchivePlaylist("http://h.tv/timeshift/u/p/110/2026-12-01:09-55/7.M3U8?x=1"))
        assertFalse(ArchiveHlsLogic.isArchivePlaylist("http://h.tv/timeshift/u/p/110/2026-12-01:09-55/7.ts"))
        assertFalse(ArchiveHlsLogic.isArchivePlaylist("http://h.tv/live/u/p/7.m3u8"))
        assertFalse(ArchiveHlsLogic.isArchivePlaylist("http://h.tv/hls/seg/0.ts?token=a"))
    }

    @Test
    fun runningShowUsesHlsPastShowKeepsTs() {
        val zone = TimeZone.getTimeZone("Europe/Amsterdam")
        val info = CatchupInfo(CatchupLogic.XC, 3)
        val live = "http://h.tv/live/u/p/7.ts"
        val start = 1_796_115_300L
        val end = start + 110 * 60
        val running = CatchupLogic.url(info, live, start, end, start + 12 * 60, zone)!!
        val past = CatchupLogic.url(info, live, start, end, end + 3600, zone)!!
        assertTrue(running, running.endsWith("/7.m3u8"))
        assertTrue(ArchiveHlsLogic.isArchivePlaylist(running))
        assertTrue(past, past.endsWith("/7.ts"))
    }

    @Test
    fun lastPieceStillBeingRecordedIsLeftOut() {
        val out = ArchiveHlsLogic.withoutLastPiece(playlist).lines()
        assertEquals(2, out.count { it.startsWith("#EXTINF") })
        assertFalse(out.contains("seg/2.ts?token=c"))
        assertTrue(out.contains("seg/1.ts?token=b"))
        assertEquals("#EXT-X-ENDLIST", out.last())
    }

    @Test
    fun singlePieceStays() {
        val one = listOf("#EXTM3U", "#EXTINF:60.0,", "seg/0.ts", "#EXT-X-ENDLIST").joinToString("\n")
        assertEquals(one, ArchiveHlsLogic.withoutLastPiece(one))
        assertEquals("<html>403</html>", ArchiveHlsLogic.withoutLastPiece("<html>403</html>"))
    }

    @Test
    fun bothStepsTogetherKeepAValidPlaylist() {
        val out = ArchiveHlsLogic.addDiscontinuities(ArchiveHlsLogic.withoutLastPiece(playlist)).lines()
        assertEquals(1, out.count { it == "#EXT-X-DISCONTINUITY" })
        assertTrue(out.first() == "#EXTM3U")
    }
}
