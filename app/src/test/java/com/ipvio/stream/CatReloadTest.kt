package com.ipvio.stream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** A categories page open during a reload is opened again with the new list instead of keeping the old one. */
class CatReloadTest {
    private fun src(name: String) = listOf("src/main/java/com/ipvio/stream/$name", "app/src/main/java/com/ipvio/stream/$name").map(::File).first { it.exists() }.readText()

    @Test fun onlyAnOpenMovieOrSeriesPageWithoutTitleListOnTopIsClosed() {
        assertTrue(CatReloadLogic.closeOnListChange(catsOpen = true, browseOpen = false, area = CatOrder.SERIES))
        assertFalse(CatReloadLogic.closeOnListChange(catsOpen = true, browseOpen = true, area = CatOrder.SERIES))
        assertFalse(CatReloadLogic.closeOnListChange(catsOpen = true, browseOpen = false, area = null))
        assertFalse(CatReloadLogic.closeOnListChange(catsOpen = false, browseOpen = false, area = CatOrder.MOVIE))
    }

    @Test fun afterAListChangeThePageWaitsForDataOfTheNewList() {
        assertFalse(CatReloadLogic.openNow(pending = 2, tab = 2, hasTitles = true, afterListChange = true, dataOfShownList = false))
        assertTrue(CatReloadLogic.openNow(pending = 2, tab = 2, hasTitles = true, afterListChange = true, dataOfShownList = true))
    }

    @Test fun moviesSeriesStraightToCategoriesIsUnchanged() {
        // W-002: without a list change the previous data may be used, as before
        assertTrue(CatReloadLogic.openNow(pending = 1, tab = 1, hasTitles = true, afterListChange = false, dataOfShownList = false))
        assertFalse(CatReloadLogic.openNow(pending = 1, tab = 2, hasTitles = true, afterListChange = false, dataOfShownList = true))
        assertFalse(CatReloadLogic.openNow(pending = 3, tab = 3, hasTitles = true, afterListChange = false, dataOfShownList = true))
        assertFalse(CatReloadLogic.openNow(pending = 1, tab = 1, hasTitles = false, afterListChange = false, dataOfShownList = true))
    }

    @Test fun wiredInTheMainScreenAndTheHomeScreen() {
        val main = src("MainActivity.kt")
        assertTrue(main.contains("if (CatReloadLogic.closeOnListChange(cats != null, browse != null, cats?.area)) { AppNav.pendingVodCats = tab; CatReloadLogic.afterListChange = true; cats = null }"))
        assertTrue(main.contains("tab = id; CatMemory.reset(); CatReloadLogic.afterListChange = false"))
        assertTrue(src("HomeScreen.kt").contains("CatReloadLogic.openNow(AppNav.pendingVodCats, tab, vodHas, CatReloadLogic.afterListChange, dataOfShownList)"))
    }

    /** The remembered position of the focused card is let go when the card leaves (it held the closed page's lists). */
    @Test fun focusedCardPositionIsReleased() {
        assertTrue(src("Billboard.kt").contains("onDispose { if (Billboard.focusCo === holder[0]) Billboard.focusCo = null; holder[0] = null }"))
    }
}
