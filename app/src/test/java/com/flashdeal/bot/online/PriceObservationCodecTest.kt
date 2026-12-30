package com.flashdeal.bot.online

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PriceObservationCodecTest {
    @Test
    fun roundTripsPriceSnapshots() {
        val input = linkedMapOf("product-a" to 99000L, "product-b" to 125000L)
        assertEquals(input, PriceObservationCodec.decode(PriceObservationCodec.encode(input)))
    }

    @Test
    fun malformedOrNonArrayJsonReturnsEmptySnapshots() {
        assertTrue(PriceObservationCodec.decode("{bad-json").isEmpty())
        assertTrue(PriceObservationCodec.decode("{\"id\":\"a\",\"amount\":100}").isEmpty())
    }

    @Test
    fun skipsBlankIdsAndInvalidAmounts() {
        val raw = """[
            {"id":"","amount":100},
            {"id":"zero","amount":0},
            {"id":"negative","amount":-1},
            {"id":"valid","amount":25000}
        ]"""
        assertEquals(mapOf("valid" to 25000L), PriceObservationCodec.decode(raw))
    }

    @Test
    fun capsStoredSnapshotsAtTwoHundred() {
        val input = (1..250).associate { "product-$it" to it.toLong() }
        val decoded = PriceObservationCodec.decode(PriceObservationCodec.encode(input))
        assertEquals(PriceObservationCodec.MAX_ENTRIES, decoded.size)
        assertEquals(250L, decoded["product-250"])
        assertEquals(51L, decoded["product-51"])
    }
}
