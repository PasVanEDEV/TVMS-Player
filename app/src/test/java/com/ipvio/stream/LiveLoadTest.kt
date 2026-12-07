package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.concurrent.Callable
import java.util.concurrent.Executors

/** T-083: Live TV does not compute genres or big bundles on the main thread; the "Screen blocked" diagnostics line. */
class LiveLoadTest {
    private fun ch(n: Int, g: String = "UK| NEWS", t: String = "Channel $n HD") = Item("c$n", Kind.LIVE, t, null, "http://x/$n", null, g)
    private fun src(name: String) = listOf("src/main/java/com/ipvio/stream/$name", "app/src/main/java/com/ipvio/stream/$name").map(::File).first { it.exists() }.readText()

    @Test fun bigListsAreBundledInTheBackground() {
        assertFalse(LiveLoadLogic.bundleInBackground(1999))
        assertTrue(LiveLoadLogic.bundleInBackground(2000))
        assertTrue(LiveLoadLogic.waitForBundle(bundleOn = true, size = 68_405, ready = false))
        assertFalse(LiveLoadLogic.waitForBundle(bundleOn = true, size = 68_405, ready = true))
        assertFalse(LiveLoadLogic.waitForBundle(bundleOn = false, size = 68_405, ready = false))
        assertFalse(LiveLoadLogic.waitForBundle(bundleOn = true, size = 40, ready = false))
    }

    @Test fun genreCacheIsReadWithoutComputing() {
        val live = List(50) { ch(it) }
        LiveGenre.clear()
        assertNull(LiveGenre.cached(live))
        val r = LiveGenre.split(live)
        assertSame(r, LiveGenre.cached(live))
        assertNull(LiveGenre.cached(ArrayList(live)))   // another list object with the same channels
        LiveGenre.clear()
    }

    @Test fun parallelBundlingGivesOneResultObject() {
        val live = List(400) { ch(it, t = "Channel ${it / 2} " + if (it % 2 == 0) "HD" else "FHD") }
        LiveBundleLogic.clear()
        assertNull(LiveBundleLogic.cached(live))
        val pool = Executors.newFixedThreadPool(4)
        val results = pool.invokeAll(List(4) { Callable { LiveBundleLogic.bundle(live) } }).map { it.get() }
        pool.shutdown()
        val kept = LiveBundleLogic.cached(live)
        assertSame(kept, LiveBundleLogic.bundle(live))
        for (r in results) assertEquals(kept!!.list.map { it.id }, r.list.map { it.id })
        LiveBundleLogic.clear()
    }

    @Test fun onePreparedLiveListPerPlaylist() {
        val all = listOf(ch(1), Item("m1", Kind.MOVIE, "M", 2020, "http://x/m", null, "G"), ch(2))
        val a = LivePrep.liveOf(all)
        assertEquals(listOf("c1", "c2"), a.map { it.id })
        assertSame(a, LivePrep.liveOf(all))
        val b = LivePrep.liveOf(ArrayList(all))
        assertFalse(a === b)
    }

    @Test fun liveTabNoLongerComputesOnTheMainThread() {
        val tab = src("LiveTab.kt")
        assertFalse(tab.contains("remember(live) { LiveGenre.split(live) }"))
        assertFalse(tab.contains("remember(rawList, bundleOn) { if (bundleOn) LiveBundleLogic.bundle(rawList) else null }"))
        assertTrue(tab.contains("LiveGenre.cached(live) ?: kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default)"))
        val bundle = src("LiveBundle.kt")
        assertFalse(bundle.contains("@Synchronized\n    fun bundle("))
        val main = src("MainActivity.kt")
        assertTrue(main.contains("LivePrep.prepare(liveAll)"))
        assertTrue(main.contains("UiWatch.start()"))
        assertTrue(src("PlaylistStore.kt").contains("private suspend fun freeForReload(c: Context) = withContext(Dispatchers.Default)"))
    }

    @Test fun blockedScreenPlaceIsTheFirstAppFrame() {
        val frames = listOf(
            "java.util.regex.Matcher" to "find",
            "com.ipvio.stream.UiWatch" to "start",
            "com.ipvio.stream.LiveGenre" to "matches",
            "com.ipvio.stream.LiveGenre" to "compute",
            "com.ipvio.stream.LiveTabKt" to "LiveTab"
        )
        assertEquals("LiveGenre.matches", UiWatchLogic.place(frames))
        assertEquals("HomeScreenKt.HomeScreen", UiWatchLogic.place(listOf("com.ipvio.stream.HomeScreenKt\$\$ExternalSyntheticLambda104" to "HomeScreen\$lambda\$361")))
        assertNull(UiWatchLogic.place(listOf("android.os.MessageQueue" to "nativePollOnce")))
    }

    @Test fun blockedScreenLine() {
        assertEquals("Screen blocked 5.8 s in LiveGenre.compute", UiWatchLogic.line(5_812, "LiveGenre.compute"))
        assertEquals("Screen blocked 2.0 s (outside the app's code)", UiWatchLogic.line(2_049, null))
        assertFalse(UiWatchLogic.shouldReport(1_999, 0))
        assertTrue(UiWatchLogic.shouldReport(2_000, 5))
        assertFalse(UiWatchLogic.shouldReport(9_000, UiWatchLogic.MAX_PER_HOUR))
    }

    @Test fun bundleTextsAreTranslatedInEveryLanguage() {
        val keys = DictLiveBundle.trim().lines().map { it.substringBefore('¦') }
        for (line in DictLiveBundle.trim().lines()) assertEquals(line, 9, line.split('¦').filter { it.isNotBlank() }.size)
        for ((code, block) in mapOf("nl" to DictLiveBundleNl, "ar" to DictLiveBundleAr, "pl" to DictLiveBundlePl, "zh" to DictLiveBundleZh, "pt" to DictLiveBundlePt)) {
            assertEquals(code, keys, block.trim().lines().map { it.substringBefore('¦') })
            for (line in block.trim().lines()) assertEquals(line, 2, line.split('¦').filter { it.isNotBlank() }.size)
        }
        assertTrue(src("LiveTab.kt").contains(keys[0]) && src("LiveTab.kt").contains(keys[1]))
    }
}
