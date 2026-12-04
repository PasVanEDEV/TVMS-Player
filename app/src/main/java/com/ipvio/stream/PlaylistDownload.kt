package com.ipvio.stream

import android.content.Context
import com.ipvio.stream.PlaylistStore.MSG_INCOMPLETE
import com.ipvio.stream.PlaylistStore.PausedForPlayback
import com.ipvio.stream.PlaylistStore.RAW_MAX_AGE
import com.ipvio.stream.PlaylistStore.SPACE_RESERVE
import com.ipvio.stream.PlaylistStore.UA
import com.ipvio.stream.PlaylistStore.bytesRead
import com.ipvio.stream.PlaylistStore.call
import com.ipvio.stream.PlaylistStore.cancelled
import com.ipvio.stream.PlaylistStore.checkStop
import com.ipvio.stream.PlaylistStore.client
import com.ipvio.stream.PlaylistStore.dlReason
import com.ipvio.stream.PlaylistStore.downloadDone
import com.ipvio.stream.PlaylistStore.hostOf
import com.ipvio.stream.PlaylistStore.infoFile
import com.ipvio.stream.PlaylistStore.key
import com.ipvio.stream.PlaylistStore.partFile
import com.ipvio.stream.PlaylistStore.phase
import com.ipvio.stream.PlaylistStore.prefs
import com.ipvio.stream.PlaylistStore.rawFile
import com.ipvio.stream.PlaylistStore.stalkerMoreFile
import com.ipvio.stream.PlaylistStore.times
import com.ipvio.stream.PlaylistStore.totalBytes
import com.ipvio.stream.PlaylistStore.uaFor
import com.ipvio.stream.PlaylistStore.waitForPlaybackEnd
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStreamWriter
import java.io.RandomAccessFile
import java.nio.charset.Charset
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import okhttp3.Request

/**
 * Download part of [PlaylistStore] (refactoring step U-4d, moved without a change of behaviour): fetches a playlist into
 * a file (M3U/get.php, Xtream API, Stalker portal or an uploaded file) with retries, resume, the pause during playback
 * (B-038), the fallback to the provider's API and the checks for a cut-off list. Progress and phase are written to the
 * state of [PlaylistStore], which the loading screen observes.
 */
internal object PlaylistDownload {
    /**
     * B-054: the file of the current load that is parsed while it downloads, or null. The list and API downloads report
     * to it when writing begins, how far it is on disk, and whether it completed or failed.
     */
    @Volatile var ahead: GrowingFile? = null

    /** Downloads the list into a file, with up to two retries on connection loss (resumed if the server allows it). */
    internal suspend fun downloadWithRetry(c: Context, u: String): Pair<File, Charset> {
        var last: IOException? = null
        var attempt = 0
        while (attempt < 3) {
            waitForPlaybackEnd()
            try {
                return download(c, u)
            } catch (e: PausedForPlayback) {
                // B-038: not a failure: wait for the end of playback, then start again (does not count as an attempt)
                PlaylistDiag.log("download paused", dlReason)
                continue
            } catch (e: IOException) {
                if (cancelled()) throw CancellationException("abgebrochen")
                // Why a download starts again (error kind and MB received only: the message can hold the address)
                PlaylistDiag.log("download retry", e.javaClass.simpleName + " after " + bytesRead / 1_000_000 + " MB" + if (PlaylistLogic.retryable(e)) "" else ", no retry")
                if (!PlaylistLogic.retryable(e)) throw e
                last = e
                if (attempt < 2) { phase = "Verbindung unterbrochen – neuer Versuch …"; delay(3000) }
                attempt++
            }
        }
        if (last is IncompleteDownload) throw PlaylistError(MSG_INCOMPLETE)
        throw last ?: IOException("Download")
    }

    /** The list arrived only in part. Never parsed, never stored as cache; retried like a lost connection. */
    private class IncompleteDownload : IOException("Download unvollständig")

    /** true if the size of the last list download was unknown (then [download] checks it for completeness). */
    @Volatile private var lastUnsized = false
    /** Content-Encoding of the last list download as it came over the network ("gzip", "none"), for the diagnostics. */
    @Volatile private var lastEncoding = "none"

    private fun charsetOf(name: String?): Charset = try { Charset.forName(name ?: "UTF-8") } catch (e: Exception) { Charsets.UTF_8 }

