
package com.akvika.app

import org.junit.Assert.assertEquals
import org.junit.Test

class OfferRecommendationUnitTest {

    private val selectedProduct = ProductIdentity(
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
        verified: Boolean = true,
        fetchedAt: Long = now - 30 * 60 * 1000L,
        deliveryFee: Long? = 0L
    ) = ProductOffer(
        offerId = id,
        product = selectedProduct.copy(),
        retailerName = "Test Retailer",
        priceInPaise = 5000000L,
        deliveryFeeInPaise = deliveryFee,
        sourceUrl = "https://example.com/$id",
        fetchedAtEpochMillis = fetchedAt,
        isVerified = verified
    )

    @Test
    fun freshVerifiedOfferShouldBeRecommended() {
        val offer = createOffer("fresh")

        val result = OfferComparison.compare(
            selectedProduct,
            listOf(offer),
            now
        )

        assertEquals(
            listOf("fresh"),
            result.recommendedOffers.map { it.offerId }
        )
    }

    @Test
    fun unverifiedOfferShouldNotBeRecommended() {
        val offer = createOffer(
            "unverified",
            verified = false
        )

        val result = OfferComparison.compare(
            selectedProduct,
            listOf(offer),
            now
        )

        assertEquals(
            emptyList<String>(),
            result.recommendedOffers.map { it.offerId }
        )
    }

    @Test
    fun staleOfferShouldNotBeRecommended() {
        val offer = createOffer(
            "stale",
            fetchedAt = now - ProductOffer.FRESH_THRESHOLD_MILLIS - 1L
        )

        val result = OfferComparison.compare(
            selectedProduct,
            listOf(offer),
            now
        )

        assertEquals(
            emptyList<String>(),
            result.recommendedOffers.map { it.offerId }
        )
    }

    @Test
    fun expiredOfferShouldNotBeRecommended() {
        val offer = createOffer(
            "expired",
            fetchedAt = now - ProductOffer.STALE_THRESHOLD_MILLIS - 1L
        )

        val result = OfferComparison.compare(
            selectedProduct,
            listOf(offer),
            now
        )

        assertEquals(
            emptyList<String>(),
            result.recommendedOffers.map { it.offerId }
        )
    }

    @Test
    fun unknownFreshnessShouldNotBeRecommended() {
        val offer = createOffer(
            "unknown",
            fetchedAt = 0L
        )

        val result = OfferComparison.compare(
            selectedProduct,
            listOf(offer),
            now
        )

        assertEquals(
            emptyList<String>(),
            result.recommendedOffers.map { it.offerId }
        )
    }

    @Test
    fun unknownDeliveryFeeShouldNotBeRecommended() {
        val offer = createOffer(
            "unknown-delivery",
            deliveryFee = null
        )

        val result = OfferComparison.compare(
            selectedProduct,
            listOf(offer),
            now
        )

        assertEquals(
            emptyList<String>(),
            result.recommendedOffers.map { it.offerId }
        )
    }

    @Test
    fun ineligibleExactMatchShouldRemainInMatchedOffers() {
        val offer = createOffer(
            "unverified",
            verified = false
        )

        val result = OfferComparison.compare(
            selectedProduct,
            listOf(offer),
            now
        )

        assertEquals(
            listOf("unverified"),
            result.matchedOffers.map { it.offerId }
        )

        assertEquals(
            emptyList<String>(),
            result.recommendedOffers.map { it.offerId }
        )
    }
}
