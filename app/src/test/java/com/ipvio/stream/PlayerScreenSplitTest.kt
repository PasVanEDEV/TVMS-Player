package com.ipvio.stream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * T-085: parts of the PlayerScreen composable run in their own methods, so PlayerScreen stays small enough for the
 * Android runtime compiler. The sizes themselves are measured with `.claude/scripts/method-sizes.sh` on the release APK.
 */
class PlayerScreenSplitTest {
    private val dir = listOf("src/main/java/com/ipvio/stream", "app/src/main/java/com/ipvio/stream").map(::File).first { it.isDirectory }
    private fun src(name: String) = File(dir, name).readText()

    @Test fun settingsPanelsAreHostedOutsideThePlayerScreenMethod() {
        val s = src("PlayerScreen.kt")
        val host = s.indexOf("if (panel != Panel.NONE) PlayerPanelHost {")
        assertTrue("panel block must be the content of PlayerPanelHost", host > 0)
        // The panel `when` lives inside that content lambda, not before it
        val whenAt = s.indexOf("when (panel) {")
        assertTrue(whenAt > host)
        assertFalse("only one panel block", s.indexOf("if (panel != Panel.NONE)", host + 1) > 0)
    }

    @Test fun panelHostIsNotInline() {
        // An inline host would compile its content back into PlayerScreen, which is what the split avoids
        val h = src("PlayerPanelHost.kt")
        assertTrue(h.contains("fun BoxScope.PlayerPanelHost(content: @Composable BoxScope.() -> Unit)"))
        assertFalse(Regex("""inline\s+fun\s+BoxScope\.PlayerPanelHost""").containsMatchIn(h))
    }
}
