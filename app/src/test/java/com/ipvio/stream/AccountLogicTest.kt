package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** TVMS (B-026): subscription end warning, connection limit, update address fallback. */
class AccountLogicTest {
    private val day = 86_400L
    private val now = 1_795_871_074L

    @Test fun daysLeftRoundsUp() {
        assertEquals(4L, AccountLogic.daysLeft(now + 3 * day + 10, now))
        assertEquals(1L, AccountLogic.daysLeft(now + 60, now))
        assertEquals(0L, AccountLogic.daysLeft(now - 60, now))
        assertNull(AccountLogic.daysLeft(0, now))
        assertTrue(AccountLogic.expired(now - 1, now))
        assertFalse(AccountLogic.expired(0, now))
    }

    @Test fun warnsWithinSevenDaysOnceADay() {
        assertTrue(AccountLogic.shouldWarn(now + 4 * day, now, -1))
        assertFalse(AccountLogic.shouldWarn(now + 4 * day, now, AccountLogic.dayOf(now)))
        assertTrue(AccountLogic.shouldWarn(now + 4 * day, now + day, AccountLogic.dayOf(now)))
        assertFalse(AccountLogic.shouldWarn(now + 30 * day, now, -1))
        assertTrue(AccountLogic.shouldWarn(now - day, now, -1))   // ended
        assertFalse(AccountLogic.shouldWarn(0, now, -1))          // unlimited or unknown
    }

    @Test fun checkIsDueEveryTwelveHours() {
        val ms = now * 1000
        assertTrue(AccountLogic.checkDue(0, ms))
        assertFalse(AccountLogic.checkDue(ms - 60_000, ms))
        assertTrue(AccountLogic.checkDue(ms - AccountLogic.CHECK_EVERY_MS, ms))
        assertTrue(AccountLogic.checkDue(ms + 60_000, ms))   // clock moved back
    }

    @Test fun connectionLimit() {
        assertFalse(AccountLogic.allows(1, 2))
        assertTrue(AccountLogic.allows(1, 1))
        assertTrue(AccountLogic.allows(4, 4))
        assertTrue(AccountLogic.allows(0, 4))   // unknown
    }

    @Test fun storedRoundTrip() {
        val a = PortalLogic.account("""{"user_info":{"auth":1,"status":"Act|ive","exp_date":"1796175220","max_connections":"1","active_cons":"0"}}""")!!
        val s = AccountLogic.decode(AccountLogic.encode(a, 123L))!!
        assertEquals(1796175220L, s.expires)
        assertEquals(1, s.maxConnections)
        assertEquals("Act ive", s.status)
        assertEquals(123L, s.checkedAtMs)
        assertNull(AccountLogic.decode("x|y"))
        assertNull(AccountLogic.decode(null))
    }

    @Test fun apkLinkIsNeverAnUpdateAddress() {
        assertTrue(UpdateLogic.isApkLink("https://github.com/PasVanEDEV/TVMS-Streamer/releases/latest/download/TVMS-Streamer.apk"))
        assertTrue(UpdateLogic.isApkLink(" https://x/a.APK?dl=1 "))
        assertFalse(UpdateLogic.isApkLink("https://github.com/PasVanEDEV/TVMS-Streamer/releases/latest/download/update.json"))
    }

    @Test fun textsAreTranslated() {
        val keys = DictAccount.trim().lines().map { it.substringBefore('¦') }
        for (line in DictAccount.trim().lines()) assertEquals(line, 9, line.split('¦').size)
        for (b in listOf(DictAccountNl, DictAccountAr, DictAccountPl, DictAccountZh, DictAccountPt)) assertEquals(keys, b.trim().lines().map { it.substringBefore('¦') })
        I18nCore.load(DictAccount)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictAccountNl)
        assertEquals("Toch openen", I18nCore.translate("Trotzdem öffnen", I18nCore.CODES.indexOf("nl")))
        // Placeholders survive in every language
        for (b in listOf(DictAccount, DictAccountNl, DictAccountAr, DictAccountPl, DictAccountZh, DictAccountPt))
            for (line in b.trim().lines()) {
                val cols = line.split('¦')
                for (ph in listOf("{0}", "{1}", "{2}")) if (cols[0].contains(ph)) for (c in cols.drop(1)) assertTrue("$ph in $c", c.contains(ph))
            }
    }
}
