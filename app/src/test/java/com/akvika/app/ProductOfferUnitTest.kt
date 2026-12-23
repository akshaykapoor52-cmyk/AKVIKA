
package com.akvika.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProductOfferUnitTest {

    private val testProduct = ProductIdentity(
        brand = "Apple",
        model = "iPhone 16",
        category = ProductCategory.SMARTPHONE,
        modelNumber = "TEST-IP16-128-BLACK",
        storage = "128 GB",
        color = "Black",
        condition = "New",
        region = "India"
    )

    private fun createOffer(
        price: Long,
        deliveryFee: Long?
    ) = ProductOffer(
        offerId = "test-offer",
        product = testProduct,
        retailerName = "Test Retailer",
        priceInPaise = price,
        deliveryFeeInPaise = deliveryFee,
        sourceUrl = "https://example.com/product",
        fetchedAtEpochMillis = 1L
    )

    @Test
    fun normalPricesShouldCalculateCorrectTotal() {
        val offer = createOffer(500000L, 5000L)

        assertEquals(505000L, offer.totalPriceInPaise())
    }

    @Test
    fun zeroDeliveryFeeShouldCalculateCorrectTotal() {
        val offer = createOffer(500000L, 0L)

        assertEquals(500000L, offer.totalPriceInPaise())
    }

    @Test
    fun missingDeliveryFeeShouldReturnNull() {
        val offer = createOffer(500000L, null)

        assertNull(offer.totalPriceInPaise())
    }

    @Test
    fun negativeProductPriceShouldReturnNull() {
        val offer = createOffer(-100L, 500L)

        assertNull(offer.totalPriceInPaise())
    }

    @Test
    fun negativeDeliveryFeeShouldReturnNull() {
        val offer = createOffer(500000L, -100L)

        assertNull(offer.totalPriceInPaise())
    }

    @Test
    fun maximumValidTotalShouldNotOverflow() {
        val offer = createOffer(
            Long.MAX_VALUE - 100L,
            100L
        )

        assertEquals(Long.MAX_VALUE, offer.totalPriceInPaise())
    }

    @Test
    fun overflowingTotalShouldReturnNull() {
        val offer = createOffer(
            Long.MAX_VALUE,
            1L
        )

        assertNull(offer.totalPriceInPaise())
    }
}
