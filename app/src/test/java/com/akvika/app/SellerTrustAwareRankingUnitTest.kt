package com.akvika.app

import org.junit.Assert.assertEquals
import org.junit.Test

class SellerTrustAwareRankingUnitTest {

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
        availability: ProductAvailability =
            ProductAvailability.IN_STOCK
    ) = ProductOffer(
        offerId = id,
        product = product.copy(),
        retailerName = "Test Retailer",
        sellerRating = rating,
        sellerReviewCount = reviews,
        isSellerVerified = verifiedSeller,
        warrantyDetails = warranty,
        returnPolicyDetails = returnPolicy,
        priceInPaise = price,
        deliveryFeeInPaise = 0L,
        availability = availability,
        sourceUrl = "https://example.com/$id",
        fetchedAtEpochMillis = 100_000_000L,
        isVerified = true
    )

    @Test
    fun verifiedSellerShouldRankBeforeUnverifiedSeller() {
        val offers = listOf(
            createOffer("unverified", 4000000L, false),
            createOffer("verified", 5000000L, true)
        )

        assertEquals(
            listOf("verified", "unverified"),
            BestDealRanker.rank(offers).map { it.offerId }
        )
    }

    @Test
    fun unknownVerificationShouldRankBetweenVerifiedAndUnverified() {
        val offers = listOf(
            createOffer("unverified", 3000000L, false),
            createOffer("unknown", 2000000L, null),
            createOffer("verified", 5000000L, true)
        )

        assertEquals(
            listOf("verified", "unknown", "unverified"),
            BestDealRanker.rank(offers).map { it.offerId }
        )
    }

    @Test
    fun higherValidSellerRatingShouldRankFirst() {
        val offers = listOf(
            createOffer("lower", 4000000L, true, 4.2, 100),
            createOffer("higher", 5000000L, true, 4.8, 100)
        )

        assertEquals(
            listOf("higher", "lower"),
            BestDealRanker.rank(offers).map { it.offerId }
        )
    }

    @Test
    fun invalidSellerRatingShouldNotReceiveRatingPriority() {
        val offers = listOf(
            createOffer("invalid", 3000000L, true, 5.0, 0),
            createOffer("valid", 5000000L, true, 4.5, 100)
        )

        assertEquals(
            listOf("valid", "invalid"),
            BestDealRanker.rank(offers).map { it.offerId }
        )
    }

    @Test
    fun warrantyAndReturnInformationShouldImproveRanking() {
        val offers = listOf(
            createOffer("missing-info", 3000000L, true, 4.5, 100),
            createOffer(
                "complete-info",
                5000000L,
                true,
                4.5,
                100,
                warranty = "1 year manufacturer warranty",
                returnPolicy = "7 day return policy"
            )
        )

        assertEquals(
            listOf("complete-info", "missing-info"),
            BestDealRanker.rank(offers).map { it.offerId }
        )
    }

    @Test
    fun availabilityShouldRemainHigherPriorityThanSellerTrust() {
        val offers = listOf(
            createOffer(
                "verified-limited",
                3000000L,
                true,
                availability = ProductAvailability.LIMITED_STOCK
            ),
            createOffer(
                "unknown-in-stock",
                5000000L,
                null,
                availability = ProductAvailability.IN_STOCK
            )
        )

        assertEquals(
            listOf("unknown-in-stock", "verified-limited"),
            BestDealRanker.rank(offers).map { it.offerId }
        )
    }

    @Test
    fun priceShouldBreakTiesWhenTrustIsEqual() {
        val offers = listOf(
            createOffer("expensive", 5000000L, true, 4.5, 100),
            createOffer("cheaper", 4000000L, true, 4.5, 100)
        )

        assertEquals(
            listOf("cheaper", "expensive"),
            BestDealRanker.rank(offers).map { it.offerId }
        )
    }
}
