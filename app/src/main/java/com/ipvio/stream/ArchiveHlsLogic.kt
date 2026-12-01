package com.ipvio.stream

/**
 * B-042: archive (Xtream timeshift) as HLS. The provider's fresh archive is pieced together: the timestamps start again
 * in every piece, but the playlist has no #EXT-X-DISCONTINUITY tag, so the player stalls at the first jump. The
 * playlist gets the tag before every piece; then the player aligns each piece on its own. Measured on 1 Dec 2026 with
 * the maintainer's Xtream account. Pure logic, no Android imports.
 */
object ArchiveHlsLogic {
    private const val TAG = "#EXT-X-DISCONTINUITY"

    /** Largest playlist accepted (a day of one-minute pieces is far below); a larger answer is refused as a load error. */
    const val MAX_BYTES = 2 * 1024 * 1024

    /** HLS playlist of an Xtream archive (…/timeshift/…/ID.m3u8, query allowed). */
    fun isArchivePlaylist(url: String): Boolean {
        val path = url.substringBefore('?').lowercase()
        return path.contains("/timeshift/") && path.endsWith(".m3u8")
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
