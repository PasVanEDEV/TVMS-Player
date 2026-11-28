package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/**
 * TVMS (B-023): hide and rename single live channels.
 *
 * Hiding uses the "ignore" store ([IgnoredGroups], key "c:LIVE|<channel id>"), so a hidden channel disappears everywhere
 * (Live TV, guide, search, multi view, home) without reloading, and it is part of every backup like the other ignore keys.
 * Renaming keeps its own store ([ChannelNames]) with the original name next to the new one: the TV guide matches channels
 * by their original name, so a renamed channel keeps its programme.
 *
 * Channel ids: M3U = hash of the stream address, Xtream = stream id. A hidden or renamed channel therefore stays so after a
 * refresh, unless the provider changes the stream address (for example new login data).
 * Pure logic, no Android: testable.
 */
object ChannelEditLogic {
    const val MAX_NAME = 60
    private const val SEP = '\u0001'

    class Rename(val id: String, val original: String, val name: String)

    /** Ignore key of a hidden live channel. */
    fun hideKey(id: String) = "c:" + Kind.LIVE.name + "|" + id

    /** One line, no separators, at most [MAX_NAME] characters. */
    fun clean(name: String): String =
        name.replace('\n', ' ').replace('\r', ' ').replace(SEP, ' ').trim().take(MAX_NAME)

    fun encode(m: Map<String, Rename>): String = m.values.joinToString("\n") { it.id + SEP + it.original + SEP + it.name }

    fun decode(s: String?): Map<String, Rename> {
        if (s.isNullOrBlank()) return emptyMap()
        val out = LinkedHashMap<String, Rename>()
        for (line in s.split('\n')) {
            val p = line.split(SEP)
            if (p.size == 3 && p[0].isNotEmpty() && p[2].isNotBlank()) out[p[0]] = Rename(p[0], p[1], p[2])
        }
        return out
    }

    /** Map after renaming channel [id]: an empty name or the original name removes the entry (back to the provider's name). */
    fun withName(m: Map<String, Rename>, id: String, currentTitle: String, name: String): Map<String, Rename> {
        val original = m[id]?.original ?: currentTitle
        val n = clean(name)
        val out = LinkedHashMap(m)
        if (n.isEmpty() || n == original) out.remove(id) else out[id] = Rename(id, original, n)
        return out
    }

    /** Live channels with their own names; everything else unchanged. */
    fun apply(list: List<Item>, m: Map<String, Rename>): List<Item> {
        if (m.isEmpty()) return list
        return list.map { i -> if (i.kind == Kind.LIVE) m[i.id]?.let { r -> i.copy(title = r.name) } ?: i else i }
    }

    /** Name from the provider, also for a renamed channel (used for TV guide matching). */
    fun originalTitle(i: Item, m: Map<String, Rename>): String = m[i.id]?.original ?: i.title
}

/** Own channel names, per profile. See [ChannelEditLogic]. */
object ChannelNames {
    private const val PREFS = "ipvio_chnames"

    @Volatile var map: Map<String, ChannelEditLogic.Rename> = emptyMap()
        private set

    /** Changes with every rename (trigger to rebuild the shown list). */
    var version by mutableIntStateOf(0)
        private set

    val isEmpty: Boolean get() = map.isEmpty()

    fun init(c: Context) {
        val m = ChannelEditLogic.decode(Profiles.sp(c, PREFS).getString("k", null))
        if (ChannelEditLogic.encode(m) != ChannelEditLogic.encode(map)) { map = m; version++ }
    }

    private fun save(c: Context, m: Map<String, ChannelEditLogic.Rename>) {
        map = m
        Profiles.sp(c, PREFS).edit().putString("k", ChannelEditLogic.encode(m)).apply()
        version++
    }

    fun rename(c: Context, item: Item, name: String) = save(c, ChannelEditLogic.withName(map, item.id, item.title, name))
    fun reset(c: Context, id: String) { if (id in map) save(c, map - id) }
    fun clear(c: Context) { if (map.isNotEmpty()) save(c, emptyMap()) }
    fun isRenamed(id: String) = id in map
    fun originalTitle(i: Item): String = ChannelEditLogic.originalTitle(i, map)
    fun apply(list: List<Item>): List<Item> = ChannelEditLogic.apply(list, map)
}
