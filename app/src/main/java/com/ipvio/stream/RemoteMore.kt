package com.ipvio.stream

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Phone page, part 2 (issues 17, 18, 20, 21): settings that work well on the phone and the Sports Hub.
 * Every call runs on the server thread of [PhoneImport]; anything that changes app state is posted to the main thread
 * ([post]), so it behaves like the same button on the TV. Answers are JSON (see [RemoteLogic]).
 */
internal object RemoteMore {
    private const val GAME_LIMIT = 150

    /** Games handed to the phone, so pin and watch find them again by key. */
    private val games = java.util.concurrent.ConcurrentHashMap<String, SportData.Game>()

    fun handle(name: String, q: Map<String, String>, c: Context, post: (() -> Unit) -> Unit, onMain: (() -> Boolean) -> Boolean): String? { return when (name) {
        // ───── Playlists (issue 18)
        "pls" -> {
            val act = PlaylistStore.active
            RemoteLogic.arr(PlaylistStore.lists.toList().mapIndexed { i, pl ->
                // B-026: "e" = stored end of the subscription (epoch seconds), 0 = unknown
                "{\"i\":$i,\"n\":" + RemoteLogic.q(pl.name) + ",\"h\":" + RemoteLogic.q(PlaylistStore.hostOf(pl.url)) + ",\"a\":" + (i == act) +
                    ",\"e\":" + (AccountWatch.stored(c, pl.url)?.expires ?: 0L) + "}"
            })
        }
        // B-046: state of playlists added from the portal (queue, running load, last outcome); hosts only, no logins
        "plstate" -> PortalAddLogic.stateJson(
            PlaylistStore.loading, PlaylistStore.addRunning?.let { PlaylistStore.hostOf(it) },
            PlaylistStore.addQueue.map { PlaylistStore.hostOf(it) }, PlaylistStore.addResult
        )
        "plmain" -> {
            val i = q["i"]?.toIntOrNull() ?: -1
            if (i !in PlaylistStore.lists.indices) null
            else if (PortalAddLogic.refuse(PlaylistStore.busy, useOnActive = i == PlaylistStore.active)) PortalAddLogic.BUSY   // B-050
            else { if (i != PlaylistStore.active) post { PlaylistStore.switchAsync(c, i) }; OK }
        }
        "plren" -> {
            val i = q["i"]?.toIntOrNull() ?: -1
            val n = q["n"].orEmpty().trim().take(60)
            if (i !in PlaylistStore.lists.indices || n.isEmpty()) null else { post { PlaylistStore.rename(c, i, n) }; OK }
        }
        "pldel" -> {
            val i = q["i"]?.toIntOrNull() ?: -1
            if (i !in PlaylistStore.lists.indices) null
            else if (PortalAddLogic.refuse(PlaylistStore.busy)) PortalAddLogic.BUSY   // B-050
            else { post { PlaylistStore.removeAsync(c, i) }; OK }
        }
        // ───── Categories: Live TV, movies, series (issues 18, 20)
        "vcats" -> cats(q["a"].orEmpty(), c)
        "vhide" -> {
            val a = q["a"].orEmpty(); val g = q["g"] ?: return null; val h = q["h"] == "1"
            when (a) {
                // B-024: a provider category is hidden with the ignore filter, so its channels leave All channels, genres and
                // search too (like single channels); genre rows keep the category-list setting. Showing clears both.
                CatOrder.LIVE -> post { liveCatHidden(c, listOf(g), h) }
                CatOrder.MOVIE, CatOrder.SERIES -> post { IgnoredGroups.init(c); IgnoredGroups.set(c, IgnoredGroups.groupKey(kindOf(a), g), h) }
                else -> return null
            }
            OK
        }
        "vfav" -> { val g = q["g"] ?: return null; post { CatFavs.init(c); CatFavs.toggle(c, g) }; OK }
        // ───── Single live channels: hide and rename (TVMS, B-023). Same stores as long OK on a channel on the TV.
        "vchans" -> {
            IgnoredGroups.init(c); ChannelNames.init(c); ChannelLinks.init(c)
            val hidden = IgnoredGroups.hiddenIds(Kind.LIVE)
            val names = ChannelNames.map
            val g = q["g"]
            // B-048: channels of a hidden Live TV category are left out (search, without TV guide, edited channels)
            HiddenCats.init(c)
            val hiddenCats = HiddenCats.list.toHashSet()
            val live = base().filter { it.kind == Kind.LIVE }.let { l ->
                if (g != null) l else PortalLogic.outsideHidden(l, { it.group }) { grp -> grp in hiddenCats || IgnoredGroups.has(IgnoredGroups.groupKey(Kind.LIVE, grp)) }
            }
            val text = q["q"].orEmpty().trim().lowercase().take(60)
            // B-027: f=ng = only channels without a TV guide
            val noGuide = q["f"] == "ng"
            val picked = when {
                g != null -> live.filter { it.group == g }
                text.isNotEmpty() -> live.filter { (names[it.id]?.name ?: it.title).lowercase().contains(text) || it.title.lowercase().contains(text) }
                noGuide -> live
                else -> live.filter { it.id in hidden || it.id in names || it.id in ChannelLinks.guides || it.id in ChannelLinks.logos }
            }.let { l -> if (noGuide) l.filter { it.id !in hidden && !Xmltv.hasItem(it) } else l }
            val guideNames = if (ChannelLinks.guides.isEmpty()) emptyMap() else Xmltv.guideChannels.toMap()
            RemoteLogic.arr(picked.take(CHANNEL_LIMIT).map { i ->
                val mg = ChannelLinks.guides[i.id]
                "{\"i\":" + RemoteLogic.q(i.id) + ",\"t\":" + RemoteLogic.q(names[i.id]?.name ?: i.title) + ",\"o\":" + RemoteLogic.q(i.title) +
                    ",\"g\":" + RemoteLogic.q(i.group) + ",\"h\":" + (i.id in hidden) + ",\"r\":" + (i.id in names) +
                    // B-027: logo shown (own or provider's), own logo set, guide present, guide chosen by hand (id and name)
                    ",\"l\":" + RemoteLogic.q(ChannelLinks.logos[i.id] ?: i.logo.orEmpty()) + ",\"cl\":" + (i.id in ChannelLinks.logos) +
                    ",\"gd\":" + Xmltv.hasItem(i) + ",\"gm\":" + RemoteLogic.q(mg.orEmpty()) + ",\"gn\":" + RemoteLogic.q(mg?.let { guideNames[it] }.orEmpty()) + "}"
            })
        }
        "vchhide" -> {
            val id = q["id"] ?: return null
            if (PlaylistStore.unfilteredChannels().none { it.id == id && it.kind == Kind.LIVE } && q["h"] == "1") return null
            val h = q["h"] == "1"
            post { IgnoredGroups.init(c); IgnoredGroups.set(c, ChannelEditLogic.hideKey(id), h) }
            OK
        }
        "vchren" -> {
            val id = q["id"] ?: return null
            val item = PlaylistStore.unfilteredChannels().firstOrNull { it.id == id && it.kind == Kind.LIVE } ?: return null
            val n = ChannelEditLogic.clean(q["n"].orEmpty())
            post { ChannelNames.init(c); if (n.isEmpty()) ChannelNames.reset(c, id) else ChannelNames.rename(c, item, n) }
            OK
        }
        "vmove" -> {
            val a = q["a"].orEmpty(); val g = q["g"] ?: return null
            if (a != CatOrder.LIVE && a != CatOrder.MOVIE && a != CatOrder.SERIES) return null
            val names = providerNames(a)
            if (g !in names) return null
            // Done on the main thread and waited for, so the next list the phone asks for already shows the new order
            onMain {
                CatOrder.init(c)
                when (q["d"]) {
                    "top" -> CatOrder.toTop(c, a, names, g)
                    "bottom" -> CatOrder.toBottom(c, a, names, g)
                    "up" -> CatOrder.move(c, a, names, g, -1)
                    "down", null -> CatOrder.move(c, a, names, g, 1)
                    // Portal drag and drop (B-024): a number of places, negative = up
                    else -> CatOrder.move(c, a, names, g, q["d"]?.toIntOrNull()?.coerceIn(-5000, 5000) ?: 1)
                }
                true
            }
            OK
        }
        // ───── Parental control: adult filter, protected by the PIN (issue 18)
        "adult" -> "{\"pin\":" + Parental.pinSet + ",\"hide\":" + Parental.hideAdult + "}"
        "adultset" -> {
            val on = q["v"] == "1"
            // Showing adult content again needs the PIN (like on the TV); hiding it never does
            val ok = on || !Parental.pinSet || onMain { Parental.verify(c, q["pin"].orEmpty()) }
            if (!ok) "{\"ok\":false,\"wait\":" + Parental.lockSec() + "}"
            else { post { Parental.setHide(c, on) }; OK }
        }
        // ───── App language (issue 18)
        "langs" -> "{\"c\":" + RemoteLogic.q(General.lang) + ",\"l\":" + RemoteLogic.arr(I18nCore.CODES.mapIndexed { i, code ->
            "{\"c\":" + RemoteLogic.q(code) + ",\"n\":" + RemoteLogic.q(I18nCore.NATIVE.getOrElse(i) { code }) + "}"
        }) + "}"
        "setlang" -> {
            val code = q["c"].orEmpty()
            if (code.isNotEmpty() && code !in I18nCore.CODES) null else { post { General.setLang(c, code) }; OK }
        }
        // ───── Sports Hub (issue 21)
        "sport" -> sport(q["v"].orEmpty(), c)
        "sleagues" -> {
            SportLeagues.init(c)
            RemoteLogic.arr(SportLeagues.enabled().filter { it.kind == SportData.KIND_TEAM }.map { "{\"p\":" + RemoteLogic.q(it.path) + ",\"n\":" + RemoteLogic.q(it.name) + "}" })
        }
        "steams" -> {
            val l = SportData.LEAGUES.firstOrNull { it.path == q["p"] } ?: return null
            SportHubFavs.init(c)
            val teams = teamsOf(l)
            RemoteLogic.arr(teams.map { t -> "{\"id\":" + RemoteLogic.q(t.id) + ",\"n\":" + RemoteLogic.q(t.name) + ",\"f\":" + SportFavs.has(t) + "}" })
        }
        "stfav" -> {
            val l = SportData.LEAGUES.firstOrNull { it.path == q["p"] } ?: return null
            val t = teamsOf(l).firstOrNull { it.id == q["id"] } ?: return null
            onMain { SportHubFavs.toggleTeam(c, l, t); true }
            "{\"ok\":true,\"f\":" + SportFavs.has(t) + "}"
        }
        "spin" -> {
            val g = q["k"]?.let { games[it] ?: SportFeed.latest[it] } ?: return null
            onMain { SportAlerts.togglePin(c, g); true }
            "{\"ok\":true,\"p\":" + SportAlerts.isPinned(g) + "}"
        }
        "swatch" -> {
            val g = q["k"]?.let { games[it] ?: SportFeed.latest[it] } ?: return null
            val ch = SportWatch.channels(g, liveChannels()).firstOrNull()
            if (ch == null) "{\"ok\":false}"
            else { RemoteHub.playReq = RemoteHub.Play(ch.id, 0, 0); "{\"ok\":true,\"ch\":" + RemoteLogic.q(ch.title) + "}" }
        }
        else -> null
    } }

