Last update: 2026-12-07 (TVMS Player 1.5.35 released).

The former log is kept unchanged in `docs/tasks/WORK_STATE-history.md`. Do not add new entries there.

## 2026-12-07: released 1.5.36

- Release 1.5.36 (versionCode 53, commit 02446a1, CI 47863557143 green): T-085, `PlayerScreen` 6,891 code units. Tested in the emulator, not on the Streamer. Afterwards: `release.ps1` size warning fixed (it also fired on the success line; commit 71f8db7, local). Open: the Dutch label "Ort" in the clock panel is untranslated (seen during T-085, not fixed).

## 2026-12-07: T-085 step 3

- Three effect groups as content of `PlayerEffects`: release `PlayerScreen` 6,891 (goal below 8,000 reached; T-085 done, step 4 not needed). Emulator check of the moved effects done. Next: a release after the maintainer's go (with the Streamer then telling whether the player feels smoother).

## 2026-12-07: T-085 step 2

- Messages and overlays as content of `PlayerOverlayHost`: release `PlayerScreen` 8,827 (below 10,000; goal 8,000 not reached). Emulator overlay check done. Next: decide on step 3 (effect groups) or stop here; then a release after the maintainer's go.

## 2026-12-07: T-085 steps 0 and 1

- `method-sizes.sh` (largest methods of the release APK; `release.ps1` warns above 10,000). Settings panels as content of `PlayerPanelHost` (own method): release `PlayerScreen` 13,672 → 11,964, goal (8,000) not reached. Emulator checklist done (archive not testable without the provider). Next: step 2 with the same technique, after approval.

## 2026-12-07: plan T-085 (PlayerScreen split, TECH-DEBT item 17)

- `docs/tasks/T-085-player-screen-split.md`: release `PlayerScreen` 13,672 code units (dexdump); goal below 8,000 by moving the settings panels, then the video overlays, then effect groups into own composables; measuring script and emulator checklist first. Waiting for approval.

## 2026-12-07: released 1.5.35 (T-084, categories page after a reload)

- On the maintainer's "go": `release.ps1 1.5.35` (1070 unit tests, Lint 0, APK 1.5.35/52 with digest `14ff5250…3921`, commit ee782d5). The script skipped its emulator start check (the emulator had been closed); started by hand afterwards: the release app started cleanly (pid, no crash) and was uninstalled. `-Publish`: pushed, update.json (notes 210 characters) and APK links of both repositories answer, CI run 47847453769 green. Notes `docs/release-notes/v1.5.35.md`.
- Next: maintainer installs 1.5.35 on the Streamer; watch "Last crash" and "Screen blocked" lines in Diagnostics.

## 2026-12-07: T-084 steps 0-2 (start crash, unreleased)

- Maintainer: "doe stap 0 t/m 2". Emulator measurement named the thread: the portal request thread created `IgnoredGroups` and three other filter objects during the start. Fix: `StartStates.touch()` at the start of `onCreate`; `StartStatesTest` (mechanism + list + order). Details in `docs/tasks/T-084-start-state-race.md`.
- Emulator: the debug app's synthetic test list is active again during this test (removed afterwards, see below). At the first start of this session (main list active) the guide preview played the provider channel BBC America for about 1.5 min until the app was stopped.

## 2026-12-07: plan T-084 (start crash, TECH-DEBT item 25)

- Maintainer asked for a plan. `docs/tasks/T-084-start-state-race.md`: mechanism (state object created on a background thread after a composition snapshot), 22 candidate objects, fix = create them on the main thread at the start of `onCreate` (`StartStates.touch()`), with a JVM test of the mechanism and a source test for the list. Waiting for approval.

## 2026-12-07: technical debt, items 3 and 4 (unreleased)

- Maintainer: "doe 3 en 4 en werk TECH-DEBT bij". (3) Categories page open during a reload: closed on the list change and reopened through the W-002 path (`CatReloadLogic`, `AppNav.pendingVodCats`) once the home data is of the new list; `Billboard.focusCo` let go on dispose (it held the closed page). (4) Phone server tests on any free port (`PhoneImport.start(ports)`); they now pass with `adb forward tcp:8765` active.
- Checked: unit tests, release build, Lint, behaviour check (numbers in the report). Emulator (debug, synthetic list): list switch and reload while Series categories were open: page came back with the new list, remote keys, selected category kept; heap 350,211 `Item`s (before 467,099). Not on a real device.
- Found: a crash at the first composition after an install (TECH-DEBT item 25, race, not fixed).
- Emulator afterwards: main list active, test list removed, `last_refresh` restored, server stopped, reverse/forward removed, app stopped. At the start the guide preview played the provider channel BBC America for about 25 s (resume of the last channel).

## 2026-12-07: released 1.5.34 (B-060, B-061)

- On the maintainer's "go": `release.ps1 1.5.34` (1060 unit tests, Lint 0, APK 1.5.34/51 with digest `14ff5250…3921`, started in the emulator and removed, commit c40d80e), then `-Publish`: pushed, update.json (notes 207 characters) and APK links of both repositories answer, CI run 47837403515 green. Notes `docs/release-notes/v1.5.34.md`.
- Next: maintainer installs 1.5.34 on the Streamer. Watch in Settings > Diagnostics > Log: "Reload memory: …" at a reload, any "Screen blocked … s in …" line (the place names the code to look at).

## 2026-12-07: Live TV off the main thread, T-083 steps 1-4 (B-061, unreleased)

- Maintainer: "doe stap 1 t/m 4 en hernoem naar T-082". The reload task (first numbered T-079 by mistake) is now T-082 in code comments and docs.
- T-083: genres (`LiveGenre.cached` + `produceState`) and big-list bundling (`LiveLoadLogic`, "Grouping channels …", `DictLiveBundle.kt`, 13 languages drafted) in the background; `LiveBundleLogic` locks only its cache; preparation moved to `MainActivity` with `LivePrep` (shared live list); watchdog `UiWatch` → "Screen blocked X s in …". The watchdog found `freeForReload` blocking 7 s on the main thread at a reload start: moved to `Dispatchers.Default`.
- Checked: unit tests (`LiveLoadTest`), release build, Lint, behaviour check (numbers in the commit report). Emulator (debug, synthetic 68,405-channel list, "TV guide" as start page): Live TV right after the cold start, category with remote keys, no "Screen blocked". "Grouping channels …" not seen on screen. Not on a real device.
- Emulator afterwards: main provider list active from the stored list, test list removed, `last_refresh` restored (1796551319098), server stopped, reverse/forward removed, app stopped. At the cold start the app resumed the last channel (the local test channel, not the provider).
- Next: maintainer decides on a release (T-082 + T-083 together).

## 2026-12-07: reload memory, steps 0 and 1 of T-082 (B-060, unreleased)

- Maintainer approved steps 0 and 1 of `docs/tasks/T-082-reload-memory.md`. Found: every reload or refresh kept the previous list next to the new one (table in T-082); fixed with `IdentityList`, `referentialEqualityPolicy`, cache clearing and current-list reads. Emulator: after a reload on Start 354,722 `Item`s instead of 684,571.
- Checked: 1052 unit tests, release build, Lint 0 errors, behaviour check 183/0. Emulator (debug, synthetic 343,130-title list): reloads on Start and on the Series categories page, Live TV, Series browsed. Not on a real device.
- Seen: first open of Start with this list blocks ~6 s (ANR twice, also in 1.5.33; TECH-DEBT).
- Next: maintainer decides on a release; then watch "Reload memory" and the reload on the Streamer.

## 2026-12-07: released 1.5.33 (B-058, B-059)

- Maintainer chose 1 and 2, then a release. (1) Guide hints when Back stays in the guide: `DictGuideBack.kt` (13 languages, drafted), `Guide(backStays = …)`; seen in Dutch in the emulator. (2) `android:launchMode="singleTask"` on MainActivity (B-059): component start plus LEANBACK_LAUNCHER and LAUNCHER intents gave one task with one MainActivity.
- Emulator test set-up as before: `last_refresh` set to now during the test and restored (1796551319098); the provider was used briefly (last channel BBC America at the start, EPG); app stopped afterwards.
- `release.ps1 1.5.33`: 1041 unit tests, Lint 0, APK 1.5.33/50 with digest `14ff5250…3921`, started in the emulator and removed; `-Publish`: pushed (b67332e), update.json (notes 193 characters) and APK links of both repositories answer, CI run 47784001693 green. Notes `docs/release-notes/v1.5.33.md`.
- Open: a full reload of the maintainer's list while the old one is loaded stops for memory (07:56 log, started by the maintainer); needs a plan. Parse after download 170 s with playback timeouts while the old list is in memory.
- Next: maintainer installs 1.5.33 on the Streamer.

## 2026-12-07: Back stays in the TV guide (B-058, unreleased)

