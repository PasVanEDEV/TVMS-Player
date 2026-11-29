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

    @Test fun closingTheGuideWithBackExitsInsteadOfLeavingToLiveTv() {
        assertTrue(GuideHomeLogic.guideCloseExits(g, live = true))
        assertFalse(GuideHomeLogic.guideCloseExits(3, live = true))
    }

    @Test fun leftOutOfTheGuideLeadsToTheMenu() {
        assertTrue(GuideHomeLogic.leftOpensMenu(g, live = true))
        assertFalse(GuideHomeLogic.leftOpensMenu(0, live = true))   // other start page: Left shows the full picture as before
    }

    @Test fun menuBackOpensTheGuideEverywhere() {
        assertTrue(GuideHomeLogic.menuBackOpensGuide(g))
        assertFalse(GuideHomeLogic.menuBackOpensGuide(0))
    }

    @Test fun confirmExitNeedsASecondPressWithinTheWindow() {
        assertFalse(GuideHomeLogic.exitNow(confirm = true, nowMs = 10_000, lastBackMs = 0))
        assertTrue(GuideHomeLogic.exitNow(confirm = true, nowMs = 10_000, lastBackMs = 8_000))
        assertFalse(GuideHomeLogic.exitNow(confirm = true, nowMs = 10_000, lastBackMs = 7_000))
        assertTrue(GuideHomeLogic.exitNow(confirm = false, nowMs = 10_000, lastBackMs = 0))
    }
}