    private const val OK = "{\"ok\":true}"
    /** Most channels sent for one category or search (big playlists have thousands). */
    private const val CHANNEL_LIMIT = 400

    private fun kindOf(area: String) = when (area) { CatOrder.MOVIE -> Kind.MOVIE; CatOrder.SERIES -> Kind.SERIES; else -> Kind.LIVE }

    private fun liveChannels() = PlaylistStore.channels.filter { it.kind == Kind.LIVE }

    /**
     * Entries the portal lists (B-024): before the ignore filter, so hidden categories and channels stay listed and can be shown
     * again, but still without adult content while the parental filter is on.
     */
    private fun base(): List<Item> = PlaylistStore.unfilteredChannels().let { if (Parental.hideAdult) Parental.filter(it) else it }

    /** Hide or show live categories (B-024): see "vhide". Must run on the main thread. */
    fun liveCatHidden(c: Context, names: Collection<String>, hide: Boolean) {
        IgnoredGroups.init(c); HiddenCats.init(c)
        val (genres, groups) = names.partition { LiveGenre.byKey(it) != null }
        if (hide) {
            HiddenCats.setMany(c, genres, true)
            IgnoredGroups.setMany(c, groups.map { IgnoredGroups.groupKey(Kind.LIVE, it) }, true)
        } else {
            HiddenCats.setMany(c, names, false)
            IgnoredGroups.setMany(c, groups.map { IgnoredGroups.groupKey(Kind.LIVE, it) }, false)
        }
    }

