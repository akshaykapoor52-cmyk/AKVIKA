
package com.akvika.app

import org.junit.Assert.assertEquals
import org.junit.Test

class OfferComparisonUnitTest {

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

    private fun createOffer(
        id: String,
        product: ProductIdentity,
        price: Long,
        deliveryFee: Long? = 0L
    ) = ProductOffer(
        offerId = id,
        product = product,
        retailerName = "Test Retailer",
        priceInPaise = price,
        deliveryFeeInPaise = deliveryFee,
        sourceUrl = "https://example.com/$id",
        fetchedAtEpochMillis = 1L
    )

    @Test
    fun onlyExactMatchesShouldBeIncludedInMatchedOffers() {
        val exact = createOffer(
            "exact",
            selectedProduct.copy(),
            5000000L
        )

        val differentStorage = createOffer(
            "different",
            selectedProduct.copy(storage = "256 GB"),
            4500000L
        )

        val result = OfferComparison.compare(
            selectedProduct,
            listOf(exact, differentStorage)
        )

        assertEquals(listOf("exact"), result.matchedOffers.map { it.offerId })
        assertEquals(listOf("different"), result.mismatchedOffers.map { it.offerId })
        assertEquals(emptyList<String>(), result.insufficientDataOffers.map { it.offerId })
    }

    @Test
    fun incompleteOffersShouldBeSeparated() {
        val incompleteProduct = selectedProduct.copy(storage = null)

        val incomplete = createOffer(
            "incomplete",
            incompleteProduct,
            5000000L
        )

        val result = OfferComparison.compare(
            selectedProduct,
            listOf(incomplete)
        )

        assertEquals(emptyList<String>(), result.matchedOffers.map { it.offerId })
        assertEquals(listOf("incomplete"), result.insufficientDataOffers.map { it.offerId })
        assertEquals(emptyList<String>(), result.mismatchedOffers.map { it.offerId })
    }

    @Test
    fun matchedOffersShouldBeSortedByTotalPrice() {
        val expensive = createOffer(
            "expensive",
            selectedProduct.copy(),
            6000000L,
            10000L
        )

        val cheapest = createOffer(
            "cheapest",
            selectedProduct.copy(),
            4000000L,
            20000L
        )

        val middle = createOffer(
            "middle",
            selectedProduct.copy(),
            5000000L,
            10000L
        )

        val result = OfferComparison.compare(
            selectedProduct,
            listOf(expensive, cheapest, middle)
        )

        assertEquals(
            listOf("cheapest", "middle", "expensive"),
            result.matchedOffers.map { it.offerId }
        )
    }

    @Test
    fun offersWithUnknownDeliveryFeeShouldAppearLast() {
        val knownTotal = createOffer(
            "known",
            selectedProduct.copy(),
            5000000L,
            10000L
        )

        val unknownTotal = createOffer(
            "unknown",
            selectedProduct.copy(),
            1000000L,
            null
        )

        val result = OfferComparison.compare(
            selectedProduct,
            listOf(unknownTotal, knownTotal)
        )

        assertEquals(
            listOf("known", "unknown"),
            result.matchedOffers.map { it.offerId }
        )
    }
}
