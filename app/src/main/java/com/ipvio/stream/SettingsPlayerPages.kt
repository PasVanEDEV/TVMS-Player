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

// Settings pages: player, design, diagnostics, audio and subtitles. Moved out of SettingsHub.kt (U-4a).

@Composable
internal fun PlayerPage(ctx: Context) {
    SettingsTabs(listOf("Wiedergabe", "Intro und nächste Folge", "Uhr im Bild", "Netzwerk und Bildrate", "Zusatzbild", "Quelle & Qualität"), "player") { tab ->
    if (tab == 0) {
    val steps = listOf(5, 10, 15, 30, 60)
    val hides = listOf(3, 4, 5, 6, 8, 10, 15)
    SelectRow("Sprung links/rechts", "${AppSettings.seekStep} s", steps.map { "$it s" }, steps.indexOf(AppSettings.seekStep).coerceAtLeast(0)) {
        AppSettings.setPlayer(ctx, AppSettings.skipIntro, AppSettings.showInfo, steps[it])
    }
    val asp = General.ASPECT_NAMES
    SelectRow("Standard-Bildformat", asp[General.defaultAspect], asp, General.defaultAspect) { General.setAspect(ctx, it) }
    SelectRow("Steuerleiste ausblenden nach", "${AppSettings.hideSec} s", hides.map { "$it s" }, hides.indexOf(AppSettings.hideSec).coerceAtLeast(0)) {
        AppSettings.setPlayerExtra(ctx, AppSettings.autoNext, hides[it], AppSettings.showEndTime, AppSettings.autoSkipIntro)
    }
    ToggleRow("Stream-Info am Start", "Zeigt kurz Auflösung, Ton und Format beim Abspielen von Filmen und Serien.", AppSettings.showInfo) {
        AppSettings.setPlayer(ctx, AppSettings.skipIntro, it, AppSettings.seekStep)
    }
    ToggleRow("Endzeit anzeigen", "Zeigt, um wie viel Uhr der Film voraussichtlich endet.", AppSettings.showEndTime) {
        AppSettings.setPlayerExtra(ctx, AppSettings.autoNext, AppSettings.hideSec, it, AppSettings.autoSkipIntro)
    }
    }
    if (tab == 1) {
    ToggleRow("Intro überspringen anbieten", "Zeigt bei Serien einen Knopf „Intro überspringen“, wenn Intro-Zeiten bekannt sind.", AppSettings.skipIntro) {
        AppSettings.setPlayer(ctx, it, AppSettings.showInfo, AppSettings.seekStep)
    }
    ToggleRow("Intro automatisch überspringen", "Überspringt bekannte Intros ohne Rückfrage.", AppSettings.autoSkipIntro) {
        AppSettings.setPlayerExtra(ctx, AppSettings.autoNext, AppSettings.hideSec, AppSettings.showEndTime, it)
    }
    ToggleRow("Nächste Folge automatisch", "Startet die nächste Folge nach dem Abspann von selbst.", AppSettings.autoNext) {
        AppSettings.setPlayerExtra(ctx, it, AppSettings.hideSec, AppSettings.showEndTime, AppSettings.autoSkipIntro)
    }
    ToggleRow("Abspann automatisch überspringen", "Startet die nächste Folge, sobald der Abspann beginnt. Geht nur, wenn für die Serie Abspann-Zeiten bekannt sind (TheIntroDB); sonst bleibt es beim Hinweis in den letzten 30 Sekunden.", AppSettings.autoSkipOutro) {
        AppSettings.setAutoOutro(ctx, it)
    }
    }
    if (tab == 2) {
    if (AppSettings.clockOn) { Text("Vorschau", color = Muted, fontSize = 14.sp); ClockSample() }
    ToggleRow("Uhrzeit im Bild", "Zeigt die aktuelle Uhrzeit beim Abspielen in einer Ecke (nicht, solange die Steuerleiste offen ist).", AppSettings.clockOn) {
        AppSettings.setClock(ctx, it, AppSettings.clockPos, AppSettings.clockOpacity, AppSettings.clockSize)
    }
    if (AppSettings.clockOn) {
        val poss = listOf("Oben rechts", "Oben links", "Unten rechts", "Unten links")
        SelectRow("Uhrzeit: Ort", poss[AppSettings.clockPos], poss, AppSettings.clockPos) {
            AppSettings.setClock(ctx, true, it, AppSettings.clockOpacity, AppSettings.clockSize)
        }
        val ops = listOf(20, 30, 40, 50, 60, 70, 80, 90, 100)
        SelectRow("Uhrzeit: Schrift-Deckkraft", "${AppSettings.clockOpacity} %", ops.map { "$it %" }, ops.indexOf(AppSettings.clockOpacity).let { if (it < 0) 5 else it }) {
            AppSettings.setClock(ctx, true, AppSettings.clockPos, ops[it], AppSettings.clockSize)
        }
        val sizes = listOf("Klein", "Mittel", "Groß")
        SelectRow("Uhrzeit: Größe", sizes[AppSettings.clockSize], sizes, AppSettings.clockSize) {
            AppSettings.setClock(ctx, true, AppSettings.clockPos, AppSettings.clockOpacity, it)
        }
        ToggleRow("Uhrzeit: Hintergrund", "Dunkler Kasten hinter der Uhr. Aus = nur die Zahlen.", AppSettings.clockBg) {
            AppSettings.setClockBg(ctx, it, AppSettings.clockBgOpacity)
        }
        if (AppSettings.clockBg) {
            val bops = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100)
            SelectRow("Uhrzeit: Hintergrund-Deckkraft", "${AppSettings.clockBgOpacity} %", bops.map { "$it %" }, bops.indexOf(AppSettings.clockBgOpacity).let { if (it < 0) 3 else it }) {
                AppSettings.setClockBg(ctx, true, bops[it])
            }
        }
        Hint("Die Uhr folgt der Zeitzone und dem 12/24-Stunden-Format aus den Einstellungen. Im Player geht es auch über Einstellungen > Uhrzeit.")
    }
    }
    if (tab == 3) {
    val bufNames = listOf("Automatisch", "Normal", "Groß", "Sehr groß")
    SelectRow("Puffer (bei langsamem Internet)", bufNames[AppSettings.bufferMode], bufNames, AppSettings.bufferMode) { AppSettings.setBufferMode(ctx, it) }
    Hint("Ein größerer Puffer lädt mehr Film im Voraus und verhindert Ruckeln bei schwacher Leitung; dafür dauert der Start etwas länger und es wird mehr Speicher gebraucht. „Automatisch“ beginnt normal und vergrößert den Puffer von selbst, wenn es mehrfach ruckelt (aktuell Stufe ${AppSettings.bufferLearned}). Gilt ab dem nächsten gestarteten Titel.")
    ToggleRow("Bildrate anpassen", "Passt die Bildwiederholrate des Fernsehers an den Film an (z. B. 24 Bilder), wenn der Fernseher das ohne Bildaussetzer kann. Bei Fire TV zusätzlich in den Geräteeinstellungen „Originale Bildrate anpassen“ prüfen.", AppSettings.autoFps) {
        AppSettings.setAutoFps(ctx, it)
    }
    Hint("Intro-Zeiten stammen aus der Community-Datenbank TheIntroDB und gibt es nicht für jede Serie. Die Stream-Info erscheint nur bei Filmen und Serien.")
    }
    if (tab == 4) {
    DualPrefs.init(ctx)
    SelectRow("Anordnung", DualPrefs.ARRANGE_NAMES[DualPrefs.split], DualPrefs.ARRANGE_NAMES, DualPrefs.split) { DualPrefs.set(ctx, split = it) }
    SelectRow("Fenstergröße", DualPrefs.SIZE_NAMES[DualPrefs.size], DualPrefs.SIZE_NAMES, DualPrefs.size) { DualPrefs.set(ctx, size = it) }
    SelectRow("Position", DualPrefs.CORNER_NAMES[DualPrefs.corner], DualPrefs.CORNER_NAMES, DualPrefs.corner) { DualPrefs.set(ctx, corner = it) }
    Hint("Gilt für Bild-in-Bild. Deine Auswahl wird gespeichert.")
    }
    if (tab == 5) {
    SourceSettingsSection(ctx)
    DeadLinksSection(ctx)
    }
    }
}

