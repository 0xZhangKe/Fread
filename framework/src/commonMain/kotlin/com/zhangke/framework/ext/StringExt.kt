package com.zhangke.framework.ext

inline fun String?.ifNullOrEmpty(block: () -> String): String {
    if (this == null) return block()
    return ifEmpty(block)
}

fun String.removeRanges(ranges: List<IntRange>): String {
    if (ranges.isEmpty() || this.isEmpty()) return this
    val mergedRanges = mutableListOf<IntRange>()
    val sortedRange = ranges.filter { !it.isEmpty() }
        .filter { it.first in indices && it.last in indices }
        .sortedBy { it.first }
    var index = 0
    while (index < sortedRange.size) {
        val currentRange = sortedRange[index]
        var nextIndex = index + 1
        var biggestLast = currentRange.last
        while (nextIndex < sortedRange.size && sortedRange[nextIndex].first <= biggestLast) {
            biggestLast = maxOf(biggestLast, sortedRange[nextIndex].last)
            nextIndex++
        }
        val mergedRange = currentRange.first..biggestLast
        mergedRanges.add(mergedRange)
        index = nextIndex
    }
    return buildString {
        var currentIndex = 0
        for (range in mergedRanges) {
            append(this@removeRanges.substring(currentIndex, range.first))
            currentIndex = range.last + 1
        }
        append(this@removeRanges.substring(currentIndex, this@removeRanges.length))
    }
}
