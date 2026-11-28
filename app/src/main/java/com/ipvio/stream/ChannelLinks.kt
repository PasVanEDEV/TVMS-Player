package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/**
 * TVMS (B-027): per live channel, a TV guide channel chosen by hand and an own logo (set in the portal).
 *
 * Guide: the channel takes the programme of the chosen XMLTV channel instead of the automatic match (tvg-id or name).
 * Logo: an own picture address replaces the provider's logo everywhere (lists, guide, player, home).
 * Keyed by channel id (M3U: hash of the stream address, Xtream: stream id), like [ChannelNames]. Pure logic, no Android.
 */
object ChannelLinkLogic {
    private const val SEP = '\u0001'
    const val MAX_URL = 600
    const val MAX_GUIDE_ID = 200

    fun encode(m: Map<String, String>): String = m.entries.joinToString("\n") { it.key + SEP + it.value }

    fun decode(s: String?): Map<String, String> {
        if (s.isNullOrBlank()) return emptyMap()
        val out = LinkedHashMap<String, String>()
        for (line in s.split('\n')) {
            val p = line.split(SEP)
            if (p.size == 2 && p[0].isNotEmpty() && p[1].isNotBlank()) out[p[0]] = p[1]
        }
        return out
    }

    /** A logo address the app may load: http(s), one line, not too long. Null = not valid. */
    fun cleanLogo(url: String?): String? {
        val u = url?.trim() ?: return null
        if (u.isEmpty() || u.length > MAX_URL || u.any { it == '\n' || it == '\r' || it == SEP || it == ' ' }) return null
        val l = u.lowercase()
        return if (l.startsWith("https://") || l.startsWith("http://")) u else null
    }

    /** XMLTV channel id as stored (guide ids are compared in lower case). Null = not valid. */
    fun cleanGuide(id: String?): String? {
        val g = id?.trim()?.lowercase() ?: return null
        if (g.isEmpty() || g.length > MAX_GUIDE_ID || g.any { it == '\n' || it == '\r' || it == SEP }) return null
        return g
    }

    /** Map after setting [id] to [value]; null removes the entry (back to automatic). */
    fun with(m: Map<String, String>, id: String, value: String?): Map<String, String> {
        val out = LinkedHashMap(m)
        if (value == null) out.remove(id) else out[id] = value
        return out
    }

    /** Live channels with their own logo; everything else unchanged. */
    fun applyLogos(list: List<Item>, logos: Map<String, String>): List<Item> {
        if (logos.isEmpty()) return list
        return list.map { i -> if (i.kind == Kind.LIVE) logos[i.id]?.let { i.copy(logo = it) } ?: i else i }
    }

    /** Quality and format labels that say nothing about which channel it is ("NPO 1 LQ" is NPO 1). */
    private val NOISE = setOf("lq", "hq", "sd", "hd", "fhd", "uhd", "4k", "8k", "hevc", "h265", "h264", "raw", "50fps", "60fps", "backup", "vip")

    /** Words of a channel name to search with: lower case, country prefix ("NL|") and quality labels removed. */
    private val SPLIT = Regex("[\\s|:\\-_.()\\[\\],/]+")

    fun searchWords(q: String): List<String> =
        q.lowercase().substringAfter('|').split(SPLIT).filter { it.isNotEmpty() && it !in NOISE }

    /**
     * Guide channels for [q], at most [limit]: every word must appear in the name (or the id); names that match as a whole
     * come first, then shorter names (closest match).
     */
    fun searchGuide(all: List<Pair<String, String>>, q: String, limit: Int = 60): List<Pair<String, String>> {
        val words = searchWords(q)
        if (words.isEmpty()) return emptyList()
        val phrase = words.joinToString(" ")
        // Every word must start a word of the name ("npo" finds "NPO 1", not "Davenport")
        fun hit(s: String) = s.lowercase().split(SPLIT).let { parts -> words.all { w -> parts.any { it.startsWith(w) } } }
        val byName = all.filter { hit(it.second) }
        val byId = all.filter { it !in byName && hit(it.first) }
        return (byName.sortedWith(compareBy({ !it.second.lowercase().contains(phrase) }, { it.second.length })) + byId).take(limit)
    }
}

/** Own guide links and logos, per profile ([ChannelLinkLogic]). */
object ChannelLinks {
    private const val PREFS = "tvms_chlinks"

    @Volatile var guides: Map<String, String> = emptyMap()
        private set
    @Volatile var logos: Map<String, String> = emptyMap()
        private set

    /** Changes with every logo change (trigger to rebuild the shown list). */
    var version by mutableIntStateOf(0)
        private set

    val noLogos: Boolean get() = logos.isEmpty()

    fun init(c: Context) {
        val p = Profiles.sp(c, PREFS)
        val g = ChannelLinkLogic.decode(p.getString("g", null))
        val l = ChannelLinkLogic.decode(p.getString("l", null))
        guides = g
        if (l != logos) { logos = l; version++ }
    }

    fun setGuide(c: Context, id: String, guideId: String?) {
        guides = ChannelLinkLogic.with(guides, id, guideId?.let { ChannelLinkLogic.cleanGuide(it) })
        Profiles.sp(c, PREFS).edit().putString("g", ChannelLinkLogic.encode(guides)).apply()
    }

    fun setLogo(c: Context, id: String, url: String?) {
        logos = ChannelLinkLogic.with(logos, id, url?.let { ChannelLinkLogic.cleanLogo(it) })
        Profiles.sp(c, PREFS).edit().putString("l", ChannelLinkLogic.encode(logos)).apply()
        version++
    }

    fun clear(c: Context) {
        guides = emptyMap(); logos = emptyMap()
        Profiles.sp(c, PREFS).edit().clear().apply()
        version++
    }

    fun applyLogos(list: List<Item>): List<Item> = ChannelLinkLogic.applyLogos(list, logos)
}
