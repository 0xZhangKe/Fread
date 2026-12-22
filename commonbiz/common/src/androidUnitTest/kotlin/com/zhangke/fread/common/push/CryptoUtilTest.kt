package com.zhangke.fread.common.push

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith

class CryptoUtilTest {

    @Test
    fun preservesBinaryContentWhenPaddingLengthIsZero() {
        val content = byteArrayOf(0, -1, 42, 0)
        assertContentEquals(content, CryptoUtil.removeAesGcmPadding(byteArrayOf(0, 0) + content))
    }

    @Test
    fun readsUnsignedBigEndianPaddingLength() {
        val content = byteArrayOf(0, 42)
        val record = byteArrayOf(1, -1) + ByteArray(511) + content
        assertContentEquals(content, CryptoUtil.removeAesGcmPadding(record))
    }

    @Test
    fun acceptsEmptyContentAfterPadding() {
        assertContentEquals(ByteArray(0), CryptoUtil.removeAesGcmPadding(byteArrayOf(0, 1, 0)))
    }

    @Test
    fun rejectsTruncatedLengthOrPadding() {
        assertFailsWith<IllegalArgumentException> {
            CryptoUtil.removeAesGcmPadding(byteArrayOf(0))
        }
        assertFailsWith<IllegalArgumentException> {
            CryptoUtil.removeAesGcmPadding(byteArrayOf(0, 2, 0))
        }
    }

    @Test
    fun rejectsNonZeroPadding() {
        assertFailsWith<IllegalArgumentException> {
            CryptoUtil.removeAesGcmPadding(byteArrayOf(0, 2, 0, 1, 42))
        }
    }
}
