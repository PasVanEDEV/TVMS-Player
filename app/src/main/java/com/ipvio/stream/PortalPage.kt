package com.ipvio.stream

/**
 * TVMS (B-024): the management portal page (laptop or phone browser), served by the TV at "/" of the phone server.
 * One page with a side menu: playlists, categories (bulk hide, "only these countries", drag to reorder), channels (hide, rename,
 * favourite), favourite order and the portal setting. It uses the /api/ actions of [RemoteHub], [RemoteMore] and [RemotePortal].
 * Pure text, no Android: testable. No external files (the server's CSP allows inline code and data: images only).
 * Kotlin raw string: the JavaScript avoids "$" and template literals.
 */
object PortalPage {
    /** UI texts: JS key to (German key of the dictionaries, English fallback). */
    val TEXTS: List<Pair<String, Pair<String, String>>> = listOf(
        "title" to ("Verwaltung" to "Management"),
        "nPl" to ("Playlists" to "Playlists"),
        "nCat" to ("Kategorien" to "Categories"),
        "nCh" to ("Sender" to "Channels"),
        "nFav" to ("Favoriten" to "Favourites"),
        "nPortal" to ("Portal" to "Portal"),
        "nSet" to ("Einstellungen" to "Settings"),
        "setLead" to ("Die Einstellungen der App auf dem Fernseher. Änderungen gelten sofort." to "The app's settings on the TV. Changes apply at once."),
        "language" to ("Sprache" to "Language"),
        "parental" to ("Jugendschutz" to "Parental controls"),
        "hideAdult" to ("Inhalte für Erwachsene ausblenden" to "Hide adult content"),
        "pinNeed" to ("PIN eingeben" to "Enter PIN"),
        "pinBad" to ("Falsche PIN" to "Wrong PIN"),
        "guideUrlL" to ("Eigene XMLTV-Adresse" to "Own XMLTV address"),
        "guideUrlH" to ("Die App sucht die Programmdaten automatisch (Xtream-Schnittstelle oder XMLTV-Adresse aus der Playlist). Wenn dein Anbieter eine eigene XMLTV-Adresse nennt, trage sie hier ein." to "The app finds the schedule automatically (Xtream interface or XMLTV address from the playlist). If your provider gives its own XMLTV address, enter it here."),
        "saveLoad" to ("Speichern & laden" to "Save & load"),
        "reloadG" to ("Neu laden" to "Reload"),
        "guideCount" to ("TV-Guide geladen: {0} Sender mit Programm" to "TV guide loaded: {0} channels with programme"),
        "badUrl" to ("Keine gültige Adresse. Sie muss mit http:// oder https:// beginnen." to "Not a valid address. It must start with http:// or https://."),
        "nRemote" to ("Fernbedienung" to "Remote"),
        "tvOk" to ("Mit dem Fernseher verbunden" to "Connected to the TV"),
        "tvOkSub" to ("Änderungen sind sofort auf dem Fernseher." to "Changes appear on the TV right away."),
        "tvOff" to ("Keine Verbindung zum Fernseher" to "No connection to the TV"),
        "codeT" to ("Code vom Fernseher" to "Code from the TV"),
        "codeH" to ("Der Code steht auf dem Fernseher, auf der Karte mit dem QR-Code." to "The code is on the TV, on the card with the QR code."),
        "open" to ("Öffnen" to "Open"),
        "badCode" to ("Falscher Code. Schau auf den Fernseher." to "Wrong code. Check the TV."),
        "locked" to ("Zu viele Versuche. Warte eine Minute." to "Too many attempts. Wait a minute."),
        "plLead" to ("Playlist hinzufügen oder verwalten. Einfügen am Laptop geht schneller als Tippen mit der Fernbedienung." to "Add or manage playlists. Pasting on a laptop is quicker than typing with the remote."),
        "plAdd" to ("Playlist hinzufügen" to "Add playlist"),
        "xtream" to ("Xtream-Login" to "Xtream login"),
        "m3u" to ("M3U-Link" to "M3U link"),
        "server" to ("Server" to "Server"),
        "user" to ("Benutzername" to "Username"),
        "pass" to ("Passwort" to "Password"),
        "add" to ("Hinzufügen" to "Add"),
        "test" to ("Erst testen" to "Test first"),
        "testHint" to ("„Erst testen“ prüft den Login vom Fernseher aus: ob das Konto aktiv ist und wie viele Verbindungen dein Abo erlaubt." to "\"Test first\" checks the login from the TV: whether the account is active and how many connections your subscription allows."),
        "plMine" to ("Deine Playlists" to "Your playlists"),
        "active" to ("Aktiv" to "Active"),
        "use" to ("Verwenden" to "Use"),
        "rename" to ("Umbenennen" to "Rename"),
        "remove" to ("Entfernen" to "Remove"),
        "check" to ("Konto prüfen" to "Check account"),
        "more" to ("Mehr Optionen: Datei, Backup, Trakt" to "More options: file, backup, Trakt"),
        "accOk" to ("Login in Ordnung" to "Login accepted"),
        "accBad" to ("Login abgelehnt" to "Login refused"),
        "until" to ("Gültig bis" to "Valid until"),
        "endsIn" to ("Endet in {0} Tagen" to "Ends in {0} days"),
        "ended" to ("Abo abgelaufen" to "Subscription has ended"),
        "conns" to ("Verbindungen" to "Connections"),
        "inUse" to ("in Gebrauch" to "in use"),
        "trial" to ("Testkonto" to "Trial account"),
        "noConn" to ("Server nicht erreichbar. Adresse prüfen." to "Server not reachable. Check the address."),
        "noAnswer" to ("Keine gültige Antwort vom Server." to "No valid answer from the server."),
        "httpErr" to ("Server antwortet mit Fehler" to "Server answers with error"),
        "denied" to ("Zugang abgelehnt. Benutzername, Passwort oder Abo prüfen. Läuft dein Abo auf einem anderen Gerät, schließe es dort." to "Access refused. Check username, password or subscription. If your subscription is playing on another device, close it there."),
        "loading" to ("Playlist wird auf dem Fernseher geladen" to "The playlist is loading on the TV"),
        "stWait" to ("Wartet, bis die laufende Ladung fertig ist: {0}" to "Waiting until the current load is finished: {0}"),
        "stRun" to ("Wird auf dem Fernseher geladen: {0}" to "Loading on the TV: {0}"),
        "stBusy" to ("Der Fernseher lädt gerade eine Playlist." to "The TV is loading a playlist."),
        "stBusyTry" to ("Der Fernseher lädt gerade eine Playlist. Versuche es gleich noch einmal." to "The TV is loading a playlist. Try again in a moment."),
        "stOk" to ("Hinzugefügt: {0}" to "Added: {0}"),
        "stBad" to ("Nicht hinzugefügt: {0}" to "Not added: {0}"),
        "noXtream" to ("Kein Xtream-Login: keine Kontodaten." to "Not an Xtream login: no account details."),
        "askRemove" to ("Diese Playlist vom Fernseher entfernen?" to "Remove this playlist from the TV?"),
        "newName" to ("Neuer Name" to "New name"),
        "fill" to ("Server, Benutzername und Passwort ausfüllen." to "Fill in server, username and password."),
        "fillUrl" to ("Link einfügen, der mit http:// oder https:// beginnt." to "Paste a link that starts with http:// or https://."),
        "catLead" to ("Hake an, was du ausblenden willst, oder behalte mit einem Klick nur die Länder, die du schaust. Ziehen ändert die Reihenfolge auf dem Fernseher." to "Tick what you want to hide, or keep only the countries you watch with one click. Drag to change the order on the TV."),
        "live" to ("Live-TV" to "Live TV"),
        "movies" to ("Filme" to "Movies"),
        "series" to ("Serien" to "Series"),
        "catSearch" to ("Kategorie suchen" to "Search a category"),
        "onlyThese" to ("Nur diese Länder zeigen:" to "Only show these countries:"),
        "hideRest" to ("Rest ausblenden" to "Hide the rest"),
        "pickFirst" to ("Wähle zuerst Länder aus." to "Pick the countries first."),
        "visible" to ("sichtbar" to "visible"),
        "hiddenN" to ("nicht sichtbar" to "hidden"),
        "chOnTv" to ("Sender auf dem Fernseher" to "channels on the TV"),
        "tOnTv" to ("Titel auf dem Fernseher" to "titles on the TV"),
        "hide" to ("Ausblenden" to "Hide"),
        "show" to ("Einblenden" to "Show"),
        "genre" to ("Genre" to "Genre"),
        "noCats" to ("Keine Kategorien. Ist eine Playlist geladen?" to "No categories. Is a playlist loaded?"),
        "dragHint" to ("Ziehen zum Verschieben" to "Drag to move"),
        "chLead" to ("Blende Sender aus, die du nie schaust, und gib Sendern einen kürzeren Namen. Der TV-Guide funktioniert auch nach dem Umbenennen." to "Hide channels you never watch and give channels a shorter name. The TV guide keeps working after renaming."),
        "chEdited" to ("Ausgeblendet und umbenannt" to "Hidden and renamed"),
        "chSearch" to ("Sender suchen" to "Search a channel"),
        "orig" to ("Original" to "Original"),
        "was" to ("war:" to "was:"),
        "noCh" to ("Keine Sender gefunden." to "No channels found."),
        "noEdited" to ("Noch nichts ausgeblendet oder umbenannt. Wähle eine Kategorie oder suche einen Sender." to "Nothing hidden or renamed yet. Pick a category or search a channel."),
        "favAdd" to ("Zu Favoriten" to "Add to favourites"),
        "guide" to ("TV-Guide" to "TV guide"),
        "now" to ("Jetzt" to "Now"),
        "logo" to ("Logo" to "Logo"),
        "auto" to ("Automatisch" to "Automatic"),
        "save" to ("Speichern" to "Save"),
        "noGuideF" to ("Ohne TV-Guide" to "Without TV guide"),
        "noGuide" to ("Kein Programm" to "No programme"),
        "guideSearch" to ("Sender im TV-Guide suchen" to "Search a channel in the TV guide"),
        "guideHint" to ("Wähle den Sender aus dem TV-Guide, dessen Programm dieser Sender zeigen soll." to "Choose the TV guide channel whose programme this channel should show."),
        "pick" to ("Auswählen" to "Choose"),
        "guideSet" to ("TV-Guide verknüpft" to "TV guide linked"),
        "guideReload" to ("TV-Guide verknüpft. Er wird neu geladen, das Programm erscheint in ein paar Minuten." to "TV guide linked. It is loading again; the programme appears in a few minutes."),
        "guideNotLoaded" to ("Der TV-Guide ist noch nicht geladen. Versuche es in ein paar Minuten noch einmal." to "The TV guide has not loaded yet. Try again in a few minutes."),
        "noGuideList" to ("Alle Sender haben einen TV-Guide." to "All channels have a TV guide."),
        "logoUrl" to ("Bildadresse (https://…)" to "Picture address (https://…)"),
        "logoHint" to ("Füge die Adresse eines Bildes ein (PNG oder JPG). Das Logo erscheint überall auf dem Fernseher." to "Paste the address of a picture (PNG or JPG). The logo appears everywhere on the TV."),
        "logoProv" to ("Logo des Anbieters" to "Provider's logo"),
        "logoSet" to ("Logo gespeichert" to "Logo saved"),
        "logoBad" to ("Keine gültige Bildadresse. Sie muss mit http:// oder https:// beginnen." to "Not a valid picture address. It must start with http:// or https://."),
        "favRm" to ("Aus Favoriten" to "Remove from favourites"),
        "selected" to ("ausgewählt" to "selected"),
        "selAll" to ("Alle auswählen" to "Select all"),
        "clear" to ("Leeren" to "Clear"),
        "selNone" to ("Alle abwählen" to "Deselect all"),
        "favLead" to ("Ziehe deine Lieblingssender in die Reihenfolge, die du auf dem Fernseher sehen willst." to "Drag your favourite channels into the order you want on the TV."),
        "noFav" to ("Noch keine Favoriten. Markiere Sender mit dem Stern unter „Sender“." to "No favourites yet. Mark channels with the star under \"Channels\"."),
        "always" to ("Erreichbar, solange die App offen ist" to "Reachable while the app is open"),
        "alwaysH" to ("Dann kannst du am Laptop verwalten, während du fernsiehst, mit einem festen Code. Aus: Das Portal startet erst, wenn du auf dem Fernseher die Handy-Karte öffnest, jedes Mal mit einem neuen Code." to "Then you can manage from your laptop while you watch, with a fixed code. Off: the portal only starts when you open the phone card on the TV, with a new code each time."),
        "fixedCode" to ("Fester Code" to "Fixed code"),
        "fixedCodeH" to ("Setze ein Lesezeichen: Dieser Code bleibt gleich." to "Bookmark this page: this code stays the same."),
        "address" to ("Adresse" to "Address"),
        "lanOnly" to ("Funktioniert nur in deinem eigenen WLAN." to "Works only in your own Wi-Fi."),
        "hidden" to ("Auf dem Fernseher ausgeblendet" to "Hidden on the TV"),
        "shown" to ("Wieder sichtbar" to "Visible again"),
        "moved" to ("Neue Reihenfolge auf dem Fernseher" to "New order on the TV"),
        "renamed" to ("Umbenannt" to "Renamed"),
        "restored" to ("Originalname zurück" to "Original name restored"),
        "err" to ("Fehler. Versuch es noch einmal." to "Error. Please try again."),
        "saved" to ("Gespeichert" to "Saved"),
        // B-039: management cards (same German keys as the TV pages where they exist)
        "apiKeys" to ("API-Schlüssel" to "API keys"),
        "keysLead" to ("Schlüssel für Film-Infos, Wertungen und Untertitel. Das Portal zeigt gespeicherte Schlüssel nie an: Ein leeres Feld behält den gespeicherten Schlüssel." to "Keys for film information, ratings and subtitles. The portal never shows a stored key: an empty field keeps the stored key."),
        "kTmdb" to ("TMDB (Film-Infos)" to "TMDB (film information)"),
        "kOmdb" to ("OMDb (IMDb- und Rotten-Tomatoes-Wertung)" to "OMDb (IMDb and Rotten Tomatoes ratings)"),
        "kSubs" to ("Untertitel online suchen" to "Search subtitles online"),
        "phTmdb" to ("TMDB API-Schlüssel (v3)" to "TMDB API key (v3)"),
        "phOmdb" to ("OMDb API-Schlüssel" to "OMDb API key"),
        "phOs" to ("OpenSubtitles API-Schlüssel" to "OpenSubtitles API key"),
        "phSd" to ("SubDL API-Schlüssel" to "SubDL API key"),
        "notSet" to ("Nicht eingetragen" to "Not set"),
        "keySave" to ("Speichern und prüfen" to "Save and check"),
        "keyDel" to ("Schlüssel entfernen" to "Remove keys"),
        "keysDelQ" to ("Alle Schlüssel von diesem Fernseher entfernen?" to "Remove all keys from this TV?"),
        "keysRestart" to ("Starte die App danach einmal neu, damit alle Bereiche die Infos laden." to "Restart the app once afterwards so every area loads the information."),
        "please" to ("Bitte warten …" to "Please wait …"),
        "memory" to ("Speicher" to "Storage"),
        "clrSearch" to ("Suchverlauf löschen" to "Clear search history"),
        "clrHist" to ("Zuletzt geschaut löschen" to "Clear recently watched"),
        "clrResume" to ("Weiterschauen löschen" to "Clear continue watching"),
        "keepLists" to ("Meine Liste und Favoriten bleiben immer erhalten." to "My list and favorites are always kept."),
        "delQ" to ("Wirklich löschen?" to "Really delete?"),
        "backupLink" to ("Sicherung herunterladen oder einspielen" to "Download or restore a backup"),
        "diag" to ("Diagnose" to "Diagnostics"),
        "copyRep" to ("Bericht kopieren" to "Copy report"),
        "copied" to ("Kopiert" to "Copied"),
        "reloadPl" to ("Playlist neu laden" to "Reload playlist"),
        "trakt" to ("Import & Trakt" to "Import & Trakt"),
        "traktOn" to ("Mit Trakt verbunden" to "Connected to Trakt"),
        "traktNo" to ("Nicht mit Trakt verbunden." to "Not connected to Trakt."),
        "traktConnect" to ("Mit Trakt verbinden" to "Connect Trakt"),
        "traktSync" to ("Jetzt synchronisieren" to "Sync now"),
        "traktOff" to ("Trakt trennen" to "Disconnect Trakt"),
        "traktOffQ" to ("Die Verbindung mit Trakt trennen?" to "Disconnect from Trakt?"),
        "appUpd" to ("App-Aktualisierung" to "App update"),
        "updCheck" to ("Jetzt nach Update suchen" to "Check for updates now"),
        "updNew" to ("Installieren auf dem Fernseher: Glocke oben rechts." to "Install it on the TV: bell at the top right."),
        "profiles" to ("Profile" to "Profiles"),
        "profAdd" to ("Profil hinzufügen" to "Add profile"),
        "activeP" to ("aktiv" to "active"),
        "switchP" to ("Wechseln" to "Switch"),
        "del" to ("Löschen" to "Delete"),
        "profDelQ" to ("Dieses Profil mit Verlauf, Favoriten und Einstellungen löschen?" to "Delete this profile with its history, favourites and settings?"),
        "profGoQ" to ("Profil wechseln? Die App startet auf dem Fernseher neu." to "Switch profile? The app restarts on the TV."),
        "profLocked" to ("Das aktive Profil ist mit einer PIN geschützt. Gib die PIN ein, um Profile zu verwalten." to "The active profile is protected with a PIN. Enter the PIN to manage profiles."),
        "restarting" to ("Die App startet auf dem Fernseher neu." to "The app restarts on the TV."),
        "pinAdd" to ("PIN hinzufügen" to "Add PIN"),
        "pinChange" to ("PIN ändern" to "Change PIN"),
        "pinDel" to ("PIN entfernen" to "Remove PIN"),
        "pinOld" to ("Aktuelle PIN eingeben" to "Enter current PIN"),
        "pinNew" to ("Neue PIN festlegen" to "Set a new PIN"),
        "pinRep" to ("PIN bestätigen" to "Confirm PIN"),
        "pinMismatch" to ("Die PINs stimmen nicht überein" to "The PINs do not match"),
        "pinFour" to ("Wähle eine 4-stellige PIN." to "Choose a 4-digit PIN."),
        "cancel" to ("Abbrechen" to "Cancel"),
        "resetAll" to ("Alles zurücksetzen" to "Reset all"),
        "resetHint" to ("Setzt alle Einstellungen auf die Standardwerte zurück: Ansicht, Design, Menü, Player, Ton, Genres, Live TV und mehr. Playlists, Favoriten, Verlauf, Fortsetzen-Positionen und die PIN der Kindersicherung bleiben erhalten. Den Cache leerst du unter Speicher." to "Resets all settings to their defaults: view, design, menu, player, sound, genres, Live TV and more. Playlists, favorites, history, resume positions and the parental-control PIN are kept. Clear the cache under Storage."),
        "resetBtn" to ("Alle Einstellungen zurücksetzen" to "Reset all settings"),
        "resetQ1" to ("Wirklich alle Einstellungen zurücksetzen?" to "Really reset all settings?"),
        "resetQ2" to ("Letzte Frage: Das lässt sich nicht rückgängig machen. Fortfahren?" to "Last question: this cannot be undone. Continue?"),
        "resetDone" to ("Alle Einstellungen wurden zurückgesetzt." to "All settings were reset."),
    )

