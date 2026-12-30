package com.flashdeal.bot.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityHistoryCodecTest {
    @Test
    fun encodeAndDecodePreservesEntriesAndSortsNewestFirst() {
        val input = listOf(
            ActivityHistoryEntry("Promo ditambahkan", "Headset", 100L),
            ActivityHistoryEntry("Promo dihapus", "Mouse", 300L),
            ActivityHistoryEntry("Promo diperbarui", "Keyboard", 200L)
        )

        val result = ActivityHistoryCodec.decode(ActivityHistoryCodec.encode(input))

        assertEquals(listOf("Mouse", "Keyboard", "Headset"), result.map { it.title })
        assertEquals(listOf(300L, 200L, 100L), result.map { it.timestampMillis })
    }

    @Test
    fun malformedJsonReturnsEmptyHistory() {
        assertTrue(ActivityHistoryCodec.decode("{not-json").isEmpty())
    }

    @Test
    fun invalidEntriesAreSkipped() {
        val raw = """[{"action":"","title":"Ignored","timestamp":10},{"action":"Promo ditambahkan","title":"Valid","timestamp":20}]"""

        val result = ActivityHistoryCodec.decode(raw)

        assertEquals(1, result.size)
        assertEquals("Valid", result.single().title)
    }
}