    /**
     * Downloads the list into a file – not into working memory. Returns the finished file and its charset.
     * If a fully downloaded but unparsed file exists (crash/power loss while parsing), it is used.
     */
    private fun download(c: Context, u: String): Pair<File, Charset> {
        // Uploaded file (phone page or file picker): already on the device
        if (u.startsWith("file://")) {
            val f = File(java.net.URI(u))
            if (!f.exists() || f.length() == 0L) throw PlaylistError("Die Playlist-Datei ist nicht mehr da. Bitte erneut hochladen.")
            phase = "Playlist wird gelesen …"
            return f to Charsets.UTF_8
        }
        PlaylistDiag.log("download start", dlReason + ", " + if (AppNav.playing) "while playing" else "nothing playing")
        StalkerLogic.parse(u)?.let { return downloadStalker(c, u, it) }
        val acct = XtreamLogic.fromUrl(u)
        if (acct == null) {
            // Shown on the Diagnostics page: a plain M3U address has movies and series only if the list itself has them
            Diag.note(hostOf(u) + ": M3U address (not an Xtream login), movies and series come only from the list")
            return downloadList(c, u)
        }
        // If get.php has already failed once for this login, use the API right away
        if (useApi(c, u)) { Diag.note(hostOf(u) + ": Xtream, loaded through the provider's API"); return apiOrList(c, u, acct) }
        val got = try {
            downloadList(c, u)
        } catch (e: PlaylistError) {
            return apiInstead(c, u, acct, e)
        } catch (e: IncompleteDownload) {
            // get.php was cut off: the API delivers JSON, where a cut always fails instead of looking like a short list
            return apiInstead(c, u, acct, PlaylistError(MSG_INCOMPLETE))
        }
        val head = runCatching { got.first.inputStream().use { s -> val b = ByteArray(512); val k = s.read(b); if (k > 0) String(b, 0, k, got.second) else "" } }.getOrDefault("")
        if (XtreamLogic.looksLikeM3u(head)) {
            if (!lastUnsized || !times.measure("categories") { missesCategories(acct, got.first, got.second) }) return vodViaApi(c, u, acct, got)
            // Most of the provider's live categories are missing: the list arrived only in part
            got.first.delete(); infoFile(c, u).delete()
            return apiInstead(c, u, acct, PlaylistError(MSG_INCOMPLETE))
        }
        // 200, but no list (error page, empty response): try the API
        got.first.delete(); infoFile(c, u).delete()
        return apiInstead(c, u, acct, PlaylistError("Der Server hat keine gültige Playlist geliefert."))
    }

    /**
     * Some providers deliver only live channels through get.php (for example "type=m3u" or a live-only output setting),
     * while their API has movies and series. The list then loaded without any movie or series. If the list has none and
     * the provider lists movie or series categories, the whole list is loaded through the API instead (remembered for this
     * login, like [apiInstead]). If the API fails, the get.php list is kept, so the live channels never get lost.
     */
    private fun vodViaApi(c: Context, u: String, acct: XtreamLogic.Acct, got: Pair<File, Charset>): Pair<File, Charset> {
        val host = hostOf(u)
        val groups = times.measure("vod check") { runCatching { got.first.bufferedReader(got.second).useLines { LoadLogic.vodGroups(it) } }.getOrNull() } ?: return got
        checkStop()
        val api = XtreamApi(client, uaFor(c, u))
        if (groups.movies.isNotEmpty() || groups.series.isNotEmpty()) {
            // T-067: some providers put only part of their movies or series into get.php. Most of the provider's movie or
            // series categories missing from the list: load the whole list through the API (two small requests to check).
            val vodApi = runCatching { api.vodCategoryNames(acct) }.getOrDefault(emptyList())
            val serApi = runCatching { api.seriesCategoryNames(acct) }.getOrDefault(emptyList())
            val partial = LoadLogic.missingCategories(vodApi, groups.movies) || LoadLogic.missingCategories(serApi, groups.series)
            PlaylistDiag.log("vod", "get.php movie categories ${groups.movies.size}/${vodApi.size}, series ${groups.series.size}/${serApi.size}, partial=$partial")
            if (!partial) { Diag.note("$host: Xtream list (get.php) with movies or series"); return got }
            Diag.note("$host: Xtream list (get.php) misses most movie or series categories (movies ${groups.movies.size} of ${vodApi.size}, series ${groups.series.size} of ${serApi.size}): loading through the API")
        } else {
            if (!runCatching { api.hasVodCategories(acct) }.getOrDefault(false)) {
                Diag.note("$host: Xtream list (get.php) without movies or series; the provider's API lists no movie or series categories either")
                return got
            }
            Diag.note("$host: Xtream list (get.php) without movies or series, the provider's API has them: loading through the API")
            PlaylistDiag.log("vod", "get.php has no movies or series, the provider lists them: API")
        }
        // downloadApi writes the same raw file: keep the get.php list aside until the API list is complete
        val keep = File(got.first.path + ".liveonly")
        keep.delete()
        if (!got.first.renameTo(keep)) return got
        infoFile(c, u).delete()
        return try {
            downloadApi(c, u, acct).also {
                prefs(c).edit().putBoolean(apiKey(u), true).apply()
                keep.delete()
                Diag.note("$host: loaded through the API")
            }
        } catch (e: CancellationException) {
            keep.delete()
            throw e
        } catch (e: PausedForPlayback) {
            keep.delete()
            throw e
        } catch (e: Exception) {
            PlaylistDiag.log("vod", "API failed, keeping the get.php list: " + e.javaClass.simpleName)
            Diag.note("$host: API failed (" + e.javaClass.simpleName + "), the live channels of get.php are kept")
            got.first.delete()
            if (keep.renameTo(got.first)) got else throw e
        }
    }

