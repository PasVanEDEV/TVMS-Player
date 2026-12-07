# Technical debt

Source: refactoring audit of 2026-11-11, section 6 (state at commit `b65e838`, tag `V1.3`), plus findings from sections 1, 3 and 5. Line counts are from the audit; they change as files are split (P5). File references are to `app/src/main/java/com/ipvio/stream/`.

## Large files

| File | Lines |
|---|---|
| `PlayerScreen.kt` | 1870 |
| `SettingsHub.kt` | 1356 |
| `PlaylistStore.kt` | 1185 |
| `HomeScreen.kt` | 972 |
| `HomeParts.kt` | 891 |
| `SportLeague.kt` | 857 |
| `DetailScreen.kt` | 813 |
| `Boomer.kt` | 679 |
| `Store.kt` | 676 |
| `LiveTab.kt` | 622 |
| `PlayerGuide.kt` | 617 |

Planned split order (P5, each with tests and approval): `SettingsHub`, `LiveTab`, `HomeScreen`/`HomeParts`, `PlaylistStore`, `PlayerScreen` last.

## Other items

| # | Item | Detail | Planned |
|---|---|---|---|
| 1 | Layer boundary | `PlayerLogic.kt` imports Media3 (`PlayerLogic.kt:3-8`); `PlayerLogicTest`, `PlayerBufferTest`, `CoreLogicTest` are not plain JVM tests | before P5 |
| 2 | Meaningless names | `UpdateLogic.kt` contains `UpdateLogic`; tests `TechTextBufferTest` to `LangTagDetectTest` | P4 |
| 3 | Scattered storage access | 32 own `prefs(c)` helpers; no central list of store names | later (see [ADR 0003](adr/0003-shared-prefs-no-database.md)) |
| 4 | ~~Incomplete backup~~ | Fixed in T-006: `ipvio_dual`, `ipvio_live`, `ipvio_newep`, `ipvio_importedlists`, `ipvio_resumelog` are now in `NAMES`. Still not in the backup: caches and secrets, and `ipvio_plmode` (content mode per playlist address, added in PR #41, not profile-scoped); whether it belongs in the backup is undecided | done (T-006) |
| 5 | Outdated comment | "9 languages" (`PhoneImport.kt:40`); the app has 10 | P2 |
| 6 | R8 keep rules in a clean-up folder | `app/src/main/_to_delete_keepRules/` is committed; see [ADR 0001](adr/0001-no-r8-for-now.md) | later |
| 7 | German text outside UI strings | about 136 German comment lines in 44 files (many in tests); also `AndroidManifest.xml`, `app/build.gradle.kts:41, 60-61`, `gradle/libs.versions.toml:1`, `res/xml/file_paths.xml:2`; some test names (e.g. `handySeiteInDerSpracheDesHandys`). Heuristic count; full list comes in P4 | P2, P4 |
| 8 | Global state | 179 `object` singletons in 110 files; global Compose states; no ViewModel, no DI | later (no change planned) |
| 9 | Flat package | 162 files in one package | later (target structure in [ARCHITECTURE.md](ARCHITECTURE.md)) |
| 10 | Dependencies declared inline | versions in `app/build.gradle.kts`; version catalog holds only two plugins | later |
| 11 | Undeclared direct use | `androidx.core` (FileProvider) and lifecycle are used without own declaration (`AppUpdate.kt:10`, `PlayerScreen.kt:76-77`) | later |
| 12 | Media3 and FFmpeg decoder versions differ | 1.11.1 vs `1.9.0+1`, not tested on a device | later |
| 13 | Unused BuildConfig fields | `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` (`app/build.gradle.kts:46-47`). Kept for 1.4 | none |
| 14 | Lint check disabled | `UnsafeOptInUsageError` is off globally (`app/build.gradle.kts:85-87`) | later |
| 15 | CI | actions pinned to major tags (`@v6`, `@v7` since 2026-12), not SHAs; Java 21 in CI vs toolchain 25 (`build.yml:13-28`, `gradle-daemon-jvm.properties`); the run is green after each push | later (approval needed) |
| 16 | Lint findings | 9 errors (3 ByteOrderMark in `ListImport.kt:19, 38` and `XtreamLogic.kt:183`), 203 warnings, 10 hints (baseline 2026-11-11) | after baseline |

## Measured 2026-11-28 (local build: JDK 25, AGP 9.4.1, Google TV emulator API 34)

First run with a real Android SDK; the numbers above are from the 2026-11-11 audit.

**Tests:** 806 unit tests, all green. 6 tests in `PhoneImportTest`/`PhoneTransferTest` fail when port 8765 is taken
(for example by `adb forward tcp:8765`), because the server then moves to 8766 while the tests expect 8765. Test fragility, not an app bug.

**Size, growing since the audit:**

| File | 2026-11-11 | 2026-11-28 |
|---|---|---|
| `PlayerScreen.kt` | 1870 | 2002 |
| `PlaylistStore.kt` | 1185 | 1998 |
| `SettingsHub.kt` | 1356 | 1820 |
| `HomeScreen.kt` | 972 | 1147 |
| `SearchScreen.kt` | – | 1053 |
| `LiveTab.kt` | 622 | 877 |

323 Kotlin files / 62,700 lines in one package (70 dictionary files, 13,400 lines). `object` singletons: 273 (was 179).
Own `prefs(c)` helpers: 47 (was 32). `runCatching`: 388 uses; many swallow errors without a log line, which makes field bugs hard to trace.

**Android Lint (debug):** 11 errors, 307 warnings, 21 hints (was 9 / 203 / 10).

| Lint ID | Where | Assessment |
|---|---|---|
| ByteOrderMark (3) | `ListImport.kt:19, 38`, `XtreamLogic.kt:200` | Intentional invisible BOM character inside a string literal; replace by the escape `"\uFEFF"`. Trivial |
| RestrictedApi (3) | `MainActivity.kt:76, 82` | False positive (`super.dispatchKeyEvent` in an Activity) |
| RememberInComposition (2) | `PlayerGuide.kt:604`, `PlayerPanels.kt:214` | `getOrPut` on a remembered map; harmless, could be silenced with a reason |
| RememberReturnType (1) | `LiveTab.kt:136` | `remember { LiveQuality.init(ctx) }` used as "run once"; works, but not idiomatic |
| NonObservableLocale (2) | `Header.kt:333, 335` | Clock format does not follow a language change until recomposition; minor |
| StaticFieldLeak (11) | `LiveSync`, `Recorder`, `RemoteHub`, `StalkerMore`, `TlsFallback` | Objects keep a Context; harmless when it is the application context (to verify per file) |
| SetJavaScriptEnabled (2) | `TrailerDialog.kt:108`, `TrailerPreview.kt:156` | Needed for trailer playback; check that only trusted URLs load |
| UseKtx (222) | everywhere | Style only |

**Dependencies with newer versions:** Gradle 9.6.0 → 9.9.3, Kotlin Compose plugin 2.2.10 → 2.4.21,
Compose BOM 2026.09.00 → 2026.11.01, WorkManager 2.10.0 → 2.12.0, OkHttp 4.12.0 → 5.5.1 (major), org.json.
Upgrades need approval (CLAUDE.md section 6).

**Fork-specific (this copy):** ~~the in-app updater points to the upstream repository~~ resolved: `AppUpdate.kt:46, 49`
point to `PasVanEDEV/TVMS-Player` and the application ID is `com.pasvanedev.tvmsstreamer` (checked 2026-12-07).

## Resolved since the audit

- 2026-11-28: ByteOrderMark lint errors (escape `\uFEFF` instead of the literal character); WireGuard tunnel updated to 1.0.20260102, `libwg*.so` checked: LOAD segments 16 KB aligned.
- 2026-12-05: WireGuard tunnel library removed with the built-in VPN.

- Documentation drift: `docs/REFACTORING-PROGRESS.md`, `docs/tasks/WORK_STATE.md` and `docs/SECURITY.md` did not exist; added in T-005.
- `PhoneImportTest` expectation for 10 languages (T-001).
- `LangTagDetectTest.parsesTraktJsonTolerantly` red because `org.json` is a stub in unit tests: test dependency added (T-001b, commit `75e1892`).
- `*.apk` not ignored in `.gitignore` (T-003).

Not debt (checked): `BuildStamp` in `Brand.kt` is already removed.

## Review 2026-11-28 (1.5.6)

Measured in the Google TV emulator (API 34) with a real playlist (24,423 channels, 79,279 movies, 15,973 series after the
English/Dutch default):

- Cold start to the first frame: about 0.4 s (`am start -W`). Stored playlist on screen: 1.7 to 1.9 s. A Google TV
  Streamer is slower than the emulator on a Mac; not measured on the device.
- Release build: R8 on, resource shrinking on, library baseline profiles in the APK (`assets/dexopt/baseline.prof`) and
  `ProfileInstallReceiver` present, so a sideloaded APK gets compiled profiles too.
- Background work at start: update check (3 s), account check (B-026), Trakt (8 s), sport alerts (10 s), genre recognition
  (device-dependent delay, pauses during playback and now also while the remote is used; home picks it up at most every 45 s).

Android Lint (release): 8 errors, all existing and not crashes: `RestrictedApi` ×3 (`MainActivity.dispatchKeyEvent`,
false positive), `NonObservableLocale` ×2 (`Header.kt` clock format), `RememberInComposition` ×2 (`PlayerGuide.kt`, map is
remembered), `RememberReturnType` ×1 (fixed in 1.5.6). 280+ warnings, mostly `UseKtx` (style).

Open (needs a decision, not done):

| Item | Why not now |
|---|---|
| App-specific baseline profile (own code) | needs a Macrobenchmark module = Gradle restructuring (CLAUDE.md section 6) |
| Package `com.ipvio.stream` | internal only (not visible to users); renaming touches every file and manifest components, protected |
| Storage names `ipvio_*` | protected: renaming loses user data |
| OkHttp 4.12 → 5.x, Compose BOM 2026.11, Gradle 9.9 | dependency upgrades need approval |
| Full reload of all languages of a 443 MB list stops with "memory" in the emulator | the English/Dutch default (1.5.5) avoids it; a streaming parser for the API path would be the real fix |

## Found 2026-12-04: Live TV tab blocks with very many live channels

Emulator, synthetic list with 125,000 live channels: an ANR ("Input dispatching timed out"). The main thread waited in
`LiveBundleLogic.bundle` (called from `LiveTab`) for the lock held by a background coroutine (`HomeScreen.kt:312`) that
was still bundling all channels (`baseNameNow`, regex per name). Not related to B-054; with the maintainer's list (657
live channels) it does not occur. Possible fix: do not wait for the lock on the main thread (show the unbundled list
until the bundling is done). **Resolved 2026-12-07 (T-083 step 2, B-061):** the lock guards only the cache; big lists
are bundled in the background.

