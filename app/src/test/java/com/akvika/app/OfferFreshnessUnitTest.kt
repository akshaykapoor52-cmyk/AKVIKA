
package com.akvika.app

import org.junit.Assert.assertEquals
import org.junit.Test

class OfferFreshnessUnitTest {

    private val testProduct = ProductIdentity(
        brand = "Apple",
        model = "iPhone 16",
        category = ProductCategory.SMARTPHONE
    )

    private fun createOffer(fetchedAt: Long) = ProductOffer(
        offerId = "test-offer",
        product = testProduct,
        retailerName = "Test Retailer",
        priceInPaise = 500000L,
        deliveryFeeInPaise = 0L,
        sourceUrl = "https://example.com/product",
        fetchedAtEpochMillis = fetchedAt
    )

    @Test
    fun recentlyFetchedOfferShouldBeFresh() {
        val now = 10000000L
        val offer = createOffer(now - 30 * 60 * 1000L)

        assertEquals(
            OfferFreshness.FRESH,
            offer.freshnessAt(now)
        )
    }

    @Test
    fun exactlyOneHourOldOfferShouldBeFresh() {
        val now = 10000000L
        val offer = createOffer(
            now - ProductOffer.FRESH_THRESHOLD_MILLIS
        )

        assertEquals(
            OfferFreshness.FRESH,
            offer.freshnessAt(now)
        )
    }

    @Test
    fun offerOlderThanOneHourShouldBeStale() {
        val now = 10000000L
        val offer = createOffer(
            now - ProductOffer.FRESH_THRESHOLD_MILLIS - 1L
        )

        assertEquals(
            OfferFreshness.STALE,
            offer.freshnessAt(now)
        )
    }

    @Test
    fun exactlyTwentyFourHourOldOfferShouldBeStale() {
        val now = 100000000L
        val offer = createOffer(
            now - ProductOffer.STALE_THRESHOLD_MILLIS
        )

        assertEquals(
            OfferFreshness.STALE,
            offer.freshnessAt(now)
        )
    }

    @Test
    fun offerOlderThanTwentyFourHoursShouldBeExpired() {
        val now = 100000000L
        val offer = createOffer(
            now - ProductOffer.STALE_THRESHOLD_MILLIS - 1L
        )

        assertEquals(
            OfferFreshness.EXPIRED,
            offer.freshnessAt(now)
        )
    }

    @Test
    fun zeroTimestampShouldBeUnknown() {
        val offer = createOffer(0L)

        assertEquals(
            OfferFreshness.UNKNOWN,
            offer.freshnessAt(10000000L)
        )
    }

    @Test
    fun futureTimestampShouldBeUnknown() {
        val now = 10000000L
        val offer = createOffer(now + 1000L)

        assertEquals(
            OfferFreshness.UNKNOWN,
            offer.freshnessAt(now)
        )
    }
}
