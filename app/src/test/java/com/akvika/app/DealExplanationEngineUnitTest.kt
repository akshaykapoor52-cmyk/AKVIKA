package com.akvika.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DealExplanationEngineUnitTest {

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

    private fun createOffer(
        id: String,
        price: Long,
        verifiedSeller: Boolean? = null,
        rating: Double? = null,
        reviews: Int? = null,
        warranty: String? = null,
        returnPolicy: String? = null,
        availability: ProductAvailability = ProductAvailability.IN_STOCK
    ) = ProductOffer(
        offerId = id,
        product = product.copy(),
        retailerName = "Test Retailer",
        isSellerVerified = verifiedSeller,
        sellerRating = rating,
        sellerReviewCount = reviews,
        warrantyDetails = warranty,
        returnPolicyDetails = returnPolicy,
        priceInPaise = price,
        deliveryFeeInPaise = 0L,
        availability = availability,
        sourceUrl = "https://example.com/$id",
        fetchedAtEpochMillis = 100_000_000L,
        isVerified = true
    )

    private fun comparison(
        offers: List<ProductOffer>
    ) = OfferComparisonResult(
        matchedOffers = offers,
        recommendedOffers = BestDealRanker.rank(offers),
        insufficientDataOffers = emptyList(),
        mismatchedOffers = emptyList()
    )

    @Test
    fun firstRankedOfferShouldReceiveBestOverallAward() {
        val result = DealExplanationEngine.explain(
            comparison(
                listOf(
                    createOffer("first", 5000000L, true),
                    createOffer("second", 6000000L, true)
                )
            )
        )

        assertEquals("first", result.bestOverallOfferId)
        assertTrue(
            result.explanations.first().awards.contains(
                DealAward.BEST_OVERALL
            )
        )
    }

    @Test
    fun cheapestVerifiedSellerShouldReceiveAward() {
        val result = DealExplanationEngine.explain(
            comparison(
                listOf(
                    createOffer("expensive", 6000000L, true),
                    createOffer("cheap", 4000000L, true),
                    createOffer("unknown", 3000000L, null)
                )
            )
        )

        val cheap = result.explanations.first {
            it.offerId == "cheap"
        }

        assertTrue(
            cheap.awards.contains(DealAward.CHEAPEST_VERIFIED_SELLER)
        )

        assertFalse(
            result.explanations.first {
                it.offerId == "unknown"
            }.awards.contains(DealAward.CHEAPEST_VERIFIED_SELLER)
        )
    }

    @Test
    fun highestValidSellerRatingShouldReceiveAward() {
        val result = DealExplanationEngine.explain(
            comparison(
                listOf(
                    createOffer("lower", 4000000L, true, 4.2, 100),
                    createOffer("higher", 5000000L, true, 4.8, 200)
                )
            )
        )

        val highest = result.explanations.first {
            it.offerId == "higher"
        }

        assertTrue(
            highest.awards.contains(DealAward.HIGHEST_RATED_SELLER)
        )
    }

    @Test
    fun bestProtectionShouldReceiveAward() {
        val result = DealExplanationEngine.explain(
            comparison(
                listOf(
                    createOffer(
                        "no-protection",
                        3000000L,
                        true
                    ),
                    createOffer(
                        "full-protection",
                        5000000L,
                        true,
                        warranty = "1 year warranty",
                        returnPolicy = "7 day return policy"
                    )
                )
            )
        )

        val protected = result.explanations.first {
            it.offerId == "full-protection"
        }

        assertTrue(
            protected.awards.contains(DealAward.BEST_PROTECTION)
        )
    }

    @Test
    fun invalidSellerRatingShouldNotReceiveHighestRatedAward() {
        val result = DealExplanationEngine.explain(
            comparison(
                listOf(
                    createOffer("invalid", 3000000L, true, 5.0, 0),
                    createOffer("valid", 4000000L, true, 4.5, 100)
                )
            )
        )

        assertTrue(
            result.explanations.first {
                it.offerId == "valid"
            }.awards.contains(DealAward.HIGHEST_RATED_SELLER)
        )

        assertFalse(
            result.explanations.first {
                it.offerId == "invalid"
            }.awards.contains(DealAward.HIGHEST_RATED_SELLER)
        )
    }

    @Test
    fun emptyRecommendationsShouldReturnEmptyExplanation() {
        val result = DealExplanationEngine.explain(comparison(emptyList()))

        assertEquals(null, result.bestOverallOfferId)
        assertTrue(result.explanations.isEmpty())
    }

    @Test
    fun explanationsShouldFollowRankingOrder() {
        val result = DealExplanationEngine.explain(
            comparison(
                listOf(
                    createOffer("expensive", 6000000L, true),
                    createOffer("cheap", 4000000L, true)
                )
            )
        )

        assertEquals(
            listOf(1, 2),
            result.explanations.map { it.rankingPosition }
        )

        assertTrue(
            result.explanations.first().rankingSummary.contains("first")
        )

        assertTrue(
            result.explanations.last().rankingSummary.contains("2 of 2")
        )
    }

    @Test
    fun explanationShouldNotClaimUnknownSellerIsVerified() {
        val result = DealExplanationEngine.explain(
            comparison(
                listOf(
                    createOffer("unknown", 4000000L, null)
                )
            )
        )

        val explanation = result.explanations.single()

        assertTrue(
            explanation.reasons.any {
                it.contains("verification: Unknown")
            }
        )

        assertFalse(
            explanation.awards.contains(
                DealAward.CHEAPEST_VERIFIED_SELLER
            )
        )
    }
}