## Found 2026-12-07: reload memory (T-082)

- Opening Start for the first time with 343,130 titles blocks the main thread for about 6 s in the emulator (Choreographer "Skipped 349-377 frames"); the system closed the app twice with an ANR. Same in 1.5.33 without the T-082 changes. Not measured on the Streamer. Cause measured the same day: the Live TV area computes the genre rows (`LiveGenre.split`, regular expressions over 68,405 channels) on the main thread when the background preparation of the home screen has not finished yet; it does not happen when that preparation came first. **Resolved 2026-12-07 (T-083, B-061)**: genres and bundles in the background, preparation in `MainActivity`; a watchdog writes "Screen blocked X s in …" to the diagnostics log. It also found `freeForReload` (T-082) blocking 7 s on the main thread at the start of a reload (moved off it).
- ~~A category page that is open during a reload keeps showing (and holding) its snapshot of the previous list until it is left (seen: about 94,000 titles of the series area).~~ **Resolved 2026-12-07:** the movie/series categories page is closed on a list change and opened again with the new list (`CatReloadLogic`, the W-002 path); the static `Billboard.focusCo` (position of the focused card) also held the closed page and is now let go when the card leaves. Emulator: 350,211 `Item`s after a reload on that page (was 467,099).
- Compose keeps the last layout of a lazy list in its `LazyListState`, also after the list left the screen; that layout holds the item content lambdas and with them the screen's lists. T-082 renews such states after a list change (`RowStates.renewUnused`, the home screen states when no home screen is composed).

