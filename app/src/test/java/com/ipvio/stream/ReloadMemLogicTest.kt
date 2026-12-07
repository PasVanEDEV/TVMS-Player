package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.structuralEqualityPolicy
import java.io.File

/** T-082: a reload next to the shown list frees the rebuildable caches first; a stop for memory there keeps the languages. */
class ReloadMemLogicTest {
    @Test fun freesOnlyWhenAListIsShown() {
        assertTrue(ReloadMemLogic.freeBefore(listShown = true))
        assertFalse(ReloadMemLogic.freeBefore(listShown = false))
    }

    @Test fun reloadStopDoesNotAskForLanguagesAgain() {
        assertFalse(ReloadMemLogic.askAgainAfterStop(listShown = true, adding = false))
    }

    @Test fun firstLoadOrAddingStillAsks() {
        assertTrue(ReloadMemLogic.askAgainAfterStop(listShown = false, adding = false))
        assertTrue(ReloadMemLogic.askAgainAfterStop(listShown = true, adding = true))
    }

    @Test fun diagnosticsLineHasMegabytesOnly() {
        assertEquals(
            "Reload memory: heap 536 MB, used 464 MB, after freeing caches 300 MB, 127141 titles shown",
            ReloadMemLogic.line(536_000_000, 464_000_000, 300_000_000, 127_141)
        )
    }

    /** A reloaded list has equal content but new objects: only a reference comparison adopts it (and frees the old one). */
    @Test fun reloadedListIsANewStateValue() {
        val old = listOf(Item("1", Kind.LIVE, "A", null, "http://x/1", null, "G"))
        val fresh = listOf(Item("1", Kind.LIVE, "A", null, "http://x/1", null, "G"))
        assertTrue(structuralEqualityPolicy<List<Item>>().equivalent(old, fresh))
        assertFalse(referentialEqualityPolicy<List<Item>>().equivalent(old, fresh))
    }

    @Test fun shownListAndGuideDoNotKeepAnOldList() {
        fun src(n: String) = listOf("src/main/java/com/ipvio/stream/$n", "app/src/main/java/com/ipvio/stream/$n").map(::File).first { it.exists() }.readText()
        assertTrue(src("PlaylistStore.kt").contains("mutableStateOf<List<Item>>(emptyList(), referentialEqualityPolicy())"))
        assertTrue(src("Epg.kt").contains("lastStart = Triple(urls, liveItems, c.applicationContext)"))
    }

    @Test fun identityListIsEqualOnlyToItself() {
        val items = listOf(Item("1", Kind.LIVE, "A", null, "http://x/1", null, "G"), Item("2", Kind.MOVIE, "B", 2020, "http://x/2", null, "G"))
        val a = IdentityList.of(items)
        val b = IdentityList.of(items.toList())
        assertTrue(a == a)
        assertFalse(a == b)
        assertFalse(a.equals(items))
        assertEquals(items, a.toList())
        assertEquals("B", a[1].title)
        assertEquals(2, a.size)
        assertTrue(IdentityList.of(a) === a)
        assertTrue(a is RandomAccess)
    }

    @Test fun emptyListIsNotWrapped() {
        val e = emptyList<Item>()
        assertTrue(IdentityList.of(e) === e)
    }

    @Test fun rowsNotShownWithTheNewListGetAFreshState() {
        val used = mapOf("0|newm" to 2, "0|news" to 1, "4|Films" to 1)
        assertEquals(listOf("0|news", "4|Films", "2|resume"), ReloadMemLogic.staleRows(used, listOf("0|newm", "0|news", "4|Films", "2|resume"), 2))
        assertEquals(emptyList<String>(), ReloadMemLogic.staleRows(used, listOf("0|newm"), 2))
    }

    @Test fun closuresKeptByScreensReadTheCurrentList() {
        val main = java.io.File("src/main/java/com/ipvio/stream/MainActivity.kt").readText()
        assertTrue(main.contains("Sources.alternatives(item, PlaylistStore.channels)"))
        assertTrue(main.contains("val liveAll = liveAllNow"))
        assertTrue(main.contains("RowStates.renewUnused()"))
        val home = java.io.File("src/main/java/com/ipvio/stream/HomeScreen.kt").readText()
        assertTrue(home.contains("rowMoviesNow by rememberUpdatedState(rowMovies)"))
        val mem = java.io.File("src/main/java/com/ipvio/stream/Mem.kt").readText()
        assertTrue(mem.contains("LiveBundleLogic.clear()") && mem.contains("LiveGenre.clear()"))
    }

    @Test fun homeScrollStatesStartNewOnlyWhenNoHomeScreenIsComposed() {
        assertTrue(ReloadMemLogic.renewScreenStates(0))
        assertFalse(ReloadMemLogic.renewScreenStates(1))
    }
}
