# Releasing a new version

TVMS Player checks the latest GitHub release once a day and offers the update in the bell at the top right.
It reads `update.json`, a small file you attach to every release (section 3). Without that file it falls back to the GitHub API.
Android installs an update **over** the old app (and keeps playlists, favorites, history and settings) only if
both APKs are signed with **the same key**. Lose the key and every user has to uninstall and start from scratch.

## 1. One-time: the signing key

### If version 1.0 was built with "Build APK" in Android Studio (debug key)

That APK is signed with the debug key of your computer:
`C:\Users\<you>\.android\debug.keystore` (Windows) or `~/.android/debug.keystore` (macOS/Linux).
To let 1.0 users update without losing anything, keep signing with exactly this key:

1. Copy `debug.keystore` to a safe place **outside** the project (and make a backup, e.g. on a USB stick).
2. Create `keystore.properties` in the project root (it is ignored by Git):

```properties
storeFile=C:/keys/ipvio-debug.keystore
storePassword=android
keyAlias=androiddebugkey
keyPassword=android
```

### Starting fresh with your own key (recommended for the future)

Android Studio: **Build > Generate Signed App Bundle / APK > APK > Create new…**, or:

```
keytool -genkeypair -v -keystore ipvio-release.jks -alias ipvio -keyalg RSA -keysize 4096 -validity 36500
```

Then the same `keystore.properties` with your file, alias and passwords.
Users of an APK signed with a different key have to uninstall once (Settings > Storage > Create backup first, then restore).

**Never commit the key or `keystore.properties`.** Both are already in `.gitignore`.

## 2. Every release

Releases are published by hand from the maintainer's machine (Windows or MacBook), and only after the maintainer's OK.
`.github/workflows/release.yml` is manual only (`workflow_dispatch`) and needs signing secrets that are not on GitHub;
it is not the normal path. `CLAUDE.md` section 16 is the binding checklist; this section explains it.

### Signature check before every release (mandatory)

A new version only installs over the old one when both APKs have the **same signing certificate**. If they differ,
Android refuses the update and every user has to uninstall the app and lose local data. That must never happen.

- Release key: `keystore.properties` in the project root (git-ignored) points to the key file outside the
  repository. Never commit either, and never print the passwords.
- **Digest of the published releases:** `14ff52508dfb47fad5d5bace51740224327e26ff749af7e0b9aca8e5422d3921`
  (checked for 1.5.26). `release.yml` refuses any other digest.
- Check: `apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk` must print this value as
  `Signer #1 certificate SHA-256 digest`. If it differs, **stop** and decide with the maintainer.

### Steps

On Windows the script `release.ps1` in the project root runs these steps (Windows PowerShell 5.1):

