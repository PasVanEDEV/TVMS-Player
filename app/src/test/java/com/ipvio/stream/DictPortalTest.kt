package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** TVMS (B-024): every portal text is translated in every language column. */
class DictPortalTest {
    private val keys = DictPortal.trim().lines().map { it.substringBefore('¦') }

    /** Words that are spelled the same in some languages. */
    private val same = setOf("Portal", "Server", "Original", "Adresse", "war:")

    @Test fun mainRowsHaveAllColumns() {
        for (line in DictPortal.trim().lines()) {
            val cols = line.split('¦')
            assertEquals(line, 9, cols.size)
            for (c in cols) assertTrue(line, c.isNotBlank())
        }
    }

    @Test fun ownColumnsCoverEveryKey() {
        for (block in listOf(DictPortalNl, DictPortalAr, DictPortalPl, DictPortalZh, DictPortalPt)) {
            assertEquals(keys, block.trim().lines().map { it.substringBefore('¦') })
            for (line in block.trim().lines()) assertEquals(line, 2, line.split('¦').size)
        }
    }

    @Test fun keysAreTranslated() {
        I18nCore.load(DictPortal)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictPortalNl)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("ar"), DictPortalAr)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("pl"), DictPortalPl)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("zh"), DictPortalZh)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("pt"), DictPortalPt)
        assertEquals("Rest verbergen", I18nCore.translate("Rest ausblenden", I18nCore.CODES.indexOf("nl")))
        assertEquals("Hide the rest", I18nCore.translate("Rest ausblenden", I18nCore.CODES.indexOf("en")))
        for (code in I18nCore.CODES.drop(1)) for (k in keys) {
            if (k in same) continue
            assertNotEquals("$code: $k", k, I18nCore.translate(k, I18nCore.CODES.indexOf(code)))
        }
    }
}
