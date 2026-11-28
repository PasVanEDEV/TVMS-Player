package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** TVMS: the first load of a playlist keeps English and Dutch when the user never chose languages. */
class DefaultLanguagesTest {
    private val counts = mapOf("en" to 80, "nl" to 40, "tr" to 20, "ar" to 30, LangTagLogic.UNKNOWN to 5, LangTagLogic.ADULT to 2)

    @Test fun hidesEverythingButEnglishDutchUntaggedAndAdult() {
        assertEquals(setOf("tr", "ar"), LoadLogic.defaultHidden(counts))
    }

    @Test fun onlyOneOfThemIsEnough() {
        assertEquals(setOf("de"), LoadLogic.defaultHidden(mapOf("nl" to 3, "de" to 9)))
        assertEquals(setOf("fr"), LoadLogic.defaultHidden(mapOf("en" to 3, "fr" to 9)))
    }

    @Test fun listWithoutEnglishOrDutchKeepsEverything() {
        assertEquals(emptySet<String>(), LoadLogic.defaultHidden(mapOf("de" to 3, "tr" to 9, LangTagLogic.UNKNOWN to 1)))
    }

    @Test fun languageQuestionPreselectsEnglishAndDutch() {
        assertEquals(setOf("en", "nl", LangTagLogic.UNKNOWN, LangTagLogic.ADULT), LoadLogic.defaultPreselect(counts, "de"))
        // No English or Dutch: the device language as before
        assertEquals(setOf("de"), LoadLogic.defaultPreselect(mapOf("de" to 3, "tr" to 9), "de"))
    }
}
