package com.akvika.app

data class RiskAwareDealRankingResult(
    val recommendedOffers: List<ProductOffer>,
    val excludedOffers: List<ProductOffer>,
    val riskAssessments: List<OfferRiskAssessment>
)

object RiskAwareDealRanker {

    fun rank(
        offers: List<ProductOffer>,
        nowEpochMillis: Long = System.currentTimeMillis()
    ): RiskAwareDealRankingResult {

        val assessedOffers = offers.map { offer ->
            offer to OfferRiskAssessor.assess(
                offer = offer,
                nowEpochMillis = nowEpochMillis
            )
        }

        val lowRiskOffers = assessedOffers
            .filter { it.second.riskLevel == OfferRiskLevel.LOW }
            .map { it.first }

        val mediumRiskOffers = assessedOffers
            .filter { it.second.riskLevel == OfferRiskLevel.MEDIUM }
            .map { it.first }

        val highRiskOffers = assessedOffers
            .filter { it.second.riskLevel == OfferRiskLevel.HIGH }
            .map { it.first }

        val recommended = buildList {
            addAll(BestDealRanker.rank(lowRiskOffers))
            addAll(BestDealRanker.rank(mediumRiskOffers))
        }

        return RiskAwareDealRankingResult(
            recommendedOffers = recommended,
            excludedOffers = highRiskOffers,
            riskAssessments = assessedOffers.map { it.second }
        )
    }
}
