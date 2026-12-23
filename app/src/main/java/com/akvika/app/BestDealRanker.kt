package com.akvika.app

object BestDealRanker {

    fun rank(offers: List<ProductOffer>): List<ProductOffer> {
        return offers
            .map { offer ->
                RankedOffer(
                    offer = offer,
                    trust = SellerTrustAssessor.assess(offer)
                )
            }
            .sortedWith(
                compareBy<RankedOffer> {
                    availabilityPriority(it.offer.availability)
                }.thenBy {
                    sellerVerificationPriority(it.trust.verificationStatus)
                }.thenBy {
                    ratingAvailabilityPriority(it.trust.ratingStatus)
                }.thenByDescending {
                    if (it.offer.hasValidSellerRating()) it.offer.sellerRating ?: -1.0
                    else -1.0
                }.thenByDescending {
                    if (it.offer.hasValidSellerRating()) it.offer.sellerReviewCount ?: -1
                    else -1
                }.thenBy {
                    informationAvailabilityPriority(it.trust.warrantyStatus)
                }.thenBy {
                    informationAvailabilityPriority(it.trust.returnPolicyStatus)
                }.thenBy {
                    it.offer.totalPriceInPaise() ?: Long.MAX_VALUE
                }.thenBy {
                    it.offer.retailerName.lowercase()
                }.thenBy {
                    it.offer.offerId
                }
            )
            .map { it.offer }
    }

    private data class RankedOffer(
        val offer: ProductOffer,
        val trust: SellerTrustAssessment
    )

    private fun availabilityPriority(availability: ProductAvailability): Int =
        when (availability) {
            ProductAvailability.IN_STOCK -> 0
            ProductAvailability.LIMITED_STOCK -> 1
            ProductAvailability.UNKNOWN -> 2
            ProductAvailability.OUT_OF_STOCK -> 3
        }

    private fun sellerVerificationPriority(status: TrustInformationStatus): Int =
        when (status) {
            TrustInformationStatus.VERIFIED -> 0
            TrustInformationStatus.UNKNOWN -> 1
            TrustInformationStatus.NOT_VERIFIED -> 2
            else -> 1
        }

    private fun ratingAvailabilityPriority(status: TrustInformationStatus): Int =
        if (status == TrustInformationStatus.AVAILABLE) 0 else 1

    private fun informationAvailabilityPriority(status: TrustInformationStatus): Int =
        if (status == TrustInformationStatus.AVAILABLE) 0 else 1
}
