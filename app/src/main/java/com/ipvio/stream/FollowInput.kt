package com.ipvio.stream

import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.InputStream
import java.nio.charset.Charset

/**
 * B-054: a file that one thread writes (the playlist download) while another thread reads it (the parse during the
 * download). The writer reports how many bytes are on disk. Only one write session is allowed: a second one (retry,
 * restart from the beginning, switch to the provider's API) or any failure makes the file unusable for the reader.
 * Plain Java, no Android: testable.
 */
class GrowingFile {
    /** Bytes of the file that are on disk and may be read. */
    @Volatile var written = 0L
        private set
    @Volatile var state = WAITING
        private set
    /** Charset of the list, known when writing begins. */
    @Volatile var charset: Charset = Charsets.UTF_8
        private set
    /** Number of write sessions; more than one means the reader saw an earlier attempt. */
    @Volatile var sessions = 0
        private set

    /** Writing begins; [onDisk] bytes are already in the file (a resumed download), [cs] is the list's charset. */
    @Synchronized fun begin(onDisk: Long, cs: Charset) {
        sessions++
        if (sessions > 1 || state != WAITING) { state = FAILED; return }
        charset = cs
        written = onDisk
        state = OPEN
    }

    /** [onDisk] bytes are now on disk (flushed). */
    fun grow(onDisk: Long) {
        if (state == OPEN && onDisk > written) written = onDisk
    }

    /** The file is complete with [total] bytes. */
    @Synchronized fun done(total: Long) {
        if (state == OPEN) { written = total; state = DONE }
    }

    /** The write failed or was cut off: the reader stops and its result is not used. */
    @Synchronized fun fail() { state = FAILED }

    /** No more writing will come: a file that is not complete by now never will be. */
    @Synchronized fun close() { if (state != DONE) state = FAILED }

    companion object {
        const val WAITING = 0
        const val OPEN = 1
        const val DONE = 2
        const val FAILED = 3
    }
}

/**
 * Reads [file] while it grows ([GrowingFile]): waits for more bytes, ends at the end of a complete file and throws an
 * [IOException] when the write failed or [stop] says so. Never reads beyond the bytes reported as on disk.
 */
class FollowInput(
    private val g: GrowingFile,
    private val file: File,
    private val stop: () -> Boolean,
    private val pollMs: Long = 50,
) : InputStream() {
    private var ins: FileInputStream? = null

    /** Bytes read so far. */
    @Volatile var position = 0L
        private set

    override fun read(): Int {
        val b = ByteArray(1)
        val n = read(b, 0, 1)
        return if (n < 0) -1 else b[0].toInt() and 0xFF
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        if (len == 0) return 0
        while (true) {
            if (stop()) throw IOException("stopped")
            val st = g.state
            if (st == GrowingFile.FAILED) throw IOException("write failed")
            if (st != GrowingFile.WAITING) {
                val avail = g.written - position
                if (avail > 0) {
                    val s = ins ?: FileInputStream(file).also { ins = it }
                    val n = s.read(b, off, minOf(len.toLong(), avail).toInt())
                    if (n > 0) { position += n; return n }
                    // Fewer bytes on disk than reported: the file was cut, so what was read is not usable
                    throw IOException("file shorter than reported")
                }
                if (st == GrowingFile.DONE) return -1
            }
            Thread.sleep(pollMs)
        }
    }

    override fun close() {
        ins?.close()
        ins = null
    }
}
