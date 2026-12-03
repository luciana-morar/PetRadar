package com.example.petradar.core

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    // 10.0.2.2 = "calculatorul tau", vazut din emulator.
    // Pe telefon real pui IP-ul PC-ului din Wi-Fi, ex: http://192.168.1.5:3000/
    private const val BASE_URL = "http://10.0.2.2:3000/"

    // Interceptor: ruleaza la FIECARE cerere si adauga token-ul, daca exista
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