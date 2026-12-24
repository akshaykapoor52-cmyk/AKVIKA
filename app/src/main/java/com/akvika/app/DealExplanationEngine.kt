package com.akvika.app

import java.text.NumberFormat
import java.util.Locale

enum class DealAward {
    BEST_OVERALL,
    CHEAPEST_VERIFIED_SELLER,
    HIGHEST_RATED_SELLER,
    BEST_PROTECTION
}

data class OfferDealExplanation(
    val offerId: String,
    val rankingPosition: Int,
    val awards: Set<DealAward>,
    val reasons: List<String>,
    val rankingSummary: String,
    val riskAssessment: OfferRiskAssessment? = null
)

data class DealExplanationResult(
    val bestOverallOfferId: String?,
    val explanations: List<OfferDealExplanation>,
    val excludedRiskAssessments: List<OfferRiskAssessment> = emptyList()
)

object DealExplanationEngine {

    fun explain(
        comparison: OfferComparisonResult
    ): DealExplanationResult {

        val offers = comparison.recommendedOffers

        if (offers.isEmpty()) {
            return DealExplanationResult(
                bestOverallOfferId = null,
                explanations = emptyList()
            )
        }

        val bestOverall = offers.first()

        val cheapestVerifiedSeller = offers
            .filter { it.isSellerVerified == true }
            .minWithOrNull(
                compareBy<ProductOffer> {
                    it.totalPriceInPaise() ?: Long.MAX_VALUE
                }.thenBy {
                    it.retailerName.lowercase()
                }.thenBy {
                    it.offerId
                }
            )

        val highestRatedSeller = offers
            .filter { it.hasValidSellerRating() }
            .sortedWith(
                compareByDescending<ProductOffer> {
                    it.sellerRating ?: -1.0
                }.thenByDescending {
                    it.sellerReviewCount ?: 0
                }.thenBy {
                    it.totalPriceInPaise() ?: Long.MAX_VALUE
                }.thenBy {
                    it.offerId
                }
            )
            .firstOrNull()

        val bestProtection = offers
            .filter { protectionScore(it) > 0 }
            .sortedWith(
                compareByDescending<ProductOffer> {
                    protectionScore(it)
                }.thenBy {
                    offers.indexOf(it)
                }
            )
            .firstOrNull()

        val explanations = offers.mapIndexed { index, offer ->

            val awards = buildSet {
                if (offer.offerId == bestOverall.offerId) {
                    add(DealAward.BEST_OVERALL)
                }

                if (offer.offerId == cheapestVerifiedSeller?.offerId) {
                    add(DealAward.CHEAPEST_VERIFIED_SELLER)
                }

                if (offer.offerId == highestRatedSeller?.offerId) {
                    add(DealAward.HIGHEST_RATED_SELLER)
                }

                if (offer.offerId == bestProtection?.offerId) {
                    add(DealAward.BEST_PROTECTION)
                }
            }

            val reasons = buildList {

                add(
                    "Availability: ${availabilityDescription(offer.availability)}."
                )

                add(
                    "Seller verification: ${verificationDescription(offer.isSellerVerified)}."
                )

                if (offer.hasValidSellerRating()) {
                    add(
                        "Seller rating: ${offer.sellerRating}/5 " +
                            "from ${offer.sellerReviewCount} reviews."
                    )
                } else {
                    add("No valid seller rating information is available.")
                }

                if (!offer.warrantyDetails.isNullOrBlank()) {
                    add("Warranty information is available.")
                } else {
                    add("Warranty information is not available.")
                }

                if (!offer.returnPolicyDetails.isNullOrBlank()) {
                    add("Return policy information is available.")
                } else {
                    add("Return policy information is not available.")
                }

                val totalPrice = offer.totalPriceInPaise()

                if (totalPrice != null) {
                    add(
                        "Total price including delivery: ${formatPrice(totalPrice)}."
                    )
                }
            }

            val summary = if (index == 0) {
                "Ranked first by AVENZA's current best-deal ranking rules."
            } else {
                "Ranked ${index + 1} of ${offers.size} eligible offers. " +
                    "Higher-ranked offers took precedence under the availability, " +
                    "seller trust, rating, protection-information and price rules."
            }

            OfferDealExplanation(
                offerId = offer.offerId,
                rankingPosition = index + 1,
                awards = awards,
                reasons = reasons,
                rankingSummary = summary
            )
        }

        return DealExplanationResult(
            bestOverallOfferId = bestOverall.offerId,
            explanations = explanations
        )
    }

    fun explainRiskAware(
        ranking: RiskAwareDealRankingResult
    ): DealExplanationResult {

        val base = explain(
            OfferComparisonResult(
                matchedOffers = ranking.recommendedOffers,
                recommendedOffers = ranking.recommendedOffers,
                insufficientDataOffers = emptyList(),
                mismatchedOffers = emptyList()
            )
        )

        val assessmentsById = ranking.riskAssessments.associateBy {
            it.offerId
        }

        val enrichedExplanations = base.explanations.map { explanation ->
            val assessment = assessmentsById[explanation.offerId]

            if (assessment == null) {
                explanation
            } else {
                explanation.copy(
                    reasons = explanation.reasons + buildList {
                        add(
                            "Risk assessment: ${assessment.riskLevel} " +
                                "(score ${assessment.riskScore}/100)."
                        )

                        assessment.flags.forEach { flag ->
                            add("Risk warning: ${flag.message}")
                        }
                    },
                    riskAssessment = assessment
                )
            }
        }

        val excludedIds = ranking.excludedOffers.map {
            it.offerId
        }.toSet()

        val excludedAssessments = ranking.riskAssessments.filter {
            it.offerId in excludedIds
        }

        return base.copy(
            explanations = enrichedExplanations,
            excludedRiskAssessments = excludedAssessments
        )
    }

    private fun protectionScore(offer: ProductOffer): Int {
        var score = 0

        if (!offer.warrantyDetails.isNullOrBlank()) score++
        if (!offer.returnPolicyDetails.isNullOrBlank()) score++

        return score
    }

    private fun availabilityDescription(
        availability: ProductAvailability
    ): String {
        return when (availability) {
            ProductAvailability.IN_STOCK -> "In stock"
            ProductAvailability.LIMITED_STOCK -> "Limited stock"
            ProductAvailability.OUT_OF_STOCK -> "Out of stock"
            ProductAvailability.UNKNOWN -> "Unknown"
        }
    }

    private fun verificationDescription(
        verified: Boolean?
    ): String {
        return when (verified) {
            true -> "Verified"
            false -> "Not verified"
            null -> "Unknown"
        }
    }

    private fun formatPrice(paise: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(
            Locale("en", "IN")
        )

        return formatter.format(paise / 100.0)
    }
}
