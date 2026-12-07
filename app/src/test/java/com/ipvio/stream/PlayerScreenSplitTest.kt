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

    @Test fun overlaysAreHostedOutsideThePlayerScreenMethod() {
        val s = src("PlayerScreen.kt")
        val host = s.indexOf("PlayerOverlayHost {")
        val bar = s.indexOf("// ---------------------------------------------------------------- Control bar")
        assertTrue("overlay block must be the content of PlayerOverlayHost", host > 0 && host < bar)
        // First and last overlay of the block sit inside it
        assertTrue(s.indexOf("if (buffering && msg == null && !showGuide)") in host..bar)
        assertTrue(s.indexOf("val seg0 = activeSeg") in host..bar)
        assertTrue(s.indexOf("} // PlayerOverlayHost") in host..bar)
    }

    @Test fun effectGroupsAreHostedOutsideThePlayerScreenMethod() {
        val s = src("PlayerScreen.kt")
        // The root Box of the UI tree (first one indented by four spaces)
        val ui = Regex("""(?m)^    Box\(""").find(s)!!.range.first
        val hosts = Regex("""(?m)^    PlayerEffects \{""").findAll(s).map { it.range.first }.toList()
        assertTrue("three effect groups before the UI tree", hosts.size == 3 && hosts.all { it < ui })
        assertTrue(Regex("""(?m)^    \} // PlayerEffects""").findAll(s).count() == 3)
        // First and last effect of the groups
        assertTrue(s.indexOf("LaunchedEffect(cur) { RemoteHub.nowTitle") > hosts[0])
        assertTrue(s.indexOf("LaunchedEffect(miniTick)") in hosts[2]..ui)
    }

    @Test fun panelHostIsNotInline() {
        // An inline host would compile its content back into PlayerScreen, which is what the split avoids
        val h = src("PlayerPanelHost.kt")
        assertTrue(h.contains("fun BoxScope.PlayerPanelHost(content: @Composable BoxScope.() -> Unit)"))
        assertTrue(h.contains("fun BoxScope.PlayerOverlayHost(content: @Composable BoxScope.() -> Unit)"))
        assertTrue(h.contains("fun PlayerEffects(content: @Composable () -> Unit)"))
        assertFalse(Regex("""inline\s+fun\s+(BoxScope\.)?Player\w+""").containsMatchIn(h))
    }
}
