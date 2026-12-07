package com.ipvio.stream

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.snapshots.Snapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** T-084: a state object created on another thread after a snapshot was taken cannot be read in that snapshot. */
class StartStatesTest {
    private class Holder { val version = mutableIntStateOf(0) }

    @Test fun stateCreatedAfterTheSnapshotOnAnotherThreadCannotBeRead() {
        val snap = Snapshot.takeSnapshot()
        try {
            var h: Holder? = null
            val t = Thread { h = Holder() }; t.start(); t.join()
            val err = runCatching { snap.enter { h!!.version.intValue } }.exceptionOrNull()
            assertTrue(err is IllegalStateException && err.message.orEmpty().contains("created after the snapshot was taken"))
        } finally { snap.dispose() }
    }

    @Test fun stateCreatedBeforeTheSnapshotCanBeRead() {
        val h = Holder()
        val snap = Snapshot.takeSnapshot()
        try { assertEquals(0, snap.enter { h.version.intValue }) } finally { snap.dispose() }
    }

    private val dir = listOf("src/main/java/com/ipvio/stream", "app/src/main/java/com/ipvio/stream").map(::File).first { it.isDirectory }
    private fun src(name: String) = File(dir, name).readText()

    /** Objects (top level) that declare a Compose state field. */
    private fun stateObjects(): Set<String> {
        val decl = Regex("""^(?:internal |private )?object (\w+)[^\n]*\{""", RegexOption.MULTILINE)
        val top = Regex("""^(?:internal |private )?(?:object|class|fun|val|var|data class|enum class|interface|sealed|abstract|open|@) """, RegexOption.MULTILINE)
        val state = Regex("""(?:by|=) mutable\w*StateOf""")
        val out = HashSet<String>()
        for (f in dir.listFiles()!!.filter { it.name.endsWith(".kt") }) {
            val t = f.readText()
            for (m in decl.findAll(t)) {
                val rest = t.substring(m.range.last + 1)
                val end = top.find(rest)?.range?.first ?: rest.length
                if (state.containsMatchIn(rest.substring(0, end))) out += m.groupValues[1]
            }
        }
        return out
    }

    @Test fun everyStateObjectOfTheCoreAndThePortalIsCreatedAtTheStart() {
        val listed = src("StartStates.kt").substringAfter("listOf<Any>(").substringBefore(")").split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        val background = listOf("PlaylistStore.kt", "PlaylistDownload.kt", "RemoteHub.kt", "RemoteMore.kt", "RemotePortal.kt", "PhoneImport.kt").map(::src)
        val needed = stateObjects().filter { o -> background.any { Regex("""\b$o\.""").containsMatchIn(it) } }.toSet()
        assertTrue("IgnoredGroups" in needed && "PlaylistStore" in needed)
        assertEquals("missing in StartStates", emptySet<String>(), needed - listed)
    }

    @Test fun touchedBeforeAnyBackgroundThreadAndTheFirstComposition() {
        val create = src("MainActivity.kt").substringAfter("override fun onCreate(").substringBefore("setContent {")
        val at = create.indexOf("StartStates.touch()")
        assertTrue(at > 0)
        for (later in listOf("UiWatch.start()", "RemoteHub.start(this)", "PlaylistStore.preread(", "Updater.apply(", "Lang.prewarm()"))
            assertTrue(later, create.indexOf(later) > at)
    }
}
