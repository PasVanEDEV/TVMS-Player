package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** TVMS (B-028): app settings in the management portal. */
class PortalSettingsTest {
    @Test fun settingValuesAreChecked() {
        assertTrue(PortalLogic.validSetting(null, 0))
        assertTrue(PortalLogic.validSetting(null, 1))
        assertFalse(PortalLogic.validSetting(null, 2))
        assertTrue(PortalLogic.validSetting(4, 3))
        assertFalse(PortalLogic.validSetting(4, 4))
        assertFalse(PortalLogic.validSetting(4, -1))
    }

    @Test fun guideAddressIsHttpOrEmpty() {
        assertEquals("", PortalLogic.cleanGuideUrl("  "))
        assertEquals("https://p/xmltv.php?u=a&p=b", PortalLogic.cleanGuideUrl(" https://p/xmltv.php?u=a&p=b "))
        assertNull(PortalLogic.cleanGuideUrl("ftp://p/x.xml"))
        assertNull(PortalLogic.cleanGuideUrl("https://p/a b"))
        assertNull(PortalLogic.cleanGuideUrl(null))
    }

    @Test fun registryIdsAreUniqueAndChoicesHaveOptions() {
        val all = PortalSettings.SECTIONS.flatMap { it.entries }
        assertEquals(all.size, all.map { it.id }.toSet().size)
        for (e in all) if (e.options != null) assertTrue(e.id, e.options!!.isNotEmpty())
        assertEquals("Startseite", PortalSettings.entry("start")?.label)
        assertNull(PortalSettings.entry("nope"))
    }

    @Test fun portalLanguageListMatchesTheApp() {
        // The page picks its language index from this list; it must match I18nCore.CODES
        val list = I18nCore.CODES.joinToString(",") { "'$it'" }
        assertTrue(PortalPage.page(1).contains("[$list]"))
    }

    @Test fun newTextsAreTranslated() {
        I18nCore.load(DictGuideLink)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictGuideLinkNl)
        assertEquals("Eigen XMLTV-adres", I18nCore.translate("Eigene XMLTV-Adresse", I18nCore.CODES.indexOf("nl")))
        assertEquals("Own XMLTV address", PortalSettings.tr("Eigene XMLTV-Adresse", 1))
        assertEquals("Eigene XMLTV-Adresse", PortalSettings.tr("Eigene XMLTV-Adresse", 0))
    }
}
