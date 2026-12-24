package com.akvika.app.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface AkvikaApi {

    @GET("api/products/search")
    suspend fun searchProducts(
        @Query("query") query: String,
        @Query("limit") limit: Int = 10
    ): Response<ProductSearchResponse>
}
