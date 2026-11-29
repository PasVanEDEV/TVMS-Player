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

internal class Cat(val icon: AIcon, val title: String, val sub: String)

internal val CATS = listOf(
    Cat(AIcon.Gear, "Allgemein", "Start, Beenden, Autostart"),
    Cat(AIcon.Globe, "Sprache & Region", "Sprache, Uhrzeit, Zeitzone"),
    Cat(AIcon.Grid, "Ansicht", "Kartengröße, Seitenleiste, Raster"),
    Cat(AIcon.Sparkle, "Design und Farbe", "Farben, Schrift, Animationen"),
    Cat(AIcon.Lists, "Menü", "Reihenfolge und Einträge"),
    Cat(AIcon.Play, "Player", "Spulen, Intro, Qualität, defekte Links"),
    Cat(AIcon.Music, "Ton & Untertitel", "Sprachen, CC, Untertitel-Stil"),
    Cat(AIcon.Tag, "Genres & Kategorien", "Automatische Genres, Kategorien"),
    Cat(AIcon.Live, "Live-TV & Guide", "TV-Programm, Senderlisten, Erinnerungen"),
    Cat(AIcon.Download, "Playlists", "Verwalten, Sprachen, Aktualisieren"),
    Cat(AIcon.Person, "Profile", "Verlauf, Favoriten, Jugendschutz je Person"),
    Cat(AIcon.Star, "API-Schlüssel", "TMDB, IMDb, Rotten Tomatoes, Untertitel"),
    Cat(AIcon.Lock, "Jugendschutz", "PIN, Inhalte ab 18"),
    Cat(AIcon.Storage, "Speicher", "Cache, Verlauf, Fortsetzen"),
    Cat(AIcon.Pulse, "Diagnose", "Status und Fehlersuche"),
    Cat(AIcon.Download, "Import & Trakt", "Letterboxd, MyAnimeList, Trakt"),
    Cat(AIcon.Live, "Boomer Mode", "Ganz einfach: große Kacheln zum Auswählen"),
    Cat(AIcon.Sliders, "Startseite anpassen", "Reihen und Widgets wählen und ordnen"),
    Cat(AIcon.Live, "Sports Hub", "Sportarten, Wettbewerbe, Hinweise, Bereiche"),
    Cat(AIcon.Info, "Über TVMS Player", "Version, Quellen, Updates"),
    // Resets every settings tab at once (each tab 0..8 has its own reset for just that tab)
    Cat(AIcon.Warning, "Alles zurücksetzen", "Alle Einstellungen auf Standard")
    // TVMS Player: the upstream donation page (PayPal / Ko-Fi links of the original developer) is removed
)

