
package com.akvika.app

data class OfferComparisonResult(
    val matchedOffers: List<ProductOffer>,
    val recommendedOffers: List<ProductOffer>,
    val insufficientDataOffers: List<ProductOffer>,
    val mismatchedOffers: List<ProductOffer>
)

object OfferComparison {

    fun compare(
        selectedProduct: ProductIdentity,
        offers: List<ProductOffer>,
        nowEpochMillis: Long = System.currentTimeMillis()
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

        val sortedMatched = matched.sortedBy {
            it.totalPriceInPaise() ?: Long.MAX_VALUE
        }

        val eligibleOffers = sortedMatched.filter { offer ->
            offer.isVerified &&
                offer.freshnessAt(nowEpochMillis) == OfferFreshness.FRESH &&
                offer.totalPriceInPaise() != null
        }

        val recommended = BestDealRanker.rank(eligibleOffers)

        return OfferComparisonResult(
            matchedOffers = sortedMatched,
            recommendedOffers = recommended,
            insufficientDataOffers = insufficient,
            mismatchedOffers = mismatched
        )
    }
}
