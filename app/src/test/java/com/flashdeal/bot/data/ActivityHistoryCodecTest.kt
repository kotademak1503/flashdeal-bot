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
    fun malformedOrNonArrayJsonReturnsEmptyHistory() {
        assertTrue(ActivityHistoryCodec.decode("{not-json").isEmpty())
        assertTrue(ActivityHistoryCodec.decode("{\"action\":\"Promo\",\"title\":\"A\",\"timestamp\":1}").isEmpty())
    }

    @Test
    fun invalidEntriesAreSkipped() {
        val raw = """[{"action":"","title":"Ignored","timestamp":10},{"action":"Promo ditambahkan","title":"Valid","timestamp":20},{"action":"Promo","title":"No timestamp","timestamp":0},{"action":"Promo","title":"","timestamp":30}]"""

        val result = ActivityHistoryCodec.decode(raw)

        assertEquals(1, result.size)
        assertEquals("Valid", result.single().title)
    }

    @Test
    fun encodeAndDecodeLimitHistoryToFiftyEntries() {
        val input = (75L downTo 1L).map {
            ActivityHistoryEntry("Promo ditambahkan", "Promo $it", it)
        }

        val result = ActivityHistoryCodec.decode(ActivityHistoryCodec.encode(input))

        assertEquals(50, result.size)
        assertEquals("Promo 75", result.first().title)
        assertEquals("Promo 26", result.last().title)
    }

    @Test
    fun encodeSkipsBlankOrInvalidEntriesAndTrimsText() {
        val input = listOf(
            ActivityHistoryEntry("  ", "Ignored", 100L),
            ActivityHistoryEntry("Promo", "  ", 200L),
            ActivityHistoryEntry(" Promo ditambahkan ", " Headset ", 300L),
            ActivityHistoryEntry("Promo", "Invalid timestamp", 0L)
        )

        val result = ActivityHistoryCodec.decode(ActivityHistoryCodec.encode(input))

        assertEquals(1, result.size)
        assertEquals("Promo ditambahkan", result.single().action)
        assertEquals("Headset", result.single().title)
    }
}
