package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.Socket
import java.util.Random

/** TVMS (B-024): management portal in the browser. */
class PortalLogicTest {

    @Test fun prefixOfReadsTheCountryOrBundleTag() {
        assertEquals("NL", PortalLogic.prefixOf("NL | Algemeen"))
        assertEquals("NL", PortalLogic.prefixOf("NL| NPO"))
        assertEquals("UK", PortalLogic.prefixOf("|UK| Sport"))
        assertEquals("DE", PortalLogic.prefixOf("[DE] Kino"))
        assertEquals("FR", PortalLogic.prefixOf("FR: Films"))
        assertEquals("4K", PortalLogic.prefixOf("4K | NL"))
        assertEquals("24/7", PortalLogic.prefixOf("24/7 | Series"))
        assertEquals("NL", PortalLogic.prefixOf("nl - sport"))
    }

    @Test fun prefixOfIgnoresNamesWithoutATag() {
        assertNull(PortalLogic.prefixOf("Movies"))
        assertNull(PortalLogic.prefixOf("NL Algemeen"))
        assertNull(PortalLogic.prefixOf("Documentaries | Nature"))
        assertNull(PortalLogic.prefixOf("123 | Numbers"))
        assertNull(PortalLogic.prefixOf(""))
    }

    @Test fun bulkSplitsTrimsAndLimits() {
        assertEquals(listOf("A", "B"), PortalLogic.bulk(" A \n\nB\nA\n"))
        assertTrue(PortalLogic.bulk(null).isEmpty())
        assertEquals(PortalLogic.BULK_MAX, PortalLogic.bulk((1..3000).joinToString("\n")).size)
    }

    @Test fun fixedCodeHasSixDigits() {
        val r = Random(1)
        repeat(200) {
            val c = PortalLogic.newFixedCode(r)
            assertTrue(c, PortalLogic.isFixedCode(c))
        }
        assertFalse(PortalLogic.isFixedCode("1234"))
        assertFalse(PortalLogic.isFixedCode("012345"))
        assertFalse(PortalLogic.isFixedCode("12a456"))
        assertFalse(PortalLogic.isFixedCode(null))
    }

    @Test fun accountIsReadFromThePlayerApiAnswer() {
        val body = """{"user_info":{"username":"u","password":"p","message":"","auth":1,"status":"Active","exp_date":"1796175220","is_trial":"0","active_cons":"0","created_at":"1764543600","max_connections":"1","allowed_output_formats":["m3u8","ts"]},"server_info":{"url":"x.com","port":"80"}}"""
        val a = PortalLogic.account(body)!!
        assertEquals(true, a.auth)
        assertEquals("Active", a.status)
        assertEquals(1796175220L, a.expires)
        assertEquals(1, a.maxConnections)
        assertEquals(0, a.activeConnections)
        assertFalse(a.trial)
        assertEquals("{\"ok\":true,\"st\":\"Active\",\"exp\":1796175220,\"max\":1,\"act\":0,\"trial\":false}", PortalLogic.accountJson(a))
    }

    @Test fun refusedOrExpiredAccountIsNotOk() {
        val a = PortalLogic.account("""{"user_info":{"auth":0}}""")!!
        assertEquals(false, a.auth)
        assertTrue(PortalLogic.accountJson(a).startsWith("{\"ok\":false"))
        val e = PortalLogic.account("""{"user_info":{"auth":1,"status":"Expired","exp_date":null}}""")!!
        assertEquals(false, e.auth)
        assertEquals(0L, e.expires)
        assertNull(PortalLogic.account("<html>blocked</html>"))
        assertEquals("{\"ok\":false,\"err\":403}", PortalLogic.errorJson(403))
    }

    @Test fun fieldReadsStringsNumbersAndEscapes() {
        val j = """{"a":"x\"y","b":12,"c":true,"d":null,"e":"http:\/\/h"}"""
        assertEquals("x\"y", PortalLogic.field(j, "a"))
        assertEquals("12", PortalLogic.field(j, "b"))
        assertEquals("true", PortalLogic.field(j, "c"))
        assertNull(PortalLogic.field(j, "d"))
        assertEquals("http://h", PortalLogic.field(j, "e"))
        assertNull(PortalLogic.field(j, "zz"))
    }

    // ---------- Page

    @Test fun pageUsesOnlyKnownTexts() {
        val page = PortalPage.page(1)
        val keys = PortalPage.TEXTS.map { it.first }.toSet()
        assertEquals("text keys are unique", PortalPage.TEXTS.size, keys.size)
        val used = Regex("data-(?:t|ph)=\"(\\w+)\"").findAll(page).map { it.groupValues[1] }.toSet() +
            Regex("\\bL\\.(\\w+)").findAll(page).map { it.groupValues[1] }.toSet()
        assertEquals(emptySet<String>(), used - keys)
    }

