# Behaviour register

This file lists user-visible behaviours that must not disappear when code changes. It is the record the maintainer asked for after a
Left-key regression (25 Nov 2026): a change to one screen silently broke a behaviour that had worked before.

## Rules

1. **Every new feature or changed behaviour gets an entry** here, in the same change. Entry = expected behaviour, the code marker that
   must stay in the code, and the manual test steps for the device.
2. **Every change to code that has an entry is checked against it.** Run `.claude/scripts/behaviour-check.sh` (read only). It fails when a
   marker is no longer in its file. Then go through the test steps of the touched entries before the change is reported as done.
3. **Removing a behaviour** needs the maintainer's approval (CLAUDE.md section 6). Remove its entry in the same change, and say so in the CHANGELOG.
4. The markers are a tripwire, not a proof. They show that the code is still there; only the device test shows that it works.
   Mark entries that have no device test yet as **not device tested**.

## Entries

Format used by `behaviour-check.sh`: one line `- Marker: \`text\` in \`path\`` per marker. The path is relative to the repository root.

### B-001 Movies and Series, list view: Left from the grid returns to the same category

- Expected: in a category (e.g. "Romance") press Down into the titles grid, then Left in the first column. Focus goes back to the
  category "Romance", not to a neighbour such as "Mystery". Fixed in 25 Nov 2026 with an explicit handler (the spatial focus
  search picked the row at the same height).
- Marker: `fun backToCategory()` in `app/src/main/java/com/ipvio/stream/CategoriesScreen.kt`
- Marker: `ev.key == Key.DirectionLeft && i % cols == 0` in `app/src/main/java/com/ipvio/stream/CategoriesScreen.kt`
- Test steps: Movies > Categories (list view). Move to "Romance", Down into the grid, Left. Expect "Romance". Repeat with Series and with a category that is not first.
- Status: fixed 25 Nov 2026, not device tested.

### B-002 Movies and Series: the selected category is remembered by name

