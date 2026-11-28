package com.ipvio.stream

import android.content.Context
import android.widget.Toast
import java.io.File
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.animateScrollBy

// Settings page "Genres & categories": content languages, ignored groups, categories, hidden channels. Moved out of SettingsHub.kt (U-4a).

@Composable
internal fun FilterPage(ctx: Context) {
    // Switches of the "groups" and "categories" tabs only change a draft; it is saved once with "Apply" (or when leaving
    // the page), so the playlist is not filtered again after every single tick. The draft survives a change of tab.
    IgnoredGroups.init(ctx)
    val ver = IgnoredGroups.version
    val base = remember(ver) { IgnoredGroups.snapshot() }
    var draft by remember(base) { mutableStateOf(base) }
    val d = IgnoreDraft(draft, draft != base, { draft = it }, { IgnoredGroups.applyDraft(ctx, draft - base, base - draft) }, { draft = base })
    val latest by rememberUpdatedState(base to draft)
    DisposableEffect(Unit) {
        onDispose { val (b, dr) = latest; IgnoredGroups.applyDraft(ctx, dr - b, b - dr) }
    }
    // One place for everything that filters the playlist. The tabs, from the biggest cut to the smallest:
    SettingsTabs(listOf("Sprachen der Inhalte", "Gruppen ignorieren", "Kategorien ein- und ausblenden", "Automatische Genres", "Ausgeblendete Sender"), "filter") { tab ->
        when (tab) {
            0 -> {
                Hint("1. What is loaded at all: languages you switch off are not read from the playlist, which saves memory and makes big playlists faster. Changing it loads the playlist again.")
                LanguageFilterSection(ctx)
            }
            1 -> {
                Hint("2. Hide whole bundles at once, by the tag of your provider (for example every category that starts with \"TR |\"). It works instantly, without reloading.")
                IgnoredGroupsSection(d)
            }
            2 -> {
                Hint("3. Hide single categories, or search for a name and switch all hits at once. It works instantly, without reloading. Groups and categories use the same hide list, so what you hide in either tab adds up.")
                CategoryFilterSection(d)
            }
            3 -> GenresFilterBlock(ctx)
            else -> HiddenChannelsSection(ctx, d)
        }
    }
}

/**
 * TVMS (B-023): single live channels hidden or renamed with long OK on a channel (Live TV). Showing a channel again
 * changes the draft like the other tabs; resetting a name works at once (own store, [ChannelNames]).
 */
@Composable
internal fun HiddenChannelsSection(ctx: Context, d: IgnoreDraft) {
    ChannelNames.init(ctx)
    val prefix = "c:" + Kind.LIVE.name + "|"
    val hiddenKeys = remember(d.keys) { d.keys.filter { it.startsWith(prefix) } }
    val rawAll = PlaylistStore.unfilteredChannels()
    val byId by produceState<Map<String, Item>>(emptyMap(), rawAll) {
        value = withContext(Dispatchers.Default) { PlaylistStore.unfilteredChannels().filter { it.kind == Kind.LIVE }.associateBy { it.id } }
    }
    Hint("Einzelne Sender blendest du in Live-TV aus: OK auf einem Sender gedrückt halten > „Sender ausblenden“. Dort kannst du einen Sender auch umbenennen. Hier holst du sie zurück.")
    IgnoreDraftBar(d)
    SectionTitle("Ausgeblendete Sender")
    if (hiddenKeys.isEmpty()) Hint("Keine Sender ausgeblendet.")
    else {
        PillButton("Alle einblenden") { d.onEdit(d.keys - hiddenKeys.toSet()) }
        for (k in hiddenKeys) {
            val id = k.removePrefix(prefix)
            val it = byId[id]
            val name = it?.let { ChannelNames.map[id]?.name ?: it.title } ?: Lang.tr("Nicht in der geladenen Playlist")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PillButton("Einblenden", icon = AIcon.Check) { d.onEdit(d.keys - k) }
                Text(name + (it?.group?.let { g -> "  ·  $g" } ?: ""), color = Color.White, fontSize = 16.sp, raw = true, maxLines = 1)
            }
        }
    }
    SectionTitle("Umbenannte Sender")
    val renamed = ChannelNames.map.values.toList()
    @Suppress("UNUSED_VARIABLE") val v = ChannelNames.version
    if (renamed.isEmpty()) Hint("Keine Sender umbenannt.")
    else for (r in renamed) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButton("Originalnamen", icon = AIcon.Edit) { ChannelNames.reset(ctx, r.id) }
            Text(r.name + "  ←  " + r.original, color = Color.White, fontSize = 16.sp, raw = true, maxLines = 1)
        }
    }
}

