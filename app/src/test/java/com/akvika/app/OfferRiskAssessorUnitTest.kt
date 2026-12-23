package com.akvika.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OfferRiskAssessorUnitTest {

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
        sellerName: String? = "Test Seller",
        rating: Double? = 4.5,
        reviews: Int? = 100,
        sellerVerified: Boolean? = true,
        warranty: String? = "1 year manufacturer warranty",
        returnPolicy: String? = "7 day return",
        price: Long = 7000000L,
        deliveryFee: Long? = 0L,
        fetchedAt: Long = now,
        availability: ProductAvailability =
            ProductAvailability.IN_STOCK
    ) = ProductOffer(
        offerId = "test-offer",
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
        availability = availability,
        sourceUrl = "https://example.com/product",
        fetchedAtEpochMillis = fetchedAt,
        isVerified = true
    )

    @Test
    fun completeOfferShouldHaveLowRisk() {
        val result = OfferRiskAssessor.assess(
            createOffer(),
            now
        )

        assertEquals(OfferRiskLevel.LOW, result.riskLevel)
        assertEquals(0, result.riskScore)
        assertTrue(result.flags.isEmpty())
    }

    @Test
    fun missingSellerNameShouldCreateWarning() {
        val result = OfferRiskAssessor.assess(
            createOffer(sellerName = null),
            now
        )

        assertTrue(
            result.flags.any {
                it.type == OfferRiskType.MISSING_SELLER_NAME
            }
        )
        assertEquals(OfferRiskLevel.MEDIUM, result.riskLevel)
    }

    @Test
    fun explicitlyUnverifiedSellerShouldCreateWarning() {
        val result = OfferRiskAssessor.assess(
            createOffer(sellerVerified = false),
            now
        )

        assertTrue(
            result.flags.any {
                it.type == OfferRiskType.SELLER_NOT_VERIFIED
            }
        )
    }

    @Test
    fun unknownSellerVerificationShouldNotBeTreatedAsUnverified() {
        val result = OfferRiskAssessor.assess(
            createOffer(sellerVerified = null),
            now
        )

        assertFalse(
            result.flags.any {
                it.type == OfferRiskType.SELLER_NOT_VERIFIED
            }
        )
    }

    @Test
    fun invalidSellerRatingShouldCreateWarning() {
        val result = OfferRiskAssessor.assess(
            createOffer(rating = 6.0, reviews = 100),
            now
        )

        assertTrue(
            result.flags.any {
                it.type == OfferRiskType.SELLER_RATING_UNAVAILABLE
            }
        )
    }

    @Test
    fun missingWarrantyAndReturnPolicyShouldCreateWarnings() {
        val result = OfferRiskAssessor.assess(
            createOffer(
                warranty = null,
                returnPolicy = null
            ),
            now
        )

        assertTrue(
            result.flags.any {
                it.type == OfferRiskType.MISSING_WARRANTY
            }
        )
        assertTrue(
            result.flags.any {
                it.type == OfferRiskType.MISSING_RETURN_POLICY
            }
        )
    }

    @Test
    fun staleOfferShouldReceiveMediumRisk() {
        val result = OfferRiskAssessor.assess(
            createOffer(
                fetchedAt = now -
                    ProductOffer.FRESH_THRESHOLD_MILLIS - 1
            ),
            now
        )

        assertTrue(
            result.flags.any {
                it.type == OfferRiskType.STALE_OFFER
            }
        )
        assertEquals(OfferRiskLevel.MEDIUM, result.riskLevel)
    }

    @Test
    fun expiredOfferShouldReceiveHighRisk() {
        val result = OfferRiskAssessor.assess(
            createOffer(
                fetchedAt = now -
                    ProductOffer.STALE_THRESHOLD_MILLIS - 1
            ),
            now
        )

        assertTrue(
            result.flags.any {
                it.type == OfferRiskType.EXPIRED_OFFER
            }
        )
        assertEquals(OfferRiskLevel.HIGH, result.riskLevel)
    }

    @Test
    fun unknownFreshnessShouldCreateWarning() {
        val result = OfferRiskAssessor.assess(
            createOffer(fetchedAt = 0L),
            now
        )

        assertTrue(
            result.flags.any {
                it.type == OfferRiskType.UNKNOWN_OFFER_FRESHNESS
            }
        )
    }

    @Test
    fun missingDeliveryFeeShouldCreateHighRiskFlag() {
        val result = OfferRiskAssessor.assess(
            createOffer(deliveryFee = null),
            now
        )

        assertTrue(
            result.flags.any {
                it.type == OfferRiskType.INVALID_TOTAL_PRICE
            }
        )
        assertEquals(OfferRiskLevel.HIGH, result.riskLevel)
    }

    @Test
    fun outOfStockOfferShouldCreateWarning() {
        val result = OfferRiskAssessor.assess(
            createOffer(
                availability = ProductAvailability.OUT_OF_STOCK
            ),
            now
        )

        assertTrue(
            result.flags.any {
                it.type == OfferRiskType.OUT_OF_STOCK
            }
        )
        assertEquals(OfferRiskLevel.MEDIUM, result.riskLevel)
    }

    @Test
    fun riskScoreShouldNeverExceedOneHundred() {
        val result = OfferRiskAssessor.assess(
            createOffer(
                sellerName = null,
                rating = null,
                reviews = null,
                sellerVerified = false,
                warranty = null,
                returnPolicy = null,
                deliveryFee = null,
                fetchedAt = 0L,
                availability = ProductAvailability.OUT_OF_STOCK
            ),
            now
        )

        assertTrue(result.riskScore <= 100)
        assertTrue(result.riskScore >= 0)
        assertEquals(OfferRiskLevel.HIGH, result.riskLevel)
    }
}