- Maintainer (1.5.32 on the Streamer): Back in the TV guide led to the menu with Live TV behind it (B-037 design). Chosen: the guide never closes with Back (stops at its categories), Left leads to the menu; Back in the menu on any area except "Start" opens the guide; the app exits from "Start". `GuideHomeLogic.backKeepsGuide`, `GuideHomeLogic.exitTab`; B-034 and B-037 texts updated.
- Checked: 1037 unit tests, release build, Lint 0, behaviour check 180/0. Emulator (debug, synthetic list, remote keys): see B-058. One ANR (5.4 s) on Back in the menu right after loading the 590,000-entry test list; not repeated.
- Emulator test set-up: the debug app's `last_refresh` (`ipvio_general`) was set to now during the test so the start did not download the provider list, and restored afterwards (1796551319098). The provider was still used briefly (last channel BBC America played at the start, EPG). Main list active again, test list removed, forwards removed, server stopped.
- Maintainer's 1.5.32 log (07:39-07:59): B-038 pause works; parse after download took 170 s with 3 playback timeouts (old list in memory); the 07:56 reload was started by the maintainer and failed for memory twice (load failed ParseStop): a full reload of this list next to the loaded one does not fit (open, needs a plan). 20:52: "App closed with Back" followed by three "App screen closed by the app": three MainActivity instances in one task (proposal: `launchMode="singleTask"`, manifest change, needs approval).
- Open: the guide hint "Back: to the channel, then the category, then close" still says "close" (UI string, needs a new key in 13 languages).
- Next: maintainer decides on singleTask, the reload-memory plan, the hint text, and a release.

## 2026-12-06: released 1.5.32 (B-056, B-057)

- On the maintainer's "go": `release.ps1 1.5.32` (1035 unit tests, Lint 0, APK 1.5.32/49 with digest `14ff5250…3921`, started in the emulator and removed again, commit 3895b30), then `-Publish`: pushed, update.json (notes 229 characters) and the APK links of both repositories answer, CI run 47637280234 green. Notes `docs/release-notes/v1.5.32.md`.
- Next: the maintainer installs 1.5.32 on the Streamer ("Check for updates now"). If the app drops out again, read Settings > Diagnostics > Log: "App closed with Back", "App screen closed by the app / by the system", "App opened again …", "Playlist load stopped before the end".

## 2026-12-06: app "drops out" on the Streamer: second list load on reopen (B-056, B-057, unreleased)

- Maintainer's photos of Diagnostics (1.5.31, Streamer): "Last crash: none", the in-memory log runs from 17:48 to 07:47 (so the process stayed alive), but the app screen was opened again many times; each time "Stream started (live)" + "Playlist download started (started by you …)" and 3-7 s later "Parse stopped for memory" (heap 536 MB, used 458-526 MB, 127,031 titles). No load finished since 17:48 (no "Playlist load times"), "Last memory stop" stayed at 15:13.
- Cause in the code: on a new activity with the process alive, `loadInner` skipped `fromLocal` because `rawChannels` was not empty, so `usedCache` was false and the whole list was downloaded (443 MB) and parsed again next to the one in memory; `preread` read a further copy. The start load with a plan that is not due is labelled "started by you", so B-038 did not pause it during playback (20:48:28 `ERROR_CODE_TIMEOUT`). Why the screen then closed is not proven (no crash, process alive); suspect: the app hung with a full heap and queued Back presses quit it.
- Fix (maintainer's OK for 1-4): B-056 list in memory counts as the stored list on a start (`StartupLogic.listInMemory`), `preread` skipped then, Diagnostics lines for closing (Back / by the app / by the system / config change), the reopen and a cancelled load. B-057 `ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED` retried 3 times instead of 50 (`playerMaxRetries`).
- Checked: 1035 unit tests (8 new, `AppReopenTest`), release build, Lint 0, behaviour check 178/0. Emulator (debug): synthetic 590,000-entry list, quit with Back (same pid), reopened: "App closed with Back", "App screen closed by the app", "App opened again: playlist still in memory (343130 titles) …", no download in 50 s. Junk stream: 4 errors in 10 s, then the message. Main list made active again from the stored list, test list removed, `adb reverse` removed.
- **Note:** the emulator's debug app has the maintainer's provider list again (1,211 channels). Its WorkManager refresh ("background job, plan due") downloaded the full list from the provider at 10:58-11:00 emulator time; `svc wifi disable` did not block the emulator's network. The guide (EPG) was also fetched after the switch back.
- Not tested: a real device; the "closed by the system" line.
- Next: maintainer decides on a release; then read the new log lines on the Streamer after the next "drop out".

## 2026-12-05: released 1.5.31 (B, C, Lint, VPN removal)

- Before the release: the maintainer's provider list added again to the emulator's debug app (login read from a file outside the repo; it is now the only list, DE/FR still hidden from the earlier test): 937 channels, 170,567 movies, 30,412 series, load 104.1 s (download 53.8 s, "parsed during download (used)"). BBC America played 2.5 min full screen, 0 playback errors. **The provider login was shown once in the chat by a faulty check command; the maintainer was advised to change the password if the provider allows it.**
- On the maintainer's "go": 1027 unit tests, Lint 0, APK 1.5.31/48 with digest `14ff5250…3921`, started in the emulator and removed again, notes `docs/release-notes/v1.5.31.md` (highlights 246 characters). `release.ps1` fixes on the way: git calls through `Invoke-Tool` (stderr warnings stopped the script) and `build.gradle.kts` read as UTF-8 (the version bump garbled an en dash). The first push was rejected: GitHub had two README commits (user guide, Tailscale); rebased on them, no force push, and the README line about "the WireGuard VPN of TVMS Player" changed in the release commit. update.json and the APK links of both repositories answer, CI run 47519088501 green.
- Next: the maintainer installs 1.5.31 on the Streamer ("Check for updates now"). Open small items: guide "Current list" count stale after a list switch, Live TV freeze with very large lists (TECH-DEBT), DNS section English in the Dutch UI.

## 2026-12-05: built-in WireGuard VPN removed (B-055, unreleased)

- Maintainer's OK (uses the Surfshark app on the Streamer; Android allows one VPN at a time): `AppVpn.kt`, `VpnLogic.kt`, `VpnSettings.kt`, `VpnLogicTest.kt` deleted; `VpnSection` out of Settings > General; `onVpn`, `POST /vpn` and the phone page section out of `PhoneImport`; dependency `com.wireguard.android:tunnel` and its keep rule removed; `MainActivity` deletes `ipvio_vpn` at start. Dictionary rows for the VPN texts are left in place (unused, UI strings are protected).
- Checked: 1027 unit tests green, release build, Lint 0 errors, behaviour check 173/0. Release APK 12.0 MB (25.9 MB before), no `libwg*.so`, no VPN service in the manifest. Emulator (debug): a planted `ipvio_vpn.xml` deleted after a restart, `/add` without VPN, `/vpn` 404.
- Not checked: Settings > General on screen. Moving down the menu past "Live TV" froze the app (ANR, input 5 s) with the 125,000-channel test list, the known TECH-DEBT item; a Google TV setup dialog also appeared once. Playback not tested (the debug app only has the synthetic test list; the maintainer's main list is still gone from the emulator, see below).
- Later the same day: the emulator hung (adb "offline") and was restarted. New synthetic test list on the maintainer's request (the main list's login is nowhere on the PC or in the debug app): 90,000 live, 200,000 movies, 150,000 series with 2 episodes each (590,000 entries, 113 MB, 10 languages with "NL| " style tags), served at 2.5 MB/s via `adb reverse`. Loaded in 48.2 s (download 43.1 s, "Playlist parsed during download (used)", parse after download 2.7 s); with DE/FR still hidden from the earlier test: 68,405 channels, 156,147 movies, 116,889 series. The old 125,000-channel list removed; the new one is the only list. Settings > General then checked on screen: no VPN section. Generator and server: scratchpad `scripts/gen.py`, `scripts/serve.py` (not in the repo). Server stopped and `adb reverse` removed afterwards, so a reload of this list fails until the server runs again. Seen: the guide's "Current list" row still showed 125000 right after the switch (stale count, not investigated).
- Next: maintainer's answer about the emulator playlist; then a release (B + C + Lint + VPN removal) after "go".

## 2026-12-04: step C done (B-054 parse during the download, unreleased)

- On the maintainer's OK of the plan: `GrowingFile`/`FollowInput` (`FollowInput.kt`), `ParseAheadLogic.kt`, reporting in `PlaylistDownload.downloadList`/`downloadApi` (begin, grow after a flush every 256 KB, done, fail), `ParseAhead` thread + `takeAhead` in `PlaylistStore.loadInner`, diagnostics line "Playlist parsed during download (…)". 1033 unit tests (17 new), Lint 0, behaviour check 172/0.
- Emulator (debug, local range server at 2.5 MB/s): 640,000-entry list on add: used, parse after download 0.1 s. 250,000 entries (DE/FR hidden): reload used 21-22 s vs 28.8 s with `ENABLED = false` (download 20 s both, peak Java heap 126-157 MB vs 118-157 MB); interruption → "discarded: second download" and complete load; stored download → "discarded: no download"; cancel → reader thread gone.
- Findings during the test: (1) reloading a 640,000-title list with no language hidden stops for memory (the shown list fills the heap; a test-list artefact, also without B-054); after it the next load asks the languages again (existing). (2) ANR in the Live TV tab with 125,000 live channels (`LiveBundleLogic` lock, TECH-DEBT). (3) Someone used the emulator meanwhile (tabs, "Add playlist", the language question answered with DE/FR hidden). (4) **The maintainer's main playlist is no longer in the emulator's debug app** (files `pl_809329264.*` and the list entry gone between 18:53 and 18:58 emulator time; a dialog opened at 18:57:47 just before "Add playlist"; no removal line from the app; my only `pldel` was for index 1 when the list held [main, test] and later answered `{}`). Only the test list (125,000 channels) remains; asked the maintainer. The Streamer is not affected.
- Next: the maintainer's answer about the emulator playlist; then a release (B + C + Lint) after "go".

## 2026-12-04: step B done (PlaylistStore download part split off, unreleased)

- On the maintainer's OK of the plan: lines 780-1136 of `PlaylistStore.kt` moved into `PlaylistDownload.kt` (`internal object`). A script confirmed every original line is in one of the two files; changed only: visibility (`private` → `internal` for the members the download uses, `internal set` on `phase`/`bytesRead`/`totalBytes`/`downloadDone`), the 4 callers (`PlaylistDownload.downloadWithRetry`) and `PlaylistDownload.apiKey` in `reloadFromScratch`. `xtreamApi` stays in the store. B-038 marker now points to `PlaylistDownload.kt`.
- Checked: 1016 unit tests, Lint 0, behaviour check 169/0. Emulator (debug, local range server through `adb reverse`): a 7.6 MB M3U added through the portal, server stopped after 3 MB → "Playlist download interrupted (ProtocolException after 3 MB)", the retry resumed with `Range` from byte 3,407,872, 60,000 channels loaded. Then the main list was made active again and the test list removed (one playlist, 657 channels, as before). Not tested: the uploaded-file route (the portal has no upload; code unchanged), the pause during playback (B-038), and the provider API route.
- Note: on start the debug app resumed the last channel and got HTTP 451 from the provider (existing behaviour, one request).
- Next: C (read while downloading), plan first.

## 2026-12-04: step A done (Lint clean-up, release script, unreleased)

- Lint (release) 0 errors: `Header.kt` clock reads the locale from `LocalConfiguration`; `RememberInComposition` (2) and `RestrictedApi` (3) suppressed with a reason. No behaviour change, so no new unit test; clock checked on screen in the emulator.
- `release.ps1`: prepare / `-Publish` / `-DryRun`. Dry run on 1.5.30 passed (1016 tests, Lint 0, APK and digest, emulator start check); its update.json notes equal the live 1.5.30 file. The prepare and publish phases have not run for real yet: the first real use is the next release.
- Next: B (split the download part out of `PlaylistStore`, U-4d), then C (read while downloading).

## 2026-12-04: Streamer download measured (1.5.30)

- Maintainer: "Playlist download done (443 MB)" without "compressed", "Playlist load times: download 180 s" (lines as reported). So the provider sends the list uncompressed (the app asks for gzip; it cannot force it) at about 2.5 MB/s (20 Mbit/s). No "download interrupted" line was reported. Compression is not a way to faster loading with this provider. Remaining levers: read while downloading (about 40 s), and only downloading what is shown (Xtream API per category, large change, idea only).

## 2026-12-04: released 1.5.30 (compression in the diagnostics)

- On the maintainer's "go": 1016 unit tests, Lint 7 known errors, APK 1.5.30/47 with digest `14ff5250…3921`, started in the emulator and removed again, notes `docs/release-notes/v1.5.30.md`.
- Recommended order after this (agreed list, not started): 1) read the Streamer's lines (download done + compression, load times, download interrupted, route get.php or API); 2) fix the end-of-download `ProtocolException` if it happens there; 3) release script and Lint clean-up (ByteOrderMark escapes, reasoned suppressions); 4) split the download part out of `PlaylistStore` (U-4d); 5) read while downloading. Also noted: clear provider errors (451/512), memory guard after parsing, 16 KB alignment of the WireGuard library, Media3/FFmpeg version gap, native review of drafted translations, CI Java 21 vs 25.

