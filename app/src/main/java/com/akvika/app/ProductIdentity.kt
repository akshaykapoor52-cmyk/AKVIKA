
package com.akvika.app

data class ProductIdentity(
    val brand: String,
    val model: String,
    val modelNumber: String? = null,
    val storage: String? = null,
    val color: String? = null,
    val size: String? = null,
    val packQuantity: String? = null,
    val condition: String? = "New",
    val region: String? = "India"
)

object ProductMatcher {

    fun areExactMatches(
        first: ProductIdentity,
        second: ProductIdentity
    ): Boolean {

        return normalize(first.brand) == normalize(second.brand) &&
            normalize(first.model) == normalize(second.model) &&
            normalize(first.modelNumber) == normalize(second.modelNumber) &&
            normalize(first.storage) == normalize(second.storage) &&
            normalize(first.color) == normalize(second.color) &&
            normalize(first.size) == normalize(second.size) &&
            normalize(first.packQuantity) == normalize(second.packQuantity) &&
            normalize(first.condition) == normalize(second.condition) &&
            normalize(first.region) == normalize(second.region)
    }

    private fun normalize(value: String?): String? {
        return value
            ?.trim()
            ?.lowercase()
            ?.replace(Regex("\\s+"), " ")
    }
}
