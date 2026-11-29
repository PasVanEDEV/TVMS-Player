package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-031: "Start" can be hidden in Settings > Menu; the first visible area then acts as "Start". */
class MenuHomeLogicTest {
    private val order = MenuLogic.DEFAULT_ORDER   // 0, 3, 1, 2, 10, 6, 7, 8, 9, 4, 11, 5

    @Test fun startIsHomeWhileShown() {
        assertEquals(MenuLogic.HOME, MenuLogic.homeTab(order, emptyList()))
        assertEquals(MenuLogic.HOME, MenuLogic.homeTab(order, listOf(3, 1)))
    }

    @Test fun hiddenStartGivesFirstVisibleArea() {
        assertEquals(3, MenuLogic.homeTab(order, listOf(0)))          // Live TV comes right after Start
        assertEquals(1, MenuLogic.homeTab(order, listOf(0, 3)))       // then Movies
        assertEquals(1, MenuLogic.homeTab(MenuLogic.move(order, 1, -2), listOf(0)))   // the user's own order counts
    }

    @Test fun guideDownloadsAndSettingsNeverActAsStart() {
        val o = listOf(0, 6, 11, 5, 3)
        assertEquals(3, MenuLogic.homeTab(o, listOf(0)))
    }

    @Test fun startStaysWhenNothingElseQualifies() {
        val hidden = listOf(0, 1, 2, 3, 4, 7, 8, 9, 10)
        assertEquals(MenuLogic.HOME, MenuLogic.homeTab(order, hidden))
        assertTrue(MenuLogic.HOME in MenuLogic.visible(order, hidden))
    }

    @Test fun hiddenStartLeavesTheMenu() {
        val v = MenuLogic.visible(order, listOf(0, 4, 6))
        assertFalse(MenuLogic.HOME in v)
        assertEquals(listOf(3, 1, 2, 10, 7, 8, 9, 11, 5), v)
    }

    @Test fun startPageFallsBackToTheAreaActingAsStart() {
        // Chosen start page "Start" while Start is hidden: the first visible area
        assertEquals(3, SettingsLogic.resolveStartTab(0, order, listOf(0)))
        // Chosen start page hidden as well: also the first visible area
        assertEquals(1, SettingsLogic.resolveStartTab(3, order, listOf(0, 3)))
        // A visible chosen page still wins
        assertEquals(2, SettingsLogic.resolveStartTab(2, order, listOf(0)))
    }

    @Test fun menuHintIsInEveryLanguage() {
        val key = "Verschiebe Einträge mit den Pfeil-Knöpfen oder blende sie aus. Einstellungen bleibt immer sichtbar. Ist Start ausgeblendet, übernimmt der erste sichtbare Eintrag seine Rolle (Startseite, Home-Taste, Zurück)."
        val main = DictLiveMenu.trim().lines().first { it.startsWith("$key¦") }
        assertEquals(9, main.split('¦').size)
        for (b in listOf(DictLiveMenuNl, DictLiveMenuAr, DictLiveMenuPl, DictLiveMenuZh, DictLiveMenuPt))
            assertTrue(b.trim().lines().any { it.startsWith("$key¦") && it.substringAfter('¦').isNotBlank() })
    }
}