## 2026-12-04: compression of the playlist download (unreleased)

- The app already asks for gzip: OkHttp adds `Accept-Encoding: gzip` (no own header in `downloadList`) and unpacks it. Whether the provider uses it was unknown: added `encoding=` to the "download" log and "compressed: gzip" to the Diagnostics line (`PlaylistDiagLogic`).
- Test with the maintainer's provider from the emulator (maintainer agreed, nothing playing on the Streamer): not possible. The debug app's account loads through the provider's API (remembered `useApi`), the reload ended at once with a PlaylistError, and the provider answered playback with HTTP 451. Probing without a login gives empty error answers ("CDN PROXY SERVICE", chunked), which say nothing about compression. Not retried, to leave the provider alone.
- Next: read on the Streamer which route it uses (Diagnostics: "Xtream list (get.php) …" or "loaded through the provider's API") and, after a release, whether the download is compressed.

## 2026-12-04: load times on the Streamer

- Maintainer (1.5.29, Google TV Streamer, full reload): "Playlist load times: download 180 s, parse 40 s", about 4 minutes in total (line as reported by the maintainer, other steps not given). The download is about three quarters; the extra passes of step 1 are not in the reported line and can save little. Step 1 is on hold; next options: compression of the download, reading while downloading, and checking that daily use (start with the stored list) never waits for this.

## 2026-12-04: released 1.5.29 (load timings)

- On the maintainer's "go": 1016 unit tests, Lint 7 known errors, APK 1.5.29/46 with digest `14ff5250…3921`, started in the emulator and removed again, notes `docs/release-notes/v1.5.29.md`. Next: maintainer loads the playlist once on the Streamer and sends "Playlist load times" (and "Playlist download interrupted" if present) from the portal's Diagnostics.

## 2026-12-04: faster loading, step 0: timings per load step (unreleased)