    internal fun apiKey(u: String) = "xt_api_" + key(u)
    private fun useApi(c: Context, u: String) = prefs(c).getBoolean(apiKey(u), false)

    /**
     * The API is the known-good path for this login. If it delivers an incomplete list (e.g. no films although the
     * provider has film categories), the marker is dropped and the complete M3U (get.php) is tried once.
     */
    private fun apiOrList(c: Context, u: String, acct: XtreamLogic.Acct): Pair<File, Charset> = try {
        downloadApi(c, u, acct)
    } catch (e: PlaylistError) {
        if (!e.incomplete) throw e
        prefs(c).edit().remove(apiKey(u)).apply()
        downloadList(c, u)
    }

    /** get.php failed: load via player_api.php and remember that for this login. If that fails too, the clearer error counts. */
    private fun apiInstead(c: Context, u: String, acct: XtreamLogic.Acct, first: PlaylistError): Pair<File, Charset> {
        checkStop()
        return try {
            val r = downloadApi(c, u, acct)
            prefs(c).edit().putBoolean(apiKey(u), true).apply()
            r
        } catch (e: CancellationException) {
            throw e
        } catch (e: PausedForPlayback) {
            throw e
        } catch (e: PlaylistError) {
            throw if (e.message?.startsWith("Zugang abgelehnt") == true) e else first
        } catch (e: IOException) {
            throw first
        } catch (e: Exception) {
            throw first
        }
    }

    /** Build the list via the provider's API (see [XtreamApi]) and store it like a finished download. */
    private fun downloadApi(c: Context, u: String, acct: XtreamLogic.Acct): Pair<File, Charset> {
        val raw = rawFile(c, u)
        val info = infoFile(c, u)
        val part = partFile(c, u)
        val pi = LoadLogic.PartInfo.decode(runCatching { info.readText() }.getOrNull())?.takeIf { it.urlHash == key(u) }
        if (pi != null && raw.exists() && raw.length() > 0 && System.currentTimeMillis() - raw.lastModified() < RAW_MAX_AGE) {
            return raw to Charsets.UTF_8
        }
        raw.delete(); part.delete()
        bytesRead = 0L; totalBytes = -1L; downloadDone = false
        val api = XtreamApi(client, uaFor(c, u))
        api.onPhase = { phase = it }
        api.check = { checkStop() }
        // Shown bytes = written list + movies/series still in temporary files (fetched in parallel). Never goes backwards:
        // when a temporary file is appended to the list, its part moves from one counter to the other.
        val lock = Any()
        var listN = 0L
        var tempN = 0L
        fun show() { val v = listN + tempN; if (v > bytesRead) bytesRead = v }
        api.onTempBytes = { k -> synchronized(lock) { tempN += k; show() } }
        val grow = ahead
        // CountingOut sits directly on the file, so the bytes it counts are on disk (B-054)
        val counter = CountingOut(FileOutputStream(part)) { k -> synchronized(lock) { listN = k; show() }; grow?.grow(k) }
        grow?.begin(0L, Charsets.UTF_8)
        try {
            val n = OutputStreamWriter(BufferedOutputStream(counter, 1 shl 16), Charsets.UTF_8).use { w -> api.write(acct, w) }
            PlaylistDiag.log("download(api)", "entries=$n bytes=${part.length()}")
            if (n == 0) throw PlaylistError("Keine Sender in der Playlist gefunden.")
        } catch (e: Throwable) {
            grow?.fail()
            part.delete()
            throw e
        }
        info.writeText(LoadLogic.PartInfo(key(u), null, null, "UTF-8").encode())
        if (!part.renameTo(raw)) { grow?.fail(); throw IOException("Datei konnte nicht umbenannt werden") }
        grow?.done(raw.length())
        return raw to Charsets.UTF_8
    }

