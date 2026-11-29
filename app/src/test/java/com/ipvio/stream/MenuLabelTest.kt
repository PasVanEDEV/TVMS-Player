package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The TV guide entry of the main menu uses the same translated name as the Live TV menu ("TV guide", Dutch "TV-gids"). */
class MenuLabelTest {
    @Test fun guideEntryIsCalledTvGuide() {
        assertEquals("TV-Guide", MENU_LABELS[MenuLogic.EPG])
        assertEquals(MenuLogic.COUNT, MENU_LABELS.size)
    }

    @Test fun tvGuideIsTranslatedInEnglishAndDutch() {
        assertTrue(DictB.trim().lines().any { it.startsWith("TV-Guide¦TV guide¦") })
        assertTrue(DictNl1.trim().lines().any { it == "TV-Guide¦TV-gids" })
    }
}
