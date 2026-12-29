package com.flashdeal.bot.domain

import com.flashdeal.bot.data.DealEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartAssistantEngineTest {
    private fun deal(
        id: Long,
        title: String,
        url: String = "https://shop.example/item/$id",
        store: String = "Toko A",
        start: Long
    ) = DealEntity(
        id = id,
        title = title,
        store = store,
        price = "Rp100.000",
        productUrl = url,
        startAtMillis = start
    )

    @Test
    fun givesSetupGuidanceWhenNoDealsExist() {
        val insights = SmartAssistantEngine.analyze(emptyList(), 1_000L)
        assertEquals(1, insights.size)
        assertTrue(insights.first().title.contains("Mulai pantau"))
    }

    @Test
    fun prioritizesTheNearestUpcomingDeal() {
        val now = 1_000_000L
        val insights = SmartAssistantEngine.analyze(
            listOf(
                deal(1, "Nanti", start = now + 90_000L),
                deal(2, "Paling dekat", start = now + 30_000L)
            ),
            now
        )
        assertTrue(insights.first().title.contains("Paling dekat"))
        assertEquals(2L, insights.first().relatedDealId)
    }

    @Test
    fun flagsDealsStartingWithinTwentyFourHours() {
        val now = 1_000_000L
        val insights = SmartAssistantEngine.analyze(
            listOf(deal(1, "Segera", start = now + 2 * 60 * 60 * 1_000L)),
            now
        )
        assertTrue(insights.any { it.title.contains("Segera dimulai") })
    }

    @Test
    fun detectsDuplicateProductLinksIgnoringCaseAndTrailingSlash() {
        val now = 1_000L
        val insights = SmartAssistantEngine.analyze(
            listOf(
                deal(1, "Item A", url = "https://SHOP.example/product/1/", start = now + 100_000L),
                deal(2, "Item A salinan", url = "https://shop.example/product/1", start = now + 200_000L)
            ),
            now
        )
        assertTrue(insights.any { it.title.contains("duplikat") })
    }

    @Test
    fun doesNotTreatDifferentProductQueryParametersAsDuplicates() {
        val now = 1_000L
        val insights = SmartAssistantEngine.analyze(
            listOf(
                deal(1, "Item A", url = "https://shop.example/product?id=1", start = now + 100_000L),
                deal(2, "Item B", url = "https://shop.example/product?id=2", start = now + 200_000L)
            ),
            now
        )
        assertFalse(insights.any { it.title.contains("duplikat") })
    }

    @Test
    fun warnsWhenSavedDealsHavePassedTheirStartTime() {
        val insights = SmartAssistantEngine.analyze(
            listOf(deal(1, "Promo lama", start = 500L)),
            1_000L
        )
        assertTrue(insights.any { it.title.contains("tinjau") })
    }
}