    /** Stalker portal: build the list via the portal's API (see [StalkerApi]). */
    private fun downloadStalker(c: Context, u: String, src: StalkerLogic.Source): Pair<File, Charset> {
        val raw = rawFile(c, u)
        val info = infoFile(c, u)
        val part = partFile(c, u)
        val pi = LoadLogic.PartInfo.decode(runCatching { info.readText() }.getOrNull())?.takeIf { it.urlHash == key(u) }
        if (pi != null && raw.exists() && raw.length() > 0 && System.currentTimeMillis() - raw.lastModified() < RAW_MAX_AGE) return raw to Charsets.UTF_8
        raw.delete(); part.delete()
        bytesRead = 0L; totalBytes = -1L; downloadDone = false
        val counter = CountingOut(FileOutputStream(part)) { bytesRead = it }
        var more: List<StalkerLogic.CatRef> = emptyList()
        try {
            OutputStreamWriter(BufferedOutputStream(counter, 1 shl 16), Charsets.UTF_8).use { w ->
                StalkerApi.write(src, w, { phase = it }, { checkStop() }) { more = it }
            }
        } catch (e: Throwable) {
            part.delete()
            throw e
        }
        info.writeText(LoadLogic.PartInfo(key(u), null, null, "UTF-8").encode())
        if (!part.renameTo(raw)) throw IOException("Datei konnte nicht umbenannt werden")
        // Only after a successful load: which categories are loaded further on opening
        runCatching { stalkerMoreFile(c, u).writeText(StalkerLogic.encodeCats(more)) }
        StalkerMore.reset()
        return raw to Charsets.UTF_8
    }