/** Open a settings page directly (e.g. profile circle at the top with only one profile: page "Profiles"). */
object SettingsNav {
    const val PROFILES = 10
    const val HOME = 17
    /** "Reset all settings" page; the donate page is always the last one (one after this). */
    const val RESET_ALL = 20
    /** T-049d: Settings > Sports Hub. */
    const val SPORT = 18
    var openPage by androidx.compose.runtime.mutableIntStateOf(-1)
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun SettingsHub(onAdd: () -> Unit, reload: () -> Unit) {
    val ctx = LocalContext.current
    var page by remember { mutableIntStateOf(-1) }
    var last by remember { mutableIntStateOf(0) }
    LaunchedEffect(SettingsNav.openPage) {
        val p = SettingsNav.openPage
        if (p >= 0) { SettingsNav.openPage = -1; last = p; page = p }
    }
    val cardFocus = remember { List(CATS.size) { if (it == 0) ContentFocus.req else FocusRequester() } }
    val backFocus = remember { FocusRequester() }
    // T-077: the page scrolls in edge mode while the settings are open (see SmoothSpec in MainActivity)
    DisposableEffect(Unit) {
        FocusScrollMode.edgeOnly = true
        onDispose { FocusScrollMode.edgeOnly = false }
    }
    BackHandler(enabled = page >= 0) { page = -1 }
    LaunchedEffect(page) {
        runCatching { if (page < 0) cardFocus[last].requestFocus() else backFocus.requestFocus() }
    }

    // No verticalScroll of its own: the settings tab sits in a LazyColumn that scrolls itself.
    Column(Modifier.padding(horizontal = DS.PageX, vertical = dpx(20)), verticalArrangement = Arrangement.spacedBy(dpx(18))) {
        if (page < 0) {
            // Round 15: in the style of the home screen (tiles with an own color per area, calm font, white focus)
            Column(verticalArrangement = Arrangement.spacedBy(dpx(4))) {
                Text("Einstellungen", color = Color.White, fontSize = spx(38), fontWeight = FontWeight.ExtraBold)
                Text("Alles rund um Aussehen, Wiedergabe und Konto", color = Tok.TextLow, fontSize = spx(16))
            }
            // T-050b: 4 columns and smaller tiles, so more settings areas are visible at once
            CATS.chunked(4).forEachIndexed { r, row ->
                Row(horizontalArrangement = Arrangement.spacedBy(dpx(12))) {
                    row.forEachIndexed { c, cat ->
                        val idx = r * 4 + c
                        SettingsCard(cat, idx, Modifier.weight(1f).focusRequester(cardFocus[idx])) { last = idx; page = idx }
                    }
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dpx(18))) {
                SettingsBack(Modifier.focusRequester(backFocus)) { page = -1 }
                Text(CATS[page].title, color = Color.White, fontSize = spx(36), fontWeight = FontWeight.ExtraBold)
            }
            // T-077: Down at the last control goes to the Back arrow (no wrap, no page jump); the page only moves when a control is cut off
            val fm = LocalFocusManager.current
            Column(
                Modifier.onKeyEvent { e ->
                    if (e.type == KeyEventType.KeyDown && e.key == Key.DirectionDown) {
                        if (!fm.moveFocus(FocusDirection.Down)) runCatching { backFocus.requestFocus() }
                        true
                    } else false
                }.fillMaxWidth().clip(RoundedCornerShape(dpx(18))).background(Color(0x0DFFFFFF))
                    .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(dpx(18))).padding(dpx(26)),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            when (page) {
                0 -> GeneralPage(ctx)
                1 -> RegionPage(ctx)
                2 -> ViewPage(ctx)
                3 -> DesignPage(ctx)
                4 -> MenuPage(ctx)
                5 -> PlayerPage(ctx)
                6 -> AudioPage(ctx)
                7 -> FilterPage(ctx)
                8 -> LivePage(ctx)
                9 -> PlaylistPage(ctx, onAdd, reload) { page = 7 }
                10 -> ProfilesPage(ctx) { page = -1 }
                11 -> ApiKeysPage(ctx)
                12 -> ParentalPage(ctx) { page = -1 }
                13 -> StoragePage(ctx)
                14 -> DiagPage(ctx, reload)
                15 -> ListImportPage(ctx)
                16 -> BoomerPage(ctx) { page = -1 }
                SettingsNav.HOME -> HomeLayoutPage(ctx)
                SettingsNav.SPORT -> SportSettingsPage(ctx)
                19 -> AboutPage(ctx)
                SettingsNav.RESET_ALL -> ResetAllPage(ctx)
            }
            // Every settings tab ends with a way back to the defaults. It resets only the settings of the tab that is open.
            if (SettingsResetLogic.hasReset(page)) {
                SectionTitle("Zurücksetzen")
                ConfirmPill("Diese Seite zurücksetzen") {
                    SettingsReset.page(ctx, page)
                    settingsToast(ctx, "Diese Seite wurde zurückgesetzt.")
                }
                Hint("Setzt nur die Einstellungen dieser Seite auf die Standardwerte zurück. Alle anderen Seiten bleiben unverändert. Um alles auf einmal zurückzusetzen, nutze Einstellungen > Alles zurücksetzen.")
            }
            Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/** Color per area: same structure as the home screen tiles (gradient, icon in the area color, arrow). */
internal fun catColors(i: Int): Triple<Color, Color, Color> {
    val h = (i * 360f / CATS.size + 18f) % 360f
    return Triple(Color.hsv(h, 0.62f, 0.34f), Color.hsv(h, 0.70f, 0.14f), Color.hsv(h, 0.45f, 1f))
}

@Composable
internal fun SettingsCard(cat: Cat, idx: Int, modifier: Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val s by animateFloatAsState(if (f) focusScale(1.04f) else 1f, label = "sc")
    val shape = RoundedCornerShape(dpx(14))
    val (c1, c2, ink) = catColors(idx)
    Row(
        modifier.height(dpx(84)).graphicsLayer { scaleX = s; scaleY = s }.clip(shape)
            .background(Brush.horizontalGradient(listOf(c1, c2)))
            .border(if (f) 3.dp else 1.dp, if (f) Color.White else ink.copy(alpha = .22f), shape)
            .onFocusChanged { f = it.isFocused }
            .trackFocus()
            .clickable(onClick = onClick)
            .padding(horizontal = dpx(20)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dpx(16))
    ) {
        Box(Modifier.size(dpx(48)).clip(CircleShape).background(ink.copy(alpha = .16f)), contentAlignment = Alignment.Center) {
            AppIcon(cat.icon, ink, size = dpx(28))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dpx(3))) {
            Text(cat.title, color = Color.White, fontSize = spx(20), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(cat.sub, color = Tok.TextMid, fontSize = spx(13), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        AppIcon(AIcon.Right, Color.White, size = dpx(18))
    }
}

/** Back button of the sub pages: round button like in the header. */
@Composable
internal fun SettingsBack(modifier: Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    Box(
        modifier.size(dpx(52)).clip(CircleShape)
            .background(if (f) DS.FocusFill else Tok.Glass)
            .border(1.dp, if (f) DS.FocusFill else Color(0x26FFFFFF), CircleShape)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { AppIcon(AIcon.Left, if (f) DS.FocusInk else Color.White, size = dpx(24)) }
}

@Composable
internal fun RegionPage(ctx: Context) {
    val langOpts = listOf("Automatisch (Gerät)") + I18nCore.NATIVE
    val li = if (General.lang.isBlank()) 0 else I18nCore.CODES.indexOf(General.lang) + 1
    SectionTitle("Sprache")
    SelectRow("Sprache der App", if (li == 0) "Automatisch (Gerät)" else I18nCore.NATIVE[li - 1], langOpts, li) {
        General.setLang(ctx, if (it == 0) "" else I18nCore.CODES[it - 1])
    }
    Hint("Alle Menüs und Hinweise erscheinen in dieser Sprache. Beschreibungen, Besetzung und Titel-Infos kommen von TMDB und werden in derselben Sprache geladen, sobald du einen Titel öffnest. Namen von Sendern, Filmen und Kategorien stammen von deinem Anbieter und bleiben unverändert.")
    SectionTitle("Uhrzeit")
    val fmts = listOf("Automatisch (Gerät)", "24 Stunden (14:30)", "12 Stunden (2:30 PM)")
    SelectRow("Zeitformat", fmts[General.timeFmt], fmts, General.timeFmt) { General.setTimeFmt(ctx, it) }
    val zoneOpts = SettingsLogic.ZONES.map { if (it.id.isEmpty()) "Systemzeit (Gerät: " + java.util.TimeZone.getDefault().id + ")" else it.label }
    val zi = SettingsLogic.ZONES.indexOfFirst { it.id == General.tzId }.coerceAtLeast(0)
    SelectRow("Zeitzone", zoneOpts[zi], zoneOpts, zi) { General.setTz(ctx, SettingsLogic.ZONES[it].id) }
    Text("Uhrzeit jetzt: " + hhmm(System.currentTimeMillis() / 1000), color = Accent2, fontSize = 16.sp)
    Hint("Gilt für alle Uhrzeiten, zum Beispiel im TV-Guide und in der Live-TV-Infoleiste. „Systemzeit“ nutzt die Einstellung deines Geräts. Zeigt die App Uhrzeiten falsch an, steht dein Fernseher vermutlich auf UTC; wähle dann hier deine Zeitzone.")
}

@Composable
internal fun ParentalPage(ctx: Context, onExit: () -> Unit) {
    // Steps of the PIN entry: 0 = none, 1 = unlock, 2 = new PIN, 3 = confirm new PIN, 4 = old PIN when removing
    var step by remember { mutableIntStateOf(if (Parental.pinSet && !Parental.unlocked) 1 else 0) }
    var first by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    DisposableEffect(Unit) { onDispose { Parental.unlocked = false } }
    // Counting via regex over all titles: in the background, not while drawing
    val src = PlaylistStore.channels
    val hideNow = Parental.hideAdult
    val hiddenCount by produceState(0, Parental.version, src, hideNow) {
        value = if (hideNow) 0 else withContext(Dispatchers.Default) { src.count { ParentalLogic.isAdult(it.group, it.title) } }
    }
    when (step) {
        1 -> PinPad("PIN eingeben", "Die Jugendschutz-Einstellungen sind mit einer PIN geschützt.", err,
            {
                if (Parental.verify(ctx, it)) { Parental.unlocked = true; err = null; step = 0 }
                else err = Parental.pinError()
            },
            { onExit() })
        2 -> PinPad("Neue PIN festlegen", "Wähle eine 4-stellige PIN.", err, { first = it; err = null; step = 3 }, { step = 0 })
        3 -> PinPad("PIN bestätigen", "Gib die PIN noch einmal ein.", err,
            { if (it == first) { Parental.setPin(ctx, it); Parental.unlocked = true; err = null; step = 0 } else { err = "Die PINs stimmen nicht überein"; step = 2 } },
            { step = 0 })
        5 -> PinPad("Aktuelle PIN eingeben", "Zum Ändern die bisherige PIN eingeben.", err,
            { if (Parental.verify(ctx, it)) { err = null; step = 2 } else err = Parental.pinError() },
            { err = null; step = 0 })
        // Removing the PIN asks for the current PIN again, so it is protected like changing it
        4 -> PinPad("PIN eingeben", "Die Jugendschutz-Einstellungen sind mit einer PIN geschützt.", err,
            {
                if (Parental.verify(ctx, it)) { Parental.clearPin(ctx); err = null; step = 0 }
                else err = Parental.pinError()
            },
            { err = null; step = 0 })
        else -> {
            ToggleRow(
                "Inhalte für Erwachsene ausblenden",
                "Blendet Kategorien und Titel mit Begriffen wie XXX, Adult oder 18+ in der ganzen App aus: Startseite, Suche, Listen und Live-TV.",
                Parental.hideAdult
            ) { Parental.setHide(ctx, it) }
            if (Parental.hideAdult) Text("Der Schutz ist aktiv.", color = Accent2, fontSize = 15.sp)
            else Text(if (hiddenCount > 0) "$hiddenCount Einträge in deiner Playlist würden ausgeblendet." else "Kein Erwachsenen-Inhalt erkannt.", color = Muted, fontSize = 15.sp)
            // Only adult content off the home pages; Live TV, categories and search keep it
            if (!Parental.hideAdult) ToggleRow(
                "Erwachsenen-Inhalte nie auf den Startseiten",
                "Zeigt Titel und Sender für Erwachsene nie in den Reihen der Startseiten (Start, Filme, Serien), auch nicht unter „Zuletzt geschaut“ oder „Weiter schauen“. In Live TV, in den Kategorien und in der Suche bleiben sie erreichbar.",
                Parental.homeHide
            ) { Parental.setHomeHide(ctx, it) }
            PrivateCatsSection(ctx)
            SectionTitle("PIN")
            Text(if (Parental.pinSet) "PIN ist gesetzt" else "Keine PIN gesetzt", color = if (Parental.pinSet) Accent2 else Muted, fontSize = 16.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // #82: changing an existing PIN asks for the current PIN first (step 5), like removing it
                PillButton(if (Parental.pinSet) "PIN ändern" else "PIN festlegen", light = !Parental.pinSet) { err = null; step = if (Parental.pinSet) 5 else 2 }
                if (Parental.pinSet) PillButton("PIN entfernen") { err = null; step = 4 }
            }
            Hint("Mit einer PIN lässt sich der Schutz nur nach Eingabe der PIN ändern. Die Erkennung arbeitet mit Stichwörtern in Kategorie- und Titelnamen und ist kein vollständiger Filter. Beim Zurücksetzen aller Einstellungen bleibt die PIN erhalten.")
        }
    }
}

@Composable
internal fun GeneralPage(ctx: Context) {
    var tick by remember { mutableIntStateOf(0) }
    SectionTitle("Start")
    ToggleRow(
        "Beim Einschalten des Geräts öffnen",
        "TVMS Player startet automatisch, sobald der Fernseher oder die Box hochgefahren ist.",
        General.autoStart
    ) { on ->
        General.setAutoStart(ctx, on)
        if (on && !canStartFromBoot(ctx)) openOverlaySettings(ctx)
    }
    val granted = remember(tick, General.autoStart) { canStartFromBoot(ctx) }
    if (General.autoStart) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconLabel(
                if (granted) AIcon.Check else AIcon.Warning,
                if (granted) "Berechtigung erteilt" else "Berechtigung „Über anderen Apps einblenden“ fehlt",
                if (granted) Accent2 else Color(0xFFFFB454), 15.sp, iconSize = 16.dp, maxLines = 2
            )
            if (!granted) SmallPill("Einstellung öffnen") { openOverlaySettings(ctx) }
            SmallPill("Prüfen") { tick++; reportOverlayState(ctx) }
        }
        Hint("Ab Android 10 erlaubt das System den Autostart nur mit dieser Berechtigung. Manche Geräte (z. B. einzelne Fire-TV-Modelle) blockieren den Autostart trotzdem; das kann die App nicht ändern.")
    }
    val tabs = listOf("Start", "Filme", "Serien", "Live TV", "Suche", "TV-Guide")
    // B-032: "TV guide" is shown as chosen; the other choices as the app will really open them (hidden areas fall back)
    val shown = if (General.startTab == SettingsLogic.START_GUIDE) SettingsLogic.START_GUIDE
        else SettingsLogic.resolveStartTab(General.startTab, AppSettings.menuOrder.toList(), AppSettings.menuHidden.toList())
    // B-031: with "Start" hidden the app may start on an area outside this list (e.g. Sports): show its name, tick nothing
    SelectRow("Startseite", tabs.getOrNull(shown) ?: MENU_LABELS[shown], tabs, if (shown in tabs.indices) shown else -1) { General.setStartTab(ctx, it) }
    Hint("Diese Seite öffnet sich beim Start der App. Versteckte Menüpunkte sind nicht wählbar.")
    ToggleRow("Letzten Sender beim Start abspielen", "Wenn du zuletzt Live TV gesehen hast, läuft dieser Sender direkt nach dem Start.", General.resumeLive) { General.setResumeLive(ctx, it) }
    ToggleRow("Letzten Film / letzte Serie beim Start fortsetzen", "Wenn du zuletzt einen Film oder eine Serie gesehen hast, läuft sie nach dem Start an der gemerkten Stelle weiter (bei einer fertigen Folge mit der nächsten).", General.resumeVod) { General.setResumeVod(ctx, it) }
    ToggleRow("Filme und Serien direkt zu den Kategorien", "„Filme“ und „Serien“ im Menü öffnen sofort die Kategorien statt der Startseite des Bereichs. Zurück führt zur Startseite des Bereichs.", General.vodCats) { General.setVodCats(ctx, it) }

    SectionTitle("Bedienung")
    ToggleRow("Tastatur des Geräts in der Suche", "Aus: die eingebaute Tastatur der App. An: die Tastatur deines Geräts (z. B. Gboard) mit allen Sprachen, Sprachfunktion und Einfügen. Mit OK auf das Suchfeld wird sie geöffnet.", AppSettings.systemKeyboard) { AppSettings.setSystemKeyboard(ctx, it) }
    ToggleRow("Beenden bestätigen", "Auf der Startseite muss „Zurück“ zweimal gedrückt werden, damit die App nicht aus Versehen schließt.", General.confirmExit) { General.setConfirmExit(ctx, it) }
    // #95: the device's screensaver or sleep timer is blocked while the app is open (window flag, see ScreenAwake)
    ToggleRow("Bildschirm beim Stöbern wach halten", "An: Der Fernseher geht nicht in den Bildschirmschoner oder Ruhezustand, solange die App offen ist. Aus: nur während der Wiedergabe.", General.keepAwakeBrowse) { General.setKeepAwakeBrowse(ctx, it) }
    // T-070: device performance (Automatic / Weak device / Strong device), see DevicePerfLogic
    val perfNames = listOf("Automatisch", "Schwaches Gerät", "Starkes Gerät")
    SelectRow("Geräteleistung", perfNames[DevicePerf.mode], perfNames, DevicePerf.mode) { DevicePerf.set(ctx, it) }
    Hint("Schwaches Gerät: keine Animationen, kein Hintergrundbild, keine Vorschau, kleinere Bilder und weniger Arbeit im Hintergrund – für Sticks und Boxen, die ruckeln. Starkes Gerät: alles an, auch bei wenig Arbeitsspeicher. Automatisch: spart bei wenig Arbeitsspeicher nur, was man nicht sieht.")
    ToggleRow("Trailer automatisch abspielen", "Auf der Detailseite startet der Trailer nach 2 Sekunden hinter dem Titel, solange die Knöpfe oben ausgewählt sind. Braucht einen TMDB-Schlüssel.", General.trailerPreview) { General.setTrailerPreview(ctx, it) }
    ToggleRow("Trailer auf der Startseite", "Auf der Startseite startet der Trailer des ausgewählten Titels nach 2 Sekunden hinter dem großen Bild. Braucht einen TMDB-Schlüssel.", General.trailerHome) { General.setTrailerHome(ctx, it) }
    // Phone/tablet: landscape (the UI is built for the TV)
    if (MobilePrefs.isMobile(ctx)) {
        val act = generateSequence<Context>(ctx) { (it as? android.content.ContextWrapper)?.baseContext }.filterIsInstance<android.app.Activity>().firstOrNull()
        ToggleRow("Auf dem Handy im Querformat", "Die App ist für den Fernseher gebaut und wirkt quer am besten. Aus: dreht mit dem Gerät. Im Player: Tippen zeigt die Steuerung, Doppeltippen links/rechts spult, in der Mitte Pause.", MobilePrefs.landscape) {
            if (act != null) MobilePrefs.set(act, it)
        }
    }
    DnsSection(ctx)
    VpnSection(ctx)
}

internal fun canStartFromBoot(ctx: Context): Boolean =
    android.os.Build.VERSION.SDK_INT < 29 || android.provider.Settings.canDrawOverlays(ctx)

/** Opens the overlay permission screen; falls back to the app details and the general settings (Fire TV has no overlay screen). */
internal fun openOverlaySettings(ctx: Context) {
    val pkg = android.net.Uri.parse("package:" + ctx.packageName)
    val intents = listOf(
        android.content.Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkg),
        android.content.Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION),
        android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkg),
        android.content.Intent(android.provider.Settings.ACTION_SETTINGS)
    )
    for (i in intents) {
        try {
            ctx.startActivity(i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
            return
        } catch (e: Exception) { /* try the next fallback */ }
    }
    android.widget.Toast.makeText(ctx, Lang.tr("Dieses Gerät bietet die Einstellung nicht an. Autostart funktioniert evtl. trotzdem."), android.widget.Toast.LENGTH_LONG).show()
}

/** Shows the result of the permission check so the "Prüfen" button gives visible feedback. */
internal fun reportOverlayState(ctx: Context) {
    val msg = if (canStartFromBoot(ctx)) "Berechtigung erteilt. Der Autostart ist bereit."
    else "Berechtigung fehlt noch. Bitte „Einstellung öffnen“ wählen und TVMS Player erlauben."
    android.widget.Toast.makeText(ctx, Lang.tr(msg), android.widget.Toast.LENGTH_LONG).show()
}

@Composable
internal fun StoragePage(ctx: Context) {
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    // Sizes and deleting run in the background: the metadata folder can contain tens of thousands of files
    var sizes by remember { mutableStateOf(List(General.AREAS.size) { 0L }) }
    LaunchedEffect(tick) { sizes = withContext(Dispatchers.IO) { General.AREAS.map { General.areaSize(ctx, it) } } }
    SettingsTabs(listOf("Zwischenspeicher", "Verlauf", "Sicherung", "Downloads"), "storage") { tab ->
    if (tab == 0) {
    General.AREAS.forEachIndexed { i, a ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(Modifier.width(420.dp)) {
                Text(a.name + "  ·  " + SettingsLogic.fmtBytes(sizes[i]), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(a.note, color = Muted, fontSize = 13.sp)
            }
            ConfirmPill("Leeren") { scope.launch { withContext(Dispatchers.IO) { General.clearArea(ctx, a) }; tick++ } }
        }
    }
    Text("Gesamt: " + SettingsLogic.fmtBytes(sizes.sum()), color = Accent2, fontSize = 15.sp)
    Hint("Geleerte Daten lädt die App bei Bedarf neu. Titel-Infos und Bilder erscheinen danach kurz später. Der Playlist-Zwischenspeicher macht den Start schnell; ohne ihn wartet die App auf den Download.")
    }
    if (tab == 1) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ConfirmPill("Suchverlauf löschen") { AppSettings.clearSearch(ctx) }
        ConfirmPill("Zuletzt geschaut löschen") { General.clearHistory(ctx) }
        ConfirmPill("Weiterschauen löschen") { General.clearResume(ctx) }
    }
    Hint("Meine Liste und Favoriten bleiben immer erhalten.")
    }
    if (tab == 3) DownloadsSettings(ctx)
    if (tab == 2) {
    var backupMsg by remember { mutableStateOf<String?>(null) }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton("Sicherung erstellen") {
            scope.launch {
                val f = withContext(Dispatchers.IO) { Backup.export(ctx) }
                backupMsg = if (f != null) "Gespeichert: " + f.absolutePath else "Sicherung fehlgeschlagen."
            }
        }
        ConfirmPill("Sicherung wiederherstellen") {
            scope.launch {
                val n = withContext(Dispatchers.IO) { Backup.restore(ctx) }
                if (n >= 0) Profiles.restart(ctx) else backupMsg = "Keine gültige Sicherung gefunden."
            }
        }
    }
    // Share: save the backup to a freely chosen place (Google Drive, Downloads, USB …) or load it from there
    val saveAs = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val txt = Backup.exportText(ctx, false) ?: return@runCatching false
                    ctx.contentResolver.openOutputStream(uri, "wt")?.use { it.write(txt.toByteArray(Charsets.UTF_8)) } != null
                }.getOrDefault(false)
            }
            backupMsg = if (ok) "Sicherung gespeichert." else "Sicherung fehlgeschlagen."
        }
    }
    // Same, but with playlists and logins: for the second device (contains passwords, keep the file private)
    val saveAsFull = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val txt = Backup.exportText(ctx, true) ?: return@runCatching false
                    ctx.contentResolver.openOutputStream(uri, "wt")?.use { it.write(txt.toByteArray(Charsets.UTF_8)) } != null
                }.getOrDefault(false)
            }
            backupMsg = if (ok) "Sicherung gespeichert." else "Sicherung fehlgeschlagen."
        }
    }
    val loadFrom = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val n = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@runCatching -1
                    if (bytes.size > 4 * 1024 * 1024) -1 else Backup.restoreText(ctx, String(bytes, Charsets.UTF_8))
                }.getOrDefault(-1)
            }
            if (n >= 0) Profiles.restart(ctx) else backupMsg = "Keine gültige Sicherung gefunden."
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton("Sicherung mit Playlists speichern …") {
            try { saveAsFull.launch("ipvio_backup_full.json") }
            catch (e: Exception) { backupMsg = "Auf diesem Gerät gibt es keine Dateiauswahl. Nutze die Übertragung im WLAN." }
        }
        PillButton("Sicherung speichern unter …") {
            try { saveAs.launch("ipvio_backup.json") }
            catch (e: Exception) { backupMsg = "Auf diesem Gerät gibt es keine Dateiauswahl. Nutze „Sicherung erstellen“." }
        }
        ConfirmPill("Sicherung aus Datei laden …") {
            try { loadFrom.launch(arrayOf("*/*")) }
            catch (e: Exception) { backupMsg = "Auf diesem Gerät gibt es keine Dateiauswahl." }
        }
    }
    StatusLine(backupMsg, fontSize = 14.sp, modifier = Modifier.widthIn(max = 680.dp))
    Hint("„Speichern unter“ lässt dich den Ort wählen, zum Beispiel Google Drive, Downloads oder einen USB-Stick – so nimmst du die Sicherung auf ein anderes Gerät mit.")
    Hint("Gesichert werden Einstellungen, Favoriten, Verlauf, Weiterschauen und Profile. Playlists und Zugangsdaten sind nur in „Sicherung mit Playlists“ enthalten (die Datei enthält Passwörter, gib sie nicht weiter). Beim Wiederherstellen startet die App neu. Auf einem neuen Gerät geht das gleich beim Hinzufügen der ersten Playlist.")
    TransferSection(ctx)
    }
    }
}

