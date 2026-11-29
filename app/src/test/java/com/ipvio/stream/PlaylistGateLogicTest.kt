package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-038: automatic playlist downloads wait for playback on a one-connection subscription; the reason is logged. */
class PlaylistGateLogicTest {
    private val G = PlaylistGateLogic

    @Test fun onlyTheUserStartedDownloadIsNotAutomatic() {
        assertFalse(G.automatic(G.USER))
        assertTrue(G.automatic(G.STARTUP))
        assertTrue(G.automatic(G.BACKGROUND))
        assertTrue(G.automatic(G.OTHER_PLAN))
    }

    @Test fun automaticDownloadWaitsWhilePlayingOnOneConnection() {
        assertTrue(G.pause(G.STARTUP, playing = true, maxConnections = 1, listOnScreen = true))
        assertTrue(G.pause(G.BACKGROUND, playing = true, maxConnections = 1, listOnScreen = true))
    }

    @Test fun everythingElseRunsAsBefore() {
        assertFalse(G.pause(G.USER, playing = true, maxConnections = 1, listOnScreen = true))       // started by the user
        assertFalse(G.pause(G.STARTUP, playing = false, maxConnections = 1, listOnScreen = true))   // nothing plays
        assertFalse(G.pause(G.STARTUP, playing = true, maxConnections = 2, listOnScreen = true))    // room for a second connection
        assertFalse(G.pause(G.STARTUP, playing = true, maxConnections = 0, listOnScreen = true))    // limit unknown
        assertFalse(G.pause(G.STARTUP, playing = true, maxConnections = 1, listOnScreen = false))   // first load: nothing on screen
    }

    @Test fun diagnosticsShowTheReason() {
        assertEquals("Playlist download started (app start, plan due, while playing)",
            PlaylistDiagLogic.diagLine("download start", G.STARTUP + ", while playing"))
        assertEquals("Playlist download waits until playback stops (background job, plan due)",
            PlaylistDiagLogic.diagLine("download waits", G.BACKGROUND))
        assertEquals("Playlist download paused for playback, continues afterwards (app start, plan due)",
            PlaylistDiagLogic.diagLine("download paused", G.STARTUP))
    }
}
