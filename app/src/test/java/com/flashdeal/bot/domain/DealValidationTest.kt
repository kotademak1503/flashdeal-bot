package com.flashdeal.bot.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DealValidationTest {
    @Test fun acceptsHttpsProductLink() {
        assertTrue(DealValidation.isValidProductUrl("https://shopee.co.id/product/123"))
    }

    @Test fun rejectsUnsafeOrMalformedLink() {
        assertFalse(DealValidation.isValidProductUrl("javascript:alert(1)"))
        assertFalse(DealValidation.isValidProductUrl("not-a-url"))
    }

    @Test fun validatesScheduleFormat() {
        assertTrue(DealValidation.isValidSchedule("2027-01-15 20:30"))
        assertFalse(DealValidation.isValidSchedule("15/01/2027 20:30"))
    }

    @Test fun acceptsCompleteDeal() {
        assertNull(
            DealValidation.validate(
                "Headphone", "Rp150.000",
                "https://shopee.co.id/headphone",
                "2027-01-15 20:30"
            )
        )
    }
}
