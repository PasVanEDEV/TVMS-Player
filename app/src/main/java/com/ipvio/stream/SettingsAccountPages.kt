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

// Settings pages: playlists, profiles, API keys, about, reset, updates, private categories. Moved out of SettingsHub.kt (U-4a).

@Composable
internal fun PlaylistPage(ctx: Context, onAdd: () -> Unit, reload: () -> Unit, onFilter: () -> Unit) {
    val scope = rememberCoroutineScope()
    // Index of the playlist in the edit window (-1 = closed)
    var editing by remember { mutableIntStateOf(-1) }
    PlaylistStore.savedUrl(ctx)
    if (Secrets.plainFallback) Hint("Dieses Gerät hat keinen sicheren Schlüsselspeicher: Playlist-Adressen mit Zugangsdaten werden unverschlüsselt gespeichert.")
    Text("Meine Playlists (${PlaylistStore.lists.size})", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    PlaylistStore.lists.forEachIndexed { i, pl ->
        val isActive = i == PlaylistStore.active
        val shown = PlaylistStore.isShown(i)
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(DS.RadiusM)).background(if (isActive) DS.Overlay2 else Color(0x12FFFFFF)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(pl.name + if (isActive) "  ·  " + Lang.tr("Hauptliste") else if (shown) "  ·  " + Lang.tr("zusätzlich angezeigt") else "", color = if (isActive || shown) Accent2 else Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, raw = true)
                // Source type and content mode, visible without opening the edit window (a "Live TV only" list has no movies)
                val srcType = when { StalkerLogic.parse(pl.url) != null -> "Stalker"; XtreamLogic.fromUrl(pl.url) != null -> "Xtream"; else -> "M3U" }
                val plMode = PlaylistMode.version.let { PlaylistMode.get(ctx, pl.url) }   // version: redraw after a change
                Text(PlaylistStore.hostOf(pl.url) + "  ·  " + srcType + (if (plMode != PlaylistMode.ALL) "  ·  " + Lang.tr(PlaylistMode.labels[plMode]) else ""),
                    color = if (plMode != PlaylistMode.ALL) Accent2 else Muted, fontSize = 13.sp, maxLines = 1, raw = true)
                // #111: channels, movies and series of this playlist as last loaded (nothing until it is loaded once)
                PlaylistStore.typeCounts(ctx, pl.url)?.let { t ->
                    Text(PlaylistCountLogic.summary(t, Lang.tr("Live TV"), Lang.tr("Filme"), Lang.tr("Serien")), color = Muted, fontSize = 13.sp, maxLines = 1)
                }
                val nb = PlaylistStore.backups(ctx, pl.url).size
                if (nb > 0) Text("Backup-Server: $nb", color = Muted, fontSize = 13.sp, maxLines = 1)
                val down = PlaylistStore.downServers(ctx, pl.url)
                if (down.isNotEmpty()) Text("Nicht erreichbar: " + down.joinToString(", "), color = Color(0xFFFF8A80), fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            // Reload and Edit; everything else is in the edit window (T-048)
            if (PlaylistStore.reloadingOther == pl.url) Text("Wird neu geladen …", color = Accent2, fontSize = 14.sp)
            // Download this playlist again (the main list is reloaded where it is; another one is refreshed in the background)
            // Content mode not "all": one press loads movies and series again (same steps as "Apply" in the edit window)
            if (PlaylistMode.version.let { PlaylistMode.get(ctx, pl.url) } != PlaylistMode.ALL) SmallPill("Alle Inhalte zeigen") {
                PlaylistMode.set(ctx, pl.url, PlaylistMode.ALL)
                if (isActive) PlaylistStore.modeChanged(ctx)
                else PlaylistStore.reloadOtherAsync(ctx, i)
            }
            SmallPill("Neu laden", icon = AIcon.Refresh) { if (isActive) reload() else PlaylistStore.reloadOtherAsync(ctx, i) }
            SmallPill("Bearbeiten") { editing = i }
        }
    }
    PlaylistStore.extraError?.let { Text(it, color = Color(0xFFFF8A80), fontSize = 15.sp) }
    if (editing in PlaylistStore.lists.indices) PlaylistEditDialog(ctx, editing, scope, onAdd) { editing = -1 }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton("+ Weitere Playlist hinzufügen", light = true) { onAdd() }
        PillButton("Aktive Playlist neu laden", icon = AIcon.Refresh) { reload() }
    }
    PlaylistStore.refreshError?.let { Text(Lang.tr("Aktualisierung fehlgeschlagen: {0}").replace("{0}", Lang.tr(it)), color = DS.Danger, fontSize = 15.sp, raw = true) }
    // Stored list broken or incomplete (e.g. a cut-off download): forget everything stored and download it again
    if (PlaylistStore.lists.isNotEmpty()) {
        ConfirmPill("Playlist komplett neu laden") { scope.launch { PlaylistStore.reloadFromScratch(ctx) } }
        Hint("Discards everything stored for the active playlist and downloads it again from the provider. Helps when categories or channels are missing. Name, backup servers and language selection are kept.")
    }
    // The language filter lives on the filter page now (Genres & categories), together with the other filters
    SectionTitle("Sprachen der Inhalte")
    Hint("Which languages are loaded, and which groups and categories are hidden, is set on the page Genres & categories.")
    SectionTitle("Serien")
    ToggleRow("Staffeln zusammenfassen", "Manche Anbieter führen jede Staffel als eigene Serie („Show S01“, „Show S02“). Ein: diese Staffeln erscheinen als eine Serie. Gilt für Xtream-Playlists. Verlauf und „Meine Liste“ dieser Serien beginnen neu; die alten Einträge bleiben erhalten, wenn du es wieder ausschaltest.", AppSettings.mergeSeasons) {
        AppSettings.setMergeSeasons(ctx, it)
        LangFilter.setAndApply(ctx, LangFilter.hidden)   // read the stored list again with the new option
    }
    PillButton("Sprachen der Inhalte öffnen", icon = AIcon.Globe) { onFilter() }
    SectionTitle("Automatisch aktualisieren")
    Hint("Gilt für alle Playlists ohne eigenen Plan. Einen eigenen Plan stellst du bei „Bearbeiten“ einer Playlist ein.")
    val modes = listOf("Bei jedem Start", "Alle paar Stunden", "Täglich", "Wöchentlich", "Nur von Hand")
    SelectRow("Playlist aktualisieren", modes[General.refreshMode], modes, General.refreshMode) { General.setPlan(ctx, mode = it) }
    if (General.refreshMode == 1) {
        val ivs = listOf(3, 6, 12, 24, 48)
        SelectRow("Abstand", "alle ${General.refreshInterval} Stunden", ivs.map { "alle $it Stunden" }, ivs.indexOf(General.refreshInterval).coerceAtLeast(0)) {
            General.setPlan(ctx, interval = ivs[it])
        }
    }
    if (General.refreshMode == 2 || General.refreshMode == 3) {
        if (General.refreshMode == 3) {
            val names = java.text.DateFormatSymbols(Lang.locale()).weekdays
            val dows = listOf(java.util.Calendar.MONDAY, java.util.Calendar.TUESDAY, java.util.Calendar.WEDNESDAY, java.util.Calendar.THURSDAY,
                java.util.Calendar.FRIDAY, java.util.Calendar.SATURDAY, java.util.Calendar.SUNDAY)
            SelectRow("Wochentag", names[General.refreshDow], dows.map { names[it] }, dows.indexOf(General.refreshDow).coerceAtLeast(0)) {
                General.setPlan(ctx, dow = dows[it])
            }
        }
        val hours = (0..23).map { String.format("%02d", it) }
        SelectRow("Stunde", hours[General.refreshHour], hours, General.refreshHour) { General.setPlan(ctx, hour = it) }
        val mins = listOf(0, 15, 30, 45)
        SelectRow("Minute", String.format("%02d", General.refreshMinute), mins.map { String.format("%02d", it) }, mins.indexOf(General.refreshMinute).coerceAtLeast(0)) {
            General.setPlan(ctx, minute = mins[it])
        }
    }
    val nowMs = System.currentTimeMillis()
    Text(
        "Zuletzt aktualisiert: " + (if (General.lastRefresh > 0) dayLabel(General.lastRefresh / 1000) + " " + hhmm(General.lastRefresh / 1000) else "noch nie"),
        color = Muted, fontSize = 14.sp
    )
    SettingsLogic.nextDue(General.plan(), General.lastRefresh, nowMs, General.zone())?.let {
        Text("Nächste Aktualisierung: " + dayLabel(it / 1000) + " " + hhmm(it / 1000), color = Accent2, fontSize = 14.sp)
    }
    Hint("„Bei jedem Start“ lädt die Playlist bei jedem Öffnen der App. Die geplanten Varianten laufen auch im Hintergrund, solange das Gerät eingeschaltet und online ist, und holen verpasste Termine beim nächsten Start nach. „Nur von Hand“ nutzt immer den gespeicherten Stand; Neu laden geht jederzeit mit dem Knopf oben. Die Uhrzeit richtet sich nach deiner Zeitzone unter „Sprache & Region“.")
    Hint("Läuft gerade ein Film oder Sender, wartet die Aktualisierung, bis du fertig bist – so ruckelt nichts.")
    Hint("Zugangsdaten werden nur auf diesem Gerät gespeichert und hier nicht angezeigt. Es ist immer eine Playlist aktiv. Mit „Zur Hauptliste machen“ wechselst du die Liste.")
}

