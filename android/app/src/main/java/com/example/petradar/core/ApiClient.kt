package com.example.petradar.core

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
//    private const val BASE_URL = "http://127.0.0.1:3000/"

    private const val BASE_URL = "http://10.0.2.2:3000/"
    private val httpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val token = TokenStore.token
            val request = chain.request().newBuilder().apply {
                if (token != null) header("Authorization", "Bearer $token")
            }.build()
            chain.proceed(request)
        }
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create())   // JSON <-> clase Kotlin
        .build()
}