package com.ipvio.stream

/**
 * TVMS (B-026): subscription end and connection limit of the active Xtream login. Pure logic, no Android: testable.
 */
object AccountLogic {
    /** Warn this many days before the subscription ends. */
    const val WARN_DAYS = 7

    /** Check the provider at most this often (the answer is small, but providers count requests). */
    const val CHECK_EVERY_MS = 12L * 60 * 60 * 1000

    private const val DAY = 86_400L

    /** Whole days until [exp] (epoch seconds), rounded up; 0 = ends today or ended; null = no end known. */
    fun daysLeft(exp: Long, nowSec: Long): Long? {
        if (exp <= 0) return null
        val d = exp - nowSec
        return if (d <= 0) 0 else (d + DAY - 1) / DAY
    }

    fun expired(exp: Long, nowSec: Long): Boolean = exp in 1..nowSec

    /** Day number for "warn at most once a day" (UTC days are enough for that). */
    fun dayOf(nowSec: Long): Long = nowSec / DAY

    /** Show the warning now? Within [WARN_DAYS] or ended, and not yet shown today. */
    fun shouldWarn(exp: Long, nowSec: Long, lastWarnDay: Long): Boolean {
        val left = daysLeft(exp, nowSec) ?: return false
        return left <= WARN_DAYS && lastWarnDay != dayOf(nowSec)
    }

    fun checkDue(lastCheckMs: Long, nowMs: Long): Boolean = lastCheckMs <= 0 || nowMs < lastCheckMs || nowMs - lastCheckMs >= CHECK_EVERY_MS

    /** Do [streams] streams at once fit the subscription? Unknown limit (0) = yes. */
    fun allows(maxConnections: Int, streams: Int): Boolean = maxConnections <= 0 || streams <= maxConnections

    /** Stored form: "exp|max|status|checkedAtMs". */
    fun encode(a: PortalLogic.Account, checkedAtMs: Long): String =
        a.expires.toString() + "|" + a.maxConnections + "|" + a.status.replace("|", " ") + "|" + checkedAtMs

    class Stored(val expires: Long, val maxConnections: Int, val status: String, val checkedAtMs: Long)

    fun decode(s: String?): Stored? {
        val p = s?.split('|') ?: return null
        if (p.size != 4) return null
        return Stored(p[0].toLongOrNull() ?: return null, p[1].toIntOrNull() ?: return null, p[2], p[3].toLongOrNull() ?: return null)
    }
}
