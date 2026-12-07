package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-034: with "TV guide" as start page (the default) the guide is the home screen; Back never leads to Live TV. */
class GuideHomeLogicTest {
    private val g = SettingsLogic.START_GUIDE
    private val order = MenuLogic.DEFAULT_ORDER

    @Test fun tvGuideIsTheDefaultStartPage() {
        assertEquals(g, GuideHomeLogic.DEFAULT_START)
    }

    @Test fun onlyTheGuideStartPageMakesItHome() {
        assertTrue(GuideHomeLogic.active(g))
        for (p in 0..4) assertFalse(GuideHomeLogic.active(p))
    }

    @Test fun baseIsLiveTvBelowTheGuide() {
        assertEquals(3, GuideHomeLogic.base(g, order, emptyList()))
        // Other start pages keep "Start" (B-031)
        assertEquals(0, GuideHomeLogic.base(1, order, emptyList()))
        assertEquals(3, GuideHomeLogic.base(1, order, listOf(0)))
    }

    @Test fun backOnALiveChannelOpensTheGuide() {
        assertTrue(GuideHomeLogic.playerBackOpensGuide(g, live = true, archive = false))
        assertFalse(GuideHomeLogic.playerBackOpensGuide(g, live = false, archive = false))   // movies and episodes
        assertFalse(GuideHomeLogic.playerBackOpensGuide(g, live = false, archive = true))    // archive keeps its Back
        assertFalse(GuideHomeLogic.playerBackOpensGuide(0, live = true, archive = false))    // other start page
    }

    @Test fun closingTheGuideLeadsToTheMenu() {
        assertTrue(GuideHomeLogic.guideCloseToMenu(g, live = true))
        assertFalse(GuideHomeLogic.guideCloseToMenu(3, live = true))   // other start page: full picture as before
    }

    @Test fun menuBackOpensTheGuideOnlyFromOtherAreas() {
        assertTrue(GuideHomeLogic.menuBackOpensGuide(g))
        assertFalse(GuideHomeLogic.menuBackOpensGuide(0))
    }

    // B-037: Live TV switched off in the menu
    @Test fun liveTvOffOpensTheGuideInstead() {
        assertFalse(GuideHomeLogic.opensGuideInstead(3, emptyList()))
        assertTrue(GuideHomeLogic.opensGuideInstead(3, listOf(3)))
        assertFalse(GuideHomeLogic.opensGuideInstead(1, listOf(3)))
        assertTrue(GuideHomeLogic.liveOff(listOf(6, 3)))
    }

    @Test fun focusGoesToTheStartPageEntry() {
        assertEquals(MenuLogic.EPG, GuideHomeLogic.startEntry(g, order, emptyList()))
        assertEquals(null, GuideHomeLogic.startEntry(g, order, listOf(MenuLogic.EPG)))   // TV guide not in the menu: the active area
        assertEquals(1, GuideHomeLogic.startEntry(1, order, emptyList()))
    }

    @Test fun areaAfterAChannelNeverIsLiveTvWhenItIsOff() {
        // Guide as start page: the guide's base (Live TV when on, else "Start")
        assertEquals(3, GuideHomeLogic.tabAfterLive(g, 1, order, emptyList()))
        assertEquals(0, GuideHomeLogic.tabAfterLive(g, 1, order, listOf(3)))
        // Other start page: Live TV as before when on; when off the current area stays
        assertEquals(3, GuideHomeLogic.tabAfterLive(0, 1, order, emptyList()))
        assertEquals(1, GuideHomeLogic.tabAfterLive(0, 1, order, listOf(3)))
        assertEquals(0, GuideHomeLogic.tabAfterLive(0, 3, order, listOf(3)))
    }

    // B-058: Back never closes the guide on a live channel when it is the home screen
    @Test fun backKeepsGuideOnlyAsHomeScreenOnLive() {
        assertTrue(GuideHomeLogic.backKeepsGuide(SettingsLogic.START_GUIDE, live = true))
        assertFalse(GuideHomeLogic.backKeepsGuide(SettingsLogic.START_GUIDE, live = false))
        assertFalse(GuideHomeLogic.backKeepsGuide(0, live = true))
    }

    // B-058: the app exits on "Start", not on Live TV below the guide
    @Test fun exitTabIsStartNotTheGuideBase() {
        val order = listOf(0, 6, 3, 1, 2, 10, 7, 8, 9, 5)
        assertEquals(0, GuideHomeLogic.exitTab(order, emptyList()))
        assertEquals(3, GuideHomeLogic.base(SettingsLogic.START_GUIDE, order, emptyList()))
        // Start hidden: the first visible area is the exit area
        assertEquals(GuideHomeLogic.base(0, order, listOf(0)), GuideHomeLogic.exitTab(order, listOf(0)))
        // Without the guide as home screen the exit area is the base, as before
        assertEquals(GuideHomeLogic.base(0, order, emptyList()), GuideHomeLogic.exitTab(order, emptyList()))
    }
}
