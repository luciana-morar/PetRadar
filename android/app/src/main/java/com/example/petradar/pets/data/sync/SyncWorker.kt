package com.example.petradar.pets.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.petradar.core.Notifications
import com.example.petradar.core.TokenStore
import com.example.petradar.core.isUnauthorized
import com.example.petradar.pets.data.PetRepository

// Ruleaza in fundal, chiar si cand aplicatia e inchisa
class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (TokenStore.token == null) return Result.success()   // nu e nimeni logat

        return try {
            val sent = PetRepository.sync()
            if (sent > 0) Notifications.showSynced(sent)
            Result.success()
        } catch (e: Exception) {
            if (e.isUnauthorized()) Result.failure()   // token expirat, nu are rost sa reincercam
            else Result.retry()                        // retea/server: WorkManager reincearca singur
        }
    }
}