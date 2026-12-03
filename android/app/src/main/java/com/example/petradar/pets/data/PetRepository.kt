package com.example.petradar.pets.data

import com.example.petradar.core.ApiClient

// Singurul loc din care ViewModel-urile cer animale.
// La Android 2 aici adaugi Room (cache local), fara sa atingi ecranele.
object PetRepository {
    private val api = ApiClient.retrofit.create(PetApi::class.java)

    suspend fun getPets(): List<Pet> = api.getPets().items

    suspend fun getPet(id: Long): Pet = api.getPet(id)

    // id == 0 -> animal nou, altfel actualizam cel existent
    suspend fun save(pet: Pet) {
        if (pet.id == 0L) api.addPet(pet) else api.updatePet(pet.id, pet)
    }

    suspend fun delete(id: Long) {
        api.deletePet(id)
    }
}