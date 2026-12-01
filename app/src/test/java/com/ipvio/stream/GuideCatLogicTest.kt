package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GuideCatLogicTest {

    private val america = GuideCatLogic.groupKey("TV America")
    private val news = GuideCatLogic.groupKey("News")

    // Guide opened from the menu / start page: all channels, no "Current list"
    private val fromMenu = listOf(GuideCatLogic.ALL, GuideCatLogic.FAVS, america, news)

    // Guide opened again by Back after a channel was picked in "TV America": that list comes first
    private val afterPick = listOf(GuideCatLogic.CURRENT, GuideCatLogic.ALL, GuideCatLogic.FAVS, america, news)

    @Test
    fun nothingRememberedOpensOnFirstCategory() {
        assertEquals(0, GuideCatLogic.initialIndex(fromMenu, null, explicitList = false) { true })
    }

    @Test
    fun backAfterPickInCategoryKeepsThatCategory() {
        val i = GuideCatLogic.initialIndex(afterPick, america, explicitList = true) { it == 0 || it == 3 }
        assertEquals(3, i)
    }

    @Test
    fun reopeningFromMenuKeepsRememberedCategory() {
        assertEquals(2, GuideCatLogic.initialIndex(fromMenu, america, explicitList = false) { false })
    }

    @Test
    fun severalCategoriesInARowKeepTheLastOne() {
        var remembered: String? = america
        remembered = news
        assertEquals(3, GuideCatLogic.initialIndex(fromMenu, remembered, explicitList = false) { true })
    }

    @Test
    fun allChannelsStaysAllChannels() {
        assertEquals(0, GuideCatLogic.initialIndex(fromMenu, GuideCatLogic.ALL, explicitList = false) { true })
        assertEquals(1, GuideCatLogic.initialIndex(afterPick, GuideCatLogic.ALL, explicitList = true) { true })
    }

    @Test
    fun explicitListWinsWhenRememberedCategoryLacksPlayingChannel() {
        // Live TV category opened in the guide: its channel is not in the remembered category
        assertEquals(0, GuideCatLogic.initialIndex(afterPick, news, explicitList = true) { it == 0 })
    }

    @Test
    fun rememberedCategoryThatIsGoneFallsBackToFirst() {
        assertEquals(0, GuideCatLogic.initialIndex(fromMenu, GuideCatLogic.groupKey("Removed"), explicitList = false) { true })
    }

    @Test
    fun storedCategoryKeysAreRestoredAfterRestart() {
        assertEquals(GuideCatLogic.ALL, GuideCatLogic.restore("all"))
        assertEquals(GuideCatLogic.FAVS, GuideCatLogic.restore("fav"))
        assertEquals("l:3", GuideCatLogic.restore("l:3"))
        assertEquals(america, GuideCatLogic.restore(america))
    }

    @Test
    fun restoredKeyReopensTheSameCategory() {
        val k = GuideCatLogic.restore(GuideCatLogic.groupKey("TV America"))
        assertEquals(2, GuideCatLogic.initialIndex(fromMenu, k, explicitList = false) { false })
    }

    @Test
    fun currentListIsNotRestored() {
        assertNull(GuideCatLogic.restore(GuideCatLogic.CURRENT))
    }

    @Test
    fun invalidStoredValuesAreIgnored() {
        assertNull(GuideCatLogic.restore(null))
        assertNull(GuideCatLogic.restore(""))
        assertNull(GuideCatLogic.restore("   "))
        assertNull(GuideCatLogic.restore("something"))
        assertNull(GuideCatLogic.restore("l:"))
        assertNull(GuideCatLogic.restore("l:abc"))
        assertNull(GuideCatLogic.restore("l:99999999999999"))
        assertNull(GuideCatLogic.restore("g:" + "x".repeat(GuideCatLogic.MAX_KEY)))
    }

    @Test
    fun groupKeysCannotCollideWithFixedKeys() {
        assertNotEquals(GuideCatLogic.ALL, GuideCatLogic.groupKey("all"))
        assertNotEquals(GuideCatLogic.FAVS, GuideCatLogic.groupKey("fav"))
        assertNotEquals(GuideCatLogic.listKey(1), GuideCatLogic.groupKey("1"))
    }

    @Test
    fun categoryListOpensWithTheChosenCategoryOnScreen() {
        // a remembered category far down (e.g. index 25) must be composed when the guide opens, or Back does nothing
        assertEquals(23, GuideCatLogic.firstRow(25))
        assertEquals(0, GuideCatLogic.firstRow(1))
        assertEquals(0, GuideCatLogic.firstRow(0))
    }
}
