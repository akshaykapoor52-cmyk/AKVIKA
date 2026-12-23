
package com.akvika.app

enum class ProductAttribute {
    MODEL_NUMBER,
    STORAGE,
    COLOR,
    SIZE,
    PACK_QUANTITY,
    CONDITION,
    PROCESSOR,
    RAM,
    VARIANT,
    REGION
}

enum class ProductMatchResult {
    EXACT_MATCH,
    INSUFFICIENT_DATA,
    MISMATCH
}

data class ProductIdentity(
    val brand: String,
    val model: String,
    val category: ProductCategory = ProductCategory.UNKNOWN,
    val processor: String? = null,
    val ram: String? = null,
    val variant: String? = null,
    val modelNumber: String? = null,
    val storage: String? = null,
    val color: String? = null,
    val size: String? = null,
    val packQuantity: String? = null,
    val condition: String? = null,
    val region: String? = null,
    val requiredAttributes: Set<ProductAttribute> = emptySet()
)

object ProductMatcher {

    fun match(
        first: ProductIdentity,
        second: ProductIdentity
    ): ProductMatchResult {

        // Brand and model must always be present.
        if (
            first.brand.isBlank() ||
            second.brand.isBlank() ||
            first.model.isBlank() ||
            second.model.isBlank()
        ) {
            return ProductMatchResult.INSUFFICIENT_DATA
        }

        // Known brand or model conflicts mean different products.
        if (
            normalize(first.brand) != normalize(second.brand) ||
            normalize(first.model) != normalize(second.model)
        ) {
            return ProductMatchResult.MISMATCH
        }

        if (
            first.category == ProductCategory.UNKNOWN ||
            second.category == ProductCategory.UNKNOWN
        ) {
            return ProductMatchResult.INSUFFICIENT_DATA
        }

        if (first.category != second.category) {
            return ProductMatchResult.MISMATCH
        }

        // Check every product attribute.
        val attributes = listOf(
            ProductAttribute.PROCESSOR to (first.processor to second.processor),
            ProductAttribute.RAM to (first.ram to second.ram),
            ProductAttribute.VARIANT to (first.variant to second.variant),
            ProductAttribute.MODEL_NUMBER to
                (first.modelNumber to second.modelNumber),
            ProductAttribute.STORAGE to
                (first.storage to second.storage),
            ProductAttribute.COLOR to
                (first.color to second.color),
            ProductAttribute.SIZE to
                (first.size to second.size),
            ProductAttribute.PACK_QUANTITY to
                (first.packQuantity to second.packQuantity),
            ProductAttribute.CONDITION to
                (first.condition to second.condition),
            ProductAttribute.REGION to
                (first.region to second.region)
        )

        var insufficientData = false

        for ((attribute, values) in attributes) {

            // Storage is normalised separately so 128 GB and 128GB
            // are treated as equivalent formats.
            val firstValue =
                if (attribute == ProductAttribute.STORAGE) {
                    normalizeStorage(values.first)
                } else {
                    normalize(values.first)
                }

            val secondValue =
                if (attribute == ProductAttribute.STORAGE) {
                    normalizeStorage(values.second)
                } else {
                    normalize(values.second)
                }

            // Both known but different: definite mismatch.
            if (
                firstValue != null &&
                secondValue != null &&
                firstValue != secondValue
            ) {
                return ProductMatchResult.MISMATCH
            }

            // A required attribute must exist on both listings.
            if (
                attribute in (
                    first.category.requiredAttributes +
                    second.category.requiredAttributes +
                    first.requiredAttributes +
                    second.requiredAttributes
                ) &&
                (firstValue == null || secondValue == null)
            ) {
                insufficientData = true
            }

            // One listing has information that the other lacks.
            if (
                (firstValue == null) != (secondValue == null)
            ) {
                insufficientData = true
            }
        }

        return if (insufficientData) {
            ProductMatchResult.INSUFFICIENT_DATA
        } else {
            ProductMatchResult.EXACT_MATCH
        }
    }

    fun areExactMatches(
        first: ProductIdentity,
        second: ProductIdentity
    ): Boolean {
        return match(first, second) ==
            ProductMatchResult.EXACT_MATCH
    }

    private fun normalize(value: String?): String? {
        return value
            ?.trim()
            ?.lowercase()
            ?.replace(Regex("\\s+"), " ")
            ?.takeIf { it.isNotBlank() }
    }

    private fun normalizeStorage(value: String?): String? {
        return normalize(value)
            ?.replace(Regex("\\s+"), "")
    }
}
