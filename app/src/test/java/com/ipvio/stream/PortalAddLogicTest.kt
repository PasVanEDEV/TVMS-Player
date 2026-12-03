package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-046: queue and state of playlists added from the portal. */
class PortalAddLogicTest {
    @Test fun enqueueAppendsInOrder() {
        assertEquals(listOf("http://a", "http://b"), PortalAddLogic.enqueue(PortalAddLogic.enqueue(emptyList(), "http://a"), "http://b"))
    }

    @Test fun enqueueSkipsDuplicatesAndBlank() {
        val q = listOf("http://a")
        assertEquals(q, PortalAddLogic.enqueue(q, "http://a"))
        assertEquals(q, PortalAddLogic.enqueue(q, " "))
    }

    @Test fun enqueueStopsAtTheLimit() {
        var q = emptyList<String>()
        for (i in 1..PortalAddLogic.MAX_QUEUE + 2) q = PortalAddLogic.enqueue(q, "http://s$i")
        assertEquals(PortalAddLogic.MAX_QUEUE, q.size)
        assertEquals("http://s1", q.first())
    }

    @Test fun cleanRemovesLogins() {
        val e = PortalAddLogic.clean("HTTP 403 http://srv.tld:8080/get.php?username=jan&password=geheim&type=m3u and http://jan:geheim@srv.tld/x mac=00:1A:79:00:00:01")
        assertFalse(e, e.contains("jan"))
        assertFalse(e, e.contains("geheim"))
        assertFalse(e, e.contains("00:1A"))
        assertTrue(e, e.contains("type=m3u"))
        assertTrue(e, e.contains("srv.tld"))
    }

    @Test fun cleanCutsLongTexts() {
        assertEquals(300, PortalAddLogic.clean("x".repeat(500)).length)
    }

    @Test fun busyRefusesUseRemoveAndReload() {
        assertTrue(PortalAddLogic.refuse(loading = true))
        assertFalse(PortalAddLogic.refuse(loading = false))
        assertFalse(PortalAddLogic.refuse(loading = true, useOnActive = true))
        assertEquals("{\"ok\":false,\"busy\":true}", PortalAddLogic.BUSY)
    }

    @Test fun stateJsonIdle() {
        assertEquals("{\"busy\":false,\"run\":\"\",\"q\":[],\"last\":null}", PortalAddLogic.stateJson(false, null, emptyList(), null))
    }

    @Test fun stateJsonWithQueueAndResult() {
        val j = PortalAddLogic.stateJson(true, "a.tld", listOf("b.tld"), PortalAddLogic.Result("c.tld", false, "Server \"down\""))
        assertEquals("{\"busy\":true,\"run\":\"a.tld\",\"q\":[\"b.tld\"],\"last\":{\"h\":\"c.tld\",\"ok\":false,\"err\":\"Server \\\"down\\\"\"}}", j)
    }
}
