package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-034: with "TV guide" as start page the guide is the home screen. */
class GuideHomeLogicTest {
    private val g = SettingsLogic.START_GUIDE
    private val order = MenuLogic.DEFAULT_ORDER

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

    @Test fun closingTheGuideWithBackLeavesThePlayerSoBackNeverLoops() {
        assertTrue(GuideHomeLogic.guideCloseLeavesPlayer(g, live = true))
        assertFalse(GuideHomeLogic.guideCloseLeavesPlayer(3, live = true))
    }
}
