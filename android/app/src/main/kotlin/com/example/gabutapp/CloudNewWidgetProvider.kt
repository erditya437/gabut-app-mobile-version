package com.example.gabutapp

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.work.*
import java.util.Calendar
import java.util.concurrent.TimeUnit

class CloudNewWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        // Handle refresh manual atau update dari Worker
        if (intent.action == "ACTION_REFRESH_CLOUD" || intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, CloudNewWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            onUpdate(context, appWidgetManager, appWidgetIds)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        // Menjalankan update otomatis setiap 15 menit
        val workRequest = PeriodicWorkRequestBuilder<CloudWidgetWorker>(15, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "AUTO_UPDATE_CLOUDY",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        // Stop update kalau widget dihapus semua
        WorkManager.getInstance(context).cancelUniqueWork("AUTO_UPDATE_CLOUDY")
    }

    private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, R.layout.cloud_new_widget_layout)
        
        val now = Calendar.getInstance()
        val hour = now.get(Calendar.HOUR_OF_DAY)
        val minute = now.get(Calendar.MINUTE)

        var greeting = ""
        var imageRes = R.drawable.awan_ceria

        when {
            hour in 5..10 -> { greeting = "Hai!!,Selamat Pagi!"; imageRes = R.drawable.awan_ceria }
            hour in 11..14 -> { greeting = "Hai!!,Selamat Siang!"; imageRes = R.drawable.awan_ceria }
            hour in 15..18 -> { greeting = "Hai!!,Selamat Sore!"; imageRes = R.drawable.awan_ceria }
            hour == 19 || (hour == 20 && minute == 0) -> { 
                greeting = "Selamat Malam!"
                imageRes = R.drawable.awan_ceria 
            }
            (hour == 20 && minute >= 1) || hour == 21 -> {
                greeting = "Malam, kok belum tidur?"
                imageRes = R.drawable.awan_marah
            }
            else -> {
                greeting = "WOY TIDUR! UDAH LARUT!"
                imageRes = R.drawable.awan_marah
            }
        }

        views.setTextViewText(R.id.widget_greeting, greeting)
        views.setImageViewResource(R.id.widget_avatar, imageRes)

        // Setup Klik Refresh
        val intent = Intent(context, CloudNewWidgetProvider::class.java).apply {
            action = "ACTION_REFRESH_CLOUD"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, 0, intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.btn_refresh_cloud, pendingIntent)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}