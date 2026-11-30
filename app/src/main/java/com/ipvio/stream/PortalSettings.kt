package com.ipvio.stream

import android.content.Context

/**
 * TVMS (B-028): the app settings the management portal shows under "Settings".
 *
 * Every entry uses the same German text key and the same setter as the row on the TV (Settings > General, Player,
 * Sound & subtitles, Live TV & guide), so a change in the portal is exactly the same as pressing that row on the TV and
 * all texts are already translated. Values are ints: a toggle is 0/1, a choice is the index into [Entry.options].
 */
internal object PortalSettings {
    class Entry(
        val id: String,
        val label: String,
        val desc: String?,
        /** null = on/off switch. */
        val options: List<String>?,
        /** true = options are shown as they are (numbers), not translated. */
        val raw: Boolean,
        val get: () -> Int,
        val set: (Context, Int) -> Unit,
        /** Hidden while another setting makes it meaningless (like on the TV). */
        val shown: () -> Boolean = { true }
    )

    class Section(val title: String, val entries: List<Entry>)

    private fun toggle(id: String, label: String, desc: String?, get: () -> Boolean, set: (Context, Boolean) -> Unit, shown: () -> Boolean = { true }) =
        Entry(id, label, desc, null, false, { if (get()) 1 else 0 }, { c, v -> set(c, v == 1) }, shown)

    private fun choice(id: String, label: String, options: List<String>, raw: Boolean, get: () -> Int, set: (Context, Int) -> Unit, shown: () -> Boolean = { true }) =
        Entry(id, label, null, options, raw, get, set, shown)

    private val SEEK = listOf(5, 10, 15, 30, 60)
    private val HIDES = listOf(3, 4, 5, 6, 8, 10, 15)
    // Option lists shared with the TV rows (B-036)
    private val CLOCK_POS = listOf("Oben rechts", "Oben links", "Unten rechts", "Unten links")
    private val CLOCK_OPS = listOf(20, 30, 40, 50, 60, 70, 80, 90, 100)
    private val CLOCK_BG_OPS = listOf(20, 30, 40, 50, 60, 70, 80, 90)
    private val SIZES3 = listOf("Klein", "Mittel", "Groß")
    private val HERO = listOf(0, 6, 9, 15)
    private val GRID_COLS = (3..10).toList()
    private val GRID_ROWS = (2..8).toList()
    private val CARD_W = (110..220 step 10).toList()
    private val FIT = (0..10).toList()
    private val REFRESH_IV = listOf(3, 6, 12, 24, 48)
    private val REFRESH_MIN = listOf(0, 15, 30, 45)
    private val DOWS = listOf(java.util.Calendar.MONDAY, java.util.Calendar.TUESDAY, java.util.Calendar.WEDNESDAY, java.util.Calendar.THURSDAY,
        java.util.Calendar.FRIDAY, java.util.Calendar.SATURDAY, java.util.Calendar.SUNDAY)
    private fun pct(l: List<Int>) = l.map { "$it %" }
    private fun idx(l: List<Int>, v: Int, fallback: Int = 0) = l.indexOf(v).let { if (it < 0) fallback else it }

    /** B-036: stores the portal reads that are otherwise loaded only when their TV page opens (each loads once). */
    fun prepare(c: Context) {
        runCatching { PlaybackPrefs.init(c); DeadLinks.init(c); Reminders.init(c); DualPrefs.init(c); BrowsePrefs.init(c); CatPrefs.init(c) }
        runCatching { SidebarPrefs.init(c); AudioLevel.init(c); SportAlerts.init(c); SportHubPrefs.init(c); PrivateCats.init(c) }
        autoUpdate = runCatching { AppUpdate.auto(c) }.getOrDefault(true)
    }

