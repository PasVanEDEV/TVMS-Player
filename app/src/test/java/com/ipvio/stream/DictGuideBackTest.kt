package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** B-058: the guide hints for "Back stays in the guide" are translated in every language; one app screen per task. */
class DictGuideBackTest {
    private val keys = DictGuideBack.trim().lines().map { it.substringBefore('¦') }

    @Test fun mainBlockHasEnglishAndSevenMoreColumns() {
        for (line in DictGuideBack.trim().lines()) assertEquals(line, 9, line.split('¦').filter { it.isNotBlank() }.size)
    }

    @Test fun ownColumnsHaveEveryKey() {
        for ((code, block) in mapOf("nl" to DictGuideBackNl, "ar" to DictGuideBackAr, "pl" to DictGuideBackPl, "zh" to DictGuideBackZh, "pt" to DictGuideBackPt)) {
            assertEquals(code, keys, block.trim().lines().map { it.substringBefore('¦') })
            for (line in block.trim().lines()) assertEquals(line, 2, line.split('¦').filter { it.isNotBlank() }.size)
        }
    }

    @Test fun dutchHint() {
        I18nCore.load(DictGuideBack)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictGuideBackNl)
        assertEquals("Zender, categorie", I18nCore.translate("Sender, Kategorie", I18nCore.CODES.indexOf("nl")))
        assertEquals("Channel, category", I18nCore.translate("Sender, Kategorie", I18nCore.CODES.indexOf("en")))
    }

    /** B-058: the main screen is single-task, so opening the app from another route never stacks a second copy. */
    @Test fun mainActivityIsSingleTask() {
        val manifest = listOf("src/main/AndroidManifest.xml", "app/src/main/AndroidManifest.xml").map(::File).first { it.exists() }.readText()
        val main = manifest.substringAfter("android:name=\".MainActivity\"").substringBefore(">")
        assertTrue(main.contains("android:launchMode=\"singleTask\""))
    }
}
