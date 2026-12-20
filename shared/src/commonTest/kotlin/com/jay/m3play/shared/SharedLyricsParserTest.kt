/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SharedLyricsParserTest {
    @Test
    fun parsesPlainLrcIntoLines() {
        val lines = SharedLyricsParser.parse("[00:01.00]First line\n[00:05.50]Second line")
        assertEquals(2, lines.size)
        assertEquals("First line", lines[0].text)
        assertEquals(1_000, lines[0].startMs)
        assertEquals("Second line", lines[1].text)
        assertEquals(5_500, lines[1].startMs)
        assertTrue(lines[0].words.isEmpty())
        assertTrue(SharedLyricsParser.isTimed(lines))
    }

    @Test
    fun parsesEnhancedLrcWithWordTimings() {
        val lines = SharedLyricsParser.parse("[00:12.34]<00:12.34>Hel<00:12.60>lo <00:12.90>World")
        assertEquals(1, lines.size)
        val line = lines[0]
        assertEquals("Hello World", line.text)
        assertEquals(3, line.words.size)
        assertEquals("Hel", line.words[0].text)
        assertEquals(12_340, line.words[0].startMs)
        assertEquals(12_600, line.words[0].endMs)
        assertEquals("lo ", line.words[1].text)
        assertEquals(12_600, line.words[1].startMs)
        assertEquals("World", line.words[2].text)
        assertEquals(12_900, line.words[2].startMs)
        assertTrue(line.words[2].endMs > line.words[2].startMs)
        assertTrue(SharedLyricsParser.hasWordTimings(lines))
    }

    @Test
    fun parsesQrcWithWordTimings() {
        val lines = SharedLyricsParser.parse("[1000,2000]Hello(1000,500) world(1500,700)")
        assertEquals(1, lines.size)
        val line = lines[0]
        assertEquals("Hello world", line.text)
        assertEquals(1_000, line.startMs)
        assertEquals(3_000, line.endMs)
        assertEquals(2, line.words.size)
        assertEquals("Hello", line.words[0].text)
        assertEquals(1_000, line.words[0].startMs)
        assertEquals(1_500, line.words[0].endMs)
        assertEquals(" world", line.words[1].text)
        assertEquals(1_500, line.words[1].startMs)
        assertEquals(2_200, line.words[1].endMs)
    }

    @Test
    fun parsesNeteaseYrcWithWordTimings() {
        val lines = SharedLyricsParser.parse("[12580,3470](12580,250,0)难(12830,300,0)以")
        assertEquals(1, lines.size)
        val line = lines[0]
        assertEquals("难以", line.text)
        assertEquals(12_580, line.startMs)
        assertEquals(2, line.words.size)
        assertEquals("难", line.words[0].text)
        assertEquals(12_580, line.words[0].startMs)
        assertEquals(12_830, line.words[0].endMs)
        assertEquals("以", line.words[1].text)
        assertEquals(12_830, line.words[1].startMs)
        assertEquals(13_130, line.words[1].endMs)
    }

    @Test
    fun plainTextFallsBackToUntimedLines() {
        val lines = SharedLyricsParser.parse("Line one\nLine two")
        assertEquals(2, lines.size)
        assertEquals("Line one", lines[0].text)
        assertFalse(SharedLyricsParser.isTimed(lines))
        assertFalse(SharedLyricsParser.hasWordTimings(lines))
    }
}
