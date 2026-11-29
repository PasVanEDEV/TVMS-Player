package com.ipvio.stream

/**
 * B-034: with "TV guide" as start page the guide is the home screen (maintainer, 29 Nov 2026: Back should lead to the TV
 * guide, not to Live TV). The guide opens over the Live TV area ([SettingsLogic.resolveStartTab]).
 * - Back while watching a live channel (nothing else open) opens the guide again instead of leaving the player.
 * - Back at the end of the guide's own steps (show → channel → category → close) keeps the guide open and closes the app
 *   instead (with "Confirm exit": on the second press within 2.5 s). Back never leads to Live TV (maintainer, 29 Nov 2026).
 * - Back in the menu on any area, and the Home button, go to the area below the guide and open the guide.
 * - Left from the guide's categories leaves the guide to the menu on the left (the way to Movies, Series, Settings).
 */
object GuideHomeLogic {
    fun active(startTab: Int): Boolean = startTab == SettingsLogic.START_GUIDE

    /** The area that acts as "Start" for Back and the Home button. */
    fun base(startTab: Int, order: List<Int>, hidden: List<Int>): Int =
        if (active(startTab)) SettingsLogic.resolveStartTab(startTab, order, hidden) else MenuLogic.homeTab(order, hidden)

    /** Back while a live channel plays full screen with nothing open: open the guide (true) or leave the player (false). */
    fun playerBackOpensGuide(startTab: Int, live: Boolean, archive: Boolean): Boolean = active(startTab) && live && !archive

    /** The guide was closed by Back: keep it open and treat the press as "exit the app" (true) or show the full picture (false, as before). */
    fun guideCloseExits(startTab: Int, live: Boolean): Boolean = active(startTab) && live

    /** Left out of the guide's categories: to the menu on the left (true) or the full picture (false, as before). */
    fun leftOpensMenu(startTab: Int, live: Boolean): Boolean = active(startTab) && live

    /** Back in the menu: open the guide (true) or the normal rule ("Start", then exit). */
    fun menuBackOpensGuide(startTab: Int): Boolean = active(startTab)

    /** "Confirm exit": the second Back within [EXIT_WINDOW_MS] closes the app; without the setting the first one does. */
    fun exitNow(confirm: Boolean, nowMs: Long, lastBackMs: Long): Boolean = !confirm || nowMs - lastBackMs < EXIT_WINDOW_MS

    const val EXIT_WINDOW_MS = 2500L

    /** B-034: start page when nothing is stored yet (new install or after "Reset"): the TV guide. */
    const val DEFAULT_START = SettingsLogic.START_GUIDE
}
