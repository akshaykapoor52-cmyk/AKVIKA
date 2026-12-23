
package com.akvika.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SellerTrustUnitTest {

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
        reviewCount: Int? = null
    ) = ProductOffer(
        offerId = "test-offer",
        product = product,
        retailerName = "Test Retailer",
        sellerRating = rating,
        sellerReviewCount = reviewCount,
        priceInPaise = 5000000L,
        deliveryFeeInPaise = 0L,
        sourceUrl = "https://example.com/test",
        fetchedAtEpochMillis = 100000L,
        isVerified = true
    )

    @Test
    fun validRatingWithPositiveReviewsShouldPass() {
        assertTrue(
            createOffer(4.5, 100).hasValidSellerRating()
        )
    }

    @Test
    fun missingRatingShouldFail() {
        assertFalse(
            createOffer(null, 100).hasValidSellerRating()
        )
    }

    @Test
    fun missingReviewCountShouldFail() {
        assertFalse(
            createOffer(4.5, null).hasValidSellerRating()
        )
    }

    @Test
    fun zeroReviewsShouldFail() {
        assertFalse(
            createOffer(4.5, 0).hasValidSellerRating()
        )
    }

    @Test
    fun negativeReviewsShouldFail() {
        assertFalse(
            createOffer(4.5, -10).hasValidSellerRating()
        )
    }

    @Test
    fun ratingAboveFiveShouldFail() {
        assertFalse(
            createOffer(5.5, 100).hasValidSellerRating()
        )
    }

    @Test
    fun negativeRatingShouldFail() {
        assertFalse(
            createOffer(-1.0, 100).hasValidSellerRating()
        )
    }

    @Test
    fun nanRatingShouldFail() {
        assertFalse(
            createOffer(Double.NaN, 100).hasValidSellerRating()
        )
    }

    @Test
    fun infiniteRatingShouldFail() {
        assertFalse(
            createOffer(Double.POSITIVE_INFINITY, 100)
                .hasValidSellerRating()
        )
    }

    @Test
    fun zeroRatingWithPositiveReviewsShouldBeValid() {
        assertTrue(
            createOffer(0.0, 10).hasValidSellerRating()
        )
    }
}
