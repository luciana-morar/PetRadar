package com.example.petradar.pets.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.petradar.core.toMessage
import com.example.petradar.pets.data.Pet
import com.example.petradar.pets.data.PetRepository
import kotlinx.coroutines.launch

// Acelasi ViewModel pentru ADAUGARE (petId = 0) si EDITARE (petId = id-ul animalului)
class PetEditViewModel : ViewModel() {
    var name by mutableStateOf("")
    var species by mutableStateOf("")
    var description by mutableStateOf("")
    var location by mutableStateOf("")
    var status by mutableStateOf("pierdut")

    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var id = 0L
    private var photo: String? = null     // il pastram ca sa nu-l pierdem la editare
    private var loaded = false

    fun load(petId: Long) {
        if (loaded) return                // nu stergem ce a scris userul cand se roteste ecranul
        loaded = true
        id = petId
        if (petId == 0L) return           // animal nou, nu avem ce incarca

        viewModelScope.launch {
            loading = true
            try {
                val pet = PetRepository.getPet(petId)
                name = pet.name
                species = pet.species
                description = pet.description
                location = pet.location
                status = pet.status
                photo = pet.photo
            } catch (e: Exception) {
                error = e.toMessage()
            }
            loading = false
        }
    }

    fun save(onDone: () -> Unit) {
        if (name.isBlank()) {
            error = "Numele este obligatoriu"
            return
        }
        viewModelScope.launch {
            loading = true
            error = null
            try {
                PetRepository.save(
                    Pet(id, name.trim(), species.trim(), description.trim(), location.trim(), status, photo)
                )
                onDone()
            } catch (e: Exception) {
                error = e.toMessage()
            }
            loading = false
        }
    }
}