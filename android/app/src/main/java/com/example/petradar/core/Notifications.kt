package com.example.petradar.core

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object Notifications {
    private const val CHANNEL_ID = "sync"
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
        // Android 8+ cere un "canal" pentru orice notificare
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Sincronizare", NotificationManager.IMPORTANCE_DEFAULT)
            appContext.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    fun showSynced(count: Int) {
        // Android 13+ : fara permisiune acordata de utilizator, nu afisam nimic
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle("PetRadar")
            .setContentText("$count modificari au fost sincronizate cu serverul")
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(appContext).notify(1, notification)
    }
}