package com.akvika.app

data class OfferComparisonResult(
    val matchedOffers: List<ProductOffer>,
    val insufficientDataOffers: List<ProductOffer>,
    val mismatchedOffers: List<ProductOffer>
)

object OfferComparison {

    fun compare(
        selectedProduct: ProductIdentity,
        offers: List<ProductOffer>
    ): OfferComparisonResult {

        val matched = mutableListOf<ProductOffer>()
        val insufficient = mutableListOf<ProductOffer>()
        val mismatched = mutableListOf<ProductOffer>()

        for (offer in offers) {
            when (
                ProductMatcher.match(
                    selectedProduct,
                    offer.product
                )
            ) {
                ProductMatchResult.EXACT_MATCH ->
                    matched.add(offer)

                ProductMatchResult.INSUFFICIENT_DATA ->
                    insufficient.add(offer)

                ProductMatchResult.MISMATCH ->
                    mismatched.add(offer)
            }
        }

        return OfferComparisonResult(
            matchedOffers = matched.sortedBy {
                it.totalPriceInPaise() ?: Long.MAX_VALUE
            },
            insufficientDataOffers = insufficient,
            mismatchedOffers = mismatched
        )
    }
}
