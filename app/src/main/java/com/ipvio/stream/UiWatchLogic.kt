package com.ipvio.stream

/**
 * T-083 (maintainer, 7 Dec 2026): a diagnostics line when the screen (main thread) did not answer for a while, so a
 * freeze on the TV can be traced without a computer. Only class and method names, no addresses or titles. Pure logic.
 */
object UiWatchLogic {
    /** A block shorter than this is not reported. */
    const val REPORT_MS = 2000L

    /** How often the main thread is asked to answer. */
    const val CHECK_MS = 500L

    /** When the stack is taken: shortly after the block passed [REPORT_MS] would be too late for a short block. */
    const val SAMPLE_MS = 1000L

    /** At most this many lines per hour (a slow device must not fill the log). */
    const val MAX_PER_HOUR = 6

    private const val PKG = "com.ipvio.stream."

    /**
     * The first frame of the app's own code ([frames] = class name to method name, innermost first), as "Class.method";
     * lambdas and generated classes shortened to their outer class. Null when no app frame is in the stack.
     */
    fun place(frames: List<Pair<String, String>>): String? {
        for ((cls, m) in frames) {
            if (!cls.startsWith(PKG)) continue
            val c = cls.removePrefix(PKG).substringBefore('$')
            if (c == "UiWatch" || c == "UiWatchLogic") continue
            val method = m.substringBefore('$').ifEmpty { m }
            return "$c.$method"
        }
        return null
    }

    fun line(ms: Long, place: String?): String =
        "Screen blocked ${ms / 100 / 10.0} s" + (place?.let { " in $it" } ?: " (outside the app's code)")

    fun shouldReport(ms: Long, reportedInLastHour: Int): Boolean = ms >= REPORT_MS && reportedInLastHour < MAX_PER_HOUR
}