    /** B-047: every category name the portal lists for [area] ("vcats"): for Live TV the genre keys too; empty for an unknown area. */
    fun areaCatNames(area: String): List<String> = when (area) {
        CatOrder.LIVE -> LiveGenre.ALL.map { it.key } + providerNames(area)
        CatOrder.MOVIE, CatOrder.SERIES -> providerNames(area)
        else -> emptyList()
    }

    /** Provider categories of the area in provider order (the same base list the category pages on the TV move in). */
    private fun providerNames(area: String): List<String> {
        val kind = kindOf(area)
        val names = LinkedHashSet<String>()
        for (i in base()) if (i.kind == kind) names.add(i.group)
        val order = PlaylistStore.catOrder
        return if (order.isEmpty()) names.toList() else names.sortedBy { order[it] ?: 1_000_000 }
    }

    /** Categories of an area in the order shown on the TV, with count, hidden and (Live TV) favorite flag. Live TV also lists the genres. */
    private fun cats(area: String, c: Context): String? {
        if (area != CatOrder.LIVE && area != CatOrder.MOVIE && area != CatOrder.SERIES) return null
        CatOrder.init(c)
        val kind = kindOf(area)
        val counts = HashMap<String, Int>()
        for (i in base()) if (i.kind == kind) counts[i.group] = (counts[i.group] ?: 0) + 1
        val shown = CatOrder.sorted(area, providerNames(area))
        val rows = ArrayList<String>()
        if (area == CatOrder.LIVE) {
            HiddenCats.init(c); CatFavs.init(c); IgnoredGroups.init(c)
            val hidden = HiddenCats.list.toSet() + shown.filter { IgnoredGroups.has(IgnoredGroups.groupKey(Kind.LIVE, it)) }
            for (gen in LiveGenre.ALL) rows.add("{\"g\":" + RemoteLogic.q(gen.key) + ",\"l\":" + RemoteLogic.q(Lang.tr(gen.label)) + ",\"gen\":true,\"h\":" + (gen.key in hidden) + "}")
            val favs = CatFavs.list.toSet()
            for (g in shown) rows.add("{\"g\":" + RemoteLogic.q(g) + ",\"n\":" + (counts[g] ?: 0) + ",\"h\":" + (g in hidden) + ",\"f\":" + (g in favs) + prefixJson(g) + "}")
        } else {
            IgnoredGroups.init(c)
            for (g in shown) rows.add("{\"g\":" + RemoteLogic.q(g) + ",\"n\":" + (counts[g] ?: 0) + ",\"h\":" + IgnoredGroups.has(IgnoredGroups.groupKey(kind, g)) + prefixJson(g) + "}")
        }
        return "{\"mode\":" + CatOrder.mode(area) + ",\"c\":" + RemoteLogic.arr(rows) + "}"
    }

