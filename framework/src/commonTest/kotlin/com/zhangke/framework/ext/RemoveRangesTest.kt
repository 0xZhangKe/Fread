package com.zhangke.framework.ext

import kotlin.test.Test
import kotlin.test.assertEquals

class RemoveRangesTest {

    @Test
    fun emptyInputs() {
        assertEquals("", "".removeRanges(emptyList()))
        assertEquals("", "".removeRanges(listOf(0..0)))
        assertEquals("abc", "abc".removeRanges(emptyList()))
    }

    @Test
    fun removesSingleRangeIncludingBothEndpoints() {
        val text = "abcde"
        assertEquals("cde", text.removeRanges(listOf(0..1)))
        assertEquals("ae", text.removeRanges(listOf(1..3)))
        assertEquals("abc", text.removeRanges(listOf(3..4)))
        assertEquals("abde", text.removeRanges(listOf(2..2)))
        assertEquals("", text.removeRanges(listOf(text.indices)))
        assertEquals("", "a".removeRanges(listOf(0..0)))
    }

    @Test
    fun disjointRangesUseOriginalIndicesRegardlessOfOrder() {
        assertEquals("bdeh", "abcdefgh".removeRanges(listOf(5..6, 0..0, 2..2)))
    }

    @Test
    fun removesAdjacentRangesAndRangesSharingAnEndpoint() {
        val text = "abcdef"
        assertEquals("af", text.removeRanges(listOf(1..2, 3..4)))
        assertEquals("af", text.removeRanges(listOf(1..3, 3..4)))
        assertEquals("", text.removeRanges(listOf(4..5, 0..1, 2..3)))
    }

    @Test
    fun removesPartiallyOverlappingAndChainedRanges() {
        assertEquals("ag", "abcdefg".removeRanges(listOf(1..3, 2..5)))
        assertEquals("ah", "abcdefgh".removeRanges(listOf(5..6, 1..3, 3..5)))
    }

    @Test
    fun nestedRangeAfterLongestRangeKeepsTheFarthestEndpoint() {
        assertEquals("g", "abcdefg".removeRanges(listOf(0..2, 1..5, 2..3)))
    }

    @Test
    fun duplicatesAndRangesWithEqualStartsOrEndsRemoveCharactersOnce() {
        val text = "abcdefg"
        assertEquals("afg", text.removeRanges(listOf(1..4, 1..4)))
        assertEquals("ag", text.removeRanges(listOf(1..2, 1..5, 3..5)))
        assertEquals("ag", text.removeRanges(listOf(1..5, 1..2, 3..5)))
    }

    @Test
    fun preservesGapBetweenOverlappingGroups() {
        assertEquals("ef", "abcdefghij".removeRanges(listOf(7..9, 0..2, 6..8, 1..3)))
    }

    @Test
    fun ignoresEmptyRangesAndEntireRangesWithOutOfBoundsEndpoints() {
        val text = "abcde"
        val ignored = listOf(3..0, 2 until 2, -3..-1, 5..7, -1..2, 3..5, Int.MIN_VALUE..Int.MAX_VALUE)
        assertEquals(text, text.removeRanges(ignored))
        assertEquals("ace", text.removeRanges(ignored + listOf(3..3, 1..1)))
    }

    @Test
    fun usesStringIndicesForUnicodeAndPreservesLineBreaks() {
        assertEquals("甲\n🙂", "甲🙂\n乙🙂".removeRanges(listOf(1..2, 4..4)))
    }

    @Test
    fun allOrderedTriplesOnShortStringMatchPerCharacterRemoval() {
        val text = "abcd"
        val endpoints = -1..text.length
        val candidates = endpoints.flatMap { start -> endpoints.map { end -> start..end } }
        for (first in candidates) {
            for (second in candidates) {
                for (third in candidates) {
                    val ranges = listOf(first, second, third)
                    val expected = text.filterIndexed { index, _ ->
                        ranges.none { it.first >= 0 && it.last < text.length && index in it }
                    }
                    assertEquals(expected, text.removeRanges(ranges), "ranges=$ranges")
                }
            }
        }
    }
}
