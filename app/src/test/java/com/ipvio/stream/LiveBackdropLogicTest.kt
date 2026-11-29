package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-035: lighter Live TV background, shorter fades, faster held keys on strong devices. */
class LiveBackdropLogicTest {
    @Test fun fadesAreShorterThanBefore() {
        assertTrue(LiveBackdropLogic.FADE_MS < 700)
        assertTrue(LiveBackdropLogic.PANEL_FADE_MS < 400)
    }

    @Test fun noFadeWhileAKeyIsHeldOrAFadeRuns() {
        assertFalse(LiveBackdropLogic.instant(motion = 2, keyHeld = false, layersOnScreen = 1))
        assertTrue(LiveBackdropLogic.instant(motion = 2, keyHeld = true, layersOnScreen = 1))
        assertTrue(LiveBackdropLogic.instant(motion = 2, keyHeld = false, layersOnScreen = 2))
        assertTrue(LiveBackdropLogic.instant(motion = 0, keyHeld = false, layersOnScreen = 0))
    }

    @Test fun heldKeyStepsFasterOnlyWithMuchMemory() {
        assertEquals(70L, LiveBackdropLogic.holdStepMs(2, weakChosen = false))   // Google TV Streamer (4 GB)
        assertEquals(110L, LiveBackdropLogic.holdStepMs(1, weakChosen = false))
        assertEquals(110L, LiveBackdropLogic.holdStepMs(0, weakChosen = false))  // Fire TV sticks keep the old pace
        assertEquals(110L, LiveBackdropLogic.holdStepMs(2, weakChosen = true))   // "Weak device" chosen
    }

    @Test fun glowPictureKeepsTheScreenShape() {
        assertEquals(16f / 9f, LiveBackdropLogic.W.toFloat() / LiveBackdropLogic.H, 0.001f)
        assertEquals(1f / 3f, LiveBackdropLogic.SCALE, 0.0001f)
    }

    @Test fun badgeRefreshesOncePerSecond() {
        assertEquals(1000L, LiveBackdropLogic.BADGE_REFRESH_MS)
    }
}
