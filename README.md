# TVMS Player

<img src="docs/brand/logo.jpeg" alt="TVMS Player logo" width="160" align="right">

A free, open-source IPTV player for Google TV, Android TV and Fire TV, made for the TV remote: live TV with a TV guide
and rewind, movies, series and sports from your own playlists, plus a management portal for your laptop or phone.

> **TVMS Player does not provide any content.** It contains no channels, playlists, films or series.
> It only plays playlists that **you** add (Xtream Codes login, M3U address or file, or Stalker portal).
> Only use sources you are legally allowed to use.

No ads, no subscription, no paid features. Developed by [PasVanEDEV](https://github.com/PasVanEDEV).

**Contents:** [Install](#install-on-google-tv--android-tv--fire-tv) · [Features](#features) ·
[User guide](#user-guide) · [Management portal](#management-portal) · [Your own API keys](#your-own-api-keys-optional) ·
[Troubleshooting](#troubleshooting) · [Build](#build) · [License](#license)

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
- Backup and restore, Google Drive sync, own DNS

## User guide

### 1. First start: add a playlist

1. Choose **Add playlist** and the kind of playlist your provider gave you:
   - **Xtream Codes:** server address, user name and password.
   - **M3U:** the address of the list (or a file, see the portal below).
   - **Stalker portal:** portal address and the MAC address from your provider.
2. Easier: add it from your laptop or phone through the [management portal](#management-portal) (or
   Settings > Playlists > "Enter on phone"), so you do not type a long login with the remote.
3. **Language question.** Large playlists contain many languages. The app counts them and asks which ones to load.
   English and Dutch are chosen by default. The question shows whether your choice fits the TV's memory:
   - green: fits; yellow: large, loads but slower; red: too large for this device, "Download" is refused.
   - **"Live TV only"** loads the chosen languages without movies and series. Use it when a choice is too large.
   - You can change the languages later under Settings > Genres & categories > "Content languages".
4. The first load of a large playlist can take a few minutes. After that the app starts with the stored list and
   refreshes it in the background (Settings > Playlists: interval or fixed time). On a subscription with one connection
   the refresh waits while you are watching.

No playlist yet? "Continue without playlist" shows a demo; nothing is saved.

### 2. Getting around with the remote

- The **menu** is on the left: Home, Live TV, Movies, Series, Sport, TV guide, Favorites, My list, History, Search,
  Downloads and Settings. Under Settings > Menu you choose the order and hide entries (Settings always stays).
- The **start page** is the **TV guide** by default: the app opens on your last channel with the guide on top.
  Change it under Settings > General > "Start page".
- With the TV guide as start page: **Back** on a live channel reopens the guide, **Left** from the guide's category
  list opens the menu, and **Back** in the menu closes the app.
- **Phone search** at the bottom of the menu shows a QR code and address for the phone and the management portal.

### 3. Live TV and TV guide

- **Live TV** lists categories on the left and channels on the right. Fixed entries at the top: "TV guide",
  "Search channels", "Multi view", "Favorites", "Recordings", "New channel list" and "All channels". You can hide them
  under Settings > Live TV & guide > "Live TV menu entries".
- **TV guide:** pick a category on the left; the guide remembers it, also after a restart. OK on a channel starts it.
  OK on a show that is running now on a channel with an archive asks **"Watch live"** or **"From the beginning"**.
- **Catch-up:** shows from the past days play from the archive, when your provider offers one.
- **Rewind live TV** (Settings > Live TV & guide): the running channel is buffered on the TV (256 MB – 2 GB). Pause
  without missing anything, jump back, and return with "Back to live".
- **Record:** the red button in the player records the running show until its end in the guide. Recordings are under
  Live TV > "Recordings" (internal storage or a USB stick).
- **Multi view** shows up to four channels at once, and the player can show an extra picture. Both need a
  subscription that allows several connections.
- **Favorites and own lists:** hold OK on a channel to make it a favourite, add it to a list or move it within the
  list (a remote with a menu button works too). "New channel list" creates an own list; in the player, Left opens
  your lists and zapping stays within the list.
- **TV guide data** comes from the Xtream provider or an own XMLTV address (Settings > Live TV & guide).

### 4. Movies and series

- Rows per category, "continue watching", recently added, filters and a category grid ("Show all" opens a whole
  category).
- The detail page shows description, cast, ratings, a trailer and technical stream information. Descriptions in your
  language and IMDb ratings need [your own API keys](#your-own-api-keys-optional); without keys an Xtream provider's
  own information is used.
- Series: choose a season and an episode. Skip intro and credits buttons appear when the times are known.
- **My list** keeps titles to watch later; **History** shows what you watched.
- **Subtitles:** the player can search SubDL and OpenSubtitles online with your own free key. See
  [docs/SUBTITLES.md](docs/SUBTITLES.md).

### 5. Search

- **Search** in the menu (hidden by default; switch it on under Settings > Menu) finds movies, series and channels,
  also by voice.
- **Phone search:** type on the phone, the TV starts the title. See [Phone remote](#phone-remote).

### 6. Sport

The **Sport** area (Sports Hub) shows leagues, today's games, live scores and tables. Choose favourite teams and get
goal alerts on the TV. "Watch live" starts a channel that broadcasts the game, if one matches. Competitions are
switched on under Settings > Sports Hub.

### 7. Organise your playlist

- **Hide categories:** Settings > Genres & categories, or many at once in the portal.
- **Hide and rename channels:** on the TV in Live TV, or in the portal under Channels.
- **Several playlists:** Settings > Playlists > "Also show" adds another playlist to the active one. Movies and series
  are merged; in Live TV the source can be chosen at the top of the category list.
- **Profiles** (up to five): each person has own history, favourites and parental controls.
- **Parental controls:** a 4-digit PIN; adult content can be hidden. After 5 wrong PINs the PIN is locked for one minute.

### 8. Settings

All settings are under **Settings**: General, Language & region, View, Design, Menu, Player, Audio & subtitles,
Genres & categories, Live TV & guide, Playlists, Profiles, API keys, Parental controls, Storage, Diagnostics and
About TVMS Player. Weak device (for example a Fire TV stick)? Settings > General > "Device performance" > "Weak device"
switches off animations and heavy pictures. An overview of every tile is in [docs/SETTINGS.md](docs/SETTINGS.md).

### 9. Backup, transfer and updates

- **Backup:** download a backup from the portal (with or without playlists; with playlists the file contains your
  logins) and restore it on another TV.
- **Transfer to another TV:** Settings > Storage > "Start transfer over Wi-Fi".
- **Google Drive** (optional): backup and live sync of favourites and history between devices. See
  [docs/GOOGLE_DRIVE.md](docs/GOOGLE_DRIVE.md).
- **Updates:** the app offers new versions itself; Settings > About TVMS Player > "Check for updates now" checks at
  once. Updates keep your data.
- **Subscription:** a message on the TV a week before your subscription ends.

## Management portal

The management portal is a web page served by the TV. Use it on a laptop or phone in the **same Wi-Fi** to do
everything that is slow with the remote. No app or account is needed.

### Open the portal

1. On the TV, open **Phone search** at the bottom of the menu. The card "Manage with your phone or laptop" shows an
   address such as `http://192.168.1.20:8765/` and a QR code.
2. Open the address in a browser (or scan the QR code) and enter the **4-digit code** shown on the TV.
3. Keep TVMS Player on the TV screen while you use the portal: Android pauses apps in the background, so the portal only
   answers while the app is open.

The code is new every time the portal starts. Want a bookmark? Switch on **"Reachable while the app is open"** in the
portal: it then starts with the app and keeps one fixed 6-digit code. After 5 wrong codes the portal is locked for one
minute. The connection is plain HTTP inside your home network; do not use it over public Wi-Fi.

### Sections

- **Playlists:** add an Xtream login or an M3U link. **"Test first"** checks the login from the TV and shows the account
  status, end date and allowed and used connections. Per playlist: "Use", "Check account", "Rename", "Remove". A
  playlist added while the TV is busy loading waits and loads afterwards; the page shows "Loading on the TV",
  "Waiting until the current load is finished" and then "Added" or "Not added" with the reason. "More options" opens
  the older playlist page: playlist file upload, list import, backup download and restore.
- **Categories** (Live TV, Movies, Series): tick categories and hide or show them at once, with "Select all" and
  "Deselect all". **"Only show these countries"**: pick country tags (taken from names like "NL | …" or "[DE] …") and
  press **"Hide the rest"** to clean up a large playlist in one step. Drag a row to change its place on the TV.
- **Channels:** hidden and renamed channels, a category or a search. Hide or show (also many at once), rename, back to
  the original name, star as favourite. **"TV guide"** links a channel to a guide channel, **"Logo"** sets an own
  picture; "Without TV guide" lists channels that have no programme.
- **Favourites:** drag the live favourites into the order shown on the TV, or remove one.
- **Settings:** every TV setting in foldable sections, saved at once, plus the menu order ("Menu"), the home rows
  ("Customize home"), API keys (the portal never shows a stored key), storage, diagnostics with "Copy report", Trakt,
  "Check for updates now", profiles, parental PIN, subtitle style and "Reset all". Installing an update and the Trakt
  sign-in are still done on the TV.
- **Remote:** opens the phone remote below.

When the TV is loading a playlist, "Use", "Remove" and "Reload playlist" answer "The TV is loading a playlist. Try
again in a moment."

### Phone remote

The page "Remote" (or the QR code on the TV) is made for a phone:

- **Search** movies, series and live channels and start them on the TV; continue watching, favourites and My list.
- **Control** the running player: pause/play, stop, skip back and forward, volume.
- **Sport:** leagues, games, favourite teams; "Watch live" starts a matching channel on the TV.

Nothing is streamed to the phone. Details: [docs/PHONE.md](docs/PHONE.md).

### Manage a TV in another network

The portal is made for your own Wi-Fi. To manage TVMS Player on a TV somewhere else (for example at a family member's
home), connect your laptop and that TV with [Tailscale](https://tailscale.com), a free private network between your own
devices. The portal listens on every network connection of the TV, so it is also reachable over Tailscale.

1. Install Tailscale on your laptop and create a free account.
2. On the other TV, install the **Tailscale** app from the Play Store, sign in with your account and let it connect
   when the TV starts.
3. Once, on site: open the portal on that TV and switch on **"Reachable while the app is open"**, so the portal keeps
   one fixed 6-digit code.
4. Look up the TV's Tailscale address (it starts with `100.`) in the Tailscale app or admin page.
5. From anywhere, open `http://100.x.y.z:8765/` on your laptop and enter the fixed code. If the TV uses another port
   (8765–8775), it is shown on the portal card on the TV.

Limits:
- The portal only answers while TVMS Player is open on that TV's screen.
- Android allows one VPN at a time: while Tailscale is connected, no other VPN app (for example Surfshark) can run on that TV.
- The portal card on the TV shows the Wi-Fi address, not the Tailscale address.
- Installing an update and the Trakt sign-in still need the TV itself.
- Ask the owner of the TV first: Tailscale makes that TV reachable from your devices.

> **Do not open a port on the router for the portal.** The portal uses plain HTTP and is protected only by its code;
> on the internet anyone could try to reach your playlist logins and settings. Tailscale keeps the portal private.

This setup has not been tested on a real TV yet.

## Your own API keys (optional)

The app ships **without any API keys**. You can add your own free keys under **Settings > API keys** or in the portal
under Settings > "API keys":

| Service | Used for | Key |
|---|---|---|
| TMDB | posters, descriptions in your language, cast, trailers, automatic genres, episode info, similar titles | free, see below |
| OMDb | IMDb and Rotten Tomatoes ratings | free, see below |
| SubDL | online subtitle search | free, see [docs/SUBTITLES.md](docs/SUBTITLES.md) |
| OpenSubtitles | online subtitle search (limited free access) | see [docs/SUBTITLES.md](docs/SUBTITLES.md) |

**Without keys** the app still works. With an Xtream Codes playlist it takes description, cover, rating, genres,
running time and trailer directly from your provider. Keys are stored only on the device.

**TMDB key:** create an account at https://www.themoviedb.org/signup, log in, open
https://www.themoviedb.org/settings/api and click **Request an API key**. Choose **Developer**, fill in the form (type
"Personal use") and copy the **API Key** (32 characters, not the "API Read Access Token").

**OMDb key:** open https://www.omdbapi.com/apikey.aspx, choose **FREE**, enter your e-mail address and click the
**activation link** in the e-mail you receive; without it the key does not work.

Enter the keys and press **"Save and check"**.

## Troubleshooting

| Problem | What to do |
|---|---|
| The portal or phone page does not open | Same Wi-Fi (no guest network, no VPN on the phone)? Is TVMS Player open on the TV screen? |
| "Wrong code" or locked | Read the code on the TV again; after 5 wrong codes wait one minute. |
| "Too large for this device" when loading | Choose fewer languages or "Live TV only". |
| A playlist added in the portal does not appear | Watch the status under the form: it waits while the TV loads another list. |
| A channel does not play | Check that the channel works with your provider. Settings > Diagnostics (or "Copy report" in the portal) shows the status. |
| No posters or ratings | Add your own [TMDB and OMDb keys](#your-own-api-keys-optional). |
| Multi view or extra picture does not work | Your subscription allows only one connection. |

More answers: [docs/FAQ.md](docs/FAQ.md).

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
