package com.example.petradar.core

import android.content.Context
import android.content.SharedPreferences

object TokenStore {
    private lateinit var prefs: SharedPreferences

    // se apeleaza o singura data, la pornirea aplicatiei (in MainActivity)
    fun init(context: Context) {
        prefs = context.applicationContext
            .getSharedPreferences("petradar", Context.MODE_PRIVATE)
    }

    // TokenStore.token = "abc"  salveaza;  TokenStore.token = null  sterge
    var token: String?
        get() = prefs.getString("token", null)
        set(value) { prefs.edit().putString("token", value).apply() }
}