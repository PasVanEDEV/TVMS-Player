package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-032: "TV guide" as start page. */
class StartGuideLogicTest {
    private val order = MenuLogic.DEFAULT_ORDER

    @Test fun guideComesAfterTheFiveAreas() {
        assertEquals(5, SettingsLogic.START_GUIDE)
    }

    @Test fun guideOpensOverLiveTv() {
        assertEquals(3, SettingsLogic.resolveStartTab(SettingsLogic.START_GUIDE, order, emptyList()))
        // The TV guide entry of the menu is hidden by default: the start page works anyway
        assertEquals(3, SettingsLogic.resolveStartTab(SettingsLogic.START_GUIDE, order, listOf(MenuLogic.EPG)))
    }

    @Test fun liveTvHiddenFallsBackToStart() {
        assertEquals(0, SettingsLogic.resolveStartTab(SettingsLogic.START_GUIDE, order, listOf(3)))
        assertEquals(1, SettingsLogic.resolveStartTab(SettingsLogic.START_GUIDE, order, listOf(0, 3)))
    }

    @Test fun guideOpensOnceUnlessSomethingPlays() {
        assertTrue(SettingsLogic.opensGuideAtStart(SettingsLogic.START_GUIDE, false))
        assertFalse(SettingsLogic.opensGuideAtStart(SettingsLogic.START_GUIDE, true))
        for (p in 0..4) assertFalse(SettingsLogic.opensGuideAtStart(p, false))
    }
}