- `.elease.ps1 X.Y.Z` (after the maintainer's "go"; the release notes must exist): steps 2 to 4, the start check in
  the emulator (skipped when no emulator runs, or when a release app is already installed there) and the local
  release commit.
- `.elease.ps1 X.Y.Z -Publish` (after the OK to push): push, `update.json`, the GitHub release and the checks of
  step 8. It refuses when the last commit is not the release commit of X.Y.Z.
- `.elease.ps1 X.Y.Z -DryRun`: the checks on the current version, nothing changed or committed.

The script never prints `keystore.properties` values; signing stays in Gradle.

1. **Emulator first.** Every change is tested in the emulator (AVD `GoogleTV_34`) with remote keys; playback at least
   two minutes, with a show that started minutes ago for archive features. The Google TV Streamer is shared
   production: it gets the update only after the release.
2. In `app/build.gradle.kts` raise `versionCode` (by 1) and `versionName`. In `CHANGELOG.md` rename `## Unreleased`
   to `## X.Y.Z (versionCode N)` with a new empty `## Unreleased` above. Write `docs/release-notes/vX.Y.Z.md` from
   `docs/release-notes/TEMPLATE.md` (the first four bullets are the highlights).
3. `adb forward --remove-all`, then `gradlew.bat testDebugUnitTest assembleRelease lintRelease`. All tests green;
   Lint reports 0 errors (since 2026-12-04). Install the release APK in the emulator, start it, and uninstall it again.
4. Check the APK: `aapt2 dump badging` (version) and `apksigner verify --print-certs` (digest above).
5. Copy `app/build/outputs/apk/release/app-release.apk` to `TVMS-Player.apk` and to `TVMS-Streamer.apk` (the second
   copy keeps the old Downloader link of the former repository name working). Write `update.json` (section 3).
6. Commit and `git push origin main` (only after the maintainer's OK).
7. `gh release create vX.Y.Z -R PasVanEDEV/TVMS-Player --target main --title "TVMS Player X.Y.Z"
   --notes-file docs/release-notes/vX.Y.Z.md TVMS-Player.apk update.json TVMS-Streamer.apk`. Not a pre-release: the
   app ignores those.
8. Check: `update.json` via `releases/latest/download/` of both `TVMS-Player` and `TVMS-Streamer` shows the new
   version, both APK links answer 200, and the "Build APK" run on GitHub is green.
9. Update `docs/tasks/WORK_STATE.md` with the released version.

The download link in the README and the Downloader code always point to the newest release:
`https://github.com/PasVanEDEV/TVMS-Player/releases/latest/download/TVMS-Player.apk`

## 3. update.json (Windows)

The app downloads `https://github.com/PasVanEDEV/TVMS-Player/releases/latest/download/update.json` first. It contains the
SHA-256 of the APK, so the app can reject a damaged download before the installer opens.

1. Put the final `TVMS-Player.apk` in a folder, open **Command Prompt** there (type `cmd` in the folder's address bar).
2. Run `certutil -hashfile TVMS-Player.apk SHA256`.
   The second line is the hash: 64 characters `0-9 a-f`. Older Windows versions print it with spaces; the app ignores spaces and upper/lower case.
3. Create `update.json` with Notepad (save as **UTF-8**, file type "All files", name exactly `update.json`):

```json
{
  "versionCode": 5,
  "versionName": "1.4",
  "apk": "TVMS-Player.apk",
  "sha256": "PASTE-THE-64-CHARACTER-HASH-HERE",
  "minSupportedCode": 0,
  "mandatory": false,
  "notes": "What is new, one short line"
}
```

| Field | Meaning |
|---|---|
| `versionCode` | Must equal `versionCode` in `app/build.gradle.kts` for this APK. The app refuses an APK with another number. |
| `versionName` | Shown to the user; use the same as the tag without `v`. |
| `apk` | Name of the APK asset in the same release (a full `https://` address also works). |
| `sha256` | Hash from step 2. **Required** for the built-in source. |
| `minSupportedCode` | Installed apps with a lower `versionCode` get a required update (no "Later" button). `0` = off. |
| `mandatory` | `true` = this update is required for everybody. Back still closes the dialog, so nobody is locked out. |
| `notes` | Optional text under the version in the update dialog (max 300 characters). |

4. Attach `update.json` to the release together with the APK (step 7 of section 2).

Rules:
- **Every time you rebuild the APK, calculate the hash again** and update `versionCode` and `sha256`. A wrong hash makes every user see "Checksum mismatch".
- Use `"mandatory": true` or `minSupportedCode` only for real emergencies (a broken release). Both are visible to all users.
- If `update.json` is missing or broken, the app falls back to the GitHub API. That path has **no hash**; the signature check still applies.
- A custom update address (Settings > App update) may point to an `update.json` without `sha256`; if present it is checked.

## 4. What users see

- Within a day the bell shows a red dot and "Update available: version 1.2". One click downloads and opens the installer.
- Settings > About > App update: check now, install, or turn off the automatic check.
- The first time, Android asks to allow "Install unknown apps" for TVMS Player.

Version 1.0 has no update check yet, so 1.0 users install 1.1 once by hand (Downloader code or link). From 1.1 on it works from inside the app.

Before the installer opens, the app checks the download and shows a clear text instead of Android's "App not installed":
wrong checksum, incomplete download, not an app file, another app, version not newer, version number differs from `update.json`,
or a signature that does not match the installed app (for example a debug build over a release build).
