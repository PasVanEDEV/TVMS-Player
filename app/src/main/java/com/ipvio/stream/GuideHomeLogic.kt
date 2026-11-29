package com.ipvio.stream

/**
 * B-034: with "TV guide" as start page the guide is the home screen (maintainer, 29 Nov 2026: Back should lead to the TV
 * guide, not to Live TV). The guide opens over the Live TV area ([SettingsLogic.resolveStartTab]).
 * - Back while watching a live channel (nothing else open) opens the guide again instead of leaving the player.
 * - Back at the end of the guide's own steps (show → channel → category → close) leaves the player to the area below,
 *   so Back never loops between the guide and the full picture.
 * - Back in the menu on another area, and the Home button, go to the area below the guide and open the guide.
 * - Back in the menu on that area itself closes the app as before.
 */
object GuideHomeLogic {
    fun active(startTab: Int): Boolean = startTab == SettingsLogic.START_GUIDE

    /** The area that acts as "Start" for Back and the Home button. */
    fun base(startTab: Int, order: List<Int>, hidden: List<Int>): Int =
        if (active(startTab)) SettingsLogic.resolveStartTab(startTab, order, hidden) else MenuLogic.homeTab(order, hidden)

    /** Back while a live channel plays full screen with nothing open: open the guide (true) or leave the player (false). */
    fun playerBackOpensGuide(startTab: Int, live: Boolean, archive: Boolean): Boolean = active(startTab) && live && !archive

    /** The guide was closed by Back: also leave the player (true) or show the full picture (false, as before). */
    fun guideCloseLeavesPlayer(startTab: Int, live: Boolean): Boolean = active(startTab) && live
}
