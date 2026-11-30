package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test

/** Diagnostics report text and the "screen kept on" history (Settings > Diagnostics). */
class DiagReportTest {
    companion object {
        @BeforeClass @JvmStatic fun loadDictionaries() {
            // Same main blocks as Lang.register(); the English column is part of them
            I18nCore.load(DictW, DictA, DictB, DictC, DictD, DictE, DictF, DictG, DictH, DictI, DictJ, DictK, DictL, DictM, DictN, DictO, DictP, DictEn1, DictEn2, DictEn3, DictEn4, DictPm, DictT051, DictT055, DictSport, DictT031, DictPhone, DictT070, DictT071, DictT078, DictT079, DictTrailer, DictT080, DictT081)
        }
        private const val EN = 1
    }

    private val en: (String) -> String = { I18nCore.translate(it, EN) }

    @Test fun awakeEntryHasNoDoubleOn() {
        assertEquals("on (playlist)", DiagLogic.awakeEntry("on (playlist)", "on", "off"))
        assertEquals("off", DiagLogic.awakeEntry("off", "on", "off"))
        assertEquals("an (player)", DiagLogic.awakeEntry("on (player)", "an", "aus"))
        assertEquals("aus", DiagLogic.awakeEntry("off", "an", "aus"))
    }

    /** The lines as diagReportLines builds them (values from a real report of 30 Nov 2026). */
    private val sample = listOf(
        "Version" to "1.5.19",
        "Installiert" to "11/30/26 10:46 AM",
        "Sprache" to "en · Index 1",
        "Bildschirm" to en("960 × 540 dp · Dichte") + " 2.00",
        "Playlist" to "keine",
        "Inhalte" to "2489 Sender · 84265 Filme · 15975 Serien",
        "Ladezustand" to "lädt …",
        "Metadaten" to "kein TMDB-Schlüssel",
        "Speicher" to "3921 MB · viel",
        "Letzter Fehler" to "keiner seit dem Start",
        "Fehler seit Start" to "7",
        "Log" to "10:47:13 AM  Playlist download waits until playback stops (app start, plan due)",
        "Bildschirm wach" to "on (playlist)\n11:18:57 AM  on (playlist)\n10:58:26 AM  off",
        "Weiterschauen" to "noch nichts gemerkt",
        "Letzter Absturz" to "keiner"
    )

    @Test fun englishReportHasNoGermanWords() {
        val text = DiagLogic.reportText(sample, en)
        val german = listOf(
            "Installiert", "Sprache", "Bildschirm", "Dichte", "keine", "Inhalte", "Sender", "Filme", "Serien",
            "Ladezustand", "lädt", "Metadaten", "Schlüssel", "Speicher", "viel", "Letzter", "Fehler", "seit",
            "wach", "Weiterschauen", "gemerkt", "Absturz", "keiner"
        )
        val found = german.filter { Regex("\\b" + it + "\\b").containsMatchIn(text) }
        assertTrue("German words in the English report: $found\n$text", found.isEmpty())
        assertTrue(text, text.contains("Installed: 11/30/26 10:46 AM"))
        assertTrue(text, text.contains("2489 channels"))
        assertTrue(text, text.contains("960 × 540 dp · density 2.00"))
    }

    @Test fun germanReportStaysUnchanged() {
        val text = DiagLogic.reportText(sample.take(3), { I18nCore.translate(it, 0) })
        assertEquals("Version: 1.5.19\nInstalliert: 11/30/26 10:46 AM\nSprache: en · Index 1", text)
    }
}
