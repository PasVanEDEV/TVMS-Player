package com.ipvio.stream

/** Buffer levels for slow internet (addendum 18). Level 0 = Normal, 1 = Large, 2 = Very large. */
object BufferLogic {
    /** Effective level: mode 0 (Automatic) uses the learned level, 1 Normal, 2 Large, 3 Very large. */
    fun level(mode: Int, learned: Int): Int = when (mode) { 0 -> learned.coerceIn(0, 2); 1 -> 0; 2 -> 1; else -> 2 }

    /** Only the automatic mode learns; one level per call, at most 2. */
    fun bump(mode: Int, learned: Int): Int = if (mode == 0) (learned + 1).coerceAtMost(2) else learned

    /** T-069e: clean playbacks in a row after which the automatic mode steps one level down again. */
    const val RELAX_AFTER = 5

    /** T-069e: a playback counts as clean when it ran at least this long without the stutter that raises the level. */
    const val CLEAN_MS = 120_000L

    /**
     * T-069e: (learned level, clean count) after a playback ended. Before, the learned level only grew, so after one bad evening
     * every start kept waiting 2 or 4 s longer. Now [RELAX_AFTER] clean playbacks in a row lower it by one level. Short
     * playbacks (zapping) are not counted and do not reset the count; stutter resets it ([bump] is called then).
     */
    fun afterPlayback(mode: Int, learned: Int, cleanCount: Int, clean: Boolean): IntArray {
        if (mode != 0 || learned <= 0) return intArrayOf(learned.coerceAtLeast(0), 0)
        if (!clean) return intArrayOf(learned, cleanCount)
        val n = cleanCount + 1
        return if (n >= RELAX_AFTER) intArrayOf(learned - 1, 0) else intArrayOf(learned, n)
    }

    /** T-069e: whether a playback was clean: ready at [readyAtMs] (0 = never ready), no stutter, ran at least [CLEAN_MS]. */
    fun isClean(readyAtMs: Long, endMs: Long, stutter: Boolean): Boolean = readyAtMs > 0 && !stutter && endMs - readyAtMs >= CLEAN_MS

    /**
     * Byte limit of the buffer. The time targets (20-60 s) only work if the byte limit leaves room for them: a 4K movie
     * with 40 Mbit/s is 5 MB per second, so 14 MB hold barely 3 s and the player stalls on every small network hiccup.
     * So the limit grows with the Java heap (12 %, at most 64 MB) but never drops below the planned value. -1 = no limit of our own.
     */
    fun byteLimit(planned: Int, maxHeapBytes: Long): Int {
        if (planned <= 0) return planned
        val share = minOf(maxHeapBytes / 100 * 12, 64L * 1024 * 1024)
        return maxOf(planned.toLong(), share).toInt()
    }

    /** [base] = (min ms, max ms, start ms, rebuffer ms, byte limit or -1). */
    fun scale(base: IntArray, level: Int): IntArray {
        if (level <= 0) return base
        val m = level + 1
        val bytes = if (base[4] > 0) minOf(base[4].toLong() * m, 64L * 1024 * 1024).toInt() else base[4]
        return intArrayOf(base[0] * m, base[1] * m, base[2] + 2000 * level, base[3] + 4000 * level, bytes)
    }
}
