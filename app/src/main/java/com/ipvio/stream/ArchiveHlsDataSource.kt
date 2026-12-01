package com.ipvio.stream

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener
import java.io.ByteArrayOutputStream

/**
 * B-042: reads the HLS playlist of an archive show and hands the player the version with discontinuity tags
 * ([ArchiveHlsLogic]). Every other request goes through unchanged. The playlist's own address after a redirect is
 * reported as the URI, because the pieces are listed relative to it (with the original address the server answers 403).
 */
class ArchiveHlsDataSource(private val inner: DataSource, private val playlistSource: DataSource) : DataSource {
    private var data: ByteArray? = null
    private var pos = 0
    private var uri: Uri? = null

    override fun addTransferListener(transferListener: TransferListener) {
        inner.addTransferListener(transferListener)
        playlistSource.addTransferListener(transferListener)
    }

    override fun open(dataSpec: DataSpec): Long {
        data = null
        if (!ArchiveHlsLogic.isArchivePlaylist(dataSpec.uri.toString())) return inner.open(dataSpec)
        // the playlist through its own source with a longer read time ([ArchiveHlsLogic.PLAYLIST_READ_TIMEOUT_MS])
        val src = playlistSource
        val out = ByteArrayOutputStream()
        val tmp = ByteArray(16 * 1024)
        // Opened inside try: a failed open (timeout, 403) must close the source too, or the next request on this
        // instance fails with IllegalStateException in DefaultDataSource and every retry of the player is lost.
        try {
            src.open(dataSpec)
            while (true) {
                val n = src.read(tmp, 0, tmp.size)
                if (n == C.RESULT_END_OF_INPUT) break
                out.write(tmp, 0, n)
                if (out.size() > ArchiveHlsLogic.MAX_BYTES) throw java.io.IOException("Archive playlist too large")
            }
            uri = src.uri ?: dataSpec.uri
        } finally {
            runCatching { src.close() }
        }
        val text = ArchiveHlsLogic.withoutLastPiece(out.toString("UTF-8"))
        val bytes = ArchiveHlsLogic.addDiscontinuities(text).toByteArray(Charsets.UTF_8)
        data = bytes
        pos = 0
        return bytes.size.toLong()
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        val b = data ?: return inner.read(buffer, offset, length)
        if (length == 0) return 0
        if (pos >= b.size) return C.RESULT_END_OF_INPUT
        val n = minOf(length, b.size - pos)
        System.arraycopy(b, pos, buffer, offset, n)
        pos += n
        return n
    }

    override fun getUri(): Uri? = if (data != null) uri else inner.uri

    override fun getResponseHeaders(): Map<String, List<String>> = if (data != null) emptyMap() else inner.responseHeaders

    override fun close() {
        if (data != null) data = null else inner.close()
    }

    /** [playlist] = source for the archive playlist (longer read time); everything else goes through [inner]. */
    class Factory(private val inner: DataSource.Factory, private val playlist: DataSource.Factory = inner) : DataSource.Factory {
        override fun createDataSource(): DataSource = ArchiveHlsDataSource(inner.createDataSource(), playlist.createDataSource())
    }
}