    private fun tr(li: Int, de: String, en: String): String = when (li) {
        0 -> de
        1 -> en
        else -> I18nCore.translate(de, li).takeIf { it != de } ?: en
    }

    /** Text as a JavaScript string in single quotes, safe inside a script tag. */
    private fun js(s: String): String = "'" + s.replace("\\", "\\\\").replace("'", "\\'").replace("\n", " ").replace("<", "\\x3c") + "'"

    private fun html(s: String): String = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    fun page(li: Int): String {
        val lang = I18nCore.CODES.getOrElse(li) { "en" }
        val dir = if (lang == "ar") "rtl" else "ltr"
        val texts = TEXTS.joinToString(",") { (k, v) -> k + ":" + js(tr(li, v.first, v.second)) }
        return HEAD.replace("@LANG@", lang).replace("@DIR@", dir).replace("@TITLE@", html(tr(li, "Verwaltung", "Management"))) +
            "<script>var L={" + texts + "};" + SCRIPT + "</script></body></html>"
    }

    private val HEAD = """<!doctype html><html lang="@LANG@" dir="@DIR@"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover"><meta name="theme-color" content="#0b1220">
<title>TVMS · @TITLE@</title>
<style>
:root{--bg:#0b1220;--side:#0e1628;--panel:#121b31;--field:#16203a;--line:#243052;--fg:#f4f6fb;--mid:#c9d2e6;--muted:#8ea0c4;
--accent:#2ee59d;--ink:#06121f;--gold:#ffc857;--danger:#ff6b6b;--blue:#4cc2ff;color-scheme:dark}
*{box-sizing:border-box}
body{margin:0;background:var(--bg);color:var(--fg);font:15px/1.45 system-ui,-apple-system,"Segoe UI",Roboto,sans-serif}
button,input,select{font:inherit;color:inherit}
button{cursor:pointer}
:focus-visible{outline:2px solid var(--accent);outline-offset:2px}
[hidden]{display:none!important}
.app{display:grid;grid-template-columns:232px minmax(0,1fr);min-height:100vh}
aside{background:var(--side);border-right:1px solid var(--line);padding:20px 14px;display:flex;flex-direction:column;gap:22px;position:sticky;top:0;height:100vh}
.brand{display:flex;align-items:center;gap:10px;padding:0 8px}
.logo{width:34px;height:34px;border-radius:10px;background:radial-gradient(circle at 35% 35%,#5fd8ff,#1673e6 70%);display:grid;place-items:center}
.logo:after{content:"";border-left:11px solid #ff9a4a;border-top:7px solid transparent;border-bottom:7px solid transparent;margin-left:3px}
.brand b{font-size:20px;letter-spacing:.3px}
.brand small{display:block;color:var(--muted);font-size:12px;margin-top:-2px}
nav{display:flex;flex-direction:column;gap:4px}
nav a{display:flex;align-items:center;gap:12px;padding:10px 12px;border-radius:10px;color:var(--mid);text-decoration:none;font-weight:500}
nav a svg{width:18px;height:18px;flex:none;stroke:currentColor;fill:none;stroke-width:1.8}
nav a:hover{background:var(--panel)}
nav a.on{background:var(--panel);color:var(--fg)}
nav a.on svg{stroke:var(--accent)}
.tv{margin-top:auto;background:var(--panel);border:1px solid var(--line);border-radius:12px;padding:12px;font-size:13px;color:var(--mid)}
.dot{display:inline-block;width:8px;height:8px;border-radius:50%;background:var(--accent);margin-right:6px;box-shadow:0 0 0 3px #2ee59d33}
.tv.off .dot{background:var(--danger);box-shadow:0 0 0 3px #ff6b6b33}
.tv small{display:block;color:var(--muted);margin-top:4px}
main{padding:24px max(28px,env(safe-area-inset-right)) 120px max(28px,env(safe-area-inset-left));min-width:0}
h1{font-size:28px;line-height:1.15;margin:0 0 4px;font-weight:650}
.lead{color:var(--muted);margin:0 0 22px;max-width:65ch}
.card{background:var(--panel);border:1px solid var(--line);border-radius:14px;padding:18px}
.grid2{display:grid;grid-template-columns:minmax(0,1.1fr) minmax(0,1fr);gap:18px;align-items:start}
h2{font-size:17px;margin:0 0 12px}
label{display:block;font-size:13px;color:var(--muted);margin:12px 0 6px}
input[type=text],input[type=search],input[type=password],input[type=url],select{width:100%;background:var(--field);border:1px solid var(--line);border-radius:10px;padding:11px 12px}
.two{display:grid;grid-template-columns:minmax(0,1fr) minmax(0,1fr);gap:10px}
.seg{display:flex;gap:6px;background:var(--field);padding:4px;border-radius:10px;width:max-content;max-width:100%;flex-wrap:wrap}
.seg button{border:0;background:none;padding:7px 14px;border-radius:8px;color:var(--mid);font-weight:500}
.seg button.on{background:var(--panel);color:var(--fg)}
.btn{border:0;border-radius:10px;padding:10px 16px;font-weight:600;background:var(--field);color:var(--fg)}
.btn.primary{background:var(--accent);color:var(--ink)}
.btn.ghost{background:none;border:1px solid var(--line)}
.btn.small{padding:6px 12px;font-size:13px}
.btn:disabled{opacity:.5;cursor:default}
.actions{display:flex;gap:8px;flex-wrap:wrap;margin-top:16px}
.pl{display:flex;align-items:center;gap:10px;padding:12px 0;border-top:1px solid var(--line);flex-wrap:wrap}
.pl:first-child{border-top:0}
.pl .meta{min-width:0;flex:1 1 100%}
.pl b{display:block;overflow-wrap:anywhere}
.pl small{color:var(--muted);overflow-wrap:anywhere}
.pill{font-size:12px;font-weight:600;border-radius:999px;padding:3px 9px;white-space:nowrap}
.pill.ok{background:#2ee59d22;color:var(--accent)}
.pill.warn{background:#ffc85722;color:var(--gold)}
.pill.bad{background:#ff6b6b1f;color:var(--danger)}
.pill{background:var(--field);color:var(--mid)}
.hint{font-size:13px;color:var(--muted);margin-top:10px}
.result{margin-top:14px;border-radius:10px;padding:12px 14px;background:var(--field);font-size:14px}
.result b{display:block;margin-bottom:2px}
.result.ok b{color:var(--accent)}.result.bad b{color:var(--danger)}
.toolbar{display:flex;gap:10px;flex-wrap:wrap;align-items:center;margin-bottom:14px}
.toolbar input[type=search]{flex:1 1 220px;width:auto}
.toolbar select{flex:0 1 280px;width:auto}
.stats{display:flex;gap:18px;flex-wrap:wrap;color:var(--muted);font-size:13px;margin-bottom:14px}
.stats b{color:var(--fg);font-variant-numeric:tabular-nums}
.quick{display:flex;gap:8px;flex-wrap:wrap;align-items:center;background:#2ee59d0d;border:1px dashed #2ee59d55;border-radius:12px;padding:12px 14px;margin-bottom:16px}
.quick>span{color:var(--mid);font-size:14px;margin-right:4px}
.chip{border:1px solid var(--line);background:var(--field);border-radius:999px;padding:5px 12px;font-size:13px;font-weight:600;color:var(--mid)}
.chip.on{border-color:var(--accent);color:var(--accent);background:#2ee59d14}
.list{border:1px solid var(--line);border-radius:14px;overflow:hidden;background:var(--panel)}
.item{display:flex;align-items:center;gap:12px;padding:9px 14px;border-top:1px solid var(--line)}
.item:first-child{border-top:0}
.item.off .name{color:var(--muted);text-decoration:line-through;text-decoration-color:#8ea0c466}
.item.sel{background:#2ee59d0f}
.item.drag{opacity:.4}
.item.over{box-shadow:inset 0 2px 0 var(--accent)}
.handle{cursor:grab;color:var(--muted);user-select:none;font-size:16px;letter-spacing:-2px;width:18px;flex:none}
.name{min-width:0;flex:1;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
.name small{color:var(--muted);margin-left:8px}
.count{color:var(--muted);font-size:13px;font-variant-numeric:tabular-nums}
.empty{padding:22px 16px;color:var(--muted)}
input[type=checkbox]{width:18px;height:18px;accent-color:var(--accent);flex:none;margin:0}
.lnk{border:0;background:none;padding:4px 8px;border-radius:8px;font-size:13px;font-weight:600;color:var(--mid);white-space:nowrap}
.lnk:hover{background:var(--field)}
.lnk.blue{color:var(--blue)}
.logo{width:44px;height:30px;object-fit:contain;flex:none;border-radius:6px;background:#00000033}
.logo.none{visibility:hidden}
.editor{padding:12px 14px 14px 62px;border-top:1px solid var(--line);background:#0b122099;display:flex;flex-direction:column;gap:10px}
.editor p{margin:0;color:var(--muted);font-size:13px}
.editor .row{display:flex;gap:8px;flex-wrap:wrap;align-items:center}
.editor .row input{flex:1 1 260px;width:auto}
.gres{display:flex;flex-direction:column;gap:2px;max-height:320px;overflow:auto}
.gres button{border:0;background:none;text-align:left;padding:8px 10px;border-radius:8px;color:var(--fg)}
.gres button:hover,.gres button:focus-visible{background:var(--field)}
.gres small{color:var(--muted);margin-left:8px}
.prev{width:88px;height:56px;object-fit:contain;border-radius:8px;background:#00000033}
.star{border:0;background:none;font-size:18px;color:var(--muted);padding:0 4px;line-height:1}
.star.on{color:var(--gold)}
.bulk{position:fixed;left:50%;transform:translateX(-50%);bottom:calc(20px + env(safe-area-inset-bottom));background:#0f1730;border:1px solid var(--line);border-radius:14px;padding:10px 12px 10px 18px;display:flex;gap:10px;align-items:center;box-shadow:0 12px 40px #000a;z-index:20;max-width:calc(100% - 32px);flex-wrap:wrap}
.bulk b{font-variant-numeric:tabular-nums}
.toast{position:fixed;right:20px;top:calc(20px + env(safe-area-inset-top));background:var(--accent);color:var(--ink);font-weight:600;border-radius:10px;padding:10px 14px;z-index:30;max-width:calc(100% - 40px)}
.toast.bad{background:var(--danger)}
.setting{display:flex;gap:16px;align-items:flex-start;justify-content:space-between;padding:14px 0;border-top:1px solid var(--line)}
.setting:first-child{border-top:0}
.setting p{margin:4px 0 0;color:var(--muted);font-size:13px;max-width:60ch}
.switch{position:relative;width:46px;height:26px;flex:none;border-radius:999px;border:0;background:var(--field);box-shadow:inset 0 0 0 1px var(--line)}
.switch:after{content:"";position:absolute;top:3px;left:3px;width:20px;height:20px;border-radius:50%;background:var(--mid);transition:transform .15s}
.switch[aria-checked=true]{background:var(--accent)}
.switch[aria-checked=true]:after{transform:translateX(20px);background:var(--ink)}
.setgrid{display:grid;grid-template-columns:repeat(auto-fill,minmax(min(100%,460px),1fr));gap:18px;align-items:start}
.setgrid .card h2{margin-bottom:4px}
.setgrid select{width:auto;max-width:230px;flex:none}
.setgrid .setting b{display:block}
details.card>summary{cursor:pointer;list-style:none;display:flex;align-items:center;justify-content:space-between;gap:12px}
details.card>summary::-webkit-details-marker{display:none}
details.card>summary h2{margin:0}
details.card>summary:after{content:"+";color:var(--muted);font-size:20px;line-height:1}
details.card[open]>summary:after{content:"\2212"}
details.card[open]>summary{margin-bottom:8px}
.lrow{display:flex;gap:6px;align-items:center;flex:none}
.lrow .btn[disabled]{opacity:.35}
.codebox{font-size:22px;letter-spacing:.2em;font-weight:700;color:var(--accent);font-variant-numeric:tabular-nums}
.gate{max-width:380px;margin:12vh auto 0;padding:0 16px}
.gate input{font-size:26px;letter-spacing:.3em;text-align:center}
.err{color:var(--danger);font-size:14px;margin-top:10px}
@media (prefers-reduced-motion:reduce){*{transition:none!important}}
@media (max-width:820px){
 .app{grid-template-columns:minmax(0,1fr)}
 aside{position:fixed;inset:auto 0 0 0;height:auto;flex-direction:row;padding:6px 8px calc(6px + env(safe-area-inset-bottom));border-right:0;border-top:1px solid var(--line);z-index:15}
 .brand,.tv{display:none}
 nav{flex-direction:row;flex:1;justify-content:space-around}
 nav a{flex-direction:column;gap:3px;font-size:11px;padding:6px 4px}
 main{padding:20px max(16px,env(safe-area-inset-right)) 170px max(16px,env(safe-area-inset-left))}
 .grid2{grid-template-columns:minmax(0,1fr)}
 .handle,.count{display:none}
 .bulk{bottom:calc(76px + env(safe-area-inset-bottom))}
}
</style></head><body>
<div class="gate" id="gate" hidden><h1 id="gT"></h1><p class="lead" id="gH"></p><input id="gCode" type="text" inputmode="numeric" maxlength="6" autocomplete="off"><div class="actions"><button class="btn primary" id="gGo"></button></div><div class="err" id="gErr" hidden></div></div>
<div class="app" id="app" hidden>
<aside><div class="brand"><div class="logo"></div><div><b>TVMS</b><small id="bSub"></small></div></div>
<nav id="nav">
<a href="#playlists" data-v="playlists"><svg viewBox="0 0 24 24"><path d="M4 6h16M4 12h10M4 18h7"/><path d="M17 15v6M14 18h6"/></svg><span data-t="nPl"></span></a>
<a href="#categories" data-v="categories"><svg viewBox="0 0 24 24"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/></svg><span data-t="nCat"></span></a>
<a href="#channels" data-v="channels"><svg viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="12" rx="2"/><path d="M8 21h8"/></svg><span data-t="nCh"></span></a>
<a href="#favourites" data-v="favourites"><svg viewBox="0 0 24 24"><path d="m12 3 2.8 5.7 6.2.9-4.5 4.4 1 6.2L12 17.3 6.5 20.2l1-6.2L3 9.6l6.2-.9z"/></svg><span data-t="nFav"></span></a>
<a href="#settings" data-v="settings"><svg viewBox="0 0 24 24"><path d="M4 6h10M18 6h2M4 12h4M12 12h8M4 18h12M20 18h0"/><circle cx="16" cy="6" r="2"/><circle cx="10" cy="12" r="2"/><circle cx="18" cy="18" r="2"/></svg><span data-t="nSet"></span></a>
<a href="#portal" data-v="portal"><svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="3"/><path d="M12 2v3M12 19v3M2 12h3M19 12h3M4.9 4.9l2.1 2.1M17 17l2.1 2.1M4.9 19.1 7 17M17 7l2.1-2.1"/></svg><span data-t="nPortal"></span></a>
<a href="/r" id="remoteLink"><svg viewBox="0 0 24 24"><rect x="7" y="2" width="10" height="20" rx="3"/><circle cx="12" cy="8" r="2"/><path d="M10 14h4M10 17h4"/></svg><span data-t="nRemote"></span></a>
</nav>
<div class="tv" id="tv"><span class="dot"></span><span id="tvT"></span><small id="tvS"></small></div></aside>
<main>
<section id="v-playlists" hidden>
<h1 data-t="nPl"></h1><p class="lead" data-t="plLead"></p>
<div class="grid2"><div class="card"><h2 data-t="plAdd"></h2>
<div class="seg" id="plKind"><button class="on" data-k="x" data-t="xtream"></button><button data-k="u" data-t="m3u"></button></div>
<div id="fX"><label for="srv" data-t="server"></label><input id="srv" type="url" placeholder="http://server.com:8080" autocomplete="off">
<div class="two"><div><label for="usr" data-t="user"></label><input id="usr" type="text" autocomplete="off"></div><div><label for="pw" data-t="pass"></label><input id="pw" type="password" autocomplete="off"></div></div></div>
<div id="fU" hidden><label for="url" data-t="m3u"></label><input id="url" type="url" placeholder="http://…/get.php?…" autocomplete="off"></div>
<div class="actions"><button class="btn primary" id="plAddBtn" data-t="add"></button><button class="btn ghost" id="plTestBtn" data-t="test"></button></div>
<p class="hint" id="testHint" data-t="testHint"></p><div id="testRes"></div><div id="plState"></div></div>
<div class="card"><h2 data-t="plMine"></h2><div id="plList"></div><div class="actions"><a class="btn ghost small" href="/add" id="moreLink" data-t="more" style="text-decoration:none"></a></div></div></div>
</section>
<section id="v-categories" hidden>
<h1 data-t="nCat"></h1><p class="lead" data-t="catLead"></p>
<div class="toolbar"><div class="seg" id="catArea"><button class="on" data-a="live" data-t="live"></button><button data-a="movie" data-t="movies"></button><button data-a="series" data-t="series"></button></div>
<input type="search" id="catQ" data-ph="catSearch"></div>
<div class="quick" id="quick"><span data-t="onlyThese"></span><span id="chips"></span><button class="btn primary small" id="keepBtn" data-t="hideRest"></button></div>
<div class="stats" id="catStats"></div>
<div class="actions" id="catSel"><button class="btn small" id="catAll"></button><button class="btn ghost small" id="catNone" data-t="selNone"></button></div><div class="list" id="catList"></div>
</section>
<section id="v-channels" hidden>
<h1 data-t="nCh"></h1><p class="lead" data-t="chLead"></p>
<div class="toolbar"><select id="chCat"></select><input type="search" id="chQ" data-ph="chSearch"></div>
<div class="stats" id="chStats"></div><div class="list" id="chList"></div>
</section>
<section id="v-favourites" hidden>
<h1 data-t="nFav"></h1><p class="lead" data-t="favLead"></p><div class="list" id="favList"></div>
</section>
<section id="v-settings" hidden>
<h1 data-t="nSet"></h1><p class="lead" data-t="setLead"></p><div id="setBody" class="setgrid"></div>
</section>
<section id="v-portal" hidden>
<h1 data-t="nPortal"></h1>
<div class="card"><div class="setting"><div><b data-t="always"></b><p data-t="alwaysH"></p></div><button class="switch" id="always" role="switch" aria-checked="false"></button></div>
<div class="setting" id="fixedRow" hidden><div><b data-t="fixedCode"></b><p data-t="fixedCodeH"></p></div><span class="codebox" id="fixedCode"></span></div>
<div class="setting"><div><b data-t="address"></b><p data-t="lanOnly"></p></div><code id="addr" style="color:var(--accent);overflow-wrap:anywhere"></code></div></div>
</section>
</main></div>
<div class="bulk" id="bulk" hidden><span><b id="bulkN">0</b> <span data-t="selected"></span></span><button class="btn small" id="bulkAll" data-t="selAll"></button><button class="btn small" id="bulkHide" data-t="hide"></button><button class="btn small" id="bulkShow" data-t="show"></button><button class="btn ghost small" id="bulkClear" data-t="clear"></button></div>
<div class="toast" id="toast" hidden></div>
"""

