
package com.akvika.app

object BestDealRanker {

    fun rank(offers: List<ProductOffer>): List<ProductOffer> {
        return offers.sortedWith(
            compareBy<ProductOffer> {
                availabilityPriority(it.availability)
            }.thenBy {
                it.totalPriceInPaise() ?: Long.MAX_VALUE
            }.thenBy {
                it.retailerName.lowercase()
            }.thenBy {
                it.offerId
            }
        )
    }

    private fun availabilityPriority(
        availability: ProductAvailability
    ): Int {
        return when (availability) {
            ProductAvailability.IN_STOCK -> 0
            ProductAvailability.LIMITED_STOCK -> 1
            ProductAvailability.UNKNOWN -> 2
            ProductAvailability.OUT_OF_STOCK -> 3
        }
    }
}