    /** Country prefix of a category for the portal's "only show these countries" (B-024), as an extra JSON field. */
    private fun prefixJson(g: String): String = PortalLogic.prefixOf(g)?.let { ",\"p\":" + RemoteLogic.q(it) }.orEmpty()

    private fun teamsOf(l: SportData.League): List<SportData.Team> = runBlocking(Dispatchers.IO) {
        runCatching { withTimeoutOrNull(15_000) { SportStandings.fetch(l) } }.getOrNull().orEmpty()
    }.flatMap { it.rows.map { r -> r.team } }.filter { it.name.isNotBlank() }.distinctBy { it.id + it.name }.sortedBy { it.name.lowercase() }

    /** Games for the phone: v = "today" (all active leagues), "fav" (favorite teams, the next days) or "mine" (games picked by hand). */
    private fun sport(v: String, c: Context): String {
        if (!General.sportLive) return "{\"off\":true}"
        SportLeagues.init(c); SportHubFavs.init(c); SportAlerts.init(c)
        val zone = General.zone()
        val list: List<SportData.Game> = runBlocking(Dispatchers.IO) {
            withTimeoutOrNull(20_000) {
                when (v) {
                    "fav" -> {
                        if (SportHubFavs.isEmpty()) return@withTimeoutOrNull emptyList<SportData.Game>()
                        val paths = HashSet<String>()
                        paths.addAll(SportHubFavs.leagues)
                        SportHubFavs.teamList().forEach { f ->
                            if (f.path.isNotBlank()) paths.add(f.path)
                            else SportLeagues.enabled().filter { it.kind == SportData.KIND_TEAM }.forEach { paths.add(it.path) }
                        }
                        SportData.LEAGUES.filter { SportHubFavs.sports.contains(it.sport) }.forEach { paths.add(it.path) }
                        val ls = SportData.LEAGUES.filter { it.path in paths }
                        coroutineScope {
                            (0..3).flatMap { d -> ls.map { l -> async { SportData.fetch(l, SportData.ymd(d, zone), if (d == 0) 40_000 else 300_000) } } }.awaitAll()
                        }.flatten().filter { SportHubFavs.isFavGame(it) }
                    }
                    "mine" -> {
                        val pins = SportAlerts.pinned.toSet()
                        val names = pins.map { it.substringBefore('|') }.toSet()
                        val ls = SportData.LEAGUES.filter { it.name in names }
                        val fresh = coroutineScope { ls.map { l -> async { SportData.fetchCurrent(l) } }.awaitAll() }.flatten()
                        (fresh + pins.mapNotNull { games[it] ?: SportFeed.latest[it] }).filter { it.key in pins }
                    }
                    else -> coroutineScope { SportLeagues.enabled().map { l -> async { SportData.fetchCurrent(l) } }.awaitAll() }.flatten()
                }
            } ?: emptyList()
        }
        val sorted = list.distinctBy { it.key }.sortedWith(compareBy<SportData.Game>({ when (it.state) { 1 -> 0; 0 -> 1; else -> 2 } }, { if (it.state == 2) -it.start else it.start })).take(GAME_LIMIT)
        val live = liveChannels()
        sorted.forEach { games[it.key] = it }
        if (games.size > 2000) games.clear()
        return "{\"g\":" + RemoteLogic.arr(sorted.map { g ->
            RemoteLogic.game(
                g.key, g.groupName, if (g.solo) g.title else "", g.home.name, g.away.name, g.home.score.orEmpty(), g.away.score.orEmpty(),
                g.state, g.detail, g.start, SportWatch.channels(g, live).isNotEmpty(), SportHubFavs.isFavGame(g), SportAlerts.isPinned(g)
            )
        }) + ",\"nofav\":" + SportHubFavs.isEmpty() + "}"
    }
}
