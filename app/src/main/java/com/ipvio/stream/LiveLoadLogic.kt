package com.ipvio.stream

/**
 * T-083 (maintainer, 7 Dec 2026): Live TV must not block the screen with a large channel list. Genre rows and the
 * quality bundling of big lists are computed in the background; the screen shows what is ready. Pure rules, no Android.
 */
object LiveLoadLogic {
    /** Lists with at least this many channels are bundled in the background (smaller ones take a few milliseconds). */
    const val BUNDLE_BACKGROUND_MIN = 2000

    /** Delay of the background preparation after a list change, so the first screen is drawn first. */
    const val PREPARE_DELAY_MS = 2500L

    fun bundleInBackground(size: Int): Boolean = size >= BUNDLE_BACKGROUND_MIN

    /** The channel column waits for the bundled list (instead of showing the unbundled one that would jump). */
    fun waitForBundle(bundleOn: Boolean, size: Int, ready: Boolean): Boolean = bundleOn && bundleInBackground(size) && !ready
}
