# Features

Feature register for version 1.4.8 (`versionName` in `app/build.gradle.kts`). Last checked against the code on 2026-11-23.

This file is the contract for what the app must keep doing. A feature is removed or hidden only after a decision by the maintainer, and the pull request must say so (see CLAUDE.md, section 6).

## How to read this table

- **Code anchor:** the main file or object that implements the feature. Line numbers are left out on purpose, because they go stale. Paths are relative to `app/src/main/java/com/ipvio/stream/`.
- **Code present:** checked that the anchor file exists and was read in this review. It does not mean the feature works.
- **Device tested:** `yes` only if the maintainer confirmed it on a device. `no` means the release notes say "not device tested yet". `unknown` means nobody has recorded a test. Nothing marked `no` or `unknown` is confirmed to work.
- Items marked **unverified** were not read in detail in this review.

## Playback and sources

| Feature | Code anchor | Code present | Device tested | Notes |
|---|---|---|---|---|
| Xtream Codes playlists | `XtreamApi.kt`, `XtreamLogic.kt` | yes | unknown | Falls back to `player_api.php` when `get.php` fails |
| Xtream backup servers with failover | `HostFailover.kt` | yes | no | T-009. See `docs/tasks/T-009-xtream-backup-servers.md` |
| M3U playlists (URL and file) | `Models.kt`, `CatchupLogic.kt` | yes | unknown | |
| Stalker/Ministra portals | `StalkerApi.kt`, `StalkerLogic.kt`, `StalkerMore.kt` | yes | unknown | Series load on open |
| Several playlists at once (multi view, "All playlists") | `MultiLogic.kt`, `AreaSource.kt`, `SectionPlaylistUi.kt`, `MultiView.kt`, `Header.kt`, `LiveTab.kt` | yes | no | Per section (T-051): Live TV, Movies and Series each pick any number of playlists, "All playlists" on top; ticking a playlist that is not loaded loads it next to the main list. Start page and search still use the shown set. The earlier "All playlists" entry depended on two or more shown playlists, see Known issues |
| Playlist edit window and per-playlist refresh plan | `PlaylistStore.kt`, `PlaylistRefresh.kt`, `PlaylistRefreshLogic.kt` | yes | no | 1.4.8 |
| Sublist filter | `SublistStore.kt`, `SublistLogic.kt` | yes | unknown | Settings page "Sublists" removed in T-035. Saved filters stay on the device |
| Live TV and TV guide (XMLTV) | `Epg.kt`, `EpgFull.kt` | yes | unknown | |
| Hide fixed Live TV menu entries (B-029) | `LiveMenuLogic.kt`, `LiveTab.kt`, `SettingsHub.kt`, `PortalSettings.kt` | yes | yes (first seven entries, Streamer, 1.5.9) | Settings > Live TV & guide > "Live TV menu entries" and the portal: "TV guide", "Search channels", "Multi view", "Favorites", "Recordings", "New channel list", "All channels", and "Home" (then Live TV opens on "All channels"). Back from a channel started outside a category opens "All channels". Default all shown. "Start" has no channel count; at start-up the skeleton shows until the channels are there (B-045) |
| Hide "Home" in the main menu (B-031) | `MenuLogic.kt`, `SettingsLogic.kt`, `MainActivity.kt`, `HomeScreen.kt`, `SearchScreen.kt`, `Sidebar.kt`, `SettingsHub.kt` | yes | emulator | Settings > Menu: every entry except "Settings" can be hidden. With "Home" hidden the first visible entry (not TV guide, Downloads, Settings) acts as "Home": start page fallback, Home button, Back in the menu, exit |
| "TV guide" as start page (B-032) | `SettingsLogic.kt`, `General.kt`, `MainActivity.kt`, `SettingsHub.kt`, `PortalSettings.kt` | yes | emulator | Settings > General > "Start page" and the portal: "TV guide" opens the guide in the player on the last watched channel right after the start; Back leads to Live TV |
| "Show all" tile in the category preview (B-033) | `CatPreviewLogic.kt`, `CategoriesScreen.kt` | yes | emulator | Movies/Series > Categories: the poster grid shows the newest titles (max. 40); a last tile "Show all" with the count opens the whole category |
| TV guide as home screen (B-034) | `GuideHomeLogic.kt`, `PlayerScreen.kt`, `MainActivity.kt`, `HomeScreen.kt`, `SearchScreen.kt` | yes | emulator | Default start page "TV guide". With it: Back on a live channel reopens the guide, Back in the menu (any area) and the Home button open the guide, Back through the guide stays in it and then closes the app, Left from the guide categories opens the menu |
| Lighter drawing for faster navigation (B-035) | `LiveBackdropLogic.kt`, `LiveNow.kt`, `LiveTab.kt`, `PlayerLive.kt`, `PlayerGuide.kt`, `DevicePerf.kt`, `MetaBadge.kt`, `MainActivity.kt`, `Mem.kt` | yes | yes (Streamer, measured) | Live TV glow as one cached picture, short fades (none while a key is held), held Up/Down 70 ms on devices > 3 GB, no window background, badge refresh 1 s |
| All TV settings in the portal (B-036) | `PortalSettings.kt` (`PortalLists`), `RemotePortal.kt`, `PortalPage.kt`, `PortalLogic.kt`, `DictPortal.kt` | yes | emulator | Every plain TV setting in foldable sections; main menu and home rows with up/down and show/hide; the management buttons followed in B-039 |
| Management buttons in the portal (B-039) | `RemoteAdmin.kt`, `PortalAdminLogic.kt`, `PortalPage.kt`, `DictPortalAdmin.kt` | yes | emulator (API) | API keys (write-only), storage, diagnostics, Trakt, update check, profiles, parental PIN, "Reset all", subtitle style |
| Live TV switched off, guide left to the menu (B-037) | `GuideHomeLogic.kt`, `MainActivity.kt`, `PlayerScreen.kt`, `Sidebar.kt`, `HomeScreen.kt`, `SearchScreen.kt`, `Nav.kt` | yes | emulator | Live TV hidden in the menu: every way to it opens the TV guide. Guide as start page: Back/Left out of the guide to the menu, focus on the start page entry; Back there exits |
| Playlist downloads wait for playback on one connection (B-038) | `PlaylistGateLogic.kt`, `PlaylistStore.kt`, `PlaylistDiagLogic.kt`, `MainActivity.kt`, `Updater.kt` | yes | emulator | Every download logs its reason; on a one-connection subscription automatic downloads wait for, or pause for, playback and continue afterwards |
| TV guide remembers the chosen category (B-040) | `GuideCatLogic.kt`, `PlayerGuide.kt` | yes | yes (Streamer, 1.5.21); Back fix 1.5.25 emulator | The category chosen on the left of the guide is selected again when the guide reopens (after a pick and Back, from the menu, after a restart; per profile) |
| "From the beginning" in the TV guide (B-041) | `GuideOkLogic.kt`, `PlayerGuide.kt` | yes | emulator | OK on a running show of a channel with archive: "Watch live" or "From the beginning" |
| Archive of a running show without stalling (B-042) | `ArchiveHlsLogic.kt`, `ArchiveHlsDataSource.kt`, `CatchupLogic.kt`, `PlayerScreen.kt` | yes | emulator | Running show from the Xtream archive as HLS with discontinuity tags; gaps in the provider's archive are skipped |
| Archive time bar and playing on (B-043) | `ArchivePlayLogic.kt`, `ArchiveHlsLogic.kt`, `PlayerScreen.kt` | yes | emulator | Guide length in the time bar; a running show plays on past the recorded part; the minute being recorded is left out |
| Portal: playlist added during a load waits, outcome shown (B-046) | `PlaylistStore.kt`, `PortalAddLogic.kt`, `RemoteMore.kt`, `PortalPage.kt` | yes | emulator (API) | Queue of at most 5; "Loading on the TV", "Waiting until the current load is finished", "Added" / "Not added" with the reason |
| Portal: select all / deselect all categories, fast hide (B-047) | `PortalPage.kt`, `RemotePortal.kt`, `PortalLogic.kt` | yes | emulator (API) | Live TV, Movies, Series; most of an area in one request (`inv=1`) |
| Portal: hidden categories left out of Channels (B-048) | `RemoteMore.kt`, `PortalLogic.kt`, `PortalPage.kt` | yes | emulator (API) | Picker, search, "Without TV guide", edited channels |
| TV guide in the menu after a reset (B-049) | `MenuLogic.kt`, `Store.kt` | yes | emulator | Default menu hides only Search; a menu you arranged keeps its choice |
| Portal: "busy" answer for Use, Remove, Reload during a load (B-050) | `PortalAddLogic.kt`, `RemoteMore.kt`, `RemoteAdmin.kt`, `PortalPage.kt`, `RemoteLogic.kt` | yes | emulator (API) | "The TV is loading a playlist. Try again in a moment." |
| Menu: "Phone search" label on two lines (B-051) | `Sidebar.kt` | yes | emulator | Longer translations are complete |
| Playlist parsed while it downloads (B-054) | `ParseAheadLogic.kt`, `FollowInput.kt`, `PlaylistStore.kt`, `PlaylistDownload.kt` | yes | emulator |
| Diagnostics keep the last memory stop; content mode labels translated (B-053) | `Mem.kt`, `SettingsPlayerPages.kt`, `DictContentMode.kt` | yes | emulator | Report readable after an app restart |
| Language question refuses far-too-big selections, "Live TV only" (B-052) | `LoadLogic.kt`, `LoadingOverlay.kt`, `PlaylistStore.kt` | yes | emulator | Fixes "too large for this device's memory" after a reset |
| Catch-up | `Catchup.kt`, `CatchupLogic.kt` | yes | emulator (Xtream, 2026-12-01) | Works only if the provider supplies it. Since 1.5.24 the time bar uses the length from the TV guide (B-043). Known: seeking in a show that has already ended can stall with providers whose archive files have broken timestamps |
| Live rewind with buffer | `LiveTimeshift.kt` | yes | unknown | |
| Recording | `Recorder.kt` | yes | unknown | |
| Second stream (picture-in-picture or split) | `DualView.kt` | yes | unknown | |
| Lazy series loading | `LazySeries.kt` | yes | unknown | |
| Live quality bundles | `LiveBundle.kt` | yes | unknown | |
| Technical stream info on the detail page | `MediaProbe.kt`, `MediaProbeLogic.kt` | yes | no | T-033. See `docs/tasks/T-033-media-probe.md` |
| Trailer playback | `TrailerDialog.kt`, `TrailerLogic.kt` | yes | no | T-032 |
| Player | `PlayerScreen.kt` | yes | unknown | Protected area (CLAUDE.md, section 5) |

