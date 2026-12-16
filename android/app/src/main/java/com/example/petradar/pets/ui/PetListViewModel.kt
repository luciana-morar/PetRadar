package com.example.petradar.pets.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.petradar.auth.data.AuthRepository
import com.example.petradar.core.NetworkMonitor
import com.example.petradar.core.Notifications
import com.example.petradar.core.isUnauthorized
import com.example.petradar.core.toMessage
import com.example.petradar.pets.data.PetRepository
import com.example.petradar.pets.data.local.PetEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PetListViewModel : ViewModel() {

    // Listele vin din Room ca StateFlow: ecranul se actualizeaza singur
    val pets: StateFlow<List<PetEntity>> = PetRepository.observePets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val pendingCount: StateFlow<Int> = PetRepository.observePendingCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val isOnline: StateFlow<Boolean> = NetworkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    var syncing by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var sessionExpired by mutableStateOf(false)
        private set

    init {
        // La deschiderea ecranului si de fiecare data cand revine internetul -> sincronizam
        viewModelScope.launch {
            NetworkMonitor.isOnline.filter { it }.collect { sync() }
        }
    }

    private suspend fun sync() {
        syncing = true
        error = null
        try {
            val sent = PetRepository.sync()
            if (sent > 0) Notifications.showSynced(sent)
        } catch (e: Exception) {
            if (e.isUnauthorized()) {            // token expirat -> inapoi la login
                AuthRepository.logout()
                sessionExpired = true
            } else {
                error = e.toMessage()            // datele din cache raman vizibile
            }
        }
        syncing = false
    }

    fun refresh() {
        viewModelScope.launch { sync() }
    }

    fun delete(pet: PetEntity) {
        viewModelScope.launch { PetRepository.delete(pet.id) }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            AuthRepository.logout()
            onDone()
        }
    }
}