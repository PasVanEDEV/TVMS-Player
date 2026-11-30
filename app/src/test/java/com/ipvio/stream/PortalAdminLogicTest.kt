package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-039: rules of the portal's management actions. */
class PortalAdminLogicTest {
    private val valid = { p: String -> ParentalLogic.validPin(p) }

    @Test fun blankKeyFieldKeepsTheStoredKey() {
        assertNull(PortalAdminLogic.typedKey(null))
        assertNull(PortalAdminLogic.typedKey(""))
        assertNull(PortalAdminLogic.typedKey("   "))
        assertEquals("abc123", PortalAdminLogic.typedKey("  abc123 \n"))
        assertEquals(200, PortalAdminLogic.typedKey("x".repeat(500))!!.length)
    }

    @Test fun keysJsonSaysOnlyWhetherAKeyIsStored() {
        val j = PortalAdminLogic.keysJson(mapOf("tmdb" to true, "os" to true))
        assertEquals("{\"tmdb\":true,\"omdb\":false,\"os\":true,\"sd\":false}", j)
    }

    @Test fun storageKeys() {
        assertEquals(0, PortalAdminLogic.area("0", 4))
        assertEquals(3, PortalAdminLogic.area("3", 4))
        assertNull(PortalAdminLogic.area("4", 4))
        assertNull(PortalAdminLogic.area("-1", 4))
        assertNull(PortalAdminLogic.area("hist", 4))
        assertEquals("search", PortalAdminLogic.historyKind("search"))
        assertEquals("hist", PortalAdminLogic.historyKind("hist"))
        assertEquals("resume", PortalAdminLogic.historyKind("resume"))
        assertNull(PortalAdminLogic.historyKind("lib"))
        assertNull(PortalAdminLogic.historyKind(null))
    }

    @Test fun profileNameIsTrimmedAndLimited() {
        assertNull(PortalAdminLogic.profileName("  "))
        assertNull(PortalAdminLogic.profileName(null))
        assertEquals("Kids", PortalAdminLogic.profileName(" Kids "))
        assertEquals(20, PortalAdminLogic.profileName("a".repeat(40))!!.length)
    }

    @Test fun resetNeedsTheExactWord() {
        assertTrue(PortalAdminLogic.resetConfirmed("RESET"))
        assertFalse(PortalAdminLogic.resetConfirmed("reset"))
        assertFalse(PortalAdminLogic.resetConfirmed(""))
        assertFalse(PortalAdminLogic.resetConfirmed(null))
    }

    @Test fun firstPinNeedsNoOldPinButFourDigits() {
        assertEquals(PortalAdminLogic.OK, PortalAdminLogic.pinOutcome(false, false, 0, "1234", valid))
        assertEquals(PortalAdminLogic.INVALID, PortalAdminLogic.pinOutcome(false, false, 0, "12a4", valid))
        assertEquals(PortalAdminLogic.INVALID, PortalAdminLogic.pinOutcome(false, false, 0, "12345", valid))
    }

    @Test fun changingAPinNeedsTheCurrentOne() {
        assertEquals(PortalAdminLogic.BAD, PortalAdminLogic.pinOutcome(true, false, 0, "1234", valid))
        assertEquals(PortalAdminLogic.LOCKED, PortalAdminLogic.pinOutcome(true, false, 42, "1234", valid))
        assertEquals(PortalAdminLogic.OK, PortalAdminLogic.pinOutcome(true, true, 0, "5678", valid))
        // The current PIN is checked before the new one: a wrong current PIN never reveals whether the new one is valid
        assertEquals(PortalAdminLogic.BAD, PortalAdminLogic.pinOutcome(true, false, 0, "x", valid))
    }

    @Test fun removingAPinNeedsOnlyTheCurrentOne() {
        assertEquals(PortalAdminLogic.OK, PortalAdminLogic.pinOutcome(true, true, 0, null, valid))
        assertEquals(PortalAdminLogic.BAD, PortalAdminLogic.pinOutcome(true, false, 0, null, valid))
    }

    @Test fun pinJsonCarriesTheWaitOnlyWhenLocked() {
        assertEquals("{\"ok\":true,\"r\":\"ok\"}", PortalAdminLogic.pinJson(PortalAdminLogic.OK, 0))
        assertEquals("{\"ok\":false,\"r\":\"bad\"}", PortalAdminLogic.pinJson(PortalAdminLogic.BAD, 0))
        assertEquals("{\"ok\":false,\"r\":\"locked\",\"wait\":60}", PortalAdminLogic.pinJson(PortalAdminLogic.LOCKED, 60))
    }

    @Test fun pinGuardLocksAfterFiveWrongPins() {
        val g = PinGuard()
        repeat(4) { assertFalse(g.record(false, 0)) }
        assertTrue(g.record(false, 0))
        assertEquals(60L, g.waitSec(0))
        assertEquals(0L, g.waitSec(60_000))
    }
}
