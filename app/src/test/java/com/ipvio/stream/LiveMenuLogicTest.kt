package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** TVMS (B-029): hiding fixed entries of the Live TV menu. */
class LiveMenuLogicTest {
    private val menu = listOf("PL", "HOME", "GUIDE", "SEARCH", "MULTI", FAV_CAT, "REC", "L:1", "NEW", "ALL", "Sports", "HIDDEN")

    @Test fun nothingHiddenKeepsTheMenu() {
        assertEquals(menu, LiveMenuLogic.visible(menu, emptySet()))
    }

    @Test fun hiddenEntriesLeaveTheMenuInOrder() {
        val v = LiveMenuLogic.visible(menu, setOf("GUIDE", "MULTI", "NEW"))
        assertEquals(listOf("PL", "HOME", "SEARCH", FAV_CAT, "REC", "L:1", "ALL", "Sports", "HIDDEN"), v)
    }

    @Test fun allEightHiddenKeepsPlaylistListsAndCategories() {
        val v = LiveMenuLogic.visible(menu, LiveMenuLogic.KEYS.toSet())
        assertEquals(listOf("PL", "L:1", "Sports", "HIDDEN"), v)
    }

    @Test fun homeCanBeHidden() {
        assertEquals(listOf("PL", "GUIDE", "SEARCH", "MULTI", FAV_CAT, "REC", "L:1", "NEW", "ALL", "Sports", "HIDDEN"), LiveMenuLogic.visible(menu, setOf("HOME")))
    }

    @Test fun backFromAStreamOpensTheRememberedCategoryOtherwiseAllChannels() {
        assertEquals("Sports", LiveMenuLogic.startSel(true, "Sports", emptySet()))
        // No remembered category (channel started from the start screen or at app start): "All channels", not "Home"
        assertEquals("ALL", LiveMenuLogic.startSel(true, null, emptySet()))
        // Remembered entry is hidden
        assertEquals("ALL", LiveMenuLogic.startSel(true, FAV_CAT, setOf(FAV_CAT)))
        assertEquals("HOME", LiveMenuLogic.startSel(true, null, setOf("ALL")))
    }

    @Test fun normalVisitOpensHomeUnlessHidden() {
        assertEquals("HOME", LiveMenuLogic.startSel(false, "Sports", emptySet()))
        assertEquals("ALL", LiveMenuLogic.startSel(false, null, setOf("HOME")))
        assertEquals(null, LiveMenuLogic.startSel(false, null, setOf("HOME", "ALL")))
        assertEquals(null, LiveMenuLogic.startSel(true, null, setOf("HOME", "ALL")))
    }

    @Test fun firstViewSkipsActionsAndPickers() {
        val shown = LiveMenuLogic.visible(menu, setOf("HOME", "ALL", FAV_CAT, "REC"))
        assertEquals("L:1", LiveMenuLogic.firstView(shown))
        assertEquals("Sports", LiveMenuLogic.firstView(listOf("PL", "GUIDE", "SEARCH", "MULTI", "NEW", "Sports", "HIDDEN")))
        assertEquals(null, LiveMenuLogic.firstView(listOf("PL", "GUIDE", "HIDDEN")))
    }

    @Test fun onlyKnownKeysAreStoredOrHidden() {
        assertEquals(setOf("ALL", "HOME"), LiveMenuLogic.clean(listOf("ALL", "HOME", "Sports", "x")))
        assertEquals(emptySet<String>(), LiveMenuLogic.clean(null))
        // Playlist choice, own lists and categories cannot be hidden this way
        assertEquals(menu, LiveMenuLogic.visible(menu, setOf("PL", "Sports", "L:1", "HIDDEN")))
        assertEquals(emptySet<String>(), LiveMenuLogic.toggle(emptySet(), "Sports"))
    }

    @Test fun toggleAndCount() {
        val h = LiveMenuLogic.toggle(emptySet(), "REC")
        assertEquals(setOf("REC"), h)
        assertEquals(7, LiveMenuLogic.shownCount(h))
        assertEquals(emptySet<String>(), LiveMenuLogic.toggle(h, "REC"))
        assertEquals(8, LiveMenuLogic.shownCount(emptySet()))
    }

    @Test fun labelsMatchKeys() {
        assertEquals(LiveMenuLogic.KEYS.size, LiveMenuLogic.LABELS.size)
        assertEquals(LiveMenuLogic.KEYS.size, LiveMenuLogic.KEYS.toSet().size)
    }

    @Test fun portalHasOneSwitchPerEntry() {
        for (k in LiveMenuLogic.KEYS) {
            val e = PortalSettings.entry("menu_" + k.removePrefix("#").lowercase())
            assertNotNull(k, e)
            assertTrue(e!!.options == null)
        }
    }

    @Test fun newTextsAreInEveryLanguage() {
        val keys = DictLiveMenu.trim().lines().map { it.substringBefore('¦') }
        for (line in DictLiveMenu.trim().lines()) {
            val cols = line.split('¦')
            assertEquals(line, 9, cols.size)
            assertTrue(line, cols.all { it.isNotBlank() })
        }
        for (b in listOf(DictLiveMenuNl, DictLiveMenuAr, DictLiveMenuPl, DictLiveMenuZh, DictLiveMenuPt)) {
            val rows = b.trim().lines()
            assertEquals(keys, rows.map { it.substringBefore('¦') })
            for (r in rows) assertTrue(r, r.substringAfter('¦', "").isNotBlank())
        }
        I18nCore.load(DictLiveMenu)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictLiveMenuNl)
        assertEquals("Live TV menu entries", I18nCore.translate("Einträge im Live-TV-Menü", 1))
        assertEquals("{0} van {1} zichtbaar", I18nCore.translate("{0} von {1} sichtbar", I18nCore.CODES.indexOf("nl")))
    }

    @Test fun placeholdersMatchInEveryLanguage() {
        val ph = Regex("""\{#?(\d)\}""")
        for (b in listOf(DictLiveMenu, DictLiveMenuNl, DictLiveMenuAr, DictLiveMenuPl, DictLiveMenuZh, DictLiveMenuPt)) for (line in b.trim().lines()) {
            val c = line.split('¦')
            val want = ph.findAll(c[0]).map { it.groupValues[1] }.toSet()
            for (x in c.drop(1)) assertEquals(line, want, ph.findAll(x).map { it.groupValues[1] }.toSet())
        }
    }

    @Test fun startRowHasNoChannelCount() {
        assertFalse(LiveMenuLogic.hasCount("HOME"))
        assertTrue(LiveMenuLogic.hasCount("ALL"))
        assertTrue(LiveMenuLogic.hasCount("NL| FILMS"))
    }
}
