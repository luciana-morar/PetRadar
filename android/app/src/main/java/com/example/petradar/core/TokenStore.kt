package com.example.petradar.core

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val Context.sessionDataStore by preferencesDataStore(name = "session")

object TokenStore {
    private val TOKEN = stringPreferencesKey("token")
    private val USER_ID = intPreferencesKey("user_id")

    private lateinit var appContext: Context

    // Tinem si o copie in memorie, ca interceptorul HTTP sa o poata citi imediat
    @Volatile var token: String? = null
        private set
    @Volatile var userId: Int = 0
        private set

    // La pornire citim o singura data ce e salvat pe disc
    fun init(context: Context) {
        appContext = context.applicationContext
        runBlocking {
            val prefs = appContext.sessionDataStore.data.first()
            token = prefs[TOKEN]
            userId = prefs[USER_ID] ?: 0
        }
    }

    suspend fun save(token: String, userId: Int) {
        appContext.sessionDataStore.edit {
            it[TOKEN] = token
            it[USER_ID] = userId
        }
        this.token = token
        this.userId = userId
    }

    suspend fun clear() {
        appContext.sessionDataStore.edit { it.clear() }
        token = null
        userId = 0
    }
}