@Composable
internal fun MenuPage(ctx: Context) {
    Hint("Verschiebe Einträge mit den Pfeil-Knöpfen oder blende sie aus. Einstellungen bleibt immer sichtbar. Ist Start ausgeblendet, übernimmt der erste sichtbare Eintrag seine Rolle (Startseite, Home-Taste, Zurück).")
    AppSettings.menuOrder.forEach { id ->
        // key(id): the row (and the focus on its arrow) moves together with the entry, so the cursor follows it
        androidx.compose.runtime.key(id) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(MENU_LABELS[id], color = if (id in AppSettings.menuHidden) Muted else Color.White,
                    fontSize = 17.sp, modifier = Modifier.width(190.dp))
                SmallPill("", icon = AIcon.Up) { AppSettings.moveMenu(ctx, id, -1) }
                SmallPill("", icon = AIcon.Down) { AppSettings.moveMenu(ctx, id, 1) }
                if (id != MenuLogic.SETTINGS) { val hidden = id in AppSettings.menuHidden; SmallPill(if (hidden) "versteckt" else "sichtbar", icon = if (hidden) AIcon.EyeOff else AIcon.Eye) { AppSettings.toggleMenu(ctx, id) } }
            }
        }
    }
    PillButton("Standard-Reihenfolge wiederherstellen") { AppSettings.setMenuDefault(ctx) }
}

