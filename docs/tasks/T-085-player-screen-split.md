# T-085 Split the `PlayerScreen` composable below the runtime compiler limit

Status: plan, waiting for the maintainer's approval (2026-12-07). Area: player (`PlayerScreen.kt`), protected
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