## Measured 2026-12-07 (1.5.33 plus T-082 steps 0-1)

**Size of the largest files** (lines):

| File | 2026-11-28 | 2026-12-07 |
|---|---|---|
| `PlayerScreen.kt` | 2002 | 2071 |
| `PlaylistStore.kt` | 1998 | 1878 (download part moved to `PlaylistDownload.kt`) |
| `HomeScreen.kt` | 1147 | 1186 |
| `SearchScreen.kt` | 1053 | 1059 |
| `HomeParts.kt` | – | 945 |
| `LiveTab.kt` | 877 | 917 |
| `SettingsHub.kt` | 1820 | 564 (split into own files) |

365 Kotlin files / 67,689 lines in `app/src/main`, one package. 230 files declare an `object`. Own `prefs(c)` helpers:
37 files. `runCatching`: 400 uses (was 388). No `TODO`/`FIXME` comments.

**Android Lint (release):** 0 errors, 309 warnings: `UseKtx` 229 (style), `AutoboxingStateCreation` 20,
`ConfigurationScreenWidthHeight` 15, `DefaultLocale` 11, `ApplySharedPref` 11, `StaticFieldLeak` 10,
`ModifierParameter` 10, `UsableSpace` 5, `NewerVersionAvailable` 3, `SetJavaScriptEnabled` 2 and a few single ones.

