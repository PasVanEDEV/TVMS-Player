package com.ipvio.stream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The background detection badge shows genre detection only; countries are filled in silently. */
class MetaBadgeLogicTest {
    @Test fun genreDetectionShowsTheBadge() {
        assertTrue(MetaBadgeLogic.visible(true, 100, "Metadaten"))
    }

    @Test fun countriesRunSilently() {
        assertFalse(MetaBadgeLogic.visible(true, 17_985, MetaBadgeLogic.PHASE_COUNTRIES))
    }

    @Test fun nothingRunningOrNothingToDoHidesTheBadge() {
        assertFalse(MetaBadgeLogic.visible(false, 100, "Metadaten"))
        assertFalse(MetaBadgeLogic.visible(true, 0, "Metadaten"))
    }

    @Test fun phaseNameMatchesTheClassifier() {
        // Classifier sets phase = "Länder" for the country pass; the badge text uses the same key
        assertTrue(MetaBadgeLogic.PHASE_COUNTRIES == "Länder")
    }
}
