package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** B-053: the content mode labels are translated in Dutch, Croatian, Serbian and Portuguese (no longer Spanish there). */
class DictContentModeTest {
    private val blocks = mapOf("nl" to DictContentModeNl, "hr" to DictContentModeHr, "sr" to DictContentModeSr, "pt" to DictContentModePt)

    @Test fun everyLabelHasEveryColumn() {
        for ((code, block) in blocks) {
            assertEquals(code, PlaylistMode.labels, block.trim().lines().map { it.substringBefore('¦') })
            for (line in block.trim().lines()) assertEquals(line, 2, line.split('¦').filter { it.isNotBlank() }.size)
        }
    }

    @Test fun ownColumnsWinOverOlderOnes() {
        I18nCore.load(DictO)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("pt"), DictPt6)
        for ((code, block) in blocks) I18nCore.loadColumn(I18nCore.CODES.indexOf(code), block)
        assertEquals("Alleen live-tv", I18nCore.translate("Nur Live TV", I18nCore.CODES.indexOf("nl")))
        assertEquals("Samo live TV", I18nCore.translate("Nur Live TV", I18nCore.CODES.indexOf("hr")))
        assertEquals("Só TV em direto", I18nCore.translate("Nur Live TV", I18nCore.CODES.indexOf("pt")))
    }
}
