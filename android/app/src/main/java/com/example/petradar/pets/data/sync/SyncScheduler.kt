package com.example.petradar.pets.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

object SyncScheduler {
    private lateinit var workManager: WorkManager

    fun init(context: Context) {
        workManager = WorkManager.getInstance(context)
    }

    fun schedule() {
        // "ruleaza doar cand exista internet"
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()

        // nume unic: nu pornim zeci de sync-uri in paralel
        workManager.enqueueUniqueWork("pet-sync", ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }
}