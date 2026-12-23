
package com.akvika.app

data class ProductOffer(
    val offerId: String,
    val product: ProductIdentity,

    // Retailer information
    val retailerName: String,
    val sellerName: String? = null,

    // All prices are stored in paise to avoid decimal errors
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
        if (deliveryFeeInPaise == null) return null

        if (priceInPaise < 0 || deliveryFeeInPaise < 0) {
            return null
        }

        return priceInPaise + deliveryFeeInPaise
    }
}

enum class ProductAvailability {
    IN_STOCK,
    OUT_OF_STOCK,
    LIMITED_STOCK,
    UNKNOWN
}