## Browsing, favorites and organisation

| Feature | Code anchor | Code present | Device tested | Notes |
|---|---|---|---|---|
| Trailer behind the detail page header (Prime Video style) and on the home screen | `TrailerPreview.kt`, `TrailerLogic.kt` | yes | yes | WebView under the Compose view with a hole in the backgrounds (`TrailerHole`); see CHANGELOG |
| Home screen | `HomeScreen.kt`, `HomeParts.kt` | yes | unknown | Reported as lost after updates, see Known issues |
| Favorites for channels, movies and series | `Store.kt` (`Library`), `CatFavs.kt` | yes | unknown | |
| Manual order of favorites | `FavOrderLogic.kt`, `FavReorder.kt` | yes | no | T-014 and T-018 |
| Hide categories, ignore groups, language filter | `HiddenCats.kt`, `IgnoredGroups.kt`, `LangFilter.kt`, `LangTagLogic.kt` | yes | emulator (language detection, 2 Dec 2026) | Language from the category tag; "IR" decides between Iran and Ireland by the name, hyphenated words are no tag (B-044); a list stored with older rules is parsed again once after the update (`~rules2`) |
| Private categories | `PrivateLogic.kt`, `PrivateCats.kt` | yes | no | T-028 |
| Management portal in the browser (bulk hide, countries, drag order, account check, fixed code) | `PortalPage.kt`, `PortalLogic.kt`, `RemotePortal.kt`, `PhoneImport.kt`, `RemoteMore.kt` | yes | emulator | B-024 (TVMS). Setting in `tvms_portal` (not in backups) |
| Hide and rename single live channels (TV and phone page) | `ChannelEdits.kt`, `IgnoredGroups.kt`, `LiveTab.kt`, `RemoteMore.kt` | yes | emulator | B-023 (TVMS). Hidden = ignore key `c:LIVE|id`; names in `ipvio_chnames` |
| Genres and categories settings (tabs) | `SettingsHub.kt`, `CategoriesScreen.kt` | yes | no | 1.4.8 |
| Search and voice search | `SearchScreen.kt`, `SearchLogic.kt`, `VoiceSearch.kt` | yes | unknown | |
| Recently added | `RecentSortLogic.kt` | yes | unknown | |
| Profiles (max. 5) | `Profiles.kt` | yes | unknown | |
| Parental control | `Parental.kt`, `ParentalLogic.kt` | yes | unknown | 4-digit PIN, SHA-256 with salt, lock after 5 failed attempts for 60 s |
| Boomer mode (simplified interface) | `Boomer.kt` | yes | unknown | |
| Demo mode ("Continue without playlist") | `DemoMode.kt` | yes | no | Memory only, nothing saved |
| Live quality bundles, reminders, screen-edge calibration | `Live.kt`, `FitCalibration.kt` | yes | unknown | |

