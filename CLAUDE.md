# CLAUDE.md – TVMS Player

Working rules for AI-assisted changes to this repository. Read this file first in every session, then
`docs/tasks/WORK_STATE.md`.

## 1. Project

- **TVMS Player**: free, open-source IPTV player (GPL-3.0) for Google TV, Android TV and Fire TV, made for the remote.
- Owner and maintainer: **PasVanEDEV**. Repository: `PasVanEDEV/TVMS-Player` (renamed from `TVMS-Streamer` on
  2026-11-28; GitHub redirects the old addresses, and installed apps up to 1.5.5 still use them).
- Origin: a modified version of IPVIO Stream (GPL-3.0). GPL-3.0 section 5 requires the one origin line at the end of
  `README.md`; keep it. Do not add other references to the original project.
- Application ID `com.pasvanedev.tvmsstreamer` (debug build: suffix `.test`, name "TVMS Player Dev"). The Kotlin package
  stays `com.ipvio.stream`: it is internal only, and renaming it touches every file and the manifest components.
- Stack: Kotlin, Jetpack Compose without material3, Media3/ExoPlayer, OkHttp, Coil, WorkManager. AGP 9.5, Gradle 9.6,
  JDK 25, compileSdk 37.
- The maintainer uses the app on **one Google TV Streamer** with a large Xtream playlist (subscription with one
  connection). Judge features by their value on that setup.
- The app is in active use. Existing features and user data must be preserved. Persistence: SharedPreferences and app
  files (no database).

## 2. Principles

1. Refactor, do not rewrite.
2. Protect user data and user-visible behaviour first.
3. Every change needs a technical reason. Do not restyle working code.
4. Do not invent classes, dependencies or architecture. Mark anything unverified as **unverified**.
5. Prefer the smallest change that solves the problem.
6. One task, one problem. Do not mix unrelated issues.

## 3. Environment

Since 2026-11-30 the maintainer works on a **Windows 11** PC (Claude Code inside Android Studio). Only one working copy
is used: `C:\Users\Pascal\StudioProjects\TVMS-Player`.

- Windows environment: `JAVA_HOME` = Temurin JDK 25 (`C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot`,
  set machine-wide), SDK in `%LOCALAPPDATA%\Android\Sdk` (`sdk.dir` in `local.properties`), `adb` from
  `%LOCALAPPDATA%\Android\Sdk\platform-tools`, `aapt2` and `apksigner` from `build-tools\36.0.0`.
- Windows commands: `gradlew.bat testDebugUnitTest`, `gradlew.bat assembleRelease`. Do not run Gradle from the terminal
  while Android Studio syncs or builds (Windows file locks: "Could not delete …\app\build\…").
- Windows emulator: AVD `GoogleTV_34` (`system-images;android-34;google-tv;x86`, TV 1080p, 4 GB RAM,
  `hw.keyboard = yes` in its `config.ini` so the PC arrow keys, Enter and Esc work as the remote), installed with
  `cmdline-tools\latest\bin\sdkmanager.bat`. Start: `emulator.exe -avd GoogleTV_34 -no-snapshot-save -gpu host
  -dns-server 1.1.1.1,8.8.8.8`, then `adb -s emulator-5554 install -r app\build\outputs\apk\debug\app-debug.apk`.
  Use `-s emulator-5554`, not `-e`, while a network device is connected.
- `.\dev.ps1` is the Windows `dev.sh`: starts `GoogleTV_34` if needed, builds, installs, starts the debug app and
  forwards port 8765; `.\dev.ps1 stop` stops the emulator.
- Emulator video with `-gpu host` (2026-12-02): after a channel switch the emulator window can flicker between the old
  and the new channel, while the guest picture (`adb exec-out screencap`) and `dumpsys media.resource_manager` show one
  stream and one video codec. A host GPU artefact, not an app bug: it is gone with `-gpu swiftshader_indirect`.
