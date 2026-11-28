package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** TVMS (B-027): TV guide channel chosen by hand and own logo per live channel. */
class ChannelLinkLogicTest {
    private fun live(id: String, logo: String? = null) = Item(id, Kind.LIVE, "Ch $id", null, "http://x/$id", logo, "NL | General")

    @Test fun logoMustBeAnHttpAddressOnOneLine() {
        assertEquals("https://a.b/c.png", ChannelLinkLogic.cleanLogo(" https://a.b/c.png "))
        assertEquals("http://a/b.jpg", ChannelLinkLogic.cleanLogo("http://a/b.jpg"))
        assertNull(ChannelLinkLogic.cleanLogo("ftp://a/b.png"))
        assertNull(ChannelLinkLogic.cleanLogo("javascript:alert(1)"))
        assertNull(ChannelLinkLogic.cleanLogo("https://a/b c.png"))
        assertNull(ChannelLinkLogic.cleanLogo("https://a/\nb.png"))
        assertNull(ChannelLinkLogic.cleanLogo("https://" + "x".repeat(700)))
        assertNull(ChannelLinkLogic.cleanLogo(""))
    }

    @Test fun guideIdIsStoredInLowerCase() {
        assertEquals("npo1.nl", ChannelLinkLogic.cleanGuide(" NPO1.nl "))
        assertNull(ChannelLinkLogic.cleanGuide(" "))
        assertNull(ChannelLinkLogic.cleanGuide("a\u0001b"))
    }

    @Test fun mapRoundTripAndRemoval() {
        var m = ChannelLinkLogic.with(emptyMap(), "1", "https://a/1.png")
        m = ChannelLinkLogic.with(m, "2", "https://a/2.png")
        assertEquals(m, ChannelLinkLogic.decode(ChannelLinkLogic.encode(m)))
        assertEquals(setOf("2"), ChannelLinkLogic.with(m, "1", null).keys)
        assertTrue(ChannelLinkLogic.decode("broken\nline").isEmpty())
    }

    @Test fun ownLogoReplacesTheProvidersOnLiveChannelsOnly() {
        val movie = Item("1", Kind.MOVIE, "Film", 2020, "http://x/m.mp4", "https://p/m.png", "Movies")
        val out = ChannelLinkLogic.applyLogos(listOf(live("1", "https://p/1.png"), live("2", "https://p/2.png"), movie), mapOf("1" to "https://own/1.png"))
        assertEquals(listOf("https://own/1.png", "https://p/2.png", "https://p/m.png"), out.map { it.logo })
    }

    @Test fun guideSearchPrefersNamesAndShortNames() {
        val all = listOf("npo1.nl" to "NPO 1", "npo1extra.nl" to "NPO 1 Extra", "rtl4.nl" to "RTL 4", "x.npo" to "Other")
        assertEquals(listOf("NPO 1", "NPO 1 Extra", "Other"), ChannelLinkLogic.searchGuide(all, "npo").map { it.second })
        // A word only matches at the start of a word of the name
        assertTrue(ChannelLinkLogic.searchGuide(listOf("fox.us" to "US| FOX DAVENPORT"), "npo").isEmpty())
        assertEquals(listOf("rtl4.nl"), ChannelLinkLogic.searchGuide(all, "RTL").map { it.first })
        assertTrue(ChannelLinkLogic.searchGuide(all, " ").isEmpty())
        assertEquals(2, ChannelLinkLogic.searchGuide(all, "npo", limit = 2).size)
    }

    @Test fun guideSearchIgnoresCountryPrefixAndQualityLabels() {
        assertEquals(listOf("npo", "1"), ChannelLinkLogic.searchWords("NL| NPO 1 LQ"))
        val all = listOf("npo1.nl" to "NL| NPO 1 FHD", "npo1extra.nl" to "NL| NPO 1 EXTRA FHD", "npo2.nl" to "NL| NPO 2 FHD")
        assertEquals("npo1.nl", ChannelLinkLogic.searchGuide(all, "NL| NPO 1 LQ").first().first)
        assertEquals(listOf("npo1.nl", "npo1extra.nl"), ChannelLinkLogic.searchGuide(all, "npo 1 hd").map { it.first })
    }

    @Test fun textsAreTranslated() {
        val keys = DictGuideLink.trim().lines().map { it.substringBefore('¦') }
        for (line in DictGuideLink.trim().lines()) assertEquals(line, 9, line.split('¦').size)
        for (b in listOf(DictGuideLinkNl, DictGuideLinkAr, DictGuideLinkPl, DictGuideLinkZh, DictGuideLinkPt)) assertEquals(keys, b.trim().lines().map { it.substringBefore('¦') })
        I18nCore.load(DictGuideLink)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictGuideLinkNl)
        assertEquals("Zonder TV-gids", I18nCore.translate("Ohne TV-Guide", I18nCore.CODES.indexOf("nl")))
    }
}
