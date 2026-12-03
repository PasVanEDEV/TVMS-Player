package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test

/** B-036: every TV setting in the portal, with English texts (the portal never shows a German key to an English user). */
class PortalSettingsAllTest {
    companion object {
        private val BLOCKS by lazy { listOf(DictW, DictA, DictB, DictC, DictD, DictE, DictF, DictG, DictH, DictI, DictJ, DictK, DictL, DictM, DictN, DictO, DictP,
            DictEn1, DictEn2, DictEn3, DictEn4, DictPm, DictT051, DictT055, DictSport, DictT031, DictPhone, DictT070, DictT071, DictT078,
            DictT079, DictTrailer, DictT080, DictT081, DictTvms, DictPortal, DictAccount, DictGuideLink, DictLiveMenu, DictAudio, DictPortalAdmin, DictPortalAdd, DictMemoryFit) }
        /** Every translation key of the main dictionaries. */
        private val KEYS by lazy { BLOCKS.flatMap { b -> b.lines().filter { '¦' in it }.map { it.substringBefore('¦').trim() } }.toSet() }

        @BeforeClass @JvmStatic fun dictionaries() {
            for (b in BLOCKS) I18nCore.load(b)
        }

        /** Proper names and codes that are written the same in every language. */
        private val NAMES = setOf("Live TV", "Outfit", "Inter", "System", "Serif", "Monospace", "TVMS", "TVMS Navy", "UTC", "A–Z", "Z–A", "Live", "Teams",
            "Player", "Position", "Minute", "Normal", "Cover", "Gold", "Orange", "Pink", "Rosé", "Playlist", "Playlists", "Sports Hub", "Boomer Mode", "Dubai", "Sydney", "Brasília")

        /** Numbers, units and percentages are the same in every language. */
        private fun languageFree(s: String) = Regex("""^[+\d][\d\s.,:%+a-zA-Z]*$""").matches(s) && s.any { it.isDigit() }
    }

    private fun english(key: String) = I18nCore.translate(key, 1)
    private fun known(s: String) = s in KEYS || s in NAMES || languageFree(s) || s.contains(" · ") || s.startsWith("Zoom ")

    @Test fun everySectionLabelOptionAndHintHasEnglish() {
        val missing = ArrayList<String>()
        for (s in PortalSettings.SECTIONS) {
            if (!known(s.title)) missing += "section " + s.title
            for (e in s.entries) {
                if (!known(e.label)) missing += e.id + ": " + e.label
                e.desc?.let { if (!known(it)) missing += e.id + " (hint): " + it.take(50) }
                if (!e.raw) e.options?.forEach { o -> if (!known(o)) missing += e.id + " (option): " + o }
            }
        }
        assertTrue(missing.joinToString("\n"), missing.isEmpty())
    }

    @Test fun listLabelsHaveEnglish() {
        for (k in listOf("Menü", "Startseite anpassen", "Hoch", "Runter")) assertTrue(k, known(k))
        for (l in MENU_LABELS) assertTrue(l, known(l) || l == "Sport" || l == "Downloads" || l == "Home")
        for (b in HomeLayout.blocks) assertTrue(b.title, known(b.title))
        assertEquals("As before (per tab)", english("Wie bisher (je Tab)"))
    }

    @Test fun theNewTvPagesAreInThePortal() {
        val ids = PortalSettings.SECTIONS.flatMap { s -> s.entries.map { it.id } }.toSet()
        for (id in listOf("autoStart", "sysKeyboard", "clockPos", "quality", "fallback", "tunnel", "deadHide", "dualSplit", "level", "remind",
            "timeFmt", "tz", "cardSize", "sidePos", "gridCols", "sort", "hero", "cardW", "catView", "accent", "bg", "motion", "scale", "font",
            "fitX", "showClock", "autoGenres", "privParental", "mergeSeasons", "refresh", "askProfile", "sportLive", "sportStart", "bTile",
            "bLogos", "autoUpdate", "subSize", "subColor", "subBg", "subEdge"))
            assertTrue(id, id in ids)
        val all = PortalSettings.SECTIONS.flatMap { it.entries }
        assertEquals(all.size, ids.size)
    }

    @Test fun listStepsAreOnePlace() {
        assertTrue(PortalLogic.validStep(-1))
        assertTrue(PortalLogic.validStep(1))
        assertFalse(PortalLogic.validStep(0))
        assertFalse(PortalLogic.validStep(3))
    }

    /** B-039: every text of the portal page has a dictionary row, so other languages never fall back to English only. */
    @Test fun everyPortalPageTextHasADictionaryRow() {
        val missing = PortalPage.TEXTS.map { it.second.first }.filter { it !in KEYS && it !in NAMES }
        assertTrue(missing.joinToString("\n"), missing.isEmpty())
    }
}
