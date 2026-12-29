package com.flashdeal.bot.online

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PromoFeedClientTest {
    private val client = PromoFeedClient()

    @Test
    fun parsesArrayFeedAndIsoDate() {
        val promos = client.parse(
            """[{"id":"p1","title":"Headphone","store":"Toko A","price":"Rp99.000","url":"https://example.com/p/1","startAt":"2027-01-15T13:00:00Z"}]"""
        )
        assertEquals(1, promos.size)
        assertEquals("Headphone", promos.first().title)
        assertEquals("Toko A", promos.first().store)
        assertTrue(promos.first().startAtMillis > 0L)
    }

    @Test
    fun parsesWrappedItemsAndMillis() {
        val promos = client.parse(
            """{"items":[{"title":"Mouse","url":"https://example.com/mouse","startAtMillis":1800000000000}]}"""
        )
        assertEquals(1, promos.size)
        assertEquals(1800000000000L, promos.first().startAtMillis)
    }

    @Test
    fun ignoresItemsWithoutHttpsUrlOrStartTime() {
        val promos = client.parse(
            """[{"title":"Invalid URL","url":"http://example.com","startAtMillis":1800000000000},{"title":"No time","url":"https://example.com/no-time"}]"""
        )
        assertTrue(promos.isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownFeedShape() {
        client.parse("""{"products":[]}""")
    }
}
