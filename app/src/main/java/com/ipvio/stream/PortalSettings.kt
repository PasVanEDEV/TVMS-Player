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

    val SECTIONS: List<Section> by lazy { listOf(
        Section("Allgemein", listOf(
            choice("start", "Startseite", listOf("Start", "Filme", "Serien", "Live TV", "Suche", "TV-Guide"), false, { General.startTab }, { c, v -> General.setStartTab(c, v) }),
            toggle("resumeLive", "Letzten Sender beim Start abspielen", "Wenn du zuletzt Live TV gesehen hast, läuft dieser Sender direkt nach dem Start.",
                { General.resumeLive }, { c, v -> General.setResumeLive(c, v) }),
            toggle("resumeVod", "Letzten Film / letzte Serie beim Start fortsetzen", "Wenn du zuletzt einen Film oder eine Serie gesehen hast, läuft sie nach dem Start an der gemerkten Stelle weiter (bei einer fertigen Folge mit der nächsten).",
                { General.resumeVod }, { c, v -> General.setResumeVod(c, v) }),
            toggle("vodCats", "Filme und Serien direkt zu den Kategorien", "„Filme“ und „Serien“ im Menü öffnen sofort die Kategorien statt der Startseite des Bereichs. Zurück führt zur Startseite des Bereichs.",
                { General.vodCats }, { c, v -> General.setVodCats(c, v) }),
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
                { AppSettings.clockOn }, { c, v -> AppSettings.setClock(c, v, AppSettings.clockPos, AppSettings.clockOpacity, AppSettings.clockSize) })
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
                { AppSettings.ccPref }, { c, v -> AppSettings.setTrackExtra(c, AppSettings.audioLang2, AppSettings.subMode, v) }, shown = { AppSettings.subMode != TrackLogic.SUB_OFF })
        )),
        Section("Live-TV & Guide", listOf(
            toggle("genres", "Genre-Kategorien in Live TV", "Sport, Filme, Dokumentationen, Kinder, Nachrichten und Musik stehen vor den Kategorien deines Anbieters. Aus = nur die Kategorien deines Anbieters, in seiner Reihenfolge, direkt nach „Alle Sender“.",
                { LiveSettings.genres }, { c, v -> LiveSettings.setGenres(c, v) }),
            toggle("bundle", "Sender-Qualitäten bündeln", "Derselbe Sender in 8K, 4K, FHD, HD und SD erscheint als eine Zeile. OK startet die beste Qualität, die anderen wählst du im Menü des Senders (OK gedrückt halten).",
                { General.bundleLive }, { c, v -> General.setBundleLive(c, v) }),
            choice("rows", "Senderzeilen", listOf("Klein", "Normal", "Groß"), false, { General.channelRowSize }, { c, v -> General.setChannelRowSize(c, v) })
        )),
        // B-029: on = the entry is shown in the Live TV menu (same store as Settings > Live TV > "Live TV menu entries")
        Section("Einträge im Live-TV-Menü", LiveMenuLogic.KEYS.mapIndexed { i, k ->
            toggle("menu_" + k.removePrefix("#").lowercase(),LiveMenuLogic.LABELS[i], null, { k !in LiveSettings.menuHidden },
                { c, v -> if (v == (k in LiveSettings.menuHidden)) LiveSettings.setMenuHidden(c, LiveMenuLogic.toggle(LiveSettings.menuHidden, k)) })
        })
    ) }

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
