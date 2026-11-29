package com.ipvio.stream

/**
 * B-035 (navigation speed on the Google TV Streamer, measured 29 Nov 2026): the Live TV background (color glow of the
 * highlighted channel, two gradients) was a full-screen offscreen layer with five full-screen passes and a 700 ms fade
 * after every step; 31 % of the frames were late, mostly drawing time on the graphics chip. Now the glow is rendered once
 * per color into a small picture that is stretched over the screen (one pass), fades are short and skipped while a key
 * is held or a fade still runs.
 */
object LiveBackdropLogic {
    /** Size of the rendered glow; it is smooth, so a third of 1920 × 1080 stretched looks the same. */
    const val W = 640
    const val H = 360
    /** The glow was laid out in pixels of a 1920 × 1080 screen; the picture uses the same layout at this scale. */
    const val SCALE = W / 1920f

    /** Background fade when the highlighted channel changes (before: 700 ms). */
    const val FADE_MS = 250
    /** "What is on now" panel fade (before: 400 ms). */
    const val PANEL_FADE_MS = 200
    /** Rendered glows kept (each about 0.9 MB). */
    const val CACHE = 6

    /** No fade: animations off, a key is held, or a fade of the previous channel is still running (no stacked fades). */
    fun instant(motion: Int, keyHeld: Boolean, layersOnScreen: Int): Boolean = motion == 0 || keyHeld || layersOnScreen > 1

    /** Time between two steps of a held Up/Down key: devices with much memory step faster (before: 110 ms everywhere). */
    fun holdStepMs(memoryTier: Int, weakChosen: Boolean): Long = if (memoryTier >= 2 && !weakChosen) 70L else 110L

    /** Progress badge: shown numbers are refreshed at most this often, not on every batch of titles. */
    const val BADGE_REFRESH_MS = 1000L
}
