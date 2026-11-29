package com.ipvio.stream

/**
 * B-038 (maintainer, 29 Nov 2026): a subscription with one connection drops the stream ("Connection lost – retrying") when
 * the app downloads the playlist (about 81 MB, a second connection) while something plays. Unexplained downloads happened
 * outside the 04:00 plan, so every download now notes what started it, and an automatic one waits until playback stops.
 */
object PlaylistGateLogic {
    /** Reasons shown in Settings > Diagnostics > Log (English, like the other diagnostics lines). */
    const val USER = "started by you"
    const val STARTUP = "app start, plan due"
    const val BACKGROUND = "background job, plan due"
    const val OTHER_PLAN = "own plan of another playlist"

    fun automatic(reason: String): Boolean = reason != USER

    /**
     * An automatic download waits (or stops and restarts later) while something plays on a one-connection subscription,
     * as long as a list is already on screen. Downloads the user starts always run; so does the very first load.
     */
    fun pause(reason: String, playing: Boolean, maxConnections: Int, listOnScreen: Boolean): Boolean =
        automatic(reason) && playing && maxConnections == 1 && listOnScreen

    /** Check for playback this often while waiting. */
    const val WAIT_STEP_MS = 5_000L
}
