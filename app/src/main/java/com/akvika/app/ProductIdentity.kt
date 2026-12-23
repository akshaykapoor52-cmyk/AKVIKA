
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

        if (
            first.brand.isBlank() ||
            second.brand.isBlank() ||
            first.model.isBlank() ||
            second.model.isBlank()
        ) {
            return ProductMatchResult.INSUFFICIENT_DATA
        }

        val firstBrand = normalize(first.brand)
        val secondBrand = normalize(second.brand)

        if (firstBrand != secondBrand) {
            return ProductMatchResult.MISMATCH
        }

        val firstModel = normalizeModel(first.model, first.brand)
        val secondModel = normalizeModel(second.model, second.brand)

        if (firstModel == null || secondModel == null) {
            return ProductMatchResult.INSUFFICIENT_DATA
        }

        if (firstModel != secondModel) {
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

            val firstValue = when (attribute) {
                ProductAttribute.STORAGE ->
                    normalizeStorage(values.first)

                ProductAttribute.PACK_QUANTITY ->
                    normalizePackQuantity(values.first)

                else ->
                    normalize(values.first)
            }

            val secondValue = when (attribute) {
                ProductAttribute.STORAGE ->
                    normalizeStorage(values.second)

                ProductAttribute.PACK_QUANTITY ->
                    normalizePackQuantity(values.second)

                else ->
                    normalize(values.second)
            }

            if (
                firstValue != null &&
                secondValue != null &&
                firstValue != secondValue
            ) {
                return ProductMatchResult.MISMATCH
            }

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

            if ((firstValue == null) != (secondValue == null)) {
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

    private fun normalizeModel(
        model: String?,
        brand: String?
    ): String? {
        val normalizedModel = normalize(model) ?: return null
        val normalizedBrand = normalize(brand) ?: return null

        return normalizedModel
            .removePrefix("$normalizedBrand ")
            .trim()
            .takeIf { it.isNotBlank() }
    }

    private fun normalizeStorage(value: String?): String? {
        return normalize(value)
            ?.replace(Regex("\\s+"), "")
    }

    private fun normalizePackQuantity(value: String?): String? {
        val normalized = normalize(value) ?: return null

        val pattern = Regex(
            """^(\d+(?:\.\d+)?)\s*(kg|kgs|g|gm|gms|gram|grams|l|ltr|litre|litres|ml|millilitre|millilitres)$"""
        )

        val match = pattern.matchEntire(normalized)
            ?: return normalized

        val amount = match.groupValues[1].toBigDecimalOrNull()
            ?: return normalized

        val unit = match.groupValues[2]

        return when (unit) {
            "kg", "kgs" ->
                "weight:${amount.multiply(java.math.BigDecimal("1000")).stripTrailingZeros().toPlainString()}g"

            "g", "gm", "gms", "gram", "grams" ->
                "weight:${amount.stripTrailingZeros().toPlainString()}g"

            "l", "ltr", "litre", "litres" ->
                "volume:${amount.multiply(java.math.BigDecimal("1000")).stripTrailingZeros().toPlainString()}ml"

            "ml", "millilitre", "millilitres" ->
                "volume:${amount.stripTrailingZeros().toPlainString()}ml"

            else -> normalized
        }
    }
}
