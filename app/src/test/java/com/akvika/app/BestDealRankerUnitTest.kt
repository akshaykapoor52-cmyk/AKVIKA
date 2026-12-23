
package com.akvika.app

import org.junit.Assert.assertEquals
import org.junit.Test

class BestDealRankerUnitTest {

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
        availability: ProductAvailability,
        retailer: String = "Test Retailer",
        deliveryFee: Long? = 0L
    ) = ProductOffer(
        offerId = id,
        product = product.copy(),
        retailerName = retailer,
        priceInPaise = price,
        deliveryFeeInPaise = deliveryFee,
        availability = availability,
        sourceUrl = "https://example.com/$id",
        fetchedAtEpochMillis = 100_000_000L,
        isVerified = true
    )

    @Test
    fun inStockOfferShouldRankBeforeOtherAvailabilityStates() {
        val offers = listOf(
            createOffer("unknown", 100000L, ProductAvailability.UNKNOWN),
            createOffer("out", 100000L, ProductAvailability.OUT_OF_STOCK),
            createOffer("limited", 100000L, ProductAvailability.LIMITED_STOCK),
            createOffer("stock", 100000L, ProductAvailability.IN_STOCK)
        )

        assertEquals(
            listOf("stock", "limited", "unknown", "out"),
            BestDealRanker.rank(offers).map { it.offerId }
        )
    }

    @Test
    fun lowerTotalPriceShouldRankFirstWithinSameAvailability() {
        val offers = listOf(
            createOffer("expensive", 6000000L, ProductAvailability.IN_STOCK),
            createOffer("cheap", 4000000L, ProductAvailability.IN_STOCK),
            createOffer("middle", 5000000L, ProductAvailability.IN_STOCK)
        )

        assertEquals(
            listOf("cheap", "middle", "expensive"),
            BestDealRanker.rank(offers).map { it.offerId }
        )
    }

    @Test
    fun deliveryFeeShouldBeIncludedInPriceRanking() {
        val offers = listOf(
            createOffer(
                "low-product-price",
                4000000L,
                ProductAvailability.IN_STOCK,
                deliveryFee = 300000L
            ),
            createOffer(
                "low-total-price",
                4200000L,
                ProductAvailability.IN_STOCK,
                deliveryFee = 0L
            )
        )

        assertEquals(
            listOf("low-total-price", "low-product-price"),
            BestDealRanker.rank(offers).map { it.offerId }
        )
    }

    @Test
    fun unknownTotalPriceShouldRankAfterKnownTotalPrice() {
        val offers = listOf(
            createOffer(
                "unknown-total",
                1000000L,
                ProductAvailability.IN_STOCK,
                deliveryFee = null
            ),
            createOffer(
                "known-total",
                5000000L,
                ProductAvailability.IN_STOCK,
                deliveryFee = 0L
            )
        )

        assertEquals(
            listOf("known-total", "unknown-total"),
            BestDealRanker.rank(offers).map { it.offerId }
        )
    }

    @Test
    fun equalPricesShouldUseRetailerNameAsTieBreaker() {
        val offers = listOf(
            createOffer(
                "offer-b",
                5000000L,
                ProductAvailability.IN_STOCK,
                retailer = "Beta Store"
            ),
            createOffer(
                "offer-a",
                5000000L,
                ProductAvailability.IN_STOCK,
                retailer = "Alpha Store"
            )
        )

        assertEquals(
            listOf("offer-a", "offer-b"),
            BestDealRanker.rank(offers).map { it.offerId }
        )
    }
}
