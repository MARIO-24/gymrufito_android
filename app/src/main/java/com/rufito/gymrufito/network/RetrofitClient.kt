package com.rufito.gymrufito.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.rufito.gymrufito.network.ApiService

object RetrofitClient {

    private const val BASE_URL = "https://api-gymrufito.vercel.app/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}