package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-046: every text of the portal playlist state is translated in every language column. */
class DictPortalAddTest {
    private val keys = DictPortalAdd.trim().lines().map { it.substringBefore('¦') }

    @Test fun mainRowsHaveAllColumns() {
        for (line in DictPortalAdd.trim().lines()) {
            val cols = line.split('¦')
            assertEquals(line, 9, cols.size)
            for (c in cols) assertTrue(line, c.isNotBlank())
        }
    }

    @Test fun ownColumnsCoverEveryKey() {
        for (block in listOf(DictPortalAddNl, DictPortalAddAr, DictPortalAddPl, DictPortalAddZh, DictPortalAddPt)) {
            assertEquals(keys, block.trim().lines().map { it.substringBefore('¦') })
            for (line in block.trim().lines()) assertEquals(line, 2, line.split('¦').size)
        }
    }

    @Test fun keysAreTranslated() {
        I18nCore.load(DictPortalAdd)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictPortalAddNl)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("ar"), DictPortalAddAr)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("pl"), DictPortalAddPl)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("zh"), DictPortalAddZh)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("pt"), DictPortalAddPt)
        assertEquals("Toegevoegd: {0}", I18nCore.translate("Hinzugefügt: {0}", I18nCore.CODES.indexOf("nl")))
        for (code in I18nCore.CODES.drop(1)) for (k in keys) {
            assertNotEquals("$code: $k", k, I18nCore.translate(k, I18nCore.CODES.indexOf(code)))
        }
    }

    /** The English fallback in the page matches the dictionary, so English users see the same text either way. */
    @Test fun pageEnglishMatchesTheDictionary() {
        I18nCore.load(DictPortalAdd)
        val texts = PortalPage.TEXTS.associate { it.second.first to it.second.second }
        for (k in keys) {
            val en = texts[k] ?: continue
            assertEquals(k, en, I18nCore.translate(k, 1))
        }
    }
}
