package com.ipvio.stream

/**
 * Lines for Settings > Diagnostics > Log about playlist downloads and stream starts (29 Nov 2026). Used to check whether
 * "Connection lost – retrying" during playback lines up with a playlist download (a second connection to the provider).
 * Only counts and states: never addresses or logins.
 */
object PlaylistDiagLogic {
    /** Line for a [PlaylistDiag.log] step, or null for steps that stay in logcat only. */
    fun diagLine(step: String, msg: String): String? = when (step) {
        "download start" -> "Playlist download started ($msg)"
        "download", "download(api)" -> "Playlist download done" + (bytes(msg)?.let { " (${it / 1_000_000} MB)" } ?: "")
        "load failed" -> "Playlist load failed ($msg)"
        else -> null
    }

    fun streamLine(live: Boolean, playlistLoading: Boolean): String =
        (if (live) "Stream started (live)" else "Stream started") + (if (playlistLoading) " while the playlist loads" else "")

    private fun bytes(msg: String): Long? = Regex("""bytes=(\d+)""").find(msg)?.groupValues?.get(1)?.toLongOrNull()
}
