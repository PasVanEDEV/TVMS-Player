# T-079 Reloading a large playlist while the old one is loaded

Status: steps 0 and 1 done (2026-12-07, maintainer: "ja, doe stap 0 en 1"), not released; steps 2 and 3 not started. Area: IPTV core (`PlaylistStore.kt`), protected.

## Problem

On the Google TV Streamer (1.5.32, heap limit 536 MB) a reload started by the maintainer at 07:56 stopped twice for
memory and failed ("Parse stopped for memory: heap 536 MB, used 464 MB … 127141 titles in memory", then
"Playlist load failed (ParseStop)" at 07:59:50). The old list stays on screen, so nothing is lost, but a reload of this
list cannot finish. The background refresh at 07:39-07:49 did finish, but the parse took 170 s instead of about 40 s
(garbage collection with a nearly full heap) and three playback timeouts happened meanwhile.

Facts from the logs and the code:

- The parse stops when more than 85 % of the heap is used (`guard`, 455 MB of 536 MB). At the start of the 07:56 reload
  the app already used about 458-464 MB, so the stop came within seconds of reading.
- The shown list (127,141 titles of 1,416,366 entries, 21 languages hidden) is estimated at 60-100 MB (title, address,
  logo address and group per title). **Unverified**: the rest of the ~450 MB is not known. Candidates: the search index,
  the movie source index, genre detection, TV guide data (`Epg`, `EpgFull`), metadata (`MetaRepo`), screen caches, the
  image cache bookkeeping, and the soft-referenced snapshot of the list (`stash`).
- After a stop for memory `askNext` is set, so the next load asks for the languages again, although the selection fits
  (the stop came from the second list next to the first).
- A reload started by the user downloads during playback (B-038 waits only for automatic downloads), a second
  connection on a one-connection subscription.

## Plan

### Step 0: measure (diagnostics only, no behaviour change)

- New diagnostics line at the start of every reload: Java heap used, and the size of the large caches in entries
  (search index, source index, genre results, guide channels and shows, metadata entries).
- In the emulator: a synthetic list with the same shape (about 1.4 million entries, 22 languages, about 127,000 titles
  kept, Xtream-style addresses and logo addresses), served at 2.5 MB/s. Heap dump (`am dumpheap`) after start, after a
  few minutes of browsing, and at the reload stop, to find the largest consumers.
- Result: a table "consumer, MB" in this file. Decide steps 1 and 2 on it.

### Step 1: free what can be rebuilt before a reload parses (small, low risk)

- Before the parse of a reload (and the parse during the download): run what `Mem.trim` runs (image memory cache,
  metadata, guide caches, screen caches) and also drop the search index, the source index and the read-ahead. They are
  rebuilt after the new list is shown, as after every list change.
- A stop for memory while an older list is still shown no longer sets `askNext` (no language question for a selection
  that fits on its own); the diagnostics line says "reload stopped: two lists did not fit".
- Expected effect: depends on step 0. If the caches are most of the 450 MB, this alone lets the reload finish and makes
  the parse faster (less garbage collection).

### Step 2 (only if step 1 is not enough): swap through the stored file

- The reload parses into the new cache file without keeping the new list in memory (titles written as they are
  parsed). Then the old list is released and the new cache file is read (the fast start path, 5-8 s in the emulator for
  343,000 titles). Peak memory: one list plus the parser, instead of two lists.
- During the few seconds of the swap the screens show the loading state; playback goes on (the player has its own
  address). Larger change in the IPTV core; storage format unchanged.

### Step 3 (optional): reload during playback

- On a one-connection subscription a reload started by the user while a channel plays asks first ("The stream may
  stop while the playlist downloads. Reload now?") or waits until playback stops. UI text, 13 languages.

### Not in this plan

- Smaller titles in memory (addresses rebuilt from the Xtream stream ID, shared group names): biggest long-term gain,
  but it changes the cache format (approval for storage format changes) and touches every screen.

## Tests

- Unit tests for the new rules (which caches are freed, `askNext` after a reload stop, step 2 swap order).
- Emulator: the synthetic list above; reload after browsing Movies, Series, search and the guide; the reload must
  finish, the old list must stay until the new one is there, playback goes on, and the heap numbers go into this file.
- Not possible without the maintainer: the real provider list and the Streamer.

## Result of steps 0 and 1 (2026-12-07, emulator)

Set-up: debug app, synthetic list (113 MB, 343,130 shown titles: 68,405 live, 156,147 movies, 116,889 series) from a local
server, heap limit 603 MB. Heap dumps (`am dumpheap`) after a reload, `Item` instances counted and labelled by the first
GC root that reaches them.

Step 0 finding: freeing the rebuildable caches before a reload frees almost nothing (the "Reload memory" line showed the
same used megabytes before and after). The growth came from a **second full list** kept after every reload:

| Holder of the previous list | Fix |
|---|---|
| `rawChannels` state: a reloaded list with equal content counted as unchanged (structural equality), so the state kept the old list while `primaryItems` held the new one | `referentialEqualityPolicy()`; shown lists wrapped in `IdentityList` (equal only to itself), so `remember`/effect keys change |
| `Xmltv.lastStart` kept the whole list | keeps the live channels only |
| Start screen: `HomeCache`, the "because you watched" cache, effects keyed on sizes, "New" rows' "Show all" lambdas | dropped with the screen caches; `rememberUpdatedState` |
| `MainActivity`: startup effect keyed on "not empty", Play (`Sources.alternatives`) and `openEpg` captured the list | keyed on the list; read the current list |
| `LiveBundleLogic` and `LiveGenre` result caches | cleared with the screen caches |
| `LazyListState`s (row states in `RowStates`, the home screen states) keep the last layout of a list that left the screen | renewed after a list change when not on screen |

Measured `Item` instances after a reload (new list 343,130):

| Situation | Before | After |
|---|---|---|
| Reload on Start | 684,571 | 354,722 |
| Reload on the Series categories page | 684,571 | 467,099 (open page keeps its snapshot) |

"Reload memory" line: heap 603 MB, used 174-200 MB before the reload. Step 2 is not needed for this cause; whether the
Streamer's reload now fits must be seen there (its list and heap differ).