    @Test fun pageIsTranslatedAndHasNoExternalFiles() {
        I18nCore.load(DictPortal)
        I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictPortalNl)
        val nl = PortalPage.page(I18nCore.CODES.indexOf("nl"))
        assertTrue(nl.contains("lang=\"nl\""))
        assertTrue(nl.contains("'Rest verbergen'"))
        assertFalse(nl.contains("src=\"http"))
        assertFalse(nl.contains("href=\"http"))
        assertTrue(PortalPage.page(I18nCore.CODES.indexOf("ar")).contains("dir=\"rtl\""))
    }

    @Test fun textsCannotBreakOutOfTheScript() {
        // Texts are single-quoted JS strings with "<" escaped, so only the real end tag closes the script
        val page = PortalPage.page(0)
        assertEquals(1, Regex("</script", RegexOption.IGNORE_CASE).findAll(page).count())
        assertFalse(page.substringAfter("var L={").substringBefore("};").contains("<"))
    }

    // ---------- Server

    private fun request(port: Int, line: String, body: String = ""): String =
        Socket("127.0.0.1", port).use { s ->
            val b = body.toByteArray()
            s.getOutputStream().write(("$line HTTP/1.1\r\nHost: x\r\nContent-Type: application/x-www-form-urlencoded\r\nContent-Length: ${b.size}\r\n\r\n").toByteArray() + b)
            s.getOutputStream().flush()
            s.getInputStream().readBytes().toString(Charsets.UTF_8)
        }

    @Test fun serverShowsThePortalAtTheRootAndTheOldPageUnderAdd() {
        val pi = PhoneImport { }
        pi.portal = { PortalPage.page(it) }
        pi.api = { _, _ -> "[]" }
        assertTrue(pi.start(0..0))
        try {
            assertTrue(request(pi.port, "GET /").contains("id=\"v-categories\""))
            val add = request(pi.port, "GET /add")
            assertTrue(add.startsWith("HTTP/1.1 200"))
            assertFalse(add.contains("id=\"v-categories\""))
        } finally { pi.stop() }
    }

    @Test fun serverWithoutPortalKeepsTheOldPage() {
        val pi = PhoneImport { }
        assertTrue(pi.start(0..0))
        try {
            assertFalse(request(pi.port, "GET /").contains("id=\"v-categories\""))
            assertTrue(request(pi.port, "GET /add").startsWith("HTTP/1.1 404"))
        } finally { pi.stop() }
    }

    @Test fun postApiReadsTheBodyAndStillNeedsTheCode() {
        var got: Map<String, String>? = null
        val pi = PhoneImport("482917") { }
        pi.api = { name, q -> if (name == "vhidem") { got = q; "{\"ok\":true}" } else null }
        assertTrue(pi.start(0..0))
        try {
            assertEquals("482917", pi.code)
            assertTrue(request(pi.port, "POST /api/vhidem", "code=1111&a=live&g=A").startsWith("HTTP/1.1 403"))
            assertNull(got)
            val r = request(pi.port, "POST /api/vhidem", "code=482917&a=live&h=1&g=" + java.net.URLEncoder.encode("NL | A\nUK | B", "UTF-8"))
            assertTrue(r, r.startsWith("HTTP/1.1 200"))
            assertEquals(listOf("NL | A", "UK | B"), PortalLogic.bulk(got?.get("g")))
            assertEquals("1", got?.get("h"))
        } finally { pi.stop() }
    }

    @Test fun codeCanBeSwitchedToTheFixedOne() {
        val pi = PhoneImport { }
        assertNotEquals(6, pi.code.length)
        pi.code = "654321"
        assertEquals("654321", pi.code)
    }

    /** B-048: channels of hidden categories are left out; each category is asked once. */
    @Test fun outsideHiddenDropsHiddenCategories() {
        val asked = ArrayList<String>()
        val items = listOf("NL" to 1, "DE" to 2, "NL" to 3, "UK" to 4)
        val out = PortalLogic.outsideHidden(items, { it.first }) { asked.add(it); it == "DE" }
        assertEquals(listOf(1, 3, 4), out.map { it.second })
        assertEquals(listOf("NL", "DE", "UK"), asked)
    }

    /** B-047: "all but these" keeps the order of the area and leaves the named ones out. */
    @Test fun allExceptLeavesTheNamedOnesOut() {
        assertEquals(listOf("A", "C"), PortalLogic.allExcept(listOf("A", "B", "C"), listOf("B", "X")))
        assertEquals(listOf("A", "B"), PortalLogic.allExcept(listOf("A", "B", "A"), emptyList()))
        assertEquals(emptyList<String>(), PortalLogic.allExcept(listOf("A"), listOf("A")))
    }
}
