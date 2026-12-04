package com.ipvio.stream

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean

/** B-054: reading a file while another thread writes it. */
class FollowInputTest {
    private fun tmp(): File = File.createTempFile("follow", ".part").also { it.deleteOnExit() }

    /** Writes [data] in pieces on its own thread, reporting each flushed piece, then [end]. */
    private fun writer(f: File, g: GrowingFile, data: ByteArray, piece: Int, end: (GrowingFile) -> Unit): Thread = Thread {
        FileOutputStream(f).use { out ->
            g.begin(0L, Charsets.UTF_8)
            var i = 0
            while (i < data.size) {
                val k = minOf(piece, data.size - i)
                out.write(data, i, k); out.flush()
                i += k
                g.grow(i.toLong())
                Thread.sleep(2)
            }
        }
        end(g)
    }.also { it.start() }

    @Test fun readsTheWholeFileWhileItGrows() {
        val f = tmp(); val g = GrowingFile()
        val data = ByteArray(300_000) { (it % 251).toByte() }
        val w = writer(f, g, data, 7_000) { it.done(data.size.toLong()) }
        val got = FollowInput(g, f, { false }, pollMs = 1).use { it.readBytes() }
        w.join()
        assertArrayEquals(data, got)
        assertEquals(GrowingFile.DONE, g.state)
    }

    @Test fun waitsForWritingToBegin() {
        val f = tmp(); val g = GrowingFile()
        val data = "#EXTM3U\n".toByteArray()
        val t = Thread { Thread.sleep(100); writer(f, g, data, 100) { it.done(data.size.toLong()) }.join() }.also { it.start() }
        val got = FollowInput(g, f, { false }, pollMs = 1).use { it.readBytes() }
        t.join()
        assertEquals("#EXTM3U\n", String(got))
    }

    @Test fun aFailedWriteStopsTheReader() {
        val f = tmp(); val g = GrowingFile()
        val w = writer(f, g, ByteArray(50_000), 5_000) { it.fail() }
        try {
            FollowInput(g, f, { false }, pollMs = 1).use { it.readBytes() }
            fail("expected an IOException")
        } catch (e: IOException) {
            assertEquals("write failed", e.message)
        }
        w.join()
    }

    @Test fun closeWithoutCompletionFailsAndAWaitingReaderStops() {
        val f = tmp(); val g = GrowingFile()
        val t = Thread { Thread.sleep(50); g.close() }.also { it.start() }
        try {
            FollowInput(g, f, { false }, pollMs = 1).use { it.read() }
            fail("expected an IOException")
        } catch (e: IOException) {
            assertEquals(GrowingFile.FAILED, g.state)
        }
        t.join()
    }

    @Test fun stopEndsTheReader() {
        val f = tmp(); val g = GrowingFile()
        g.begin(0L, Charsets.UTF_8)
        val stop = AtomicBoolean(false)
        val t = Thread { Thread.sleep(50); stop.set(true) }.also { it.start() }
        try {
            FollowInput(g, f, { stop.get() }, pollMs = 1).use { it.read() }
            fail("expected an IOException")
        } catch (e: IOException) {
            assertEquals("stopped", e.message)
        }
        t.join()
    }

    @Test fun aSecondWriteSessionMakesTheFileUnusable() {
        val g = GrowingFile()
        g.begin(0L, Charsets.UTF_8)
        g.fail()
        g.begin(0L, Charsets.UTF_8)
        assertEquals(GrowingFile.FAILED, g.state)
        assertEquals(2, g.sessions)
        g.done(10)
        assertEquals(GrowingFile.FAILED, g.state)
    }

    @Test fun aResumedFileIsReadFromTheStart() {
        val f = tmp(); val g = GrowingFile()
        f.writeBytes("abc".toByteArray())
        g.begin(3L, Charsets.ISO_8859_1)
        FileOutputStream(f, true).use { it.write("def".toByteArray()) }
        g.grow(6); g.done(6)
        assertEquals(Charsets.ISO_8859_1, g.charset)
        assertEquals("abcdef", FollowInput(g, f, { false }, pollMs = 1).use { String(it.readBytes()) })
    }

    @Test fun neverReadsBeyondTheReportedBytes() {
        val f = tmp(); val g = GrowingFile()
        f.writeBytes(ByteArray(100))
        g.begin(40L, Charsets.UTF_8)
        val inp = FollowInput(g, f, { false }, pollMs = 1)
        val buf = ByteArray(100)
        assertEquals(40, inp.read(buf, 0, 100))
        assertEquals(40L, inp.position)
        g.done(100)
        assertEquals(60, inp.read(buf, 0, 100))
        assertEquals(-1, inp.read(buf, 0, 100))
        inp.close()
    }

    @Test fun aCutFileIsNotUsable() {
        val f = tmp(); val g = GrowingFile()
        f.writeBytes(ByteArray(10))
        g.begin(0L, Charsets.UTF_8)
        g.grow(50)
        val inp = FollowInput(g, f, { false }, pollMs = 1)
        val buf = ByteArray(100)
        assertEquals(10, inp.read(buf, 0, 100))
        try { inp.read(buf, 0, 100); fail("expected an IOException") } catch (e: IOException) { assertTrue(e.message!!.contains("shorter")) }
        inp.close()
    }

    @Test fun parsingWhileTheListGrowsGivesTheSameResultAsAfterwards() {
        val f = tmp(); val g = GrowingFile()
        val text = buildString {
            append("#EXTM3U\n")
            for (i in 0 until 3000) append("#EXTINF:-1 group-title=\"NL | TEST\",Channel $i\nhttp://example.invalid/live/$i.ts\n")
        }
        val data = text.toByteArray()
        val w = writer(f, g, data, 4_096) { it.done(data.size.toLong()) }
        val during = FollowInput(g, f, { false }, pollMs = 1).use { M3uParser.parseStream(it.reader(Charsets.UTF_8)) }
        w.join()
        val after = M3uParser.parseStream(text.reader())
        assertEquals(after.items.size, during.items.size)
        assertEquals(after.items.map { it.title }, during.items.map { it.title })
        assertEquals(after.counts, during.counts)
    }
}
