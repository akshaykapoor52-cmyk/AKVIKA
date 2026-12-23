
package com.akvika.app

import org.junit.Assert.assertEquals
import org.junit.Test

class OfferComparisonRankingUnitTest {

    private val product = ProductIdentity(
        brand = "Apple",
        model = "iPhone 16",
        category = ProductCategory.SMARTPHONE,
        modelNumber = "TEST-IP16-128-BLACK",
        storage = "128 GB",
        color = "Black",
        condition = "New",
        region = "India",
        requiredAttributes = setOf(
            ProductAttribute.STORAGE,
            ProductAttribute.COLOR
        )
    )

    private val now = 100_000_000L

    private fun createOffer(
        id: String,
        price: Long,
        availability: ProductAvailability,
        verified: Boolean = true,
        fetchedAt: Long = now - 30 * 60 * 1000L,
        deliveryFee: Long? = 0L
    ) = ProductOffer(
        offerId = id,
        product = product.copy(),
        retailerName = "Test Retailer",
        priceInPaise = price,
        deliveryFeeInPaise = deliveryFee,
        availability = availability,
        sourceUrl = "https://example.com/$id",
        fetchedAtEpochMillis = fetchedAt,
        isVerified = verified
    )

    @Test
    fun comparisonShouldPrioritizeStockAvailabilityOverPrice() {
        val offers = listOf(
            createOffer(
                "cheaper-out-of-stock",
                4000000L,
                ProductAvailability.OUT_OF_STOCK
            ),
            createOffer(
                "in-stock",
                5000000L,
                ProductAvailability.IN_STOCK
            ),
            createOffer(
                "limited-stock",
                4500000L,
                ProductAvailability.LIMITED_STOCK
            )
        )

        val result = OfferComparison.compare(
            product,
            offers,
            now
        )

        assertEquals(
            listOf(
                "in-stock",
                "limited-stock",
                "cheaper-out-of-stock"
            ),
            result.recommendedOffers.map { it.offerId }
        )
    }

    @Test
    fun comparisonShouldExcludeUnverifiedAndStaleOffersBeforeRanking() {
        val offers = listOf(
            createOffer(
                "valid",
                5000000L,
                ProductAvailability.IN_STOCK
            ),
            createOffer(
                "unverified",
                4000000L,
                ProductAvailability.IN_STOCK,
                verified = false
            ),
            createOffer(
                "stale",
                3000000L,
                ProductAvailability.IN_STOCK,
                fetchedAt = now -
                    ProductOffer.FRESH_THRESHOLD_MILLIS - 1L
            )
        )

        val result = OfferComparison.compare(
            product,
            offers,
            now
        )

        assertEquals(
            listOf("valid"),
            result.recommendedOffers.map { it.offerId }
        )
    }

    @Test
    fun comparisonShouldRankByTotalPriceWithinSameAvailability() {
        val offers = listOf(
            createOffer(
                "higher-total",
                4000000L,
                ProductAvailability.IN_STOCK,
                deliveryFee = 300000L
            ),
            createOffer(
                "lower-total",
                4200000L,
                ProductAvailability.IN_STOCK,
                deliveryFee = 0L
            )
        )

        val result = OfferComparison.compare(
            product,
            offers,
            now
        )

        assertEquals(
            listOf("lower-total", "higher-total"),
            result.recommendedOffers.map { it.offerId }
        )
    }
}
