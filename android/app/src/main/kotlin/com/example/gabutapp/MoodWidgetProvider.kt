package com.example.gabutapp

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.view.View
import android.widget.RemoteViews
import com.example.gabutapp.R
import es.antonborri.home_widget.HomeWidgetProvider
import es.antonborri.home_widget.HomeWidgetPlugin
import java.util.Random

class MoodWidgetProvider : HomeWidgetProvider() {

    private val ACTION_MOOD_SELECT = "com.example.gabutapp.ACTION_MOOD_SELECT"
    private val ACTION_MOOD_RESET = "com.example.gabutapp.ACTION_MOOD_RESET"
    private val EXTRA_MOOD_TYPE = "mood_type"

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray, widgetData: SharedPreferences) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.mood_widget_layout)

            // Ambil data mood aktif yang mungkin diset dari Flutter
            val savedMood = widgetData.getString("user_mood", "") ?: ""

            if (savedMood.isNotEmpty()) {
                // Jika sudah ada mood terpilih, langsung render mode hasil
                renderMoodResult(context, views, savedMood)
            } else {
                // Jika kosong, tampilkan menu pemilihan awal
                renderDefaultMenu(views)
            }

            // Daftarkan event klik untuk setiap tombol PNG awan
            views.setOnClickPendingIntent(R.id.btn_mood_happy, getPendingIntent(context, ACTION_MOOD_SELECT, "happy"))
            views.setOnClickPendingIntent(R.id.btn_mood_sad, getPendingIntent(context, ACTION_MOOD_SELECT, "sad"))
            views.setOnClickPendingIntent(R.id.btn_mood_angry, getPendingIntent(context, ACTION_MOOD_SELECT, "angry"))
            views.setOnClickPendingIntent(R.id.btn_mood_sleepy, getPendingIntent(context, ACTION_MOOD_SELECT, "sleepy"))
            
            // Tombol reset (ikon 🔄) untuk kembali ke menu awal
            views.setOnClickPendingIntent(R.id.btn_refresh, getPendingIntent(context, ACTION_MOOD_RESET, ""))

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val widgetData = HomeWidgetPlugin.getData(context)
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val thisWidget = ComponentName(context, MoodWidgetProvider::class.java)
        val views = RemoteViews(context.packageName, R.layout.mood_widget_layout)

        if (intent.action == ACTION_MOOD_SELECT) {
            val moodType = intent.getStringExtra(EXTRA_MOOD_TYPE) ?: return
            
            // Simpan status mood agar sinkron dengan database lokal widgetData
            widgetData.edit().putString("user_mood", moodType).apply()
            
            // Render ulang tampilan widget menjadi hasil tunggal
            renderMoodResult(context, views, moodType)
            appWidgetManager.updateAppWidget(thisWidget, views)

        } else if (intent.action == ACTION_MOOD_RESET) {
            // Hapus data mood aktif untuk kembali ke menu awal
            widgetData.edit().putString("user_mood", "").apply()
            
            renderDefaultMenu(views)
            appWidgetManager.updateAppWidget(thisWidget, views)
        }
    }

    private fun renderDefaultMenu(views: RemoteViews) {
        views.setTextViewText(R.id.title_mood, "apa mood kamu hari ini?")
        views.setViewVisibility(R.id.layout_selectors, View.VISIBLE)
        views.setViewVisibility(R.id.txt_bottom_status, View.VISIBLE)
        views.setViewVisibility(R.id.layout_result_view, View.GONE)
    }

    private fun renderMoodResult(context: Context, views: RemoteViews, mood: String) {
        // Sembunyikan grid tombol pemilih dan teks bawah
        views.setViewVisibility(R.id.layout_selectors, View.GONE)
        views.setViewVisibility(R.id.txt_bottom_status, View.GONE)
        
        // Tampilkan kontainer render hasil tunggal
        views.setViewVisibility(R.id.layout_result_view, View.VISIBLE)

        // Set gambar awan & kutipan penenang berbasis jenis mood terpilih
        when (mood) {
            "happy" -> {
                views.setTextViewText(R.id.title_mood, "Mood Kamu: Ceria ✨")
                views.setImageViewResource(R.id.img_current_mood, R.drawable.awan_ceria)
                views.setTextViewText(R.id.txt_mood_quote, "Keren! Pertahankan aura positifmu hari ini ya, kawan! Sebarkan senyum manismu itu.")
            }
            "sad" -> {
                views.setTextViewText(R.id.title_mood, "Mood Kamu: Sendu 🌊")
                views.setImageViewResource(R.id.img_current_mood, R.drawable.awan_sedih)
                views.setTextViewText(R.id.txt_mood_quote, "Semangat ya! Badai pasti berlalu, nangis bentar boleh kok, tapi habis itu rakit hari baru ya. Kamu kuat!")
            }
            "angry" -> {
                views.setTextViewText(R.id.title_mood, "Mood Kamu: Panas 🔥")
                views.setImageViewResource(R.id.img_current_mood, R.drawable.awan_marah)
                views.setTextViewText(R.id.txt_mood_quote, "Tarik napas dalam-dalam, hembuskan... Jangan biarkan emosi sesaat ngerusak kodingan dan harimu yang berharga.")
            }
            "sleepy" -> {
                views.setTextViewText(R.id.title_mood, "Mood Kamu: Low Batt 😴")
                views.setImageViewResource(R.id.img_current_mood, R.drawable.awan_bosen)
                views.setTextViewText(R.id.txt_mood_quote, "Jangan dipaksa, istirahat gih. Rebahan tanpa rasa bersalah, tapi inget skripsi jangan ditinggal kelamaan ya wkwk.")
            }
        }
    }

    private fun getPendingIntent(context: Context, action: String, moodType: String): PendingIntent {
        val intent = Intent(context, javaClass).apply {
            this.action = action
            putExtra(EXTRA_MOOD_TYPE, moodType)
        }
        return PendingIntent.getBroadcast(
            context,
            Random().nextInt(10000),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}