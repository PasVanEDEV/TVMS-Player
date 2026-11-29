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
}