@Composable
internal fun ProfilesPage(ctx: Context, onExit: () -> Unit) {
    var editing by remember { mutableIntStateOf(-1) }
    var name by remember { mutableStateOf("") }
    Profiles.init(ctx)
    // Locked profile (parental control with PIN): switching and editing profiles only after PIN entry
    var unlocked by remember { mutableStateOf(!Parental.profileLocked(ctx, Profiles.active)) }
    var pinErr by remember { mutableStateOf<String?>(null) }
    if (!unlocked) {
        PinPad(
            "PIN eingeben", "Dieses Profil ist durch den Jugendschutz gesperrt. Profile wechseln und bearbeiten geht nur mit der PIN.", pinErr,
            { if (Parental.verifyFor(ctx, Profiles.active, it)) { unlocked = true; pinErr = null } else pinErr = Parental.pinError() },
            { onExit() }
        )
        return
    }
    Text("Aktiv: " + Profiles.activeName(), color = Accent2, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    Hint("Jedes Profil hat eigenen Verlauf, eigene Favoriten, Ansicht, Player-Einstellungen und eigenen Jugendschutz. Playlist, Sprache und Aktualisierung sind für alle gleich.")
    // T-079: PIN flow of one profile: 0 = current PIN (change only), 1 = new PIN, 2 = repeat it
    var pinFor by remember { mutableIntStateOf(-1) }
    var pinStep by remember { mutableIntStateOf(1) }
    var firstPin by remember { mutableStateOf<String?>(null) }
    var pinMsg by remember { mutableStateOf<String?>(null) }
    Profiles.list.toList().forEach { p ->
        val isActive = p.id == Profiles.active
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(DS.RadiusM)).background(if (isActive) DS.Overlay2 else Color(0x12FFFFFF)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            androidx.compose.foundation.text.BasicText(
                Profiles.displayName(p) + if (isActive) "  ·  " + Lang.tr("aktiv") else "",
                modifier = Modifier.weight(1f),
                style = androidx.compose.ui.text.TextStyle(color = if (isActive) Accent2 else Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            if (Parental.hasPinFor(ctx, p.id)) AppIcon(AIcon.Lock, Accent2, size = 22.dp)
            if (!isActive) SmallPill("Wechseln") { Profiles.switchTo(ctx, p.id) }
            SmallPill("Umbenennen") { editing = p.id; name = p.name }
            SmallPill(if (Parental.hasPinFor(ctx, p.id)) "PIN ändern" else "PIN hinzufügen") {
                pinFor = p.id; pinStep = if (Parental.hasPinFor(ctx, p.id)) 0 else 1; firstPin = null; pinMsg = null
            }
            if (!isActive && p.id != 0) ConfirmPill("Löschen") { Profiles.remove(ctx, p.id) }
        }
    }
    if (editing >= 0) {
        Field(name, { name = it }, "Name des Profils")
        PillButton("Name speichern", light = true) { Profiles.rename(ctx, editing, name); editing = -1 }
    }
    // T-079: the PIN is set per profile with its own button (not right after "Add profile")
    if (Profiles.list.size < Profiles.MAX) PillButton("Profil hinzufügen") { Profiles.add(ctx) }
    Hint("Ein Profil mit PIN lässt sich nur mit dieser PIN öffnen. Die PIN setzt du bei dem Profil mit „PIN hinzufügen“. Das Schloss zeigt, welche Profile eine PIN haben.")
    if (pinFor >= 0) {
        val pinName = Profiles.list.firstOrNull { it.id == pinFor }?.let { Profiles.displayName(it) } ?: ""
        val title = when (pinStep) {
            0 -> Lang.tr("Aktuelle PIN für „{0}“").replace("{0}", pinName)
            2 -> Lang.tr("PIN wiederholen")
            else -> Lang.tr("Neue PIN für „{0}“").replace("{0}", pinName)
        }
        PinPad(title, Lang.tr("4 Ziffern. Ein Profil mit PIN öffnest du nur mit dieser PIN."), pinMsg,
            { p ->
                if (pinStep == 0) {
                    if (Parental.verifyFor(ctx, pinFor, p)) { pinStep = 1; pinMsg = null } else { pinMsg = Parental.pinError() }
                } else if (pinStep == 1) {
                    firstPin = p; pinStep = 2; pinMsg = null
                } else {
                    if (ParentalLogic.confirmed(firstPin.orEmpty(), p)) {
                        Parental.setPinFor(ctx, pinFor, p); pinFor = -1; pinMsg = null
                    } else { pinStep = 1; pinMsg = Lang.tr("Die PINs stimmen nicht überein") }
                }
            },
            { pinFor = -1; pinMsg = null }
        )
    }
    ToggleRow("Beim Start fragen: Wer schaut?", "Zeigt beim Öffnen der App die Profilauswahl, sobald es mehr als ein Profil gibt.", Profiles.askAtStart) { Profiles.setAsk(ctx, it) }
    Hint("Beim Wechseln startet die App kurz neu.")
}

/**
 * Own API keys (open source: no key is built in). Without keys the app works, but shows
 * only what the playlist delivers.
 */
@Composable
internal fun ApiKeysPage(ctx: Context) {
    val scope = rememberCoroutineScope()
    var tmdb by remember { mutableStateOf(Config.ownTmdb(ctx)) }
    var omdb by remember { mutableStateOf(Config.ownOmdb(ctx)) }
    var tmdbStatus by remember { mutableStateOf("") }
    var omdbStatus by remember { mutableStateOf("") }
    var osKey by remember { mutableStateOf(Config.OS_KEY) }
    var sdKey by remember { mutableStateOf(Config.SD_KEY) }
    var osStatus by remember { mutableStateOf("") }
    var sdStatus by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    // Phone entry first: the button must be visible without scrolling (its QR block appears right below it)
    ApiKeysPhoneEntry(ctx) { got ->
        // Keep the keys the phone did not send, store the rest; "Speichern und prüfen" then checks them as usual
        got["tmdb"]?.let { tmdb = Config.clean(it); tmdbStatus = "" }
        got["omdb"]?.let { omdb = Config.clean(it); omdbStatus = "" }
        got["os"]?.let { osKey = it; osStatus = "" }
        got["sd"]?.let { sdKey = it; sdStatus = "" }
        Config.save(ctx, tmdb, omdb)
        Config.saveSubs(ctx, osKey, sdKey)
        tmdb = Config.ownTmdb(ctx); omdb = Config.ownOmdb(ctx); osKey = Config.OS_KEY; sdKey = Config.SD_KEY
    }
    Hint("Die App enthält keine eigenen Schlüssel. Mit deinen eigenen, kostenlosen Schlüsseln zeigt sie Poster, Beschreibungen, Besetzung, Trailer, automatische Genres sowie IMDb- und Rotten-Tomatoes-Wertungen. Ohne Schlüssel übernimmt sie Beschreibung, Cover und Bewertung von deinem Anbieter (bei Xtream-Zugängen).")

    SectionTitle("TMDB (Film-Infos)")
    Field(tmdb, { tmdb = it; tmdbStatus = "" }, "TMDB API-Schlüssel (v3)")
    Hint("Kostenlos unter themoviedb.org: Konto anlegen, anmelden, dann Einstellungen > API > API-Schlüssel anfordern und den 32-stelligen „API Key“ eintragen. Dieses Produkt verwendet die TMDB-API, wird aber nicht von TMDB unterstützt oder zertifiziert.")
    if (tmdbStatus.isNotBlank()) Text(tmdbStatus, color = if (tmdbStatus == "Schlüssel gültig") Accent2 else Muted, fontSize = 16.sp)

    SectionTitle("OMDb (IMDb- und Rotten-Tomatoes-Wertung)")
    Field(omdb, { omdb = it; omdbStatus = "" }, "OMDb API-Schlüssel")
    Hint("Kostenlos unter omdbapi.com > API Key (FREE). Danach den Aktivierungslink in der E-Mail anklicken, sonst funktioniert der Schlüssel nicht. Geht auch ohne TMDB-Schlüssel.")
    if (omdbStatus.isNotBlank()) Text(omdbStatus, color = if (omdbStatus == "Schlüssel gültig") Accent2 else Muted, fontSize = 16.sp)

    SectionTitle("Untertitel online suchen")
    Field(osKey, { osKey = it; osStatus = "" }, "OpenSubtitles API-Schlüssel")
    Hint("Kostenlos unter opensubtitles.com: Konto anlegen, dann unter „API consumers“ eine App anlegen und den API-Schlüssel eintragen. Ohne Anmeldung sind nur wenige Downloads pro Tag möglich.")
    if (osStatus.isNotBlank()) Text(osStatus, color = if (osStatus == "Schlüssel gültig") Accent2 else Muted, fontSize = 16.sp)
    Field(sdKey, { sdKey = it; sdStatus = "" }, "SubDL API-Schlüssel")
    Hint("Kostenlos unter subdl.com > Konto > API. Im Player unter „Audio & Untertitel“ > „Untertitel online suchen“ werden beide Dienste gefragt.")
    if (sdStatus.isNotBlank()) Text(sdStatus, color = if (sdStatus == "Schlüssel gültig") Accent2 else Muted, fontSize = 16.sp)

    Hint("Die Schlüssel bleiben nur auf diesem Gerät. Nach dem Eintragen die App einmal neu starten, damit alle Bereiche die Infos laden. Intro- und Abspann-Zeiten kommen von TheIntroDB und brauchen keinen Schlüssel.")
    // Buttons last: text below the last focusable element was cut off at the bottom of the page
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton(if (busy) "Bitte warten …" else "Speichern und prüfen", light = true, icon = AIcon.Check) {
            if (busy) return@PillButton
            busy = true
            Config.save(ctx, tmdb, omdb)
            Config.saveSubs(ctx, osKey, sdKey)
            tmdb = Config.ownTmdb(ctx); omdb = Config.ownOmdb(ctx); osKey = Config.OS_KEY; sdKey = Config.SD_KEY
            scope.launch {
                tmdbStatus = if (tmdb.isEmpty()) "" else KeyCheck.tmdb(tmdb) ?: "Schlüssel gültig"
                omdbStatus = if (omdb.isEmpty()) "" else KeyCheck.omdb(omdb) ?: "Schlüssel gültig"
                osStatus = if (osKey.isEmpty()) "" else KeyCheck.openSubtitles(osKey) ?: "Schlüssel gültig"
                sdStatus = if (sdKey.isEmpty()) "" else KeyCheck.subdl(sdKey) ?: "Schlüssel gültig"
                busy = false
            }
        }
        if (tmdb.isNotEmpty() || omdb.isNotEmpty() || osKey.isNotEmpty() || sdKey.isNotEmpty()) ConfirmPill("Schlüssel entfernen") {
            tmdb = ""; omdb = ""; tmdbStatus = ""; omdbStatus = ""; Config.save(ctx, "", "")
            osKey = ""; sdKey = ""; osStatus = ""; sdStatus = ""; Config.saveSubs(ctx, "", "")
        }
    }
}

/**
 * "Enter on phone" for the API keys: reuses the local phone server ([PhoneImport]) with its /keys page.
 * [onKeys] runs on the main thread with the non-blank keys ("tmdb", "omdb", "os", "sd").
 */
@Composable
internal fun ApiKeysPhoneEntry(ctx: Context, onKeys: (Map<String, String>) -> Unit) {
    var serving by remember { mutableStateOf(false) }
    var received by remember { mutableStateOf(false) }
    val ip = remember { PhoneImport.localIp() }
    val latest by rememberUpdatedState(onKeys)
    val server = remember {
        PhoneImport { }.apply {
            this.onKeys = { keys ->
                android.os.Handler(android.os.Looper.getMainLooper()).post { latest(keys); received = true }
            }
        }
    }
    DisposableEffect(Unit) { onDispose { server.stop() } }
    // One button for both states, so it keeps the focus (swapping it for another block lost the focus and opened the sidebar)
    PillButton(if (serving) "Eingabe am Handy beenden" else "Am Handy eingeben", icon = AIcon.Phone) {
        if (serving) { server.stop(); serving = false } else { received = false; serving = server.start() }
    }
    if (serving) {
        Column(
            Modifier.clip(RoundedCornerShape(DS.RadiusM)).background(Color(0x14FFFFFF)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (ip == null) Text("Das Gerät ist nicht mit einem WLAN verbunden.", color = Color(0xFFFFB86B), fontSize = 16.sp)
            else {
                Text("Am Handy (im selben WLAN) öffnen:", color = Muted, fontSize = 15.sp)
                val addr = "http://$ip:${server.port}/keys"
                Text(addr, color = Accent2, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, raw = true)
                QrWithLabel(addr)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Code", color = Muted, fontSize = 16.sp)
                    Text(server.code, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, raw = true)
                }
                if (received) StatusLine("Schlüssel vom Handy erhalten und gespeichert. Jetzt „Speichern und prüfen“ drücken.")
            }
        }
    }
}

@Composable
internal fun AboutPage(ctx: Context) {
    Text("TVMS Player · Version " + appVersion(ctx), color = Color.White, fontSize = 18.sp)
    Hint("TVMS Player ist ein Player und liefert selbst keine Inhalte. Nutze nur Quellen, für die du eine Berechtigung hast.")
    Hint("Dieses Produkt verwendet die TMDB-API, wird aber nicht von TMDB unterstützt oder zertifiziert. Wertungen: OMDb. Intro-Zeiten: TheIntroDB.")
    Hint("TVMS Player ist freie Software unter der GNU General Public License v3 (GPL-3.0). Verwendete Bibliotheken: AndroidX/Jetpack Compose, Media3 (Apache 2.0), OkHttp, Coil (Apache 2.0), Jellyfin FFmpeg-Decoder (GPL-3.0), Schriften Outfit und Inter (SIL Open Font License).")
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton("Systemeinstellungen der App") {
            runCatching {
                ctx.startActivity(
                    android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:" + ctx.packageName))
                        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_NO_USER_ACTION)
                )
            }
        }
    }
    UpdateSection(ctx)
}