    val SECTIONS: List<Section> by lazy { listOf(
        Section("Allgemein", listOf(
            choice("start", "Startseite", listOf("Start", "Filme", "Serien", "Live TV", "Suche", "TV-Guide"), false, { General.startTab }, { c, v -> General.setStartTab(c, v) }),
            toggle("resumeLive", "Letzten Sender beim Start abspielen", "Wenn du zuletzt Live TV gesehen hast, läuft dieser Sender direkt nach dem Start.",
                { General.resumeLive }, { c, v -> General.setResumeLive(c, v) }),
            toggle("resumeVod", "Letzten Film / letzte Serie beim Start fortsetzen", "Wenn du zuletzt einen Film oder eine Serie gesehen hast, läuft sie nach dem Start an der gemerkten Stelle weiter (bei einer fertigen Folge mit der nächsten).",
                { General.resumeVod }, { c, v -> General.setResumeVod(c, v) }),
            toggle("vodCats", "Filme und Serien direkt zu den Kategorien", "„Filme“ und „Serien“ im Menü öffnen sofort die Kategorien statt der Startseite des Bereichs. Zurück führt zur Startseite des Bereichs.",
                { General.vodCats }, { c, v -> General.setVodCats(c, v) }),
            toggle("autoStart", "Beim Einschalten des Geräts öffnen", "TVMS Player startet automatisch, sobald der Fernseher oder die Box hochgefahren ist.",
                { General.autoStart }, { c, v -> General.setAutoStart(c, v) }),
            toggle("sysKeyboard", "Tastatur des Geräts in der Suche", "Aus: die eingebaute Tastatur der App. An: die Tastatur deines Geräts (z. B. Gboard) mit allen Sprachen, Sprachfunktion und Einfügen. Mit OK auf das Suchfeld wird sie geöffnet.",
                { AppSettings.systemKeyboard }, { c, v -> AppSettings.setSystemKeyboard(c, v) }),
            toggle("confirmExit", "Beenden bestätigen", "Auf der Startseite muss „Zurück“ zweimal gedrückt werden, damit die App nicht aus Versehen schließt.",
                { General.confirmExit }, { c, v -> General.setConfirmExit(c, v) }),
            toggle("awake", "Bildschirm beim Stöbern wach halten", "An: Der Fernseher geht nicht in den Bildschirmschoner oder Ruhezustand, solange die App offen ist. Aus: nur während der Wiedergabe.",
                { General.keepAwakeBrowse }, { c, v -> General.setKeepAwakeBrowse(c, v) }),
            choice("perf", "Geräteleistung", listOf("Automatisch", "Schwaches Gerät", "Starkes Gerät"), false, { DevicePerf.mode }, { c, v -> DevicePerf.set(c, v) }),
            toggle("trailer", "Trailer automatisch abspielen", "Auf der Detailseite startet der Trailer nach 2 Sekunden hinter dem Titel, solange die Knöpfe oben ausgewählt sind. Braucht einen TMDB-Schlüssel.",
                { General.trailerPreview }, { c, v -> General.setTrailerPreview(c, v) }),
            toggle("trailerHome", "Trailer auf der Startseite", "Auf der Startseite startet der Trailer des ausgewählten Titels nach 2 Sekunden hinter dem großen Bild. Braucht einen TMDB-Schlüssel.",
                { General.trailerHome }, { c, v -> General.setTrailerHome(c, v) })
        )),
        Section("Player", listOf(
            choice("seek", "Sprung links/rechts", SEEK.map { "$it s" }, true, { SEEK.indexOf(AppSettings.seekStep).coerceAtLeast(0) },
                { c, v -> AppSettings.setPlayer(c, AppSettings.skipIntro, AppSettings.showInfo, SEEK[v]) }),
            choice("aspect", "Standard-Bildformat", General.ASPECT_NAMES, false, { General.defaultAspect }, { c, v -> General.setAspect(c, v) }),
            choice("hide", "Steuerleiste ausblenden nach", HIDES.map { "$it s" }, true, { HIDES.indexOf(AppSettings.hideSec).coerceAtLeast(0) },
                { c, v -> AppSettings.setPlayerExtra(c, AppSettings.autoNext, HIDES[v], AppSettings.showEndTime, AppSettings.autoSkipIntro) }),
            toggle("info", "Stream-Info am Start", "Zeigt kurz Auflösung, Ton und Format beim Abspielen von Filmen und Serien.",
                { AppSettings.showInfo }, { c, v -> AppSettings.setPlayer(c, AppSettings.skipIntro, v, AppSettings.seekStep) }),
            toggle("endTime", "Endzeit anzeigen", "Zeigt, um wie viel Uhr der Film voraussichtlich endet.",
                { AppSettings.showEndTime }, { c, v -> AppSettings.setPlayerExtra(c, AppSettings.autoNext, AppSettings.hideSec, v, AppSettings.autoSkipIntro) }),
            toggle("skipIntro", "Intro überspringen anbieten", "Zeigt bei Serien einen Knopf „Intro überspringen“, wenn Intro-Zeiten bekannt sind.",
                { AppSettings.skipIntro }, { c, v -> AppSettings.setPlayer(c, v, AppSettings.showInfo, AppSettings.seekStep) }),
            toggle("autoSkip", "Intro automatisch überspringen", "Überspringt bekannte Intros ohne Rückfrage.",
                { AppSettings.autoSkipIntro }, { c, v -> AppSettings.setPlayerExtra(c, AppSettings.autoNext, AppSettings.hideSec, AppSettings.showEndTime, v) }),
            toggle("autoNext", "Nächste Folge automatisch", "Startet die nächste Folge nach dem Abspann von selbst.",
                { AppSettings.autoNext }, { c, v -> AppSettings.setPlayerExtra(c, v, AppSettings.hideSec, AppSettings.showEndTime, AppSettings.autoSkipIntro) }),
            toggle("autoOutro", "Abspann automatisch überspringen", "Startet die nächste Folge, sobald der Abspann beginnt. Geht nur, wenn für die Serie Abspann-Zeiten bekannt sind (TheIntroDB); sonst bleibt es beim Hinweis in den letzten 30 Sekunden.",
                { AppSettings.autoSkipOutro }, { c, v -> AppSettings.setAutoOutro(c, v) }),
            choice("buffer", "Puffer (bei langsamem Internet)", listOf("Automatisch", "Normal", "Groß", "Sehr groß"), false, { AppSettings.bufferMode }, { c, v -> AppSettings.setBufferMode(c, v) }),
            toggle("autoFps", "Bildrate anpassen", "Passt die Bildwiederholrate des Fernsehers an den Film an (z. B. 24 Bilder), wenn der Fernseher das ohne Bildaussetzer kann. Bei Fire TV zusätzlich in den Geräteeinstellungen „Originale Bildrate anpassen“ prüfen.",
                { AppSettings.autoFps }, { c, v -> AppSettings.setAutoFps(c, v) }),
            toggle("clock", "Uhrzeit im Bild", "Zeigt die aktuelle Uhrzeit beim Abspielen in einer Ecke (nicht, solange die Steuerleiste offen ist).",
                { AppSettings.clockOn }, { c, v -> AppSettings.setClock(c, v, AppSettings.clockPos, AppSettings.clockOpacity, AppSettings.clockSize) }),
            choice("clockPos", "Uhrzeit: Ort", CLOCK_POS, false, { AppSettings.clockPos },
                { c, v -> AppSettings.setClock(c, true, v, AppSettings.clockOpacity, AppSettings.clockSize) }, shown = { AppSettings.clockOn }),
            choice("clockOp", "Uhrzeit: Schrift-Deckkraft", pct(CLOCK_OPS), true, { idx(CLOCK_OPS, AppSettings.clockOpacity, 5) },
                { c, v -> AppSettings.setClock(c, true, AppSettings.clockPos, CLOCK_OPS[v], AppSettings.clockSize) }, shown = { AppSettings.clockOn }),
            choice("clockSize", "Uhrzeit: Größe", SIZES3, false, { AppSettings.clockSize },
                { c, v -> AppSettings.setClock(c, true, AppSettings.clockPos, AppSettings.clockOpacity, v) }, shown = { AppSettings.clockOn }),
            toggle("clockBg", "Uhrzeit: Hintergrund", "Dunkler Kasten hinter der Uhr. Aus = nur die Zahlen.",
                { AppSettings.clockBg }, { c, v -> AppSettings.setClockBg(c, v, AppSettings.clockBgOpacity) }, shown = { AppSettings.clockOn }),
            choice("clockBgOp", "Uhrzeit: Hintergrund-Deckkraft", pct(CLOCK_BG_OPS), true, { idx(CLOCK_BG_OPS, AppSettings.clockBgOpacity, 3) },
                { c, v -> AppSettings.setClockBg(c, true, CLOCK_BG_OPS[v]) }, shown = { AppSettings.clockOn && AppSettings.clockBg }),
            choice("quality", "Bei mehreren Quellen", listOf("Automatisch (passend zum Gerät)", "Immer die höchste", "Höchstens Full HD", "Höchstens HD (spart Daten)"), false,
                { PlaybackPrefs.quality }, { c, v -> PlaybackPrefs.setQuality(c, v) }),
            toggle("fallback", "Bei Störung automatisch wechseln", "Ruckelt ein Titel mehrmals oder lässt er sich nicht abspielen, nimmt die App eine andere (kleinere) Quelle desselben Titels – an derselben Stelle.",
                { PlaybackPrefs.autoFallback }, { c, v -> PlaybackPrefs.setFallback(c, v) }),
            toggle("probe", "Technische Infos auf der Detailseite", null, { PlaybackPrefs.probe }, { c, v -> PlaybackPrefs.setProbe(c, v) }),
            toggle("tunnel", "Tunneling-Wiedergabe (Live TV)", null, { PlaybackPrefs.tunneling }, { c, v -> PlaybackPrefs.setTunneling(c, v) }),
            toggle("deadHide", "Gestörte Titel ausblenden", "Blendet Filme und Sender aus, die beim Abspielen „nicht mehr vorhanden“ meldeten oder mehrmals scheiterten. Sonst tragen sie ein Warnsymbol.",
                { DeadLinks.hide }, { c, v -> DeadLinks.setHide(c, v) })
        )),
        Section("Zusatzbild", listOf(
            choice("dualSplit", "Anordnung", DualPrefs.ARRANGE_NAMES, false, { DualPrefs.split }, { c, v -> DualPrefs.set(c, split = v) }),
            choice("dualSize", "Fenstergröße", DualPrefs.SIZE_NAMES, false, { DualPrefs.size }, { c, v -> DualPrefs.set(c, size = v) }),
            choice("dualCorner", "Position", DualPrefs.CORNER_NAMES, false, { DualPrefs.corner }, { c, v -> DualPrefs.set(c, corner = v) })
        )),
        Section("Ton & Untertitel", listOf(
            choice("audio", "Tonspur", Langs.AUDIO.map { it.second }, false, { Langs.AUDIO.indexOfFirst { it.first == AppSettings.audioLang }.coerceAtLeast(0) },
                { c, v -> AppSettings.setLangs(c, Langs.AUDIO[v].first, AppSettings.subLang) }),
            choice("audio2", "Zweite Tonspur", Langs.AUDIO2.map { it.second }, false, { Langs.AUDIO2.indexOfFirst { it.first == AppSettings.audioLang2 }.coerceAtLeast(0) },
                { c, v -> AppSettings.setTrackExtra(c, Langs.AUDIO2[v].first, AppSettings.subMode, AppSettings.ccPref) }, shown = { AppSettings.audioLang.isNotEmpty() }),
            choice("subMode", "Untertitel", Langs.SUB_MODES, false, { AppSettings.subMode },
                { c, v -> AppSettings.setTrackExtra(c, AppSettings.audioLang2, v, AppSettings.ccPref) }),
            choice("subLang", "Sprache der Untertitel", Langs.SUBS.map { it.second }, false, { Langs.SUBS.indexOfFirst { it.first == AppSettings.subLang }.coerceAtLeast(0) },
                { c, v -> AppSettings.setLangs(c, AppSettings.audioLang, Langs.SUBS[v].first) }, shown = { AppSettings.subMode != TrackLogic.SUB_OFF }),
            toggle("cc", "Untertitel für Hörgeschädigte (CC)", "Bevorzugt Untertitel mit Geräuschen und Sprecherangaben ([Musik], [Tür knallt]), wenn der Stream welche hat.",
                { AppSettings.ccPref }, { c, v -> AppSettings.setTrackExtra(c, AppSettings.audioLang2, AppSettings.subMode, v) }, shown = { AppSettings.subMode != TrackLogic.SUB_OFF }),
            choice("level", "Ton angleichen", listOf("Aus", "Standard", "Klare Sprache", "Nachtmodus", "Eigene Einstellung"), false,
                { AudioLevel.mode }, { c, v -> AudioLevel.setMode(c, v) }),
            choice("levelBoost", "Maximale Anhebung", AudioLevelLogic.BOOST_DB.map { if (it == 0) "Aus" else "+$it dB" }, false,
                { AudioLevel.boost }, { c, v -> AudioLevel.setCustom(c, boostIdx = v) }, shown = { AudioLevel.mode == AudioLevelLogic.MODE_CUSTOM }),
            choice("levelDyn", "Dynamik angleichen", listOf("Aus", "Leicht", "Mittel", "Stark"), false,
                { AudioLevel.level }, { c, v -> AudioLevel.setCustom(c, levelIdx = v) }, shown = { AudioLevel.mode == AudioLevelLogic.MODE_CUSTOM }),
            choice("levelSpeech", "Dialoge hervorheben", AudioLevelLogic.SPEECH_DB.map { if (it == 0) "Aus" else "+$it dB" }, false,
                { AudioLevel.speech }, { c, v -> AudioLevel.setCustom(c, speechIdx = v) }, shown = { AudioLevel.mode == AudioLevelLogic.MODE_CUSTOM })
        )),
        // B-039: Settings > Audio & subtitles > subtitle style
        Section("Untertitel-Stil", listOf(
            choice("subSize", "Größe", SubStyle.SIZES.map { it.first }, false, { AppSettings.subSize },
                { c, v -> AppSettings.setSub(c, v, AppSettings.subColor, AppSettings.subBg, AppSettings.subEdge) }),
            choice("subColor", "Farbe", SubStyle.COLORS.map { it.first }, false, { AppSettings.subColor },
                { c, v -> AppSettings.setSub(c, AppSettings.subSize, v, AppSettings.subBg, AppSettings.subEdge) }),
            choice("subBg", "Hintergrund", SubStyle.BGS.map { it.first }, false, { AppSettings.subBg },
                { c, v -> AppSettings.setSub(c, AppSettings.subSize, AppSettings.subColor, v, AppSettings.subEdge) }),
            choice("subEdge", "Rand", SubStyle.EDGES, false, { AppSettings.subEdge },
                { c, v -> AppSettings.setSub(c, AppSettings.subSize, AppSettings.subColor, AppSettings.subBg, v) })
        )),
        Section("Live-TV & Guide", listOf(
            toggle("genres", "Genre-Kategorien in Live TV", "Sport, Filme, Dokumentationen, Kinder, Nachrichten und Musik stehen vor den Kategorien deines Anbieters. Aus = nur die Kategorien deines Anbieters, in seiner Reihenfolge, direkt nach „Alle Sender“.",
                { LiveSettings.genres }, { c, v -> LiveSettings.setGenres(c, v) }),
            toggle("bundle", "Sender-Qualitäten bündeln", "Derselbe Sender in 8K, 4K, FHD, HD und SD erscheint als eine Zeile. OK startet die beste Qualität, die anderen wählst du im Menü des Senders (OK gedrückt halten).",
                { General.bundleLive }, { c, v -> General.setBundleLive(c, v) }),
            choice("rows", "Senderzeilen", listOf("Klein", "Normal", "Groß"), false, { General.channelRowSize }, { c, v -> General.setChannelRowSize(c, v) }),
            choice("remind", "Erinnern", ReminderLogic.LEADS.map { if (it == 0) "Zum Beginn" else "$it min" }, false,
                { idx(ReminderLogic.LEADS, Reminders.leadMin) }, { c, v -> Reminders.setLead(c, ReminderLogic.LEADS[v]) })
        )),
        // B-029: on = the entry is shown in the Live TV menu (same store as Settings > Live TV > "Live TV menu entries")
        Section("Einträge im Live-TV-Menü", LiveMenuLogic.KEYS.mapIndexed { i, k ->
            toggle("menu_" + k.removePrefix("#").lowercase(),LiveMenuLogic.LABELS[i], null, { k !in LiveSettings.menuHidden },
                { c, v -> if (v == (k in LiveSettings.menuHidden)) LiveSettings.setMenuHidden(c, LiveMenuLogic.toggle(LiveSettings.menuHidden, k)) })
        }),
        // B-036: the remaining TV settings pages
        Section("Sprache & Region", listOf(
            choice("timeFmt", "Zeitformat", listOf("Automatisch (Gerät)", "24 Stunden (14:30)", "12 Stunden (2:30 PM)"), false, { General.timeFmt }, { c, v -> General.setTimeFmt(c, v) }),
            choice("tz", "Zeitzone", SettingsLogic.ZONES.map { if (it.id.isEmpty()) "Automatisch (Gerät)" else it.label }, false,
                { SettingsLogic.ZONES.indexOfFirst { it.id == General.tzId }.coerceAtLeast(0) }, { c, v -> General.setTz(c, SettingsLogic.ZONES[v].id) })
        )),
        Section("Ansicht", listOf(
            choice("cardSize", "Kartengröße", listOf("Klein", "Normal", "Groß"), false, { General.cardSize }, { c, v -> General.setCardView(c, v, General.cardArt) }),
            choice("cardArt", "Bilder bei Filmen und Serien", listOf("Cover", "Szenenbild"), false, { General.cardArt }, { c, v -> General.setCardView(c, General.cardSize, v) }),
            choice("preview", "Vorschau beim Markieren", listOf("Infos auf dem Poster", "Breites Szenenbild"), false, { General.previewStyle }, { c, v -> General.setPreviewStyle(c, v) }),
            choice("browseView", "Standard-Ansicht", listOf("Raster", "Kino"), false, { if (BrowsePrefs.detail) 1 else 0 }, { c, v -> BrowsePrefs.set(c, v == 1) }),
            choice("sidePos", "Seitenleiste", SidebarPrefs.POS_NAMES, false, { SidebarPrefs.pos }, { c, v -> SidebarPrefs.set(c, pos = v) }),
            toggle("sideLabels", "Immer mit Text", "Aus: nur Symbole, die Texte erscheinen beim Hineingehen. An: Symbole und Texte sind immer zu sehen (braucht mehr Platz).",
                { SidebarPrefs.labels }, { c, v -> SidebarPrefs.set(c, labels = v) }),
            choice("gridCols", "Spalten (Raster)", GRID_COLS.map { "$it" }, true, { idx(GRID_COLS, AppSettings.gridCols) }, { c, v -> AppSettings.setGrid(c, GRID_COLS[v], AppSettings.gridRows) }),
            choice("gridRows", "Zeilen (Raster)", GRID_ROWS.map { "$it" }, true, { idx(GRID_ROWS, AppSettings.gridRows) }, { c, v -> AppSettings.setGrid(c, AppSettings.gridCols, GRID_ROWS[v]) }),
            choice("sort", "Standardsortierung", listOf("Wie bisher (je Tab)") + SORTS, false, { AppSettings.browseSort + 1 }, { c, v -> AppSettings.setBrowseSort(c, v - 1) }),
            choice("hero", "Banner wechselt", HERO.map { if (it == 0) "nie" else "$it s" }, false, { idx(HERO, General.heroSec) }, { c, v -> General.setHeroSec(c, HERO[v]) }),
            choice("cardW", "Kartengröße (Reihen)", CARD_W.map { "$it" }, true, { idx(CARD_W, AppSettings.cardW, 4) }, { c, v -> AppSettings.setCardW(c, CARD_W[v]) }),
            choice("catView", "Kategorien", listOf("Liste mit Vorschau", "Kacheln"), false, { if (CatPrefs.listView) 0 else 1 }, { c, v -> CatPrefs.set(c, v == 0) })
        )),
        Section("Design und Farbe", listOf(
            choice("accent", "Farbthema", Look.ACCENTS.map { it.name }, false, { Look.accentIdx.coerceIn(0, Look.ACCENTS.lastIndex) },
                { c, v -> AppSettings.setLook(c, v, Look.custom, Look.bgIdx, Look.motionChoice, Look.uiScale, Look.custom2) }),
            choice("bg", "Hintergrund", Look.BGS.map { it.name }, false, { Look.bgIdx.coerceIn(0, Look.BGS.lastIndex) },
                { c, v -> AppSettings.setLook(c, Look.accentIdx, Look.custom, v, Look.motionChoice, Look.uiScale, Look.custom2) }),
            choice("motion", "Animationen", Look.MOTION, false, { Look.motionChoice },
                { c, v -> AppSettings.setLook(c, Look.accentIdx, Look.custom, Look.bgIdx, v, Look.uiScale, Look.custom2) }),
            choice("scale", "Anzeigegröße", Look.SCALES, false, { Look.uiScale },
                { c, v -> AppSettings.setLook(c, Look.accentIdx, Look.custom, Look.bgIdx, Look.motionChoice, v, Look.custom2) }),
            choice("font", "Schriftart", General.FONTS, false, { General.fontIdx }, { c, v -> General.setFont(c, v) }),
            choice("fitX", "Seitlich", pct(FIT), true, { General.fitX }, { c, v -> General.setFit(c, x = FIT[v]) }),
            choice("fitY", "Oben/unten", pct(FIT), true, { General.fitY }, { c, v -> General.setFit(c, y = FIT[v]) }),
            toggle("showClock", "Uhr anzeigen", null, { General.showClock }, { c, v -> General.setShowClock(c, v) })
        )),
        Section("Genres & Kategorien", listOf(
            toggle("autoGenres", "Automatische Genres", "Aus = Kategorien deines Anbieters (Standard). Umschalten geht auch direkt in der Ansicht „Kategorien“.",
                { AppSettings.ipvioFilter }, { c, v -> AppSettings.set(c, v) }),
            toggle("privParental", "Jugendschutz-Kategorien immer privat", "Alles, was der Jugendschutz erkennt, wird wie eine private Kategorie behandelt.",
                { PrivateCats.parental }, { c, v -> PrivateCats.setParental(c, v) })
        )),
        Section("Playlists", listOf(
            toggle("mergeSeasons", "Staffeln zusammenfassen", null, { AppSettings.mergeSeasons },
                { c, v -> AppSettings.setMergeSeasons(c, v); LangFilter.setAndApply(c, LangFilter.hidden) }),
            choice("refresh", "Playlist aktualisieren", listOf("Bei jedem Start", "Alle paar Stunden", "Täglich", "Wöchentlich", "Nur von Hand"), false,
                { General.refreshMode }, { c, v -> General.setPlan(c, mode = v) }),
            choice("refreshIv", "Abstand", REFRESH_IV.map { "$it h" }, false, { idx(REFRESH_IV, General.refreshInterval) },
                { c, v -> General.setPlan(c, interval = REFRESH_IV[v]) }, shown = { General.refreshMode == 1 }),
            choice("refreshDow", "Wochentag", DOWS.map { java.text.DateFormatSymbols(java.util.Locale.getDefault()).weekdays[it] }   /* device language: no app texts at build time */, true, { idx(DOWS, General.refreshDow) },
                { c, v -> General.setPlan(c, dow = DOWS[v]) }, shown = { General.refreshMode == 3 }),
            choice("refreshHour", "Stunde", (0..23).map { String.format(java.util.Locale.US, "%02d", it) }, true, { General.refreshHour },
                { c, v -> General.setPlan(c, hour = v) }, shown = { General.refreshMode == 2 || General.refreshMode == 3 }),
            choice("refreshMin", "Minute", REFRESH_MIN.map { String.format(java.util.Locale.US, "%02d", it) }, true, { idx(REFRESH_MIN, General.refreshMinute) },
                { c, v -> General.setPlan(c, minute = REFRESH_MIN[v]) }, shown = { General.refreshMode == 2 || General.refreshMode == 3 })
        )),
        Section("Profile", listOf(
            toggle("askProfile", "Beim Start fragen: Wer schaut?", "Zeigt beim Öffnen der App die Profilauswahl, sobald es mehr als ein Profil gibt.",
                { Profiles.askAtStart }, { c, v -> Profiles.setAsk(c, v) })
        )),
        Section("Sports Hub", listOf(
            toggle("sportLive", "Live-Ergebnisse", "Ergebnisse, Tabellen und Spielpläne von ESPN", { General.sportLive }, { c, v -> General.setSportLive(c, v) }),
            toggle("sportAlerts", "Hinweise bei Spielen deiner Teams", "Hinweise bei Anstoß und Toren", { SportAlerts.enabled }, { c, v -> SportAlerts.setEnabled(c, v) }),
            toggle("sportJump", "OK springt zum Spiel", "OK auf dem Hinweis bei Anstoß oder Tor öffnet einen Sender, der das Spiel zeigt",
                { SportHubPrefs.jumpOnAlert }, { c, v -> SportHubPrefs.setJump(c, v) }, shown = { SportAlerts.enabled }),
            choice("sportDelay", "Verzögerung", SportAlerts.DELAYS.map { if (it == 0) "Sofort" else "$it s" }, false,
                { idx(SportAlerts.DELAYS, SportAlerts.delaySec) }, { c, v -> repeat(SportAlerts.DELAYS.size) { if (SportAlerts.delaySec != SportAlerts.DELAYS[v]) SportAlerts.cycleDelay(c) } }, shown = { SportAlerts.enabled }),
            choice("sportStart", "Startbereich", SPORT_TABS, false, { SportHubLogic.resolve(SportHubPrefs.startTab, SportHubPrefs.hidden()) },
                { c, v -> SportHubPrefs.setStart(c, v) })
        )),
        Section("Boomer Mode", listOf(
            choice("bTile", "Größe der Kacheln", Boomer.SIZE_NAMES, false, { Boomer.tileSize }, { c, v -> Boomer.setTileSize(c, v) }),
            choice("bText", "Größe der Schrift", Boomer.SIZE_NAMES, false, { Boomer.textSize }, { c, v -> Boomer.setTextSize(c, v) }),
            choice("bColor", "Markierung: Farbe des Rahmens", Boomer.COLOR_NAMES, false, { Boomer.color }, { c, v -> Boomer.setColor(c, v) }),
            choice("bThick", "Markierung: Dicke des Rahmens", Boomer.THICK_NAMES, false, { Boomer.thick }, { c, v -> Boomer.setThick(c, v) }),
            toggle("bInner", "Zusätzliche helle Innenlinie", "Macht die Markierung noch deutlicher, auch bei Farbschwäche.", { Boomer.inner }, { c, v -> Boomer.setInner(c, v) }),
            toggle("bAnim", "Animationen", "Die markierte Kachel wird leicht größer. Ausschalten = alles bleibt ruhig.", { Boomer.anim }, { c, v -> Boomer.setAnim(c, v) }),
            toggle("bLogos", "Logos und Bilder zeigen", "Aus = nur der Name in großer Schrift.", { Boomer.logos }, { c, v -> Boomer.setLogos(c, v) })
        )),
        Section("Über TVMS Player", listOf(
            toggle("autoUpdate", "Automatisch nach Updates suchen", "Bei jedem Start der App, höchstens alle 10 Minuten. Ein neues Update erscheint in der Glocke oben rechts.",
                { autoUpdate }, { c, v -> AppUpdate.setAuto(c, v); autoUpdate = v })
        ))
    ) }

