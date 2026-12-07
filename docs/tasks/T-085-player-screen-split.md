# T-085 Split the `PlayerScreen` composable below the runtime compiler limit

Status: steps 0-3 done (2026-12-07); goal reached (6,891 code units). Step 4 is not needed. Area: player (`PlayerScreen.kt`), protected
(CLAUDE.md section 5): no behaviour change, only moving code. TECH-DEBT item 17.

## Problem

`PlayerScreen` is one composable function of 1,857 lines (`PlayerScreen.kt:151-2007`, file 2,071 lines). The Android
runtime does not compile very large methods to machine code; they run in the interpreter, which is slower. In 1.5.23
ART logged "Method exceeds compiler instruction limit: 24330" for it (debug build).

## Measurement (2026-12-07, release APK 1.5.35, `dexdump`)

Largest methods of the app, in 16-bit code units:

| Method | Size |
|---|---|
| `PlayerScreenKt.PlayerScreen` | **13,672** |
| `PlayerScreenKt.PlayerScreen$lambda$664$lambda$527` (a lambda inside it) | 6,824 |
| `HomeScreenKt.HomeScreen` | 6,506 |
| `DetailScreenKt.DetailScreenFull$…$lambda$270` | 6,116 |
| `LiveTabKt.LiveTab` | 6,031 |
| `SearchScreenKt.SearchScreen` | 5,894 |

ART leaves methods above its "huge method" threshold uncompiled; the usual default is 10,000 code units (**unverified**
for the Streamer's ART version; the emulator's forced compile did not log it). The release `PlayerScreen` is above that,
all other methods are below.

What makes it big (structure of the function):

- 86 `var … by remember { mutableStateOf(…) }`, 19 more `remember`, 35 `LaunchedEffect` / `DisposableEffect`,
  29 local functions (`switchTo`, `zap`, `handleBack`, `playArchive`, …);
- the UI tree from line 1118 is inside `Box`, which is an inline function: its content, and the `when (panel)` block of
  the settings panels (lines 1754-2003, 15 panels with many small lambdas), are compiled into `PlayerScreen` itself.
  The control bar (inside `AnimatedVisibility`, a separate lambda) is not.

## Goal

`PlayerScreen` below 8,000 code units in the release build (margin under 10,000), every other method too. No visible
change; user data, settings and protected names untouched.

## Result of steps 0 and 1 (2026-12-07)

| Release build | `PlayerScreen` | largest other |
|---|---|---|
| 1.5.35 | 13,672 | 6,824 (a lambda of `PlayerScreen`) |
| after step 1 | 11,964 | 6,820 |
| after step 2 | 8,827 | 6,798 |
| after step 3 | **6,891** | 6,818 |

- The debug build logged in the emulator (JIT): "Method exceeds compiler instruction limit: 20612 in void
  com.ipvio.stream.PlayerScreenKt.PlayerScreen(…)". So the limit is real on this ART version (emulator, API 34); the
  exact threshold stays **unverified** (the release method, 11,964, is still above the usual 10,000).
- Step 1 was done differently from the plan, with a smaller diff: the panel block stays in `PlayerScreen.kt` unchanged
  but became the content lambda of `PlayerPanelHost` (`PlayerPanelHost.kt`, a non-inline `BoxScope` function that only
  calls its content). The lambda is its own method; same tree position, scope, state and focus requesters. All values the
  panels read are Compose state or immutable values, so the new recomposition boundary cannot show stale values.
- Goal not reached: 1,708 code units saved. The same technique fits step 2 (overlays) and further blocks of the root
  `Box`; the remaining size is mostly the 105 `remember` states, 35 effects, the key handlers and the overlays.

### Emulator checklist (debug build, `GoogleTV_34`, remote keys, 2026-12-07)

Test list with public test streams (no provider traffic): two HLS live channels (Mux, Apple), one HLS movie (12 min),
two short MP4 episodes, served from a local server with `adb reverse`.

| Check | Result |
|---|---|
| Live channel 2 minutes | plays, no player error in logcat |
| Zapping up/down, digit | works (A ↔ B with wrap) |
| Channel list (Left), TV guide (Right), Back opens the guide (B-034) | works |
| Settings menu and every sub panel (step, subtitle style, subtitle delay, audio delay, quality, speed, aspect, clock, sleep timer), Left back to the menu, Back closes | works; a choice (speed) is kept |
| Audio & subtitles panel, subtitle style from there | works |
| Movie: seek, close, "Resume" | resumes at the saved position |
| Series: next episode starts by itself, episodes panel, pick an episode | works |
| Extra picture (dual view) from the menu | second picture shows |
| Archive panel | **not tested**: the test list has no archive (provider only, one connection) |

## Result of step 2 (2026-12-07)

- The messages and overlays block (spinner to the skip / next episode pills) is the content lambda of
  `PlayerOverlayHost` (same file and technique as `PlayerPanelHost`), unchanged. Release `PlayerScreen`: 8,827 code
  units, below the usual 10,000; no app method is above 10,000 now.
- All values the overlays read are Compose state, state-reading lambdas or immutable values; `StalkerApi.lastDetail`
  (not state) is set together with the error message, which is state.
