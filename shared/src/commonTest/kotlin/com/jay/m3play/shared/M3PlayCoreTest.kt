/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class M3PlayCoreTest {
    @Test
    fun parsesTimedTtmlLyricsIntoSharedLines() {
        val xml = """<tt xmlns="http://www.w3.org/ns/ttml"><body><p begin="00:00:01.000" end="00:00:03.000"><span begin="00:00:01.000" end="00:00:02.000">Hello </span><span begin="00:00:02.000" end="00:00:03.000">world</span></p></body></tt>"""
        val lines = M3PlayCore().parseLyrics(xml)
        assertEquals(1, lines.size)
        assertEquals("Hello world", lines.single().text)
        assertEquals(1000, lines.single().startMs)
        assertEquals(3000, lines.single().endMs)
    }

    @Test
    fun parsesPlainLrcTimestamps() {
        val lines = M3PlayCore().parseLyrics("[00:01.00]First line\n[00:03.50]Second line")
        assertEquals(listOf("First line", "Second line"), lines.map { it.text })
        assertEquals(listOf(1000, 3500), lines.map { it.startMs })
        assertTrue(lines.all { it.endMs >= it.startMs })
    }
}