    /** Sports Hub areas (same order and names as Settings > Sports Hub). */
    private val SPORT_TABS = listOf("Übersicht", "Live", "Spielplan", "Ligen", "Teams", "Favoriten", "Sender")

    /** "Check for updates automatically" lives in plain preferences; [prepare] reads it. */
    @Volatile private var autoUpdate = true

    fun entry(id: String): Entry? = SECTIONS.firstNotNullOfOrNull { s -> s.entries.firstOrNull { it.id == id } }

    /** Text in the portal's language: the dictionary's translation, otherwise English, otherwise the key. */
    fun tr(key: String, li: Int): String = when {
        li <= 0 -> key
        else -> I18nCore.translate(key, li).takeIf { it != key } ?: I18nCore.translate(key, 1)
    }

    /** All shown settings with their values, as JSON for the portal. */
    fun json(li: Int): String = RemoteLogic.arr(SECTIONS.map { s ->
        "{\"t\":" + RemoteLogic.q(tr(s.title, li)) + ",\"i\":" + RemoteLogic.arr(s.entries.filter { it.shown() }.map { e ->
            "{\"id\":" + RemoteLogic.q(e.id) + ",\"l\":" + RemoteLogic.q(tr(e.label, li)) +
                (e.desc?.let { ",\"d\":" + RemoteLogic.q(tr(it, li)) } ?: "") +
                (e.options?.let { o -> ",\"o\":" + RemoteLogic.arr(o.map { RemoteLogic.q(if (e.raw) it else tr(it, li)) }) } ?: "") +
                ",\"v\":" + e.get() + "}"
        }) + "}"
    })
}

