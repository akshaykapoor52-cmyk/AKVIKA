package com.akvika.app.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private const val BASE_URL = "https://turbo-cod-rr7996jvwvrfxwqj-3000.app.github.dev/"

    val api: AkvikaApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AkvikaApi::class.java)
    }
}
