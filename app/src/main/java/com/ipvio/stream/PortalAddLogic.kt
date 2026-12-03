package com.ipvio.stream

/**
 * TVMS (B-046): playlists added from the management portal. A playlist sent while another load runs waits in a queue
 * ([PlaylistStore.addAsync]); the portal asks for the state ("plstate") and shows waiting, loading and the result.
 * Pure, without Android: testable.
 */
object PortalAddLogic {
    /** At most this many playlists wait; more are not queued. */
    const val MAX_QUEUE = 5

    /** Outcome of a portal playlist: [host] only (never the login), [err] already translated and cleaned. */
    data class Result(val host: String, val ok: Boolean, val err: String)

    /** B-050: answer of "Use", "Remove" and "Reload" while the TV loads a playlist (the action was not done). */
    const val BUSY = "{\"ok\":false,\"busy\":true}"

    /**
     * B-050: while a load runs ([loading]) switching, removing and reloading do nothing on the TV, so the portal must say
     * "busy". "Use" on the list that is already the main list needs nothing and is never busy.
     */
    fun refuse(loading: Boolean, useOnActive: Boolean = false): Boolean = loading && !useOnActive

    /** Adds [url] at the end, unless it already waits or the queue is full. */
    fun enqueue(queue: List<String>, url: String): List<String> =
        if (url.isBlank() || url in queue || queue.size >= MAX_QUEUE) queue else queue + url

    private val CRED_PARAM = Regex("(?i)\\b(username|password|user|pass|mac)=[^&\\s]*")
    private val CRED_USERINFO = Regex("://[^/@\\s]+@")

    /** An error text for the portal: no user name, password or MAC from an address, at most 300 characters. */
    fun clean(err: String): String =
        err.replace(CRED_PARAM) { it.groupValues[1] + "=***" }.replace(CRED_USERINFO, "://***@").trim().take(300)

    /**
     * JSON for the action "plstate": [busy] = a playlist load runs on the TV (also one not started from the portal),
     * [running] = host of the portal playlist being loaded, [waiting] = hosts in the queue, [last] = last outcome.
     */
    fun stateJson(busy: Boolean, running: String?, waiting: List<String>, last: Result?): String =
        "{\"busy\":" + busy + ",\"run\":" + RemoteLogic.q(running.orEmpty()) + ",\"q\":" + RemoteLogic.arr(waiting.map { RemoteLogic.q(it) }) +
            ",\"last\":" + (last?.let { "{\"h\":" + RemoteLogic.q(it.host) + ",\"ok\":" + it.ok + ",\"err\":" + RemoteLogic.q(it.err) + "}" } ?: "null") + "}"
}
