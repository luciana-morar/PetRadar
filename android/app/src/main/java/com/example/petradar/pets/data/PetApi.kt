package com.example.petradar.pets.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface PetApi {
    // serverul pagineaza (implicit 10), noi cerem 100 deocamdata
    @GET("api/pets")
    suspend fun getPets(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): PetsPage

    @GET("api/pets/{id}")
    suspend fun getPet(@Path("id") id: Long): Pet

    @POST("api/pets")
    suspend fun addPet(@Body pet: Pet): Pet

    @PUT("api/pets/{id}")
    suspend fun updatePet(@Path("id") id: Long, @Body pet: Pet): Pet

    @DELETE("api/pets/{id}")
    suspend fun deletePet(@Path("id") id: Long): Pet
}