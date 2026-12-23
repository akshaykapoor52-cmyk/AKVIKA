
package com.akvika.app

import org.junit.Assert.assertEquals
import org.junit.Test

class SellerTrustAssessmentUnitTest {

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
        rating: Double? = null,
        reviews: Int? = null,
        sellerVerified: Boolean? = null,
        warranty: String? = null,
        returnPolicy: String? = null
    ) = ProductOffer(
        offerId = "test-offer",
        product = product,
        retailerName = "Test Retailer",
        sellerRating = rating,
        sellerReviewCount = reviews,
        isSellerVerified = sellerVerified,
        warrantyDetails = warranty,
        returnPolicyDetails = returnPolicy,
        priceInPaise = 5000000L,
        deliveryFeeInPaise = 0L,
        sourceUrl = "https://example.com/test",
        fetchedAtEpochMillis = 100000L,
        isVerified = true
    )

    @Test
    fun availableSellerInformationShouldBeReported() {
        val assessment = SellerTrustAssessor.assess(
            createOffer(
                rating = 4.5,
                reviews = 100,
                sellerVerified = true,
                warranty = "1 year manufacturer warranty",
                returnPolicy = "7 day return policy"
            )
        )

        assertEquals(
            TrustInformationStatus.AVAILABLE,
            assessment.ratingStatus
        )
        assertEquals(
            TrustInformationStatus.VERIFIED,
            assessment.verificationStatus
        )
        assertEquals(
            TrustInformationStatus.AVAILABLE,
            assessment.warrantyStatus
        )
        assertEquals(
            TrustInformationStatus.AVAILABLE,
            assessment.returnPolicyStatus
        )
    }

    @Test
    fun missingInformationShouldRemainUnknown() {
        val assessment = SellerTrustAssessor.assess(
            createOffer()
        )

        assertEquals(
            TrustInformationStatus.UNKNOWN,
            assessment.ratingStatus
        )
        assertEquals(
            TrustInformationStatus.UNKNOWN,
            assessment.verificationStatus
        )
        assertEquals(
            TrustInformationStatus.UNKNOWN,
            assessment.warrantyStatus
        )
        assertEquals(
            TrustInformationStatus.UNKNOWN,
            assessment.returnPolicyStatus
        )
    }

    @Test
    fun explicitlyUnverifiedSellerShouldBeReported() {
        val assessment = SellerTrustAssessor.assess(
            createOffer(sellerVerified = false)
        )

        assertEquals(
            TrustInformationStatus.NOT_VERIFIED,
            assessment.verificationStatus
        )
    }

    @Test
    fun invalidSellerRatingShouldRemainUnknown() {
        val assessment = SellerTrustAssessor.assess(
            createOffer(
                rating = 6.0,
                reviews = 100
            )
        )

        assertEquals(
            TrustInformationStatus.UNKNOWN,
            assessment.ratingStatus
        )
    }
}
