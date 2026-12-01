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
class ArchiveHlsDataSource(private val inner: DataSource) : DataSource {
    private var data: ByteArray? = null
    private var pos = 0
    private var uri: Uri? = null

    override fun addTransferListener(transferListener: TransferListener) = inner.addTransferListener(transferListener)

    override fun open(dataSpec: DataSpec): Long {
        data = null
        if (!ArchiveHlsLogic.isArchivePlaylist(dataSpec.uri.toString())) return inner.open(dataSpec)
        inner.open(dataSpec)
        val out = ByteArrayOutputStream()
        val tmp = ByteArray(16 * 1024)
        try {
            while (true) {
                val n = inner.read(tmp, 0, tmp.size)
                if (n == C.RESULT_END_OF_INPUT) break
                out.write(tmp, 0, n)
                if (out.size() > ArchiveHlsLogic.MAX_BYTES) throw java.io.IOException("Archive playlist too large")
            }
            uri = inner.uri ?: dataSpec.uri
        } finally {
            inner.close()
        }
        val bytes = ArchiveHlsLogic.addDiscontinuities(out.toString("UTF-8")).toByteArray(Charsets.UTF_8)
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

    class Factory(private val inner: DataSource.Factory) : DataSource.Factory {
        override fun createDataSource(): DataSource = ArchiveHlsDataSource(inner.createDataSource())
    }
}
