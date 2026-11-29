package com.ipvio.stream

import org.junit.Assert.assertTrue
import org.junit.Test

/** Every home row and Boomer row name and description has a Dutch text (before 29 Nov 2026 they showed in English). */
class HomeRowsNlTest {
    @Test fun everyRowHasDutch() {
        val nl = (listOf(DictNl1, DictNl2, DictNl3, DictNl4, DictNl5, DictNl6, DictHomeRowsNl))
            .flatMap { b -> b.lines().filter { '¦' in it }.map { it.substringBefore('¦').trim() to it.substringAfter('¦').trim() } }.toMap()
        val missing = (HomeLayout.blocks + BoomerLayout.blocks).flatMap { listOf(it.title, it.sub) }.distinct()
            .filter { nl[it].isNullOrBlank() }
        assertTrue(missing.joinToString("\n"), missing.isEmpty())
    }
}