    private fun downloadList(c: Context, u: String): Pair<File, Charset> {
        val raw = rawFile(c, u)
        val info = infoFile(c, u)
        val part = partFile(c, u)
        val pi = LoadLogic.PartInfo.decode(runCatching { info.readText() }.getOrNull())?.takeIf { it.urlHash == key(u) }
        if (pi != null && raw.exists() && raw.length() > 0 && System.currentTimeMillis() - raw.lastModified() < RAW_MAX_AGE) {
            lastUnsized = false   // was checked when it was downloaded
            return raw to charsetOf(pi.charset)
        }
        raw.delete()
        lastUnsized = false
        var offset = if (pi != null && part.exists()) part.length() else 0L
        // After a power loss the last written bytes may be missing or corrupt: go back a bit
        if (offset > 0) { offset = maxOf(0L, offset - 65_536); RandomAccessFile(part, "rw").use { it.setLength(offset) } }
        val extra = if (pi != null) LoadLogic.resumeHeaders(offset, pi.etag, pi.lastModified) else emptyMap()
        if (extra.isEmpty()) offset = 0L
        val rb = Request.Builder().url(u)
            .header("User-Agent", uaFor(c, u))
            .header("Accept", "*/*")
            .header("Accept-Language", "en-US,en;q=0.9,de;q=0.8")
            .header("Connection", "keep-alive")
        extra.forEach { (k, v) -> rb.header(k, v) }
        phase = if (offset > 0) "Download wird fortgesetzt …" else "Verbindung zum Server wird aufgebaut …"
        bytesRead = offset; totalBytes = -1L; downloadDone = false
        val cl = client.newCall(rb.build())
        call = cl
        val grow = ahead
        try {
            cl.execute().use { r ->
                var append = false
                when (LoadLogic.resumeAction(r.code, r.header("Content-Range"), offset)) {
                    LoadLogic.APPEND -> append = true
                    LoadLogic.RESTART -> offset = 0L
                    else -> {
                        if (offset > 0) { part.delete(); info.delete() }   // resuming went wrong: start from the beginning on the next attempt
                        throw PlaylistError(if (r.code == 206 || r.code == 416) "Download konnte nicht fortgesetzt werden. Bitte erneut versuchen." else PlaylistLogic.httpError(r.code))
                    }
                }
                val body = r.body ?: throw PlaylistError("Der Server hat keine Daten geliefert.")
                val len = body.contentLength()
                val total = when {
                    append && len >= 0 -> offset + len
                    append -> LoadLogic.rangeTotal(r.header("Content-Range"))
                    else -> len
                }
                totalBytes = total
                if (len > 0 && c.filesDir.usableSpace < len + SPACE_RESERVE) throw PlaylistError(PlaylistLogic.NO_SPACE)
                val cs = body.contentType()?.charset(Charsets.UTF_8) ?: Charsets.UTF_8
                info.writeText(LoadLogic.PartInfo(key(u), r.header("ETag"), r.header("Last-Modified"), cs.name()).encode())
                phase = if (append) "Download wird fortgesetzt …" else "Playlist wird heruntergeladen …"
                FileOutputStream(part, append).use { fo ->
                    grow?.begin(if (append) offset else 0L, cs)
                    val out = BufferedOutputStream(fo, 1 shl 16)
                    val buf = ByteArray(1 shl 16)
                    val ins = body.byteStream()
                    var n = offset
                    var last = 0L
                    while (true) {
                        val k = ins.read(buf)
                        if (k < 0) break
                        out.write(buf, 0, k)
                        n += k
                        if (n - last >= 262_144) {
                            last = n; bytesRead = n
                            if (grow != null) { out.flush(); grow.grow(n) }   // B-054: on disk for the parse during the download
                            checkStop()
                        }
                    }
                    out.flush()
                    grow?.grow(n)
                    bytesRead = n
                }
                if (total > 0 && part.length() < total) throw IncompleteDownload()
                lastUnsized = total <= 0
                // Compression on the wire (OkHttp asks for gzip and unpacks it; the header stays on the network response)
                lastEncoding = r.networkResponse?.header("Content-Encoding") ?: "none"
            }
        } catch (e: Throwable) {
            grow?.fail()
            throw e
        } finally {
            call = null
        }
        if (part.length() == 0L) { grow?.fail(); throw PlaylistError("Der Server hat keine Daten geliefert.") }
        // Without a size the end of a cut-off download looks normal: check the end of the file
        val cut = lastUnsized && LoadLogic.tailLooksCut(tailOf(part))
        PlaylistDiag.log("download", "bytes=${part.length()} sized=${!lastUnsized} tailCut=$cut encoding=$lastEncoding")
        if (cut) {
            grow?.fail()
            part.delete(); info.delete()   // start from the beginning on the next attempt
            throw IncompleteDownload()
        }
        raw.delete()
        if (!part.renameTo(raw)) { grow?.fail(); throw IOException("Datei konnte nicht umbenannt werden") }
        grow?.done(raw.length())
        return raw to charsetOf(LoadLogic.PartInfo.decode(runCatching { info.readText() }.getOrNull())?.charset)
    }

    /** The last bytes of a file as text (only the line structure matters, so the charset does not). */
    private fun tailOf(f: File, max: Int = 4096): String = RandomAccessFile(f, "r").use { r ->
        val n = minOf(r.length(), max.toLong()).toInt()
        val b = ByteArray(n)
        r.seek(r.length() - n)
        r.readFully(b)
        String(b, Charsets.ISO_8859_1)
    }

    /**
     * Xtream list from get.php without a known size: compare its categories with the provider's live categories.
     * true = most of them are missing (list cut off). If the provider does not answer, the list is accepted.
     */
    private fun missesCategories(acct: XtreamLogic.Acct, f: File, cs: Charset): Boolean {
        val api = runCatching { XtreamApi(client, UA).liveCategoryNames(acct) }.getOrNull().orEmpty()
        if (api.size < 5) return false
        phase = "Playlist wird geprüft …"
        val found = HashSet<String>()
        var k = 0
        f.bufferedReader(cs).useLines { lines ->
            for (l in lines) {
                if (l.startsWith("#EXTINF")) LoadLogic.groupTitle(l)?.let { found.add(LoadLogic.normGroup(it)) }
                if (++k % 20_000 == 0 && cancelled()) throw CancellationException("abgebrochen")
            }
        }
        val missing = LoadLogic.missingCategories(api, found)
        PlaylistDiag.log("categories", "provider=${api.size} inList=${found.size} cut=$missing")
        return missing
    }
}