@Composable
internal fun LivePage(ctx: Context) {
    var url by remember { mutableStateOf(Xmltv.customUrl(ctx)) }
    val all = PlaylistStore.channels
    val chCount = Xmltv.channelCount
    val counts by produceState(0 to 0, all, chCount) {
        value = withContext(Dispatchers.Default) { val live = all.filter { it.kind == Kind.LIVE }; live.size to live.count { Epg.supported(it) } }
    }
    val xtream = counts.second
    Text("TV-Programm (EPG)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text("Programm bei $xtream von ${counts.first} Sendern möglich", color = Muted, fontSize = 15.sp)
    Text("XMLTV: ${Xmltv.status}", color = Accent2, fontSize = 15.sp)
    ToggleRow("Genre-Kategorien in Live TV", "Sport, Filme, Dokumentationen, Kinder, Nachrichten und Musik stehen vor den Kategorien deines Anbieters. Aus = nur die Kategorien deines Anbieters, in seiner Reihenfolge, direkt nach „Alle Sender“.", LiveSettings.genres) { LiveSettings.setGenres(ctx, it) }
    // B-029: hide fixed entries of the Live TV menu
    LiveSettings.init(ctx)
    val menuHidden = LiveSettings.menuHidden
    CheckSelectRow(
        "Einträge im Live-TV-Menü",
        Lang.tr("{0} von {1} sichtbar").replace("{0}", LiveMenuLogic.shownCount(menuHidden).toString()).replace("{1}", LiveMenuLogic.KEYS.size.toString()),
        LiveMenuLogic.LABELS, LiveMenuLogic.KEYS.indices.filter { LiveMenuLogic.KEYS[it] !in menuHidden }.toSet()
    ) { i -> LiveSettings.setMenuHidden(ctx, LiveMenuLogic.toggle(LiveSettings.menuHidden, LiveMenuLogic.KEYS[i])) }
    Hint("Ausgeblendete Einträge verschwinden nur aus dem Menü links in Live TV.")
    ToggleRow("Sender-Qualitäten bündeln", "Derselbe Sender in 8K, 4K, FHD, HD und SD erscheint als eine Zeile. OK startet die beste Qualität, die anderen wählst du im Menü des Senders (OK gedrückt halten).", General.bundleLive) { General.setBundleLive(ctx, it) }
    val rowSizes = listOf("Klein", "Normal", "Groß")
    SelectRow("Senderzeilen", rowSizes[General.channelRowSize], rowSizes, General.channelRowSize) { General.setChannelRowSize(ctx, it) }
    Hint("Kleinere Zeilen zeigen mehr Sender auf einmal, das hilft auf großen Fernsehern. Größere Zeilen lassen sich aus der Ferne leichter lesen.")
    Hint("Die App sucht die Programmdaten automatisch (Xtream-Schnittstelle oder XMLTV-Adresse aus der Playlist). Wenn dein Anbieter eine eigene XMLTV-Adresse nennt, trage sie hier ein.")
    Field(url, { url = it }, "https://…/xmltv.php?username=…&password=…")
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton("Speichern & laden", light = true) {
            Xmltv.setCustom(ctx, url)
            Xmltv.start(ctx, PlaylistStore.epgUrls, PlaylistStore.channels)
        }
        PillButton("Neu laden") { Xmltv.start(ctx, PlaylistStore.epgUrls, PlaylistStore.channels) }
    }
    Spacer(Modifier.height(4.dp))
    Text("Favoriten: ${Library.favs.size} Sender · ${CatFavs.list.size} Kategorien", color = Color.White, fontSize = 17.sp)
    Hint("Sender als Favorit: auf dem Sender OK gedrückt halten > „Zu Favoriten“. Kategorie als Favorit: auf der Kategorie OK gedrückt halten.")
    ChannelListsSection(ctx)
    CatchupSection()
    LiveBufferSection(ctx)
    PlayerButtonsSection(ctx)   // T-062
    ReminderSettingsSection(ctx)
}