/**
 * B-036: the two ordered lists of the TV settings in the portal: the main menu (Settings > Menu) and the home rows
 * (Settings > Customize home). Same stores and rules as the TV pages: "Settings" stays in the menu, the big slideshow stays
 * on top of the home screen.
 */
internal object PortalLists {
    const val MENU = "menu"
    const val HOME = "home"

    /** Both lists with names in the portal's language. */
    fun json(li: Int): String {
        val t = { k: String -> PortalSettings.tr(k, li) }
        val menu = AppSettings.menuOrder.toList().map { id ->
            "{\"id\":\"" + id + "\",\"l\":" + RemoteLogic.q(t(MENU_LABELS[id])) + ",\"on\":" + (id !in AppSettings.menuHidden) +
                ",\"fixShow\":" + (id == MenuLogic.SETTINGS) + ",\"fixPos\":false}"
        }
        val home = HomeLayout.order.mapNotNull { id ->
            val b = HomeLayout.block(id) ?: return@mapNotNull null
            "{\"id\":" + RemoteLogic.q(id) + ",\"l\":" + RemoteLogic.q(t(b.title)) + ",\"on\":" + HomeLayout.shown(id) +
                ",\"fixShow\":false,\"fixPos\":" + b.fixed + "}"
        }
        return "{\"labels\":{\"menu\":" + RemoteLogic.q(t("Menü")) + ",\"home\":" + RemoteLogic.q(t("Startseite anpassen")) +
            ",\"up\":" + RemoteLogic.q(t("Hoch")) + ",\"down\":" + RemoteLogic.q(t("Runter")) + "}" +
            ",\"menu\":" + RemoteLogic.arr(menu) + ",\"home\":" + RemoteLogic.arr(home) + "}"
    }

    /** Moves an entry one place up (-1) or down (+1); false when the list, entry or step is not valid. */
    fun move(c: Context, list: String, id: String, d: Int): Boolean {
        if (!PortalLogic.validStep(d)) return false
        return when (list) {
            MENU -> { val i = id.toIntOrNull()?.takeIf { it in 0 until MenuLogic.COUNT } ?: return false; AppSettings.moveMenu(c, i, d); true }
            HOME -> { if (HomeLayout.block(id) == null) return false; HomeLayout.move(c, id, d); true }
            else -> false
        }
    }

    /** Shows or hides an entry; false when not valid. "Settings" cannot be hidden ([MenuLogic.toggle] refuses it). */
    fun show(c: Context, list: String, id: String, on: Boolean): Boolean = when (list) {
        MENU -> {
            val i = id.toIntOrNull()?.takeIf { it in 0 until MenuLogic.COUNT }
            if (i == null) false
            else { if (on == (i in AppSettings.menuHidden)) AppSettings.toggleMenu(c, i); true }
        }
        HOME -> if (HomeLayout.block(id) == null) false else { HomeLayout.setShown(c, id, on); true }
        else -> false
    }
}