- Plan agreed with the maintainer: step 0 measure, step 1 one check pass instead of `missesCategories` + `vodViaApi` (`LoadLogic.vodGroups`) + `scanStream`, optional step 2 the check pass during the download. Step 0 done: `PlaylistDiagLogic.LoadTimes`, Diagnostics line "Playlist load times: …" (also "(failed)"), and "Playlist download interrupted (Kind after N MB)" for retries.
- Emulator (release, fresh install, fake Xtream server on the PC with a 657 MB get.php, 4.1 M titles, choice NL = 815,000 titles): vod check 5.3 s, download 177.2 s (about half lost to a first attempt that ended in a ProtocolException after the full 657 MB), scan 7.3 s, question 36.3 s (waiting for the user), parse 25.6 s, save 1.4 s, show 0.1 s. Java heap afterwards 372 MB. On the PC's x86 the extra passes are about 13 s of 46 s of processing; on the Streamer's ARM CPU they are probably slower (not measured).
- Open observation: in the emulator nearly every app download from the Python test server ended with `ProtocolException` after the full size and was retried (once 3 times, load failed). `toybox nc` in the emulator received the full body plus headers in 59 s, so the server and network deliver it; cause not found (emulator networking with HTTP/1.0 close, or the app's client). The new retry line will show whether it happens on the Streamer with the real provider.
- Next: maintainer installs the next release, loads once, copies "Playlist load times" from the portal's Diagnostics; then decide on step 1.

## 2026-12-04: 1.5.28 on the Streamer

- Maintainer installed 1.5.28 on the Google TV Streamer through the in-app update: the playlist loads again. Open: proposal 3 (one read pass instead of scan + parse on the first load, core change, needs a plan) and the other proposals of the QA round.

## 2026-12-03: released 1.5.28 (B-052, B-053)

- On the maintainer's "go": 1013 unit tests, Lint 7 known errors, APK 1.5.28/45 with digest `14ff5250…3921`, started in the emulator and removed again, notes `docs/release-notes/v1.5.28.md`. Next: maintainer installs it on the Streamer and checks the language question; if "too large" still appears, read "Last memory stop" in the portal's Diagnostics.

## 2026-12-03: diagnostics keep the last memory stop; content mode labels translated (B-053, unreleased)

- Maintainer chose proposals 1 and 2. (1) "Nur Live TV" and the two other content mode labels had no Dutch, Croatian or Serbian text and Spanish in the Portuguese column: own columns in `DictContentMode.kt` (loaded after `DictPt6`, so they win). (2) The portal already had Diagnostics with "Copy report", but the memory line lived only in memory and was lost when the app was closed: now stored in `ipvio_crash` (`mem_stop`, `mem_stop_at`) and shown as "Last memory stop"; the "Memory" row shows heap and list budget.
- Checked: 1013 unit tests green, debug build, emulator via the portal API (Dutch): "Opslag: … · heap 603 MB · list budget 371 MB", "Laatste geheugenstop: geen", a test entry in the preferences shown after an app restart and removed again. Not checked: the Dutch label on screen, a real device.

## 2026-12-03: language question refuses far-too-big selections, "Live TV only" (B-052, unreleased)

- Cause found in the code: on the first load (new install, "Reset all") English + Dutch + untagged was parsed without asking; a large provider list stopped with "too big". The question afterwards let any selection through (yellow "very large"). Fix: verdict FITS / LARGE / TOO_BIG (`LoadLogic.fit`, limit 1.5 x budget); TOO_BIG refuses "Download" and hides "Load everything"; new "Live TV only" button (scan now counts live bytes per language, `PlaylistScan.liveBytes`) sets the content mode; the default selection that is far too big opens the question first; after a stop for memory `freeAfterTooBig` empties caches (`Mem.trim` on the main thread) and the read-ahead.
- Checked: 1011+ unit tests green (`LoadLogicTest`, `DictMemoryFitTest` new), behaviour check, release build. Emulator with the release app (fresh install, removed afterwards) and a synthetic 657 MB M3U served from the PC (no provider): question instead of the message, red text and refused "Download" for EN+NL, green for NL, "Live TV only" EN+NL loaded 35,000 channels (Java heap 27 MB), TV guide start page. Not checked: cache cleanup after a stop, Lint, Dutch screen texts, a real device.

## 2026-12-03: "too big for memory" on the Streamer; 1.5.27 released for the TV test

- Maintainer: after clearing the app on the Streamer, adding the playlist with 3-4 languages ends in "The selected content is too large for this device's memory". Cause not found yet: the Streamer portal did not answer and the provider host did not answer from the PC (all ports), so no reproduction. Code facts: list budget = 40 % of the heap / 0.65; the language question lets an over-budget choice through ("very large"), parsing stops at 85 % heap use. Suspects: content mode lost with the cleared data (before maybe "Live TV only"), or memory kept after a failed attempt. Added: a diagnostics line with heap, use, budget, hidden languages and titles when parsing stops (`LoadLogic.memoryNote`).
- Released **1.5.27** (versionCode 44) on the maintainer's explicit request to test on the TV: 1003 unit tests, Lint 7 known errors, APK 1.5.27/44 with digest `14ff5250…3921`, started in the emulator and removed again, notes `docs/release-notes/v1.5.27.md` (states the open memory issue).
- 2026-12-03: maintainer installed 1.5.27 on the Streamer through the in-app update: "now good". The "too big" message did not come back after the update and app restart; root cause still unproven (fits the "memory kept after a failed attempt" suspect).
- Next: maintainer installs 1.5.27 on the Streamer, tries again; if "too big" stays, copy Settings > Diagnostics report (or open the portal) so the memory line can be read. Then fix (language question refuses an over-budget choice and offers "Live TV only", and/or free memory after a failed attempt).

## 2026-12-03: QA round before 1.5.27; busy answer and menu label (B-050, B-051, unreleased)

- QA round (maintainer's request): today's code reviewed, 1001 tests, Lint 7 known errors (no new), English and protected checks clean, `FEATURES.md` rows for B-046 to B-049 added, emulator walk (guide, menu, Live TV, Movies, Series): no crash or ANR. Playback not tested: the provider host did not answer from the PC either (all ports), so not an app fault.
- Fixed after the maintainer's OK: B-050 "Use", "Remove" and "Reload playlist" answer `{"ok":false,"busy":true}` while a load holds the lock, the portal and `/r` say so (before: silently nothing, "Saved"); B-051 "Phone search" label on two lines ("Zoeken met je telefoon" was cut).
- Checked: 1002 unit tests, release build, `node --check` on the portal and `/r` scripts, behaviour check 162/0. Emulator (debug): during a reload a second reload answered busy, "Use" on the active list stayed OK; menu label complete, also focused. "Remove" while busy not run live (it would delete the only playlist if the timing were off); covered by the same check and a unit test.
- Open proposals (not built): status bar in the portal, per-playlist outcome, undo after bulk hide, category filters, profiles in the portal, bulk favourites, EPG overview; on the TV: "loading guide" notice, zap list, clear provider error instead of endless retries, Live TV opening on the last category.

## 2026-12-03: TV guide missing from the menu after a reset (B-049, unreleased)

- Maintainer did a reset on the Streamer: the TV guide was gone from the menu although it is the start page. Cause: `MenuLogic.DEFAULT_HIDDEN` was "4,6" (TV guide hidden since round 14) while the TV guide is the default start page since B-034; and "Reset all" also clears `menu_ver`, so the round-14 step hid the guide again. Fix: default "4" (Search only); the round-14 step runs only when an old `menu_hidden` is stored (`MenuLogic.hideGuideOnUpgrade`). Stored menus are unchanged.
- Checked: unit tests green (`MenuDefaultTest` new), release build OK, behaviour check 158/0. Emulator (debug): the menu part of a reset simulated (prefs backed up, `menu_hidden`, `menu_order`, `menu_ver` removed): the guide opened as start page, Left twice → menu with "TV-gids" shown and focused; prefs backup restored afterwards. Not run: "Reset all" itself in the emulator (it would wipe the maintainer's test state), a real device.

## 2026-12-03: portal channels leave out hidden categories (B-048, unreleased)

- Maintainer tested B-046 and B-047 in the emulator: works. Asked: categories hidden under Categories must not show on the Channels page. Done: `vchans` leaves out channels of hidden Live TV categories (search, "Without TV guide", edited channels; a category asked for by name still answers), the picker skips hidden categories and is read again on every visit. Movies and series are not on the Channels page.
- Checked: 997 unit tests green, release build OK, `node --check` OK, behaviour check 156/0. Emulator (debug, API with curl): "NL┃ NPO 1 HD" found by search, its category hidden → 0 hits, shown again → 1 hit. The emulator's Live TV had 740 of 749 categories hidden by the maintainer's own test; left as found. Not checked: the page in a browser (maintainer), Lint, a real device.

## 2026-12-03: portal categories select all / deselect all, fast hide (B-047, unreleased)

- Maintainer: a clear option to select and deselect all categories (Live TV, Movies, Series) and hide the selection fast with thousands of categories. Done: "Select all (N)" (all in view, respects the search) and "Deselect all" above the list; when most of the area is chosen the page sends the others with `inv=1` to `vhidem` (one request, one change on the TV) instead of chunks of 6.5 KB with a TV-side change per chunk. "Hide the rest" uses the same path.
- Checked: 996 unit tests green, release build OK, `node --check` OK, behaviour check 154/0. Emulator (debug, API with curl): Movies, 511 categories: `inv=1` hide all but two → 509 hidden, 2 visible, about 0.1 s; show all → 0 hidden (the state before the test). A first try failed only because the test script mangled the "┃" in the names (Windows console encoding). Not checked: the buttons in a browser (maintainer), Lint, a real device.

## 2026-12-03: portal playlist add no longer dropped (B-046, unreleased)

- Maintainer: adding more playlists through the portal did not work. Cause: `PlaylistStore.addAsync` did nothing while another load held `loadLock` (e.g. the background refresh of the large list after start), while the portal still said "loading". Fix: a queue (max 5, no duplicates) loaded one after another (`drainAdds`, own job per playlist so "Cancel" on the TV does not stop the queue); new API action `plstate` (hosts only, error text cleaned of logins); the portal shows waiting, loading and "Added"/"Not added" with the reason.
- Checked: 995 unit tests green (`PortalAddLogicTest`, `DictPortalAddTest` new), release and debug build OK, `node --check` on the portal script OK, behaviour check 151/0. Emulator (debug, API with curl): during a portal "reload" two playlists sent; both waited ~30 s, then a small public M3U was added and a broken link reported "Geen verbinding met de server."; afterwards the main list was set back and the test playlist removed. Not checked: the portal page itself in a browser (maintainer), Lint, a real device.
- Open: the portal shows only the last outcome when several playlists were queued; "Use" and "Remove" are still ignored while a load runs.

## 2026-12-02: language filter, start-up "No channels", 1.5.26 released

- B-044: "IR" is Ireland or Iran (needs a deciding word or Persian script), a hyphenated last word ("SCI-FI") is no tag; marker `~rules2` makes stored caches parse once again. B-045: Live TV no longer shows "No channels" from a stale empty home result at start-up; the "Home" row has no count.
- 1.5.26 (versionCode 43): 155 test result files green, Lint 7 known errors, release APK digest `14ff5250…3921`, started in the emulator and removed again, notes `docs/release-notes/v1.5.26.md`. Released after the maintainer's go. Not on the Streamer yet; not tested on a real device.
- Next: maintainer installs 1.5.26 on the Streamer via "Check for updates now".

## 2026-12-01: QA audit and 1.5.25 released

- QA audit (maintainer's request): portal lock holds under 60 parallel wrong codes (5 let through, rest 429); `node --check` OK; Lint 7 known errors. Found: guide Back/Left dead (fixed, `7a4958c`); archive digit key and tap seek used the server duration (fixed, `ArchivePlayLogic.digitTargetMs`); `ArchiveHlsDataSource` did not close the playlist source after a failed open, so every retry failed with IllegalStateException in DefaultDataSource (fixed). One ANR (input dispatch 5 s) while navigating categories with Gradle building in parallel; not reproduced twice; cause unknown. Open: seeking in a past `.ts` archive can stall (provider timestamps jump, e.g. 4938 s → 724 s halfway); Live TV can open on a category with 0 channels; English labels in the Dutch UI.
- 1.5.25 (versionCode 42) prepared: 975 tests, release APK 1.5.25/42 with digest `14ff5250…3921`, started in the emulator (no crash) and removed again, notes `docs/release-notes/v1.5.25.md` checked. Emulator (debug): guide Back → category → menu with a category far down; archive digit 9 on a running show stopped at the recorded end and went live (within 2 min). Released after the maintainer's go: `update.json` and all four APK links answer, CI green. Not on the Streamer yet.

## 2026-12-01: guide Back did nothing (B-040 regression since 1.5.21, unreleased)

- Maintainer: in the emulator, arrows and Back did not lead to Settings or playlists. Cause: the guide opened on a remembered category far down, but the category list started at the top, so that row was not composed; `catReq.requestFocus()` then only logs "FocusRequester is not initialized" (no exception), the guide took it as done and Back/Left did nothing. Fix: the list opens at `GuideCatLogic.firstRow(catIdx)`; `focusCats()` scrolls to the category first when it is off screen.
- Checked: 974 unit tests; emulator (debug): "NL| RADIO LIVE" remembered, app restarted, Back → category, Back → menu on "TV guide". Not released.

## 2026-12-01: sprint 2, archive playback (B-043, released in 1.5.24)

- Rule since today (maintainer): everything in the emulator first, release only after "go"; the Streamer is shared production.
- Time bar and "Ends at" from the guide length; seek stops at the recorded part. End of the recorded part of a running show: ask the archive again at the position (`ArchivePlayLogic.onEnd`). Watchdog: archive asked again at the position, only after the first picture.
- Found while testing: the archive `.m3u8` playlist sometimes took more than 30 s (provider; at other times 2-5 s): read time 45 s for that playlist only. The last piece of a running show's playlist (minute being recorded) answers 403: left out (`ArchiveHlsLogic.withoutLastPiece`).
- Checked: 973 unit tests, Lint 7 known errors (none new), release build, release APK started in the emulator and removed again. Emulator (debug): running show played on past the recorded part for 5 min; past show time bar correct. Accidental reminders from key mistakes removed from the debug app. Released **1.5.24** (versionCode 41) after the maintainer's go: 973 tests, APK version and digest checked, `update.json` and all four APK links answer, CI green. Next: the maintainer installs it on the Streamer through the in-app update.
- Still open: picture size after archive start (not seen again); archive in DualView/MediaProbe (#22).

## 2026-12-01: archive of a running show stalled; fixed in 1.5.23 (B-042)

- Maintainer saw a spinner with "From the beginning" in the emulator. Cause (measured): the provider's fresh Xtream archive is pieced together, timestamps restart in every piece, no discontinuity tag; ExoPlayer stalled after 20-40 s, the watchdog restarted from the start. `.m3u8` alone did not help; with `#EXT-X-DISCONTINUITY` added and the redirected playlist address as base (else 403) it plays.
- Provider limit: pieces are listed as 60 s but hold about 34 s of picture (live 0.66 MB per second of picture, piece 22.5 MB), so playback jumps about 26 s per minute. Not fixable in the app.
- Released **1.5.23** (versionCode 40), maintainer's OK: 960 tests green, APK version and digest checked, links and CI green. Emulator: 80 s of playback without stalling. Not on the Streamer.
- Still open (sprint 2): time bar of archive shows; at the end of the recorded part of a running show the player goes live instead of continuing; picture size after archive start (seen once in the emulator).

## 2026-12-01: research catch-up / start over / timeshift, sprint 1 done (B-041, unreleased)

- Research (no code): archive (catchup) and live rewind already exist (`Catchup.kt`, `CatchupLogic.kt`, `PlayerArchive.kt`, `LiveTimeshift.kt`); the player has "From the beginning". The maintainer's Xtream account: 1086 channels with `tv_archive` (mostly 1-3 days), server zone Europe/Amsterdam, all live streams `.ts`. Archive playback from the guide works in the emulator.
- Sprint 1 (maintainer's OK): OK on a running show with archive in the guide opens "Watch live" / "From the beginning" (`GuideOkLogic`, `OptionPopup`, existing labels). 953 unit tests green, release build OK, behaviour check 126/0. Emulator: choice shown, Back closes only the choice, "From the beginning" plays from 08:15 with "Archive", "Watch live" switches live. Not on the Streamer.
- Sprint 2 (open): time bar of archive shows uses the server duration (seen "-26:29:51" and a 73 s total that kept playing); after archive playback started from the guide the emulator showed the picture at 1280x720 top left with the old frame behind it (check on the Streamer first).
- Sprint 3 (open): the maintainer tries Settings > Live TV > "Rewind live TV" on the Streamer before anything is built.
- Released: **1.5.22** (versionCode 39) with B-040 restart persistence and B-041, maintainer's OK. 953 tests green, APK version and digest checked, `update.json` and all four APK links answer, CI green. Next: the maintainer tests B-041 on the Streamer (in-app update).

## 2026-12-01: guide category kept after a restart (B-040 extension, unreleased)

- Maintainer asked for it after the 1.5.21 test. New key `cat` in the existing per-profile prefs `ipvio_guide` (already in `Backup.NAMES` and `Profiles.SCOPED`, so backups carry it); written in the guide's `onDispose` only when it changed (not on every focus step), read in `GuidePrefs.init` through `GuideCatLogic.restore` (rejects unknown shapes, over-long values and "Current list"). No existing key changed.
- Checked: 945 unit tests green, release build OK, behaviour check. Emulator (debug): "NL| FILMS" chosen, channel picked, app force-stopped and started: guide opens on "NL| FILMS". Not on the Streamer yet. Not pushed.
- Seen in the emulator, not caused by this change: right after `dev.ps1` installed the build, the app showed "No channels yet" while the background playlist download ran; after a restart all was there (data files intact).

## 2026-12-01: TV guide remembers the chosen category (B-040, released in 1.5.21)

- Cause: the guide (`PlayerGuide.kt`) started with category index 0 on every opening, and it is composed anew each time (picking a channel closes it; Back in the player and the menu entry open a new one). Index 0 is "All channels" (menu/start page) or "Current list" (after a pick).
- Fix: `GuideCatLogic` keeps the last chosen category by a stable key (`all`, `fav`, `l:<id>`, `g:<group>`) for the app process; `guideCategories` gives each category its key; the guide opens on it (a Live TV category opened as "Current list" still wins when the remembered one lacks the playing channel). No stored data changed; not kept across a restart.
- Checked: 941 unit tests green (`GuideCatLogicTest` new), release build OK, behaviour check 121/0. Emulator (debug, remote keys): "NL| FILMS" kept after pick + Back and after reopening from the menu; "All channels" kept. Not tested on the Streamer.
- Released: **1.5.21** (versionCode 38), maintainer's OK. 941 tests green, APK version and digest checked, `update.json` and all four APK links of `TVMS-Player` and `TVMS-Streamer` answer, CI "Build APK" green. The maintainer installed 1.5.21 on the Streamer through the in-app update and confirmed B-040 there (category stays selected).

## Handoff 2026-11-30: new Windows workstation

- The maintainer now works on a **Windows 11** PC with Claude Code inside Android Studio. Working copy:
  `C:\Users\Pascal\StudioProjects\TVMS-Player` (clone of `origin/main`, commit `f49114b`). The old copy
  `C:\Users\Pascal\Documents\TVMS-Player` is not used any more; do not work in two copies.
- Installed on 2026-11-30: Temurin JDK 25.0.5.1 (`C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot`,
  `JAVA_HOME` set machine-wide), Android Studio 2026.2.2, SDK in `%LOCALAPPDATA%\Android\Sdk` (platform android-37.0,
  build-tools 36.0.0, platform-tools, emulator, system image android-37 `google_apis_playstore`). `local.properties`
  has `sdk.dir`.
- Checked: `gradlew.bat testDebugUnitTest` → BUILD SUCCESSFUL, 915 tests in 147 classes, 0 failures (run outside
  Android Studio). A first run failed with "Could not delete …\app\build\intermediates\built_in_kotlinc\…" because
  Android Studio built in the same folder at the same time (Windows file lock); not a code problem. Do not build from
  the terminal while Studio syncs or builds.
- Done 2026-11-30 (maintainer's OK): Windows block in `CLAUDE.md` section 3; `.idea/` and `.kotlin/` in `.gitignore`.
  The behaviour check found no markers on Windows (CRLF working copy of the register); fixed: `*.sh` checked out as
  LF, the script strips `\r` while reading. Result on Windows: 110 markers, 0 missing.
- Google TV emulator on Windows (2026-11-30): cmdline-tools installed, AVD `GoogleTV_34` (API 34 `google-tv` x86,
  4 GB RAM); the debug build starts there (first-start "Add playlist" screen, portal answers on port 8765). No playlist
  loaded yet.
- Streamer over adb from the Windows PC: `adb connect 192.168.1.32:5555` stays "unauthorized" even after "Always allow"
  on the TV. Next try: pair with a code (Wireless debugging > Pair device with pairing code, `adb pair IP:PORT CODE`).
- `dev.ps1` (2026-11-30): Windows version of `dev.sh`. Checked on this PC: cold start (emulator off → booted, built,
  installed, started in 31 s), warm run, portal answers 200, `stop`.
- Diagnostics report language fix (2026-11-30, unreleased, B-020): "Copy report" and the phone report translate
  labels and values (`DiagLogic.reportText`), density translated, "Screen kept on" without "onon"/"onoff"
  (`DiagLogic.awakeEntry`). 918 unit tests green; TV page checked in the Google TV emulator; "Copy report" and the
  phone page not seen. Release build not run (no keystore on Windows yet).
- Emulator report of 30 Nov 2026 (not the Streamer): B-038 waiting seen again ("waits until playback stops", then
  "started … nothing playing"); playlist download timed out once (SocketTimeoutException); 7× playback
  `ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED` at 10:57 (`UnrecognizedInputFormatException`: the provider sent no video,
  hypothesis: the one connection was in use elsewhere, unverified). The question "report 2489 channels, guide 24592"
  is answered, no bug: 300 live categories were hidden in the portal (`ipvio_ignored`, `IgnoredGroups`); the screenshot
  with 24592 was taken before that. Measured: unfiltered 24591 live, shown 2471; Live TV "All channels" and the report
  both show 2471.
- Streamer over adb: still "unauthorized" from this PC (dialog accepted twice, also after toggling USB debugging).
  Wireless debugging cannot be switched on (the Streamer is on a cable). Next: copy `adbkey`/`adbkey.pub` from the Mac.
- AGP 9.4.1 → 9.5.3 (2026-11-30, maintainer's OK, commit `cf30477`, pushed): unit tests and debug build green
  locally, CI "Build APK" green. Not run: release build, Lint, emulator check. `CLAUDE.md`, `docs/ARCHITECTURE.md` and
  `docs/TECH-DEBT.md` updated (`9595485`, pushed); older notes that name 9.4.1 stay as history. The first release build
  with 9.5.3 must check R8 (ADR 0005) and the start of the app.
- Portal management buttons (2026-11-30, unreleased, B-039, commit `f0af470`, pushed, CI green): Settings in the portal
  now has API keys (write-only), storage, diagnostics, Trakt sync/disconnect, update check, profiles, parental PIN,
  "Reset all" and the subtitle style; `/add` also offers backup and report. New files `RemoteAdmin.kt`,
  `PortalAdminLogic.kt`, `DictPortalAdmin.kt`. 933 unit tests green, Lint unchanged (7 known errors). Tested in the
  emulator (debug build) through the API and in Chrome. Not tested: "Reset all" itself, a profile switch, Trakt
  (not connected), release build, the Streamer. Open: Trakt texts are English outside German (existing TV rows);
  drafted translations not reviewed by a native speaker. The emulator's debug app has "Reachable while the app is open"
  on (fixed code 482913).
- Signing on Windows (2026-11-30): the key was found on the MacBook (`~/Documents/TVMS-Streamer-signing/`) and copied to
  `C:/Users/Pascal/keys/tvms-streamer-release.jks`; `keystore.properties` in the project root. Digest checked:
  `14ff5250…3921`. The maintainer should keep a second copy (USB stick or password manager).
- Released: **1.5.20** (versionCode 37) from Windows: B-039 and the diagnostics language fix. 933 unit tests green,
  APK digest and version checked, release APK started in the emulator (fresh install, no playlist; portal and playback
  not tried with this build). `update.json` and both APK links of `TVMS-Player` and `TVMS-Streamer` answer, CI green.
- Streamer: the maintainer installed 1.5.20 there through the in-app update (2026-11-30). adb from this PC still
  "unauthorized" (also after a new connect); options: copy `~/.android/adbkey*` from the MacBook to
  `C:/Users/Pascal/.android/`, or revoke USB debugging authorizations on the Streamer and accept the PC again.
- Emulator after the release: the release app (installed fresh for the start test, no playlist) was removed again; only
  "TVMS Player Dev" is there, debug build 1.5.20 (versionCode 37) with the real playlist. The debug app offers the
  GitHub release as an update and refuses it ("belongs to another app"): expected, its package has the `.test` suffix.
  The portal answers only while the app is on screen (after `dev.ps1` the Google TV home screen was in front once).
- Next step: test the portal management cards on the Streamer (portal address and code from the phone card there).
  Other open items below (top item: confirm on the Streamer that B-038 stops "Connection lost – retrying").

## Current state (2026-11-29)

- Released: **1.5.19** (versionCode 36): playlist downloads log their reason; on a one-connection subscription
  automatic downloads wait for / pause for playback (B-038, `PlaylistGateLogic`). Emulator tested (wait seen, pause of a
  running download not seen). 915 unit tests green. Note: the tag v1.5.19 was created on 5c15215 (before the code commit
  422a646) because the first push failed (Telegram.dmg had been committed by mistake and was removed from the commit);
  the APK in the release is the correct 1.5.19 build.
- Released: **1.5.18** (versionCode 35): Live TV hidden in the menu = every way to Live TV opens the TV guide; with the
  guide as start page Back/Left out of the guide leads to the menu with the focus on the start page entry, Back there
  exits (B-037). Dutch home row texts. Emulator tested. 911 unit tests green. The maintainer should set Live TV hidden
  and TV guide visible in Settings > Menu on the Streamer.
- Released: **1.5.17** (versionCode 34): every plain TV setting in the portal (B-036, `PortalSettings`, `PortalLists`,
  API `orders`/`ordermove`/`ordershow`), foldable sections, main menu and home row order. Not in the portal on purpose:
  parental PIN setup, API keys, reset, Trakt, profile management. Emulator + browser tested. 909 unit tests green.
  Open: some home row titles have no Dutch translation (shown in English).
- Released: **1.5.16** (versionCode 33): faster navigation (B-035). Measured on the Streamer, Live TV channel list,
  animations on: janky 31 % -> 14 %, p50 29 -> 18 ms, p90 150 -> 48 ms, GPU per quiet frame 22 -> 4 ms. Remaining:
  p95 ~100 ms spikes while new rows and logos load (not measured in detail). 905 unit tests green.
  The open "navigation speed" item below is done by this release.
- Released: **1.5.15** (versionCode 32): new logo (source `docs/brand/logo.jpeg`; banner, adaptive icon, legacy icons
  and in-app mark generated from it); "TV guide" default start page; with it Back never leaves the guide (exit from the
  guide, Left from its categories opens the menu, B-034). Emulator tested; Home button and Google TV banner not seen.
  900 unit tests green.
- Released: **1.5.14** (versionCode 31): with start page "TV guide" the guide is the home screen (B-034,
  `GuideHomeLogic`): Back on a live channel reopens it, Back in the menu and the Home button open it, Back through the
  guide leaves the player to Live TV. Emulator tested (Home button not). 896 unit tests green.
- Released: **1.5.13** (versionCode 30): "TV guide" as start page (B-032, `SettingsLogic.START_GUIDE` = 5, opens the
  guide in the player on the last channel, over Live TV); "Show all" tile at the end of the category preview grid
  (B-033). Both tested in the emulator only. 892 unit tests green.
- Released: **1.5.12** (versionCode 29): "Home" can be hidden in Settings > Menu (B-031, first visible entry takes its
  place; tested in the emulator); main menu entry "EPG" renamed to "TV guide" (key `TV-Guide`). 886 unit tests green.
- Open: navigation speed on the Streamer. Measured in the Live TV channel list (gfxinfo): 31 % janky frames, p50 29 ms,
  p90 150 ms; time is spent on the render thread (draw/GPU), not in composition. Suspect: `LiveBackdrop` full-screen
  offscreen cross-fade (700 ms) and `LiveNowPanel` Crossfade after every focus move; held-key throttle 110 ms
  (`LiveHold`). Next measurement: Animations "Off" in Settings > Design and color, same 30 s scroll, compare.
- Released: **1.5.11** (versionCode 28). Updates need one press again (`AppUpdate.install` adds
  `FLAG_ACTIVITY_CLEAR_TASK`; tested on the Streamer). The country pass of the background detection runs without the
  badge (B-030). Settings > Diagnostics > Log now shows playlist download start/end (with "while playing" or "nothing
  playing") and stream starts (with "while the playlist loads"). 877 unit tests green, behaviour check green, CI checked
  after the push.
- 1.5.10 (versionCode 26): B-029 extended ("Home" hideable, 8 entries; Back from the player opens Live TV).
- Streamer: wireless debugging on (192.168.1.32); it ran the test build 1.5.10-test (versionCode 27) and should be
  offered 1.5.11.
- Open, by priority:
  1. "Connection lost – retrying" while watching. Hypothesis: a playlist download (about 81 MB, a second provider
     connection) overlaps with playback on a one-connection subscription (seen 11:15, a stream started during a
     download). Confirm with the new diagnostics lines. If confirmed, option B: abort a background playlist refresh when
     playback starts on a one-connection account (touches `PlaylistStore`, needs an approved plan).
  2. UI freezes of 1 to 2.5 s on the Streamer around stream starts and after parsing; heap near 165 of 189 MB. Reported,
     not worked on.

## State 2026-11-28

- Released: **1.5.8** (versionCode 24) on `PasVanEDEV/TVMS-Player`, with the portal settings page (B-028); `update.json`
  carries `notes` again. The maintainer had 1.5.7 offered on the Google TV Streamer. All work is on `main`, pushed; working tree clean.
- Done today (TVMS fork): own name, logo and update channel; English/Dutch default (B-025); management portal (B-024)
  with bulk hide, "only these countries", drag order, account check, fixed code; hide and rename channels (B-023);
  subscription end warning and connection limit dialog (B-026); TV guide link and own logo per channel (B-027);
  update address fallback; refactoring U-3b and U-4a; 31 unused declarations removed; repository renamed.
- Checks: 851 unit tests green; behaviour check 63 markers, 0 missing; every feature tested in the Google TV emulator
  with the maintainer's real playlist (24,423 channels after the language default) and guide. Not tested on the real TV
  unless stated in the register.
- Open items, by priority:
  2. Upload a logo file from the laptop (now only a picture address).
  3. Guide reload path of B-027 (guide channel not kept yet) not seen in a test.
  4. Refactoring U-4b to U-4e (`LiveTab`, `HomeScreen`, `PlaylistStore`, `PlayerScreen`) – each as its own step.
- The maintainer may rename the project folder to `~/Documents/TVMS-Player`; Claude Code memory then has to be copied
  to the new project folder (`~/.claude/projects/-Users-pascalveijden-Documents-TVMS-Player/memory`).

## Earlier entries

Last update: 2026-11-26, fourth round. T-070 (`docs/tasks/T-070-device-performance-setting.md`): setting "Device performance" (Automatic / Weak device / Strong device) in Settings > General, maintainer's choices recorded in the task file. New files `DevicePerfLogic.kt`, `DevicePerf.kt`, `DictT070.kt`; `Look.motion` is now the level in use (stored choice `Look.motionChoice`, same key). New key `device_perf` in `ipvio_general`. JVM tests 15/15 (with T-069d/e). Not built, not device tested. Next: maintainer runs the 7 steps in the task file.

Last update: 2026-11-26. Branch `claude/nifty-pasteur-ubd26z` (from `dev` bc952a1). Maintainer's request: start, screen changes and scrolling as fast and smooth as possible without breaking anything.

- T-069 (`docs/tasks/T-069-screen-open-and-start-speed.md`): programme search off the main thread and without a map of the whole playlist; Live TV, its start view, the player's channel list, title lists (language choices) and category pages reuse the work of the last visit (`ScreenCacheLogic.kt`, `LastResults`); search index 3 s after the list is shown; 18 more settings files opened in parallel at start. New caches are emptied by `ScreenCaches.clear()` on low memory and on every playlist change.
- Changed files: `ScreenCacheLogic.kt` (new), `SearchScreen.kt`, `LiveTab.kt`, `PlayerLive.kt`, `BrowseScreen.kt`, `CategoriesScreen.kt`, `MainActivity.kt`, `StartupLogic.kt`, `Profiles.kt`, `Mem.kt`; test `ScreenCacheLogicTest.kt` (new); docs `CHANGELOG.md`, `docs/TESTING.md`, this file.
- Checks: `ScreenCacheLogicTest` + `StartupLogicTest` 10/10 (Kotlin 2.0.21 compiler bundled with Gradle 8.14.3, JUnit 4.13.2); syntax check of the 10 changed Kotlin files: no syntax errors. Not run: Gradle, type check of Android files, device test, measurements.
- 26 Nov, second round (maintainer asked to work on points 2 and 3 of the open decisions): T-069b home screen kept composed, hidden and not laid out, under a detail or person page (`HomeKeepLogic`, `KeepAliveBox` in `MainActivity`, `hidden` in `HomeScreen`, `FocusReturn` in `Nav.kt`; rollback `HomeKeepLogic.ENABLED = false`); tile images and "Because you watched" kept for the next build (`HomeLookCache`). T-069c movie source index for Play (`MovieSourcesLogic.kt`, `Sources` in `Playback.kt`). JVM tests 17/17 (`HomeKeepLogicTest`, `MovieSourcesLogicTest`, `ScreenCacheLogicTest`, `StartupLogicTest`); syntax check without errors.
- Highest risk: D-pad focus with the hidden home screen (test steps 11 to 16 in the task file). Not built, not device tested.
- 26 Nov, third round (maintainer: start with points 3 and 4 of the second idea list): T-069d fade-in 160/110 ms (before 380/220), scrolling 200/260 ms (before 280/380), `focusSoon` instead of fixed focus waits on the navigation path, Live TV panels follow sooner; T-069e start buffer 1.0/1.25/1.5 s (before 1.5/2/2.5 s), automatic buffer steps down after 5 clean playbacks (`BufferLogic.afterPlayback`, new key `buf_clean` in `ipvio_settings`, `PlayerScreen` reports each playback). JVM tests 7/7 (`MotionTimingTest`, `BufferRelaxTest`); syntax check without errors.
- Still open: Drive token decryption at start; idea list items 1 (prefetch series episodes), 5 (start snapshot), 6 (parallel home data), 7 (image prefetch), 8 (recorded baseline profile), 9 (jank counter); hint text of the buffer setting (new dictionary rows).
- Next: maintainer builds, runs the 26 device test steps in the task file, sends the "Start:" and "Opened …: N ms" lines from Settings > Diagnostics > Log.

Earlier entry, 2026-11-25:

Last update: 2026-11-25. Branch `claude/modest-johnson-415uuv` (from `main` f6270c3). Maintainer's priorities: 1. users see fewer channels, movies and series than the provider sends, and EPG matching; 2. speed (start, screen changes, playlist switch without loading screen).

- T-067 (`docs/tasks/T-067-missing-content-and-epg-matching.md`): same-name series no longer merged (first keeps its ID), partial Xtream `get.php` lists loaded through the API, load report in Settings > Diagnostics > Log, XMLTV matching by normalized ID and channel name.
- T-068 (`docs/tasks/T-068-instant-playlist-switch-and-parser-speed.md`): playlist switch keeps the screen when memory allows; parser about 30 % faster on the JVM.
- Checks: 491/491 tests of the 75 JVM-runnable test classes (Kotlin 2.0.21 compiler downloaded into the scratchpad, JUnit 4.13.2). Not run: Gradle, device. Android files not compiled here.
- Next: maintainer builds and runs the test steps in both task files; sends the "list has N entries" and "Playlist switch … ms" lines from the diagnostics log. Speed work after that only from device measurements ("Opened …: N ms" lines, T-056).
- ID note: T-055 to T-066 were taken by branch `claude/exciting-johnson-9gi5zn`; this work was renumbered from T-058/T-059 to T-067/T-068 on 25 Nov 2026.

Last update: 2026-11-23. Four user issues (Fire TV) analysed, no app code changed, plans only:

Last update: 2026-11-24 (issue review, branch `claude/exciting-johnson-9gi5zn`). Done: T-055 (#152, same cause as #67): a tap on a Live TV category or on "Search channels" now sets the category (`LiveTab.kt`, 2 lines). Not built, not device tested. Findings, no code change:
- **PR #40 and #70 (fork `browanoncoder`) were closed on 16 Nov without a merge.** Their issue comments say "fixed" for #67, #10, #25, #28, but `CuelessMkvExtractor`, `TapSeekLogic` and `MkvSeekLogic` do not exist in the code. #10 (MKV without Cues) and #25 (tap-to-seek) are therefore still open in the code. Porting touches the player core: needs approval (CLAUDE.md section 6).
- #109 is already fixed in the code (`HomeScreen.kt`, commits `fc824dc`, `494f00d`); close after a device check.
- #112 (playlist vanishes): `Secrets.key()` swallows every exception, so a short keystore failure at start looks like an empty list. T-027 only stops overwriting the unreadable list. Needs logcat from the Fire TV and approval for a storage change.
- No code yet for #125, #27, #23, #145, #131, #130, #151, #84, #146, #118 (a reply is enough).
- Done after that (branch `claude/exciting-johnson-9gi5zn`, all not built, not device tested):
  - T-056 (#112): `Secrets.key()` never replaces an existing key alias (`SecretsLogic`, 3/3 JVM tests); the empty home screen says when the saved playlist cannot be read (`PlaylistStore.unreadable`, row in `DictEn1`, 5/5).
  - T-057 (#130): alert delay options up to 120 s. The switch and delay already existed (Settings > Sports Hub). Per-team switch not done.
  - T-058 (#125): the home row "Recently added" uses the added date like the page (`RecentSortLogic.newestN`, 6/6).
  - T-059 (#27): the Genre pill shows the opened genre category. Switching category through the pill is not done.
  - Syntax check of the changed Kotlin files with the compiler bundled in Gradle: no syntax errors (no Android classes here, so no type check).
  - T-060 (#10, #25): ported from the closed PR #40: MKV seeking without Cues (`CuelessMkvExtractor`, `MkvSeekLogic`) and tap-to-seek on the timeline (`TapSeekLogic`); 10/10 JVM tests. Touches `PlayerScreen.kt`: needs a review. Only these two parts of #40 were taken over.
  - #131: no code change. On Live TV Left opens the channel list by design; Left/Right seeking is for movies and episodes. Decision for the maintainer.
  - T-061: search with the filter "Persons": Down reaches the people results (`firstKey` fallback "pe"). Not device tested.
  - T-062: implemented after the maintainer's decisions (24 Nov): fewer Live TV player buttons, rewind/forward buttons (seek step; archive for catch-up channels, buffer otherwise), own button list in Settings > Live TV (`ipvio_playerbtns`, in the backup). 11/11 JVM tests. Touches `PlayerScreen.kt`: needs a review. Several points are unverified on a device (see the file).
  - T-063 (#96): switch "Genre categories in Live TV" (Settings > Live TV, key `genres` in `ipvio_livetv`, default on). 3/3 JVM tests. Movies and Series already have "Automatic genres" (off by default).
  - T-064 (#145): M3U categories from `tvg-group`, other letter case, single quotes and `#EXTGRP:` lines (`M3uGroupLogic`, 6/6; parser tests 8/8). Cause not confirmed; Xtream/Stalker unchanged. Question for the reporter drafted in the file, not posted.
  - T-065 (#151): option "Combine seasons" (Settings > Playlists > Series, default off): Xtream series that a provider lists season by season become one series (`SeasonMergeLogic`, pseudo code `~merge` in the hidden set, `lazyParts`, `LazySeries`). Changes the series id while on. 26 JVM tests. Touches the IPTV core: needs a review. The reporter's provider type is unknown (hypothesis).
  - T-066 (#146): option "Tunneled playback (Live TV)" (Settings > Player > Source & quality, key `tunneling` in `ipvio_playback`, default off; `TunnelingLogic`; `applyTunneling()` in `PlayerScreen.kt`). Media3 API not compiled here. Needs a review and a device test.
  - #84: no code change. One sentence and a screenshot ("can't play series"); the maintainer asked on 22 Nov whether it works now, no answer. Needs the provider type and what is shown.
  - 25 Nov: replies posted on every open issue except #110 (28 comments, "update coming soon" where a fix is in the branch). Still no fix and no cause: #73 (memory estimate for a large Xtream list, persists on 1.4.9), #104/#84 (Strong8K: episodes of Xtream series do not show; look at `XtreamApi.walkEpisodes` / `episodeList` next), #108 (Connection lost). Open statements to check: #129 says the Play Protect review will be looked at.
  - 25 Nov (earlier): comment drafts for 15 issues in `docs/tasks/ISSUE-COMMENTS-2026-11-25.md` (not posted); device test plan in `docs/tasks/DEVICE-TEST-PLAN-2026-11-25.md`. 518 JVM tests ran green (15 test files need Android and were not run). English check: no German text in docs.
  - Comments posted on #131 and #118 (24 Nov 2026) as dictated by the maintainer.
- Open: #118 can be answered (the per-playlist reload button exists since 1.4.5); #131 not analysed; #130, #67, #109 can be closed after a device check.
- Next: maintainer decides on the PR #40 port (#10, #25) and tests T-055 to T-059 on the device.

Earlier entry, 2026-11-23. Four user issues (Fire TV) analysed, no app code changed, plans only:

- T-051 sound of the previous channel keeps playing: not reproduced, candidates listed (`docs/tasks/T-051-audio-after-channel-change.md`).
- T-052 setting for Up/Down in Live TV: plan, default proposed = current behaviour, maintainer decides (`docs/tasks/T-052-live-up-down-setting.md`).
- T-053 "Because you watched" row empty: needs playlist size and TMDB check from the user (`docs/tasks/T-053-because-you-watched.md`).
- T-054 Fire TV freeze while zapping: highest priority. Suspect is the per-channel 512 MB live buffer when zapping fast (unverified). Test steps for the maintainer in the file (`docs/tasks/T-054-freeze-when-zapping-history.md`).

Next: maintainer runs the T-054 test steps and answers the questions in T-051 and T-053. Then approve plans for the code changes (protected player core, CLAUDE.md section 5). Not built, not device tested.
T-051 stage 3 (branch `claude/adoring-noether-pf4asf`, based on `test/combined-2026-11-23`): fixes for the maintainer's test build of 23 Nov 2026 (missing movies on Xtream, playlist menu, edit window focus and scrolling, search layout). Details and test steps in `docs/tasks/T-051-section-playlists.md`, section "Stage 3". JVM tests 34/34 (run here with the compiler bundled in Gradle). Not built with Gradle, not device tested. Search screen rebuilt from the sketch uploaded in the chat (see `docs/tasks/T-051-search-handoff.md`, third round). **Open:** compare the search screen with the sketch on the device; confirm on the device whether the missing movies were the Xtream `get.php` case.


T-036 (done, committed `dd4c17a`): this file, the archive, `/start`, `/new-task`. Task file `docs/tasks/T-036-workflow-state-and-commands.md`.

T-037 (done, commit `5cdea91`): `/protected-check` and the release-notes skill, each with a check script in `.claude/scripts/`. Task file `docs/tasks/T-037-protected-check-release-notes.md`.

T-038 (done, in the branch commit after `5cdea91`): `/english-check`, report only, with `.claude/scripts/english-check.sh`. Task file `docs/tasks/T-038-english-check.md`. T-039 (done, in the branch commit after `7778f0f`): inventory of German text outside `Dict*.kt`, report `docs/quality/german-strings-2026-11-22.md`. About 700 lines outside the translation keys, by word-list estimate. T-040 (done, in the branch commit after `fff53a8`): option C of T-039 — 21 docs and the archive translated to the English dictionary labels. T-041 (stage 1 of option A, in the branch commit after `9638dba`): 16 English rows in `DictEn1.kt`, registered in `Lang.kt`, JVM test `DictEn1Test`, CHANGELOG entry. Not built, not device tested. T-042 (stage 2a, same branch, after the T-041 commit): 9 English patterns in `DictEn2.kt`, test `DictEn2Test`. T-043 (measurement, no code change): the lookup already covers nouns in templates and name-value fragments. Lookup port in `.claude/scripts/i18n-lookup.py`. T-044 (same branch): 2 rows for Stalker portal messages (`DictEn3.kt`), test `DictEn3Test`. T-045 (decided 22 Nov 2026, in the branch): `DictW` and `DictPlW` registered in `Lang.kt`, existing rows keep priority; no existing English value changes. Not built, not device tested. Decisions (22 Nov 2026): fallback for other languages stays English; the 7 CHANGELOG lines in released sections stay unchanged (section 18). T-046 (stage 3, in the branch): the 27 English-only rows are translated into 10 languages (drafted, not reviewed by a native speaker). Open: native review, build and device test of T-041 to T-046., and whether other languages should keep German as the fallback for new rows (currently English). And 7 CHANGELOG lines in released sections (section 18). No app code changed.

T-047 (faster start, branch `claude/pensive-galileo-i3tza8`): language dictionary parsed in a background thread, thread-safe `Lang` load, silent refresh 4 s and catch-up 5 s after the stored list is shown. Task file `docs/tasks/T-047-first-start-speed.md`. JVM tests ran (18/18). Not built with Gradle, not device tested, nothing measured. Next: maintainer builds, runs the steps in the task file, compares start time.

T-048a (playlist edit window, same branch): row with Reload + Edit, window with Apply/Cancel, Reload of other lists in the background. Task file `docs/tasks/T-048-playlist-manage-page.md`. T-048b (refresh plan per playlist) is in the same branch: new file `ipvio_plrefresh` (not in the backup, open decision), worker and start use the plan of each list. JVM tests 37/37. Not built, not device tested. Next: maintainer builds and runs the steps in the task file.

T-049 (sports alert jump, Sports Hub settings page, 26 more competitions off by default, own DNS) is in the same branch, see `docs/tasks/T-049-sports-vpn-dns-trakt-batch.md`. VPN and Trakt are not started. JVM tests 67/67, not built, not device tested.

Release 1.4.8 (versionCode 14) prepared on 22 Nov 2026 at the maintainer's request ("GO"): version bump, CHANGELOG section, `docs/release-notes/v1.4.8.md`, in-app What's new. **Open: Trakt** (T-049g, needs the maintainer's Trakt API app: client ID and secret; plan T-031). Not device tested.

## Release state (from git log, 2026-11-22)

- Latest release: **1.4.7** (`versionCode` 13), merged into `main` (PR #144, merge `ef3d17e`) and `dev` (PR #143, merge `09fcc2a`). Release notes: `docs/release-notes/v1.4.7.md`.
- Releases since the old log: 1.4.5 (category scrolling, Sublists page removed, T-034 performance), 1.4.6 (settings tabs, Reload button per playlist, refresh translation, Live TV addresses without `/live/`), 1.4.7 (Live TV playback over agreed http, instant playlist switch from memory, English diagnostics).
- The CHANGELOG marks these changes as "Not device tested yet". Device results are not recorded in the repository.

## Open device tests and decisions

The full list with test steps is in `docs/tasks/WORK_STATE-history.md`, section "Open problems". Its status is from 21 Nov 2026 and is not re-verified. Main items:

- Playlist mode switch, demo mode, favorites reorder (T-014/T-018), settings reset: device tests were pending in the old log.
- T-024 (R8 over the whole app): not built, not device tested when last recorded. Rollback is `enable = false`.
- T-015 (update check), T-014 (first-start update card), T-026 (playlist cache), T-028 (private categories), T-033 (stream info): device tests pending.
- T-006 and T-009 (backup): device checks pending.
- Maintainer decisions open: PR #40 (conflicts with `main`), T-010 and T-012 (Stalker, against on-demand loading), `ipvio_plmode` in the backup, T-004 (quality baseline: ktlint, detekt, Lint on the maintainer's machine), removal of the sublist load filter in the IPTV core (needs its own approval).

## Task IDs

- Highest ID in `docs/tasks/`: T-070. **Next free ID: T-071** (use `/new-task`, which checks this).
- IDs used by more than one file: T-009, T-014, T-026, T-027, T-032. The files are not renamed here, because the old log and other task files refer to them by name. Renaming needs a decision.

## Conventions

- One branch and one PR per change, into `dev`. Merge into `main` only through release PRs (`CLAUDE.md` section 16).
- Protected areas (`CLAUDE.md` section 5) and approval list (section 6) apply before any change.
- The assistant cannot run Gradle or test on a device. Every change ends with test steps for the maintainer.