- Expected: leaving a list and coming back restores the category that was selected, also after the list was rebuilt (#65).
- Marker: `CatMemory.selName` in `app/src/main/java/com/ipvio/stream/CategoriesScreen.kt`
- Test steps: select a category other than the first, open a title, go back. The same category is selected and the focus is in it.

### B-003 Live TV: Left from the grid returns to the same category

- Expected: same as B-001 for Live TV. Works since 1.4.x; checked on 25 Nov 2026.
- Expected (wrap, 25 Nov 2026): Up on the first category ("Playlist" or "Home") goes to the last category; Down on the last goes to the first. Same as the channel list and TV guide.
- Marker: `backToCategory()` in `app/src/main/java/com/ipvio/stream/LiveTab.kt`
- Marker: `GuideWrapLogic.wrapTarget(catFocusIdx, names.size` in `app/src/main/java/com/ipvio/stream/LiveTab.kt`
- Marker: `onFocus = { catFocusIdx = i }, onRight` in `app/src/main/java/com/ipvio/stream/LiveTab.kt`
- Test steps: Live TV, category "Sport", Down, Left. Expect "Sport". Wrap: on the first category press Up, expect the last one; on the last press Down, expect the first. Not device tested.

### B-004 Search: picking a recent search keeps the focus in the search screen

- Expected: pick a recent search chip; focus stays on the search screen, not in the sidebar (#101).
- Marker: `Same as #101 above` in `app/src/main/java/com/ipvio/stream/SearchScreen.kt`
- Test steps: Search, empty field, pick a chip. Focus stays in the search screen.

### B-005 Search: "Show all hits" is reachable on an empty category

- Expected: on a category with no hits, Down from the category tiles goes to "Show all hits"; OK shows all hits.
- Marker: `noHitsBtn` in `app/src/main/java/com/ipvio/stream/SearchScreen.kt`
- Test steps: Search "xyzabc"-type word with hits only in another category; select the empty category; Down; OK.

### B-006 Home: "Top rated" shows each TMDB title once

- Expected: the same film from several provider entries appears once, with its best-rated copy (T-073).
- Marker: `TopRatedLogic.distinctByKey` in `app/src/main/java/com/ipvio/stream/HomeScreen.kt`
- Test steps: Home, "Top rated" row: no title twice (e.g. The Godfather).

### B-007 Lists: the focused row stays in the middle of the screen

- Expected: moving Up/Down keeps the focused row centred until the list ends (T-074).
- Marker: `FocusCenterLogic.scrollDistance` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Test steps: any long vertical list; move Down and Up; no row jumps or is cut off.

### B-008 Home and Billboard: the kicker above the title shows only the picture quality

- Expected: FHD, 2K or SD above the title, no "Movie"/"Series" word (25 Nov 2026).
- Marker: `qualityOf(c)?.let { Kicker(it.uppercase()) }` in `app/src/main/java/com/ipvio/stream/HomeScreen.kt`
- Marker: `qualityOf(c)?.let { Kicker(it.uppercase()) }` in `app/src/main/java/com/ipvio/stream/Billboard.kt`
- Test steps: Home hero and Billboard with a title of known quality.

### B-009 Trakt: automatic sync interval setting

- Expected: "Automatically sync" in the Trakt panel with six choices; default every 6 hours; "Only manually" never syncs at app start (T-075).
- Marker: `TraktSyncLogic.autoDue(System.currentTimeMillis(), lastSyncMs(app), autoInterval(app))` in `app/src/main/java/com/ipvio/stream/TraktSync.kt`
- Marker: `TraktSync.setAutoInterval(ctx, ms)` in `app/src/main/java/com/ipvio/stream/ListImportUi.kt`
- Test steps: T-075 in `docs/tasks/T-073-T-074-user-issues-batch.md`.

### B-012 Movies and Category grids: the same film is shown once (T-076)

- Expected: the same film from several provider entries (e.g. "Der Pate" and "The Godfather", both TMDB 238) appears once in a
  category grid and in "Top rated". The provider's TMDB id is used when it is sent; the metadata cache is the fallback.
  Titles without any id stay as they are. Series are not covered yet (see T-076).
- Marker: `TopRatedLogic.collapse(l, { it.tmdb }` in `app/src/main/java/com/ipvio/stream/CategoriesScreen.kt`
- Marker: `TopRatedLogic.keyOf(t.first.tmdb` in `app/src/main/java/com/ipvio/stream/HomeScreen.kt`
- Marker: `(f["tmdb"] ?: f["tmdb_id"])` in `app/src/main/java/com/ipvio/stream/XtreamLogic.kt`
- Marker: `const val VERSION = 7` in `app/src/main/java/com/ipvio/stream/PlaylistCacheIO.kt`
- Test steps: reload the Xtream playlist once (the cache is rewritten in version 7). A category with a film in German and English
  shows it once. Old caches (version 6) still load; the titles are then shown as before until the playlist is reloaded.
- Status: JVM tests of the logic pass (T-076). Not device tested.

### B-013 Search: Up from the number row goes to the recent searches; no kind word on result covers (T-077)

- Expected: pressing Up on the on-screen number row (the keyboard's top row) focuses the first recent search, not the category tiles.
  Result covers under a category heading show no "Movie"/"Series" word (the heading already says it).
- Marker: `onUp: () -> Boolean = { false }` in `app/src/main/java/com/ipvio/stream/SearchScreen.kt`
- Marker: `PosterCard(x, { onOpen(x) }, Modifier.width(sk(168)).restoreFocus(x.id).then(fr), kindBadge = false)` in `app/src/main/java/com/ipvio/stream/SearchScreen.kt`
- Marker: `else if (kindBadge) Badge(kindLabel(item.kind), DS.Scrim)` in `app/src/main/java/com/ipvio/stream/Components.kt`
- Test steps: Search with recent searches; on "1" press Up: the first recent search is focused. Open a category (e.g. Movies) with hits: the covers show no kind word.
- Status: not device tested.

### B-014 Settings: the page moves only when a control is cut off; Down at the last control goes to the Back arrow (T-077)

- Expected: on a settings page the page does not move while the focused control is visible; Down at the last control moves
  the focus to the Back arrow next to the page title (no wrap, no jump of the page, cursor stays visible).
- Marker: `if (FocusScrollMode.edgeOnly) FocusCenterLogic.edgeDistance(offset, size, containerSize)` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Marker: `if (!fm.moveFocus(FocusDirection.Down)) runCatching { backFocus.requestFocus() }` in `app/src/main/java/com/ipvio/stream/SettingsHub.kt`
- Test steps: Settings > General: press Down to the last control: the page stops moving before it, the Back arrow gets the focus on the next Down. Same on Design > Colors and Sports Hub.
- Status: not device tested. Known limit: the hints under the last control are no longer scrolled into view by Down.

### B-015 Live TV: genre rows (Sport, Movies, Documentaries, Kids, News, Music) can be moved (T-077)

- Expected: a genre row can be moved with Up/Down (floating) or with the menu ("Move up", "Move down", "To the top", "To the bottom").
  The default order is unchanged: genres, favourites, provider categories.
- Marker: `val liveMoveKeys = (liveOrderKeys + groupsAll.keys.toList()).distinct()` in `app/src/main/java/com/ipvio/stream/LiveTab.kt`
- Marker: `val moveCat = plainCat || LiveGenre.isGenreKey(n)` in `app/src/main/java/com/ipvio/stream/LiveTab.kt`
- Test steps: Live TV, on "Sport" press OK and hold or the menu key; move it down two places; restart the app: it keeps the place. The default order is as before.
- Status: not device tested. The switch "Genre categories in Live TV" still turns all of them off.

### B-016 Playlist lists: Left or Right closes them, like Back (T-077)

- Expected: the playlist list opened from the top bar ("Playlist" button on Home, Movies and Series) closes with Left or Right, as well as with Back.
- Marker: `closeOnSide = true` in `app/src/main/java/com/ipvio/stream/Header.kt`
- Marker: `if (e.type == KeyEventType.KeyDown && (e.key == Key.DirectionLeft || e.key == Key.DirectionRight)) { onDismiss(); true } else false` in `app/src/main/java/com/ipvio/stream/SectionPlaylistUi.kt`
- Test steps: open the "Playlist" list on Home, press Left: it closes. Same on Movies and Series (the area playlist pill).
- Status: not device tested.

### B-017 Sports Hub: the games of each league appear as soon as the league answers (T-077)

- Expected: the day view shows the games of the leagues that have already answered, instead of waiting for all leagues.
- Marker: `got[l.path] = part` in `app/src/main/java/com/ipvio/stream/SportHub.kt`
- Test steps: open Sports Hub with several leagues on; the first games appear before the slowest league has answered.
- Status: not device tested. Known: the first open after an app start still waits for the first answer (no start-up prefetch yet).

### B-018 Profiles: a new profile can get a PIN at once (T-078)

- Expected: "Add profile" asks for an optional 4-digit PIN, entered twice. With a PIN the new profile is locked: it asks for the PIN
  when it is opened from the picker, and adult content is hidden there. Back leaves it without a PIN.
- Marker: `Parental.setPinFor(ctx, pinFor, p)` in `app/src/main/java/com/ipvio/stream/SettingsAccountPages.kt`
- Marker: `fun confirmed(first: String, second: String): Boolean` in `app/src/main/java/com/ipvio/stream/ParentalLogic.kt`
- Test steps: Settings > Profiles > Add profile: enter 1234, then 1235: "PINs do not match". Enter 1234 twice. Back to the picker, open the new profile: the PIN is asked. Wrong PIN refused. Add another profile and press Back at the PIN step: it opens without asking.
- Status: JVM tests of the check pass (`ParentalLogicTest`, `DictT078Test`). Not device tested.

### B-019 Profiles: PIN per profile, lock icon, change PIN (T-079)

- Expected: "Add profile" does not ask for a PIN any more. Each profile row has "Add PIN" (or "Change PIN" when it has one). A profile
  with a PIN shows a lock icon. The PIN prompt names the profile, e.g. "New PIN for „Profile 4“". Change PIN asks the current PIN first.
- Marker: `SmallPill(if (Parental.hasPinFor(ctx, p.id)) "PIN ändern" else "PIN hinzufügen")` in `app/src/main/java/com/ipvio/stream/SettingsAccountPages.kt`
- Marker: `if (Parental.hasPinFor(ctx, p.id)) AppIcon(AIcon.Lock, Accent2, size = 22.dp)` in `app/src/main/java/com/ipvio/stream/SettingsAccountPages.kt`
- Test steps: Settings > Profiles > Add profile: no PIN prompt. Profile row: "Add PIN", enter a PIN twice; the lock icon appears. "Change PIN": the old PIN first, then the new one twice. A wrong old PIN is refused.
- Status: texts tested (`DictT079Test`). Not device tested.

### B-020 Diagnostics: report to the phone; the log is one scroll area (T-079)

- Expected: "Am Handy öffnen" starts the transfer page (address, QR code and code), where "Letzten Absturzbericht anzeigen" shows the whole report as text to copy.
  The log is one focus stop: Down and Up scroll it, and at the end or the top the focus leaves the box.
  The report is in the UI language on the TV page, in "Copy report" and on the phone page (labels and values, e.g.
  "Load status: ready", "960 × 540 dp · density 2.00"); "Screen kept on" lists "on (reason)" and "off" once each.
- Marker: `PhoneImport { }.apply { crash = { phoneDiagReport(ctx) } }` in `app/src/main/java/com/ipvio/stream/SettingsPlayerPages.kt`
- Marker: `if (down && scroll.value >= scroll.maxValue) false` in `app/src/main/java/com/ipvio/stream/SettingsPlayerPages.kt`
- Marker: `val text = DiagLogic.reportText(shown) { Lang.tr(it) }` in `app/src/main/java/com/ipvio/stream/SettingsPlayerPages.kt`
- Marker: `DiagLogic.awakeEntry(it.second, Lang.tr("an"), Lang.tr("aus"))` in `app/src/main/java/com/ipvio/stream/SettingsPlayerPages.kt`
- Test steps: Settings > Diagnostics: "Am Handy öffnen", scan the QR code on the phone, open "Letzten Absturzbericht anzeigen": the whole report is there. On the TV, Down reaches the log box in a few presses and scrolls to the end.
  With the language English: every label and value is English (also after "Copy report", pasted elsewhere); "Screen kept on" shows "off" and "on (playlist)", not "onoff"/"onon".
- Status: not device tested. Report language and "Screen kept on" (30 Nov 2026): logic tested (`DiagReportTest`); the TV page checked in the Google TV emulator with remote keys; "Copy report" and the phone page not seen (same function as the test).

### B-010 Trakt sign-in on the phone: the login link opens in its own tab

- Expected: the code page stays open; the paste works after the login (not "The sign-in was not accepted").
- Marker: `target="_blank" rel="noopener"` in `app/src/main/java/com/ipvio/stream/PhoneImport.kt`
- Test steps: scan the Trakt QR code on the phone, sign in, paste the code.

### B-011 Sports Hub settings: one "Live results" switch

- Expected: one switch "Live results" on the Sports Hub settings page (25 Nov 2026).
- Marker: `ToggleRow("Live-Ergebnisse"` in `app/src/main/java/com/ipvio/stream/SportSettings.kt`
- Test steps: Settings > Sports Hub: the switch appears once.

### B-021 Multi view: an empty tile can be filled

- Expected: with fewer live channels than tiles (for example two channels and the four-tile grid), long OK on an empty tile opens the channel picker and the picked channel plays on exactly that tile. The other tiles keep playing.
- Marker: `if (MultiViewLogic.canAssign(slots.size, picking)) slots[picking] = ch` in `app/src/main/java/com/ipvio/stream/MultiView.kt`
- Marker: `fun startSlots(live: List<Item>, favs: List<String>, hist: List<String>): List<Item?>` in `app/src/main/java/com/ipvio/stream/MultiView.kt`
- Test steps: Live TV > Multi view, switch to "Four in a grid". Long OK on an empty tile (or on tile 4 after a playlist with few channels), pick a channel: it plays on that tile. Long OK on a filled tile still replaces only that tile.
- Status: logic tested (`MultiViewLogicTest`). Not device tested.

### B-022 Text fields: a tap or click on the text starts editing; only the active field is highlighted

- Expected: a tap (touch screen) or mouse click anywhere on a text field starts editing, like OK on the remote. A field that was left has no highlight any more; only the focused or edited field has the green border. Remote control is unchanged: focus highlights the field, OK starts editing, Up/Down leave it.
- Marker: `if (!editing) Box(Modifier.matchParentSize().pointerInput(Unit) { detectTapGestures { editing = true } })` in `app/src/main/java/com/ipvio/stream/Ui.kt`
- Marker: `else if (hadFocus) { hadFocus = false; f = false; if (editing) editing = false }` in `app/src/main/java/com/ipvio/stream/Ui.kt`
- Test steps: Add playlist > Xtream login. Click into Server, Username and Password one after another and type: each field takes the text and only the current field is green. With the remote: Down to a field, OK, type, Done: the text stays and the field is highlighted.
- Status: tested in the Google TV emulator (API 34) with mouse clicks and D-pad. Not tested on a real device.

### B-023 Live TV: hide and rename single channels (TV and phone page)

- Expected: long OK on a live channel offers "Rename channel …", "Hide channel" and, for a renamed channel, "Restore original name". A hidden channel disappears everywhere (Live TV, guide, search, multi view, home) without reloading. Settings > Genres & categories > "Hidden channels" lists hidden channels ("Show", "Show all", saved with "Apply") and renamed channels ("Original name"). The phone page has "Hide and rename channels" (search, hidden and renamed list) and a "Channels" button per Live TV category, with the same actions. A renamed channel keeps its TV guide (matched by the provider's name).
- Marker: `fun hideKey(id: String) = "c:" + Kind.LIVE.name + "|" + id` in `app/src/main/java/com/ipvio/stream/ChannelEdits.kt`
- Marker: `if (x.ids[i.kind]?.contains(i.id) == true) return@filter false` in `app/src/main/java/com/ipvio/stream/IgnoredGroups.kt`
- Marker: `if (!ChannelNames.isEmpty) r = ChannelNames.apply(r)` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Marker: `EpgMatchLogic.Channel(it.id, ChannelNames.originalTitle(it), it.tvgId, it.lang)` in `app/src/main/java/com/ipvio/stream/Epg.kt`
- Marker: `"vchans" -> {` in `app/src/main/java/com/ipvio/stream/RemoteMore.kt`
- Test steps: Live TV > a category > long OK on a channel > "Rename channel …", save a new name: the row and the info panel show it. Long OK > "Hide channel": the channel and the category count drop by one. Settings > Genres & categories > Hidden channels: "Show" + "Apply" brings it back, "Original name" restores the name. Phone page > Settings > "Hide and rename channels": search a channel, hide and rename it; the TV follows at once.
- Status: logic tested (`ChannelEditLogicTest`, `DictTvmsTest`); tested in the Google TV emulator (API 34) with remote keys, the settings tab and the phone page API. Not tested on a real device.

### B-024 Management portal in the browser (laptop or phone)

- Expected: the phone card on the TV ("Manage with your phone or laptop") shows `http://<ip>:<port>/` and a QR code with the code. That address opens the portal (code screen when the code is missing or wrong). Playlists: add (Xtream or M3U), "Test first", "Check account", use, rename, remove, "More options" (`/add`). Categories (Live TV, Movies, Series): tick and hide/show many at once, "Only show these countries" + "Hide the rest", drag to reorder; a hidden Live TV category also leaves All channels, genres and search. Channels: hidden and renamed list, category or search, hide/show (bulk), rename, original name, favourite star. Favourites: drag to reorder, remove. Portal: "Reachable while the app is open" (default off) starts the portal with the app and keeps a 6-digit code. "Remote" opens the old phone page `/r`, which keeps working.
- Marker: `"GET /" -> portal?.let { html(200, it(li)) } ?: html(200, PhoneImportLogic.page(li, feats))` in `app/src/main/java/com/ipvio/stream/PhoneImport.kt`
- Marker: `val query = if (h.method == "POST") h.query + PhoneImportLogic.parseForm(readSmall(ins, h.len) ?: "") else h.query` in `app/src/main/java/com/ipvio/stream/PhoneImport.kt`
- Marker: `s.portal = { li -> PortalPage.page(li) }` in `app/src/main/java/com/ipvio/stream/RemoteHub.kt`
- Marker: `val ACTIONS = setOf("vhidem", "vchhidem", "favmove", "pltest", "plinfo", "portal", "portalset"` in `app/src/main/java/com/ipvio/stream/RemotePortal.kt`
- Marker: `CatOrder.LIVE -> post { liveCatHidden(c, listOf(g), h) }` in `app/src/main/java/com/ipvio/stream/RemoteMore.kt`
- Marker: `if (PortalPrefs.always && !pick) RemoteHub.start(this)` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Test steps: TV: phone icon at the bottom of the side bar; open the shown address on a laptop and enter the code. Categories: pick "NL", "Hide the rest": Live TV > All channels shows only the remaining categories' channels. Tick two categories > "Show". Drag a category; the TV list follows. Channels: search, rename, star, hide. Favourites: drag. Playlists: "Check account" shows status and end date. Portal: switch on, restart the app without opening the card: the portal answers with the shown 6-digit code; switch off again.
- Status: logic and server tested (`PortalLogicTest`, `DictPortalTest`); tested in the Google TV emulator (API 34) with a real playlist (54,775 channels, 837 categories) through Chrome. Not tested on a real device.

### B-025 Default languages: English and Dutch

- Expected: once per profile, while no language is hidden, the playlist is filtered to English, Dutch, untagged titles and the adult bucket (all other language tags hidden in the language filter). A stored list gets it at the next start (the list is read again). The choice is then kept; "Content languages" in Settings changes it, and choosing all languages there is not undone. A list without English or Dutch titles is not filtered. The language question of very large lists preselects English and Dutch.
- Marker: `val DEFAULT_SHOWN = setOf("en", "nl")` in `app/src/main/java/com/ipvio/stream/LoadLogic.kt`
- Marker: `val applyDefault = !wantAsk && LangFilter.hidden.isEmpty() && !LangFilter.defaultApplied` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Marker: `if (LangFilter.hidden.isEmpty() && !LangFilter.defaultApplied) {` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Test steps: update over a version with all languages loaded: after the start Live TV > All channels drops to the English, Dutch and untagged channels. Settings > Genres & categories > Content languages shows only English and Dutch (and "no tag") switched on. Switch on another language: it stays on after a restart.
- Status: logic tested (`DefaultLanguagesTest`); tested in the Google TV emulator (API 34) with a real playlist. Not tested on a real device.

### B-026 Subscription end warning, connection limit, update address fallback

- Expected: for an Xtream playlist the app reads end date and allowed connections (player_api.php) at start, at most every 12 hours. Within 7 days of the end, or after it, a dialog "Subscription ends soon" / "Subscription has ended" appears once a day (OK or Back: not again that day). With one allowed connection, "Multi view" (Live TV) and "Extra picture" (player) show "Your subscription allows 1 connection" with "Cancel" (focused) and "Open anyway"; a failed extra picture tile names the limit. The portal lists the end per playlist. A custom update address that fails falls back to the built-in source with a hint; an APK link is cleared.
- Marker: `fun shouldWarn(exp: Long, nowSec: Long, lastWarnDay: Long): Boolean {` in `app/src/main/java/com/ipvio/stream/AccountLogic.kt`
- Marker: `runCatching { AccountWatch.refresh(ctx) }` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Marker: `if (AccountWatch.allows(2)) showMulti = true else askMulti = true` in `app/src/main/java/com/ipvio/stream/LiveTab.kt`
- Marker: `if (AccountWatch.allows(2)) { pickSecond = true; controls = false; openChannels() } else askSecond = true` in `app/src/main/java/com/ipvio/stream/PlayerScreen.kt`
- Marker: `if (UpdateLogic.isApkLink(u)) setUrl(c, "")` in `app/src/main/java/com/ipvio/stream/AppUpdate.kt`
- Test steps: with a subscription ending within 7 days: start the app, the warning appears; OK, restart: not again today. Live TV > Multi view with a 1-connection account: the dialog; Right + OK on "Open anyway" opens multi view. Player > Extra picture: the same dialog. Settings > About > App update: enter the APK link as update address, "Check for updates now": the update is found and the hint appears, the field is empty.
- Status: logic tested (`AccountLogicTest`); warning, multi view dialog (remote keys) and portal end date tested in the Google TV emulator with a real account. Extra picture dialog and update fallback not run on a device.

### B-027 TV guide channel and logo chosen by hand (portal)

- Expected: portal > Channels: per channel "TV guide" opens a search over the loaded guide (name, what is on now); choosing one links it at once (or reloads the guide when that channel's programme was not kept, with a message). "Automatic" removes the link. "Logo" takes a picture address (http/https, preview), "Provider's logo" removes it. The list shows the logo, "No programme" when a channel has no guide and "TV guide: <name>" for a linked one. "Without TV guide" in the category box lists channels without programme. On the TV the linked programme appears in lists, guide and player, the own logo everywhere.
- Marker: `ChannelLinks.guides[i.id]?.let { return progs[it] ?: emptyList() }` in `app/src/main/java/com/ipvio/stream/Epg.kt`
- Marker: `wanted.addAll(ChannelLinks.guides.values)` in `app/src/main/java/com/ipvio/stream/Epg.kt`
- Marker: `if (!ChannelLinks.noLogos) r = ChannelLinks.applyLogos(r)` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Marker: `"chguide" -> {` in `app/src/main/java/com/ipvio/stream/RemotePortal.kt`
- Test steps: portal > Channels > "Without TV guide", a channel > "TV guide", choose a match: the channel leaves the list; on the TV its programme shows in the player bar. "Logo", paste an address, Save: the logo shows in the portal and on the TV. Undo both.
- Status: logic tested (`ChannelLinkLogicTest`); tested in the Google TV emulator with a real playlist and guide: "NL| NPO 1 LQ" linked to NPO 1 shows its programme and the NPO 1 logo in the player. The reload case (guide channel not kept yet) not seen in the test, the chosen channels were already kept.

### B-028 App settings in the portal

- Expected: portal > "Settings" lists the settings of General, Player, Sound & subtitles and Live TV with the TV's texts in the page language, plus app language (with "Automatic"), parental controls and the own XMLTV address. A change is saved at once and shows on the TV's settings page; rows that depend on another one appear and disappear like on the TV (second audio track, subtitle language, CC). Showing adult content again needs the PIN when one is set. An address that is not http(s) is refused.
- Marker: `internal object PortalSettings {` in `app/src/main/java/com/ipvio/stream/PortalSettings.kt`
- Marker: `"setv" -> {` in `app/src/main/java/com/ipvio/stream/RemotePortal.kt`
- Marker: `function loadSets(){` in `app/src/main/java/com/ipvio/stream/PortalPage.kt`
- Test steps: portal > Settings: change "Start page" and switch "Stream info at start"; on the TV, Settings > General and Player show the new values. Set "Subtitles" to Off: "Subtitle language" and CC disappear. Parental controls with a PIN: switching "Hide adult content" off asks for the PIN; a wrong PIN is refused. Enter "ftp://x" as XMLTV address: refused.
- Status: logic tested (`PortalSettingsTest`); start page, stream info and the address check tested in the Google TV emulator. PIN path not tested in the emulator (no PIN set there).

### B-029 Hide fixed entries of the Live TV menu

- Expected: Settings > Live TV & guide > "Live TV menu entries" shows "N of 8 shown"; OK opens a list where "Home", "TV guide", "Search channels", "Multi view", "Favorites", "Recordings", "New channel list" and "All channels" are ticked on and off (the list stays open). An entry that is off is not in the Live TV menu; the playlist choice, own lists, categories and "Hidden" stay. Up from the first entry still jumps to the last one. Live TV opens on "Home"; with "Home" hidden on "All channels", with both hidden on the first category. When the selected entry is hidden, the same order applies. Back from a stream opens the category the channel was started from; without one (started from the start screen, at app start or from the "Home" row) or when it is hidden, "All channels" with the channel selected. The portal's Settings page has the same switches (section "Live TV menu entries"). "Reset" of the Live TV settings shows everything again. Default: all shown.
- Marker: `object LiveMenuLogic {` in `app/src/main/java/com/ipvio/stream/LiveMenuLogic.kt`
- Marker: `fun startSel(` in `app/src/main/java/com/ipvio/stream/LiveMenuLogic.kt`
- Marker: `LiveMenuLogic.visible(` in `app/src/main/java/com/ipvio/stream/LiveTab.kt`
- Marker: `LiveMenuLogic.startSel(LastFocus.pending != null` in `app/src/main/java/com/ipvio/stream/LiveTab.kt`
- Marker: `"Einträge im Live-TV-Menü",` in `app/src/main/java/com/ipvio/stream/SettingsHub.kt`
- Marker: `Section("Einträge im Live-TV-Menü"` in `app/src/main/java/com/ipvio/stream/PortalSettings.kt`
- Test steps: untick "Multi view", "New channel list" and "All channels"; the row says "5 of 8 shown"; Live TV lists Home, TV guide, Search channels, Favorites, Recordings, then the categories. Up on the first entry jumps to the last category. Untick "Home" and "Favorites", start a channel from Favorites first, then start a channel from the start screen's Live TV row and press Back: Live TV shows "All channels" with that channel selected. Open Live TV from the side menu: "All channels". Tick everything again: the entries return in their old place.
- Status: logic tested (`LiveMenuLogicTest`); settings row, menu, focus, the Back path and opening with "Home" hidden tested in the Google TV emulator with the real playlist (29 Nov 2026). Hiding the first seven entries tested by the maintainer on the Google TV Streamer (1.5.9). Portal switches not tested.

### B-030 Countries are filled in silently

- Expected: the progress badge at the top right shows only while genres are detected ("Detecting genres"). While countries of movies and series are filled in from TMDB, no badge is shown; the work continues in the background, pauses during playback and scrolling, and resumes after a restart.
- Marker: `object MetaBadgeLogic {` in `app/src/main/java/com/ipvio/stream/MetaBadgeLogic.kt`
- Marker: `MetaBadgeLogic.visible(Classifier.running` in `app/src/main/java/com/ipvio/stream/MetaBadge.kt`
- Marker: `phase = MetaBadgeLogic.PHASE_COUNTRIES` in `app/src/main/java/com/ipvio/stream/Store.kt`
- Test steps: with a TMDB key and many titles without a country, open the start screen after the genre pass: no badge "Adding countries" appears. Clear the metadata cache: "Detecting genres" with progress appears again.
- Status: logic tested (`MetaBadgeLogicTest`). Seen on the Google TV Streamer before the change (17,985 titles left). Not yet tested on a device after the change.


### B-031 "Home" can be hidden in the main menu

- Expected: in Settings > Menu every entry except "Settings" can be hidden, also "Home". With "Home" hidden, the first visible entry in menu order (not TV guide, Downloads or Settings) takes its place: the app starts there when the chosen start page is "Home" or hidden, the Home button of the remote returns there, Back in the menu goes there, and Back on it closes the app (with "Confirm exit": twice). If no other entry qualifies, "Home" stays in the menu. With "Home" shown, nothing changes.
- Marker: `fun homeTab(order: List<Int>, hidden: List<Int>): Int` in `app/src/main/java/com/ipvio/stream/MenuLogic.kt`
- Marker: `else MenuLogic.homeTab(order, hidden)` in `app/src/main/java/com/ipvio/stream/SettingsLogic.kt`
- Marker: `val base = GuideHomeLogic.base(General.startTab, AppSettings.menuOrder, AppSettings.menuHidden)` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Marker: `BackHandler(enabled = !hidden && inSidebar && tab != exitTab) { onTab(base)` in `app/src/main/java/com/ipvio/stream/HomeScreen.kt`
- Marker: `BackHandler(enabled = inSidebar && tab != base) { onTab(base)` in `app/src/main/java/com/ipvio/stream/SearchScreen.kt`
- Marker: `MenuLogic.visible(AppSettings.menuOrder, AppSettings.menuHidden)` in `app/src/main/java/com/ipvio/stream/Sidebar.kt`
- Test steps: Settings > Menu, set "Home" to hidden: it disappears from the menu. Restart the app: it opens on the first visible entry (Live TV by default order). Open Movies, press Back in the menu: back to Live TV. Press Home on the remote and open the app again: Live TV. Show "Home" again: everything as before.
- Status: logic tested (`MenuHomeLogicTest`). Tested in the emulator (release build, real playlist): Home hidden, Back in the menu, restart and the Home button all lead to Live TV; Home shown again afterwards. Not yet tested on the Streamer.

### B-032 "TV guide" as start page

- Expected: Settings > General > "Start page" (and the portal) offers "TV guide" after "Search". With it chosen, the app opens the TV guide right after the playlist is there, in the player on the last watched channel (as the TV guide entry of the menu does), over Live TV: Back from the guide leads to Live TV. This works whether or not the TV guide entry of the menu is shown. When a playback already started (for example "Play last channel at start"), the guide does not open. With Live TV hidden, Back leads to the area that acts as "Home" (B-031).
- Marker: `const val START_GUIDE = 5` in `app/src/main/java/com/ipvio/stream/SettingsLogic.kt`
- Marker: `if (SettingsLogic.opensGuideAtStart(General.startTab, playing != null)) openEpg()` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Marker: `listOf("Start", "Filme", "Serien", "Live TV", "Suche", "TV-Guide")` in `app/src/main/java/com/ipvio/stream/SettingsHub.kt`
- Test steps: Settings > General > Start page: choose "TV guide". Restart the app: the TV guide opens on the last channel. Press Back until the guide and player close: Live TV. Choose "Home" again: the app starts on Home.
- Status: logic tested (`StartGuideLogicTest`). Tested in the emulator (release build, real playlist): "TV guide" in the list, the app starts in the TV guide, Back (with remote keys) ends in Live TV; start page set back to "Home" afterwards. Not yet tested on the Streamer.

### B-033 "Show all" tile in the category preview

- Expected: in Movies/Series > Categories (list view) the grid on the right shows the newest titles of the highlighted category (at most 40, the same film under several names once). When the category holds more titles, the grid ends with a tile "Show all" with the number of titles; OK on it opens the whole category, as OK on the category name does. Up on the first row and Left in the first column behave as on the posters.
- Marker: `object CatPreviewLogic {` in `app/src/main/java/com/ipvio/stream/CatPreviewLogic.kt`
- Marker: `if (CatPreviewLogic.showAllTile(total, prev.size)) item(key = "showAll")` in `app/src/main/java/com/ipvio/stream/CategoriesScreen.kt`
- Test steps: Movies > Categories, highlight a large category, go right into the grid and down to the end: the tile "Show all" with the count appears; OK opens the full list with "1 / N".
- Status: logic tested (`CatPreviewLogicTest`). Tested in the emulator (release build, real playlist, remote keys): "|EN| 4K MOVIES" ends with "Show all · 1,365", OK opens the full list (1 / 1365). Not yet tested on the Streamer.

### B-034 TV guide as home screen

- Expected: "TV guide" is the default start page (new installs, and every profile that never chose one; after "Reset" too). With it the guide is the home screen and Back never leads to Live TV: while a live channel plays full screen with nothing open, Back opens the guide again; Back in the menu on another area opens the guide; the Home button opens the guide. Since B-058: Back goes through the guide's own steps (show, channel, category) and then stays in the guide; Back in the menu on any area except "Start" opens the guide, Back in the menu on "Start" closes the app (with "Confirm exit": a hint first, the second Back within 2.5 s closes it). Left from the guide's category column leaves the guide to the menu on the left (with the focus in the menu), the way to Movies, Series and Settings. Archive playback keeps its Back (to the live picture). With any other start page nothing changes.
- Marker: `object GuideHomeLogic {` in `app/src/main/java/com/ipvio/stream/GuideHomeLogic.kt`
- Marker: `GuideHomeLogic.playerBackOpensGuide(General.startTab, cur.live, cur.archive != null) -> showGuide = true` in `app/src/main/java/com/ipvio/stream/PlayerScreen.kt`
- Marker: `if (!showGuide && GuideHomeLogic.guideCloseToMenu(General.startTab, cur.live && cur.archive == null)) toMenu()` in `app/src/main/java/com/ipvio/stream/PlayerScreen.kt`
- Marker: `startTab = p.getInt("start_tab", GuideHomeLogic.DEFAULT_START)` in `app/src/main/java/com/ipvio/stream/General.kt`
- Marker: `if (!guideBackStep && GuideHomeLogic.guideCloseToMenu(General.startTab, cur.live && cur.archive == null)) toMenu()` in `app/src/main/java/com/ipvio/stream/PlayerScreen.kt`
- Marker: `if (AppNav.homeSignal > 0 && playing == null && !adding && GuideHomeLogic.active(General.startTab)) openEpg()` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Test steps: new install (or Settings > Reset all): Settings > General shows "TV guide" as start page. In the guide pick a channel with OK: it plays full screen. Back: the guide opens again. Back several times: the guide stays on its categories (B-058). Left to the menu, choose "Start", Left into the menu, Back: "Press Back again to exit", Back again closes the app. Open Movies, go into the menu, Back: the guide opens; same on Live TV. Home button, open the app again: the guide. Start page "Home": Back from a channel leads to Live TV as before.
- Status: logic tested (`GuideHomeLogicTest`). Tested in the emulator (release build, real playlist, remote keys): Back in the menu opened the guide, Back through the guide stayed in it with "Press Back again to exit", the next Back closed the app, the app reopened in the guide, Left from the guide's categories opened the menu. The default start page was not seen in the emulator (a start page was stored there); Home button not tested. Start page set back to "Home" afterwards. Not yet tested on the Streamer.

### B-035 Lighter drawing for faster navigation

- Expected: Live TV looks as before (color glow of the highlighted channel with its faint logo, "What is on now" on the right), but the glow is one stretched picture per channel color instead of a full-screen offscreen layer with five passes. The background fades in 250 ms (before 700 ms) and the "What is on now" panel in 200 ms (before 400 ms); while Up/Down is held, or while the previous fade still runs, both switch at once. A held Up/Down key steps through channel lists at most every 70 ms on devices with more than 3 GB of memory (before 110 ms; other devices and "Weak device" keep 110 ms). The window background below the app is no longer drawn. The background detection badge refreshes its numbers once a second, without a ring animation.
- Marker: `object LiveBackdropLogic {` in `app/src/main/java/com/ipvio/stream/LiveBackdropLogic.kt`
- Marker: `object LiveBackdropCache {` in `app/src/main/java/com/ipvio/stream/LiveNow.kt`
- Marker: `if (LiveBackdropLogic.instant(Look.motion, LiveHold.active(), layers.size)) {` in `app/src/main/java/com/ipvio/stream/LiveNow.kt`
- Marker: `if (now - LiveHold.lastStep < DevicePerf.holdStepMs) true else` in `app/src/main/java/com/ipvio/stream/LiveTab.kt`
- Marker: `window.setBackgroundDrawable(null)` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Marker: `while (true) { kotlinx.coroutines.delay(LiveBackdropLogic.BADGE_REFRESH_MS); value = Classifier.progress }` in `app/src/main/java/com/ipvio/stream/MetaBadge.kt`
- Test steps: on the Streamer, Settings > Diagnostics or `adb shell dumpsys gfxinfo <package> reset`, then 30 s up/down in the Live TV channel list, then `dumpsys gfxinfo <package>`: compare janky frames and percentiles with the measurement of 29 Nov 2026 (animations on: 31 % janky, p50 29 ms, p90 150 ms; animations off: 26 %, 29 ms, 69 ms). Look: the background color and logo follow the highlighted channel.
- Status: logic tested (`LiveBackdropLogicTest`). Look checked in the emulator. Measured on the Google TV Streamer (29 Nov 2026, animations on, 30 s in the channel list): janky frames 31 % → 14 %, p50 29 → 18 ms, p90 150 → 48 ms, missed vsync 1100 → 54, drawing time on the graphics chip per quiet frame 22 → 4 ms.

### B-036 All TV settings in the portal

- Expected: the portal page "Settings" shows every plain TV setting (on/off switches and choice lists) in foldable sections that stay open across a change: General, Player (with the clock in the picture, sources, dead links), Second picture, Sound & subtitles (with audio levelling), Live TV & guide (with reminders), Live TV menu entries, Language & region, View, Design and color, Genres & categories, Playlists (merge seasons, refresh plan), Profiles, Sports Hub, Boomer Mode, About (automatic update check), app language, parental control (with PIN), guide address, subtitle style (B-039). Two ordered lists, "Menu" (main menu) and "Customize home" (home rows), have up/down buttons and a show/hide switch; "Settings" always stays in the menu and the big slideshow stays on top. Every change uses the same store and setter as the TV row. The TV buttons that are not plain settings (API keys, Memory, Diagnostics, Trakt, update check, profiles, PIN, "Reset all") are in the portal since B-039. Still only on the TV: the Trakt sign-in itself (it uses the old page `/add`), installing an update.
- Marker: `fun prepare(c: Context) {` in `app/src/main/java/com/ipvio/stream/PortalSettings.kt`
- Marker: `internal object PortalLists {` in `app/src/main/java/com/ipvio/stream/PortalSettings.kt`
- Marker: `"orders", "ordermove", "ordershow")` in `app/src/main/java/com/ipvio/stream/RemotePortal.kt`
- Marker: `function listCard(k,t,items,lab)` in `app/src/main/java/com/ipvio/stream/PortalPage.kt`
- Test steps: open the portal, Settings: all sections are folded; open "View", change "Columns (grid)": the TV grid follows. Open "Menu", move "Movies" down: the TV menu follows and the section stays open; switch "Search" on: it appears in the TV menu. "Settings" has no switch.
- Status: logic tested (`PortalSettingsAllTest`: every label, hint and option has a dictionary entry, step validation). Tested in the emulator (release build, real playlist): API (`sets`, `orders`, `ordermove`, `ordershow`, bad step and id refused, "Settings" not hidden) and the page in Chrome (folded sections, menu list, move with toast, section stays open). Not tested on the Streamer.

### B-037 Live TV switched off, guide left to the menu

- Expected: with "Live TV" hidden in Settings > Menu (or the portal), Live TV never opens: the home tile "Live TV", "Show all" on the live rows, "To Live TV" on an empty favourites page and every other way to the Live TV area open the TV guide instead, and after a channel the app returns to the area it came from (or the guide's base). With "TV guide" as start page, Left from its categories leads to the menu on the left with the focus on the start page entry (if it is in the menu); Back no longer leaves the guide (B-058). With Live TV shown, nothing else changes.
- Marker: `fun opensGuideInstead(id: Int, hidden: List<Int>): Boolean` in `app/src/main/java/com/ipvio/stream/GuideHomeLogic.kt`
- Marker: `if (id == MenuLogic.EPG || GuideHomeLogic.opensGuideInstead(id, AppSettings.menuHidden)) { openEpg(); return }` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Marker: `tab = GuideHomeLogic.tabAfterLive(General.startTab, tab, AppSettings.menuOrder, AppSettings.menuHidden)` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Marker: `val anchorId = AppNav.menuFocusId?.takeIf { it in visible }` in `app/src/main/java/com/ipvio/stream/Sidebar.kt`
- Test steps: Settings > Menu: hide "Live TV", show "TV guide"; start page "TV guide". Restart: the guide opens. Back several times: the guide stays (B-058); Left: the menu, focus on "TV guide". Home: the "Live TV" tile opens the guide. Show "Live TV" again: everything as before.
- Status: logic tested (`GuideHomeLogicTest`). Tested in the emulator (release build, real playlist, remote keys): Back from the guide to the menu (Live TV on: focus on Live TV; Live TV off and TV guide in the menu: no Live TV entry, focus on "TV guide", Start below), Back in the menu showed "Press Back again to exit", "Show all" of the Live TV row opened the guide. Settings restored afterwards. Not yet tested on the Streamer.

### B-038 Playlist downloads wait for playback on one connection

- Expected: every playlist download notes what started it in Settings > Diagnostics > Log ("Playlist download started (app start, plan due, while playing)"; reasons: started by you, app start, background job, own plan of another playlist). On a subscription that allows one connection, an automatic download (app start, background job, plan of another playlist) does not start while something plays, and one that runs stops when playback starts; both continue after playback (the partly downloaded file is resumed), with a log line. Downloads the user starts (reload buttons, adding or editing a playlist, language changes) and the first load without a stored list run as before.
- Marker: `object PlaylistGateLogic {` in `app/src/main/java/com/ipvio/stream/PlaylistGateLogic.kt`
- Marker: `private fun gatePause(): Boolean = PlaylistGateLogic.pause(dlReason, AppNav.playing, AccountWatch.maxConnections, hasData)` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Marker: `} catch (e: PausedForPlayback) {` in `app/src/main/java/com/ipvio/stream/PlaylistDownload.kt`
- Marker: `reason = if (skip) PlaylistGateLogic.USER else PlaylistGateLogic.STARTUP)` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Test steps: one-connection subscription. Start a channel, then let the background job or the start refresh run (or wait for the plan): the log shows "waits until playback stops"; stop playback: the download starts. Press "Reload playlist" while playing: it downloads at once ("started by you").
- Status: logic tested (`PlaylistGateLogicTest`). Tested in the emulator (release build, real one-connection playlist, plan "at every start"): without playback the log showed "download start: app start, plan due, nothing playing"; started with a channel playing it showed "download waits: app start, plan due" and the download started right after playback stopped. Pausing a running download was not seen (the emulator downloads the list in 30 s). Plan set back to daily. Not yet tested on the Streamer.

### B-039 Management buttons in the portal

- Expected: the portal page "Settings" also has the TV's management buttons, each calling the same code as on the TV. "API keys": a field per key (TMDB, OMDb, OpenSubtitles, SubDL) with "Saved" or "Not set"; the portal never shows a stored key, an empty field keeps it; "Save and check" stores the typed keys and checks every stored key ("Key valid" / the error); "Remove keys" asks first. "Storage": the four cache areas with their size and "Clear", "Clear search history", "Clear recently watched", "Clear continue watching" (each asks first), and a link to backup download and restore (page `/add`, which now also offers the backup and the report). "Diagnostics": the report (in the TV's language), "Copy report", "Reload playlist". "Import & Trakt": status, "Sync now", "Disconnect Trakt" (asks first); connecting stays on `/add`. "App update": installed version and "Check for updates now" (a new version shows in the bell on the TV; installing stays on the TV). "Profiles": switch (the app restarts), rename, delete (not the main or active profile; asks first), add PIN or change PIN (needs the current PIN), add profile (up to 5); while the active profile is locked (PIN and adult content hidden) every profile action needs its PIN. Parental controls: add, change or remove the PIN (changing and removing need the current PIN, a new PIN is 4 digits entered twice). "Reset all": asks twice. Wrong PINs count towards the same lock as on the TV (one minute after 5). "Subtitle style" (size, colour, background, edge) is a settings section. Every text is translated (dictionary `DictPortalAdmin`).
- Marker: `internal object RemoteAdmin {` in `app/src/main/java/com/ipvio/stream/RemoteAdmin.kt`
- Marker: `in RemoteAdmin.ACTIONS -> {` in `app/src/main/java/com/ipvio/stream/RemoteHub.kt`
- Marker: `object PortalAdminLogic {` in `app/src/main/java/com/ipvio/stream/PortalAdminLogic.kt`
- Marker: `function keysCard(k)` in `app/src/main/java/com/ipvio/stream/PortalPage.kt`
- Marker: `function pinForm(box,needOld,withNew,send)` in `app/src/main/java/com/ipvio/stream/PortalPage.kt`
- Marker: `Section("Untertitel-Stil", listOf(` in `app/src/main/java/com/ipvio/stream/PortalSettings.kt`
- Test steps: open the portal, Settings. "API keys": paste a TMDB key, "Save and check": the pill shows "Saved" and the check result; reload the page: the field is empty, the pill still says "Saved". "Profiles": add a profile, rename it, add a PIN, delete it. Parental controls: add a PIN, change it with a wrong current PIN (error), remove it. "Storage": open it, the sizes appear; "Clear" on "Images". "Diagnostics": the report appears. "App update": "Check for updates now".
- Status: logic tested (`PortalAdminLogicTest`, `DictPortalAdminTest`, `PortalSettingsAllTest`). Tested in the emulator (debug build) through the API: keys saved and checked (a fake TMDB key gives "Key invalid"), never returned; storage sizes and "Clear search history"; report; update check; profile add, rename, PIN (4 digits enforced), delete; PIN set, wrong PIN refused, locked after 5 wrong PINs (also the correct one, for 60 s); profile actions refused without the PIN while the active profile is locked; "Reset all" refused without the confirmation word. Not tested: "Reset all" itself and a profile switch (they would change the emulator's test setup), Trakt (not connected). Not tested on the Streamer.

### B-040 TV guide remembers the chosen category

- Expected: the category last chosen on the left of the TV guide (All channels, Favorites, an own list or a provider group) is selected again whenever the guide opens: after a channel was picked there and Back reopens the guide, and when the guide is opened again from the menu, the start page or the Home button. Visiting several categories keeps the last one. A category that no longer exists falls back to the first one. When the guide is opened from a Live TV category ("Current list") and the remembered category does not contain the playing channel, "Current list" is shown, as before. The choice is stored per profile (key `cat` in `ipvio_guide`, written when the guide closes) and survives a restart; "Current list" is not restored after a restart. A stored value that is not a valid category key (for example from a damaged backup) is ignored.
- Marker: `object GuideCatLogic {` in `app/src/main/java/com/ipvio/stream/GuideCatLogic.kt`
- Marker: `GuideCatLogic.remembered = c.key` in `app/src/main/java/com/ipvio/stream/PlayerGuide.kt`
- Marker: `GuideCatLogic.initialIndex(cats.map { it.key }` in `app/src/main/java/com/ipvio/stream/PlayerGuide.kt`
- Marker: `GuideCatLogic.remembered = GuideCatLogic.restore(` in `app/src/main/java/com/ipvio/stream/PlayerGuide.kt`
- Marker: `onDispose { GuideBack.handler = null; GuidePrefs.saveCat(ctx) }` in `app/src/main/java/com/ipvio/stream/PlayerGuide.kt`
- Marker: `val catState = rememberLazyListState(GuideCatLogic.firstRow(catIdx))` in `app/src/main/java/com/ipvio/stream/PlayerGuide.kt`
- Marker: `fun focusCats(): Boolean {` in `app/src/main/java/com/ipvio/stream/PlayerGuide.kt`
- Test steps: open the TV guide, choose a provider group on the left, pick a channel with OK, press Back: the guide shows that group. Back twice to the menu, open "TV guide" again: the same group. Choose "All channels", pick a channel, Back: "All channels". Choose a group, pick a channel, close and restart the app: the guide opens on that group. With a group far down the list (e.g. "NL| RADIO LIVE"): after a restart the group is on screen, Back goes to it, Back again leads to the menu.
- Status: logic tested (`GuideCatLogicTest`). Tested in the emulator (debug build, remote keys): group "NL| FILMS" kept after pick + Back and after reopening from the menu; "All channels" kept after pick + Back. Tested by the maintainer on the Google TV Streamer (1.5.21, 2026-12-01): the category stays selected. Kept after a restart: tested in the emulator (debug build, force-stop and start: "NL| FILMS" selected again); not yet on the Streamer.

### B-041 "From the beginning" in the TV guide

- Expected: in the TV guide, OK on a show that is running on a channel with archive (catchup) opens a small choice below the show: "Watch live" (focused) and "From the beginning". "Watch live" switches to the channel as before; "From the beginning" plays the running show from its start through the provider's archive (the player shows "Archive"; Back leads to the live picture). Back closes only the choice; the guide stays open with the focus on the show. Channels without archive, a show that started less than a minute ago, past shows (archive or not) and later shows (reminder) keep their direct action. The choice uses existing labels, translated in every language.
- Marker: `object GuideOkLogic {` in `app/src/main/java/com/ipvio/stream/GuideOkLogic.kt`
- Marker: `else if (act == GuideOkLogic.Action.CHOOSE) choose = true` in `app/src/main/java/com/ipvio/stream/PlayerGuide.kt`
- Marker: `if (i == GuideOkLogic.FROM_START) onArchive(e) else onPick()` in `app/src/main/java/com/ipvio/stream/PlayerGuide.kt`
- Test steps: open the TV guide, go to a running show on a channel with the archive icon, OK: the choice appears with "Watch live" focused. Back: the choice closes, the guide stays. OK, Down, OK: the show plays from its start with "Archive" in the player. Back: live picture. OK on a running show of a channel without archive: switches at once.
- Status: logic tested (`GuideOkLogicTest`). Tested in the emulator (debug build, remote keys): choice shown on NL| FILMBOX+ ONE, Back closes only the choice, "From the beginning" plays the running show from 08:15 with "Archive". Not tested on the Streamer.

### B-042 Archive of a running show plays without stalling

- Expected: the archive of a show that is still on air (Xtream timeshift, "From the beginning" in the TV guide or the player, rewind through the archive) is requested as HLS (`.m3u8`); its playlist gets `#EXT-X-DISCONTINUITY` before every piece, and the pieces are loaded relative to the playlist address after a redirect. Playback does not stall at the provider's timestamp jumps. Past shows keep the `.ts` address. Other streams pass unchanged. A playlist larger than 2 MB is refused as a load error.
- Background (measured 1 Dec 2026, maintainer's Xtream account): the fresh archive is pieced together with timestamps starting again in every piece and no discontinuity tag; as one `.ts` file ExoPlayer stalled after 20-40 s and the watchdog restarted it from the start. The pieces are listed as 60 s but hold about 34 s of picture, so playback jumps about 26 s per minute: content missing at the provider.
- Marker: `object ArchiveHlsLogic {` in `app/src/main/java/com/ipvio/stream/ArchiveHlsLogic.kt`
- Marker: `class ArchiveHlsDataSource(private val inner: DataSource, private val playlistSource: DataSource) : DataSource {` in `app/src/main/java/com/ipvio/stream/ArchiveHlsDataSource.kt`
- Marker: `val ext = if (x.ext == "m3u8" || end > now) "m3u8" else "ts"` in `app/src/main/java/com/ipvio/stream/CatchupLogic.kt`
- Marker: `TapAwareDataSource.Factory(ArchiveHlsDataSource.Factory(` in `app/src/main/java/com/ipvio/stream/PlayerScreen.kt`
- Test steps: TV guide, a running show on a channel with archive that started 10-20 minutes ago, OK, "From the beginning": the picture keeps moving for two minutes (no spinner, no "Connection stalled"). A past show from the archive still plays.
- Status: logic tested (`ArchiveHlsLogicTest`). Tested in the emulator (debug build, 1 Dec 2026): "From the beginning" on "Coureur" (NL| FILMBOX+ ONE, started 35 minutes before) played for 80 s with a new picture on every screenshot, no load error; one jump of 26 s (provider gap). Before the change the same show stalled after 20-40 s. Not tested on the Streamer.

### B-043 Archive playback: time bar, playing on past the recorded part, slow archive list

- Expected: for a show from the archive the time bar, the remaining time and "Ends at" use the show's length from the TV guide; seeking forward stops at the recorded part (or the guide length). When the archive of a show still on air ends (end of the part recorded when it was requested) and live is more than two minutes away, the player asks the archive again and continues at the same position; within two minutes of live, at the end of the show, or without 30 s of progress since the last request it goes to the next show or live as before. A stall of more than 30 s after the first picture asks the archive again at the position (at most twice). The archive playlist of a running show leaves out its last piece (the minute being recorded; the provider answers it with 403) and may take up to 45 s to arrive; the stall check waits until the first picture.
- Marker: `object ArchivePlayLogic {` in `app/src/main/java/com/ipvio/stream/ArchivePlayLogic.kt`
- Marker: `val durNow: () -> Long = { cur.archive?.let { ArchivePlayLogic.lengthMs(it.prog) } ?: dur }` in `app/src/main/java/com/ipvio/stream/PlayerScreen.kt`
- Marker: `if (end is ArchivePlayLogic.End.Resume) resumeArchive(end.atMs)` in `app/src/main/java/com/ipvio/stream/PlayerScreen.kt`
- Marker: `ArchivePlayLogic.watchdogMayAct(cur.archive != null, readyOnce)` in `app/src/main/java/com/ipvio/stream/PlayerScreen.kt`
- Marker: `fun withoutLastPiece(text: String): String {` in `app/src/main/java/com/ipvio/stream/ArchiveHlsLogic.kt`
- Marker: `fun digitTargetMs(digit: Int, playerDurationMs: Long, prog: EpgEntry): Long =` in `app/src/main/java/com/ipvio/stream/ArchivePlayLogic.kt`
- Marker: `.setReadTimeoutMs(ArchiveHlsLogic.PLAYLIST_READ_TIMEOUT_MS)` in `app/src/main/java/com/ipvio/stream/PlayerScreen.kt`
- Marker: `runCatching { src.close() }` in `app/src/main/java/com/ipvio/stream/ArchiveHlsDataSource.kt`
- Test steps: "From the beginning" on a running show with archive; OK: the time bar shows the guide length. Wait more than two minutes, seek to the end of the recorded part: playback continues in the archive (chip "Archive", position beyond the first recorded part), not live. Let it play five minutes. A past show from the archive: time bar with the guide length.
- Status: logic tested (`ArchivePlayLogicTest`, `ArchiveHlsLogicTest`). Tested in the emulator (debug build, 1 Dec 2026): "From the beginning" on "Drie Rovers en een leeuw" (FILM 1 FAMILY, running show): time bar 80 min from the guide; after 2 min seeked to the end of the recorded part, playback went on in the archive (28:52 → 34:16 over 5 min, a new picture every 10 s, no error); past show "Casper en Emma en de Gouden Ring": time bar 85 min. The first try showed HTTP 403 on the last piece, fixed by leaving it out. Release APK started in the emulator (fresh install). Not tested on the Streamer.

### B-044 Language detection: "IR" for Iran and Ireland, hyphenated words

- Expected: a category or channel name starting with the provider tag "IR" counts as Persian only with a deciding word ("IRAN", "PERSIAN", "FARSI", Persian script) and as English with "IRELAND" or "IRISH"; without one the language stays open, so "IR| SETANTA PPV", "IR| LOI PPV" and similar Irish categories are shown with the default English and Dutch filter. A tag joined to a word by a hyphen at the end ("24/7 SCI-FI") is not a language tag. "IR|" alone is still a tag, so the guide match strips it ("IR| RTE ONE HD" finds "RTE ONE HD").
- Marker: `private val AMBIGUOUS = mapOf(` in `app/src/main/java/com/ipvio/stream/LangTagLogic.kt`
- Marker: `if (t.size > 1 && !HYPHEN_END.containsMatchIn(text)) CODES[t.last()]?.let { return resolve(t.last(), it, t, text) }` in `app/src/main/java/com/ipvio/stream/LangTagLogic.kt`
- Expected (update): a stored list parsed with older detection rules is parsed once again from the stored file at the first start after the update (the rules version `~rules2` travels in the hidden set like the content mode), so the fix needs no playlist refresh. Raise `RULES` whenever `detect` changes.
- Marker: `const val RULES = "~rules2"` in `app/src/main/java/com/ipvio/stream/LangTagLogic.kt`
- Marker: `return LangTagLogic.withRules(m)` in `app/src/main/java/com/ipvio/stream/PlaylistMode.kt`
- Test steps: playlist with "IR| IRELAND", "IR| SETANTA PPV", "IR| IRAN" and "24/7 SCI-FI", languages English and Dutch only: the Irish categories and "24/7 SCI-FI" are in the TV guide and Live TV, "IR| IRAN" is not; "IR| IRELAND" shows programmes in the guide. After installing over a build without `~rules2`, the first start logs "stored list" (parsed again) under `TVMS-PL`, the next start "cache".
- Status: logic tested (`LangTagLogicTest`); checked against the maintainer's real playlist (all 1,417 categories and 310,000 names compared before and after: only the six intended categories changed language; names that lost a tag are Irish channels, "Lykke-Per" and adult titles ending in "IR"). Tested in the emulator (debug build, 2 Dec 2026). Not tested on a real device.

### B-045 Live TV at start-up: no false "No channels", "Start" without a count

- Expected: right after the app starts, while the home data for the just-read list is computed, the screens show the loading skeleton. Before, the result computed for the still empty list stayed in use for a few seconds, so Live TV said "No channels" with the content-mode hint although the list had live channels. The "Start" row of the Live TV menu (recently watched, genre rows) shows no channel count (it showed "0").
- Marker: `fun usable(resultEmpty: Boolean, listEmpty: Boolean): Boolean = !resultEmpty || listEmpty` in `app/src/main/java/com/ipvio/stream/HomeDataLogic.kt`
- Marker: `val fresh = dataState.value?.takeIf { HomeDataLogic.usable(it.byId.isEmpty(), all.isEmpty()) }` in `app/src/main/java/com/ipvio/stream/HomeScreen.kt`
- Marker: `fun hasCount(key: String): Boolean = key != "HOME"` in `app/src/main/java/com/ipvio/stream/LiveMenuLogic.kt`
- Test steps: large playlist, start page TV guide. Start the app, close the guide with Back as soon as it shows and open Live TV: the skeleton shows until the channels are there, never "No channels". The "Start" row has no number.
- Status: logic tested (`HomeDataLogicTest`, `LiveMenuLogicTest`). Tested in the emulator (debug build, 2 Dec 2026): before the fix reproduced twice, after the fix skeleton then channels. Not tested on a real device.

### B-046 Portal: a playlist added while another load runs waits, and the portal shows the outcome

- Expected: "Add" on the portal's Playlists page while the TV loads a playlist (for example the background refresh of a large list after start) no longer drops the new playlist. It waits in a queue (at most 5, no duplicates) and is loaded as soon as the running load ends; several playlists load one after another. "Cancel" on the TV stops only the playlist being loaded, not the rest of the queue. Under the add form the portal shows "Loading on the TV: <server>", "Waiting until the current load is finished: <server>", and at the end "Added: <server>" or "Not added: <server>" with the reason. Only the server name is shown, never the user name or password; error texts are cleaned of logins.
- Marker: `addQueue = PortalAddLogic.enqueue(addQueue, url)` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Marker: `private suspend fun drainAdds(app: Context) {` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Marker: `"plstate" -> PortalAddLogic.stateJson(` in `app/src/main/java/com/ipvio/stream/RemoteMore.kt`
- Marker: `function plPoll(){` in `app/src/main/java/com/ipvio/stream/PortalPage.kt`
- Test steps: large playlist, restart the app so the background refresh runs. Open the portal, add a second playlist (Xtream or M3U): the portal shows "Waiting until …", then "Loading on the TV: …", then "Added: …", and the playlist appears under "Your playlists". Add one with a wrong password: "Not added: …" with the reason, no login in the text.
- Status: logic tested (`PortalAddLogicTest`, `DictPortalAddTest`). Emulator: see the work state of the change. Not tested on a real device.

### B-047 Portal categories: select or deselect all, fast hide

- Expected: on the portal's Categories page (Live TV, Movies, Series) the buttons "Select all (N)" and "Deselect all" sit above the list. "Select all" ticks every category in view (the whole area, or only the search hits); the bar at the bottom then hides or shows them. When most of the area is chosen, the portal sends only the categories that are not chosen with `inv=1`, so hiding thousands of categories is one request and one change on the TV instead of many pieces. "Hide the rest" (only these countries) uses the same path.
- Marker: `E('catAll').onclick=function(){` in `app/src/main/java/com/ipvio/stream/PortalPage.kt`
- Marker: `function catBulk(keys,h){` in `app/src/main/java/com/ipvio/stream/PortalPage.kt`
- Marker: `val names = if (q["inv"] == "1") PortalLogic.allExcept(RemoteMore.areaCatNames(a), PortalLogic.bulk(q["g"])) else PortalLogic.bulk(q["g"])` in `app/src/main/java/com/ipvio/stream/RemotePortal.kt`
- Test steps: large playlist, portal Categories, Live TV. "Select all": the counter at the bottom equals the number on the button. Untick two, "Hide": all others are hidden on the TV within seconds, the two stay. "Select all" again, "Show": all visible. Search "NL", "Select all": only the hits are ticked. Same for Movies and Series.
- Status: logic tested (`PortalLogicTest`). Emulator: see the work state of the change. Not tested on a real device.

### B-048 Portal channels: hidden categories are left out

- Expected: on the portal's Channels page a Live TV category hidden under Categories is not in the category picker, and its channels are not in the search results, in "Without TV guide" or in the list of edited channels. The picker is read again each time the Channels page opens, so a category hidden a moment ago is gone. Showing the category again brings everything back; no stored data changes.
- Marker: `if (g != null) l else PortalLogic.outsideHidden(l, { it.group }) { grp -> grp in hiddenCats || IgnoredGroups.has(IgnoredGroups.groupKey(Kind.LIVE, grp)) }` in `app/src/main/java/com/ipvio/stream/RemoteMore.kt`
- Marker: `.filter(function(c){return !c.gen&&!c.h})` in `app/src/main/java/com/ipvio/stream/PortalPage.kt`
- Test steps: hide a Live TV category under Categories, open Channels: it is not in the picker; search a channel name from it: no hit. Show the category again, open Channels: it and its channels are back.
- Status: logic tested (`PortalLogicTest`). Emulator: see the work state of the change. Not tested on a real device.

### B-049 TV guide in the menu after a reset

- Expected: on a new install and after "Reset all" (or the reset of the Menu page) the menu on the left shows "TV guide", because it is the default start page (B-034) and leaving the guide goes to its menu entry (B-037). Search stays hidden by default. Before, the defaults hid the TV guide, and the one-time round-14 step hid it again after "Reset all" because the reset also removed its version mark. That step now runs only for a menu stored before it. A menu the user arranged keeps its stored choice.
- Marker: `const val DEFAULT_HIDDEN = "4"` in `app/src/main/java/com/ipvio/stream/MenuLogic.kt`
- Marker: `if (MenuLogic.hideGuideOnUpgrade(p.getInt("menu_ver", 1), storedHidden)) {` in `app/src/main/java/com/ipvio/stream/Store.kt`
- Test steps: Settings > "Reset all" (or the portal's "Reset all"): after the restart the menu shows "TV guide", the guide opens as start page, Back from the guide puts the focus on "TV guide" in the menu. Hide "TV guide" under Settings > Menu and restart: it stays hidden.
- Status: logic tested (`MenuDefaultTest`). Emulator: see the work state of the change. Not tested on a real device.

### B-050 Portal: "Use", "Remove" and "Reload" say when the TV is busy

- Expected: while the TV loads a playlist (also the background refresh after start), "Use" and "Remove" on the portal's Playlists page and "Reload playlist" under Diagnostics do nothing on the TV, as before, but the portal now says "The TV is loading a playlist. Try again in a moment." instead of "Saved" or "The playlist is loading on the TV". The old phone page (`/r`, "Make main list", "Delete") shows the same message. "Use" on the list that already is the main list is never refused.
- Marker: `fun refuse(loading: Boolean, useOnActive: Boolean = false): Boolean = loading && !useOnActive` in `app/src/main/java/com/ipvio/stream/PortalAddLogic.kt`
- Marker: `if(r.busy){toast(L.stBusyTry,true);return}` in `app/src/main/java/com/ipvio/stream/PortalPage.kt`
- Marker: `if (PortalAddLogic.refuse(PlaylistStore.busy)) return PortalAddLogic.BUSY` in `app/src/main/java/com/ipvio/stream/RemoteAdmin.kt`
- Test steps: start a reload from the portal (Diagnostics > "Reload playlist"), then at once "Use" on another playlist and "Remove" on one: both show the busy message and change nothing. After the load: "Use" works.
- Status: logic tested (`PortalAddLogicTest`). Emulator: see the work state of the change. Not tested on a real device.

### B-051 Menu: "Phone search" label on two lines

- Expected: the "Phone search" entry at the bottom of the menu on the left shows its label on up to two lines, so longer translations are complete ("Zoeken met je telefoon" in Dutch was cut to "Zoeken met je").
- Marker: `fontWeight = if (f) FontWeight.Bold else FontWeight.Medium, maxLines = 2, lineHeight = spx(22))` in `app/src/main/java/com/ipvio/stream/Sidebar.kt`
- Test steps: language Dutch, open the menu: the bottom entry reads "Zoeken met je telefoon" in full.
- Status: device-only (layout), no unit test. Emulator: see the work state of the change. Not tested on a real device.

### B-052 Language question refuses a selection that is far too big; "Live TV only" as a way out

- Expected: in the language question for large playlists ("Choose languages") a selection above 1.5 times the memory budget shows "Too large for this device. Choose fewer languages or "Live TV only"." in red, and "Download" does nothing. Between the budget and that limit the yellow "Very large for this device" stays and loading is allowed. "Load everything" is shown only when the whole playlist is below the limit (otherwise the first step says "Everything together is too large for this device. Choose the languages you speak."). "Live TV only" (shown when the playlist has movies or series and is not already Live TV only) loads the chosen languages without movies and series and sets the playlist's content mode to "Live TV only". On the first load (new install, "Reset all") the default English + Dutch selection is no longer loaded straight away when it is far too big: the question comes first. After a load stopped for memory the app empties its image, guide and screen caches, so a smaller choice right after it can succeed.
- Marker: `const val HARD = 1.5` in `app/src/main/java/com/ipvio/stream/LoadLogic.kt`
- Marker: `if (shown.isNotEmpty() && fit != LoadLogic.Fit.TOO_BIG) ask.choose(shown)` in `app/src/main/java/com/ipvio/stream/LoadingOverlay.kt`
- Marker: `if (liveOnly && !liveNow) PlaylistMode.set(c, url, PlaylistMode.LIVE_ONLY)` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Marker: `if (tooBig) freeAfterTooBig(c)` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Test steps: a playlist far above the device budget (emulator: synthetic 657 MB M3U, heap 576 MB) on a fresh install: the question appears instead of "too large"; with English + Dutch: red text, "Download" refused, no "Load everything"; only Dutch: green; English + Dutch with "Live TV only": loads live channels only.
- Status: logic tested (`LoadLogicTest`, `DictMemoryFitTest`). Emulator (release build, synthetic playlist): question, refusal, green verdict and "Live TV only" checked. Google TV Streamer (1.5.28, 2026-12-04): the maintainer's playlist loads again. Not tested: the cache cleanup after a stop for memory.

### B-053 Diagnostics keep the last stop for memory; content mode labels translated

- Expected: the diagnostics report (TV: Settings > Diagnostics; portal: Settings > Diagnostics, "Copy report") shows "Last memory stop" with the memory numbers and the time of the last playlist load that stopped for memory, also after the app was closed and started again ("none" when there was none). The "Memory" row also shows the Java heap limit and the list budget in MB. The content mode labels ("Live TV + movies & series", "Live TV only", "Movies & series only"), also the "Live TV only" button of the language question, are shown in Dutch, Croatian and Serbian, and in Portuguese instead of Spanish. Stored in the existing `ipvio_crash` preferences (keys `mem_stop`, `mem_stop_at`); numbers only, no addresses or names.
- Marker: `fun saveMemStop(ctx: Context, note: String) {` in `app/src/main/java/com/ipvio/stream/Mem.kt`
- Marker: `"Letzter Speicher-Stopp" to (CrashLog.lastMemStop(ctx)` in `app/src/main/java/com/ipvio/stream/SettingsPlayerPages.kt`
- Marker: `Nur Live TV¦Alleen live-tv` in `app/src/main/java/com/ipvio/stream/DictContentMode.kt`
- Test steps: open the portal's Diagnostics: "Memory" shows heap and list budget, "Last memory stop: none". After a load that stopped for memory, close and start the app: the row shows the numbers and the time. Language Dutch: the language question's button reads "Alleen live-tv".
- Status: translations tested (`DictContentModeTest`, `DictMemoryFitTest`). Emulator (debug, portal API): heap and budget row, "none", and a stored stop shown after an app restart (test entry written into the preferences and removed again). Not tested: a real stop for memory writing the row, a real device.

### B-054 The playlist is parsed while it downloads

- Expected: when the languages to load are already known (an ordinary reload or background refresh, not the first load and not the language question), the app reads the list while it downloads instead of after it. The loading screen shows the download as before; when the download ends, only a short "Reading titles" remains (emulator, 48 MB at 2.5 MB/s: 0.1 s instead of 8 s). The result is used only when the download finished in one go and its size matches; after an interruption, a retry, a pause for playback, a switch to the provider's API, a changed language choice or a stop for memory it is discarded and the list is read after the download as before. Diagnostics: "Playlist parsed during download (used)" or "(discarded: reason)", and "parse after download" in "Playlist load times". Off switch: `ParseAheadLogic.ENABLED`.
- Marker: `val b = takeAhead(c, u, src) ?: build(c, u, src, false, cs, ask, gzTmp, forceAsk)` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Marker: `grow?.begin(if (append) offset else 0L, cs)` in `app/src/main/java/com/ipvio/stream/PlaylistDownload.kt`
- Marker: `const val ENABLED = true` in `app/src/main/java/com/ipvio/stream/ParseAheadLogic.kt`
- Test steps: reload a playlist with chosen languages: the diagnostics show "Playlist parsed during download (used)" and "parse after download" below a second. Interrupt the connection during the download: "(discarded: second download)", the list still loads completely.
- Status: logic and reading a growing file tested (`ParseAheadLogicTest`, `FollowInputTest`, including the same result as parsing afterwards). Emulator (debug, local server at 2.5 MB/s, 250,000-entry M3U): used on add and reload (21-22 s total instead of 28.8 s, same download time, same peak Java heap 126-157 MB vs 118-157 MB without); discarded after an interruption and on a stored download; the reader thread ends on cancel. Not tested: the provider's API route, the pause for playback, a real device.

### B-055 No built-in VPN; an old WireGuard configuration is deleted

- Expected: Settings > General has no "VPN" section and the phone page has no "WireGuard configuration (VPN)" section; `POST /vpn` answers 404. The app contains no WireGuard library and no VPN service. On every start the old `ipvio_vpn` preferences (an encrypted WireGuard configuration with a private key, from 1.4.8 to 1.5.30) are deleted. A VPN app of the provider (for example Surfshark) works as before.
- Marker: `app.deleteSharedPreferences("ipvio_vpn")` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Test steps: put a file `shared_prefs/ipvio_vpn.xml` into the debug app (`run-as`), restart the app: the file is gone. Open `/add` on the phone: no VPN section.
- Status: emulator (debug, 2026-12-05): `ipvio_vpn.xml` deleted after a restart, `/add` without VPN, `/vpn` 404, release APK without `libwg*.so` and without a VPN service in the manifest. Settings > General seen with remote keys after a new test list was loaded: "DNS server" is the last section, Down from it wraps to the top. Not tested on a real device.

### B-056 Opening the app again does not load the list a second time

- Expected: when the app screen is opened again while the app process still holds the active playlist (same address, same language selection), for example after quitting with Back twice, the list in memory is used like the stored list: no second read of the stored file and no download that the refresh plan does not ask for. If the plan is due, the refresh starts after the short start delay as an automatic download ("app start, plan due"), so it waits for playback on a one-connection subscription (B-038). Before, every reopen downloaded and parsed the whole list next to the one in memory, the Java heap filled up ("Parse stopped for memory" with 95-98 % used) and the app hung. Diagnostics > Log: "App opened again: playlist still in memory (N titles), not read or downloaded again", "App closed with Back", "App screen closed by the app" / "by the system" / "rebuilt for a display or setting change", and "Playlist load stopped before the end (after N MB)" when a load ends without a result.
- Marker: `StartupLogic.listInMemory(true, primaryUrl, u, shownHidden, PlaylistMode.withMode(c, u, LangFilter.hidden))` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Marker: `if (rawChannels.isNotEmpty() && primaryUrl == u) return` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Marker: `Diag.note(PlaylistDiagLogic.CLOSED_BACK)` in `app/src/main/java/com/ipvio/stream/HomeScreen.kt`
- Marker: `Diag.note(PlaylistDiagLogic.closedLine(isFinishing, isChangingConfigurations))` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Test steps: with a list loaded, press Back until the app quits (the process stays, `adb shell pidof`), open the app again: the log shows "App closed with Back", "App screen closed by the app", "App opened again: …" and no "Playlist download started"; the last channel resumes.
- Status: logic tested (`AppReopenTest`). Emulator (debug, 2026-12-06, synthetic 590,000-entry list through a local server): quit with Back, same process, reopened: the lines above, no download and no memory stop in the following 50 s. Not tested on a real device.

### B-057 A stream in an unreadable format is not retried endlessly

- Expected: when the player reports that it cannot read the stream's container format (`ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED`), a live channel is tried only 3 more times (other live errors: up to 50, as before), then the next source or the message "The stream is faulty or not supported" appears.
- Marker: `if (retries < playerMaxRetries(e.errorCode, liveNow) && !isPermanentHttp(status) && !decoder) {` in `app/src/main/java/com/ipvio/stream/PlayerScreen.kt`
- Test steps: play a live channel whose address answers with data that is not a video stream: 4 lines "Playback: ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED" in about 10 s, then the message.
- Status: logic tested (`AppReopenTest`). Emulator (debug, 2026-12-06, local server answering every channel with text): 4 errors from 11:05:18 to 11:05:28, then "The stream is faulty or not supported" (shown in Dutch). Not tested on a real device.

### B-058 Back stays in the TV guide

- Expected (maintainer, 7 Dec 2026): with "TV guide" as start page and a live channel, Back in the guide goes from the shows to the channel and to the categories, and then stays in the guide (before: it closed the guide to the menu with Live TV behind it). The guide is left only with Left from its categories (to the menu). The guide's hints say so ("Back: to the channel, then the category. Left: to the menu.", bottom bar "Back  Channel, category"); with another start page they keep the old text. Back in the menu on any area except "Start" (or the first visible area when "Start" is hidden) opens the guide, also on Live TV; Back in the menu on "Start" closes the app ("Confirm exit": twice). With another start page nothing changes.
- Marker: `if (guideBackStep && GuideHomeLogic.backKeepsGuide(General.startTab, cur.live && cur.archive == null)) return@close` in `app/src/main/java/com/ipvio/stream/PlayerScreen.kt`
- Marker: `val exitTab = GuideHomeLogic.exitTab(AppSettings.menuOrder, AppSettings.menuHidden)` in `app/src/main/java/com/ipvio/stream/HomeScreen.kt`
- Marker: `backStays = GuideHomeLogic.backKeepsGuide(General.startTab, cur.live && cur.archive == null)` in `app/src/main/java/com/ipvio/stream/PlayerScreen.kt`
- Marker: `Zurück: zum Sender, dann zur Kategorie. Links: zum Menü.¦Terug: naar de zender, dan naar de categorie. Links: naar het menu.` in `app/src/main/java/com/ipvio/stream/DictGuideBack.kt`
- Test steps: start page "TV guide". In the guide press Back repeatedly: the focus goes to the channels, then the categories, and the guide stays. Left: the menu. Back in the menu (Live TV behind it): the guide opens. In the menu choose "Start", Left, Back twice: the app closes.
- Status: logic tested (`GuideHomeLogicTest`). Emulator (debug, 2026-12-07, synthetic list, remote keys): Back five times in the guide: focus on the categories, guide stays; Left: menu with "TV guide" focused; Back in the menu: the guide opened; "Start" chosen, Left, Back twice: the app closed. Once, right after loading the 590,000-entry test list, Back in the menu froze the app for 5.4 s (ANR, heap 305 of 315 MB in GC); repeated afterwards without a freeze. Not tested on a real device.
- Hints: emulator (debug, 2026-12-07, Dutch): "Terug: naar de zender, dan naar de categorie. Links: naar het menu." and "Terug  Zender, categorie" seen on screen; the hint in the guide's settings panel not opened. Translations drafted, not reviewed by a native speaker (`DictGuideBackTest`).

### B-059 One app screen at a time

- Expected: the main screen is single-task (`launchMode="singleTask"`). Opening the app again from the launcher, after the automatic start at boot, from a notification or by a reminder never stacks a second copy of the app on top of the first: the running screen comes to the front (a reminder still opens its channel). Before, the 1.5.32 log on the Streamer showed "App closed with Back" followed by three "App screen closed by the app" (three copies, each with its own screens in memory). An external player or the installer opened from the app is closed when the app is opened again from the launcher.
- Marker: `android:launchMode="singleTask"` in `app/src/main/AndroidManifest.xml`
- Test steps: start the app with `adb shell am start -n <package>/com.ipvio.stream.MainActivity`, then with the launcher intents (`-a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER`, and `LAUNCHER`): `dumpsys activity activities` shows one task with one MainActivity; the launcher starts answer "intent has been delivered to currently running top-most instance".
- Status: manifest checked by a unit test (`DictGuideBackTest.mainActivityIsSingleTask`). Emulator (debug, 2026-12-07): the steps above, task size 1. Not tested on a real device; reminders and new-episode notifications not tested.

### B-060 A reload keeps only one playlist in memory

- Expected: after a reload or a refresh of the playlist (also with the same content), only the new list stays in memory; screens, the TV guide start, cached channel groups and scroll states do not keep the titles of the previous list. Rebuildable caches (read-ahead, search index, screen caches) are freed before a reload parses. A reload that stops for memory while a list is shown keeps that list and does not ask for the languages again. Diagnostics: "Reload memory: heap X MB, used Y MB, after freeing caches Z MB, N titles shown" at the start of each reload, and "Reload stopped for memory: the new list did not fit next to the shown one; the shown list stays".
- Marker: `mutableStateOf<List<Item>>(emptyList(), referentialEqualityPolicy())` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Marker: `if (ReloadMemLogic.freeBefore(listShown)) freeForReload(c)` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Marker: `askNext = ReloadMemLogic.askAgainAfterStop(listShown, save) || askNext` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Marker: `class IdentityList<T> private constructor` in `app/src/main/java/com/ipvio/stream/IdentityList.kt`
- Marker: `lastStart = Triple(urls, liveItems, c.applicationContext)` in `app/src/main/java/com/ipvio/stream/Epg.kt`
- Marker: `RowStates.renewUnused()` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Marker: `LiveBundleLogic.clear()   // T-082` in `app/src/main/java/com/ipvio/stream/Mem.kt`
- Marker: `if (CatReloadLogic.closeOnListChange(cats != null, browse != null, cats?.area))` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Marker: `onDispose { if (Billboard.focusCo === holder[0]) Billboard.focusCo = null` in `app/src/main/java/com/ipvio/stream/Billboard.kt`
- Test steps: load a large list, open Start, Live TV and Series, reload (Settings or portal `reload`); after the load `adb shell am dumpheap` and count `Item` instances: about one list (not two). The log shows "Reload memory: …".
- Status: logic tested (`ReloadMemLogicTest`). Emulator (debug, 2026-12-07, synthetic 343,130-title list through a local server, heap 603 MB): reload on Start: 343,130 + 11,592 titles reachable (before: 684,571); reload on the Series categories page: 467,099 (the open categories page kept its snapshot of the old series until it was left). Since 2026-12-07 a Movies/Series categories page open during a reload is closed and opened again with the new list (selected category kept by name); emulator: 350,211 titles after a reload on that page. The loads finished ("Playlist load times …"); a stop for memory was not reproduced. Not tested on a real device.

### B-061 Live TV does not block the screen with a large channel list

- Expected: Live TV opens at once, also right after the start with a very large list. The genre rows of its start page and the quality bundling of all channels are computed in the background (prepared after every list change, also with "TV guide" as start page); genre rows appear when they are ready. A list of 2,000 channels or more with "bundle qualities" on shows "Grouping channels …" until its bundled list is ready (no unbundled list that jumps under the focus). Freeing caches before a reload runs off the main thread. When the screen does not answer for 2 s or more, the diagnostics log gets one line "Screen blocked X s in Class.method" (at most 6 per hour; class and method names only).
- Marker: `LiveGenre.cached(live) ?: kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { LiveGenre.split(live) }` in `app/src/main/java/com/ipvio/stream/LiveTab.kt`
- Marker: `val bigBundle = bundleOn && LiveLoadLogic.bundleInBackground(rawList.size)` in `app/src/main/java/com/ipvio/stream/LiveTab.kt`
- Marker: `fun cached(items: List<Item>): Result? = synchronized(this)` in `app/src/main/java/com/ipvio/stream/LiveBundle.kt`
- Marker: `LivePrep.prepare(liveAll)` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Marker: `UiWatch.start()` in `app/src/main/java/com/ipvio/stream/MainActivity.kt`
- Marker: `private suspend fun freeForReload(c: Context) = withContext(Dispatchers.Default)` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Test steps: load a list with tens of thousands of live channels, cold start, open Live TV at once and move with the remote keys (categories, a channel list); Settings > Diagnostics shows no "Screen blocked" line. Reload the list from Start: no "Screen blocked … SearchCache.clear".
- Status: logic tested (`LiveLoadTest`). Emulator (debug, 2026-12-07, synthetic list with 68,405 live channels, "TV guide" as start page): Live TV opened right after the start, a category opened and scrolled with remote keys, no "Screen blocked" line. Before the change in the same build, a reload logged "Screen blocked 7.0 s in SearchCache.clear" (fixed). The "Grouping channels …" state was not seen on screen ("All channels" is hidden in the test menu and the preparation was faster). Not tested on a real device.