@Composable
internal fun DesignPage(ctx: Context) {
    fun save(accent: Int = Look.accentIdx, custom: Int = Look.custom, bg: Int = Look.bgIdx, motion: Int = Look.motionChoice, scale: Int = Look.uiScale, custom2: Int = Look.custom2) =
        AppSettings.setLook(ctx, accent, custom, bg, motion, scale, custom2)
    fun col(rgb: Int) = Color(0xFF000000.toInt() or rgb)
    // Show the preview at the top right (fixed, does not scroll along); show highlighted colors only there
    DisposableEffect(Unit) {
        DesignPreview.clear(); DesignPreview.visible = true
        onDispose { DesignPreview.visible = false; DesignPreview.clear() }
    }
    // When moving on, "focus gone" may arrive only after "focus there" of the next entry: clear only the own preview
    fun hover(on: Boolean, label: String, set: () -> Unit) {
        if (on) { DesignPreview.clear(); set(); DesignPreview.label = label }
        else if (DesignPreview.label == label) DesignPreview.clear()
    }

    // Space stays on the right for the preview
    Column(Modifier.padding(end = DesignPreview.WIDTH + 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
    SettingsTabs(listOf("Farbthema", "Hintergrund", "Animationen", "Anzeigegröße", "Bildschirm anpassen", "Schriftart"), "design") { tab ->
    if (tab == 0) {
    Look.DESIGNS.chunked(3).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row.forEach { d ->
                val a = Look.ACCENTS[d.accent.coerceIn(0, Look.ACCENTS.lastIndex)]
                val on = Look.accentIdx == d.accent && Look.bgIdx == d.bg
                ChoiceChip(d.name, on, listOf(col(a.fill), col(a.highlight)),
                    onFocus = { hover(it, Lang.tr(d.name)) { DesignPreview.accent = d.accent; DesignPreview.bg = d.bg } }) { save(accent = d.accent, bg = d.bg) }
            }
        }
    }
    Hint("Ein Klick stellt Farbe und Hintergrund passend ein. Darunter kannst du alles weiter von Hand ändern.")
    SectionTitle("Farbthema")
    val ids = Look.ACCENTS.indices.toList() + Look.CUSTOM
    ids.chunked(2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row.forEach { i ->
                if (i == Look.CUSTOM) {
                    val c2 = if (Look.custom2 >= 0) Look.custom2 else Look.autoHighRgb()
                    ChoiceChip("Eigene Farben", Look.accentIdx == i, listOf(col(Look.custom), col(c2)),
                        onFocus = { hover(it, Lang.tr("Eigene Farben")) { DesignPreview.accent = i } }) { save(accent = i) }
                } else {
                    val p = Look.ACCENTS[i]
                    ChoiceChip(p.name, Look.accentIdx == i, listOf(col(p.fill), col(p.highlight)),
                        onFocus = { hover(it, Lang.tr(p.name)) { DesignPreview.accent = i } }) { save(accent = i) }
                }
            }
        }
    }

    if (Look.accentIdx == Look.CUSTOM) {
        SectionTitle("Eigene Farben")
        // Both colors freely selectable: first select the color above, then swatch or hex code
        var slot by remember { mutableIntStateOf(0) }
        val c2 = if (Look.custom2 >= 0) Look.custom2 else Look.autoHighRgb()
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ChoiceChip("Farbe 1 · Flächen", slot == 0, listOf(col(Look.custom))) { slot = 0 }
            ChoiceChip(if (Look.custom2 >= 0) "Farbe 2 · Hervorhebung" else "Farbe 2 · automatisch", slot == 1, listOf(col(c2))) { slot = 1 }
        }
        val current = if (slot == 0) Look.custom else c2
        fun pick(rgb: Int) { if (slot == 0) save(custom = rgb) else save(custom2 = rgb) }
        Look.SWATCHES.chunked(8).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { c ->
                    Swatch(c, c == current, onFocus = { on ->
                        hover(on, ThemeMath.hexOf(c)) { if (slot == 0) DesignPreview.custom = c else DesignPreview.custom2 = c }
                    }) { pick(c) }
                }
            }
        }
        var hex by remember(slot, current) { mutableStateOf(ThemeMath.hexOf(current)) }
        val parsed = ThemeMath.parseHex(hex)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.width(240.dp)) { Field(hex, { hex = it.take(7) }, "#RRGGBB") }
            PillButton(if (parsed != null) "Übernehmen" else "Ungültig", light = parsed != null) { parsed?.let { pick(it) } }
            if (slot == 1 && Look.custom2 >= 0) PillButton("Automatisch") { save(custom2 = -1) }
        }
        if (Look.custom2 >= 0 && ThemeMath.contrast(Look.custom2, Look.BGS[Look.bgIdx.coerceIn(0, Look.BGS.lastIndex)].bg) < 3.0) {
            Text("Farbe 2 ist auf diesem Hintergrund schwer lesbar.", color = Color(0xFFFFB454), fontSize = 15.sp)
        }
        Hint("Farbe 1 färbt Knöpfe, Balken und markierte Flächen – die Schrift darauf wird automatisch hell oder dunkel, damit sie lesbar bleibt. Farbe 2 färbt Hervorhebungen, Rahmen und farbige Schrift. „Automatisch“ berechnet Farbe 2 passend zu Farbe 1.")
    }

    }
    if (tab == 1) {
    Look.BGS.indices.chunked(2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row.forEach { i ->
                val b = Look.BGS[i]
                ChoiceChip(b.name, Look.bgIdx == i, listOf(Color(0xFF000000.toInt() or b.surf2)),
                    onFocus = { hover(it, Lang.tr(b.name)) { DesignPreview.bg = i } }) { save(bg = i) }
            }
        }
    }

    }
    if (tab == 2) {
    // Round 14: choice as fields (like the colors) – highlighting shows the effect in the preview, OK adopts it
    SectionTitle("Animationen")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Look.MOTION.forEachIndexed { i, n ->
            ChoiceChip(n, Look.motionChoice == i, onFocus = { hover(it, Lang.tr(n)) { DesignPreview.motion = i } }) { save(motion = i) }
        }
    }
    // T-070: the choice is kept, but "Weak device" switches the animations off
    if (DevicePerf.reduceVisuals) Hint("Aus, solange bei „Geräteleistung“ „Schwaches Gerät“ gewählt ist (Einstellungen > Allgemein).")
    }
    if (tab == 3) {
    Look.SCALES.indices.chunked(3).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row.forEach { i ->
                val n = Look.SCALES[i]
                ChoiceChip(n, Look.uiScale == i, onFocus = { hover(it, Lang.tr(n)) { DesignPreview.scale = i } }) { save(scale = i) }
            }
        }
    }
    val cfg = LocalConfiguration.current
    val factor = ThemeMath.uiFactor(Look.uiScale, cfg.screenWidthDp, cfg.screenHeightDp)
    Hint("Oberfläche aktuell ×" + String.format(java.util.Locale.US, "%.2f", factor) + " (Bildschirm " + cfg.screenWidthDp + " dp breit).")
    Hint("Standard ist 85 %: mehr Inhalt, Elemente bleiben gut lesbar. „Automatisch“ vergrößert die App auf sehr breiten Bildschirmen.")
    Hint("Animationen „Aus“ schaltet die Vergrößerung beim Fokus ab, „Dezent“ macht sie schwächer. Das schont schwache Geräte.")

    }
    if (tab == 4) {
    var calibrate by remember { mutableStateOf(false) }
    PillButton("Bildschirmrand einstellen", light = true, icon = AIcon.Sliders) { calibrate = true }
    Hint("Zeigt einen Rahmen mit vier Ecken am Fernseher: Stelle den Rand ein, bis alle vier Ecken sichtbar sind. Hilft, wenn dein Fernseher Menü oder Texte am Rand abschneidet.")
    if (calibrate) FitCalibration { calibrate = false }
    ToggleRow("Uhr anzeigen", null, General.showClock) { General.setShowClock(ctx, it) }
    }
    if (tab == 5) {
    General.FONTS.indices.chunked(3).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row.forEach { i ->
                val n = General.FONTS[i]
                ChoiceChip(n, General.fontIdx == i, onFocus = { hover(it, Lang.tr(n)) { DesignPreview.font = i } }) { General.setFont(ctx, i) }
            }
        }
    }
    Hint("Outfit (Standard) und Inter sind in die App eingebaut, die übrigen Schriften stammen von deinem Gerät.")
    SectionTitle("Schriftgröße")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        General.TEXT_SCALES.forEachIndexed { i, n ->
            ChoiceChip(n, General.textScaleIdx == i, onFocus = { hover(it, Lang.tr(n)) { DesignPreview.textScale = i } }) { General.setTextScale(ctx, i) }
        }
    }
    Hint("Fünf klare Systemschriften, die auf jedem Gerät vorhanden sind. Die Schriftgröße wirkt zusätzlich zur Anzeigegröße.")
    }
    }
    }
}

