package com.ipvio.stream

import android.content.Context
import java.security.SecureRandom

/**
 * TVMS (B-024): the actions only the management portal ([PortalPage]) uses: bulk hide, account check, favourite order and the
 * "Reachable while the app is open" setting. Runs on the server thread of [PhoneImport]; changes are posted to the main thread.
 */
internal object RemotePortal {
    val ACTIONS = setOf("vhidem", "vchhidem", "favmove", "pltest", "plinfo", "portal", "portalset", "guides", "chguide", "chlogo", "sets", "setv", "setguide", "orders", "ordermove", "ordershow")

    fun handle(name: String, q: Map<String, String>, c: Context, post: (() -> Unit) -> Unit, onMain: (() -> Boolean) -> Boolean): String? { return when (name) {
        // Hide or show many categories at once: a = area, h = 1/0, g = names, one per line.
        // B-047: inv = 1 means every category of the area except the names in g (one request for "all but a few").
        "vhidem" -> {
            val a = q["a"].orEmpty(); val h = q["h"] == "1"
            val names = if (q["inv"] == "1") PortalLogic.allExcept(RemoteMore.areaCatNames(a), PortalLogic.bulk(q["g"])) else PortalLogic.bulk(q["g"])
            if (names.isEmpty()) null
            else when (a) {
                CatOrder.LIVE -> { onMain { RemoteMore.liveCatHidden(c, names, h); true }; "{\"ok\":true,\"n\":" + names.size + "}" }
                CatOrder.MOVIE, CatOrder.SERIES -> {
                    val kind = if (a == CatOrder.MOVIE) Kind.MOVIE else Kind.SERIES
                    onMain { IgnoredGroups.init(c); IgnoredGroups.setMany(c, names.map { IgnoredGroups.groupKey(kind, it) }, h); true }
                    "{\"ok\":true,\"n\":" + names.size + "}"
                }
                else -> null
            }
        }
        // Hide or show many live channels at once: id = channel ids, one per line
        "vchhidem" -> {
            val ids = PortalLogic.bulk(q["id"]); val h = q["h"] == "1"
            if (ids.isEmpty()) null
            else {
                onMain { IgnoredGroups.init(c); IgnoredGroups.setMany(c, ids.map { ChannelEditLogic.hideKey(it) }, h); true }
                "{\"ok\":true,\"n\":" + ids.size + "}"
            }
        }
        // Move a live favourite by d places within the live favourites (drag and drop)
        "favmove" -> {
            val id = q["id"] ?: return null
            val d = q["d"]?.toIntOrNull()?.coerceIn(-5000, 5000) ?: return null
            val live = PlaylistStore.channels.filter { it.kind == Kind.LIVE }.map { it.id }.toHashSet()
            onMain { Library.init(c); Library.moveFav(c, Library.favs.filter { it in live }, id, d); true }
            "{\"ok\":true}"
        }
        // Check an Xtream login before adding it (host, user, pass) – from the TV, like the app loads it
        "pltest" -> {
            val url = PlaylistStore.xtreamUrl(q["host"].orEmpty().trim(), q["user"].orEmpty().trim(), q["pass"].orEmpty().trim())
            val acct = url?.let { XtreamLogic.fromUrl(it) }
            if (acct == null) PortalLogic.errorJson(400) else check(acct, PlaylistUaLogic.VLC)
        }
        // Account details of a saved playlist (Xtream only)
        "plinfo" -> {
            val i = q["i"]?.toIntOrNull() ?: -1
            val pl = PlaylistStore.lists.getOrNull(i)
            val acct = pl?.let { XtreamLogic.fromUrl(it.url) }
            if (pl == null) null else if (acct == null) "{\"na\":true}" else check(acct, PlaylistStore.userAgent(c, pl.url), c, pl.url)
        }
        // B-027: guide channels of the loaded XMLTV that match q, with what runs now
        "guides" -> {
            val hits = ChannelLinkLogic.searchGuide(Xmltv.guideChannels, q["q"].orEmpty().take(60))
            "{\"n\":" + Xmltv.guideChannels.size + ",\"c\":" + RemoteLogic.arr(hits.map { (id, name) ->
                val now = Epg.current(Xmltv.forChannel(id))?.title.orEmpty()
                "{\"g\":" + RemoteLogic.q(id) + ",\"n\":" + RemoteLogic.q(name) + ",\"p\":" + RemoteLogic.q(now) + "}"
            }) + "}"
        }
        // B-027: choose the guide channel of a live channel (g empty = automatic again). The guide is read again if the chosen
        // channel's programme was not kept yet (only the programmes of the playlist's channels are kept).
        "chguide" -> {
            val id = q["id"] ?: return null
            if (PlaylistStore.unfilteredChannels().none { it.id == id && it.kind == Kind.LIVE }) return null
            val g = q["g"].orEmpty().trim()
            val gid = if (g.isEmpty()) null else ChannelLinkLogic.cleanGuide(g) ?: return null
            val reload = gid != null && !Xmltv.has(gid)
            onMain { ChannelLinks.init(c); ChannelLinks.setGuide(c, id, gid); Epg.trim(); true }
            if (reload) Xmltv.reload()
            "{\"ok\":true,\"reload\":" + reload + "}"
        }
        // B-027: own logo of a live channel (l empty = the provider's logo again)
        "chlogo" -> {
            val id = q["id"] ?: return null
            if (PlaylistStore.unfilteredChannels().none { it.id == id && it.kind == Kind.LIVE }) return null
            val l = q["l"].orEmpty().trim()
            val url = if (l.isEmpty()) null else ChannelLinkLogic.cleanLogo(l) ?: return "{\"ok\":false}"
            onMain { ChannelLinks.init(c); ChannelLinks.setLogo(c, id, url); true }
            "{\"ok\":true}"
        }
        // B-028: the app settings for the portal page "Settings" (li = language of the page), plus guide address,
        // parental control and app language
        "sets" -> {
            val li = q["li"]?.toIntOrNull()?.coerceIn(0, I18nCore.CODES.lastIndex) ?: 1
            PortalSettings.prepare(c)
            "{\"s\":" + PortalSettings.json(li) + ",\"guide\":{\"u\":" + RemoteLogic.q(Xmltv.customUrl(c)) + ",\"st\":" +
                RemoteLogic.q(PortalSettings.tr(Xmltv.status, li)) + ",\"n\":" + Xmltv.channelCount + "}" +
                ",\"adult\":{\"pin\":" + Parental.pinSet + ",\"hide\":" + Parental.hideAdult + "}" +
                ",\"lang\":" + RemoteLogic.q(General.lang) + "}"
        }
        // B-036: main menu and home rows (order and shown/hidden)
        "orders" -> {
            val li = q["li"]?.toIntOrNull()?.coerceIn(0, I18nCore.CODES.lastIndex) ?: 1
            PortalLists.json(li)
        }
        "ordermove" -> {
            val d = q["d"]?.toIntOrNull() ?: return null
            if (!onMain { PortalLists.move(c, q["k"].orEmpty(), q["id"].orEmpty(), d) }) return null
            "{\"ok\":true}"
        }
        "ordershow" -> {
            if (!onMain { PortalLists.show(c, q["k"].orEmpty(), q["id"].orEmpty(), q["v"] == "1") }) return null
            "{\"ok\":true}"
        }
        "setv" -> {
            PortalSettings.prepare(c)
            val e = PortalSettings.entry(q["id"].orEmpty()) ?: return null
            val v = q["v"]?.toIntOrNull() ?: return null
            if (!PortalLogic.validSetting(e.options?.size, v)) return null
            onMain { e.set(c, v); true }
            "{\"ok\":true,\"v\":" + e.get() + "}"
        }
        "setguide" -> {
            val u = PortalLogic.cleanGuideUrl(q["u"]) ?: return "{\"ok\":false}"
            onMain { Xmltv.setCustom(c, u); Xmltv.start(c, PlaylistStore.epgUrls, PlaylistStore.channels); true }
            "{\"ok\":true}"
        }
        "portal" -> "{\"always\":" + PortalPrefs.always + ",\"code\":" + RemoteLogic.q(if (PortalPrefs.always) PortalPrefs.code else "") + "}"
        "portalset" -> {
            val on = q["v"] == "1"
            PortalPrefs.set(c, on)
            // The running server takes the fixed code at once, so this page keeps working with the code it gets back
            if (on) RemoteHub.server?.code = PortalPrefs.code
            "{\"always\":" + on + ",\"code\":" + RemoteLogic.q(if (on) PortalPrefs.code else "") + "}"
        }
        else -> null
    } }

