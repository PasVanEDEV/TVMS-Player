package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LangTagLogicTest {
    @Test fun erkenntKuerzelAmAnfang() {
        assertEquals("de", LangTagLogic.detect("DE | Action"))
        assertEquals("de", LangTagLogic.detect("|DE| NETFLIX"))
        assertEquals("tr", LangTagLogic.detect("TR: Yerli Filmler"))
        assertEquals("de", LangTagLogic.detect("VOD - DE - Comedy"))
        assertEquals("en", LangTagLogic.detect("[EN] Movies 2024"))
        assertEquals("ar", LangTagLogic.detect("AR \u258E MBC"))
    }

    @Test fun erkenntKuerzelAmEndeUndWoerter() {
        assertEquals("de", LangTagLogic.detect("Netflix Serien [GER]"))
        assertEquals("tr", LangTagLogic.detect("TÜRK FİLMLERİ"))
        assertEquals("tr", LangTagLogic.detect("Türkiye Ulusal"))
        assertEquals("de", LangTagLogic.detect("Filme Deutsch HD"))
        assertEquals("es", LangTagLogic.detect("Peliculas Latino"))
    }

    @Test fun keineFehlalarme() {
        assertNull(LangTagLogic.detect("beIN Sports 1"))
        assertNull(LangTagLogic.detect("Al Jazeera"))
        assertNull(LangTagLogic.detect("Action 4K"))
        assertNull(LangTagLogic.detect("NO SIGNAL"))
        assertNull(LangTagLogic.detect(""))
    }

    @Test fun kategorieVorSendername() {
        assertEquals("de", LangTagLogic.of("DE | Sport", "TR: beIN", live = true))
        assertEquals("tr", LangTagLogic.of("Sport", "TR: beIN 1", live = true))
        // Movies/series: only explicit tags in the original name count
        assertEquals("de", LangTagLogic.of("Netflix", "DE: Titel", live = false))
        assertEquals("tr", LangTagLogic.of("Netflix", "Film Adı [TR]", live = false))
        assertEquals("en", LangTagLogic.of("Netflix", "EN - The Movie", live = false))
        assertEquals(LangTagLogic.UNKNOWN, LangTagLogic.of("Netflix", "IT - Welcome to Derry", live = false))
        assertEquals(LangTagLogic.UNKNOWN, LangTagLogic.of("Netflix", "Us (2019)", live = false))
        assertEquals(LangTagLogic.UNKNOWN, LangTagLogic.of("Netflix", "Mr. Robot", live = false))
    }

    @Test fun speichernUndLesen() {
        val s = setOf("tr", "ar", "?")
        assertEquals(s, LangTagLogic.decode(LangTagLogic.encode(s)))
        assertEquals(emptySet<String>(), LangTagLogic.decode(""))
    }

    @Test fun kennungMitBindestrichWirdAusDemTitelEntfernt() {
        assertEquals("Glass Onion (2022)", LangTagLogic.stripDashTag("EN - Glass Onion (2022)"))
        assertEquals("Film", LangTagLogic.stripDashTag("GER – Film"))
        assertEquals("IT - Welcome to Derry", LangTagLogic.stripDashTag("IT - Welcome to Derry"))
        assertEquals("Spider-Man", LangTagLogic.stripDashTag("Spider-Man"))
    }

    // Provider categories that were hidden as the wrong language (investigation 2026-12-02)
    @Test fun hyphenatedWordIsNotALanguageTag() {
        assertNull(LangTagLogic.detect("24/7 SCI-FI"))
        assertNull(LangTagLogic.detect("SE - Lykke-Per"))
        assertEquals("fi", LangTagLogic.detect("FINLAND HD & HEVC"))
        assertEquals("fi", LangTagLogic.detect("Sport FI"))
    }

    @Test fun irIsIrelandOrIranDecidedByTheName() {
        assertEquals("en", LangTagLogic.detect("IR| IRELAND"))
        assertEquals("fa", LangTagLogic.detect("IR| IRAN"))
        assertEquals("fa", LangTagLogic.detect("IR| IRAN MOVIES 24/7"))
        assertEquals("fa", LangTagLogic.detect("|IR| PERSIAN MOVIES"))
        assertEquals("fa", LangTagLogic.detect("IR| PERSIANA KOREA"))
        assertEquals("fa", LangTagLogic.detect("|IR| ENGLISH & INT SERIES فارسی"))
        assertEquals("fa", LangTagLogic.detect("|IR| TURKISH زیرنویس"))
    }

    @Test fun irWithoutDecidingWordStaysOpenSoTheCategoryIsShown() {
        assertNull(LangTagLogic.detect("IR| SETANTA PPV"))
        assertNull(LangTagLogic.detect("IR| LOI PPV"))
        assertEquals(LangTagLogic.UNKNOWN, LangTagLogic.of("IR| NIFL PPV", "NIFL 1 | Glentoran vs Carrick", live = true))
    }

    @Test fun irAloneStillCountsAsTagForStripping() {
        assertEquals("fa", LangTagLogic.detect("IR|"))
        assertEquals(EpgMatchLogic.normName("RTE ONE HD"), EpgMatchLogic.normName("IR| RTE ONE HD"))
    }

    @Test fun cacheFromOlderDetectionRulesNoLongerMatches() {
        val stored = setOf("ar", "de", LangTagLogic.MERGE_SEASONS)   // hidden set written by a build before B-044
        val now = LangTagLogic.withRules(setOf("ar", "de", LangTagLogic.MERGE_SEASONS))
        assert(stored != now)
        assertEquals(now, LangTagLogic.decode(LangTagLogic.encode(now)))
        assert(LangTagLogic.RULES in LangTagLogic.PSEUDO)
        assertEquals(setOf("ar", "de"), now - LangTagLogic.PSEUDO)
        assert(!LangTagLogic.hides(now, LangTagLogic.UNKNOWN, Kind.LIVE))
    }
}
