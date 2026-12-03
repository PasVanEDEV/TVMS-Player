package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-049: after a reset (or on a new install) the TV guide, the default start page, is in the menu. */
class MenuDefaultTest {
    private val order = MenuLogic.parseOrder(null)
    private val hidden = MenuLogic.parseHidden(MenuLogic.DEFAULT_HIDDEN)

    @Test fun guideIsShownByDefault() {
        assertFalse(MenuLogic.EPG in hidden)
        assertTrue(MenuLogic.EPG in MenuLogic.visible(order, hidden))
        assertTrue(MenuLogic.SEARCH in hidden)
    }

    @Test fun defaultStartPageHasItsMenuEntry() {
        assertEquals(MenuLogic.EPG, GuideHomeLogic.startEntry(GuideHomeLogic.DEFAULT_START, order, hidden))
    }

    @Test fun oldStoredMenuStillHidesTheGuideOnce() {
        assertTrue(MenuLogic.hideGuideOnUpgrade(1, hasStoredHidden = true))
    }

    @Test fun newOrResetMenuKeepsTheGuide() {
        assertFalse(MenuLogic.hideGuideOnUpgrade(1, hasStoredHidden = false))
        assertFalse(MenuLogic.hideGuideOnUpgrade(2, hasStoredHidden = true))
    }
}
