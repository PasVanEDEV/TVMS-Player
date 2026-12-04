package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-054: when the list is parsed during the download, and when that result is used. */
class ParseAheadLogicTest {
    private fun start(
        enabled: Boolean = true, uploaded: Boolean = false, stalker: Boolean = false, forceAsk: Boolean = false,
        askRequested: Boolean = false, nothingHidden: Boolean = false, allChosen: Boolean = false, defaultApplied: Boolean = true,
    ) = ParseAheadLogic.start(enabled, uploaded, stalker, forceAsk, askRequested, nothingHidden, allChosen, defaultApplied)

    @Test fun startsForAnOrdinaryReloadWithChosenLanguages() = assertTrue(start())

    @Test fun startsWhenAllLanguagesWereChosenDeliberately() = assertTrue(start(nothingHidden = true, allChosen = true))

    @Test fun doesNotStartWhenTheLanguagesAreNotKnownYet() {
        assertFalse(start(nothingHidden = true))                                          // nothing chosen: may ask
        assertFalse(start(nothingHidden = true, allChosen = true, defaultApplied = false)) // first load: default languages
        assertFalse(start(forceAsk = true))
        assertFalse(start(askRequested = true))
    }

    @Test fun doesNotStartForFilesStalkerOrWhenSwitchedOff() {
        assertFalse(start(uploaded = true))
        assertFalse(start(stalker = true))
        assertFalse(start(enabled = false))
    }

    private fun reject(
        state: Int = GrowingFile.DONE, sessions: Int = 1, parsed: Boolean = true, failure: String? = null,
        read: Long = 100, file: Long = 100, same: Boolean = true, ask: Boolean = false,
    ) = ParseAheadLogic.reject(state, sessions, parsed, failure, read, file, same, ask)

    @Test fun aCleanDownloadIsUsed() = assertNull(reject())

    @Test fun everythingElseIsDiscardedWithAReason() {
        assertEquals("no download", reject(sessions = 0, state = GrowingFile.FAILED))
        assertEquals("second download", reject(sessions = 2))
        assertEquals("download failed", reject(state = GrowingFile.FAILED))
        assertEquals("memory", reject(failure = "memory", parsed = false))
        assertEquals("error", reject(parsed = false))
        assertEquals("size", reject(read = 99))
        assertEquals("languages", reject(same = false))
        assertEquals("languages", reject(ask = true))
    }

    @Test fun diagnosticsMessage() {
        assertEquals("used", ParseAheadLogic.message(null))
        assertEquals("discarded: second download", ParseAheadLogic.message("second download"))
        assertEquals("Playlist parsed during download (used)", PlaylistDiagLogic.diagLine("parse ahead", "used"))
    }
}
