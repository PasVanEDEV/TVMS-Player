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
        "download", "download(api)" -> "Playlist download done" + (bytes(msg)?.let { " (${it / 1_000_000} MB" + (encoding(msg)?.let { e -> ", compressed: $e" } ?: "") + ")" } ?: "")
        "load failed" -> "Playlist load failed ($msg)"
        // Faster loading, step 0: time per load step, to see which pass over the list costs most
        "timing" -> "Playlist load times: $msg"
        "download retry" -> "Playlist download interrupted ($msg)"
        // B-054: whether the list parsed during the download was used, or why not
        "parse ahead" -> "Playlist parsed during download ($msg)"
        // B-038: an automatic download waits for, or stopped for, playback on a one-connection subscription
        "download waits" -> "Playlist download waits until playback stops ($msg)"
        "download paused" -> "Playlist download paused for playback, continues afterwards ($msg)"
        // B-056: a load that ended without a result (cancelled, or its screen was closed)
        "load cancelled" -> "Playlist load stopped before the end ($msg)"
        else -> null
    }

    /** B-056: the user quit the app with Back twice on the home screen. */
    const val CLOSED_BACK = "App closed with Back"

    /**
     * B-056: the app screen was closed. [finishing] = the app ended it itself (Back, profile switch); otherwise the system
     * closed it. [configChange] = it is only rebuilt for a display or setting change.
     */
    fun closedLine(finishing: Boolean, configChange: Boolean): String = when {
        configChange -> "App screen rebuilt for a display or setting change"
        finishing -> "App screen closed by the app"
        else -> "App screen closed by the system"
    }

    fun streamLine(live: Boolean, playlistLoading: Boolean): String =
        (if (live) "Stream started (live)" else "Stream started") + (if (playlistLoading) " while the playlist loads" else "")

    /**
     * Time per step of one playlist load (milliseconds, summed when a step runs more than once). [line] lists the steps
     * in the order they first ran, in seconds with one decimal, and the total. Thread-safe: the load runs on an IO thread,
     * the report may be read elsewhere.
     */
    class LoadTimes {
        private val ms = LinkedHashMap<String, Long>()

        @Synchronized fun clear() = ms.clear()
        @Synchronized fun add(step: String, millis: Long) { ms[step] = (ms[step] ?: 0L) + millis.coerceAtLeast(0L) }
        @Synchronized fun get(step: String): Long = ms[step] ?: 0L

        inline fun <T> measure(step: String, now: () -> Long = System::currentTimeMillis, body: () -> T): T {
            val t0 = now()
            try { return body() } finally { add(step, now() - t0) }
        }

        @Synchronized fun line(totalMs: Long): String =
            (ms.entries.map { it.key + " " + sec(it.value) } + ("total " + sec(totalMs))).joinToString(", ")

        private fun sec(v: Long): String = String.format(java.util.Locale.US, "%.1f s", v / 1000.0)
    }

    /** Compression of the download on the wire, null when none (or not logged). */
    private fun encoding(msg: String): String? = Regex("""encoding=(\S+)""").find(msg)?.groupValues?.get(1)?.takeIf { it != "none" }

    private fun bytes(msg: String): Long? = Regex("""bytes=(\d+)""").find(msg)?.groupValues?.get(1)?.toLongOrNull()
}
