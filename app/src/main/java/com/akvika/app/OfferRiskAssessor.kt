package com.akvika.app

enum class OfferRiskLevel {
    LOW,
    MEDIUM,
    HIGH
}

enum class OfferRiskType {
    MISSING_SELLER_NAME,
    SELLER_NOT_VERIFIED,
    SELLER_RATING_UNAVAILABLE,
    MISSING_WARRANTY,
    MISSING_RETURN_POLICY,
    STALE_OFFER,
    EXPIRED_OFFER,
    UNKNOWN_OFFER_FRESHNESS,
    INVALID_TOTAL_PRICE,
    OUT_OF_STOCK
}

data class OfferRiskFlag(
    val type: OfferRiskType,
    val level: OfferRiskLevel,
    val message: String
)

data class OfferRiskAssessment(
    val offerId: String,
    val riskLevel: OfferRiskLevel,
    val riskScore: Int,
    val flags: List<OfferRiskFlag>
)

object OfferRiskAssessor {

    fun assess(
        offer: ProductOffer,
        nowEpochMillis: Long = System.currentTimeMillis()
    ): OfferRiskAssessment {

        val flags = mutableListOf<OfferRiskFlag>()

        fun addFlag(
            type: OfferRiskType,
            level: OfferRiskLevel,
            message: String
        ) {
            flags.add(
                OfferRiskFlag(
                    type = type,
                    level = level,
                    message = message
                )
            )
        }

        if (offer.sellerName.isNullOrBlank()) {
            addFlag(
                OfferRiskType.MISSING_SELLER_NAME,
                OfferRiskLevel.MEDIUM,
                "Seller name is not available."
            )
        }

        if (offer.isSellerVerified == false) {
            addFlag(
                OfferRiskType.SELLER_NOT_VERIFIED,
                OfferRiskLevel.MEDIUM,
                "Seller is explicitly marked as not verified."
            )
        }

        if (!offer.hasValidSellerRating()) {
            addFlag(
                OfferRiskType.SELLER_RATING_UNAVAILABLE,
                OfferRiskLevel.MEDIUM,
                "Valid seller rating and review information is unavailable."
            )
        }

        if (offer.warrantyDetails.isNullOrBlank()) {
            addFlag(
                OfferRiskType.MISSING_WARRANTY,
                OfferRiskLevel.MEDIUM,
                "Warranty information is unavailable."
            )
        }

        if (offer.returnPolicyDetails.isNullOrBlank()) {
            addFlag(
                OfferRiskType.MISSING_RETURN_POLICY,
                OfferRiskLevel.MEDIUM,
                "Return policy information is unavailable."
            )
        }

        when (offer.freshnessAt(nowEpochMillis)) {
            OfferFreshness.FRESH -> Unit

            OfferFreshness.STALE -> {
                addFlag(
                    OfferRiskType.STALE_OFFER,
                    OfferRiskLevel.MEDIUM,
                    "Offer information is older than the fresh-data window."
                )
            }

            OfferFreshness.EXPIRED -> {
                addFlag(
                    OfferRiskType.EXPIRED_OFFER,
                    OfferRiskLevel.HIGH,
                    "Offer information has expired."
                )
            }

            OfferFreshness.UNKNOWN -> {
                addFlag(
                    OfferRiskType.UNKNOWN_OFFER_FRESHNESS,
                    OfferRiskLevel.MEDIUM,
                    "Offer freshness cannot be established."
                )
            }
        }

        if (offer.totalPriceInPaise() == null) {
            addFlag(
                OfferRiskType.INVALID_TOTAL_PRICE,
                OfferRiskLevel.HIGH,
                "A valid total price including delivery is unavailable."
            )
        }

        if (offer.availability == ProductAvailability.OUT_OF_STOCK) {
            addFlag(
                OfferRiskType.OUT_OF_STOCK,
                OfferRiskLevel.MEDIUM,
                "The offer is marked as out of stock."
            )
        }

        val score: Int = flags.fold(0) { total, flag ->
            total + when (flag.level) {
                OfferRiskLevel.LOW -> 5
                OfferRiskLevel.MEDIUM -> 10
                OfferRiskLevel.HIGH -> 25
            }
        }.coerceAtMost(100)

        val riskLevel = when {
            flags.any { it.level == OfferRiskLevel.HIGH } ->
                OfferRiskLevel.HIGH

            score >= 30 ->
                OfferRiskLevel.HIGH

            score >= 10 ->
                OfferRiskLevel.MEDIUM

            else ->
                OfferRiskLevel.LOW
        }

        return OfferRiskAssessment(
            offerId = offer.offerId,
            riskLevel = riskLevel,
            riskScore = score,
            flags = flags
        )
    }
}
