package com.akvika.app.data

data class ProductSearchResponse(
    val success: Boolean,
    val retailer: String?,
    val query: String?,
    val fetchedAt: String?,
    val products: List<FlipkartProduct>?
)

data class FlipkartProduct(
    val retailer: String?,
    val productId: String?,
    val title: String?,
    val brand: String?,
    val price: Double?,
    val currency: String?,
    val mrp: Double?,
    val imageUrl: String?,
    val productUrl: String?,
    val inStock: Boolean?,
    val seller: String?,
    val source: String?
)

data class ApiErrorResponse(
    val success: Boolean?,
    val code: String?,
    val message: String?
)