internal fun settingsToast(ctx: Context, message: String) {
    android.widget.Toast.makeText(ctx, Lang.tr(message), android.widget.Toast.LENGTH_SHORT).show()
}

/** "Reset all settings": its own settings tab. The reset only runs after the confirmation dialog. */
@Composable
internal fun ResetAllPage(ctx: Context) {
    var ask by remember { mutableStateOf(false) }
    Hint("Setzt alle Einstellungen auf die Standardwerte zurück: Ansicht, Design, Menü, Player, Ton, Genres, Live TV und mehr. Playlists, Favoriten, Verlauf, Fortsetzen-Positionen und die PIN der Kindersicherung bleiben erhalten. Den Cache leerst du unter Speicher.")
    PillButton("Alle Einstellungen zurücksetzen", light = true, icon = AIcon.Warning) { ask = true }
    Hint("Nur eine Seite zurücksetzen? Jede Einstellungsseite hat unten ihren eigenen Zurücksetzen-Knopf.")
    if (ask) ResetAllDialog(onCancel = { ask = false }) {
        ask = false
        SettingsReset.all(ctx)
        settingsToast(ctx, "Alle Einstellungen wurden zurückgesetzt.")
    }
}

/** Confirmation before everything is reset. Focus starts on "Abbrechen", so a stray OK press cannot reset anything. */
@Composable
internal fun ResetAllDialog(onCancel: () -> Unit, onConfirm: () -> Unit) {
    val cancelFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(100); runCatching { cancelFocus.requestFocus() } }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onCancel,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val shape = RoundedCornerShape(DS.RadiusL)
        Column(
            Modifier.width(560.dp).clip(shape).background(Surf).border(1.dp, DS.Overlay3, shape).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Alle Einstellungen zurücksetzen?", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                "Alle Einstellungen gehen auf die Standardwerte zurück. Playlists, Favoriten, Verlauf und Fortsetzen-Positionen bleiben erhalten. Das lässt sich nicht rückgängig machen.",
                color = Muted, fontSize = DS.TextSmall, lineHeight = 20.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PillButton("Abbrechen", Modifier.focusRequester(cancelFocus), light = true) { onCancel() }
                PillButton("Zurücksetzen") { onConfirm() }
            }
        }
    }
}

