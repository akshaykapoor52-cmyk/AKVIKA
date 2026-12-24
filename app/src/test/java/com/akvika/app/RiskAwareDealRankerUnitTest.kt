package com.akvika.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RiskAwareDealRankerUnitTest {

    private val now = 1_800_000_000_000L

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
        price: Long = 7000000L,
        sellerName: String? = "Test Seller",
        rating: Double? = 4.5,
        reviews: Int? = 100,
        sellerVerified: Boolean? = true,
        warranty: String? = "1 year warranty",
        returnPolicy: String? = "7 day return",
        fetchedAt: Long = now,
        deliveryFee: Long? = 0L
    ) = ProductOffer(
        offerId = id,
        product = product,
        retailerName = "Test Retailer",
        sellerName = sellerName,
        sellerRating = rating,
        sellerReviewCount = reviews,
        isSellerVerified = sellerVerified,
        warrantyDetails = warranty,
        returnPolicyDetails = returnPolicy,
        priceInPaise = price,
        deliveryFeeInPaise = deliveryFee,
        availability = ProductAvailability.IN_STOCK,
        sourceUrl = "https://example.com/$id",
        fetchedAtEpochMillis = fetchedAt,
        isVerified = true
    )

    @Test
    fun lowRiskOfferShouldRankBeforeMediumRiskOffer() {
        val lowRisk = createOffer(
            id = "low-risk",
            price = 8000000L
        )

        val mediumRisk = createOffer(
            id = "medium-risk",
            price = 4000000L,
            warranty = null
        )

        val result = RiskAwareDealRanker.rank(
            listOf(mediumRisk, lowRisk),
            now
        )

        assertEquals(
            listOf("low-risk", "medium-risk"),
            result.recommendedOffers.map { it.offerId }
        )
    }

    @Test
    fun highRiskOfferShouldBeExcluded() {
        val safeOffer = createOffer(id = "safe")

        val highRiskOffer = createOffer(
            id = "expired",
            fetchedAt = now -
                ProductOffer.STALE_THRESHOLD_MILLIS - 1
        )

        val result = RiskAwareDealRanker.rank(
            listOf(highRiskOffer, safeOffer),
            now
        )

        assertEquals(
            listOf("safe"),
            result.recommendedOffers.map { it.offerId }
        )

        assertEquals(
            listOf("expired"),
            result.excludedOffers.map { it.offerId }
        )
    }

    @Test
    fun cheapestOfferShouldWinWithinSameRiskLevel() {
        val expensive = createOffer(
            id = "expensive",
            price = 8000000L,
            warranty = null
        )

        val cheap = createOffer(
            id = "cheap",
            price = 5000000L,
            warranty = null
        )

        val result = RiskAwareDealRanker.rank(
            listOf(expensive, cheap),
            now
        )

        assertEquals(
            listOf("cheap", "expensive"),
            result.recommendedOffers.map { it.offerId }
        )
    }

    @Test
    fun allHighRiskOffersShouldProduceNoRecommendations() {
        val first = createOffer(
            id = "expired-one",
            fetchedAt = now -
                ProductOffer.STALE_THRESHOLD_MILLIS - 1
        )

        val second = createOffer(
            id = "expired-two",
            fetchedAt = now -
                ProductOffer.STALE_THRESHOLD_MILLIS - 1
        )

        val result = RiskAwareDealRanker.rank(
            listOf(first, second),
            now
        )

        assertTrue(result.recommendedOffers.isEmpty())
        assertEquals(2, result.excludedOffers.size)
    }

    @Test
    fun emptyInputShouldReturnEmptyResult() {
        val result = RiskAwareDealRanker.rank(
            emptyList(),
            now
        )

        assertTrue(result.recommendedOffers.isEmpty())
        assertTrue(result.excludedOffers.isEmpty())
        assertTrue(result.riskAssessments.isEmpty())
    }

    @Test
    fun riskAssessmentShouldBeRetainedForEveryOffer() {
        val low = createOffer(id = "low")
        val medium = createOffer(
            id = "medium",
            warranty = null
        )
        val high = createOffer(
            id = "high",
            fetchedAt = now -
                ProductOffer.STALE_THRESHOLD_MILLIS - 1
        )

        val result = RiskAwareDealRanker.rank(
            listOf(low, medium, high),
            now
        )

        assertEquals(3, result.riskAssessments.size)

        assertEquals(
            setOf("low", "medium", "high"),
            result.riskAssessments.map { it.offerId }.toSet()
        )
    }
}
