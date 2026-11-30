# TVMS Player

<img src="docs/brand/logo.jpeg" alt="TVMS Player logo" width="160" align="right">

A free, open-source IPTV player for Google TV, Android TV and Fire TV, made for the TV remote: live TV with a TV guide
and rewind, movies, series and sports from your own playlists, plus a management portal for your laptop or phone.

> **TVMS Player does not provide any content.** It contains no channels, playlists, films or series.
> It only plays playlists that **you** add (Xtream Codes login, M3U address or file, or Stalker portal).
> Only use sources you are legally allowed to use.

No ads, no subscription, no paid features. Developed by [PasVanEDEV](https://github.com/PasVanEDEV).

## Install on Google TV / Android TV / Fire TV

1. Install the **Downloader** app (Play Store or Amazon Appstore) on the TV.
2. Open Downloader and enter:
   `https://github.com/PasVanEDEV/TVMS-Player/releases/latest/download/TVMS-Player.apk`
3. Allow **Install unknown apps** for Downloader when asked, then install.
4. Start TVMS Player and add your playlist. Typing with the remote is slow: open the phone icon at the bottom of the side
   bar and add the playlist from your laptop or phone instead.

Requirements: Android 7.0 (API 24) or newer. No account needed.

**Updates:** the app checks this repository's releases and offers new versions itself (Settings > About TVMS Player >
"Check for updates now"). Updates keep playlists, favourites and settings.

## Features

**Watching**
- Live TV with TV guide (XMLTV and Xtream), catch-up, rewind of live TV and recording
- Multi view (up to four channels) and an extra picture in the player, when your subscription allows several connections
- Movies and series with rows, filters, "continue watching", skip intro and trailers
- Sports Hub with leagues, tables and goal alerts

**Your playlist, your way**
- Several playlists at once: Xtream Codes (with backup servers), M3U and Stalker portal
- Only English and Dutch titles are loaded by default; other languages can be switched on under Settings > Genres &
  categories > "Content languages"
- Hide and rename channels, hide categories, favourites in your own order, own channel lists
- Profiles with parental control (PIN)

**Management portal (laptop or phone)**
- Open the phone icon on the TV and go to the address shown, in any browser in your own Wi-Fi
- Add playlists and test a login first; see when each subscription ends and how many connections it allows
- "Only show these countries" + "Hide the rest" to clean up a large playlist in one step; hide or show many categories
  or channels at once; drag categories and favourites into a new order
- Optional: "Reachable while the app is open" with a fixed code, so you can bookmark the page

**Good to know**
- A message on the TV a week before your subscription ends
- Backup and restore, Google Drive sync, own DNS and a WireGuard VPN

## Build

Requirements: JDK 25, Android SDK (platform 37).

```sh
./gradlew testDebugUnitTest    # unit tests
./gradlew assembleDebug        # debug APK: app/build/outputs/apk/debug/ (app "TVMS Player Dev", installs next to the release)
./dev.sh                       # build, install and start in the Google TV emulator (macOS)
```

On Windows: `gradlew.bat` instead of `./gradlew`, and `.\dev.ps1` (PowerShell) instead of `./dev.sh`.

Release builds are signed with a key that is not in this repository (`keystore.properties`, see
[docs/RELEASE.md](docs/RELEASE.md)). Architecture and project notes: [docs/](docs/).

## License

TVMS Player is free software under the **GNU General Public License v3.0** (see [LICENSE](LICENSE)).
Third-party licenses: [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

Origin (required by GPL-3.0 section 5): TVMS Player is a modified version of IPVIO Stream (GPL-3.0), changed from
November 2026 on.
