package com.ipvio.stream

/**
 * T-084 (maintainer, 7 Dec 2026): objects that hold Compose state and are also used by background threads are created
 * here, on the main thread, before anything else of the app runs.
 *
 * Why: Compose reads a composition in a snapshot. A state that is created after that snapshot was taken cannot be read in
 * it ("Reading a state that was created after the snapshot was taken"). A Kotlin object creates its state fields when it
 * is first used; when that first use was on a background thread during a composition, the app closed. Seen once in the
 * emulator with `IgnoredGroups` (read by `PlaylistStore.channels` at the top of the main screen). Measured in the emulator:
 * the portal server's request thread created `IgnoredGroups`, `DeadLinks`, `ChannelNames` and `ChannelLinks`, the
 * `list-preread` thread created `PlaylistStore`.
 *
 * The list: every object with Compose state that the playlist core or the portal code uses (a source test keeps it
 * complete). Naming an object is enough: it runs the object's initializer (no settings are read, nothing is loaded).
 */
internal object StartStates {
    @Suppress("unused")
    fun touch(): Int = listOf<Any>(
        AccountWatch, CatOrder, Catchup, ChannelLinks, ChannelNames, DeadLinks, Diag, General, HostFailover, IgnoredGroups,
        LangFilter, Parental, PlaylistMode, PlaylistStore, PrivateCats, Profiles, RemoteHub, RemoteUi, SportAlerts,
        SportWatch, TlsFallback, Xmltv
    ).size
}
