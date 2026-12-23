
package com.akvika.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductMatcherUnitTest {

    private val iphone128Black = ProductIdentity(
        brand = "Apple",
        model = "iPhone 16",
        storage = "128 GB",
        color = "Black"
    )

    @Test
    fun identicalProductsShouldMatch() {
        assertTrue(
            ProductMatcher.areExactMatches(
                iphone128Black,
                iphone128Black.copy()
            )
        )
    }

    @Test
    fun differentStorageShouldNotMatch() {
        val different = iphone128Black.copy(
            storage = "256 GB"
        )

        assertFalse(
            ProductMatcher.areExactMatches(
                iphone128Black,
                different
            )
        )
    }

    @Test
    fun differentColorShouldNotMatch() {
        val different = iphone128Black.copy(
            color = "Blue"
        )

        assertFalse(
            ProductMatcher.areExactMatches(
                iphone128Black,
                different
            )
        )
    }

    @Test
    fun missingStorageOnOneListingShouldNotMatch() {
        val incomplete = iphone128Black.copy(
            storage = null
        )

        assertFalse(
            ProductMatcher.areExactMatches(
                iphone128Black,
                incomplete
            )
        )
    }

    @Test
    fun differentLetterCaseAndSpacesShouldMatch() {
        val equivalent = iphone128Black.copy(
            brand = " APPLE ",
            model = "iphone   16",
            storage = "128 gb",
            color = "black"
        )

        assertTrue(
            ProductMatcher.areExactMatches(
                iphone128Black,
                equivalent
            )
        )
    }

    @Test
    fun offersShouldBeSortedByTotalPrice() {
        val expensive = createOffer(
            id = "amazon",
            price = 70000,
            delivery = 500
        )

        val cheaper = createOffer(
            id = "flipkart",
            price = 68000,
            delivery = 0
        )

        val unknownDelivery = createOffer(
            id = "croma",
            price = 65000,
            delivery = null
        )

        val result = OfferComparison.compare(
            iphone128Black,
            listOf(expensive, unknownDelivery, cheaper)
        )

        assertEquals(
            listOf("flipkart", "amazon", "croma"),
            result.matchedOffers.map { it.offerId }
        )
    }

    private fun createOffer(
        id: String,
        price: Long,
        delivery: Long?
    ): ProductOffer {

        return ProductOffer(
            offerId = id,
            product = iphone128Black,
            retailerName = id,
            priceInPaise = price,
            deliveryFeeInPaise = delivery,
            sourceUrl = "https://example.com/$id",
            fetchedAtEpochMillis = 0L,
            isVerified = false
        )
    }
}
