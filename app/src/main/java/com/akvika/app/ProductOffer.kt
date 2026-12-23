
package com.akvika.app

data class ProductOffer(
    val offerId: String,
    val product: ProductIdentity,

    // Retailer and seller information
    val retailerName: String,
    val sellerName: String? = null,
    val sellerRating: Double? = null,
    val sellerReviewCount: Int? = null,
    val isSellerVerified: Boolean? = null,

    // Warranty and return policy
    val warrantyDetails: String? = null,
    val returnPolicyDetails: String? = null,

    // All prices are stored in paise
    val priceInPaise: Long,
    val deliveryFeeInPaise: Long? = null,

    // Delivery and availability
    val deliveryEstimate: String? = null,
    val availability: ProductAvailability =
        ProductAvailability.UNKNOWN,

    // Source verification
    val sourceUrl: String,
    val fetchedAtEpochMillis: Long,
    val isVerified: Boolean = false
) {

    fun hasValidSellerRating(): Boolean {
        val rating = sellerRating ?: return false

        return rating.isFinite() &&
            rating in 0.0..5.0 &&
            sellerReviewCount != null &&
            sellerReviewCount > 0
    }

    fun totalPriceInPaise(): Long? {
        val deliveryFee = deliveryFeeInPaise ?: return null

        if (priceInPaise < 0 || deliveryFee < 0) {
            return null
        }

        if (priceInPaise > Long.MAX_VALUE - deliveryFee) {
            return null
        }

        return priceInPaise + deliveryFee
    }

    fun freshnessAt(nowEpochMillis: Long): OfferFreshness {
        if (fetchedAtEpochMillis <= 0L) {
            return OfferFreshness.UNKNOWN
        }

        if (nowEpochMillis < fetchedAtEpochMillis) {
            return OfferFreshness.UNKNOWN
        }

        val age = nowEpochMillis - fetchedAtEpochMillis

        return when {
            age <= FRESH_THRESHOLD_MILLIS ->
                OfferFreshness.FRESH

            age <= STALE_THRESHOLD_MILLIS ->
                OfferFreshness.STALE

            else ->
                OfferFreshness.EXPIRED
        }
    }

    companion object {
        const val FRESH_THRESHOLD_MILLIS = 60 * 60 * 1000L
        const val STALE_THRESHOLD_MILLIS = 24 * 60 * 60 * 1000L
    }
}

enum class OfferFreshness {
    FRESH,
    STALE,
    EXPIRED,
    UNKNOWN
}

enum class ProductAvailability {
    IN_STOCK,
    OUT_OF_STOCK,
    LIMITED_STOCK,
    UNKNOWN
}
