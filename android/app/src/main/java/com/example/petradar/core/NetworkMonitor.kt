package com.example.petradar.core

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

object NetworkMonitor {
    private lateinit var cm: ConnectivityManager

    fun init(context: Context) {
        cm = context.getSystemService(ConnectivityManager::class.java)
    }

    // Flow care emite true/false de fiecare data cand se schimba conexiunea
    val isOnline: Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { trySend(true) }
            override fun onLost(network: Network) { trySend(false) }
        }
        cm.registerDefaultNetworkCallback(callback)   // incepem sa ascultam
        trySend(isConnected())                        // starea de acum
        awaitClose { cm.unregisterNetworkCallback(callback) }   // oprim cand nu mai asculta nimeni
    }.distinctUntilChanged()

    private fun isConnected(): Boolean {
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}