/** Diagnostics report as label and value pairs (T-055). The TV page and the phone page both show it. */
internal fun diagReportLines(ctx: Context): List<Pair<String, String>> {
    val cfg = ctx.resources.configuration
    val items = PlaylistStore.channels
    val counts = Triple(items.count { it.kind == Kind.LIVE }, items.count { it.kind == Kind.MOVIE }, items.count { it.kind == Kind.SERIES })
    val version = runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "?"
    val dens = ctx.resources.displayMetrics.density
    val err = Diag.lastError?.let { it + "  (" + DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(Diag.lastErrorAt)) + ")" } ?: "keiner seit dem Start"
    return listOf(
        "Version" to version,
        "Installiert" to runCatching { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(ctx.packageManager.getPackageInfo(ctx.packageName, 0).lastUpdateTime)) }.getOrDefault("?"),
        "Sprache" to (Lang.code() + " · Index " + Lang.index),
        // The density goes after the translated pattern: with the number inside, "Dichte" matched no dictionary row
        "Bildschirm" to Lang.tr("${cfg.screenWidthDp} × ${cfg.screenHeightDp} dp · Dichte") + " " + "%.2f".format(java.util.Locale.US, dens),
        "Playlist" to (PlaylistStore.lists.getOrNull(PlaylistStore.active)?.name ?: "keine"),
        "Inhalte" to "${counts.first} Sender · ${counts.second} Filme · ${counts.third} Serien",
        "Ladezustand" to (if (PlaylistStore.loading) "lädt …" else PlaylistStore.error ?: "bereit"),
        "Programm (EPG)" to "${Xmltv.status} · ${Xmltv.channelCount} Sender",
        "Metadaten" to (if (MetaRepo.enabled()) (if (Classifier.running) "lädt ${Classifier.progress}/${Classifier.total}" else "aktiv") else "kein TMDB-Schlüssel"),
        "Speicher" to (Mem.totalMb(ctx).toString() + " MB · " + listOf("wenig", "mittel", "viel")[Mem.tier(ctx)]) +
            " · heap " + Runtime.getRuntime().maxMemory() / 1_000_000 + " MB · list budget " + PlaylistStore.budget() / 1_000_000 + " MB",
        "Letzter Fehler" to err,
        "Fehler seit Start" to Diag.errorCount.toString(),
        "Log" to Diag.history.joinToString("\n") { DateFormat.getTimeInstance(DateFormat.MEDIUM).format(Date(it.first)) + "  " + it.second },
        "Bildschirm wach" to (if (ScreenAwake.isOn) Lang.tr("an") + " (" + ScreenAwake.reasons + ")" else Lang.tr("aus")) +
            ScreenAwake.history.joinToString("") {
                "\n" + DateFormat.getTimeInstance(DateFormat.MEDIUM).format(Date(it.first)) + "  " +
                    DiagLogic.awakeEntry(it.second, Lang.tr("an"), Lang.tr("aus"))
            },
        "Weiterschauen" to (ResumeLog.also { it.init(ctx) }.lines.take(12).joinToString("\n") { ResumeLog.display(it) }.ifBlank { "noch nichts gemerkt" }),
        // B-053: kept across restarts, so a "too large" report can still be read after the app was closed
        "Letzter Speicher-Stopp" to (CrashLog.lastMemStop(ctx)?.let { it.first + "  (" + DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(it.second)) + ")" } ?: "keiner"),
        "Letzter Absturz" to (CrashLog.last(ctx)?.let { it.first + "  (" + DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(it.second)) + ")" } ?: "keiner")
    )
}