/** Automatic genres (TMDB), as a tab of the filter page. */
@Composable
internal fun GenresFilterBlock(ctx: Context) {
    ToggleRow("Automatische Genres", "Aus = Kategorien deines Anbieters (Standard). Umschalten geht auch direkt in der Ansicht „Kategorien“.", AppSettings.ipvioFilter) { AppSettings.set(ctx, it) }
    val all = PlaylistStore.channels
    val vod = remember(all) { all.count { it.kind != Kind.LIVE } }
    if (!Classifier.supported(vod)) Hint("Deine Bibliothek ist für automatische Genres zu groß (über 60.000 Filme und Serien). Es werden die Kategorien deines Anbieters verwendet. Blende unter „Playlists“ > „Sprachen der Inhalte“ Sprachen aus, die du nicht brauchst – dann passt es wieder.")
    Hint("Automatische Genres sortieren Titel nach Genre (Anime = Animation aus Japan). Beim ersten Mal dauert das einige Minuten, danach ist alles gespeichert. Aus = die Kategorien deines Anbieters in der Reihenfolge deines Anbieters. In der Ansicht „Kategorien“ kannst du jederzeit zwischen beiden wechseln.")
    if (!MetaRepo.enabled()) Text("Automatische Genres brauchen einen TMDB-Schlüssel (Einstellungen > API-Schlüssel).", color = DS.Danger, fontSize = 15.sp)
    if (Classifier.running) Text("${Classifier.phase} werden geladen … ${Classifier.progress} / ${Classifier.total}", color = Accent2, fontSize = 15.sp)
}

/** Unsaved "ignore" switches of the filter page, shared by both sections. */
internal class IgnoreDraft(
    val keys: Set<String>,
    val pending: Boolean,
    val onEdit: (Set<String>) -> Unit,
    val onApply: () -> Unit,
    val onDiscard: () -> Unit,
)

@Composable
internal fun IgnoreDraftBar(d: IgnoreDraft) {
    if (!d.pending) return
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton("Übernehmen", light = true, icon = AIcon.Check) { d.onApply() }
        PillButton("Verwerfen") { d.onDiscard() }
        Text(Lang.tr("Ignoriert") + ": " + d.keys.size, color = Muted, fontSize = 14.sp, raw = true)
    }
}

/**
 * Categories of movies, series and Live TV (Wishbox): hide single categories, or switch all off and only the wanted ones
 * back on (as in TiviMate). Uses the "ignore" store, so hidden categories disappear everywhere without reloading.
 * Each type is collapsed at first: a playlist can have hundreds of categories.
 */
@Composable
internal fun CategoryFilterSection(d: IgnoreDraft) {
    // Keyed on the unfiltered list: switching categories must not start a new count over the whole playlist
    val rawAll = PlaylistStore.unfilteredChannels()
    val groups by produceState<Map<Kind, List<Pair<String, Int>>>>(emptyMap(), rawAll, PlaylistStore.langCounts) {
        value = withContext(Dispatchers.Default) {
            val raw = PlaylistStore.unfilteredChannels()
            val out = LinkedHashMap<Kind, List<Pair<String, Int>>>()
            for (k in listOf(Kind.MOVIE, Kind.SERIES, Kind.LIVE)) {
                val m = HashMap<String, Int>()
                for (i in raw) if (i.kind == k && i.group.isNotBlank()) m[i.group] = (m[i.group] ?: 0) + 1
                out[k] = m.entries.sortedBy { it.key.lowercase() }.map { it.key to it.value }
            }
            out
        }
    }
    if (groups.values.all { it.isEmpty() }) return
    Hint("Blende einzelne Kategorien aus oder schalte alle aus und nur die gewünschten wieder ein. Ausgeblendete Kategorien verschwinden sofort überall, ohne die Playlist neu zu laden.")
    IgnoreDraftBar(d)
    val names = mapOf(Kind.MOVIE to "Filme", Kind.SERIES to "Serien", Kind.LIVE to "Live-TV")
    // Search over all types (Wishbox), e.g. "EU | DE": switch all hits at once instead of hundreds of single ticks.
    // Like every switch here it only changes the draft, so nothing is filtered again until "Apply".
    var query by remember { mutableStateOf("") }
    BackHandler(enabled = query.isNotEmpty()) { query = "" }
    Field(query, { query = it }, "Kategorien suchen, z. B. EU | DE")
    val hits = remember(groups, query) {
        val m = GroupSearch.matcher(query)
        if (m == null) null else groups.mapValues { (_, l) -> l.filter { m(it.first) } }
    }
    if (hits != null) { CategorySearchHits(hits, names, d); return }
    var open by remember { mutableStateOf<Kind?>(null) }
    for ((kind, list) in groups) {
        if (list.isEmpty()) continue
        val keys = remember(list) { list.map { IgnoredGroups.groupKey(kind, it.first) } }
        val off = remember(keys, d.keys) { keys.count { it in d.keys } }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButton(
                Lang.tr(names.getValue(kind)) + ": " + (list.size - off) + " / " + list.size,
                icon = if (open == kind) AIcon.Up else AIcon.Down, raw = true
            ) { open = if (open == kind) null else kind }
            if (open == kind) {
                PillButton("Alle aus") { d.onEdit(d.keys + keys) }
                PillButton("Alle an") { d.onEdit(d.keys - keys.toSet()) }
            }
        }
        if (open == kind) for ((g, n) in list) {
            val key = IgnoredGroups.groupKey(kind, g)
            ToggleRow(g, n.toString() + " " + Lang.tr("Titel"), key !in d.keys) { on -> d.onEdit(if (on) d.keys - key else d.keys + key) }
        }
    }
}

