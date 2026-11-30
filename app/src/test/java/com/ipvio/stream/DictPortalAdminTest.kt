package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-039: every text of the portal's management cards is translated in every language column. */
class DictPortalAdminTest {
    private val keys = DictPortalAdmin.trim().lines().map { it.substringBefore('¦') }

    @Test fun mainRowsHaveAllColumns() {
        for (line in DictPortalAdmin.trim().lines()) {
            val cols = line.split('¦')
            assertEquals(line, 9, cols.size)
            for (c in cols) assertTrue(line, c.isNotBlank())
        }
    }

    @Test fun ownColumnsCoverEveryKey() {
        for (block in listOf(DictPortalAdminNl, DictPortalAdminAr, DictPortalAdminPl, DictPortalAdminZh, DictPortalAdminPt)) {
            assertEquals(keys, block.trim().lines().map { it.substringBefore('¦') })
            for (line in block.trim().lines()) assertEquals(line, 2, line.split('¦').size)
        }
    }

    @Test fun keysAreTranslated() {
        I18nCore.load(DictPortalAdmin)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictPortalAdminNl)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("ar"), DictPortalAdminAr)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("pl"), DictPortalAdminPl)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("zh"), DictPortalAdminZh)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("pt"), DictPortalAdminPt)
        assertEquals("Niet ingesteld", I18nCore.translate("Nicht eingetragen", I18nCore.CODES.indexOf("nl")))
        for (code in I18nCore.CODES.drop(1)) for (k in keys) {
            assertNotEquals("$code: $k", k, I18nCore.translate(k, I18nCore.CODES.indexOf(code)))
        }
    }

    /** The English fallback in the page matches the dictionary, so English users see the same text either way. */
    @Test fun pageEnglishMatchesTheDictionary() {
        I18nCore.load(DictPortalAdmin)
        val texts = PortalPage.TEXTS.associate { it.second.first to it.second.second }
        for (k in keys) {
            val en = texts[k] ?: continue
            assertEquals(k, en, I18nCore.translate(k, 1))
        }
    }
}