@Composable
internal fun DiagPage(ctx: Context, reload: () -> Unit) {
    val lines = diagReportLines(ctx)
    val shown = lines.filter { it.first != "Log" || it.second.isNotEmpty() }
    // T-079: the report to the phone uses the transfer page of "Auf ein anderes Gerät übertragen" (its report entry shows the whole report)
    var serving by remember { mutableStateOf(false) }
    val ip = remember { PhoneImport.localIp() }
    val server = remember { PhoneImport { }.apply { crash = { phoneDiagReport(ctx) } } }
    DisposableEffect(Unit) { onDispose { server.stop() } }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton("Bericht kopieren") {
            val text = DiagLogic.reportText(shown) { Lang.tr(it) }
            runCatching {
                val cm = ctx.getSystemService(android.content.ClipboardManager::class.java)
                cm?.setPrimaryClip(android.content.ClipData.newPlainText("TVMS Diagnose", text))
            }
        }
        if (!serving) PillButton("Am Handy öffnen", light = true, icon = AIcon.Phone) { serving = server.start() }
        else PillButton("Am Handy beenden", light = true) { server.stop(); serving = false }
        PillButton("Playlist neu laden", light = true, icon = AIcon.Refresh) { reload() }
    }
    if (serving) {
        Column(
            Modifier.clip(RoundedCornerShape(DS.RadiusM)).background(Color(0x14FFFFFF)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (ip == null) Text("Das Gerät ist nicht mit einem WLAN verbunden.", color = Color(0xFFFFB86B), fontSize = 16.sp)
            else {
                Text("Am Handy (im selben WLAN) öffnen:", color = Muted, fontSize = 15.sp)
                val addr = "http://$ip:${server.port}/transfer"
                Text(addr, color = Accent2, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, raw = true)
                QrWithLabel(addr)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Code", color = Muted, fontSize = 16.sp)
                    Text(server.code, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, raw = true)
                }
                Text("Auf dem Handy: „Letzten Absturzbericht anzeigen“ öffnen. Dort steht der ganze Bericht als Text und lässt sich markieren und kopieren.", color = Muted, fontSize = 14.sp)
            }
        }
    }
    Hint("Der Bericht enthält keine Adressen, Benutzernamen oder Passwörter. „Bericht kopieren“ legt ihn nur in die Zwischenablage des Fernsehers. Zum Schicken am Handy nutze „Am Handy öffnen“.")
    // T-079: the whole report is one focus stop. Up and Down scroll it; at the top or the bottom the focus leaves the box.
    // Before, every line was a focus stop, so the remote needed many presses to get to the end.
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var logFocused by remember { mutableStateOf(false) }
    Box(
        Modifier.fillMaxWidth().height(380.dp)
            .clip(RoundedCornerShape(DS.RadiusM))
            .background(Color(0x0DFFFFFF))
            .border(2.dp, if (logFocused) Color.White else Color.Transparent, RoundedCornerShape(DS.RadiusM))
            .padding(16.dp)
            .onFocusChanged { logFocused = it.isFocused }
            .focusable()
            .onPreviewKeyEvent { e ->
                if (e.type != KeyEventType.KeyDown || (e.key != Key.DirectionDown && e.key != Key.DirectionUp)) return@onPreviewKeyEvent false
                val down = e.key == Key.DirectionDown
                if (down && scroll.value >= scroll.maxValue) false
                else if (!down && scroll.value <= 0) false
                else { scope.launch { scroll.animateScrollBy(if (down) 160f else -160f) }; true }
            }
            .verticalScroll(scroll)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            shown.forEach { (k, v) ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(k, color = Muted, fontSize = 16.sp, modifier = Modifier.width(170.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        v.split("\n").forEach { line -> Text(line, color = Color.White, fontSize = 16.sp, modifier = Modifier.widthIn(max = 640.dp)) }
                    }
                }
            }
        }
    }
}

