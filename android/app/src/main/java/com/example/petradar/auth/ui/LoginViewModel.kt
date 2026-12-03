package com.example.petradar.auth.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.petradar.auth.data.AuthRepository
import com.example.petradar.core.isUnauthorized
import com.example.petradar.core.toMessage
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    // campurile pe care le editeaza utilizatorul
    var username by mutableStateOf("")
    var password by mutableStateOf("")

    // "private set": doar ViewModel-ul le poate schimba, ecranul doar le citeste
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun login(onSuccess: () -> Unit) {
        viewModelScope.launch {          // porneste un coroutine
            loading = true
            error = null
            try {
                AuthRepository.login(username.trim(), password)
                onSuccess()
            } catch (e: Exception) {
                error = if (e.isUnauthorized()) "Date de autentificare gresite" else e.toMessage()
            }
            loading = false
        }
    }
}