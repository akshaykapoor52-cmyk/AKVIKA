
package com.akvika.app

data class OfferComparisonResult(
    val matchedOffers: List<ProductOffer>,
    val rejectedOffers: List<ProductOffer>
)

object OfferComparison {

    fun compare(
        selectedProduct: ProductIdentity,
        offers: List<ProductOffer>
    ): OfferComparisonResult {

        val matched = mutableListOf<ProductOffer>()
        val rejected = mutableListOf<ProductOffer>()

        for (offer in offers) {

            if (
                ProductMatcher.areExactMatches(
                    selectedProduct,
                    offer.product
                )
            ) {
                matched.add(offer)
            } else {
                rejected.add(offer)
            }
        }

        return OfferComparisonResult(
            matchedOffers = matched.sortedBy {
                it.totalPriceInPaise() ?: Long.MAX_VALUE
            },
            rejectedOffers = rejected
        )
    }
}