    private val SCRIPT = """
function E(id){return document.getElementById(id)}
function esc(s){return String(s==null?'':s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;')}
function num(n){try{return Number(n).toLocaleString()}catch(e){return String(n)}}
var code='';try{code=new URLSearchParams(location.search).get('code')||localStorage.getItem('tvms_code')||''}catch(e){}
function saveCode(c){code=c;try{localStorage.setItem('tvms_code',c)}catch(e){}}
document.querySelectorAll('[data-t]').forEach(function(e){e.textContent=L[e.getAttribute('data-t')]||''});
document.querySelectorAll('[data-ph]').forEach(function(e){e.placeholder=L[e.getAttribute('data-ph')]||''});
E('bSub').textContent=L.title;E('addr').textContent=location.origin+'/';
var tt;function toast(t,bad){var e=E('toast');e.textContent=t;e.className='toast'+(bad?' bad':'');e.hidden=false;clearTimeout(tt);tt=setTimeout(function(){e.hidden=true},2200)}
function setTv(ok){E('tv').className='tv'+(ok?'':' off');E('tvT').textContent=ok?L.tvOk:L.tvOff;E('tvS').textContent=ok?L.tvOkSub:''}
// API: GET for reading, POST for long bulk lists. 403/429 = code wrong or locked: back to the code screen.
function api(name,params,post){
 var body='code='+encodeURIComponent(code);for(var k in params||{})body+='&'+k+'='+encodeURIComponent(params[k]);
 var req=post?fetch('/api/'+name,{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:body}):fetch('/api/'+name+'?'+body);
 return req.then(function(r){
  if(r.status==403||r.status==429){gate(r.status==429?L.locked:L.badCode);throw 'code'}
  if(!r.ok)throw r.status;setTv(true);return r.json()
 },function(e){setTv(false);throw e})
}
function fail(e){if(e!=='code')toast(L.err,true)}
// Code screen
function gate(msg){E('app').hidden=true;E('bulk').hidden=true;E('gate').hidden=false;E('gT').textContent=L.codeT;E('gH').textContent=L.codeH;E('gGo').textContent=L.open;
 E('gErr').hidden=!msg;E('gErr').textContent=msg||'';E('gCode').value='';E('gCode').focus()}
function tryCode(c){saveCode(c);api('pls').then(function(){E('gate').hidden=true;E('app').hidden=false;route()}).catch(function(){})}
E('gGo').onclick=function(){var c=E('gCode').value.trim();if(c)tryCode(c)};
E('gCode').onkeydown=function(e){if(e.key==='Enter')E('gGo').click()};
// Navigation (hash)
var views=['playlists','categories','channels','favourites','settings','portal'];
function route(){var v=location.hash.slice(1);if(views.indexOf(v)<0)v='playlists';
 views.forEach(function(x){E('v-'+x).hidden=x!==v});
 document.querySelectorAll('#nav a[data-v]').forEach(function(a){a.classList.toggle('on',a.getAttribute('data-v')===v)});
 sel={};selKind='';bulk();
 E('remoteLink').href='/r?code='+encodeURIComponent(code);E('moreLink').href='/add';
 ({playlists:function(){loadPl();plPoll()},categories:loadCats,channels:function(){if(E('chCat').options.length)loadChCats();loadChans()},favourites:loadFavs,settings:loadSets,portal:loadPortal})[v]()}
window.addEventListener('hashchange',route);
function seg(id,cb){E(id).addEventListener('click',function(e){var b=e.target.closest('button');if(!b)return;E(id).querySelectorAll('button').forEach(function(x){x.classList.toggle('on',x===b)});cb(b)})}
// ---------- Playlists
var plKind='x';
seg('plKind',function(b){plKind=b.getAttribute('data-k');E('fX').hidden=plKind!=='x';E('fU').hidden=plKind!=='u';E('plTestBtn').hidden=plKind!=='x';E('testHint').hidden=plKind!=='x';E('testRes').innerHTML=''});
function accHtml(r){
 if(r.na)return '<div class="result">'+esc(L.noXtream)+'</div>';
 if(r.err!=null){var m=r.err==0?L.noConn:r.err==-1?L.noAnswer:(r.err==401||r.err==403)?L.denied:L.httpErr+' '+r.err;return '<div class="result bad"><b>'+esc(L.accBad)+'</b>'+esc(m)+'</div>'}
 var lines=[];if(r.st)lines.push(esc(r.st));
 if(r.exp>0)lines.push(esc(L.until)+' '+esc(new Date(r.exp*1000).toLocaleDateString()));
 if(r.max>0)lines.push(esc(L.conns)+': '+r.max+' ('+r.act+' '+esc(L.inUse)+')');
 if(r.trial)lines.push(esc(L.trial));
 return '<div class="result '+(r.ok?'ok':'bad')+'"><b>'+esc(r.ok?L.accOk:L.accBad)+'</b>'+lines.join(' · ')+(r.ok?'':'<br>'+esc(L.denied))+'</div>'}
E('plTestBtn').onclick=function(){var h=E('srv').value.trim(),u=E('usr').value.trim(),p=E('pw').value.trim();if(!h||!u||!p){toast(L.fill,true);return}
 var b=this;b.disabled=true;E('testRes').innerHTML='';api('pltest',{host:h,user:u,pass:p},true).then(function(r){E('testRes').innerHTML=accHtml(r)}).catch(fail).then(function(){b.disabled=false})};
E('plAddBtn').onclick=function(){var body='code='+encodeURIComponent(code);
 if(plKind==='x'){var h=E('srv').value.trim(),u=E('usr').value.trim(),p=E('pw').value.trim();if(!h||!u||!p){toast(L.fill,true);return}body+='&host='+encodeURIComponent(h)+'&user='+encodeURIComponent(u)+'&pass='+encodeURIComponent(p)}
 else{var x=E('url').value.trim();if(!/^https?:\/\//i.test(x)){toast(L.fillUrl,true);return}body+='&url='+encodeURIComponent(x)}
 fetch('/send',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:body}).then(function(r){
  if(r.status==403||r.status==429){gate(r.status==429?L.locked:L.badCode);return}
  if(!r.ok)throw r.status;toast(L.loading);E('pw').value='';plWatch=true;clearTimeout(plTimer);plTimer=setTimeout(plPoll,1200)}).catch(fail)};
// B-046: queue, running load and outcome of playlists sent from here (polled while something runs)
var plWatch=false,plTimer;
function plPoll(){clearTimeout(plTimer);api('plstate').then(function(s){
 var busy=s.busy||s.run||s.q.length,h='';
 if(s.run)h+='<div class="result"><b>'+esc(L.stRun.replace('{0}',s.run))+'</b></div>';
 else if(s.busy&&s.q.length)h+='<div class="result"><b>'+esc(L.stBusy)+'</b></div>';
 s.q.forEach(function(q){h+='<div class="result">'+esc(L.stWait.replace('{0}',q))+'</div>'});
 if(!busy&&plWatch&&s.last){h='<div class="result '+(s.last.ok?'ok':'bad')+'"><b>'+esc((s.last.ok?L.stOk:L.stBad).replace('{0}',s.last.h))+'</b>'+esc(s.last.err)+'</div>';plWatch=false;loadPl()}
 E('plState').innerHTML=h;if(busy)plTimer=setTimeout(plPoll,2000)}).catch(function(){})}
function endPill(e){if(!e)return '';var d=Math.ceil((e-Date.now()/1000)/86400);
 if(d<=0)return '<span class="pill bad">'+esc(L.ended)+'</span>';
 if(d<=7)return '<span class="pill warn">'+esc(L.endsIn.replace('{0}',d))+'</span>';
 return '<span class="pill">'+esc(L.until)+' '+esc(new Date(e*1000).toLocaleDateString())+'</span>'}
function loadPl(){api('pls').then(function(l){
 E('plList').innerHTML=l.length?l.map(function(p){return '<div class="pl" data-i="'+p.i+'"><div class="meta"><b>'+esc(p.n)+'</b><small>'+esc(p.h)+'</small></div>'+endPill(p.e)+
  (p.a?'<span class="pill ok">'+esc(L.active)+'</span>':'<button class="lnk blue" data-a="use">'+esc(L.use)+'</button>')+
  '<button class="lnk" data-a="info">'+esc(L.check)+'</button><button class="lnk" data-a="ren">'+esc(L.rename)+'</button><button class="lnk" data-a="del">'+esc(L.remove)+'</button><div class="acc" style="flex-basis:100%"></div></div>'}).join(''):'<div class="empty">—</div>'
}).catch(fail)}
E('plList').onclick=function(e){var b=e.target.closest('[data-a]');if(!b)return;var row=b.closest('.pl'),i=row.getAttribute('data-i'),a=b.getAttribute('data-a');
 if(a==='use')api('plmain',{i:i}).then(function(r){if(r.busy){toast(L.stBusyTry,true);return}toast(L.loading);setTimeout(loadPl,1500)}).catch(fail);
 if(a==='info'){b.disabled=true;api('plinfo',{i:i}).then(function(r){row.querySelector('.acc').innerHTML=accHtml(r)}).catch(fail).then(function(){b.disabled=false})}
 if(a==='ren'){var n=prompt(L.newName,row.querySelector('b').textContent);if(n&&n.trim())api('plren',{i:i,n:n.trim()}).then(function(){toast(L.saved);setTimeout(loadPl,400)}).catch(fail)}
 if(a==='del'&&confirm(L.askRemove))api('pldel',{i:i}).then(function(r){if(r.busy){toast(L.stBusyTry,true);return}toast(L.saved);setTimeout(loadPl,800)}).catch(fail)};
// ---------- Selection + bulk bar (categories and channels)
var sel={},selKind='';
function selCount(){return Object.keys(sel).length}
function bulk(){E('bulk').hidden=selCount()===0;E('bulkN').textContent=selCount()}
E('bulkClear').onclick=function(){sel={};bulk();if(selKind==='cat')drawCats();else drawChans()};
E('bulkAll').onclick=function(){(selKind==='cat'?shownCats():chans).forEach(function(x){sel[selKind==='cat'?x.g:x.i]=1});bulk();if(selKind==='cat')drawCats();else drawChans()};
E('bulkHide').onclick=function(){bulkSet(true)};E('bulkShow').onclick=function(){bulkSet(false)};
// Long lists go in pieces that fit the server's 8 KB body limit
function chunks(list){var out=[],cur=[],len=0;list.forEach(function(x){var l=encodeURIComponent(x).length+3;if(len+l>6500&&cur.length){out.push(cur);cur=[];len=0}cur.push(x);len+=l});if(cur.length)out.push(cur);return out}
function sendBulk(action,key,list,h,extra){return chunks(list).reduce(function(p,part){return p.then(function(){var o={h:h?1:0};o[key]=part.join('\n');for(var k in extra||{})o[k]=extra[k];return api(action,o,true)})},Promise.resolve())}
function bulkSet(h){var keys=Object.keys(sel),n=keys.length;if(!n)return;
 var p=selKind==='cat'?catBulk(keys,h):sendBulk('vchhidem','id',keys,h);
 p.then(function(){toast(n+' · '+(h?L.hidden:L.shown));sel={};bulk();if(selKind==='cat')loadCats();else loadChans()}).catch(fail)}
// ---------- Categories
var area='live',cats=[],keep={};
try{keep=JSON.parse(localStorage.getItem('tvms_keep')||'{}')}catch(e){}
seg('catArea',function(b){area=b.getAttribute('data-a');sel={};bulk();loadCats()});
E('catQ').oninput=drawCats;
// B-047: select or deselect all categories in view (all of the area, or the search hits)
E('catAll').onclick=function(){selKind='cat';shownCats().forEach(function(c){sel[c.g]=1});bulk();drawCats()};
E('catNone').onclick=function(){sel={};bulk();drawCats()};
// B-047: hide/show many categories fast. When most of the area is meant, send the few others with inv=1 (one request,
// one change on the TV) instead of thousands of names in many pieces.
function catBulk(keys,h){var on={};keys.forEach(function(k){on[k]=1});
 var rest=cats.filter(function(c){return !on[c.g]}).map(function(c){return c.g});
 var len=rest.reduce(function(n,g){return n+encodeURIComponent(g).length+3},0);
 if(keys.length>rest.length&&len<=6500)return api('vhidem',{a:area,h:h?1:0,inv:1,g:rest.join('\n')},true);
 return sendBulk('vhidem','g',keys,h,{a:area})}
function loadCats(){api('vcats',{a:area}).then(function(r){cats=r.c||[];drawCats()}).catch(fail)}
function shownCats(){var q=E('catQ').value.toLowerCase();return cats.filter(function(c){return !q||(c.l||c.g).toLowerCase().indexOf(q)>=0})}
function prefixes(){var m={};cats.forEach(function(c){if(c.p)m[c.p]=(m[c.p]||0)+1});return Object.keys(m).filter(function(p){return m[p]>0}).sort()}
function drawCats(){
 var ps=prefixes();E('quick').hidden=ps.length<2;
 E('chips').innerHTML=ps.map(function(p){return '<button class="chip'+(keep[p]?' on':'')+'" data-p="'+esc(p)+'">'+esc(p)+'</button>'}).join(' ');
 var vis=0,hid=0,items=0;cats.forEach(function(c){if(c.gen)return;if(c.h)hid++;else{vis++;items+=c.n||0}});
 E('catAll').textContent=L.selAll+' ('+num(shownCats().length)+')';
 E('catStats').innerHTML='<span><b>'+vis+'</b> '+esc(L.visible)+'</span><span><b>'+hid+'</b> '+esc(L.hiddenN)+'</span><span><b>'+num(items)+'</b> '+esc(area==='live'?L.chOnTv:L.tOnTv)+'</span>';
 var l=shownCats();
 E('catList').innerHTML=l.length?l.map(function(c){var on=!!sel[c.g];return '<div class="item'+(c.h?' off':'')+(on?' sel':'')+'" data-g="'+esc(c.g)+'"'+(c.gen||E('catQ').value?'':' draggable="true"')+'>'+
  (c.gen?'<span class="handle"></span>':'<span class="handle" title="'+esc(L.dragHint)+'">⋮⋮</span>')+
  '<input type="checkbox"'+(on?' checked':'')+'><span class="name">'+esc(c.l||c.g)+(c.gen?'<small>'+esc(L.genre)+'</small>':'')+'</span>'+
  (c.gen?'':'<span class="count">'+num(c.n||0)+'</span>')+'<button class="lnk" data-a="t">'+esc(c.h?L.show:L.hide)+'</button></div>'}).join(''):'<div class="empty">'+esc(L.noCats)+'</div>'}
E('chips').onclick=function(e){var b=e.target.closest('[data-p]');if(!b)return;var p=b.getAttribute('data-p');if(keep[p])delete keep[p];else keep[p]=1;try{localStorage.setItem('tvms_keep',JSON.stringify(keep))}catch(x){}drawCats()};
E('keepBtn').onclick=function(){if(!Object.keys(keep).length){toast(L.pickFirst,true);return}
 var hide=[],show=[];cats.forEach(function(c){if(c.gen)return;var k=c.p&&keep[c.p];if(k&&c.h)show.push(c.g);if(!k&&!c.h)hide.push(c.g)});
 var p=Promise.resolve();if(hide.length)p=p.then(function(){return catBulk(hide,true)});if(show.length)p=p.then(function(){return catBulk(show,false)});
 p.then(function(){toast(hide.length+' · '+L.hidden);loadCats()}).catch(fail)};
E('catList').addEventListener('click',function(e){var it=e.target.closest('.item');if(!it)return;var g=it.getAttribute('data-g');
 if(e.target.matches('[data-a=t]')){var c=cats.filter(function(x){return x.g===g})[0];api('vhide',{a:area,g:g,h:c.h?0:1}).then(function(){toast(c.h?L.shown:L.hidden);c.h=!c.h;drawCats()}).catch(fail)}
 else if(e.target.matches('input')){selKind='cat';if(e.target.checked)sel[g]=1;else delete sel[g];it.classList.toggle('sel',e.target.checked);bulk()}});
// Drag and drop: the server moves the category by the number of places between the two rows
function dragList(el,onDrop){var from=null;
 el.addEventListener('dragstart',function(e){var it=e.target.closest('.item');if(!it)return;from=it;it.classList.add('drag');try{e.dataTransfer.setData('text/plain','x')}catch(x){}});
 el.addEventListener('dragend',function(){el.querySelectorAll('.item').forEach(function(x){x.classList.remove('drag','over')})});
 el.addEventListener('dragover',function(e){e.preventDefault();el.querySelectorAll('.over').forEach(function(x){x.classList.remove('over')});var t=e.target.closest('.item');if(t)t.classList.add('over')});
 el.addEventListener('drop',function(e){e.preventDefault();var to=e.target.closest('.item');if(!from||!to||from===to)return;var rows=[].slice.call(el.querySelectorAll('.item[draggable]'));
  var fi=rows.indexOf(from),ti=rows.indexOf(to);if(fi<0||ti<0)return;onDrop(from,ti-fi);from=null})}
dragList(E('catList'),function(row,d){var g=row.getAttribute('data-g');
 api('vmove',{a:area,g:g,d:d}).then(function(){toast(L.moved);loadCats()}).catch(fail)});
// ---------- Channels
var chans=[],favIds={};
function loadChCats(){api('vcats',{a:'live'}).then(function(r){var cur=E('chCat').value;
 E('chCat').innerHTML='<option value="">'+esc(L.chEdited)+'</option><option value="__ng">'+esc(L.noGuideF)+'</option>'+(r.c||[]).filter(function(c){return !c.gen&&!c.h}).map(function(c){return '<option'+(c.g===cur?' selected':'')+'>'+esc(c.g)+'</option>'}).join('')}).catch(fail)}
var chTimer;E('chQ').oninput=function(){clearTimeout(chTimer);chTimer=setTimeout(loadChans,300)};
E('chCat').onchange=function(){E('chQ').value='';loadChans()};
var openEd=null;
function loadChans(){if(!E('chCat').options.length)loadChCats();var g=E('chCat').value,q=E('chQ').value.trim(),o={};
 if(g==='__ng'){o.f='ng';if(q)o.q=q}else if(q)o.q=q;else if(g)o.g=g;
 Promise.all([api('vchans',o),api('favs')]).then(function(r){chans=r[0];favIds={};r[1].forEach(function(f){favIds[f.id]=1});drawChans(g==='__ng'?'ng':(!q&&!g))}).catch(fail)}
function editorHtml(c){
 if(!openEd||openEd.id!==c.i)return '';
 if(openEd.k==='g')return '<div class="editor" data-for="'+esc(c.i)+'"><p>'+esc(L.guideHint)+'</p><div class="row"><input type="search" class="gq" placeholder="'+esc(L.guideSearch)+'" value="'+esc(openEd.q||'')+'">'+
  (c.gm?'<button class="btn small" data-e="gauto">'+esc(L.auto)+'</button>':'')+'</div><div class="gres"></div></div>';
 return '<div class="editor" data-for="'+esc(c.i)+'"><p>'+esc(L.logoHint)+'</p><div class="row"><img class="prev" alt=""'+(c.l?' src="'+esc(c.l)+'"':'')+'><input type="url" class="lu" placeholder="'+esc(L.logoUrl)+'" value="'+esc(c.cl?c.l:'')+'">'+
  '<button class="btn primary small" data-e="lsave">'+esc(L.save)+'</button>'+(c.cl?'<button class="btn small" data-e="lprov">'+esc(L.logoProv)+'</button>':'')+'</div></div>'}
function guideSearch(box,c){var q=box.querySelector('.gq').value.trim();openEd.q=q;var res=box.querySelector('.gres');if(q.length<2){res.innerHTML='';return}
 api('guides',{q:q}).then(function(r){if(!r.n){res.innerHTML='<p>'+esc(L.guideNotLoaded)+'</p>';return}
  res.innerHTML=r.c.length?r.c.map(function(x){return '<button data-g="'+esc(x.g)+'">'+esc(x.n)+'<small>'+esc(x.p?L.now+': '+x.p:x.g)+'</small></button>'}).join(''):'<p>'+esc(L.noCh)+'</p>'}).catch(fail)}
function low(s){return document.documentElement.lang==='de'?s:String(s).toLowerCase()}
function drawChans(edited){if(edited!==undefined)drawChans.mode=edited;edited=drawChans.mode;var hid=0,ren=0;chans.forEach(function(c){if(c.h)hid++;if(c.r)ren++});
 E('chStats').innerHTML='<span><b>'+chans.length+'</b> '+esc(low(L.nCh))+'</span><span><b>'+hid+'</b> '+esc(L.hiddenN)+'</span><span><b>'+ren+'</b> '+esc(low(L.renamed))+'</span>';
 E('chList').innerHTML=chans.length?chans.map(function(c){var on=!!sel[c.i];return '<div class="item'+(c.h?' off':'')+(on?' sel':'')+'" data-i="'+esc(c.i)+'"><input type="checkbox"'+(on?' checked':'')+'>'+
  '<button class="star'+(favIds[c.i]?' on':'')+'" data-a="f" title="'+esc(favIds[c.i]?L.favRm:L.favAdd)+'">★</button>'+
  '<img class="logo'+(c.l?'':' none')+'" alt="" loading="lazy"'+(c.l?' src="'+esc(c.l)+'"':'')+' onerror="this.classList.add(\'none\')">'+
  '<span class="name">'+esc(c.t)+(c.r?'<small>'+esc(L.was)+' '+esc(c.o)+'</small>':'<small>'+esc(c.g)+'</small>')+'</span>'+
  (c.gm?'<span class="pill">'+esc(L.guide)+': '+esc(c.gn||c.gm)+'</span>':(c.gd?'':'<span class="pill warn">'+esc(L.noGuide)+'</span>'))+
  '<button class="lnk" data-a="gd">'+esc(L.guide)+'</button><button class="lnk" data-a="lg">'+esc(L.logo)+'</button>'+
  '<button class="lnk blue" data-a="r">'+esc(c.r?L.orig:L.rename)+'</button><button class="lnk" data-a="t">'+esc(c.h?L.show:L.hide)+'</button></div>'+editorHtml(c)}).join(''):'<div class="empty">'+esc(edited==='ng'?L.noGuideList:edited===true?L.noEdited:L.noCh)+'</div>'
 var ed=E('chList').querySelector('.editor');if(ed){var f=ed.querySelector('.gq,.lu');if(f)f.focus();if(openEd.k==='g'&&openEd.q)guideSearch(ed,null)}}
E('chList').addEventListener('input',function(e){if(e.target.classList.contains('gq')){clearTimeout(chTimer);var box=e.target.closest('.editor');chTimer=setTimeout(function(){guideSearch(box)},300)}
 if(e.target.classList.contains('lu')){var p=e.target.closest('.editor').querySelector('.prev'),v=e.target.value.trim();if(/^https?:\/\//i.test(v))p.src=v}});
E('chList').addEventListener('click',function(e){var box=e.target.closest('.editor');
 if(box){var cid=box.getAttribute('data-for');var gb=e.target.closest('[data-g]'),ea=e.target.getAttribute('data-e');
  if(gb)api('chguide',{id:cid,g:gb.getAttribute('data-g')}).then(function(r){toast(r.reload?L.guideReload:L.guideSet);openEd=null;loadChans()}).catch(fail);
  else if(ea==='gauto')api('chguide',{id:cid,g:''}).then(function(){toast(L.saved);openEd=null;loadChans()}).catch(fail);
  else if(ea==='lsave'){var v=box.querySelector('.lu').value.trim();if(!/^https?:\/\//i.test(v)){toast(L.logoBad,true);return}
   api('chlogo',{id:cid,l:v}).then(function(r){if(!r.ok){toast(L.logoBad,true);return}toast(L.logoSet);openEd=null;loadChans()}).catch(fail)}
  else if(ea==='lprov')api('chlogo',{id:cid,l:''}).then(function(){toast(L.saved);openEd=null;loadChans()}).catch(fail);
  return}
 var it=e.target.closest('.item');if(!it)return;var id=it.getAttribute('data-i'),c=chans.filter(function(x){return x.i===id})[0];if(!c)return;
 var a=e.target.getAttribute('data-a');
 if(a==='gd'||a==='lg'){var k=a==='gd'?'g':'l';openEd=(openEd&&openEd.id===id&&openEd.k===k)?null:{id:id,k:k,q:a==='gd'?(c.o||c.t).replace(/^[^|]*\|\s*/,''):''};drawChans();return}
 if(a==='t')api('vchhide',{id:id,h:c.h?0:1}).then(function(){toast(c.h?L.shown:L.hidden);c.h=!c.h;drawChans()}).catch(fail);
 else if(a==='f')api('fav',{id:id}).then(function(r){if(r.f)favIds[id]=1;else delete favIds[id];drawChans()}).catch(fail);
 else if(a==='r'){if(c.r)api('vchren',{id:id,n:''}).then(function(){toast(L.restored);c.t=c.o;c.r=false;drawChans()}).catch(fail);
  else{var nm=it.querySelector('.name');nm.innerHTML='<input type="text" maxlength="60" style="padding:6px 10px">';var inp=nm.querySelector('input');inp.value=c.t;inp.focus();inp.select();var done=false;
   function fin(save){if(done)return;done=true;var v=inp.value.trim();if(!save||!v||v===c.t){drawChans();return}api('vchren',{id:id,n:v}).then(function(){toast(L.renamed);c.t=v;c.r=v!==c.o;drawChans()}).catch(fail)}
   inp.onkeydown=function(k){if(k.key==='Enter')fin(true);if(k.key==='Escape')fin(false)};inp.onblur=function(){fin(true)}}}
 else if(e.target.matches('input[type=checkbox]')){selKind='ch';if(e.target.checked)sel[id]=1;else delete sel[id];it.classList.toggle('sel',e.target.checked);bulk()}});
// ---------- Favourites
var favs=[];
function loadFavs(){api('favs').then(function(l){favs=l;
 E('favList').innerHTML=l.length?l.map(function(f,i){return '<div class="item" draggable="true" data-i="'+esc(f.id)+'"><span class="handle" title="'+esc(L.dragHint)+'">⋮⋮</span><span class="count">'+(i+1)+'</span><span class="name">'+esc(f.t)+'<small>'+esc(f.g)+'</small></span><button class="lnk" data-a="rm">'+esc(L.remove)+'</button></div>'}).join(''):'<div class="empty">'+esc(L.noFav)+'</div>'}).catch(fail)}
E('favList').addEventListener('click',function(e){if(e.target.getAttribute('data-a')!=='rm')return;var id=e.target.closest('.item').getAttribute('data-i');api('fav',{id:id}).then(function(){toast(L.favRm);loadFavs()}).catch(fail)});
dragList(E('favList'),function(row,d){api('favmove',{id:row.getAttribute('data-i'),d:d}).then(function(){toast(L.moved);loadFavs()}).catch(fail)});
// ---------- App settings (B-028)
var LI=(function(){var c=document.documentElement.lang;var i=['de','en','tr','bs','hr','sr','es','fr','it','nl','ar','pl','zh','pt'].indexOf(c);return i<0?1:i})();
function swHtml(on,attrs){return '<button class="switch" role="switch" aria-checked="'+(on?'true':'false')+'" '+attrs+'></button>'}
// B-036: every section folds; which ones are open survives the reload after a change
var openSec={};
function secOpen(k,t){return '<details class="card" data-sec="'+esc(k)+'"'+(openSec[k]?' open':'')+'><summary><h2>'+esc(t)+'</h2></summary>'}
// B-036: ordered list (main menu, home rows): up, down and shown/hidden, like Settings > Menu on the TV
function listCard(k,t,items,lab){return secOpen('list-'+k,t)+items.map(function(e,i){
  return '<div class="setting" data-lk="'+k+'" data-lid="'+esc(e.id)+'"><div><b>'+esc(e.l)+'</b></div><div class="lrow">'+
   '<button class="btn small" data-mv="-1" title="'+esc(lab.up)+'"'+(e.fixPos||i===0||items[i-1].fixPos?' disabled':'')+'>&#8593;</button>'+
   '<button class="btn small" data-mv="1" title="'+esc(lab.down)+'"'+(e.fixPos||i===items.length-1?' disabled':'')+'>&#8595;</button>'+
   (e.fixShow?'':swHtml(e.on,'data-ls="1"'))+'</div></div>'}).join('')+'</details>'}
function loadSets(){Promise.all([api('sets',{li:LI}),api('langs'),api('orders',{li:LI}),api('admin',{li:LI})]).then(function(r){var d=r[0],langs=r[1],ls=r[2];adm=r[3];
 var h=d.s.map(function(sec){return secOpen(sec.t,sec.t)+sec.i.map(function(e){
  var ctl=e.o?'<select data-set="'+esc(e.id)+'">'+e.o.map(function(o,i){return '<option value="'+i+'"'+(i===e.v?' selected':'')+'>'+esc(o)+'</option>'}).join('')+'</select>'
   :swHtml(e.v===1,'data-set="'+esc(e.id)+'"');
  return '<div class="setting"><div><b>'+esc(e.l)+'</b>'+(e.d?'<p>'+esc(e.d)+'</p>':'')+'</div>'+ctl+'</div>'}).join('')+'</details>'}).join('');
 h+=listCard('menu',ls.labels.menu,ls.menu,ls.labels)+listCard('home',ls.labels.home,ls.home,ls.labels);
 h+=secOpen('lang',L.language)+'<div class="setting"><div><b>'+esc(L.language)+'</b></div><select id="appLang"><option value=""'+(langs.c?'':' selected')+'>'+esc(L.auto)+'</option>'+
  langs.l.map(function(x){return '<option value="'+esc(x.c)+'"'+(x.c===langs.c?' selected':'')+'>'+esc(x.n)+'</option>'}).join('')+'</select></div></details>';
 h+=secOpen('parental',L.parental)+'<div class="setting"><div><b>'+esc(L.hideAdult)+'</b></div>'+swHtml(d.adult.hide,'id="adultSw"')+'</div>'+
  '<div class="setting" id="pinRow" hidden><div><b>'+esc(L.pinNeed)+'</b></div><div class="row" style="display:flex;gap:8px"><input id="pinIn" type="password" inputmode="numeric" maxlength="8" style="width:120px"><button class="btn primary small" id="pinGo">OK</button></div></div>'+
  '<div class="setting"><div><b>PIN</b></div><div class="lrow">'+(d.adult.pin?'<button class="btn small" id="pinCh">'+esc(L.pinChange)+'</button><button class="btn small" id="pinRm">'+esc(L.pinDel)+'</button>':'<button class="btn small" id="pinAddB">'+esc(L.pinAdd)+'</button>')+'</div></div><div id="pinBox" hidden></div></details>';
 h+=secOpen('guide',L.guide)+'<p class="hint" style="margin-top:0">'+esc(d.guide.n>0?L.guideCount.replace('{0}',d.guide.n):d.guide.st)+'</p>'+
  '<label for="gUrl">'+esc(L.guideUrlL)+'</label><input id="gUrl" type="url" placeholder="https://…/xmltv.php?username=…&amp;password=…" value="'+esc(d.guide.u)+'">'+
  '<p class="hint">'+esc(L.guideUrlH)+'</p><div class="actions"><button class="btn primary small" id="gSave">'+esc(L.saveLoad)+'</button><button class="btn small" id="gReload">'+esc(L.reloadG)+'</button></div></details>';
 h+=keysCard(adm.keys)+profCard(adm.profs)+storeCard()+diagCard()+traktCard(adm.trakt)+updCard(adm.ver)+resetCard();
 E('setBody').innerHTML=h;setPin=d.adult;
 if(openSec.store)loadStore();if(openSec.diag)loadDiag();
}).catch(fail)}
// ---------- Management cards (B-039): the TV's buttons that are not plain settings
var adm={},profPin='';
function keysCard(k){var rows=[['tmdb',L.kTmdb,L.phTmdb],['omdb',L.kOmdb,L.phOmdb],['os',L.kSubs,L.phOs],['sd','',L.phSd]];
 return secOpen('keys',L.apiKeys)+'<p class="hint" style="margin-top:0">'+esc(L.keysLead)+'</p>'+rows.map(function(r){
  return (r[1]?'<label>'+esc(r[1])+'</label>':'<div style="height:8px"></div>')+'<div style="display:flex;gap:8px;align-items:center"><input type="password" data-key="'+r[0]+'" placeholder="'+esc(r[2])+'" autocomplete="off" spellcheck="false" style="flex:1">'+
   '<span class="pill'+(k[r[0]]?' ok':'')+'" data-kpill="'+r[0]+'">'+esc(k[r[0]]?L.saved:L.notSet)+'</span></div><div class="hint" data-kst="'+r[0]+'" style="margin-top:4px"></div>'}).join('')+
  '<p class="hint">'+esc(L.keysRestart)+'</p><div class="actions"><button class="btn primary small" id="kSave">'+esc(L.keySave)+'</button><button class="btn small" id="kDel">'+esc(L.keyDel)+'</button></div></details>'}
function keyPills(k){document.querySelectorAll('[data-kpill]').forEach(function(p){var on=!!k[p.getAttribute('data-kpill')];p.className='pill'+(on?' ok':'');p.textContent=on?L.saved:L.notSet})}
function profCard(p){var h=secOpen('profs',L.profiles);
 if(p.lock)h+='<p class="hint" style="margin-top:0">'+esc(L.profLocked)+'</p><input type="password" id="profPin" inputmode="numeric" maxlength="4" style="width:140px;margin-bottom:8px" value="'+esc(profPin)+'">';
 h+=p.l.map(function(x){var act=x.id===p.a;return '<div class="setting" data-pid="'+x.id+'" data-pin="'+(x.pin?1:0)+'"><div><b class="pname">'+esc(x.n)+'</b>'+(act?'<p>'+esc(L.activeP)+'</p>':'')+'</div><div class="lrow" style="flex-wrap:wrap;justify-content:flex-end">'+
  (x.pin?'<span class="pill">PIN</span>':'')+(act?'':'<button class="lnk blue" data-pa="go">'+esc(L.switchP)+'</button>')+'<button class="lnk" data-pa="ren">'+esc(L.rename)+'</button>'+
  '<button class="lnk" data-pa="pin">'+esc(x.pin?L.pinChange:L.pinAdd)+'</button>'+(act||x.id===0?'':'<button class="lnk" data-pa="del">'+esc(L.del)+'</button>')+'</div></div><div data-pinfor="'+x.id+'" hidden></div>'}).join('');
 if(p.l.length<p.max)h+='<div class="actions"><button class="btn small" id="profAdd">'+esc(L.profAdd)+'</button></div>';
 return h+'</details>'}
function storeCard(){return secOpen('store',L.memory)+'<div id="stBody"><p class="hint">'+esc(L.please)+'</p></div>'+
 '<div class="actions"><button class="btn small" data-clr="search">'+esc(L.clrSearch)+'</button><button class="btn small" data-clr="hist">'+esc(L.clrHist)+'</button><button class="btn small" data-clr="resume">'+esc(L.clrResume)+'</button></div>'+
 '<p class="hint">'+esc(L.keepLists)+'</p><div class="actions"><a class="btn ghost small" href="/add" style="text-decoration:none">'+esc(L.backupLink)+'</a></div></details>'}
function loadStore(){if(!E('stBody'))return;api('store',{li:LI}).then(function(r){var b=E('stBody');if(!b)return;
 b.innerHTML=r.a.map(function(a){return '<div class="setting"><div><b>'+esc(a.n)+' · '+esc(a.s)+'</b><p>'+esc(a.d)+'</p></div><button class="btn small" data-clr="'+a.k+'">'+esc(L.clear)+'</button></div>'}).join('')+'<p class="hint">'+esc(r.t)+'</p>'}).catch(fail)}
function diagCard(){return secOpen('diag',L.diag)+'<textarea id="dgText" readonly rows="14" style="width:100%;background:var(--field);border:1px solid var(--line);border-radius:10px;padding:10px;color:var(--fg);font:12px/1.4 ui-monospace,Consolas,monospace"></textarea>'+
 '<div class="actions"><button class="btn small" id="dgCopy">'+esc(L.copyRep)+'</button><button class="btn small" id="dgReload">'+esc(L.reloadPl)+'</button></div></details>'}
function loadDiag(){var t=E('dgText');if(!t)return;t.value=L.please;api('diag').then(function(r){var x=E('dgText');if(x)x.value=r.t}).catch(fail)}
function traktCard(tk){return secOpen('trakt',L.trakt)+'<div class="setting"><div><b>'+esc(tk.c?L.traktOn:L.traktNo)+'</b>'+(tk.st?'<p>'+esc(tk.st)+'</p>':'')+'</div></div><div class="actions">'+
 (tk.c?'<button class="btn small" id="tkSync"'+(tk.run?' disabled':'')+'>'+esc(tk.run?L.please:L.traktSync)+'</button><button class="btn small" id="tkOff">'+esc(L.traktOff)+'</button>'
  :'<a class="btn small" href="/add" style="text-decoration:none">'+esc(L.traktConnect)+'</a>')+
 '<a class="btn ghost small" href="/add" style="text-decoration:none">'+esc(L.more)+'</a></div></details>'}
function updCard(v){return secOpen('upd',L.appUpd)+'<p class="hint" style="margin-top:0">'+esc(v)+'</p><div class="actions"><button class="btn small" id="upCheck">'+esc(L.updCheck)+'</button></div><p class="hint" id="upSt"></p></details>'}
function resetCard(){return secOpen('reset',L.resetAll)+'<p class="hint" style="margin-top:0">'+esc(L.resetHint)+'</p><div class="actions"><button class="btn small" id="rsAll" style="color:var(--danger)">'+esc(L.resetBtn)+'</button></div></details>'}
// PIN form: current PIN (when one exists) and/or the new PIN twice; send(old,new) does the request
function pinForm(box,needOld,withNew,send){box.hidden=false;
 box.innerHTML='<div class="editor" style="padding-left:0">'+(needOld?'<label>'+esc(L.pinOld)+'</label><input type="password" inputmode="numeric" maxlength="4" class="pOld" style="width:140px">':'')+
  (withNew?'<label>'+esc(L.pinNew)+'</label><input type="password" inputmode="numeric" maxlength="4" class="pNew" style="width:140px"><label>'+esc(L.pinRep)+'</label><input type="password" inputmode="numeric" maxlength="4" class="pRep" style="width:140px">':'')+
  '<div class="actions"><button class="btn primary small" data-pf="ok">OK</button><button class="btn ghost small" data-pf="no">'+esc(L.cancel)+'</button></div></div>';
 var f=box.querySelector('input');if(f)f.focus();
 box.onclick=function(e){var a=e.target.getAttribute('data-pf');if(!a)return;if(a==='no'){box.hidden=true;box.innerHTML='';return}
  var o=box.querySelector('.pOld'),n=box.querySelector('.pNew'),r=box.querySelector('.pRep');
  if(withNew){if(n.value.length!==4||/[^0-9]/.test(n.value)){toast(L.pinFour,true);return}if(n.value!==r.value){toast(L.pinMismatch,true);return}}
  send(o?o.value:'',n?n.value:'')}}
function pinRes(r){if(r.ok){toast(L.saved);loadSets();return}toast(r.r==='locked'?L.locked:r.r==='invalid'?L.pinFour:L.pinBad,true)}
function pp(){var i=E('profPin');if(i)profPin=i.value;return profPin}
function profRes(r){if(r.ok){toast(L.saved);loadSets();return}toast(r.r==='locked'?L.locked:r.r?L.pinBad:L.err,true)}
E('setBody').addEventListener('click',function(e){var b=e.target,id=b.id;
 if(id==='pinAddB')pinForm(E('pinBox'),false,true,function(o,n){api('pinset',{old:'','new':n},true).then(pinRes).catch(fail)});
 else if(id==='pinCh')pinForm(E('pinBox'),true,true,function(o,n){api('pinset',{old:o,'new':n},true).then(pinRes).catch(fail)});
 else if(id==='pinRm')pinForm(E('pinBox'),true,false,function(o){api('pinclr',{old:o},true).then(pinRes).catch(fail)});
 else if(id==='kSave'){var o={li:LI};document.querySelectorAll('[data-key]').forEach(function(x){o[x.getAttribute('data-key')]=x.value});b.disabled=true;b.textContent=L.please;
  api('keysset',o,true).then(function(r){keyPills(r.keys);document.querySelectorAll('[data-key]').forEach(function(x){x.value=''});
   for(var k in r.st){var s=document.querySelector('[data-kst="'+k+'"]');if(s){s.textContent=r.st[k].t;s.style.color=r.st[k].ok?'var(--accent)':'var(--danger)'}}toast(L.saved)}).catch(fail)
   .then(function(){b.disabled=false;b.textContent=L.keySave})}
 else if(id==='kDel'){if(confirm(L.keysDelQ))api('keysdel',{},true).then(function(r){keyPills(r.keys);document.querySelectorAll('[data-kst]').forEach(function(s){s.textContent=''});toast(L.saved)}).catch(fail)}
 else if(b.getAttribute('data-clr')){if(confirm(L.delQ))api('storeclr',{k:b.getAttribute('data-clr')},true).then(function(){toast(L.saved);loadStore()}).catch(fail)}
 else if(id==='dgCopy'){var t=E('dgText');t.focus();t.select();try{document.execCommand('copy')}catch(x){}try{if(navigator.clipboard&&window.isSecureContext)navigator.clipboard.writeText(t.value)}catch(x){}toast(L.copied)}
 else if(id==='dgReload')api('reload').then(function(r){toast(r.busy?L.stBusyTry:r.ok?L.loading:L.err,!r.ok)}).catch(fail);
 else if(id==='tkSync'){b.disabled=true;api('traktsync').then(function(){toast(L.please);setTimeout(loadSets,4000)}).catch(fail)}
 else if(id==='tkOff'){if(confirm(L.traktOffQ))api('traktoff').then(function(){toast(L.saved);setTimeout(loadSets,800)}).catch(fail)}
 else if(id==='upCheck'){b.disabled=true;E('upSt').textContent=L.please;api('updcheck',{li:LI}).then(function(r){E('upSt').textContent=r.st+(r['new']?' · '+L.updNew:'')}).catch(fail).then(function(){b.disabled=false})}
 else if(id==='rsAll'){if(confirm(L.resetQ1)&&confirm(L.resetQ2))api('resetall',{sure:'RESET'},true).then(function(){toast(L.resetDone);loadSets()}).catch(fail)}
 else if(id==='profAdd')api('profadd',{pin:pp()},true).then(profRes).catch(fail);
 else if(b.getAttribute('data-pa')){var row=b.closest('[data-pid]'),pid=row.getAttribute('data-pid'),a=b.getAttribute('data-pa');
  if(a==='go'){if(confirm(L.profGoQ))api('profgo',{id:pid,pin:pp()},true).then(function(r){if(r.ok)toast(L.restarting);else profRes(r)}).catch(fail)}
  else if(a==='ren'){var n=prompt(L.newName,row.querySelector('.pname').textContent);if(n&&n.trim())api('profren',{id:pid,n:n.trim(),pin:pp()},true).then(profRes).catch(fail)}
  else if(a==='del'){if(confirm(L.profDelQ))api('profdel',{id:pid,pin:pp()},true).then(profRes).catch(fail)}
  else if(a==='pin')pinForm(E('setBody').querySelector('[data-pinfor="'+pid+'"]'),row.getAttribute('data-pin')==='1',true,function(o,n){api('pinset',{id:pid,old:o,'new':n,pin:pp()},true).then(pinRes).catch(fail)})}});
var setPin={};
function setValue(id,v){api('setv',{id:id,v:v}).then(function(){toast(L.saved);loadSets()}).catch(fail)}
E('setBody').addEventListener('change',function(e){var s=e.target;
 if(s.getAttribute('data-set'))setValue(s.getAttribute('data-set'),s.value);
 if(s.id==='appLang')api('setlang',{c:s.value}).then(function(){toast(L.saved)}).catch(fail)});
E('setBody').addEventListener('toggle',function(e){var t=e.target;if(!t.getAttribute||!t.getAttribute('data-sec'))return;var k=t.getAttribute('data-sec'),was=openSec[k];openSec[k]=t.open;
 // B-039: storage sizes and the report load when their card opens (the sizes can take a moment)
 if(t.open&&!was){if(k==='store')loadStore();if(k==='diag')loadDiag()}},true);
E('setBody').addEventListener('click',function(e){var b=e.target;
 var lr=b.closest?b.closest('[data-lk]'):null;
 if(lr&&b.getAttribute('data-mv')){api('ordermove',{k:lr.getAttribute('data-lk'),id:lr.getAttribute('data-lid'),d:b.getAttribute('data-mv')}).then(function(){toast(L.moved);loadSets()}).catch(fail);return}
 if(lr&&b.getAttribute('data-ls')){api('ordershow',{k:lr.getAttribute('data-lk'),id:lr.getAttribute('data-lid'),v:b.getAttribute('aria-checked')==='true'?0:1}).then(function(){toast(L.saved);loadSets()}).catch(fail);return}
 if(b.classList.contains('switch')&&b.getAttribute('data-set')){setValue(b.getAttribute('data-set'),b.getAttribute('aria-checked')==='true'?0:1);return}
 if(b.id==='adultSw'){var on=b.getAttribute('aria-checked')!=='true';
  if(!on&&setPin.pin){E('pinRow').hidden=false;E('pinIn').focus();return}
  api('adultset',{v:on?1:0}).then(function(){toast(L.saved);loadSets()}).catch(fail);return}
 if(b.id==='pinGo')api('adultset',{v:0,pin:E('pinIn').value}).then(function(r){if(r.ok===false){toast(L.pinBad,true);E('pinIn').value='';return}toast(L.saved);loadSets()}).catch(fail);
 if(b.id==='gSave'){var u=E('gUrl').value.trim();api('setguide',{u:u},true).then(function(r){if(!r.ok){toast(L.badUrl,true);return}toast(L.saved);setTimeout(loadSets,1500)}).catch(fail)}
 if(b.id==='gReload')api('setguide',{u:E('gUrl').value.trim()},true).then(function(r){if(!r.ok){toast(L.badUrl,true);return}toast(L.saved);setTimeout(loadSets,1500)}).catch(fail)});
// ---------- Portal setting
function drawPortal(r){E('always').setAttribute('aria-checked',r.always?'true':'false');E('fixedRow').hidden=!r.always;E('fixedCode').textContent=r.code||''}
function loadPortal(){api('portal').then(drawPortal).catch(fail)}
E('always').onclick=function(){var on=this.getAttribute('aria-checked')!=='true';api('portalset',{v:on?1:0}).then(function(r){if(r.always&&r.code)saveCode(r.code);drawPortal(r);toast(L.saved)}).catch(fail)};
// Start: with a code try it, otherwise ask for it
if(code)tryCode(code);else gate('');
"""
}