/** App update from within the app: the default is the latest release on GitHub. */
@Composable
internal fun UpdateSection(ctx: Context) {
    SectionTitle("App-Aktualisierung")
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var auto by remember { mutableStateOf(AppUpdate.auto(ctx)) }
    val info = AppUpdate.available
    val scope = rememberCoroutineScope()
    Text("Installiert: Version " + AppUpdate.currentName(ctx), color = Muted, fontSize = 16.sp)
    ToggleRow("Automatisch nach Updates suchen", "Bei jedem Start der App, höchstens alle 10 Minuten. Ein neues Update erscheint in der Glocke oben rechts.", auto) { auto = it; AppUpdate.setAuto(ctx, it) }
    // Buttons last: text below the last focusable element was cut off at the bottom of the page
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton(if (busy) "Bitte warten …" else "Jetzt nach Update suchen") {
            if (busy) return@PillButton
            busy = true; status = "Suche …"
            scope.launch {
                AppUpdate.check(ctx)
                    .onSuccess { r -> status = if (r == null) "Du hast die neueste Version." else "Neu: Version ${r.name}" + (if (r.notes.isNotBlank()) " – " + r.notes else "") }
                    .onFailure { status = it.message ?: "Fehler" }
                busy = false
            }
        }
        info?.let { u ->
            PillButton("Herunterladen und installieren") {
                if (busy) return@PillButton
                busy = true
                scope.launch { AppUpdate.downloadAndInstall(ctx, u) { status = it }; busy = false }
            }
        }
    }
    StatusLine(status, color = Muted)
    // B-026: the custom address failed; the built-in one was used (an APK link was cleared)
    if (AppUpdate.customBroken) StatusLine("Die eingetragene Update-Adresse liefert keine Update-Datei. Die App nutzt stattdessen die eingebaute Adresse.", color = Accent2)
    Hint("Updates kommen von der Projektseite auf GitHub. Deine Playlists, Favoriten, der Verlauf und die Einstellungen bleiben bei einem Update erhalten. Android fragt vor der Installation einmal nach.")
    var url by remember { mutableStateOf(AppUpdate.url(ctx).takeIf { it != AppUpdate.DEFAULT_URL }.orEmpty()) }
    LaunchedEffect(AppUpdate.customBroken) { url = AppUpdate.url(ctx).takeIf { it != AppUpdate.DEFAULT_URL }.orEmpty() }
    Field(url, { url = it; AppUpdate.setUrl(ctx, it) }, "Eigene Update-Adresse (leer = GitHub)")
}