**Still open from the lists above:** items 1-3, 6-15 of "Other items"; item 17 (`PlayerScreen` above the compiler
limit); ~~the `PhoneImportTest` port fragility~~ (resolved 2026-12-07: the tests start the server on any free port, `PhoneImport.start(0..0)`; on Windows a wildcard bind to 8765 succeeded next to an `adb forward`, and the test then talked to adb); dependency upgrades.

**Task numbers:** T-079, T-080 and T-081 are used in code comments and dictionary names (`DictT079` profile PIN,
`DictT080` trailer, `DictT081` phone report) without a task file. The reload-memory task first took T-079 by mistake and
was renamed to T-082 on 2026-12-07 (code comments and `docs/tasks/T-082-reload-memory.md`). T-083 is the Live TV
task (done); T-084 is the start crash (item 25, done); T-085 the `PlayerScreen` split (item 17); next free number: T-086.

## Review 2026-12-07 (1.5.34)

Measured: `PlayerScreen.kt` 2071 lines (item 17 still open), `PlaylistStore.kt` 1880, `HomeScreen.kt` 1179,
`SearchScreen.kt` 1059, `HomeParts.kt` 945, `LiveTab.kt` 931; 370 Kotlin files / 67,890 lines; no `TODO`/`FIXME`.
Lint (release): 0 errors, 309 warnings (unchanged).

| # | Item | Detail | Planned |
|---|---|---|---|
| 25 | ~~Crash at the first composition (race)~~ **Resolved 2026-12-07 (T-084):** the portal request thread created the objects; `StartStates.touch()` creates them on the main thread first | Seen once in the emulator (debug, 2026-12-07 15:12, right after an install while a script polled the portal `pls` every 2 s): `IllegalStateException: Reading a state that was created after the snapshot was taken` in `IgnoredGroups.getVersion` ← `PlaylistStore.filterVer` ← `PlaylistStore.getChannels` ← `AppContent` (`MainActivity.kt:284`). An `object` with Compose state (`IgnoredGroups.version`) was first created on another thread while the first composition ran. Which thread is **unverified** (candidates: the portal server thread started in `onCreate` with "Reachable while the app is open", the `list-preread` thread). Possible fix: touch the state objects that `filterVer` reads on the main thread before `setContent` | done (`docs/tasks/T-084-start-state-race.md`) |
| 26 | Diagnostics log in memory only | "Screen blocked …" (B-061) and the other lines are lost when Android closes the app for "not responding" | later |
| 27 | "Grouping channels …" not seen on screen | B-061 state only covered by unit tests ("All channels" hidden in the test menu, the preparation was faster) | check on a device |
| 28 | Title list on top of a categories page during a reload | the categories page then stays open with the previous list until Back (`CatReloadLogic.closeOnListChange` leaves it, so Back still leads to it) | later |
| 29 | Language columns at the start | "Screen blocked 2.0 s in I18nCore.applyColumns" once at a cold start (emulator, debug, 2026-12-07) | measure on the Streamer |

