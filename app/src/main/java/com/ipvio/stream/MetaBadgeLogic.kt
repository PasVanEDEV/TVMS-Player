package com.ipvio.stream

/**
 * When the background detection badge (top right) is shown. Genre detection changes how movies and series are grouped, so
 * it shows its progress. Filling in countries only feeds the country filters and can take days on a large library (it pauses
 * while something plays or the user scrolls), so it runs silently (maintainer, 29 Nov 2026).
 */
object MetaBadgeLogic {
    /** [Classifier.phase] while countries are filled in. */
    const val PHASE_COUNTRIES = "Länder"

    fun visible(running: Boolean, total: Int, phase: String): Boolean = running && total > 0 && phase != PHASE_COUNTRIES
}