## Sports

| Feature | Code anchor | Code present | Device tested | Notes |
|---|---|---|---|---|
| Sports hub (ESPN, leagues, tables) | `SportHub.kt`, `SportLeague.kt`, `SportTable.kt`, `SportTab.kt`, `SportUi.kt` | yes | no | Competitions added in 1.4.8 are off by default and their ESPN addresses are not verified |
| Sports alerts | `SportAlerts.kt`, `SportWatch.kt` | yes | no | 1.4.8 |
| Sports Hub settings | `SportSettings.kt`, `SportHubPrefs.kt` | yes | no | 1.4.8 |

## Network, privacy and connections

| Feature | Code anchor | Code present | Device tested | Notes |
|---|---|---|---|---|
| Own DNS server (plain and DNS over HTTPS, system fallback) | `AppDns.kt`, `DnsLogic.kt` | yes | no | T-049f |
| VPN with WireGuard (import a `.conf`, encrypted storage) | `AppVpn.kt`, `VpnLogic.kt`, `VpnSettings.kt` | yes | no | T-049e. No kill switch |
| Certificate consent for plain HTTP (TLS fallback) | `TlsFallback.kt`, `TlsFallbackLogic.kt` | yes | no | Open security item: silent HTTPS-to-HTTP downgrade, see `docs/SECURITY.md` |
| Phone import, transfer, crash report | `PhoneImport.kt` | yes | unknown | Ports 8765-8775. Plain HTTP on the local network |
| Phone remote and phone search | `RemoteHub.kt`, `RemoteLogic.kt`, `RemoteUi.kt`, `RemoteMore.kt` | yes | unknown | Routes `/r` and `/b/CODE` are protected (CLAUDE.md, section 5) |
| List import (Letterboxd, MAL, Trakt) | `ListImport.kt`, `ListImportUi.kt`, `ListImportApply.kt` | yes | unknown | |
| Trakt sync | `ListImportApply.kt`, `HomeScreen.kt`, `SettingsHub.kt` | yes | no | T-030 and T-031. **Unverified** how far the sync goes |
| TMDB / OMDb metadata | `Meta.kt`, `Config.kt` | yes | unknown | Only with the user's own keys. IMDb values come through OMDb |

