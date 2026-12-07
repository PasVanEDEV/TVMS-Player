# T-084 Crash at app start: a state object created on a background thread

Status: steps 0-2 implemented (2026-12-07, approved by the maintainer), tested in the emulator; not released. Area: app start (`MainActivity.onCreate`); it reads
state of the playlist core (`PlaylistStore`) but does not change it. TECH-DEBT item 25.

## Problem

Seen once in the emulator (debug build, 2026-12-07 15:12, the first start right after an install, while a test script
asked the portal for `pls` every 2 s). The app closed:

```
java.lang.IllegalStateException: Reading a state that was created after the snapshot was taken or in a snapshot that has not yet been applied
  at IgnoredGroups.getVersion(IgnoredGroups.kt:139)
  at PlaylistStore.filterVer(PlaylistStore.kt:80)
  at PlaylistStore.getChannels(PlaylistStore.kt:139)
  at AppContent(MainActivity.kt:284)
```

Settings > Diagnostics showed it as "Last crash". Not reproduced yet; not seen on the Streamer.

## Cause (mechanism known, thread unverified)

- Compose reads a composition in a snapshot. A state object (`mutableStateOf`, `mutableIntStateOf`) that is created
  in the global state **after** that snapshot was taken cannot be read inside it: Compose throws the exception above.
- A Kotlin `object` creates its state fields when the object is first used. `IgnoredGroups.version` is such a field.
- `PlaylistStore.channels` (read at the top of `AppContent`) reads `IgnoredGroups`, `ChannelNames`, `ChannelLinks`,
  `Parental` and `DeadLinks` (`filterVer`, `shownOf`). If a background thread uses one of these objects for the first
  time while a composition is running, the composition crashes when it reads that object.
- Background threads that use them early (from the code; which one it was is **unverified**):
  - the start load: `PlaylistStore.rebuild` calls `IgnoredGroups.init`, `ChannelNames.init`, `ChannelLinks.init` on a
    background thread;
  - `PlaylistStore.preread` (thread `list-preread`, started in `onCreate`);
  - the portal server (thread `phone-import`, started in `onCreate` with "Reachable while the app is open"); its
    actions use `PlaylistStore`, `IgnoredGroups`, `Parental`, `ChannelLinks` and more.
- The window is short (a few milliseconds per composition), so the crash is rare. It is older than 1.5.34 (none of
  these paths changed); the test script's portal polling probably made it more likely.

Inventory (2026-12-07): 58 objects hold Compose state; 22 of them are used in the playlist core or the portal code:
`AccountWatch`, `CatOrder`, `Catchup`, `ChannelLinks`, `ChannelNames`, `DeadLinks`, `Diag`, `General`, `HostFailover`,
`IgnoredGroups`, `LangFilter`, `Parental`, `PlaylistMode`, `PlaylistStore`, `PrivateCats`, `Profiles`, `RemoteHub`,
`RemoteUi`, `SportAlerts`, `SportWatch`, `TlsFallback`, `Xmltv`.

## Plan

### Step 0: prove the mechanism (unit test) and try to name the thread (emulator, not committed)

- Unit test with the Compose runtime on the JVM: take a snapshot, create a state on another thread, read it inside the
  snapshot → the exception; a state created before the snapshot → no exception. This is also the regression test for
  the rule in step 1.
- Emulator: a temporary log line with the thread name in the `init` block of `IgnoredGroups` and `PlaylistStore`, about
  20 cold starts with and without portal polling. Result goes into this file. If the crash does not come back, the fix
  still follows from the mechanism.

### Step 1: create these objects on the main thread before anything else runs

- New `StartStates.touch()` (one place, one line per object), called at the very start of `MainActivity.onCreate`,
  before `RemoteHub.start`, the `list-preread` thread and `setContent`. It only reads one field of each object (for
  example `IgnoredGroups.version`), so each object is created on the main thread before any composition or background
  thread can use it. It does not load settings, read files or change state.
- The list: the 22 objects above. The list and the reason are in the code comment; a new object with Compose state
  that background code uses must be added there.
- Check first that none of their initializers does work (file or network access, context use) that would slow the
  start or change its order; objects that do are left out and handled separately (none expected; to be checked).

### Step 2: a test that keeps the list complete

- A source test (like the existing source checks): every `object` with a Compose state field that is named in
  `PlaylistStore.kt`, `PlaylistDownload.kt`, `RemoteHub.kt`, `RemoteMore.kt`, `RemotePortal.kt` or `PhoneImport.kt` is
  in `StartStates`. And: `StartStates.touch()` comes before `RemoteHub.start` and the preread thread in `onCreate`.

### Not in this plan

- Making every state object safe against this (58 objects, other background paths such as the guide or sport updates):
  only the playlist and portal paths that can run during the start are covered. If "Last crash" shows the same exception
  with another object, that object goes into the list.
- Changing `PlaylistStore` (protected area): not needed.

## Result (2026-12-07)

- Step 0, unit test (`StartStatesTest`): a state created on another thread after a snapshot was taken throws exactly
  this exception when read in the snapshot; a state created before the snapshot reads fine.
- Step 0, emulator (debug, synthetic list active so no provider channel was resumed; temporary log in the `init` of
  six objects, removed again): 6 cold starts without portal requests: `PlaylistStore` created on `list-preread`, the
  filter objects on the main thread. 8 cold starts with `pls` requests every 0.3 s: `DeadLinks`, `IgnoredGroups`,
  `ChannelNames`, `ChannelLinks` created on the portal request thread (`Thread-3`). No crash in these 14 starts (the
  window is short). So the 15:12 crash was the portal request thread.
- Step 1: `StartStates.touch()` names the 22 objects; first line of `onCreate` after `super`. None of their
  initializers reads settings or files (checked: a few create coroutine scopes or an executor, no threads).
- Step 2: `StartStatesTest` checks the list against the source (fails with "missing in StartStates … [Xmltv]" when one
  is left out, tried) and the order in `onCreate`.
- Emulator after the fix: 4 cold starts (3 with portal requests): all six logged objects created on `main`, no crash.
  The six objects were created within about 50 ms on the main thread (debug build, emulator); that work ran on the
  main thread shortly afterwards before too (the main screen reads `PlaylistStore.channels` first), only
  `PlaylistStore`'s own setup moved from the preread thread.
- Seen in passing: "Screen blocked 2.0 s in I18nCore.applyColumns" at one cold start (TECH-DEBT item 29).

## Visible effects

None, except that the crash cannot happen for the listed objects. Start time: a few milliseconds more on the main thread
(measured in step 1 with the existing "Start:" diagnostics line).

## Tests

- Unit tests from step 0 and step 2.
- Emulator: cold starts with portal polling (as in the crash), playlist load, Live TV, Series categories; diagnostics
  "Start:" line before and after.
- Not possible without the maintainer: the Streamer.