- Windows emulator pitfalls: the portal answers only while the app is on screen (after `dev.ps1` the Google TV home
  screen was once in front: `adb shell am start -n com.pasvanedev.tvmsstreamer.test/com.ipvio.stream.MainActivity`).
  The debug app ("TVMS Player Dev", package suffix `.test`) offers the GitHub release as an update and refuses it
  ("belongs to another app"): expected. Do not leave a release app installed next to it without saying so (the
  maintainer took the empty one for a lost playlist). An emulator started with `-qt-hide-window` is invisible unless
  Android Studio shows it in "Running Devices" (setting Tools > Emulator > "Launch in the Running Devices tool window");
  otherwise use the normal window of `dev.ps1`.
- Download tests without the provider (2026-12-04): serve a synthetic M3U from the scratchpad with a small Python server
  that supports `Range` and a throttle (2.5 MB/s = the Streamer's provider speed), make it reachable with
  `adb -s emulator-5554 reverse tcp:8000 tcp:8000` (address `http://127.0.0.1:8000/…` in the app), add it with POST
  `/send` (`code`, `url`), and read the result from `/api/plstate` and `/api/diag`. Afterwards make the main list
  active again (`plmain`), remove the test list (`pldel`, never on the only playlist) and run `adb reverse --remove-all`.
  Keep test lists realistic: the emulator's debug app hides no language, so 640,000 shown titles fill the heap and a
  reload then stops for memory; 125,000 live channels make the Live TV tab freeze (ANR, `TECH-DEBT.md`). The portal has
  no upload: `/upload` works only while the phone page is open on the TV.
- Player tests without the provider (2026-12-07, T-085): a test M3U with public test streams (two HLS live channels
  from `test-streams.mux.dev` and Apple's `bipbop` example, a movie path under `/movie/` that the local server
  redirects (302) to an HLS movie so the app files it as a movie, two short MP4 episodes `S01 E01` / `S01 E02` from
  `test-videos.co.uk`), served and removed like the download tests. No archive this way: archive tests still need the
  provider. Read the screen as text with `adb exec-out uiautomator dump /dev/tty` (Compose texts are in it) instead of
  many screenshots. Timing pitfalls: the player's controls hide after a few seconds, so keys sent in a later command
  can reach the video instead (OK shows the controls again, Right opens the TV guide); with "TV guide" as start page
  Back on a live channel opens the guide in the player (B-034), not the main guide. Settings changed for a test
  (subtitle colour, clock, tech info) must be set back.
- The maintainer may use the same emulator during a test (tabs, dialogs, the language question). Check the state
  (`/api/pls`, `/api/diag`) before and after a test, and report changes that were not caused by the test commands. On
  2026-12-04 the main playlist of the debug app disappeared during a test without a removal command from the test.
- Streamer from Windows: `adb connect 192.168.1.32:5555` stays "unauthorized"; install releases there through the
  in-app update (Settings > About TVMS Player > "Check for updates now").
- Release on Windows: `sha256sum` in Git Bash prints a leading `\` before the hash of a Windows path; take the hash
  without it (cross-check with `certutil -hashfile TVMS-Player.apk SHA256`). Never print the values of
  `keystore.properties`; read the passwords in a script when `keytool` needs them.
- Windows signing (since 2026-11-30): `keystore.properties` in the project root (git-ignored), key file
  `C:/Users/Pascal/keys/tvms-streamer-release.jks` (certificate digest in section 12). Never commit either.
- `.idea/` and `.kotlin/` are local IDE/compiler folders and stay out of git.
- Git checks out text as CRLF on Windows (`core.autocrlf=true`); `*.sh` stays LF (`.gitattributes`) and the
  `.claude/scripts` checks run in Git Bash (`bash .claude/scripts/behaviour-check.sh`).

The MacBook setup below still applies when the maintainer works there:

- Environment for Gradle: `JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home`,
  `ANDROID_HOME=$HOME/Library/Android/sdk`, `PATH` with `$ANDROID_HOME/platform-tools`.
- Unit tests: `./gradlew testDebugUnitTest`. Release build: `./gradlew assembleRelease` (signed with the local key from
  `keystore.properties`; the key itself lives outside the repository).
- adb port forwards no longer break the unit tests (since 2026-12-07 the phone-server tests use any free port); the
  release steps still remove them first.
- Emulator: AVD `GoogleTV_34`. `./dev.sh` starts it (with fixed DNS servers), builds, installs and starts the debug
  app; `./dev.sh stop` stops it. The release APK can be installed over the emulator's release app to test with the
  maintainer's real playlist. The portal is reached with `adb forward tcp:8765 tcp:8765` and `http://127.0.0.1:8765/`.
- Emulator pitfalls: after a tap the emulator is in touch mode, so the first remote key only enters key mode; zsh does
  not split unquoted variables (`${=var}`); a full reload of all languages of the 443 MB playlist can stop with "memory".
- Not possible: testing on the real Streamer, unless the maintainer enables wireless debugging there.
- Compose focus pitfall: `FocusRequester.requestFocus()` on a `LazyColumn` item that is not composed only logs
  "FocusRequester is not initialized" and does nothing. Scroll the item into view first (B-040 regression in 1.5.21).
- Never report tests as passed unless they were run. Say which checks ran, which ran only in the emulator, and which
  did not run.

## 4. Language

- Everything in the repository is in **English**: comments, KDoc, identifiers, file names, test names, commit messages,
  README, CHANGELOG, `docs/`, release notes.
- The conversation with the maintainer is in **Dutch**.
- **UI texts:** the German text is the translation key (`I18nCore`). New texts get a dictionary file with all 13
  languages: a main block `key¦en¦tr¦bs¦hr¦sr¦es¦fr¦it` plus own columns for nl, ar, pl, zh, pt (`loadColumn`), registered
  in `Lang.kt`, with a test that every key is in every column (examples: `DictPortal.kt`, `DictAccount.kt`,
  `DictGuideLink.kt`). Mark drafted translations as "not reviewed by a native speaker".
- **No German terms on GitHub.** In the CHANGELOG, README, docs and release notes quote the English label from the
  dictionaries, never the German key.

## 5. Protected areas (no change without an approved plan)

- **SharedPreferences names and keys**: `ipvio_*` (inherited, never rename) and `tvms_*` (`tvms_portal`,
  `tvms_account`, `tvms_chlinks`). Renaming loses user data.
- **Stored file names, cache formats, backup JSON keys** (`Backup.kt`, list `NAMES`). Profile files use the suffix
  `_p<ID>`; profile 0 uses the original names. Per-profile stores are listed in `Profiles.SCOPED`.
- **Manifest components** and any class referenced by name.
- **Phone and portal routes**: `/` (portal), `/add` (playlist page), `/api/<action>` (GET and POST), `/r` (phone
  remote), `/send`, `/b/CODE`.
- **UI strings** (translation keys, section 4).
- **Player and IPTV core**: `PlayerScreen.kt`, `PlaylistStore.kt`, `PlaylistDownload.kt`, playlist sources (Xtream,
  Stalker, M3U), EPG.

## 6. Approval required before implementation

- Storage format changes with any risk to user data.
- Changes to signing, authentication, secrets handling, or phone-to-TV transfer.
- Removing any feature.
- Large changes to the player or IPTV core.
- Adding, removing or upgrading dependencies.
- Gradle restructuring or new modules.
- New CI workflows, or automatic formatting of the whole project.
- Anything with a visible effect on existing users: describe it first; for larger UI work show a sketch first.
- **Pushing, publishing a release, and outward-facing GitHub changes** (repository name, description): only after the
  maintainer's explicit OK in the chat for that action.

## 7. Tasks and workflow

`ANALYZE → PLAN → APPROVAL → IMPLEMENT → VALIDATE → DOCUMENT → REPORT`

- **Analyze:** read the relevant code, find callers, note risks. Do not analyse the whole codebase for a single task.
- **Plan:** list affected files and the reason for each change. Large features and refactorings: plan first.
- **Implement:** keep unrelated code untouched. Pure logic goes into `*Logic` objects without Android imports.
- **Validate:** unit tests, a release build, and an emulator check of the changed screens (with remote keys where focus
  matters). Syntax-check the portal JavaScript with `node --check` after changes to `PortalPage.kt`.
- **Behaviour check (mandatory, section 7a).**
- **Document:** `CHANGELOG.md` (`## Unreleased`), the affected file under `docs/`, the behaviour register.
- **Commit** locally with an English message ending with the co-author line. Push only with approval (section 6).
- **Report** to the maintainer in Dutch: what changed, what was tested and where, what is open.

## 7a. Behaviour register (mandatory)

`docs/BEHAVIOUR-REGISTER.md` lists the user-visible behaviours that must survive code changes (B-001 … B-061; the
TVMS entries start at B-021).

- Every new feature or changed behaviour gets an entry (expected behaviour, code markers, test steps) in the same change.
- Every change: run `.claude/scripts/behaviour-check.sh` (fails when a marker is gone). When code moves to another
  file, update the marker's file in the register.
- Removing a behaviour needs approval; its entry is removed in the same change.
- A marker check is not a device test. Say "tested in the emulator" or "not tested on a real device".

## 8. Session handoff

- Before ending a session, update `docs/tasks/WORK_STATE.md`: what was done, the released version, open items, next step.
- Start a new session by reading `CLAUDE.md` and `docs/tasks/WORK_STATE.md`. Do not repeat analyses recorded in `docs/`.

## 9. Subagents

- Only for large, clearly separated read-only questions, with a precise brief. No parallel edits to one file.
- Results are checked by the main agent before use. Simple tasks: no subagents.

## 10. Security rules

- No API keys, passwords, tokens or payment links in source code, logs or chat. Never commit `secrets.properties`,
  `keystore.properties` or key files.
- When probing the provider (curl, logcat), remove user name and password from every URL shown in chat or files.
- Validate input from playlists, portal and phone requests and backups (lengths, http/https only for addresses).
- Do not weaken security settings to make a build pass.
- Known items:
  - Portal and phone pages use plain HTTP in the local network.
  - Access code: 4 digits, new per server start; with "Reachable while the app is open" a fixed 6-digit code
    (`tvms_portal`, not in backups). Lock for one minute after 5 wrong codes.
  - The portal CSP allows images from http/https (channel logos); scripts and styles stay inline-only.
  - `Secrets` falls back to plaintext on devices without an Android keystore.

## 11. Quality tools

Android Lint (release) is the main check: 0 errors since 2026-12-04 (the 7 former ones fixed or suppressed with a
reason, `docs/TECH-DEBT.md`); new errors must not slip in. No blanket suppressions, no project-wide auto-formatting without approval.

Method sizes (since 2026-12-07, T-085): Android leaves methods above about 10,000 dex code units uncompiled (the
emulator logs "Method exceeds compiler instruction limit"). `bash .claude/scripts/method-sizes.sh [APK] [LIMIT]
[COUNT]` lists the largest app methods of the release APK and fails above the limit; `release.ps1` prints the top
three and warns. In 1.5.36 the largest is `PlayerScreen` with 6,891 (`HomeScreen` 6,502, `LiveTab` 6,031).

## 12. CI

- `.github/workflows/build.yml`: unit tests and a debug build on every push to `main`. Must be green after a push.
- `.github/workflows/release.yml`: **manual only** (`workflow_dispatch`). It needs signing secrets that are not on
  GitHub; it checks the release certificate digest `14ff52508dfb47fad5d5bace51740224327e26ff749af7e0b9aca8e5422d3921`.
  Releases are published from the maintainer's machine (Windows or MacBook, section 16).
- Changing either workflow needs approval.

## 13. Documentation

In `docs/` (English), kept in line with the code: `ARCHITECTURE.md`, `DIAGRAMS.md`, `adr/`, `FEATURES.md` (feature
table, also player, guide and archive), `BEHAVIOUR-REGISTER.md`, `PHONE.md` (phone pages and the management portal),
`SETTINGS.md`, `SUBTITLES.md`, `GOOGLE_DRIVE.md`, `FAQ.md`, `SECURITY.md`, `TESTING.md`, `TECH-DEBT.md`,
`REFACTORING-PROGRESS.md` (steps U-1 to U-5; U-3b, U-4a and part 1 of U-4d done), `RELEASE.md`, `release-notes/vX.Y.Z.md`, `tasks/`.
`CHANGELOG.md` and `README.md` at the root. Documentation must describe the actual code.

## 14. Uncertainty

Read the code first; do not guess. Ask before risky decisions. When several options exist, recommend one.

## 15. Where things are (TVMS additions)

- **Management portal** (B-024): page `PortalPage.kt` (Kotlin raw string, so the JavaScript avoids `$` and template
  literals), server `PhoneImport.kt` (`portal` hook, POST `/api/`), actions in `RemoteHub.kt`, `RemoteMore.kt`,
  `RemotePortal.kt`, pure parts in `PortalLogic.kt`.
- **Channels:** hide and rename `ChannelEdits.kt` (B-023), guide link and own logo `ChannelLinks.kt` (B-027),
  hidden live categories use the ignore filter `IgnoredGroups` (`g:LIVE|…`, `c:LIVE|id`).
- **Languages:** English and Dutch by default, applied once (`LoadLogic.defaultHidden`, `LangFilter.defaultApplied`, B-025).
- **Account:** end of subscription and connection limit `AccountWatch.kt`, `AccountLogic.kt` (B-026).
- **Updates:** `AppUpdate.kt`, `UpdateLogic.kt`; a broken custom update address falls back to the built-in one.
- **TV guide:** `PlayerGuide.kt`; remembered category (also after a restart) `GuideCatLogic.kt` (B-040), OK on a
  running show ("Watch live" / "From the beginning") `GuideOkLogic.kt` (B-041).
- **Archive playback:** archive URL `CatchupLogic.kt` (a running show is requested as `.m3u8`), playlist rewrite
  `ArchiveHlsDataSource.kt` + `ArchiveHlsLogic.kt` (B-042), time bar, play on and stall retry `ArchivePlayLogic.kt`
  (B-043). Provider facts behind this:
  - fresh archive pieces restart their timestamps, but the m3u8 has no `#EXT-X-DISCONTINUITY`;
  - the playlist URL redirects, so pieces must resolve against the redirected URI (otherwise 403);
  - the piece of the minute being recorded answers 403;
  - the playlist can take more than 30 s (own 45 s read timeout).
  Test archive changes with a show that started minutes ago, and play at least two minutes.
- **Player screen split (T-085):** `PlayerScreen` keeps its state and local functions; the settings panels, the
  messages and overlays above the video and three groups of effects are the unchanged content of the non-inline
  `PlayerPanelHost`, `PlayerOverlayHost` and `PlayerEffects` (`PlayerPanelHost.kt`), so each compiles to its own
  method. `Box`, `Column` and `Row` are inline: code in them counts towards the calling method. New code in
  `PlayerScreen` goes into one of these blocks where it fits; check with `method-sizes.sh`.
- **Playlist loading:** `PlaylistStore.kt` (state, cache, language question, `loadInner`), download, retry and resume,
  API fallback and cut-off checks in `PlaylistDownload.kt` (moved unchanged on 2026-12-04; it imports the store members
  it uses, which are `internal`). Parse during the download (B-054): `FollowInput.kt` (`GrowingFile`, `FollowInput`),
  rules in `ParseAheadLogic.kt` (off switch `ENABLED`), `ParseAhead` + `takeAhead` in `PlaylistStore.kt`; the
  downloads report `begin` / `grow` / `done` / `fail`. Measured on the Streamer (1.5.29/1.5.30): 443 MB uncompressed
  at about 2.5 MB/s, download 180 s, parse 40 s; the provider does not compress (the app asks for gzip).
  Diagnostics lines for loads come from `PlaylistDiagLogic.diagLine` ("Playlist download done", "Playlist load
  times", "Playlist parsed during download").

## 16. Branches and releases

- One branch: `main`. Work is committed there locally; it is pushed only with the maintainer's OK. No force pushes.
- **Emulator first (maintainer, 2026-12-01):** the Google TV Streamer is shared production. Every change is tested
  completely in the emulator first (changed screens with remote keys; playback at least two minutes, with a fresh archive
  for archive features); a release is published only after the maintainer's "go", and only then reaches the Streamer.
  Never ask to test on the Streamer first.
- **Release steps** (only after the maintainer said to publish):
  1. Raise `versionCode` and `versionName` in `app/build.gradle.kts`; CHANGELOG: `## Unreleased` → `## X.Y.Z
     (versionCode N)` with a new empty `## Unreleased` above; write `docs/release-notes/vX.Y.Z.md` (section 18).
  2. `adb forward --remove-all`, then `./gradlew testDebugUnitTest assembleRelease lintRelease`; all tests green, Lint 0
     errors, the release APK started in the emulator. Uninstall the release app from the emulator afterwards (section 3).
  On Windows `.\release.ps1 X.Y.Z` does steps 1 (version and CHANGELOG; the notes must exist) to 3 plus the emulator
  start check and the local commit; `.\release.ps1 X.Y.Z -Publish` does steps 4 to 7. Each phase only after the
  maintainer's OK; `-DryRun` runs the checks without changing anything. `-Publish` refuses when the last commit is not
  the release commit: commit fixes found between the two phases after the publish (1.5.36).
  3. Check the APK: `aapt2 dump badging` (version) and `apksigner verify --print-certs` (digest from section 12).
  4. Commit, `git push origin main`.
  5. `update.json` next to the APK: `versionCode`, `versionName`, `"apk": "TVMS-Player.apk"`, `sha256` of the APK,
     `minSupportedCode` 0, `mandatory` false, and `notes` = the four highlight lines of the release notes joined with
     " · " (at most 300 characters; the update dialog on the TV shows them).
  6. `gh release create vX.Y.Z -R PasVanEDEV/TVMS-Player --target main --title "TVMS Player X.Y.Z"
     --notes-file docs/release-notes/vX.Y.Z.md TVMS-Player.apk update.json TVMS-Streamer.apk` (the last one is a copy
     of the same APK, so the old Downloader link keeps working).
  7. Check: `update.json` via `releases/latest/download/` of both `TVMS-Player` and `TVMS-Streamer` shows the new
     version, both APK links answer 200, and the "Build APK" run on GitHub is green.
- Downloader link for the TV: `https://github.com/PasVanEDEV/TVMS-Player/releases/latest/download/TVMS-Player.apk`.
- On the TV, "Check for updates now" (Settings > About TVMS Player) checks at once; the start check runs at most every
  10 minutes, so a quick restart may not offer the update.

## 17. Tests for every change

- Every feature, bug fix or change of behaviour in `app/src/main` comes with a test in
  `app/src/test/java/com/ipvio/stream/`. If that is not possible (device-only behaviour), say so and test it in the
  emulator.
- Test names are in English. Put logic that can run without Android into `*Logic.kt` files.
- Dictionary files get a test that every key is translated in every column.

## 18. Release notes

Whenever a release is prepared, write the release notes in the same change:

1. **CHANGELOG.md:** see section 16, step 1. Do not rewrite older sections.
2. **`docs/release-notes/vX.Y.Z.md`** from `docs/release-notes/TEMPLATE.md`:
   - Written for users: no task IDs, class names, file paths or build internals.
   - English only; quote English UI labels, never German keys.
   - The first four bullets under the first heading are the highlights (also the `notes` of `update.json`).
   - State known limits honestly ("tested in the emulator, not yet on a real TV").
   - Say whether the update keeps user data and whether it must be installed by hand.
3. **Report** which notes file the release uses.