    /** Account check as JSON for the portal; a result for a saved playlist is stored for the end warning (B-026). */
    private fun check(acct: XtreamLogic.Acct, ua: String, c: Context? = null, url: String? = null): String {
        val (a, code) = AccountWatch.query(acct, ua)
        if (a == null) return PortalLogic.errorJson(code)
        if (c != null && url != null) AccountWatch.store(c, url, a)
        return PortalLogic.accountJson(a)
    }
}

/**
 * "Reachable while the app is open" (B-024). Device-wide and deliberately not part of backups (the code is an access key).
 * Off (default): the portal runs from the moment the phone card is opened, with a new 4-digit code each time.
 * On: the portal starts with the app and keeps one 6-digit code, so a bookmark on the laptop keeps working.
 */
object PortalPrefs {
    private const val PREFS = "tvms_portal"

    @Volatile var always = false
        private set
    @Volatile var code = ""
        private set

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun init(c: Context) {
        val p = prefs(c)
        always = p.getBoolean("always", false)
        code = p.getString("code", "").orEmpty().takeIf { PortalLogic.isFixedCode(it) }.orEmpty()
        if (always && code.isEmpty()) set(c, true)
    }

    fun set(c: Context, on: Boolean) {
        if (on && code.isEmpty()) code = PortalLogic.newFixedCode(SecureRandom())
        always = on
        prefs(c).edit().putBoolean("always", on).putString("code", code).apply()
    }

}
