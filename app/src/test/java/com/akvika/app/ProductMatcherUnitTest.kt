
package com.akvika.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ProductMatcherUnitTest {

    private val iphone128Black = ProductIdentity(
        brand = "Apple",
        model = "iPhone 16",
        category = ProductCategory.SMARTPHONE,
        modelNumber = "TEST-IP16-128-BLACK",
        storage = "128 GB",
        color = "Black",
        condition = "New",
        region = "India",
        requiredAttributes = setOf(
            ProductAttribute.STORAGE,
            ProductAttribute.COLOR
        )
    )

    private val laptop16GB = ProductIdentity(
        brand = "Dell",
        model = "Inspiron 15",
        category = ProductCategory.LAPTOP,
        modelNumber = "TEST-DELL-INSPIRON-15",
        processor = "Intel Core i7",
        ram = "16 GB",
        storage = "512 GB SSD",
        condition = "New",
        region = "India"
    )

    private val clothingMedium = ProductIdentity(
        brand = "Nike",
        model = "Cotton T-Shirt",
        category = ProductCategory.CLOTHING,
        size = "M",
        color = "Black",
        condition = "New",
        region = "India"
    )

    private val shoesUK8 = ProductIdentity(
        brand = "Nike",
        model = "Air Max",
        category = ProductCategory.FOOTWEAR,
        size = "UK 8",
        color = "White",
        condition = "New",
        region = "India"
    )

    private val grocery500g = ProductIdentity(
        brand = "Tata",
        model = "Tata Sampann Toor Dal",
        category = ProductCategory.GROCERY,
        variant = "Unpolished",
        packQuantity = "500 g",
        condition = "New",
        region = "India"
    )

    @Test
    fun identicalProductsShouldMatch() {
        assertEquals(
            ProductMatchResult.EXACT_MATCH,
            ProductMatcher.match(iphone128Black, iphone128Black.copy())
        )
    }

    @Test
    fun differentStorageShouldBeMismatch() {
        val different = iphone128Black.copy(storage = "256 GB")
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(iphone128Black, different)
        )
    }

    @Test
    fun differentColorShouldBeMismatch() {
        val different = iphone128Black.copy(color = "Blue")
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(iphone128Black, different)
        )
    }

    @Test
    fun differentModelNumberShouldBeMismatch() {
        val different = iphone128Black.copy(
            modelNumber = "TEST-IP16-DIFFERENT"
        )
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(iphone128Black, different)
        )
    }

    @Test
    fun differentIphoneGenerationsShouldBeMismatch() {
        val olderGeneration = iphone128Black.copy(
            model = "iPhone 15",
            modelNumber = "TEST-IP16-128-BLACK"
        )
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(iphone128Black, olderGeneration)
        )
    }

    @Test
    fun differentSamsungGalaxyGenerationsShouldBeMismatch() {
        val galaxyS23 = ProductIdentity(
            brand = "Samsung",
            model = "Galaxy S23",
            category = ProductCategory.SMARTPHONE,
            modelNumber = "TEST-GALAXY-SERIES",
            storage = "128 GB",
            color = "Black",
            condition = "New",
            region = "India"
        )
        val galaxyS24 = galaxyS23.copy(model = "Galaxy S24")
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(galaxyS23, galaxyS24)
        )
    }

    @Test
    fun missingModelNumberOnOneListingShouldBeInsufficientData() {
        val incomplete = iphone128Black.copy(modelNumber = null)
        assertEquals(
            ProductMatchResult.INSUFFICIENT_DATA,
            ProductMatcher.match(iphone128Black, incomplete)
        )
    }

    @Test
    fun missingModelNumberOnBothListingsShouldBeInsufficientData() {
        val first = iphone128Black.copy(modelNumber = null)
        val second = iphone128Black.copy(modelNumber = null)
        assertEquals(
            ProductMatchResult.INSUFFICIENT_DATA,
            ProductMatcher.match(first, second)
        )
    }

    @Test
    fun missingStorageShouldBeInsufficientData() {
        val incomplete = iphone128Black.copy(storage = null)
        assertEquals(
            ProductMatchResult.INSUFFICIENT_DATA,
            ProductMatcher.match(iphone128Black, incomplete)
        )
    }

    @Test
    fun missingRequiredAttributeOnBothListingsShouldBeInsufficientData() {
        val first = iphone128Black.copy(storage = null)
        val second = iphone128Black.copy(storage = null)
        assertEquals(
            ProductMatchResult.INSUFFICIENT_DATA,
            ProductMatcher.match(first, second)
        )
    }

    @Test
    fun differentLetterCaseAndSpacesShouldMatch() {
        val equivalent = iphone128Black.copy(
            brand = " APPLE ",
            model = "iphone   16",
            storage = "128 gb",
            color = "black"
        )
        assertEquals(
            ProductMatchResult.EXACT_MATCH,
            ProductMatcher.match(iphone128Black, equivalent)
        )
    }

    @Test
    fun storageWithAndWithoutSpaceShouldMatch() {
        val equivalent = iphone128Black.copy(storage = "128GB")
        assertEquals(
            ProductMatchResult.EXACT_MATCH,
            ProductMatcher.match(iphone128Black, equivalent)
        )
    }

    @Test
    fun newAndRefurbishedProductsShouldBeMismatch() {
        val refurbished = iphone128Black.copy(condition = "Refurbished")
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(iphone128Black, refurbished)
        )
    }

    @Test
    fun differentRegionsShouldBeMismatch() {
        val differentRegion = iphone128Black.copy(
            region = "United States"
        )
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(iphone128Black, differentRegion)
        )
    }

    @Test
    fun differentBrandShouldBeMismatch() {
        val different = iphone128Black.copy(brand = "Samsung")
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(iphone128Black, different)
        )
    }

    @Test
    fun blankBrandShouldBeInsufficientData() {
        val incomplete = iphone128Black.copy(brand = " ")
        assertEquals(
            ProductMatchResult.INSUFFICIENT_DATA,
            ProductMatcher.match(iphone128Black, incomplete)
        )
    }

    @Test
    fun insufficientDataMustNotCountAsExactMatch() {
        val incomplete = iphone128Black.copy(storage = null)
        assertFalse(
            ProductMatcher.areExactMatches(iphone128Black, incomplete)
        )
    }

    @Test
    fun offersShouldBeSortedByTotalPrice() {
        val expensive = createOffer("amazon", 70000, 500)
        val cheaper = createOffer("flipkart", 68000, 0)
        val unknownDelivery = createOffer("croma", 65000, null)

        val result = OfferComparison.compare(
            iphone128Black,
            listOf(expensive, unknownDelivery, cheaper)
        )

        assertEquals(
            listOf("flipkart", "amazon", "croma"),
            result.matchedOffers.map { it.offerId }
        )
    }

    @Test
    fun unknownCategoryShouldBeInsufficientData() {
        val unknown = iphone128Black.copy(
            category = ProductCategory.UNKNOWN
        )
        assertEquals(
            ProductMatchResult.INSUFFICIENT_DATA,
            ProductMatcher.match(iphone128Black, unknown)
        )
    }

    @Test
    fun differentCategoriesShouldBeMismatch() {
        val different = iphone128Black.copy(
            category = ProductCategory.LAPTOP
        )
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(iphone128Black, different)
        )
    }

    @Test
    fun laptopMissingRamShouldBeInsufficientData() {
        val incomplete = laptop16GB.copy(ram = null)
        assertEquals(
            ProductMatchResult.INSUFFICIENT_DATA,
            ProductMatcher.match(laptop16GB, incomplete)
        )
    }

    @Test
    fun identicalLaptopConfigurationsShouldMatch() {
        assertEquals(
            ProductMatchResult.EXACT_MATCH,
            ProductMatcher.match(laptop16GB, laptop16GB.copy())
        )
    }

    @Test
    fun differentLaptopProcessorsShouldBeMismatch() {
        val differentProcessor = laptop16GB.copy(
            processor = "Intel Core i5"
        )
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(laptop16GB, differentProcessor)
        )
    }

    @Test
    fun differentLaptopRamShouldBeMismatch() {
        val differentRam = laptop16GB.copy(ram = "8 GB")
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(laptop16GB, differentRam)
        )
    }

    @Test
    fun differentLaptopStorageShouldBeMismatch() {
        val differentStorage = laptop16GB.copy(
            storage = "1 TB SSD"
        )
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(laptop16GB, differentStorage)
        )
    }

    @Test
    fun identicalClothingConfigurationsShouldMatch() {
        assertEquals(
            ProductMatchResult.EXACT_MATCH,
            ProductMatcher.match(clothingMedium, clothingMedium.copy())
        )
    }

    @Test
    fun differentClothingSizesShouldBeMismatch() {
        val large = clothingMedium.copy(size = "L")
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(clothingMedium, large)
        )
    }

    @Test
    fun missingClothingSizeShouldBeInsufficientData() {
        val incomplete = clothingMedium.copy(size = null)
        assertEquals(
            ProductMatchResult.INSUFFICIENT_DATA,
            ProductMatcher.match(clothingMedium, incomplete)
        )
    }

    @Test
    fun differentClothingColorsShouldBeMismatch() {
        val differentColor = clothingMedium.copy(color = "Blue")
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(clothingMedium, differentColor)
        )
    }

    @Test
    fun differentFootwearSizesShouldBeMismatch() {
        val differentSize = shoesUK8.copy(size = "UK 9")
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(shoesUK8, differentSize)
        )
    }

    @Test
    fun missingFootwearSizeShouldBeInsufficientData() {
        val incomplete = shoesUK8.copy(size = null)
        assertEquals(
            ProductMatchResult.INSUFFICIENT_DATA,
            ProductMatcher.match(shoesUK8, incomplete)
        )
    }

    // Grocery comparison tests

    @Test
    fun identicalGroceryProductsShouldMatch() {
        assertEquals(
            ProductMatchResult.EXACT_MATCH,
            ProductMatcher.match(grocery500g, grocery500g.copy())
        )
    }

    @Test
    fun differentGroceryWeightsShouldBeMismatch() {
        val oneKg = grocery500g.copy(packQuantity = "1 kg")
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(grocery500g, oneKg)
        )
    }

    @Test
    fun differentGroceryPackCountsShouldBeMismatch() {
        val twoPacks = grocery500g.copy(
            packQuantity = "500 g x 2 packs"
        )
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(grocery500g, twoPacks)
        )
    }

    @Test
    fun differentGroceryVariantsShouldBeMismatch() {
        val differentVariant = grocery500g.copy(variant = "Organic")
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(grocery500g, differentVariant)
        )
    }

    @Test
    fun missingGroceryPackQuantityShouldBeInsufficientData() {
        val incomplete = grocery500g.copy(packQuantity = null)
        assertEquals(
            ProductMatchResult.INSUFFICIENT_DATA,
            ProductMatcher.match(grocery500g, incomplete)
        )
    }

    // Grocery quantity normalization tests

    @Test
    fun equivalentGramsAndKilogramsShouldMatch() {
        val second = grocery500g.copy(packQuantity = "0.5 kg")
        assertEquals(
            ProductMatchResult.EXACT_MATCH,
            ProductMatcher.match(grocery500g, second)
        )
    }

    @Test
    fun equivalentMillilitresAndLitresShouldMatch() {
        val first = grocery500g.copy(packQuantity = "1000 ml")
        val second = grocery500g.copy(packQuantity = "1 l")
        assertEquals(
            ProductMatchResult.EXACT_MATCH,
            ProductMatcher.match(first, second)
        )
    }

    @Test
    fun differentMeasurementTypesShouldNotMatch() {
        val first = grocery500g.copy(packQuantity = "500 g")
        val second = grocery500g.copy(packQuantity = "500 ml")
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(first, second)
        )
    }

    @Test
    fun equivalentDecimalWeightQuantitiesShouldMatch() {
        val first = grocery500g.copy(packQuantity = "1.5 kg")
        val second = grocery500g.copy(packQuantity = "1500 g")
        assertEquals(
            ProductMatchResult.EXACT_MATCH,
            ProductMatcher.match(first, second)
        )
    }

    @Test
    fun multipackQuantityShouldNotMatchSinglePackQuantity() {
        val first = grocery500g.copy(
            packQuantity = "500 g x 2 packs"
        )
        val second = grocery500g.copy(packQuantity = "1000 g")
        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(first, second)
        )
    }

    // Brand-prefix normalization tests

    @Test
    fun brandPrefixInModelShouldBeIgnoredWhenBrandIsSame() {
        val first = ProductIdentity(
            brand = "Samsung",
            model = "Samsung Galaxy S24",
            category = ProductCategory.SMARTPHONE,
            modelNumber = "SM-S921B",
            storage = "128 GB",
            color = "Black",
            condition = "New",
            region = "India"
        )
        val second = first.copy(model = "Galaxy S24")

        assertEquals(
            ProductMatchResult.EXACT_MATCH,
            ProductMatcher.match(first, second)
        )
    }

    @Test
    fun appleBrandPrefixInModelShouldBeIgnored() {
        val first = ProductIdentity(
            brand = "Apple",
            model = "Apple iPhone 16",
            category = ProductCategory.SMARTPHONE,
            modelNumber = "A3287",
            storage = "128 GB",
            color = "Black",
            condition = "New",
            region = "India"
        )
        val second = first.copy(model = "iPhone 16")

        assertEquals(
            ProductMatchResult.EXACT_MATCH,
            ProductMatcher.match(first, second)
        )
    }

    @Test
    fun differentSamsungModelsShouldNotMatchAfterPrefixNormalization() {
        val first = ProductIdentity(
            brand = "Samsung",
            model = "Samsung Galaxy S24",
            category = ProductCategory.SMARTPHONE
        )
        val second = first.copy(model = "Galaxy S24 Ultra")

        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(first, second)
        )
    }

    @Test
    fun differentBrandsShouldNotMatchEvenWithSameModelName() {
        val first = ProductIdentity(
            brand = "Samsung",
            model = "Galaxy S24",
            category = ProductCategory.SMARTPHONE
        )
        val second = first.copy(brand = "Another Brand")

        assertEquals(
            ProductMatchResult.MISMATCH,
            ProductMatcher.match(first, second)
        )
    }

    private fun createOffer(
        id: String,
        price: Long,
        delivery: Long?
    ): ProductOffer {
        return ProductOffer(
            offerId = id,
            product = iphone128Black,
            retailerName = id,
            priceInPaise = price,
            deliveryFeeInPaise = delivery,
            sourceUrl = "https://example.com/$id",
            fetchedAtEpochMillis = 0L,
            isVerified = false
        )
    }
}
