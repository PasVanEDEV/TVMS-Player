# Changelog

## Unreleased

## 1.5.36 (versionCode 53)
- Internal: the player's settings panels, the messages and overlays above the video and three groups of background
  effects run in their own methods, so the player screen method shrinks below the size Android compiles (release build:
  13,672 to 6,891 code units, T-085). No visible change
- Tools: `.claude/scripts/method-sizes.sh` lists the largest app methods of the release APK; `release.ps1` prints them and
  warns above 10,000 code units

## 1.5.35 (versionCode 52)
- Fixed: the app could close right after the start while the phone portal was in use ("Reading a state that was created
  after the snapshot was taken"); seen once in the emulator
- Fixed: a Movies or Series categories page that was open during a playlist reload kept the previous list in memory
  until it was left. It now opens again with the new list and keeps the selected category (B-060)

## 1.5.34 (versionCode 51)
- Fixed: after every playlist reload or refresh, the app kept the previous list in memory next to the new one (the list
  state treated an equal list as unchanged, the TV guide start, cached channel groups and screens held the old titles).
  With a large list, the next reload then stopped for memory. Now only one list stays; measured in the emulator with
  343,130 titles: 684,571 titles in memory after a reload before, 343,130 plus at most a few category rows after (B-060)
- A reload that stops for memory while a list is shown keeps that list and no longer asks for the languages again; the
  diagnostics log gets "Reload memory: …" at the start of every reload and "Reload stopped for memory: …" (B-060)
- Fixed: with a very large list, Live TV could freeze the screen for several seconds right after the start (the genre
  rows were computed on the screen's own thread when the background preparation had not finished yet). Genre rows and
  the quality bundling of all channels are now computed in the background, also with "TV guide" as start page; a big
  list shows "Grouping channels …" until it is ready (B-061)
- Fixed: freeing memory before a reload could block the screen for seconds (seen in the emulator: 7 s) (B-061)
- Diagnostics log: "Screen blocked X s in …" when the screen did not answer for 2 s or more (B-061)

## 1.5.33 (versionCode 50)
- Changed: with "TV guide" as start page, Back in the guide no longer leaves it (it stops at the categories); Left
  leads to the menu. Back in the menu on Live TV opens the guide again; the app closes with Back from "Start" (B-058)
- The guide's hints say "Back: to the channel, then the category. Left: to the menu." when the guide is the start page (B-058)
- Fixed: opening the app from another route (launcher, start at boot, notification) could stack another copy of the app
  on top of the running one; each copy kept its own screens in memory. The running app now comes to the front (B-059)

## 1.5.32 (versionCode 49)
- Fixed: opening the app again while it was still in memory downloaded and read the whole playlist a second time next
  to the one already loaded. On a large list this filled the memory ("Parse stopped for memory"), the app hung and the
  download used the provider connection during playback. The list in memory is now used; a due refresh waits for
  playback as an automatic download (B-056)
- Diagnostics log: "App closed with Back", "App screen closed by the app / by the system", "App opened again: playlist
  still in memory" and "Playlist load stopped before the end" (B-056)
- Fixed: a live channel in a format the player cannot read was retried up to 50 times; now 3 times, then the message
  "The stream is faulty or not supported" (B-057)
- README: how to manage a TV in another network through Tailscale (fixed portal code, limits, no open router port)
- README: user guide for the TV app and the management portal (first start and language question, remote, Live TV and TV guide, movies and series, organising, backup and updates, portal sections, phone remote, own API keys, troubleshooting); the links to "Your own API keys" in the docs work again

## 1.5.31 (versionCode 48)

### Removed
- The built-in WireGuard VPN (Settings > General > VPN, and "WireGuard configuration (VPN)" on the phone page). Use
  the VPN app of your provider instead (on Google TV, for example, Surfshark). A stored WireGuard configuration is
  deleted on the first start after the update. The app download is about half the size (12 MB instead of 26 MB).

### Improved
- Faster playlist reload: when the languages to load are known, the list is read while it downloads instead of
  afterwards. Only a short step remains after the download (the parse took about 40 s of a 4-minute load on the Google
  TV Streamer). After an interruption the list is read after the download as before. The diagnostics say whether the
  head start was used ("Playlist parsed during download").

### Internal
- Android Lint (release) reports 0 errors: the clock reads the language through the screen configuration; three false
  positives are suppressed with a reason.
- The playlist download code moved out of the playlist store into its own file, unchanged (preparation for reading the
  list while it downloads).
- `release.ps1`: local Windows release script (prepare, publish, dry run) with the checks of `docs/RELEASE.md`.

## 1.5.30 (versionCode 47)
- Diagnostics: "Playlist download done" says when the provider sent the list compressed ("compressed: gzip"), to see whether a slow download can get faster

## 1.5.29 (versionCode 46)
- Diagnostics: "Playlist load times" lists the time of each loading step (download, checks, language count, language question, reading, saving), also for a failed load, and "Playlist download interrupted" says why a download started again (error kind and MB received); numbers only, to find out where loading a large playlist spends its time

## 1.5.28 (versionCode 45)
- Diagnostics: the report (TV and portal) shows "Last memory stop" with the memory numbers, also after the app was closed, and the Java heap and list budget next to "Memory"; the content mode labels ("Live TV only" etc.) are translated in Dutch, Croatian and Serbian, and Portuguese no longer shows Spanish (B-053)
- Large playlists: the language question no longer lets through a selection that cannot fit ("Too large for this device. Choose fewer languages or "Live TV only"."); "Live TV only" loads the chosen languages without movies and series; on a new install or after "Reset all" the question comes first instead of the message "The selected content is too large for this device's memory"; after such a stop the app frees its caches so a smaller choice works at once (B-052)

## 1.5.27 (versionCode 44)
- Diagnostics: when a playlist is too big for the device's memory, the log names the memory limit, the use, the list budget and the number of hidden languages (numbers only), so "too big" reports can be traced
- Portal: "Use", "Remove" and "Reload playlist" did nothing while the TV was loading a playlist, but the portal still said it worked. It now says "The TV is loading a playlist. Try again in a moment." (also on the old phone page) (B-050)
- Menu: the "Phone search" entry was cut off in longer translations ("Zoeken met je"); it now uses two lines (B-051)
- Menu: after "Reset all" (and on a new install) "TV guide" was missing from the menu on the left although it is the default start page. It is now shown by default; a menu you arranged yourself keeps its choice (B-049)
- Portal channels: Live TV categories hidden under Categories no longer appear on the Channels page (category picker, search, "Without TV guide", edited channels) (B-048)
- Portal categories: "Select all (N)" and "Deselect all" above the list of Live TV, Movies and Series (all categories, or the search hits). Hiding or showing most of a large area is now one request instead of many pieces, so thousands of categories change at once (B-047)
- Portal: a playlist added while the TV was loading another one (for example the background refresh of a large list after start) was dropped without a message. It now waits and loads as soon as the running load ends; several playlists load one after another. The Playlists page shows "Loading on the TV", "Waiting until the current load is finished" and at the end "Added" or "Not added" with the reason (B-046)

## 1.5.26 (versionCode 43)
- Language filter: Irish categories of providers that tag Ireland and Iran both as "IR" ("IR| IRELAND", "IR| SETANTA PPV", "IR| LOI PPV" …) were hidden as Persian, and "24/7 SCI-FI" as Finnish (the "FI" in "SCI-FI"). "IR" now needs a deciding word or Persian script, and a hyphenated word is not a language tag. A stored playlist is read again once at the first start after the update, so no refresh is needed (B-044)
- Live TV: right after the app started it could say "No channels" (with a hint about the content mode) for a few seconds although the playlist has live channels; it now shows the loading screen until the channels are there. The "Home" row no longer shows "0" (B-045)

## 1.5.25 (versionCode 42)
- Archive shows: the digit keys (0-9) and tapping the time bar use the show's length from the TV guide and stop at what is recorded; before, a wrong duration from the server could jump past the end (B-043)
- Archive of a show still on air: when the provider did not answer the archive list in time, every further retry failed at once ("Connection lost"); a failed request now cleans up so the next try works (B-042)
- TV guide: when it opened on a remembered category far down the list (since 1.5.21), Back and Left did nothing, so the menu (Settings, playlists) could not be reached from the guide. The category list now opens on that category, and Back scrolls to it if needed (B-040)

## 1.5.24 (versionCode 41)
- Archive shows: the time bar and "Ends at" use the length from the TV guide instead of the duration the server reports (which could show "-26:29:51"); seeking stops at what is recorded (B-043)
- "From the beginning" on a show still on air: at the end of the part recorded so far the player asks the archive again and plays on, instead of jumping to live; within two minutes of live it goes live as before (B-043)
- Archive of a show still on air: the minute that is being recorded is left out of the archive list (the provider refused it, which ended playback with "not available in the archive"); the archive list may take up to 45 s, and the stall check waits for the first picture (B-043)

## 1.5.23 (versionCode 40)
- Archive of a show that is still on air ("From the beginning" in the TV guide and in the player): no longer stalls with a spinner after a few seconds on Xtream servers whose fresh archive is pieced together. Such a show now plays as HLS with the pieces marked; where the provider's archive is missing parts, playback jumps over them (B-042)

## 1.5.22 (versionCode 39)
- TV guide: OK on a running show of a channel with archive now offers "Watch live" or "From the beginning" (the show from its start, from the provider's archive). Channels without archive switch to live at once, as before (B-041)
- TV guide: the chosen category is now also kept after a restart of the app, per profile (B-040)

## 1.5.21 (versionCode 38)
- TV guide: the category chosen on the left (for example a provider group) stays selected when the guide opens again: after picking a channel and pressing Back, and when the guide is opened again from the menu. Before, it fell back to "All channels" or "Current list" (B-040)

## 1.5.20 (versionCode 37)
- Management portal: the TV's management buttons are now in Settings too (B-039): API keys (typed or pasted, checked; a stored key is never shown), storage (cache sizes, clear history), diagnostics report and "Reload playlist", Trakt "Sync now" and "Disconnect Trakt", "Check for updates now", profiles (switch, rename, delete, add, PIN), parental PIN (add, change, remove; needs the current PIN) and "Reset all" (asks twice); the subtitle style is a settings section. "More options" now also offers backup download and restore
- Settings > Diagnostics: "Copy report" and the report on the phone are now in the app's language (labels and values were copied in German); the screen density is translated too; "Screen kept on" no longer shows "onon (playlist)" or "onoff" (B-020)

## 1.5.19 (versionCode 36)
- Playlist downloads note what started them in the diagnostics log; on a one-connection subscription an automatic download waits until playback stops, and one that runs pauses when playback starts and continues afterwards (B-038)

## 1.5.18 (versionCode 35)
- Live TV switched off in the menu now means Live TV never opens: every way to it opens the TV guide (B-037)
- With the TV guide as start page, Back at the end of the guide leads to the menu on the left with the focus on "TV guide"; Back there closes the app (B-037, replaces the exit from the guide of 1.5.15)
- Dutch names and descriptions for the home rows and Boomer rows (Settings > Customize home, Boomer mode, portal); before they showed in English

## 1.5.17 (versionCode 34)
- Management portal: every plain TV setting is now in Settings, in foldable sections (B-036): language & region, view, design and color, more player, sound, live TV, playlist, profile, Sports Hub, Boomer Mode and update settings, plus the order of the main menu and of the home rows (up/down, show/hide). Parental PIN, API keys, "Reset all", Trakt sign-in and profile management stay on the TV on purpose
- "As before (per tab)" (default sort) was shown in German in every language; now translated

## 1.5.16 (versionCode 33)
- Faster navigation on the Google TV Streamer (B-035): the Live TV background is drawn in one pass instead of five, shorter fades (none while a key is held), held Up/Down steps faster on devices with more than 3 GB memory, no hidden window background below the app, the background detection badge refreshes once a second

## 1.5.15 (versionCode 32)
- "TV guide" is now the default start page (new installs, profiles that never chose one, after "Reset") (B-034)
- With the TV guide as start page Back never leads to Live TV: Back in the menu (also on Live TV) opens the guide, and Back through the guide stays in it until the app closes (with "Confirm exit": press twice); Left from the guide's categories opens the menu on the left (B-034)
- New logo: app icon, Google TV banner, the mark in the app and the README logo

## 1.5.14 (versionCode 31)
- With "TV guide" as start page, the guide is the home screen (B-034): Back while watching a live channel opens the guide again, Back in the menu and the Home button lead to the guide; Back through the guide then closes it to Live TV

## 1.5.13 (versionCode 30)
- Movies/Series > Categories: the poster grid on the right shows only the newest titles of a category; it now ends with a "Show all" tile with the number of titles that opens the whole category (B-033)
- Settings > General > "Start page" (and the portal): "TV guide" can be chosen (B-032). The app then opens the TV guide on the last watched channel right after the start; Back leads to Live TV

## 1.5.12 (versionCode 29)
- Main menu on the left: the entry "EPG" is now called "TV guide" (Dutch "TV-gids"), the same name as in the Live TV menu
- Settings > Menu: "Home" can now be hidden as well (B-031). The first visible entry then takes its place: start page, the Home button of the remote, Back in the menu and closing the app. "Settings" always stays visible

## 1.5.11 (versionCode 28)
- Settings > Diagnostics > Log now also lists when a playlist download starts (and whether something plays at that moment), when it is done (size in MB) and when a stream starts. A playlist download is a second connection to the provider; with a subscription that allows one connection this may cause "Connection lost – retrying" during playback. The log is meant to confirm that
- versionCode 27 was used for a test build on the maintainer's TV, so this release uses 28
- Filling in the countries of movies and series (for the country filters) now runs silently in the background: the badge "Adding countries" at the top right no longer shows. On a large library this pass takes days, because it pauses while something plays or the list scrolls, so the badge was on screen almost all the time. The badge still shows while genres are detected (B-030)
- Fix: an app update needed two presses on "Update now". After an update the system installer leaves an empty screen behind; the next update was sent to that screen, which closed at once without asking. The app now always opens a new installer screen. Tested on the Google TV Streamer: one press, update installed

## 1.5.10 (versionCode 26)
- Live TV: "Home" can now be hidden too (Settings > Live TV & guide > "Live TV menu entries", now 8 entries, and in the portal). With "Home" hidden, Live TV opens on "All channels"; if that is hidden too, on the first category (B-029)
- Live TV: Back from a channel that was started outside a Live TV category (start screen, "Play last channel on start", the "Home" row of Live TV) now opens "All channels" with that channel selected, instead of "Home". A channel started from a category still returns to that category (B-029). Tested in the emulator

## 1.5.9 (versionCode 25)
- Live TV: the fixed menu entries "TV guide", "Search channels", "Multi view", "Favorites", "Recordings", "New channel list" and "All channels" can be hidden under Settings > Live TV & guide > "Live TV menu entries" (one list with a tick per entry) and in the portal under Settings > "Live TV menu entries". Only the row leaves the menu on the left; favourites, recordings and the guide keep working. When the last chosen entry is hidden, Live TV opens on "Home". Stored per profile in `ipvio_livetv` (key `menu_hide`, in backups); default: everything shown (B-029). Tested in the emulator with the real playlist (TV settings and menu); the portal page not tested

## 1.5.8 (versionCode 24)
- Fix: the subscription warning (B-026) no longer opens over a running stream (for example with "Play last channel on start"); it waits until nothing plays
- Fix: "Check for updates automatically" said "once a day"; it checks at every start of the app, at most every 10 minutes (text corrected in all languages)
- Bug check before 1.5.8: Android Lint shows only the 7 known errors (no new ones); 11,000 random remote key presses in the emulator (arrows, OK, Back, Home) caused no crash and no hang
- Portal: new page "Settings" with the app's settings, the same rows as on the TV and changed at once: General (start page, play last channel or resume last title on start, movies and series straight to categories, confirm exit, keep the screen awake, device performance, trailers), Player (skip step, aspect ratio, control bar, stream info, end time, intro and next episode, buffer, frame rate, clock), Sound & subtitles (audio tracks, subtitles, language, CC), Live TV (genre categories, bundle qualities, row size), app language (including "Automatic"), parental controls (hiding adult content; showing it again asks for the PIN) and the own XMLTV address of the TV guide ("Save & load", "Reload") (B-028). Tested in the emulator: changes appeared on the TV's settings pages

## 1.5.7 (versionCode 23)
- Portal, Channels: choose the TV guide channel of a live channel by hand ("TV guide": search the loaded guide by name, with what is on now; "Automatic" undoes it) and give a channel an own logo ("Logo": picture address with preview; "Provider's logo" undoes it). New filter "Without TV guide" lists the channels without programme. Logos replace the provider's everywhere on the TV; guide links win over the automatic match and keep working after renaming. Stored per profile in `tvms_chlinks` (in backups). Guide search ignores the country prefix and quality labels ("NL| NPO 1 LQ" finds "NPO 1") (B-027). Tested in the emulator with a real guide (5,305 guide channels)

## 1.5.6 (versionCode 22)
- Subscription end: for an Xtream playlist the app asks the provider at most every 12 hours for the end of the subscription and the allowed connections (stored in `tvms_account`, not in backups). From 7 days before the end, and after it ended, a message on the TV says so, once a day ("Subscription ends soon" / "Subscription has ended"). The portal shows the end per playlist (B-026)
- Connection limit: with a subscription that allows one connection, "Multi view" and the player's "Extra picture" first explain why extra pictures stay black ("Cancel" / "Open anyway"); a failed extra picture says the subscription allows only one connection (B-026)
- Updates: a custom update address that does not give an update file (for example the APK link itself) no longer blocks updates: the app uses the built-in address and says so under Settings > About > App update; an APK link is cleared (B-026)
- Tested in the Google TV emulator with a real account (end in 4 days, 1 connection). Not tested on a real device
- Speed: genre recognition (TMDB look-ups in the background) now also waits while the remote is in use, so lists scroll smoothly on TV boxes while it runs; it already waited during playback
- Fix: after renaming or hiding a channel, the Live TV info panel showed the old name until the focus moved (B-023)
- Fix: in the new connection dialog the first Right press on the remote was undone by a late focus request
- Repository renamed to `PasVanEDEV/TVMS-Player`; the APK is now `TVMS-Player.apk`. Old addresses redirect, so installed versions keep finding updates; the update check still accepts the old APK name
- Internal (refactoring, no behaviour change): `SettingsHub.kt` split into four files (U-4a); `Round17Logic.kt` split into `TechText.kt`, `UpdateLogic.kt`, `BufferLogic.kt` and the `Round*Test` files renamed (U-3b); 31 unused functions and constants removed (among them an unused once-a-day update check, sublist import/export, playlist CSV export and two old sports UI widgets). README rewritten
- Internal: all references to the original project were removed from the docs, build names and the repository description (`settings.gradle.kts`: "TVMS Player"; CI artifact `tvms-player-debug`); the README keeps the origin notice that GPL-3.0 requires. Lint error `RememberReturnType` in `LiveTab.kt` fixed

## 1.5.5 (versionCode 21)
- Languages: a playlist now loads only English and Dutch titles by default (plus titles without a language tag, and the adult bucket, which stays with parental control). Applied once: on the first load, or on the next start for a playlist that is already stored, also when "all languages" was chosen before. Change it under Settings > Genres & categories > "Content languages". A playlist without English or Dutch titles still loads everything. The language question of very large playlists preselects English and Dutch (B-025). Tested in the emulator: 54,775 → 24,423 channels
- Management portal in the browser (laptop or phone): the phone card on the TV ("Manage with your phone or laptop") now opens one page with Playlists, Categories, Channels, Favourites and Portal. New: hide or show many categories or channels at once, "Only show these countries" + "Hide the rest", drag categories and favourite channels into a new order, "Test first" / "Check account" (account status, end date and allowed connections, checked from the TV), a star per channel for favourites. The old phone page stays under "Remote" (`/r`), the old playlist page under "More options" (`/add`) (B-024)
- Portal: a Live TV category hidden from the portal or the phone page now leaves All channels, the genre rows and search as well (ignore filter `g:LIVE|…`, like Settings > Genres & categories); before, it only left the category list. Hidden categories stay listed on the portal so they can be shown again; adult categories stay out of the portal while the parental filter is on (also for the channel list of B-023, which listed them before)
- Portal setting "Reachable while the app is open" (off by default): the portal starts with the app and keeps one 6-digit code. Works while TVMS Player is on screen; Android pauses apps in the background. The code is stored in `tvms_portal` and is not part of backups
- Tested in the Google TV emulator with a real playlist of 54,775 channels and 837 categories. Not tested on a real device

## 1.5.4 (versionCode 20)
- Live TV: hide and rename single channels. Long OK on a channel > "Rename channel …" / "Hide channel"; bring them back under Settings > Genres & categories > "Hidden channels". The phone page has "Hide and rename channels" and a "Channels" button per Live TV category. Renamed channels keep their TV guide; both are kept in backups (B-023). Tested in the emulator only
- Internal: the GitHub "Release" workflow no longer runs on every push to main (it failed because releases are published from the maintainer's machine and no signing secrets are on GitHub); it can be started by hand and checks this fork's own signing certificate

## 1.5.3 (versionCode 19)
- The app is now called "TVMS Player" (matches the logo); application ID, repository and download link stay the same, so 1.5.2 updates in place

## 1.5.2 fork (TVMS)
- Fork: new TVMS logo for the app icon, the Google TV banner and the mark in the app; every visible "IPVIO" text is now "TVMS" / "TVMS Streamer" (also in all languages, user agents and the phone pages). Internal file and storage names (`ipvio_*`) are unchanged so backups and settings keep working
- Fork: the donation page (Settings > Donate, PayPal and Ko-Fi links of the upstream developer) and `.github/FUNDING.yml` are removed; Trakt sign-in uses this fork's own callback page (`site/trakt-callback/`)
- Fork: the app is now called "TVMS Streamer" (debug build "TVMS Streamer Dev"), application ID `com.pasvanedev.tvmsstreamer`, and the in-app update check looks at the releases of `PasVanEDEV/TVMS-Player` instead of the upstream project. It installs next to the official TVMS Player app and does not share its data
- VPN: WireGuard tunnel library 1.0.20230706 -> 1.0.20260102; its native libraries are now 16 KB aligned, so the VPN can load on devices with 16 KB memory pages. Not device tested yet
- Internal: the invisible byte-order-mark characters in `ListImport.kt` and `XtreamLogic.kt` are written as the escape `\uFEFF` (same behaviour, clears 3 lint errors)
- Text fields: a tap or mouse click on the text now starts editing (before, only the edge of the field reacted), and a field that was left no longer keeps its green border (B-022). Tested in the emulator only
- Multi view: an empty tile can now be filled with long OK; before, picking a channel for a tile beyond the filled ones did nothing (B-021). Not device tested yet

## 1.5.2 (versionCode 18)
- Profiles: "Add profile" asks for an optional 4-digit PIN (entered twice). A profile with a PIN is locked: its PIN is asked when it is opened, and adult content is hidden there (B-018, T-078). Not device tested yet
- Sports Hub: the games of each league appear as soon as that league answers, instead of waiting for all leagues (B-017, T-077). Not device tested yet
- Live TV: genre rows (Sport, Movies, Documentaries, Kids, News, Music) can be moved up and down like the provider categories; the default order is unchanged (B-015, T-077). Not device tested yet
- Playlist lists opened from the top bar (Home, Movies, Series) close with Left or Right as well as Back (B-016). Not device tested yet
- Settings: the page moves only when a control is cut off; Down at the last control goes to the Back arrow next to the title (B-014). Not device tested yet
- Search: Up on the number row goes to the first recent search; search results show no "Movie"/"Series" word on the covers (B-013). Not device tested yet
- Movies: the same film from several provider entries (e.g. German and English title) is shown once in a category grid and in "Top rated" when the provider sends its TMDB id (or the title is already in the metadata cache). The playlist cache is rewritten once in the new format (version 7); the old cache still loads. Series not yet. Not device tested yet (B-012, T-076)
- Live TV categories: Up on the first category goes to the last one, and Down on the last goes to the first (before, Up did nothing and Down did not wrap). Same as the channel list. Not device tested yet (B-003)
- Movies and Series: Left from the titles grid goes back to the category you came from, not to a neighbouring category (regression fixed; same as Live TV). Not device tested yet (B-001)
- Trakt: new setting "Automatically sync" in the Trakt panel: at every app start, every 6 hours (the default, as before), every 12 hours, daily, weekly, or only when you tap "Sync now". The check runs when the app starts; if the app is not opened, nothing is read (T-075). Not device tested yet
- Sports Hub settings: "Live results" was listed twice; now once
- Trakt sign-in on the phone: the Trakt login opens in its own tab, so the code page stays open for the paste (the sign-in no longer fails with "not accepted" when the login ran in the same tab)
- Search placeholder is the short "Search..." (translated in each language)
- Search: picking a recent search keeps the focus in the search screen (it no longer jumps to the sidebar); on an empty category, Down from the category tiles reaches "Show all hits"
- Movie and series covers and hero: the kind word is gone, only the picture quality (FHD, 2K, SD) stays above the title, and nothing is shown when the quality is unknown
- Top rated: each TMDB title is shown once, the best-rated copy (T-073). Titles without a TMDB match are unchanged
- Focus scrolling: the focused row stays in the middle of the screen while you move through a list; at the start or end of a list the scroll stops and the focus moves to the edge (T-074). Not device tested yet
- New setting Settings > General > "Device performance" (T-070): "Automatic" (default) looks as before and on devices with little memory only starts invisible background work later; "Weak device" switches off animations, the background picture behind the home rows, the running slideshow bar, the poster preview and the focus shadow, uses smaller card images and builds the search index only when the search opens; "Strong device" switches everything on, also with little memory. The player buffer is not affected. Translations are drafts. Not measured, not device tested yet
- Speed (T-069): typing in the search no longer stalls with large playlists. The search for running shows ran over every channel and its TV guide on the main thread after each typing pause; it now runs in the background, and opening the search no longer builds a table of the whole playlist first. Not measured, not device tested yet
- Speed (T-069): Live TV, its start view, the player's channel list (Left), movie and series lists and category pages open without repeating work done on the last visit. Live TV with a playlist filter or private categories no longer recomputes its genre rows each time it opens. The "Language" filter of a title list is counted in the background. Not measured, not device tested yet
- Speed (T-069d): screen changes and focus steps are quicker. A new screen fades in for 160 ms with "Animations" set to "Normal" (before 380 ms) and 110 ms with "Subtle" (before 220 ms); scrolling to the focused element takes 200 to 260 ms (before 280 to 380 ms). After a menu switch or Back, the focus lands on its element as soon as the screen is laid out instead of after a fixed wait. In Live TV the channel list and the info follow the focus sooner. Not measured, not device tested yet
- Player (T-069e): the picture starts sooner after Play and when changing channels: playback begins with 1 to 1.5 s in the buffer (before 1.5 to 2.5 s). With "Buffer (for slow internet)" set to "Automatic", a larger buffer learned after stutter now steps down again after 5 playbacks of at least 2 minutes without stutter; before, it stayed for good and every start waited 2 or 4 s longer. Not measured, not device tested yet
- Speed (T-069b): Back from a detail or person page shows the home screen at once (Home, Movies, Series, Favorites, My list): it stays in memory under the page instead of being built again, with the same rows, scroll position and focused title, and without the fade-in. When memory is short it is built again as before. After the player, a title list or the search, the tile images and the "Because you watched" row are there at once instead of appearing late. Not measured, not device tested yet
- Speed (T-069c): pressing Play on a movie no longer compares every title of the playlist to find the other qualities of the same movie; a small index built in the background gives the same sources. Not measured, not device tested yet
- Start (T-069): the search index is built 3 seconds after the list is shown, so the home rows and the first scrolling get the processor first, and more settings files are read in parallel at start. Not measured, not device tested yet
- Detail page: the trailer plays behind the header after 2 seconds, like Prime Video ("Play trailers automatically", Settings > General, on by default). With a remote it runs while the top buttons have focus, on a touch screen while the header is on screen; moving down, starting playback or leaving the app stops it. Tested on a phone, a Fire TV Stick and an NVIDIA Shield
- Home screen: "Trailer on the home screen" (off by default): the trailer of the selected title plays behind the big picture
- Trailers: TMDB's trailer in the app language is chosen first, then English, then any; the player shows its interface in the app language and switches on subtitles (app language preferred) when the trailer is in another language
- Why the trailer works now on TV devices (T-032): inside Compose the YouTube WebView plays sound but shows a black picture on Fire TV and Shield (decoding runs, the frames never reach the screen; translucent windows and forced H.264 did not help). A plain Android WebView placed in the activity's content frame under the Compose view shows the picture on all three devices. While it plays, the app's backgrounds leave a hole at its place (`TrailerHole`, `holeBackground`), so the page's gradients, text and buttons stay on top. The WebView is taller than the visible place, so YouTube's title bar, logo and "More videos" stay hidden
- Polish: every dictionary text now has a Polish translation (178 texts of 1.4.8 – 1.5.1 that showed in English, among them private categories, playlist editing, Sports Hub, DNS, VPN, downloads, search, people, multi view, Trakt, player buttons and "What's new"), and "Import & Trakt" replaces the old "Import lists" title
- Phone pages and a few settings texts ("Default sorting", the sorting hint, "Titles", "Start") had no dictionary row, so every language except German showed English or German there. They now have one (English, Polish; the other languages fall back to English as before)
- Sound levelling: its texts (T-028) were never loaded into the dictionary and showed in German in every language. Now English, the other dictionary languages, Dutch and Polish show
- Movies: the message about the limit for automatic genres stayed German in every language when the library size was shown with a space as thousands separator. Fixed

## 1.5.1 (versionCode 17)
- "What's new" after the update: Trakt first, then the most important changes and fixes of 1.5.0 and 1.5.1 (1.5.0 had no notes)
- Release build: the Trakt client ID (repository secret TRAKT_CLIENT_ID) is passed to the build, and the release stops if it is missing, so no version goes out with a "Connect Trakt" that cannot start
- Trakt sync (T-031 steps 4 and 5, read only): after "Connect Trakt", at app start (at most every 6 hours) and with "Sync now", the app reads your watched movies and episodes and your watchlist from Trakt. Watched titles in your playlist get their check mark (only added: progress you already have is never changed, and no other title is pushed out of the progress store); history and watchlist appear as the categories "Trakt · Watched" and "Trakt · Watchlist" in Movies and Series. Nothing is written to your Trakt account. "Disconnect Trakt" ends the sign-in and removes the two categories; check marks stay. Not device tested yet
- Trakt sign-in: the code exchange now sends JSON, as the Trakt clients do, and the access token is renewed automatically when it expires
- Player: new option "Tunneled playback (Live TV)" (Settings > Player > Source & quality, off by default). It lets picture and sound run through one hardware path of the device, which can help on channels where the picture stutters while the sound plays normally. It only works if the device supports it; if the picture stays black or the sound is out of sync, switch it off (#146, T-066). Not measured, not device tested yet
- Series: new option Settings > Playlists > Series > "Combine seasons" (off by default). For Xtream providers that list every season as its own series ("Show S01", "Show S02"), the seasons appear as one series. The history and "My list" entries of those series start again while the option is on; the old ones come back when you switch it off (#151, T-065). Not device tested yet
- Live TV: new switch "Genre categories in Live TV" (Settings > Live TV). Off = the provider's own categories follow "All channels" and the automatic Sport, Movies, Documentaries, Kids, News and Music rows are gone. On by default, as before (#96, T-063). Not device tested yet
- Playlists (M3U): categories written as `tvg-group`, in other letter case, with single quotes or on a `#EXTGRP:` line are now found; before, such channels all landed in "Other" (#145, T-064; cause not confirmed). Not device tested yet
- Live TV player: fewer buttons. "Channel list" and "TV guide" are no longer buttons (Left opens the channel list, Right opens the TV guide, as before). Aspect ratio, second picture and "Open externally" are not shown by default; they stay in the player menu "Settings" (T-062). Not device tested yet
- Live TV player: on channels with an archive (catch-up) there is a rewind button that goes back by the seek step from Settings; with the local buffer there are rewind and forward buttons (T-062). Not device tested yet
- Settings > Live TV > Player buttons: choose which buttons the Live TV player shows and in which order (T-062). Not device tested yet
- Search: with the filter "Persons" (or when only people match), Down now reaches the people results. Before, the focus got stuck and you had to switch to "All" first (T-061). Not device tested yet
- Player: MKV files without a seek index can be skipped and resumed again; before, skip, number-key jump and "Resume" restarted the movie at 0:00. Files with an index and other formats are not touched (#10, T-060, taken over from the closed pull request #40). Not device tested yet
- Player on phones and tablets: tapping or dragging on the timeline jumps to that position (#25, T-060). Not device tested yet
- Movies and Series: when you open an automatic genre category, the Genre filter now shows that genre instead of "All". Picking another genre in the filter still narrows the opened list. Switching to another category through the filter is not done yet (#27, T-059). Not device tested yet
- Movies and Series start view: the row "Recently added" now shows the same titles in the same order as the "Recently added" page. Before, it took the last entries of the playlist, which differs when the provider does not list titles by date (#125, T-058). Not device tested yet
- Sports alerts: the delay can be set up to 120 s (before: 60 s), so an alert does not spoil a goal on a stream that runs behind (#130, T-057). The switch to turn alerts off is Settings > Sports Hub. Not device tested yet
- Playlists: the app no longer creates a new secure key when the old one cannot be read for a moment (seen on some boxes after a restart). Before, this could make saved logins unreadable for good, so a playlist seemed to vanish (#112, T-056). Cause not confirmed on a device. If a saved playlist still cannot be read, the empty home screen now says so and asks you to add it again. Not device tested yet
- Live TV on phones: tapping a category or "Search channels" now opens it. Before, a tap did nothing without a remote (#152, T-055). Not device tested yet
- Playlists: switching "Movies & series" back on in a playlist's content mode now brings them back even while the list is being loaded; before, the change was dropped until the next reload. Not device tested yet
- Phone page: the import section is titled "Import & Trakt" (was "Import lists"). Arabic, Dutch and Polish show the English title until they are translated.
- Settings: "Import lists" is renamed "Import & Trakt" (Arabic, Dutch and Polish still show the old translation until they are updated). Not device tested
- Settings > Import & Trakt: the Trakt sign-in has its own button "Connect Trakt", next to "Start import over Wi-Fi". It opens the phone sign-in page (/trakt) with a QR code and the same code. Shows whether the TV is connected to Trakt. Texts in English for now. Not device tested
- Trakt (T-031, step 3): phone page at /trakt (4-digit code, link to Trakt, paste "code|state"); the TV checks the state and exchanges the code. Phone page texts are English only for now. No entry point on the TV yet. Not device tested
- Trakt (T-031, step 2): code-to-token exchange (PKCE, no client secret) and encrypted token storage without a plain-text fallback. Not wired to a screen yet. Not device tested
- Trakt (T-031, step 1): build field for the Trakt API client ID (`secrets.properties` or environment variable), pure login logic (`TraktLogic`) with JVM tests. No login screen and no sync yet. Not device tested

## 1.5.0 (versionCode 16)
- Lists import: Trakt export files (JSON) can no longer be imported; Letterboxd and MyAnimeList stay. Lists imported from Trakt before stay visible
- Live TV: the remote's channel keys P+ and P- switch to the next and the previous channel in the player (the "Up goes to the next channel" setting only affects Up and Down). Not device tested yet
- Sound: new "Sound levelling" in Settings > Audio & subtitles, off by default. Live channels are mixed to broadcast loudness (about −23 LUFS) and sounded 7–9 dB quieter than YouTube or Netflix; "Default" raises them to about −16 LUFS with a limiter (no clipping), evens out loud and quiet parts and lifts dialogue a little. Modes: Off, Standard, Clear speech, Night mode, Custom (maximum boost, levelling strength, dialogue lift). Off is bit-identical to before; passthrough to a receiver is not processed (T-028)
- Phone page: "Upload" for a playlist file, a list or a VPN configuration did nothing. The page script missed a closing brace, so the upload function was never defined. A rejected upload (wrong code) now shows the reply instead of a bare "Error"
- Playlists: the "Edit" window never gets taller than the screen; "Apply" and "Cancel" stay visible on a phone in landscape and on a 1080p TV. Not device tested on a TV yet
- Load errors: an unexpected error names the place in the app (file and line), so a screenshot is enough for a bug report
- Fix: many series were missing on Xtream and Stalker playlists. Series with the same name were merged into one: the same series in two categories (for example a German and an English category), "The Office (US)" and "(UK)", or two series of different years. Each is its own series now and appears in its own category. A series you watched before keeps its progress and its place in My list. Plain M3U lists are unchanged (T-067). Not device tested yet
- Fix: Xtream playlists whose M3U link delivers only part of the movies or series are now loaded completely through the provider's API (before, only when the link had no movie or series at all). Press "Reload" on the playlist once (T-067). Not device tested yet
- TV guide: channels without a guide ID, or with an ID that differs only slightly from the guide's, now get their programme by a similar ID or by the channel name. Names used by several channels in the guide are only matched when the language fits (T-067). Not device tested yet
- Settings > Diagnostics > Log: after loading a playlist, one line shows how many entries the provider's list has and how many were left out, and why (divider lines, language filter, content mode, parental control, ignored categories, broken titles) (T-067). Not device tested yet
- Switching playlists: when there is enough memory, the current screen stays and the list changes in place, instead of showing the loading screen (T-068). Not device tested yet
- Faster reading of large playlists (about 30 % in a test on a computer, not measured on a TV device) (T-068)

## 1.4.9
- Series: "Download season" is shown on every series, also before the first play (before, it was only shown after a series had been started). Not device tested yet
- Series: "Pick episodes" opens the episode list of the shown season with a check box per episode. The checked episodes are queued together, with one notice about the provider terms before the first download. Not device tested yet
- Series with several seasons: one "Watched" button opens a choice, "this season" or "whole series". Series with one season keep the single season button. Not device tested yet
- Downloads: one short message when episodes are queued (not one pop-up per episode); a single episode started with the menu key shows its own short message. Not device tested yet
- Downloads tab: the content keeps a distance from the sidebar. Not device tested yet
- Known limit: a provider whose stream server presents a certificate for another host name makes the download fail at once. The app does not skip the certificate check.
- Live TV: new setting "Up goes to the next channel" (Settings > Live TV, Channel keys). Off by default: Up = previous channel, Down = next channel, as before. Not device tested yet
- Live TV: the player now stops the sound when it closes or the second picture is closed, before it releases the player (T-051, analysis only, cause not confirmed). Not device tested yet
- Live TV: when zapping, only one channel buffer is filled at a time, and the cache folder is no longer deleted on the UI thread for every channel change (T-054; freeze not reproduced, cause not confirmed). Not device tested yet
- Home: "Because you watched" shows once 2 similar titles are in your playlist (was 4) (T-053). Not device tested yet
- Sports Hub: Back from a channel started in the hub returns to the hub (same tab and page), not to the Live TV channel list. Not device tested yet
- Sports Hub, "Channels" tab, tidier: date stepper and one "Settings" button (notifications, delay, live results) instead of eleven buttons; the mini score settings are settings rows (window, position, size, display, game clock); leagues and teams show a check or star icon instead of a text symbol. Not device tested yet
- Sports Hub, fewer buttons: the tabs have icons; "Live" has one row with a "Sport" button, a "Competition" button (each opens a list) and a star for favorites only, instead of two rows of pills; the schedule shows the date and the "Sport" button; the score overlay is a small icon at the end of the tab row. Not device tested yet
- Playlist menu (Live TV, Movies, Series): every playlist can be unticked, also the last one. "All playlists" pressed while all are ticked unticks all, so you can then tick only the one you want. With no playlist ticked the section shows nothing and the button reads "No playlist". Not device tested yet
- Sports Hub, tidier: the schedule has one row for date and sport instead of two (previous day, the chosen day as text, next day, "Today" only on other days), the sport filter shows only sports with games, and "Score overlay" moved from the front of the tab row to its end. Not device tested yet
- Sports Hub: OK on a running game with a matching channel starts the channel (Live, Schedule and the live cards of the Overview); every other game opens its Match Center. Before, every game opened the Match Center. Not device tested yet
- Settings > Genres & categories > "Reset this page" now switches everything on again: ignored groups, categories hidden in the categories view and every content language (the playlist is read again). Before, only the ignored groups were cleared. Private categories stay private. Not device tested yet
- Header (Movies, Series, home): Left on the search field goes into the sidebar (before, the focus jumped to the profile circle on the right). A long playlist name no longer squeezes the profile circle: the playlist button is at most 280 design pixels wide, and the tabs on the left give way first. Not device tested yet
- Settings > Playlists: each playlist shows its type (Xtream, M3U or Stalker) and its content mode when it is not "Live TV + movies & series". A playlist set to "Live TV only" or "Movies & series only" gets a "Show all content" button that sets it back and reloads it. Settings > Diagnostics > Log now says how movies and series were loaded (list with or without them, provider's API used or failed). Not device tested yet
- Search: the keyboard sits at the bottom of the left panel; a focused card brings its whole row into view, so the row heading with "Show all" is no longer hidden under the category tiles. Not device tested yet
- Fix (test build 23 Nov): Movies and Series missing on an Xtream playlist. Some providers send only live channels through their M3U link, while their API has movies and series. When the downloaded list has no movie or series but the provider lists movie or series categories, the app now loads the whole list through the API. If that fails, the live channels are kept. Press "Reload" on the playlist once to get the movies and series. Not device tested yet
- Fix (test build 23 Nov): the "Playlist" menu in Live TV, Movies and Series. Ticking a playlist that is not loaded now loads it next to the main list (before, it replaced the main list). "All playlists" ticks and loads every playlist that fits the section. The menu gets the focus when it opens, so the remote can use it, and in Movies and Series it opens below its button. A device without enough memory shows a notice in the menu instead of loading more. Not device tested yet
- Fix (test build 23 Nov): the playlist edit window gets the focus when it opens, and scrolls at once instead of trailing behind the cursor. "Shown additionally" can be switched on again there. Not device tested yet
- Search screen (TV): layout rebuilt from the maintainer's sketch (1920 x 1080). Left panel with its own background: heading, search field, hit count, up to four suggestion rows with a category badge (or the last searches as chips with "Clear history"), and the keyboard in the sketch's layout (QWERTY in every language, backspace at the end of the "a" row, "Clear all" key). Right side: kind badge, large title, details, description, "Details" and "Watchlist" buttons, category tiles (the selected one filled light), rows with a count and "Show all" on the right, and a dashed notice when a category has no hits. All sizes follow the sketch's proportions on every screen width. As decided before, there is no "Watch" button, no "Best match" label and no magnifier icon; "People" stays as the sixth tile. The keyboards of the TV guide and channel searches are unchanged. Not device tested yet
- Playlists per section (T-051): the playlist choice of Live TV, Movies and Series is a list of checkboxes now, with "All playlists" at the top. Pick any number of the shown playlists for each section. A playlist that does not fit the section (Live TV only, or movies and series only) is greyed out with the reason. Start page and search are unchanged. The choice is kept after a restart. Only playlists that are already shown are filtered, nothing is loaded extra. Not device tested yet
- Docs: README gets an install troubleshooting pointer, a "Privacy and security" section (API keys, backup servers, phone remote over plain HTTP, VPN without kill switch, own DNS), a "Known limitations" section and a link to the test documentation. No app change
- Search: new category "People" next to Live TV, Movies and Series. It finds actors and directors (TMDB search, needs your TMDB key) and a tap opens their page. Not device tested yet
- Person page: new layout. Profile column (photo, name, facts, biography) and tabs on the right: Overview and Filmography. Filmography shows all titles of the person, newest first, with a filter for all, movies or series. Titles that are not in your playlist are dimmed and marked "Not in your playlist". Not device tested yet
- The Downloads entry in the sidebar appears only when at least one download exists. Downloads tab: "Play" for finished downloads (plays from the device, also offline). Not device tested yet
- New sidebar tab "Downloads": all downloads with status and the queue actions (pause, resume, retry, delete). It is shown by default; existing menu orders get it automatically. Not device tested yet
- Downloads: queue actions per download in Settings > Storage > Downloads (pause, resume, retry after a failure, delete). Series: "Download season" queues every episode of the shown season. Not device tested yet
- Downloads: series episodes (menu key on an episode starts its download in the best quality; the episode shows "Downloaded" or the progress), DASH (.mpd) streams, a separate download folder per profile, automatic deletion of downloads not used for 14, 30 or 90 days (off by default). Not device tested yet
- Settings > Storage > Downloads: new switch "Download only on Wi-Fi" (off by default). When it is on, downloads wait until an unmetered network is available. Not device tested yet
- Movies: HLS streams (.m3u8) can be downloaded too. The download button first lists the qualities of the stream (for example 1080p or 720p with the bitrate) and downloads the chosen one. Finished downloads play offline. Not device tested yet
- Settings > Storage > Downloads (new tab): all movie downloads with title, status, size and total, and a delete button per download. Not device tested yet
- Downloaded movies play from the download when the same address is played, also without a network connection. Every other stream is played as before. Not device tested yet
- Movies: "Download" button on the detail page (single files only; HLS and DASH come later). A notice about the provider terms is shown once before the first download. Downloads are stored in the app folder on external storage and need at least 2 GB free. Not played back from the download yet, and no download list yet. Not device tested yet
- Live TV multi view: four streams at once in a 2x2 grid (new layout "Four in a grid"). Each tile starts a little after the previous one, the muted tiles use lower picture sizes and bitrates. Many providers allow only one or two connections per login, and weak devices may not decode four streams smoothly. Not device tested yet
- Search (TV): the Live TV row also finds channels whose running show matches the search (for example a documentary about a team), with the show and a progress bar. New Sport row: sport shows running now or in the next 24 hours, with league, event, time and channel. The hero has no "Watch" button any more: OK on a marked title opens its details. Not device tested yet
- Phone: new "TV guide" tab on the phone search page. Type a programme title, for example "Formula 1", and see which channel shows it now ("Live now") or next ("Upcoming", next 24 hours). Tapping a result starts that channel on the TV. Uses the TV guide of your playlist: the XMLTV guide and the short guide of Xtream channels (at most 40 channels are fetched per search, so the first search can be partial). Not device tested yet
- Texts of the new search screen and the VPN import now have English entries, so they no longer show German in other languages. Not device tested yet
- Settings > General > VPN: the WireGuard file can now be sent from your phone over the Wi-Fi, like the playlist import (the file contains a private key, so send it only over your own Wi-Fi). Not device tested yet
- Settings > General > VPN: the file picker no longer closes the app on devices without a file picker (for example some Fire TV sticks); a note explains the Wi-Fi import instead. Not device tested yet
- Settings hub: the settings areas are smaller and shown four per row, so more of them are visible at once. Their descriptions may take two lines. Not device tested yet
- Search (TV): new layout. Search field with clear button, suggestions from the matching titles, last searches, the on-screen keyboard at the bottom. On the right, the hero of the focused title with Watch, Details and Watchlist buttons, then five category tiles with hit counts and the result rows. Search results are unchanged. Not device tested yet

## 1.4.8 (versionCode 14)
- Settings > General > VPN (new): connect the device through WireGuard. Choose the `.conf` file of your VPN provider, then connect and disconnect there. The video stream goes through the VPN as well. The key is stored encrypted and never shown. There is no kill switch yet. Not device tested yet, and not checked on Fire TV
- Sports: on a kick-off or score popup of your teams, "OK: go to the game" opens a channel that shows the game (switch off in Settings > Sports Hub). Not device tested yet
- Settings > Sports Hub (new page): choose the sports and competitions you follow (switched-off ones are not queried), alerts and delay, the tabs of the Sports Hub and the tab it opens on. 26 more competitions were added (English divisions and cups, Scottish, Dutch, Portuguese, Turkish and Belgian leagues, national cups, Nations League, Euro, World Cup, Libertadores, NWSL, WNBA, college basketball, LPGA, DP World Tour); they start switched off and their ESPN addresses are not verified. Not device tested yet
- Settings > General > DNS server (new): use Cloudflare, Google, Quad9 or an own DNS server (an IP address or an https address) for the app's connections. If the server does not answer, the device's DNS is used. It does not apply to the video stream itself. Not device tested yet
- Settings > Playlists: every playlist row now has only "Reload" and "Edit". "Edit" opens a window with the settings of that playlist (name, content mode, backup servers, Make main list, Delete). Changes count only when you choose "Apply". "Reload" on a playlist that is not the main list now reloads it in the background and does not make it the main list. Not device tested yet
- Settings > Playlists > Edit: every playlist has its own "Update playlist" plan (At every start, Every few hours, Daily, Weekly, By hand only). By default a playlist follows the general setting, so nothing changes until you pick one. A playlist that is not the main list is refreshed in the background only if it has its own plan. Not device tested yet
- Faster start: the texts of the chosen language (English and all other languages except German) are prepared in the background while the first screen is built, and the silent playlist refresh and the catch-up request wait a few seconds after the stored list is shown. The stored playlist is also read in the background during the start. Nothing changes in what you see. Not measured, not device tested yet
- Stalker portal messages about a portal that does not respond (with the address and MAC check hint) now show in English. For German they are unchanged. Not device tested yet
- The new English texts of the last changes (search, portal, Live TV and player messages) are translated into Turkish, Bosnian, Croatian, Serbian, Spanish, French, Italian, Dutch, Arabic and Polish. German is unchanged. Not device tested yet
- The "What's new" list and some player and settings hints (wishbox round 2) were not loaded before: they showed German in English and other languages. They are translated now. German and the existing translations are unchanged. Not device tested yet
- Some status and error lines with numbers or names (for example "OpenSubtitles: error 500", "Loading categories (2/9) …", "Search „…“ · Movies") now show in English. For German they are unchanged. Not device tested yet
- Some messages and hints that had no translation before (for example the portal, provider list and subtitle search messages, the first-start hints of the playlist import) now show in English. For German they are unchanged. For the other languages they used to show German and now show English. Not device tested yet

## 1.4.7 (versionCode 13)
- Live TV: playback over a connection without encryption (certificate does not match the address, you agreed) is repaired. The agreed host now goes straight to http instead of failing over https first before every request and every video segment, and addresses with characters such as "%", "|" or spaces are no longer re-encoded or rejected when switching to http. Reload the channel once if it still shows "connection stalled". Not device tested yet
- Playlist switch: switching back to a playlist shown before replaces the list at once from memory (no empty screen, no loading, no disk read). If the system needed the memory, or the playlist, its languages or its content mode changed, the normal switch runs. Not measured, not device tested yet
- Live TV categories: the channel column switches only after the focus rested for 0.22 s (was 0.15 s), so scrolling through the categories rebuilds the channel list less often
- Diagnostics: all messages in Settings > Diagnostics are English now (certificate, backup server, playback, memory, trailer, screen-on log)

## 1.4.6 (versionCode 12)
- Live TV: channels of providers whose live address has no "/live/" part ("http://host/user/pass/12345", also ".ts" or ".m3u8" at the end) stay in Live TV, even when their category is called "Sky Cinema", "Film" or "Movies". Before they showed up in Movies. Movie and series addresses ("/movie/", "/series/", video files) are not affected. Reload the playlist once after the update so it is sorted again. Not device tested yet
- Settings > Playlists: the refresh option "Every few hours" was shown in German in every language (it had no translation); it is now translated in all languages
- Settings > Playlists: every playlist has its own "Reload" button. On the main list it reloads it; on another list it makes that list the main list and downloads it again from the provider. Not device tested yet
- Settings: long pages now have tabs at the top, so you reach a setting without scrolling a long page. Design & color: Color theme, Background, Animations, Display size, Adjust screen, Font. Player: Playback, Intro and next episode, Clock, Network and frame rate, Second picture, Source & quality. Storage: Cache, History, Backup. Not device tested yet
- Settings > Genres & categories: all filters of the playlist are on this page now, in tabs: Content languages (what is loaded at all), Ignore groups (hide whole provider tags such as "TR |"), Show and hide categories (single categories), Automatic genres. Each tab says what it does. The language filter is no longer repeated on Settings > Playlists, which has a button to this page instead. Also fixed: the button "Open content languages" on the filter page opened Live TV & Guide

## 1.4.5 (versionCode 11)
- Live TV: scrolling through the category list is smooth. The highlight follows the focus at once, but the channel column switches to a category only after the focus has rested on it for 0.15 s. Before, holding Down rebuilt the channel list (grouping, quality bundling, all rows) for every category passed. Right or OK on a category still opens its channels at once. Not measured, not device tested yet
- Settings: the "Sublists" page (per-playlist sublist filter) is removed (T-035). Saved sublist definitions stay on the device. An active sublist filter is switched off once after the update, so playlists show all channels again. Categories can still be hidden under "Genres & categories". Not device tested yet
- Settings: the profile circle on the home screen opens the Profiles page again (it opened the sublist page). "About", "Reset all" and "Donate" each open their own page (they were shifted by one) (T-035). Not device tested yet
- Performance (T-034, slow 1.4.4): the age rating is asked for only when a title is opened (detail page). In 1.4.4 it was asked for every title that got the focus (home slideshow, billboard, rows, search, list preview), and every TMDB detail stored before counted as outdated, so each focus started new TMDB and OMDb requests. Browsing no longer fetches it, also not for new titles; the info lines show it once the title was opened. Not device tested, nothing measured
- Performance (T-034): Xtream movies and series are loaded again in parallel with the channels (as in 1.2 to 1.4.3; 1.4.4 loaded the three lists one after the other). A part the provider refuses in parallel (error code or error answer instead of the list) is fetched again on its own, so providers that refuse parallel requests still load completely; the completeness checks of 1.4.4 stay. Not device tested, nothing measured
- Performance (T-034): the stream check on the detail page (T-033) starts only after 1.5 s on the page: a quick look or an immediate Play no longer opens a second connection to the provider
- Performance (T-034): no language is read at start any more. A language is read the first time it is shown, and only that language; German needs no dictionary at all. Before, all twelve languages (about 2,300 rows each) were read at every start
- Player: a pause now keeps the screen on, so the screensaver no longer starts while a video is paused. The sleep timer still releases the screen, so the TV can go to sleep
- Diagnostics: after the stored playlist is loaded, Settings > Diagnostics > Log shows a "Start:" line with the time to read the stored list, to build the screens and to load the translations, to find out what makes the app start slowly on large playlists. Diagnostics only, nothing else changes
- Playlist setup (Xtream): live channels, movies and series load at the same time again, as before 1.4.4 (the sublist change had made them load one after the other, which slowed the first setup). If a provider refuses parallel requests (errors such as 884/885) or a part fails, only that part is fetched again, one by one, after the others have finished. Not measured, not device tested yet

## 1.4.4 (versionCode 10)
- Trailer (T-032): the Trailer button now opens YouTube at once (the app or the browser), without the in-app player: on test devices the in-app trailer showed no picture and the cause was not found. YouTube starts in the app's own task, so Back should return to the detail page (the trailer id is now checked before it goes into the address). The in-app player code (`TrailerDialog.kt`) stays in the repository, unused. Not device tested yet
- Trailer (T-032): Settings > Diagnostics shows the player's own values (playing time, volume, muted, quality) at the first "playing" and 4 s and 9 s later, to see why a trailer with player state "playing" shows no picture or sound. At the first "playing" the player is also told to unmute and set the volume to 100. Not device tested yet
- Diagnostics: Settings > Diagnostics now has a "Log" row with the last 25 messages and their time (before, each message replaced the previous one, so only the last was visible). It is part of the copied report. Not device tested yet
- Trailer (T-032): Settings > Diagnostics now shows the WebView version and which video decoders the device has (H.264, VP9, AV1, HEVC; hardware or software), because on one test device the trailer plays sound but the picture stays black. Diagnostics only, playback unchanged. Not device tested yet
- Trailer (T-032): if the in-app trailer shows no playback within 10 s, the dialog tries two more ways to load the YouTube player (other page origin, other embed host) and writes the result of each to Settings > Diagnostics ("Trailer: way N …"). If none plays, or YouTube says the video cannot be embedded, the trailer opens outside the app instead of staying black. Cause of the black picture is still unverified. Not device tested yet
- Trailer (T-032): Settings > Diagnostics now also lists load errors of the YouTube frame, SSL errors and "iframe loaded", to see why the player never starts (20 Nov: only "no playback after 15 s" was reported). Diagnostics only, playback unchanged. Not device tested yet
- Trailer (T-032): the trailer page now also reports the YouTube player's own error code, state and a 15 s no-playback timeout to Settings > Diagnostics ("Trailer: player error …"). Diagnostics only, playback unchanged. Not device tested yet
- Trailer (T-032): WebView errors are written to Settings > Diagnostics (error codes only), to find the cause of black trailers. Not device tested yet
- Playlist import (19 Nov feedback): when the playlist is too big for the device's memory, the add screen now shows a "Choose languages" button next to "Add". It opens the language selection directly, so no second press of "Add" is needed. Not device tested yet
- Trailer (#15, 19 Nov feedback): the "Open in YouTube" button gets focus when the trailer opens and the WebView no longer takes the remote's focus, so the button can be reached and pressed on Android TV. Black picture on some titles is not fixed yet (cause unverified). Not device tested yet
- Security (#69): if a provider's HTTPS certificate does not match its address, the app no longer switches to an unencrypted connection on its own. It asks once per server ("Unencrypted connection?"); only after you agree is that server reached over http, and the choice is remembered on the device. Not device tested yet
- Playlist import (#90): new button "Identifier: VLC / IPVIO" in the add screen. Some providers reject the VLC user-agent (HTTP 403); with IPVIO the playlist sends the app's own identifier. Default stays VLC. Not device tested yet
- Playlists (#111): each playlist shows its channel, movie and series counts in Settings > Playlists (after it was loaded once). Not device tested yet
- Detail page (#15): the Trailer button plays the TMDB trailer inside the app (WebView), instead of opening YouTube. Without a trailer it still searches YouTube. Not device tested yet
- Settings (#95): new option "Keep the screen awake while browsing" (default off): the screen stays awake while the app is open. Not device tested yet
- Live TV (#102): live channels whose group name says "Movies" stay in Live TV (movie groups no longer catch live addresses). Not device tested yet
- Playlists (#112): a saved playlist list that cannot be decrypted is no longer overwritten by the next save; it is kept under a separate key and the app reports it. Not device tested yet
- Donate: the Ko-fi link now points to https://ko-fi.com/ipviodev (app page and README)
- Docs: README rewritten. Free and open-source notice and a developer note at the top, quick start with the Downloader code, key features, a "Cool features" section (live sync, API keys, subtitle search, Boomer mode, dual and multi view, list import, favourites order, demo mode), remote-control tips, Reddit community link. Screenshots still the old ones (T-026)
- Docs: new `docs/SUBTITLES.md` with step-by-step keys for SubDL and OpenSubtitles (T-026)
- Docs: `docs/FAQ.md` extended (free, installing, playlists, subtitles, live sync, troubleshooting); Stalker series now described as loaded when opened (T-026)
- Docs: `docs/GOOGLE_DRIVE.md` corrected: since 1.4.3 the release APK shows the Google Drive section (T-026)
- Docs: new `docs/PHONE.md` (phone search, quick playlist setup by QR code, phone control, categories, sport, imports, troubleshooting); README and FAQ link it (T-027)
- Live sync (Google Drive) is confirmed working on the devices by the maintainer
- Detail page: a new line shows the technical data of the stream before playback – resolution, video codec, HDR10/HLG, Dolby Vision, audio tracks with language, format and channels (incl. Atmos) and subtitle languages (issue #24). The app reads only the header of the file with Media3 (`media3-inspector`, new dependency); it stops when the page closes. Can be switched off in Settings > Player > Source & quality (T-033)
- Movies and series: the info line shows the age rating, e.g. "FSK 12" (from TMDB for the country of the app language; otherwise the US rating marked "(US)"). Needs your own TMDB key; with only an OMDb key, Xtream titles show the US rating. Titles opened before load it once more (T-032)
- Release notes: every release gets user-facing notes in `docs/release-notes/vX.Y.md` (template, rule in `CLAUDE.md` section 18). `release.yml` uses the file as the GitHub release text and puts its four highlights into `update.json` `notes`, so the update dialog shows what is new; without the file it falls back to GitHub's pull request list. Notes written for 1.4.3, covering 1.4.2 (T-027)
- Live TV: channels with a live address stay in Live TV even when their category is called "Movies", "Kino", "VOD" and so on (e.g. "EU | DE | Movies and Series"); before they were sorted into Movies and hidden with "Live TV only" (T-026)
- Playlist loading: a download without a known size whose end looks cut off is no longer stored as the playlist; Xtream lists from get.php are also checked against the provider's live categories and loaded through the API when most are missing (T-026)
- Settings > Playlists: a failed refresh is shown instead of staying silent, and the new button "Reload playlist from scratch" deletes everything stored for the active playlist and downloads it again (T-026)
- Diagnostics: logcat tag `IPVIO-PL` with counts per step of playlist loading (no addresses or passwords) (T-026)
- Live TV channel list: Up on the first channel jumps to the last channel, Down on the last channel jumps to the first (issue #107). Held keys keep scrolling normally
- TV guide: Up on the first channel jumps to the last channel, Down on the last channel jumps to the first (issue #107). Held keys keep scrolling normally
- Movies and series filter: the language filter has its own icon (speech bubble) instead of the country globe (issue #26)
- Private categories (T-028): press the menu key (or hold OK) on a category in Live TV, Movies or Series and choose "Make private". Titles from a private category show only inside that category: they are not added to Recently watched, Continue watching or the resume position, and they do not appear in "All channels" / "All movies", genre lists, search (TV and phone), the home rows, Multi view or Boomer mode. Marking a category removes its titles from history and Continue watching. Settings > Parental controls lists the private categories ("No longer private") and has an option to treat parental-flagged categories as private (off by default). Part of the backup. Not device tested yet

## 1.4.3 (versionCode 9)
- Live sync (Google Drive): favorites and history follow your devices automatically. Switch it on in Settings > Storage > Google Drive on each device; it is off by default. Upload a few seconds after a change, download when the app is in front (about every minute). Merged on the device, a safety copy is kept before each merge. Not device tested yet
- Live TV: a provider category can float like in Movies and Series ("Mit Hoch/Runter verschieben"): Up/Down move it, OK or Back puts it down; new menu entry "Ans Ende verschieben" (move to the end)
- Live TV: BACK in the channel list goes to the chosen category, like Left; BACK from a stream returns to the channel list with the last channel and category; OK and Right enter the channel list again after returning to the categories (Fire TV focus fix)
- Search: the background image is darker behind the info text, and the results column lines up with the search field (including the Sports Hub button)
- Update card: smaller, placed at the bottom right so it does not cover the content
- Build: the release build receives the Google client keys from the GitHub secrets GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET

## 1.4.1
- Fix: 1.4 did not open after the update on user devices. R8 over the whole app (T-024) is switched off again (`enable = false` in app/build.gradle.kts, the rollback from ADR 0005); versionCode 6. Cause not confirmed by a crash log (unverified). Install 1.4.1 over 1.4; data is kept (same signature)

## 1.4
- Sport: the tab no longer matches games to channels on the main thread; the channels of a game appear shortly after the page. Not measured (T-023)
- Performance (not measured): home poster cards no longer compute their screen position on every scroll frame (T-020); small devices decode two images at a time instead of four (T-021); the settings files needed at start are loaded in parallel (T-022)
- Live TV: moving the focus through the channel list no longer rebuilds the content of the rows (guide times, status icons); only the highlight frame changes. Not measured (T-019)
>- Settings > Playlists: switching the content mode no longer jumps back to the first settings page. When the switch re-read the stored playlist copy, the loading screen briefly replaced the settings; it now stays on the settings tab unless a language choice is waiting
- Remote: a long OK (menu on channels, categories and favorites, marking an episode as seen) now triggers after 0.35 s instead of the system long press (about 0.5 s or more)
- Playlist refresh: existing installs that still use "at every start" switch once to "daily"; choosing "at every start" again later is kept
- Donate page and README: new support text, Ko-fi and PayPal links in the README
- Settings: the reset button at the bottom of each settings page (General, Language & region, View, Design, Menu, Player, Sound & subtitles, Genres, Live TV) now resets only that page. Before, every page ran the same global reset, so resetting for example Genres also reset the design. The design page's own "Design zurücksetzen" button is replaced by the page reset, which also covers font, text size, clock and screen margin
- Settings: new page "Alles zurücksetzen" (Reset all) with a confirmation dialog; it resets all settings at once and replaces the reset button in "Über TVMS Player". Playlists, favorites, history, resume positions, API keys, the parental-control PIN, the custom XMLTV address and the reminder list are not touched
- Favorites: sort your favorite channels, movies and series by hand. In Favorites (and in Live TV > Favorites) press the menu key or hold OK on an entry and choose Move up / Move down / Move to top; the focus follows the entry. In the Favorites tab this menu also holds "Remove from favorites" (before, the menu key removed it at once). The order is saved with the favorites, part of the backup, and used for zapping (T-018)
- Onboarding: "Weiter ohne Playlist" now opens a demo mode with sample channels, movies and series so the UI can be explored without connecting anything; artwork is replaced by neutral placeholder blocks, no images or metadata are requested, playback is disabled, and nothing is saved (leaves when a playlist is added)
- App update: the app reads `update.json` from the latest release first (GitHub API as fallback; a custom address still works). Before the installer opens it checks the SHA-256, the package name, the version number and that the new APK is signed with the same key as the installed app, and shows a clear message instead of Android's "App not installed". `update.json` can mark an update as required (T-015, not device tested yet)
- First start: a small card at the bottom checks for an app update once and shows the result (checking / up to date / update available / error with "Retry"), with the switch for the automatic check. It appears only once and only on a start without a playlist, never takes the focus from the add-playlist screen, and works with the TV remote (T-014)
- First start: the update check card now closes by itself as soon as a playlist is added (loading starts) or "Weiter ohne Playlist" is chosen; it no longer stays on top of the home screen. (T-025)
- Favorites: sort your favorite channels, movies and series by hand. In Favorites (and in Live TV > Favorites) press the menu key or hold OK on an entry and choose Move up / Move down / Move to top; the focus follows the entry. In the Favorites tab this menu also holds "Remove from favorites" (before, the menu key removed it at once). The order is saved with the favorites, part of the backup, and used for zapping (T-014)
- Onboarding: "Weiter ohne Playlist" now opens a demo mode with sample channels, movies and series so the UI can be explored without connecting anything; artwork is replaced by neutral placeholder blocks, no images or metadata are requested, playback is disabled, and nothing is saved (leaves when a playlist is added)
>- Internal: player helper code split from Media3 (no user-visible change).
- Build: the release build uses R8 again, now over the whole app, with the app's own code kept unchanged and no renaming or repackaging of classes. Expected: smoother UI and a smaller APK. Rollback is `enable = false` in `app/build.gradle.kts` (T-024)
- Search: the query box above the app keyboard can now be selected; OK or a tap opens the device keyboard for typing
- TV guide in the player: a playback error box (for example "check username, password or subscription") no longer sits on top of the guide
- TV guide search: channel hits show the show running right now with its times (also for providers without XMLTV, via the guide query)
- Live TV: when a playlist has no live channels, the empty list points to Settings > Playlists (content mode)
- Movies, series and home: when a playlist has none (content mode "live TV only"), the empty page points to Settings > Playlists
- Live TV: the tab always opens on "Start" (home) instead of the last category or "Alle Sender"; the hint above also shows there
- Search: Back from a selected result goes to the input (keyboard); Back again opens the sidebar, also when the Search entry is hidden in the menu (the default) (T-013)
- Backup: dual view, new-episode marks, imported lists and the resume log are now part of the backup export and restore (T-006)
- Playlist refresh defaults to "daily" instead of "at every start" for users who never chose a mode; the first start still loads once (T-009, refresh default)
- Live TV, movies and series: sort categories by provider order, A-Z or an own order; move categories with the menu key or a long OK (T-011)
- Player: search subtitles online (OpenSubtitles and SubDL) under Audio & subtitles; the chosen subtitle is attached while playing and remembered per title. Needs your own API keys (Settings > API keys) (PR #9)
- Settings > Playlists: switching the content mode (live TV only / movies & series only) keeps the settings page open instead of showing the empty-list screen, and cancelling the add-playlist screen no longer reloads a playlist that is only empty because of the mode
**Playlists (T-009)**
- Xtream: any number of backup server addresses per login (same username and password). If the main server stops answering, the app switches to the next one by itself, for the playlist, TV guide, catch-up and streams
- Each server shows whether it is reachable or since when it is not; the playlist row in Settings > Playlists lists servers that are down
- Backup servers are included in the backup export and import
**Playlists (Stalker)**
- Stalker/Ministra portals load movie and series categories on demand: the first load fetches all channels plus the newest page of each category, further titles come when a category is opened, previewed or scrolled (PR #7)
- Stalker: movies with their own files (`has_files`) play, relative covers are shown, channels in movie-named genres stay in Live TV (PR #7)
- Stalker: a portal that only echoes the requested command no longer yields a broken play address, and a portal that ignores `movie_id` no longer plays the first movie of a category instead; movie and series categories with the same name keep separate title counts (follow-up to PR #7)
- Stalker: movies and episodes play on more portals: several `create_link` request forms, addresses from `url`, relative paths or `play_token`, file lookup for episodes, a new login when the portal rejects the session, a short wait on HTTP 429; when nothing plays, the error shows a masked summary of the portal's answer (Stalker part of PR #19)
- Stalker: a `create_link` answer with an error (e.g. `nothing_to_play`) or a bare video club command no longer counts as a play address, so the file lookup still runs; a file list that is really a whole category no longer starts another title; after a timeout, "429 Too Many Requests" or the account's stream limit no further request forms are sent; live channels log in again once after a failed start, as before PR #19 (follow-up to PR #19)

**Playlists (T-008)**
- Xtream logins loaded via the API: the loading screen now counts movies and series while they download. Before, it stood still at the size of the channel list (often "256 KB") until everything was there

## 1.3
**Playlists and loading**
- Large playlists load faster: reading, unpacking and parsing now overlap, and the category and quality checks are cheaper
- Providers whose certificate does not match their address ("certificate is for ...") no longer fail: for this one error the app tries the same address over http once and remembers the host. Every other certificate error is still refused
- Stalker portals: optional serial number and device IDs (as in TiviMate or STB Emu) for providers that ask for them; empty means the old behaviour
- The setup screen is more compact (everything visible at once, no animated scrolling) and offers "Continue without playlist" on the first start

**Playback**
- Short network drops are retried up to 6 times with a growing pause before an error is shown (no retries where they cannot help: wrong login, subscription or address)
- After a stall, playback resumes only with a few seconds in the buffer, so it does not stall again right away

**Watched marks and search**
- Mark a movie, season or whole series as watched or unwatched (also per episode: hold OK or the menu key); single titles can be removed from "Recently watched"
- Option "Device keyboard in search" in the settings (other languages, voice input, paste)

**Updates**
- "Update available" dialog at app start with one button to download and install, also on the "add playlist" screen. "Later" hides it until the next start

## 1.2
**Removed**
- Optional backup to Google Drive (sign-in with a code). Planned again for 1.4 as LiveSync. The old code is in tag V1.1

**Stalker portals**
- More robust login (several portal address variants, tolerant JSON), fallback paging for channel lists, clearer error messages
- Series support (own series area and series inside VOD); the second stream can play Stalker channels

**Sports hub (rebuilt)**
- Sports sidebar, day tabs, game cards with scores (unofficial ESPN data, can be switched off), matching of games to your channels, leagues on and off
- Favourite teams, alerts when a favourite team plays or scores (with optional delay), mini scoreboard in a corner (position, size, logos or names, game time)
- Long press a channel to correct which channel belongs to a game

**Live TV**
- New info bar when zapping (logo, LIVE, number, channel, quality, show, time left, progress, next)
- Genre filters (Sport, Movies, Documentaries, Kids, News, Music) and a "Start" page
- Quality and frame rate shown in the channel list (learned while watching)
- Hide live categories (favourite key in Live TV, "Hidden" at the bottom of the list)
- Ignore groups by country or language tag (Settings > Genres & categories), effective at once

**Interface**
- Seven ready-made designs, one click each
- Clock next to the profile icon (can be switched off)
- "Fit to your screen": margin for sides and top/bottom (0-10 %)
- Own on-screen keyboard in search with live results while typing
- Switch the playlist from the header when there are two or more
- On phones the app stays in landscape; the "add playlist" screen and the player button row can be swiped

**Boomer mode**
- Mode for older relatives, set up by someone else (Settings > Boomer Mode, PIN of the parental control): big channel tiles, only left/right zaps in the player, hidden exit (hold Back for 10 seconds, then PIN), start after boot
- Look is adjustable with a live preview (card size, text size, highlight colour, border, animations, logos) and the tiles can be chosen by hand

**Backup and search**
- Backup can be saved to and loaded from a file (Settings > Backup); more settings are included
- Phone search shows "Continue watching" when the search is empty
- Playlist download identifies itself as a common player (some providers slowed unknown clients)

## 1.1
**Updates and your data**
- In-app updates from GitHub Releases: the app checks once a day and shows "Update available" in the bell; one click downloads and installs
- Release signing via `keystore.properties` (see docs/RELEASE.md) so updates install over the old version and keep history, favorites and settings

**Playlists**
- Xtream: if `get.php` fails or returns no playlist (e.g. custom error codes like 884), the app loads the account through `player_api.php` automatically
- Several playlists at the same time: "Also show" in Settings > Playlists; movies and series merged (duplicate movies once, same series as one series with several sources), "Source" filter in Movies/Series, source switch in Live TV
- Stalker/Ministra portals (portal address + MAC): live channels and movies
- M3U file from the device (file picker) or uploaded from the phone page

**Live TV**
- Rewind live TV (optional on-device buffer, 256 MB – 2 GB), pause without missing anything, "Back to live"
- Record the current show (from the buffer, no second connection), storage internal or USB, recordings list in Live TV
- Endless reconnect for live streams, automatic reconnect when the server ends a stream
- New "Sports" section: sports live now and coming up (from the TV guide), all sports channels

**Player**
- MPEG-DASH (.mpd) streams; unsupported formats show a message instead of crashing

**Interface**
- View options moved from the header to Settings > View, with a live preview of card size and artwork
- Sidebar on the left, right or top; icons only or always with text
- Phones: landscape by default, tap for controls, double-tap left/right to skip

**Sports, playlists, second stream**
- Sports hub with filters: sport (football, basketball, tennis, F1, MMA, ...) and time (now, today, tomorrow, next 48 h)
- In the Live TV list you can switch the playlist (or "All playlists") without going into the settings
- Second stream in the live player: picture-in-picture or split screen, sound from either stream, swap streams. Arrangement, window size (4 sizes) and corner are saved (Settings > Player > Second stream)

**Phone search**
- New button at the bottom of the sidebar: shows a QR code. Scan it and search movies, series and live channels on your phone (a web page served by the TV, same Wi-Fi, nothing to install). Tap a result to play it on the TV; pause, skip, stop and volume buttons included

**Languages**
- Dutch (Nederlands) is the 10th language

**Metadata**
- Own API keys for TMDB and OMDb in Settings > API keys
- Without keys: description, cover, rating, genres, running time and trailer straight from the Xtream provider
- OMDb ratings also without TMDB (lookup by title and year)
- Rating order for sorting and "Top rated": IMDb, Rotten Tomatoes, TMDB, provider

**Interface (new)**
- Settings > View rebuilt: 5 tabs (cards, sidebar, grid, home, categories) with a live preview of every option
- New "Donate" card in the settings (PayPal link and QR code)

**Transfer**
- Transfer history, favorites and settings to another device over Wi-Fi (optionally with playlists)
- QR codes: scan instead of typing the address (add playlist from phone, Wi-Fi transfer, Google sign-in)
- Settings > About: optional donation link (PayPal) with QR code
- Much faster loading of large Xtream accounts: series episodes are fetched when a series is opened instead of 50,000 requests while loading
- Optional backup to Google Drive (sign-in with a code, see docs/GOOGLE_DRIVE.md)
- Read the last crash report on the phone (no clipboard needed)

## 1.0 - first open-source release
- Android TV / Google TV / Fire TV IPTV player for Xtream Codes and M3U playlists
- Home, Movies, Series, Live TV with TV guide and catch-up
- Cinema and grid browse views, filters, search with typo tolerance
- Player with audio/subtitle selection, FFmpeg audio decoder, skip intro/credits, source fallback
- Profiles, parental controls, history, my list, favourites, backup and restore
- 9 languages, 12 colour themes
- Licensed under GPL-3.0
