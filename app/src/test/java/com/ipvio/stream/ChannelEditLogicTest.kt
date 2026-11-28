package com.ipvio.stream

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** TVMS (B-023): hiding and renaming single live channels. */
class ChannelEditLogicTest {
    private fun live(id: String, title: String, group: String = "NL | General") = Item(id, Kind.LIVE, title, null, "http://x/$id", null, group)
    private fun movie(id: String, title: String) = Item(id, Kind.MOVIE, title, 2020, "http://x/$id.mp4", null, "Movies")

    @Test fun hideKeyMatchesTheIgnoreStoreScheme() {
        assertEquals("c:LIVE|123", ChannelEditLogic.hideKey("123"))
        assertEquals(IgnoredGroups.channelKey(Kind.LIVE, "123"), ChannelEditLogic.hideKey("123"))
    }

    @Test fun renameKeepsTheProviderNameAndRoundTrips() {
        var m = ChannelEditLogic.withName(emptyMap(), "1", "NL| NPO 1 FHD", "NPO 1")
        // Renaming again keeps the first (provider) name as original
        m = ChannelEditLogic.withName(m, "1", "NPO 1", "NPO Eén")
        assertEquals("NL| NPO 1 FHD", m.getValue("1").original)
        assertEquals("NPO Eén", m.getValue("1").name)
        val back = ChannelEditLogic.decode(ChannelEditLogic.encode(m))
        assertEquals("NPO Eén", back.getValue("1").name)
        assertEquals("NL| NPO 1 FHD", back.getValue("1").original)
    }

    @Test fun emptyOrOriginalNameRemovesTheRename() {
        val m = ChannelEditLogic.withName(emptyMap(), "1", "RTL 4", "RTL Vier")
        assertTrue(ChannelEditLogic.withName(m, "1", "RTL Vier", "  ").isEmpty())
        assertTrue(ChannelEditLogic.withName(m, "1", "RTL Vier", "RTL 4").isEmpty())
    }

    @Test fun cleanStripsLineBreaksAndSeparatorsAndLimitsLength() {
        assertEquals("A B", ChannelEditLogic.clean(" A\nB "))
        assertEquals("A B", ChannelEditLogic.clean("A\u0001B"))
        assertEquals(ChannelEditLogic.MAX_NAME, ChannelEditLogic.clean("x".repeat(200)).length)
    }

    @Test fun decodeIgnoresBrokenLines() {
        assertTrue(ChannelEditLogic.decode(null).isEmpty())
        assertTrue(ChannelEditLogic.decode("garbage\nonly\u0001two").isEmpty())
    }

    @Test fun applyRenamesOnlyLiveChannels() {
        val m = ChannelEditLogic.withName(emptyMap(), "1", "NL| NPO 1 FHD", "NPO 1") +
            ChannelEditLogic.withName(emptyMap(), "m1", "Film", "Other")
        val out = ChannelEditLogic.apply(listOf(live("1", "NL| NPO 1 FHD"), live("2", "RTL 4"), movie("m1", "Film")), m)
        assertEquals(listOf("NPO 1", "RTL 4", "Film"), out.map { it.title })
        // The guide still sees the provider's name
        assertEquals("NL| NPO 1 FHD", ChannelEditLogic.originalTitle(out[0], m))
        assertEquals("RTL 4", ChannelEditLogic.originalTitle(out[1], m))
    }

    @Test fun ignoreFilterDropsHiddenChannelsButKeepsTheRest() {
        setIgnoreKeys(setOf(ChannelEditLogic.hideKey("2"), "g:LIVE|Sports"))
        val list = listOf(live("1", "NPO 1"), live("2", "Shop TV"), live("3", "ESPN", "Sports"), movie("2", "Same id, other kind"))
        assertEquals(listOf("1", "2"), IgnoredGroups.filter(list).map { it.id })
        assertEquals(listOf(Kind.LIVE, Kind.MOVIE), IgnoredGroups.filter(list).map { it.kind })
        assertTrue(IgnoredGroups.isIgnored(list[1]))
        assertFalse(IgnoredGroups.isIgnored(list[3]))
        assertEquals(setOf("2"), IgnoredGroups.hiddenIds(Kind.LIVE))
    }

    @After fun clearIgnoreKeys() = setIgnoreKeys(emptySet())

    /** The store needs a Context to save; set its in-memory state directly for the filter test. */
    private fun setIgnoreKeys(keys: Set<String>) {
        val c = IgnoredGroups::class.java
        val index = c.getDeclaredMethod("indexOf", Set::class.java).apply { isAccessible = true }.invoke(IgnoredGroups, keys)
        c.getDeclaredField("keys").apply { isAccessible = true }.set(IgnoredGroups, keys)
        c.getDeclaredField("idx").apply { isAccessible = true }.set(IgnoredGroups, index)
    }
}
