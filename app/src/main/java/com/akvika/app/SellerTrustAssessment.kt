
package com.akvika.app

data class SellerTrustAssessment(
    val ratingStatus: TrustInformationStatus,
    val verificationStatus: TrustInformationStatus,
    val warrantyStatus: TrustInformationStatus,
    val returnPolicyStatus: TrustInformationStatus
)

enum class TrustInformationStatus {
    VERIFIED,
    NOT_VERIFIED,
    AVAILABLE,
    UNAVAILABLE,
    UNKNOWN
}

object SellerTrustAssessor {

    fun assess(offer: ProductOffer): SellerTrustAssessment {
        return SellerTrustAssessment(
            ratingStatus = when {
                offer.hasValidSellerRating() ->
                    TrustInformationStatus.AVAILABLE

                else ->
                    TrustInformationStatus.UNKNOWN
            },

            verificationStatus = when (offer.isSellerVerified) {
                true -> TrustInformationStatus.VERIFIED
                false -> TrustInformationStatus.NOT_VERIFIED
                null -> TrustInformationStatus.UNKNOWN
            },

            warrantyStatus = when {
                !offer.warrantyDetails.isNullOrBlank() ->
                    TrustInformationStatus.AVAILABLE

                else ->
                    TrustInformationStatus.UNKNOWN
            },

            returnPolicyStatus = when {
                !offer.returnPolicyDetails.isNullOrBlank() ->
                    TrustInformationStatus.AVAILABLE

                else ->
                    TrustInformationStatus.UNKNOWN
            }
        )
    }
}
