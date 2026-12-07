package com.ipvio.stream

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable

/**
 * T-085 (maintainer, 7 Dec 2026): hosts the player's settings panels (the `when (panel)` block of [PlayerScreen]).
 *
 * The block stays unchanged in [PlayerScreen], but inside this function's content lambda. `Box` is an inline function,
 * so before, the whole panel block (15 panels with many small lambdas) was compiled into the `PlayerScreen` method
 * itself, which grew above the size Android compiles to machine code (13,672 code units in 1.5.35; the usual limit is
 * 10,000). A content lambda of a normal (not inline) function is its own method, as the control bar's
 * `AnimatedVisibility` content already was. Same tree position, same scope, same state.
 */
@Composable
internal fun BoxScope.PlayerPanelHost(content: @Composable BoxScope.() -> Unit) {
    content()
}