/** Text for the phone page (T-055): the last crash report if there is one, then the whole diagnostics report. */
internal fun phoneDiagReport(ctx: Context): String {
    // Labels in the language of the TV (T-055); values are the device's own texts
    val crash = ImportFiles.crashText(ctx)?.takeIf { it.isNotBlank() }?.let { Lang.tr("Letzter Absturz") + "\n" + it + "\n\n" } ?: ""
    return crash + DiagLogic.reportText(diagReportLines(ctx).filter { it.first != "Log" || it.second.isNotEmpty() }) { Lang.tr(it) }
}

@Composable
internal fun AudioPage(ctx: Context) {
    TrackSettingsSection(ctx)
    AudioLevelSettingsSection(ctx)
    // Round 14: subtitle style with live preview. Highlighting shows the effect immediately in the picture above, OK adopts it.
    Text("Untertitel-Stil", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    var pSize by remember { mutableStateOf<Int?>(null) }
    var pColor by remember { mutableStateOf<Int?>(null) }
    var pBg by remember { mutableStateOf<Int?>(null) }
    var pEdge by remember { mutableStateOf<Int?>(null) }
    SubtitlePreview(pSize ?: AppSettings.subSize, pColor ?: AppSettings.subColor, pBg ?: AppSettings.subBg, pEdge ?: AppSettings.subEdge)
    fun setSub(size: Int = AppSettings.subSize, color: Int = AppSettings.subColor, bg: Int = AppSettings.subBg, edge: Int = AppSettings.subEdge) =
        AppSettings.setSub(ctx, size, color, bg, edge)
    SubChoiceRow("Größe", SubStyle.SIZES.map { it.first }, AppSettings.subSize, { i -> pSize = i }) { setSub(size = it) }
    SubChoiceRow("Farbe", SubStyle.COLORS.map { it.first }, AppSettings.subColor, { i -> pColor = i }) { setSub(color = it) }
    SubChoiceRow("Hintergrund", SubStyle.BGS.map { it.first }, AppSettings.subBg, { i -> pBg = i }) { setSub(bg = it) }
    SubChoiceRow("Rand", SubStyle.EDGES, AppSettings.subEdge, { i -> pEdge = i }) { setSub(edge = it) }
    Hint("Rand: „Schatten“ legt einen weichen dunklen Schatten unter die Schrift, „Kontur“ zeichnet einen schwarzen Rand rundherum (besser lesbar auf hellem Bild), „Kein“ lässt die Schrift pur.")
}

/** A row of choice fields; [onProbe] gets the highlighted entry (null = none highlighted). */
@Composable
internal fun SubChoiceRow(title: String, names: List<String>, selected: Int, onProbe: (Int?) -> Unit, onPick: (Int) -> Unit) {
    Text(title, color = Muted, fontSize = 15.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        names.forEachIndexed { i, n ->
            ChoiceChip(n, selected == i, onFocus = { on -> if (on) onProbe(i) else onProbe(null) }) { onPick(i) }
        }
    }
}

/** Small "TV picture" with a subtitle line in the chosen style. */
@Composable
internal fun SubtitlePreview(size: Int, color: Int, bg: Int, edge: Int) {
    val shape = RoundedCornerShape(DS.RadiusM)
    Box(
        Modifier.fillMaxWidth().height(170.dp).clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF8FA3B8), Color(0xFF3B4A5C), Color(0xFFB89B72))))
            .border(1.dp, DS.Overlay3, shape),
        contentAlignment = Alignment.BottomCenter
    ) {
        AppIcon(AIcon.Play, Color(0x33FFFFFF), Modifier.align(Alignment.Center), 46.dp)
        // Shadow = dark soft shadow to the lower right; outline = black rim all around (drawn as offset copies), so both look different
        val shadow = if (edge == 1) androidx.compose.ui.graphics.Shadow(Color.Black, androidx.compose.ui.geometry.Offset(4f, 4f), 6f) else null
        val txt = "So sehen deine Untertitel aus"
        val fs = (20 * SubStyle.SIZES[size.coerceIn(0, SubStyle.SIZES.lastIndex)].second).sp
        Box(
            Modifier.padding(bottom = 16.dp).background(Color(SubStyle.BGS[bg.coerceIn(0, SubStyle.BGS.lastIndex)].second.toInt()))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            if (edge == 2) for ((dx, dy) in OUTLINE_OFFSETS) Text(txt, color = Color.Black, fontSize = fs, modifier = Modifier.offset(dx.dp, dy.dp))
            Text(
                txt, color = Color(SubStyle.COLORS[color.coerceIn(0, SubStyle.COLORS.lastIndex)].second.toInt()), fontSize = fs,
                style = androidx.compose.ui.text.TextStyle(shadow = shadow)
            )
        }
    }
}

internal val OUTLINE_OFFSETS = listOf(-1.5f to 0f, 1.5f to 0f, 0f to -1.5f, 0f to 1.5f, 1f to 1f, -1f to -1f, 1f to -1f, -1f to 1f)
