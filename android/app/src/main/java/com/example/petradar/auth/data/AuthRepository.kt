package com.example.petradar.auth.data

import com.example.petradar.core.ApiClient
import com.example.petradar.core.TokenStore

object AuthRepository {
    private val api = ApiClient.retrofit.create(AuthApi::class.java)

    fun isLoggedIn(): Boolean = TokenStore.token != null

    suspend fun login(username: String, password: String) {
        val response = api.login(LoginRequest(username, password))
        TokenStore.token = response.token      // salvam token-ul pentru cererile urmatoare
    }

    fun logout() {
        TokenStore.token = null
    }
}