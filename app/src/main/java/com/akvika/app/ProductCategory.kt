package com.akvika.app

enum class ProductCategory(
    val requiredAttributes: Set<ProductAttribute>
) {
    UNKNOWN(
        emptySet()
    ),

    SMARTPHONE(
        setOf(
            ProductAttribute.MODEL_NUMBER,
            ProductAttribute.STORAGE,
            ProductAttribute.COLOR,
            ProductAttribute.CONDITION,
            ProductAttribute.REGION
        )
    ),

    LAPTOP(
        setOf(
            ProductAttribute.MODEL_NUMBER,
            ProductAttribute.PROCESSOR,
            ProductAttribute.RAM,
            ProductAttribute.STORAGE,
            ProductAttribute.CONDITION,
            ProductAttribute.REGION
        )
    ),

    CLOTHING(
        setOf(
            ProductAttribute.SIZE,
            ProductAttribute.COLOR,
            ProductAttribute.CONDITION,
            ProductAttribute.REGION
        )
    ),

    FOOTWEAR(
        setOf(
            ProductAttribute.SIZE,
            ProductAttribute.COLOR,
            ProductAttribute.CONDITION,
            ProductAttribute.REGION
        )
    ),

    GROCERY(
        setOf(
            ProductAttribute.VARIANT,
            ProductAttribute.PACK_QUANTITY,
            ProductAttribute.CONDITION,
            ProductAttribute.REGION
        )
    )
}
