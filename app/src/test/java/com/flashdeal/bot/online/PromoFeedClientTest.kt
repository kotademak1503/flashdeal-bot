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
    fun parsesOptionalNumericPriceAmount() {
        val promos = client.parse(
            """[{"title":"Phone","url":"https://example.com/phone","startAtMillis":1800000000000,"priceAmount":1250000}]"""
        )
        assertEquals(1250000L, promos.single().priceAmount)
    }

    @Test
    fun ignoresNonPositiveOrNonNumericPriceAmounts() {
        val promos = client.parse(
            """[
              {"title":"Zero","url":"https://example.com/zero","startAtMillis":1800000000000,"priceAmount":0},
              {"title":"Text","url":"https://example.com/text","startAtMillis":1800000000000,"priceAmount":"Rp99.000"}
            ]"""
        )
        assertTrue(promos.all { it.priceAmount == null })
    }

    @Test
    fun fallsBackToProductUrlWhenUrlIsBlank() {
        val promos = client.parse(
            """[{"title":"Keyboard","url":"","productUrl":"https://example.com/keyboard","startAtMillis":1800000000000}]"""
        )
        assertEquals(1, promos.size)
        assertEquals("https://example.com/keyboard", promos.first().productUrl)
    }

    @Test
    fun makesDuplicateFeedIdsUnique() {
        val promos = client.parse(
            """[
              {"id":"same","title":"One","url":"https://example.com/1","startAtMillis":1800000000000},
              {"id":"same","title":"Two","url":"https://example.com/2","startAtMillis":1800000000000}
            ]"""
        )
        assertEquals(2, promos.size)
        assertTrue(promos[0].id != promos[1].id)
    }

    @Test
    fun ignoresItemsWithoutHttpsUrlOrStartTime() {
        val promos = client.parse(
            """[
              {"title":"Invalid URL","url":"http://example.com","startAtMillis":1800000000000},
              {"title":"No time","url":"https://example.com/no-time"},
              {"title":"Credentials","url":"https://user:pass@example.com/item","startAtMillis":1800000000000}
            ]"""
        )
        assertTrue(promos.isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownFeedShape() {
        client.parse("""{"products":[]}""")
    }

    @Test(expected = org.json.JSONException::class)
    fun rejectsMalformedJson() {
        client.parse("""{"items":[}""")
    }
}