## Backup, sync and updates

| Feature | Code anchor | Code present | Device tested | Notes |
|---|---|---|---|---|
| Backup and restore (`ipvio_backup.json`) | `Backup.kt` | yes | unknown | Backup JSON keys are protected (CLAUDE.md, section 5) |
| Google Drive backup and sync | `DriveSync.kt` (329 lines), `DriveLogic.kt`, `DriveUi.kt` | yes | no | Back in the code since 1.4.2 according to CLAUDE.md. Scope `drive.file`. See [GOOGLE_DRIVE.md](GOOGLE_DRIVE.md) |
| Updates via GitHub Releases | `AppUpdate.kt`, `Updater.kt`, `UpdateCard.kt`, `UpdateVerify.kt` | yes | unknown | Verified by Android signature. No hash check |
| Update card on first start | `UpdateCard.kt`, `UpdateCardLogic.kt` | yes | unknown | T-014, T-025 |

## Languages

| Feature | Code anchor | Code present | Device tested | Notes |
|---|---|---|---|---|
| UI languages | `I18nCore.kt`, `Dict*.kt` | yes | unknown | 12 codes: de, en, tr, bs, hr, sr, es, fr, it, nl, ar, pl. Arabic with right-to-left layout (T-029) |

## Removed or not in the repository

| Feature | Status | Notes |
|---|---|---|
| Licence system | not in the repository | Removed on purpose when the project became open source |
| IMDb dataset import | removed | Only clean-up of old files remains |
| Sublists page in Settings | removed (T-035) | Saved sublist definitions stay on the device |

## Known issues (open, from the review of 2026-11-23)

- **"All playlists" can disappear.** The entry depends on several playlists being shown together. The list of shown playlists is stored as hashes of the playlist addresses (`PlaylistStore.kt`, `key()`). The cause is not confirmed. Needs a device check.
- **Home screen lost after updates** was reported by the maintainer. No cause found yet.
- **Google Drive status conflicts with older notes.** This file said "removed in 1.2" until now. CLAUDE.md says Drive is back since 1.4.2. The code confirms `DriveSync.kt`. Its device status is unknown.

## Planned

- No new features until the known issues above are resolved and checked on a device.