## Split of PlaylistStore, part 1 (2026-12-04)

`PlaylistStore.kt` 2,111 → 1,755 lines: download, retry and resume, the API fallback and the cut-off checks moved
unchanged into `PlaylistDownload.kt` (399 lines). Cost: about 17 store members went from `private` to `internal`.

## Lint clean-up 2026-12-04

Android Lint (release): 0 errors (was 7). `NonObservableLocale` (2, `Header.kt` clock): the locale is now read from
`LocalConfiguration`, so a change of the system language redraws the clock; same value as before. `RememberInComposition`
(2, `PlayerGuide.kt`, `PlayerPanels.kt`) and `RestrictedApi` (3, `MainActivity.dispatchKeyEvent`): false positives,
suppressed on the line with a comment that gives the reason. ByteOrderMark had already been fixed (`"﻿"` escapes).
`release.ps1` stops a release on any Lint error.

## Review 2026-12-01 (1.5.23)

Android Lint (release): 7 errors, the known ones (`RestrictedApi` ×3, `NonObservableLocale` ×2, `RememberInComposition` ×2;
the `PlayerGuide.kt` one moved to line 621), 311 warnings, 21 hints. No finding in the files added today
(`GuideCatLogic`, `GuideOkLogic`, `ArchiveHlsLogic`, `ArchiveHlsDataSource`). 960 unit tests green.

| # | Item | Detail | Planned |
|---|---|---|---|
| 17 | ~~`PlayerScreen` too large for the runtime compiler~~ **Resolved 2026-12-07 (T-085)** | ART logs "Method exceeds compiler instruction limit: 24330" for the `PlayerScreen` composable (2029 lines): the method is not compiled and runs interpreted, which can make the player UI slower on a weak device. Not measured on the Streamer. 2026-12-07, release 1.5.35 (`dexdump`): 13,672 code units, still above the usual 10,000 threshold; after T-085 step 3: 6,891, below the threshold | done: `docs/tasks/T-085-player-screen-split.md` (steps 0-3) |
| 18 | ~~Archive time bar~~ | the player shows the duration the server reports (seen "-26:29:51" and 73 s for a 100-minute show) instead of the guide times | done (B-043) |
| 19 | ~~End of the recorded part of a running show~~ | the archive of a running show ends where the recording was when it was requested; the player then goes live and skips what was recorded meanwhile | done (B-043) |
| 20 | ~~Watchdog restarts an archive from the start~~ | correction: `player.prepare()` does nothing while buffering; the 220 s jump came from the `.ts` timestamps. Since B-043 the watchdog asks the archive again at the position (after the first picture) | done (B-043) |
| 21 | Picture size after an archive start from the guide | seen once in the emulator: picture 1280×720 top left with the old frame behind it; not reproduced later | check in sprint 2 |
| 22 | Archive rewrite only in the main player | `ArchiveHlsDataSource` is in the `PlayerScreen` data source chain only; `DualView` and `MediaProbe` build their own chains, so an archive of a running show there would still stall (unverified whether they ever play archive) | when needed |
| 23 | Provider archive gaps | the fresh Xtream archive of the maintainer's provider lists 60 s pieces with about 34 s of picture; playback skips about 26 s per minute. Not fixable in the app | none (provider) |
| 24 | Test with shared global state | `GuideOkLogicTest` loads dictionaries into the global `I18nCore`; other dictionary tests do the same, so the order of test classes could matter | later |

Process (1 Dec 2026): 1.5.22 was released with "From the beginning" that stalled on a fresh archive; the emulator check had used an older archive and only 75 s of playback, and the release build itself was not started in the emulator. Since then (maintainer): everything is tested in the emulator first, playback at least two minutes, and a release only after the maintainer's go; the Google TV Streamer is shared production.
