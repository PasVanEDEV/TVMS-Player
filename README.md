# TVMS Streamer

<img src="docs/brand/logo.jpeg" alt="TVMS Streamer logo" width="160" align="right">

A free, open-source IPTV player for Android TV, Google TV and Fire TV, built for the TV remote:
live TV with a TV guide and rewind, movies, series, sports and favourites, from your own playlists.

> **TVMS Streamer does not provide any content.** It contains no channels, playlists, films or series.
> It only plays playlists that **you** add (Xtream Codes login, M3U address or file, or Stalker portal).
> Only use sources you are legally allowed to use.

TVMS Streamer is free: no ads, no subscription, no paid features.

## Install on Google TV / Android TV / Fire TV

1. Install the **Downloader** app from the Play Store (or Amazon Appstore) on the TV.
2. Open Downloader and enter this address:
   `https://github.com/PasVanEDEV/TVMS-Streamer/releases/latest/download/TVMS-Streamer.apk`
3. Allow **Install unknown apps** for Downloader when asked, then install.
4. Start TVMS Streamer and add your playlist. Typing with the remote is slow: scan the QR code on the
   screen with your phone and send the login or link from there.

Requirements: Android 7.0 (API 24) or newer. No account needed.

Updates: the app checks this repository's releases and offers new versions itself.

## Features

- Live TV with TV guide, catch-up, rewind of live TV and recording
- Multi view: up to four channels at once
- Movies and series with rows, filters, "continue watching" and skip intro
- Several playlists at once; Xtream Codes, M3U and Stalker portal
- Sports hub, profiles with parental controls (PIN)
- Phone as remote and keyboard (QR code), backup and transfer between devices

## Build

Requirements: JDK 25, Android SDK (platform 37).

```sh
./gradlew assembleDebug        # debug APK: app/build/outputs/apk/debug/
./dev.sh                       # build, install and start in the Google TV emulator
```

Release builds are signed with a key that is not in this repository (`keystore.properties`, see `docs/RELEASE.md`).

## License and origin

TVMS Streamer is licensed under the **GNU General Public License v3.0** (see [LICENSE](LICENSE)).

It is a modified version of [IPVIO Stream](https://github.com/Emrodev/IPVIO-Stream) by Emrodev (GPL-3.0),
changed from November 2026 on: new name and logo, own application ID and update channel, donation page removed,
text-field and multi-view fixes. Third-party licenses: [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