- Same position in the tree, so the same drawing order (the flash message still sits under an open panel, as before).
- Emulator (debug build, test list as in step 1): channel banner when zapping, digit entry, subtitle style preview
  (follows the colour change), flash message after an aspect choice, tech info and clock (both switched off again
  afterwards; the subtitle colour was set back to white), episode title, info box, scrub card, mini timeline, "Next
  episode" pill with the automatic next episode, spinner and the error message "Connection lost – retrying (1/3)"
  (test server stopped).
- Not tested: the archive, the Boomer overlay, the "screen cannot stay awake" warning.

## Result of step 3 (2026-12-07)

- Three unchanged groups of effects are the content of `PlayerEffects` (non-inline, no UI):
  1. from "Phone search shows what is playing now" to the network callback (player listener with errors, buffering and
     end of a title; lifecycle observer; network callback),
  2. from the "screen cannot stay awake" effect to the outro auto skip,
  3. from the episode title effect to the end of the effects before the UI tree (control bar hiding, sleep timer, track
     preferences, tunneling, timers of notice, digits, flash, info, banner and mini timeline).
  Declarations between the groups stay in `PlayerScreen`; no group declares a value used outside it. The groups keep
  their place in the composition, so effects start, restart and end at the same moments and in the same order.
- Release `PlayerScreen`: 6,891 code units (goal below 8,000 reached).
- Emulator (debug build, test list as before): controls hide by themselves, channel banner disappears after 4 s, a
  digit switches the channel after the delay, the end of an episode starts the next one (player listener), Home pauses
  a movie and the return plays on from the same position (lifecycle observer, 01:04 before, 01:10 right after the return,
  the difference being the measuring delay), plus the overlay and panel checks of steps 1-2 still pass.
- Not tested: the sleep timer firing (shortest choice 15 min), network loss and return, the archive.

## Plan (each step one commit; measure after each and stop when the goal is reached)

### Step 0: measuring and a safety net

- `.claude/scripts/method-sizes.sh` (Git Bash): unpacks the release APK, runs `dexdump` and prints the largest app
  methods; with a limit it fails when an app method is above it. `release.ps1` prints its result (warning only).
- Emulator checklist for the player, written into this file before step 1 and run after every step (remote keys):
  live channel 2 minutes, zapping up/down and with digits, channel list and categories, TV guide in the player, Back
  order (scrub → panel → guide → lists → controls → close), every settings panel (tracks, subtitle search, subtitle style,
  quality, speed, sleep timer, aspect, clock, delays, step, menu, episodes), archive from the guide (a show that started
  minutes ago, 2 minutes), VOD seek and resume position, next episode, dual view.
- The existing player tests (`PlayerLogicTest`, `PlayerBufferTest`, `ArchivePlayLogicTest`, guide tests) must stay green.

### Step 1: the settings panels into their own composable

- Move the `if (panel != Panel.NONE) { when (panel) { … } }` block (about 250 lines) unchanged into
  `PlayerPanelHost(…)` in a new file `PlayerPanelHost.kt`. It gets the values it reads as parameters and the actions it
  calls (`closePanel`, `openPanel`, `rememberTracks`, `switchSource`, …) as lambdas. Same order in the tree, same focus
  requesters, same German keys.
- Expected: the largest single cut (all panel lambdas leave the method).

### Step 2: the video layer overlays into their own composable

- Move the overlays above the video (flash message, spinner, scrub card, info box, mini seek bar, notices; lines about
  1309-1430) into `PlayerOverlays(…)`, same way. The video view (`AndroidView`) and the key handlers stay in
  `PlayerScreen`.

### Step 3: groups of effects into small composables

- Effects that belong together (archive time bar and stall retry, progress saving, track preferences, sleep timer)
  move into `@Composable` functions without UI in the same file (`PlayerArchiveEffects(…)` etc.), only if steps 1-2 did
  not reach the goal.

### Step 4 (only if still above the goal): a state holder

- The UI flags (`panel`, `panelParent`, `controls`, `showGuide`, `showChannels`, …) into one class created with one
  `remember`. Larger diff (every use changes); planned separately if needed.

### Not in this plan

- Splitting `PlayerScreen.kt` further for readability, new architecture (ViewModel), other large screens (all below
  the threshold), changes to the player logic itself.

## Risks

- Focus and key order in the player (protected behaviours B-0xx of the player and guide): moved code keeps the same
  modifiers and focus requesters; checked with remote keys in the emulator after every step.
- Recomposition: a new composable boundary can skip or add recompositions; values that change often (position,
  buffering) are passed as lambdas, as `ScrubCard` already does.
- Captured state: local functions that change `var` state stay in `PlayerScreen`; the new composables only call them.

## Visible effects

None. Possibly a smoother player UI on the Streamer if the method is then compiled (not measurable in the emulator;
the Streamer would show it only as feel).

## Tests

- Unit tests: existing player tests; a source test that the panel `when` is no longer in `PlayerScreen.kt`.
- `method-sizes.sh` before and after every step, numbers in this file.
- Emulator checklist (step 0) after every step; a release only after the full checklist.
- Not possible without the maintainer: the Streamer.
