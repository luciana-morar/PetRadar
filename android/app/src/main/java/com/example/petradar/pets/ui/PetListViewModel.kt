package com.example.petradar.pets.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.petradar.auth.data.AuthRepository
import com.example.petradar.core.isUnauthorized
import com.example.petradar.core.toMessage
import com.example.petradar.pets.data.Pet
import com.example.petradar.pets.data.PetRepository
import kotlinx.coroutines.launch

class PetListViewModel : ViewModel() {
    var pets by mutableStateOf<List<Pet>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun load(onUnauthorized: () -> Unit) {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                pets = PetRepository.getPets()
            } catch (e: Exception) {
                if (e.isUnauthorized()) {      // token expirat (dupa 2 ore) -> inapoi la login
                    AuthRepository.logout()
                    onUnauthorized()
                } else {
                    error = e.toMessage()
                }
            }
            loading = false
        }
    }

    fun delete(pet: Pet) {
        viewModelScope.launch {
            try {
                PetRepository.delete(pet.id)
                pets = pets.filter { it.id != pet.id }    // il scoatem si din lista afisata
            } catch (e: Exception) {
                error = e.toMessage()
            }
        }
    }

    fun logout() = AuthRepository.logout()
}