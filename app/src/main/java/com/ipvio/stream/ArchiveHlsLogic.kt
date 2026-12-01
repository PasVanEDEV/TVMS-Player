package com.ipvio.stream

/**
 * B-042: archive (Xtream timeshift) as HLS. The provider's fresh archive is pieced together: the timestamps start again
 * in every piece, but the playlist has no #EXT-X-DISCONTINUITY tag, so the player stalls at the first jump. The
 * playlist gets the tag before every piece; then the player aligns each piece on its own. Measured on 1 Dec 2026 with
 * the maintainer's Xtream account. Pure logic, no Android imports.
 */
object ArchiveHlsLogic {
    private const val TAG = "#EXT-X-DISCONTINUITY"

    /**
     * B-043: read time for the archive playlist. On 1 Dec 2026 the provider's playlist sometimes took over 30 s
     * (and at other times 2-5 s); other requests keep the player's 15 s.
     */
    const val PLAYLIST_READ_TIMEOUT_MS = 45_000

    /** Largest playlist accepted (a day of one-minute pieces is far below); a larger answer is refused as a load error. */
    const val MAX_BYTES = 2 * 1024 * 1024

    /** HLS playlist of an Xtream archive (…/timeshift/…/ID.m3u8, query allowed). */
    fun isArchivePlaylist(url: String): Boolean {
        val path = url.substringBefore('?').lowercase()
        return path.contains("/timeshift/") && path.endsWith(".m3u8")
    }

    /**
     * B-043: the playlist without its last piece. The archive is asked as HLS only for a show still on air
     * ([CatchupLogic.url]); its last piece is the minute being recorded and the server answers it with 403 (measured
     * 1 Dec 2026). A new request later ([ArchivePlayLogic.onEnd]) brings it once it is complete. A playlist with one
     * piece stays as it is. With a provider whose live channels are HLS a past show also comes as HLS: it then loses
     * at most its last piece (about a minute of the end).
     */
    fun withoutLastPiece(text: String): String {
        val lines = text.lines()
        val pieces = lines.indices.filter { lines[it].startsWith("#EXTINF") }
        if (pieces.size < 2) return text
        val inf = pieces.last()
        // the piece's address is the next line that is neither a tag nor empty
        val uri = (inf + 1 until lines.size).firstOrNull { lines[it].isNotBlank() && !lines[it].startsWith("#") } ?: return text
        return lines.filterIndexed { i, _ -> i != inf && i != uri }.joinToString("\n")
    }

    /**
     * The playlist with [TAG] before every piece but the first. Pieces that already have it, master playlists and
     * texts that are not a playlist stay as they are.
     */
    fun addDiscontinuities(text: String): String {
        if (!text.trimStart().startsWith("#EXTM3U")) return text
        val lines = text.lines()
        val out = ArrayList<String>(lines.size + lines.size / 2)
        var seen = false
        for (l in lines) {
            if (l.startsWith("#EXTINF")) {
                if (seen && out.lastOrNull()?.trim() != TAG) out.add(TAG)
                seen = true
            }
            out.add(l)
        }
        return out.joinToString("\n")
    }
}
