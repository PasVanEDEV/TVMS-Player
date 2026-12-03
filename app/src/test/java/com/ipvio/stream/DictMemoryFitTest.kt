package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-052: every text of the memory verdict in the language question is translated in every language column. */
class DictMemoryFitTest {
    private val keys = DictMemoryFit.trim().lines().map { it.substringBefore('¦') }

    @Test fun mainRowsHaveAllColumns() {
        for (line in DictMemoryFit.trim().lines()) {
            val cols = line.split('¦')
            assertEquals(line, 9, cols.size)
            for (c in cols) assertTrue(line, c.isNotBlank())
        }
    }

    @Test fun ownColumnsCoverEveryKey() {
        for (block in listOf(DictMemoryFitNl, DictMemoryFitAr, DictMemoryFitPl, DictMemoryFitZh, DictMemoryFitPt)) {
            assertEquals(keys, block.trim().lines().map { it.substringBefore('¦') })
            for (line in block.trim().lines()) assertEquals(line, 2, line.split('¦').size)
        }
    }

    @Test fun keysAreTranslated() {
        I18nCore.load(DictMemoryFit)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictMemoryFitNl)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("ar"), DictMemoryFitAr)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("pl"), DictMemoryFitPl)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("zh"), DictMemoryFitZh)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("pt"), DictMemoryFitPt)
        assertEquals("Te groot voor dit apparaat. Kies minder talen.", I18nCore.translate("Zu groß für dieses Gerät. Wähle weniger Sprachen.", I18nCore.CODES.indexOf("nl")))
        for (code in I18nCore.CODES.drop(1)) for (k in keys) {
            assertNotEquals("$code: $k", k, I18nCore.translate(k, I18nCore.CODES.indexOf(code)))
        }
    }
}
