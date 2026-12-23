
package com.akvika.app

data class ProductOffer(
    val offerId: String,
    val product: ProductIdentity,

    // Retailer information
    val retailerName: String,
    val sellerName: String? = null,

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
    fun totalPriceInPaise(): Long? {
        val deliveryFee = deliveryFeeInPaise ?: return null

        if (priceInPaise < 0 || deliveryFee < 0) {
            return null
        }

        // Prevent Long overflow during price addition.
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