/** Rows shown for a category search; the bulk buttons still act on every hit. */
private const val MAX_SEARCH_ROWS = 200

/** Hits of the category search, grouped by type, with buttons that switch all hits in the draft at once. */
@Composable
internal fun CategorySearchHits(hits: Map<Kind, List<Pair<String, Int>>>, names: Map<Kind, String>, d: IgnoreDraft) {
    val keys = remember(hits) { hits.flatMap { (kind, l) -> l.map { IgnoredGroups.groupKey(kind, it.first) } } }
    if (keys.isEmpty()) { Hint("Keine Kategorie gefunden."); return }
    val off = remember(keys, d.keys) { keys.count { it in d.keys } }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton("Alle Treffer aus") { d.onEdit(d.keys + keys) }
        PillButton("Alle Treffer ein") { d.onEdit(d.keys - keys.toSet()) }
        Text(Lang.tr("Gefundene Kategorien") + ": " + keys.size + " · " + Lang.tr("Ignoriert") + ": " + off, color = Muted, fontSize = 14.sp, raw = true)
    }
    var shown = 0
    for ((kind, list) in hits) {
        if (list.isEmpty() || shown >= MAX_SEARCH_ROWS) continue
        SectionTitle(names.getValue(kind))
        for ((g, n) in list) {
            if (shown >= MAX_SEARCH_ROWS) break
            shown++
            val key = IgnoredGroups.groupKey(kind, g)
            ToggleRow(g, n.toString() + " " + Lang.tr("Titel"), key !in d.keys) { on -> d.onEdit(if (on) d.keys - key else d.keys + key) }
        }
    }
    if (keys.size > shown) Hint("Es werden nicht alle Treffer angezeigt. Grenze die Suche genauer ein – „Alle Treffer“ gilt trotzdem für alle.")
}

/**
 * "Ignore": bundle titles by the provider's tag ("TR", "EN", "AR" …) and switch whole bundles on or off.
 * Switched-off bundles disappear everywhere, the playlist does not have to be reloaded for that. Complements the language filter.
 */
@Composable
internal fun IgnoredGroupsSection(d: IgnoreDraft) {
    // Counting over the whole (unfiltered) list in the background, keyed on that list (not on the filtered one)
    val rawAll = PlaylistStore.unfilteredChannels()
    val stats by produceState<Map<Kind, List<Pair<String, Int>>>>(emptyMap(), rawAll, PlaylistStore.langCounts) {
        value = withContext(Dispatchers.Default) {
            val raw = PlaylistStore.unfilteredChannels()
            val out = LinkedHashMap<Kind, List<Pair<String, Int>>>()
            for (k in listOf(Kind.MOVIE, Kind.SERIES, Kind.LIVE)) {
                val m = HashMap<String, Int>()
                for (i in raw) if (i.kind == k) { val t = IgnoredGroups.tagOf(i); m[t] = (m[t] ?: 0) + 1 }
                out[k] = m.entries.sortedWith(compareBy<Map.Entry<String, Int>>({ it.key.isEmpty() }, { -it.value })).take(40).map { it.key to it.value }
            }
            out
        }
    }
    Hint("Titel und Sender sind nach der Kennung deines Anbieters gebündelt (z. B. „TR |“, „[EN]“, „AR:“). Schalte Bündel aus, die du nicht brauchst: Sie verschwinden sofort überall, ohne die Playlist neu zu laden. Ausgeschaltet heißt ignoriert. Hilft dort, wo der Sprachfilter eine Kennung nicht erkennt.")
    if (stats.isEmpty() || stats.values.all { it.isEmpty() }) { Hint("Noch keine Playlist geladen."); return }
    IgnoreDraftBar(d)
    if (d.keys.isNotEmpty()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButton("Alle wieder einschalten", icon = AIcon.Check) { d.onEdit(emptySet()) }
            if (!d.pending) Text(Lang.tr("Ignoriert") + ": " + d.keys.size, color = Muted, fontSize = 14.sp, raw = true)
        }
    }
    val names = mapOf(Kind.MOVIE to "Filme", Kind.SERIES to "Serien", Kind.LIVE to "Live-TV")
    for ((kind, list) in stats) {
        if (list.isEmpty()) continue
        SectionTitle(names.getValue(kind))
        for ((tag, n) in list) {
            val key = IgnoredGroups.bundleKey(kind, tag)
            ToggleRow(
                if (tag.isEmpty()) "Ohne Kennung" else tag,
                n.toString() + " Titel",
                key !in d.keys
            ) { on -> d.onEdit(if (on) d.keys - key else d.keys + key) }
        }
    }
}

