package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** TVMS (B-023): every new key is translated in every language column. */
class DictTvmsTest {
    private val keys = DictTvms.trim().lines().map { it.substringBefore('¦') }

    private fun load() {
        I18nCore.load(DictTvms)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictTvmsNl)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("ar"), DictTvmsAr)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("pl"), DictTvmsPl)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("zh"), DictTvmsZh)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("pt"), DictTvmsPt)
    }

    @Test fun mainRowsHaveAllColumns() {
        for (line in DictTvms.trim().lines()) assertEquals(line, 9, line.split('¦').size)
    }

    @Test fun ownColumnsCoverEveryKey() {
        for (block in listOf(DictTvmsNl, DictTvmsAr, DictTvmsPl, DictTvmsZh, DictTvmsPt)) {
            assertEquals(keys, block.trim().lines().map { it.substringBefore('¦') })
        }
    }

    @Test fun keysAreTranslated() {
        load()
        assertEquals("Hide channel", I18nCore.translate("Sender ausblenden", I18nCore.CODES.indexOf("en")))
        assertEquals("Zender verbergen", I18nCore.translate("Sender ausblenden", I18nCore.CODES.indexOf("nl")))
        for (code in I18nCore.CODES.drop(1)) for (k in keys) assertNotEquals("$code: $k", k, I18nCore.translate(k, I18nCore.CODES.indexOf(code)))
    }
}
