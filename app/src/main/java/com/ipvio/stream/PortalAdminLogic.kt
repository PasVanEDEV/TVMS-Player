package com.ipvio.stream

/**
 * B-039: pure rules of the portal's management actions ([RemoteAdmin]): API keys, storage, profiles, parental PIN and
 * "Reset all". No Android: testable.
 */
object PortalAdminLogic {
    /** Form fields of the four API keys, in the order of Settings > API keys. */
    val KEY_FIELDS = listOf("tmdb", "omdb", "os", "sd")

    /** Longest key text taken from a form (the stores clean and shorten it again). */
    private const val KEY_MAX = 200

    /** A key typed in the portal: trimmed; blank (or missing) = keep the stored key (null). */
    fun typedKey(raw: String?): String? = raw?.trim()?.take(KEY_MAX)?.takeIf { it.isNotEmpty() }

    /** Which keys are stored, as JSON. The portal never gets the keys themselves back. */
    fun keysJson(stored: Map<String, Boolean>): String =
        "{" + KEY_FIELDS.joinToString(",") { "\"" + it + "\":" + (stored[it] == true) } + "}"

    /** Storage actions: "0".."3" = a cache area (Settings > Memory), plus the three history entries. */
    const val SEARCH = "search"
    const val HISTORY = "hist"
    const val RESUME = "resume"

    /** Cache area index of [k], or null when [k] is not an area. */
    fun area(k: String?, areas: Int): Int? = k?.toIntOrNull()?.takeIf { it in 0 until areas }

    fun historyKind(k: String?): String? = k?.takeIf { it == SEARCH || it == HISTORY || it == RESUME }

    /** Profile name typed in the portal: same limit as on the TV (20 characters); blank = not valid. */
    fun profileName(raw: String?): String? = raw?.trim()?.take(20)?.takeIf { it.isNotEmpty() }

    /** "Reset all" needs this exact word from the page (sent only after the second confirmation). */
    const val RESET_WORD = "RESET"

    fun resetConfirmed(v: String?): Boolean = v == RESET_WORD

    /** Results of a PIN action. */
    const val OK = "ok"
    /** The current PIN is wrong. */
    const val BAD = "bad"
    /** Too many wrong PINs: wait (see [PinGuard]). */
    const val LOCKED = "locked"
    /** The new PIN is not 4 digits. */
    const val INVALID = "invalid"

    /**
     * Outcome of setting or changing a PIN. [hasPin]: a PIN exists, so [oldOk] (the current PIN was right) is needed.
     * [waitSec] > 0: locked after too many wrong PINs. [newPin] null = remove the PIN (only the current PIN is needed).
     */
    fun pinOutcome(hasPin: Boolean, oldOk: Boolean, waitSec: Long, newPin: String?, validPin: (String) -> Boolean): String = when {
        hasPin && !oldOk -> if (waitSec > 0) LOCKED else BAD
        newPin != null && !validPin(newPin) -> INVALID
        else -> OK
    }

    /** JSON answer of a PIN check ([pinOutcome] or a profile action): result and the waiting time when locked. */
    fun pinJson(outcome: String, waitSec: Long): String =
        "{\"ok\":" + (outcome == OK) + ",\"r\":\"" + outcome + "\"" + (if (outcome == LOCKED) ",\"wait\":$waitSec" else "") + "}"
}