/**
 * Language filter: languages of the playlist with counts. Selection first as a draft (tick several languages on/off),
 * loading happens only with "Apply" – otherwise a new parse would start after every tick.
 */
@Composable
internal fun LanguageFilterSection(ctx: Context) {
    val counts = PlaylistStore.langCounts
    val list = remember(counts) {
        counts.entries.sortedWith(compareBy<Map.Entry<String, Int>>({ it.key == LangTagLogic.UNKNOWN }, { -it.value })).map { it.key to it.value }
    }
    val hidden = LangFilter.hidden
    var draft by remember(hidden) { mutableStateOf(hidden) }
    var warn by remember { mutableStateOf(false) }
    var big by remember { mutableStateOf(false) }
    val changed = draft != hidden
    fun edit(h: Set<String>) { draft = h; warn = false }
    fun apply() {
        // Never hide everything: the playlist would be empty and you could hardly get back
        if (list.isNotEmpty() && list.all { it.first in draft }) { warn = true; big = false; return }
        warn = false
        // Very large selection: allowed, but with a notice (if memory gets too tight, the old selection stays active)
        big = !PlaylistStore.fits(draft)
        LangFilter.setAndApply(ctx, draft)
    }
    Hint("Blende Sprachen aus, die du nicht brauchst – sie verschwinden dann überall: Startseite, Filme, Serien, Live-TV und Suche. Erkannt wird die Kennzeichnung deines Anbieters (z. B. „DE |“, „[TR]“, „GERMAN“). Das ist bei IPTV-Anbietern die Sprache der Tonspur, nicht das Herkunftsland des Films.")
    if (list.isEmpty()) { Hint("Noch keine Playlist geladen."); return }
    Hint("Ausgeblendete Sprachen werden gar nicht erst geladen. Das spart viel Arbeitsspeicher und macht große Playlists schneller.")
    if (PlaylistStore.loading) {
        val t = PlaylistStore.totalBytes
        val pct = if (t > 0) "  " + (PlaylistStore.bytesRead * 100 / t).coerceIn(0, 100) + " %" else ""
        Text(Lang.tr("Sprachauswahl wird angewendet …") + pct, color = Accent2, fontSize = 15.sp, raw = true)
    } else if (PlaylistStore.error == PlaylistStore.MSG_TOO_BIG) Text(PlaylistStore.MSG_TOO_BIG, color = DS.Danger, fontSize = 15.sp)
    if (big) Text("Diese Auswahl ist sehr groß für dieses Gerät – das Laden kann lange dauern.", color = DS.Gold, fontSize = 15.sp)
    val mine = Lang.code()
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton("Nur meine Sprache") { edit(list.map { it.first }.filter { it != mine && it != LangTagLogic.UNKNOWN }.toSet()) }
        PillButton("Alle an") { edit(emptySet()) }
        PillButton("Alle aus") { edit(list.map { it.first }.toSet()) }
    }
    @Composable
    fun ApplyRow() {
        if (warn) Text("Mindestens eine Sprache muss sichtbar bleiben.", color = DS.Danger, fontSize = 15.sp)
        if (changed) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButton("Übernehmen und laden", light = true, icon = AIcon.Check) { apply() }
            PillButton("Verwerfen") { edit(hidden) }
            val n = list.count { it.first !in draft }
            Text("$n von ${list.size} Sprachen gewählt", color = Muted, fontSize = 14.sp)
        }
    }
    ApplyRow()
    for ((code, n) in list) {
        ToggleRow(
            if (code == LangTagLogic.UNKNOWN) "Ohne Kennung" else LangTagLogic.name(code),
            n.toString() + " Titel",
            code !in draft
        ) { edit(if (code in draft) draft - code else draft + code) }
    }
    // After a long list: Apply also at the bottom so you do not have to scroll back
    if (list.size > 4) ApplyRow()
}
