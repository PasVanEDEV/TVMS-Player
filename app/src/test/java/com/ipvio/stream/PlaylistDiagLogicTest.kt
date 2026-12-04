package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Diagnostics lines for playlist downloads and stream starts. */
class PlaylistDiagLogicTest {
    @Test fun downloadStartSaysWhetherSomethingPlays() {
        assertEquals("Playlist download started (while playing)", PlaylistDiagLogic.diagLine("download start", "while playing"))
    }

    @Test fun downloadDoneShowsMegabytes() {
        assertEquals("Playlist download done (81 MB)", PlaylistDiagLogic.diagLine("download(api)", "entries=319220 bytes=81383574"))
        assertEquals("Playlist download done (12 MB)", PlaylistDiagLogic.diagLine("download", "bytes=12000000 sized=true tailCut=0"))
        assertEquals("Playlist download done", PlaylistDiagLogic.diagLine("download", "no size"))
    }

    @Test fun otherStepsStayOutOfTheDiagnosticsLog() {
        assertNull(PlaylistDiagLogic.diagLine("parsed", "live=1"))
        assertNull(PlaylistDiagLogic.diagLine("cache", "live=1"))
        assertEquals("Playlist load failed (OutOfMemoryError)", PlaylistDiagLogic.diagLine("load failed", "OutOfMemoryError"))
    }

    @Test fun streamLine() {
        assertEquals("Stream started (live)", PlaylistDiagLogic.streamLine(true, false))
        assertEquals("Stream started while the playlist loads", PlaylistDiagLogic.streamLine(false, true))
        assertEquals("Stream started (live) while the playlist loads", PlaylistDiagLogic.streamLine(true, true))
    }

    // Faster loading, step 0: time per load step in Diagnostics
    @Test fun loadTimesSumPerStepInOrder() {
        val t = PlaylistDiagLogic.LoadTimes()
        var clock = 0L
        t.measure("download", { clock }) { clock += 61_000 }
        t.measure("scan", { clock }) { clock += 38_250 }
        t.measure("parse", { clock }) { clock += 95_000 }
        t.add("scan", 1_000)
        assertEquals(39_250, t.get("scan"))
        assertEquals("download 61.0 s, scan 39.3 s, parse 95.0 s, total 195.3 s", t.line(195_300))
        t.clear()
        assertEquals("total 0.0 s", t.line(0))
    }

    @Test fun loadTimesCountAFailedStepToo() {
        val t = PlaylistDiagLogic.LoadTimes()
        var clock = 0L
        runCatching { t.measure("parse", { clock }) { clock += 5_000; error("stop") } }
        assertEquals(5_000, t.get("parse"))
    }

    @Test fun timingStepGoesToDiagnostics() {
        assertEquals("Playlist load times: download 1.0 s, total 1.0 s", PlaylistDiagLogic.diagLine("timing", "download 1.0 s, total 1.0 s"))
        assertEquals("Playlist download done (443 MB, compressed: gzip)", PlaylistDiagLogic.diagLine("download", "bytes=443000000 sized=false tailCut=false encoding=gzip"))
        assertEquals("Playlist download done (443 MB)", PlaylistDiagLogic.diagLine("download", "bytes=443000000 sized=true tailCut=false encoding=none"))
        assertEquals("Playlist download interrupted (ProtocolException after 640 MB)", PlaylistDiagLogic.diagLine("download retry", "ProtocolException after 640 MB"))
    }
}
