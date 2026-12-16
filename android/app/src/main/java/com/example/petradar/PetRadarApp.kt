package com.example.petradar

import android.app.Application
import com.example.petradar.core.NetworkMonitor
import com.example.petradar.core.Notifications
import com.example.petradar.core.TokenStore
import com.example.petradar.pets.data.local.AppDatabase
import com.example.petradar.pets.data.sync.SyncScheduler

// Ruleaza O SINGURA DATA, la pornirea procesului aplicatiei
// (inclusiv cand WorkManager porneste aplicatia in fundal).
class PetRadarApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TokenStore.init(this)
        AppDatabase.init(this)
        NetworkMonitor.init(this)
        SyncScheduler.init(this)
        Notifications.init(this)
    }
}