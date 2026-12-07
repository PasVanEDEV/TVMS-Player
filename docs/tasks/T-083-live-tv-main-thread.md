# T-083 Live TV blocks the screen with a large channel list

Status: steps 1-4 implemented (2026-12-07, approved by the maintainer), tested in the emulator; not released. Area: Live TV screen (`LiveTab.kt`, `LiveGenre.kt`,
`LiveBundle.kt`), no protected area.

## Problem

With the synthetic test list (68,405 live channels after the language filter, 343,130 titles) the screen froze for about
6 s in the emulator (Choreographer "Skipped 349-377 frames"); twice the system closed the app (ANR, "Input dispatching
timed out"). Seen in 1.5.33 too, so it is older than T-082. It looked like "opening Start", but the measurement shows the
Live TV area being built.

## Measurement (2026-12-07, emulator, debug build with a temporary main-thread watchdog, not committed)

A background thread logged the main thread's stack every 250 ms while the main thread did not answer for more than
0.5 s.

- Run 1 (Enter on "Start" in the menu while the Live TV area was the current area, shortly after the start): blocked for
  5.8 s. From 2.7 s to 5.3 s every sample was in `LiveGenre.matches` ← `LiveGenre.compute` ← `LiveGenre.split` ←
  `LiveTab` (`LiveTab.kt:132`, `remember(live) { LiveGenre.split(live) }`): six regular expressions over the group and
  the name of every channel (68,405 × up to 12 searches). Then `ScreenCacheLogic.inOrder` in `LiveHome` (about 0.25 s).
  The first 2.7 s were not in the log buffer.
- Run 2 (same steps, 30 s later after the start): no block at all.

Cause in the code: the genre rows and the quality bundles of all channels are prepared in the background by
`HomeScreen` (`LaunchedEffect(live)`, 2.5 s after the home screen has its data, `HomeScreen.kt:323-331`). When Live TV
is composed before that has finished, `LiveTab` computes the same thing **on the main thread**: `LiveGenre.split`
(not locked, so it runs twice in parallel), and `LiveBundleLogic.bundle` (`@Synchronized`, so the main thread waits
for the background bundling of all channels: the case already in `TECH-DEBT.md`, 2026-12-04). With "TV guide" as start
page the home screen may not be composed at all, so the preparation can be late or missing.

Not measured: the Streamer (the maintainer's list has about 650 live channels after the language choice, so this case
is mostly a large-list case there; the ~127,000 titles are mostly movies and series).

## Plan

### Step 1: genres off the main thread

- `LiveGenre`: a non-blocking `cached(live)` (result if already there, else null) next to `split`.
- `LiveTab`: `genres` from `produceState(LiveGenre.cached(live) ?: emptyMap(), live)` that calls `split` on
  `Dispatchers.Default`. The Live TV start page ("Recently watched", favourites, genre rows) shows at once; genre rows
  appear when they are ready (a moment later with a very large list). Categories and channel lists do not depend on it.
- Tests: `cached` returns null before and the same map after `split`; a source check that `LiveTab` does not call
  `split` inside `remember`.

### Step 2: bundling does not wait on the main thread

- `LiveBundleLogic.bundle`: the lock only guards the cache (look-up and insert), the bundling runs outside it (as
  `LiveGenre.split` does). A small category is then bundled at once on the main thread instead of waiting for the
  background bundling of all channels.
- "All channels" (and any list above a threshold, for example 5,000 channels): bundled in the background; until it is
  ready the channel column shows an empty state "Grouping channels …" (new text, `DictLiveBundle.kt`; Live TV had no
  loading row), not the unbundled list (no jump of the
  focus when the list changes from unbundled to bundled).
- Tests: the threshold rule in a `*Logic` object; two parallel calls give the same result; the cache still answers
  with the same object.

### Step 3: start the preparation independent of the home screen

- Move the background preparation (genres, bundles, sport prewarm) from `HomeScreen` to the list change in
  `MainActivity` (`LaunchedEffect(all)`, after the screen caches are cleared), so it also runs when the TV guide is the
  start page. Keep the delay (the first screen comes first), and keep pausing it during playback as the genre
  recognition does (unverified whether bundling needs that).

### Step 4 (optional, recommended): a diagnostics line for a blocked screen

- A light watchdog (one background thread, a check every 0.5 s) that writes one line to the diagnostics log when the
  main thread did not answer for more than 2 s: duration and the first app frame (for example "Screen blocked 5.8 s in
  LiveGenre.split"). At most one line per block and a few per hour. This makes such freezes visible on the Streamer
  without a computer. The line contains class and method names only, no addresses or titles.

## Result (2026-12-07)

- Step 1: `LiveGenre.cached` + `produceState` in `LiveTab`.
- Step 2: `LiveBundleLogic.bundle` locks only the cache (`cached` added); lists of 2,000 channels or more
  (`LiveLoadLogic.BUNDLE_BACKGROUND_MIN`, lower than the 5,000 in the plan: bundling 2,000 channels already takes tens of
  milliseconds on a weak box) are bundled in the background with the "Grouping channels …" state.
- Step 3: `LivePrep` (one live list object per playlist, shared by `MainActivity` and the home data) and the preparation in
  `MainActivity` (`LaunchedEffect(liveAll)`, 2.5 s delay). The pause during playback was not added: the preparation was
  never paused before either (only the genre recognition of `LiveGenre` itself).
- Step 4: `UiWatch` + `UiWatchLogic`. The diagnostics log is kept in memory only, so a block that ends in an Android
  "not responding" close is not reported.
- Found by step 4 in the first emulator run: "Screen blocked 7.0 s in SearchCache.clear" at the start of a reload
  (`freeForReload` from T-082 ran on the main thread: garbage collection and the wait for the search index lock). It now
  runs on `Dispatchers.Default`.
- Emulator (synthetic list, 68,405 live channels, "TV guide" as start page): cold start, Live TV at once, a category with
  remote keys: no "Screen blocked" line. The "Grouping channels …" state was not seen ("All channels" hidden in the test
  menu). Unit tests: `LiveLoadTest`.

### Not in this plan

- The first composition at app start (about 1 s on the main thread in the emulator, `AppContent`).
- Smaller titles in memory (see T-082 "Not in this plan").

## Visible effects

- Live TV opens at once; with a very large list the genre rows on its start page and the "All channels" list appear a
  moment later.
- With step 4 a new diagnostics line (English; the log is not translated).

## Tests

- Unit tests per step (above).
- Emulator: synthetic list (68,405 live channels), cold start, open Live TV at once (before the preparation), with the
  temporary watchdog: no block over 0.5 s from genres or bundling; "All channels", a small category and the genre rows
  with remote keys; focus stays when the bundled list arrives. Also with "TV guide" as start page.
- Not possible without the maintainer: the Streamer.
