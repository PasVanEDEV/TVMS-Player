package com.ipvio.stream

/**
 * B-034: with "TV guide" as start page the guide is the home screen (maintainer, 29 Nov 2026: Back should lead to the TV
 * guide, not to Live TV). The guide opens over the Live TV area ([SettingsLogic.resolveStartTab]).
 * - Back while watching a live channel (nothing else open) opens the guide again instead of leaving the player.
 * - Back at the end of the guide's own steps (show → channel → category → close), and Left from the guide's categories,
 *   leave the guide to the menu on the left with the focus on the start page entry (maintainer, 29 Nov 2026, B-037).
 * - Back in the menu on another area, and the Home button, go to the area below the guide and open the guide; Back in the
 *   menu on that area itself closes the app (with "Confirm exit": twice).
 * B-037: with Live TV hidden in the menu, Live TV never opens: everything that led there opens the TV guide instead.
 */
object GuideHomeLogic {
    fun active(startTab: Int): Boolean = startTab == SettingsLogic.START_GUIDE

    /** The area that acts as "Start" for Back and the Home button. */
    fun base(startTab: Int, order: List<Int>, hidden: List<Int>): Int =
        if (active(startTab)) SettingsLogic.resolveStartTab(startTab, order, hidden) else MenuLogic.homeTab(order, hidden)

    /** Back while a live channel plays full screen with nothing open: open the guide (true) or leave the player (false). */
    fun playerBackOpensGuide(startTab: Int, live: Boolean, archive: Boolean): Boolean = active(startTab) && live && !archive

    /** B-037: the guide was closed (by Back at the end of its steps or by Left): to the menu (true) or the full picture (false, as before). */
    fun guideCloseToMenu(startTab: Int, live: Boolean): Boolean = active(startTab) && live

    /**
     * B-058 (maintainer, 7 Dec 2026): with the guide as home screen, Back never closes the guide on a live channel; it stops
     * at the guide's categories. The guide is left only with Left (to the menu).
     */
    fun backKeepsGuide(startTab: Int, live: Boolean): Boolean = active(startTab) && live

    /**
     * B-058: the area where Back exits the app: "Start" (or the first visible area when Start is hidden). Without the guide
     * as home screen this is [base], as before; with it, Back on Live TV below the guide opens the guide instead of exiting.
     */
    fun exitTab(order: List<Int>, hidden: List<Int>): Int = MenuLogic.homeTab(order, hidden)

    /** Back in the menu on an area other than [exitTab]: open the guide (true) or go to [base] (false). On [exitTab] the app exits. */
    fun menuBackOpensGuide(startTab: Int): Boolean = active(startTab)

    /** B-037: Live TV is switched off in the menu. */
    fun liveOff(hidden: List<Int>): Boolean = LIVE in hidden

    /** B-037: opening this area opens the TV guide instead (Live TV switched off). */
    fun opensGuideInstead(id: Int, hidden: List<Int>): Boolean = id == LIVE && liveOff(hidden)

    /** B-037: menu entry of the chosen start page (gets the focus when the guide is left), or null when it is not in the menu. */
    fun startEntry(startTab: Int, order: List<Int>, hidden: List<Int>): Int? {
        val id = if (startTab == SettingsLogic.START_GUIDE) MenuLogic.EPG else startTab
        return id.takeIf { it in MenuLogic.visible(order, hidden) }
    }

    /** B-037: the area shown below the menu after the guide closed: the guide's base, else Live TV (if on), else unchanged. */
    fun tabAfterLive(startTab: Int, current: Int, order: List<Int>, hidden: List<Int>): Int = when {
        active(startTab) -> base(startTab, order, hidden)
        !liveOff(hidden) -> LIVE
        current == LIVE -> MenuLogic.homeTab(order, hidden)
        else -> current
    }

    private const val LIVE = 3

    /** B-034: start page when nothing is stored yet (new install or after "Reset"): the TV guide. */
    const val DEFAULT_START = SettingsLogic.START_GUIDE
}
