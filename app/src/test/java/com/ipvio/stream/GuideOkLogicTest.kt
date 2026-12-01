package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

class GuideOkLogicTest {

    private val now = 1_800_000_000L
    private val archive = CatchupInfo(CatchupLogic.XC, 3)

    @Test
    fun runningShowWithArchiveOffersTheChoice() {
        assertEquals(GuideOkLogic.Action.CHOOSE, GuideOkLogic.action(now - 1800, now + 1800, now, archive))
    }

    @Test
    fun runningShowWithoutArchiveWatchesLiveAsBefore() {
        assertEquals(GuideOkLogic.Action.WATCH, GuideOkLogic.action(now - 1800, now + 1800, now, null))
    }

    @Test
    fun showThatJustStartedWatchesLive() {
        // The archive needs a minute before a running show can be played from its start
        assertEquals(GuideOkLogic.Action.WATCH, GuideOkLogic.action(now - 30, now + 1800, now, archive))
    }

    @Test
    fun pastShowInArchivePlaysFromArchive() {
        assertEquals(GuideOkLogic.Action.ARCHIVE, GuideOkLogic.action(now - 7200, now - 3600, now, archive))
    }

    @Test
    fun pastShowOutsideArchiveWindowWatchesLive() {
        assertEquals(GuideOkLogic.Action.WATCH, GuideOkLogic.action(now - 5 * 86400L, now - 5 * 86400L + 3600, now, archive))
    }

    @Test
    fun laterShowSetsReminder() {
        assertEquals(GuideOkLogic.Action.REMIND, GuideOkLogic.action(now + 600, now + 4200, now, archive))
        assertEquals(GuideOkLogic.Action.REMIND, GuideOkLogic.action(now + 600, now + 4200, now, null))
    }

    @Test
    fun liveIsTheFirstChoice() {
        assertEquals(0, GuideOkLogic.LIVE)
        assertEquals("Live ansehen", GuideOkLogic.CHOICES[GuideOkLogic.LIVE])
        assertEquals("Von Anfang an", GuideOkLogic.CHOICES[GuideOkLogic.FROM_START])
    }

    @Test
    fun choiceLabelsAreTranslatedInEveryLanguage() {
        I18nCore.load(DictG, DictJ)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictNl4, DictNl5)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("ar"), DictAr2, DictAr4)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("pl"), DictPl2, DictPl5)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("zh"), DictZh)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("pt"), DictPt4, DictPt5)
        val missing = ArrayList<String>()
        for (k in GuideOkLogic.CHOICES) for (li in I18nCore.CODES.indices) {
            if (I18nCore.CODES[li] == "de") continue
            if (I18nCore.translate(k, li) == k) missing.add("$k / ${I18nCore.CODES[li]}")
        }
        assertEquals(emptyList<String>(), missing)
    }
}