/** Private categories (T-028): list with "Nicht mehr privat" and the switch for parental-flagged categories. */
@Composable
internal fun PrivateCatsSection(ctx: Context) {
    PrivateCats.init(ctx)
    SectionTitle("Private Kategorien")
    Hint("Titles from a private category only show inside that category: not in history, continue watching, \"All …\", genres, search or the home pages. Make a category private in Live TV, Movies or Series with the menu key (or a long OK) on the category.")
    ToggleRow(
        "Jugendschutz-Kategorien immer privat",
        "Alles, was der Jugendschutz erkennt, wird wie eine private Kategorie behandelt.",
        PrivateCats.parental
    ) { PrivateCats.setParental(ctx, it) }
    val v = PrivateCats.version
    val keys = remember(v) { PrivateCats.keys.toList() }
    if (keys.isEmpty()) Text("Keine privaten Kategorien.", color = Muted, fontSize = 15.sp)
    else Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (k in keys) {
            val i = k.indexOf('\t')
            val kind = if (i > 0) runCatching { Kind.valueOf(k.substring(0, i)) }.getOrNull() else null
            val group = if (i > 0) k.substring(i + 1) else k
            val kindLabel = when (kind) { Kind.LIVE -> "Live TV"; Kind.MOVIE -> "Filme"; Kind.SERIES -> "Serien"; null -> "" }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(Lang.tr(kindLabel) + "  ·  " + group, color = Color.White, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 560.dp))
                if (kind != null) SmallPill("Nicht mehr privat") { privateToggle(ctx, kind, group) }
            }
        }
    }
}
