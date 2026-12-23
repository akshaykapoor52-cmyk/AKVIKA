
package com.akvika.app

fun runProductMatcherTests(): String {

    val iphone128Black = ProductIdentity(
        brand = "Apple",
        model = "iPhone 16",
        category = ProductCategory.SMARTPHONE,
        modelNumber = "TEST-IP16",
        condition = "New",
        region = "India",
        storage = "128 GB",
        color = "Black"
    )

    val sameIphone = ProductIdentity(
        brand = "Apple",
        model = "iPhone 16",
        category = ProductCategory.SMARTPHONE,
        modelNumber = "TEST-IP16",
        condition = "New",
        region = "India",
        storage = "128 GB",
        color = "Black"
    )

    val differentStorage = ProductIdentity(
        brand = "Apple",
        model = "iPhone 16",
        category = ProductCategory.SMARTPHONE,
        modelNumber = "TEST-IP16",
        condition = "New",
        region = "India",
        storage = "256 GB",
        color = "Black"
    )

    val differentColor = ProductIdentity(
        brand = "Apple",
        model = "iPhone 16",
        category = ProductCategory.SMARTPHONE,
        modelNumber = "TEST-IP16",
        condition = "New",
        region = "India",
        storage = "128 GB",
        color = "Blue"
    )

    val results = listOf(
        "Identical products match" to
            ProductMatcher.areExactMatches(iphone128Black, sameIphone),

        "Different storage does not match" to
            !ProductMatcher.areExactMatches(iphone128Black, differentStorage),

        "Different colour does not match" to
            !ProductMatcher.areExactMatches(iphone128Black, differentColor)
    )

    return results.joinToString("\n") { (description, passed) ->
        "${if (passed) "PASS" else "FAIL"}: $description"
    }
}
