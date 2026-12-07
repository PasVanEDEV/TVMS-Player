package com.ipvio.stream

import android.os.Handler
import android.os.Looper
import java.util.concurrent.atomic.AtomicBoolean

/**
 * T-083: watches the main thread. A background thread asks it every [UiWatchLogic.CHECK_MS] to answer; when it does not,
 * the stack is taken once after [UiWatchLogic.SAMPLE_MS], and when the block ends after more than
 * [UiWatchLogic.REPORT_MS] one line goes to the diagnostics log ("Screen blocked 5.8 s in LiveGenre.compute").
 * The log lives in memory only: a block that ends in an Android "not responding" close is not reported.
 */
object UiWatch {
    @Volatile private var started = false

    fun start() {
        if (started) return
        started = true
        val main = Looper.getMainLooper()
        val handler = Handler(main)
        Thread({
            val reported = ArrayDeque<Long>()
            while (true) {
                try {
                    val sent = System.currentTimeMillis()
                    val answered = AtomicBoolean(false)
                    handler.post { answered.set(true) }
                    Thread.sleep(UiWatchLogic.CHECK_MS)
                    if (answered.get()) continue
                    var place: String? = null
                    while (!answered.get()) {
                        if (place == null && System.currentTimeMillis() - sent >= UiWatchLogic.SAMPLE_MS)
                            place = UiWatchLogic.place(main.thread.stackTrace.map { it.className to it.methodName }) ?: ""
                        Thread.sleep(50)
                    }
                    val ms = System.currentTimeMillis() - sent
                    val now = System.currentTimeMillis()
                    while (reported.isNotEmpty() && now - reported.first() > 3_600_000L) reported.removeFirst()
                    if (UiWatchLogic.shouldReport(ms, reported.size)) {
                        reported.addLast(now)
                        Diag.note(UiWatchLogic.line(ms, place?.ifEmpty { null }))
                    }
                } catch (_: InterruptedException) {
                    return@Thread
                } catch (_: Throwable) {
                    // never let the watch thread take the app down
                }
            }
        }, "UiWatch").apply { isDaemon = true; priority = Thread.MIN_PRIORITY }.start()
    }
}
