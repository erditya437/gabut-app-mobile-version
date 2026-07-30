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
import java.util.Calendar
import java.util.Random

class CloudChatWidgetProvider : HomeWidgetProvider() {

    private val ACTION_CLOUD_REPLY = "com.example.gabutapp.ACTION_CLOUD_REPLY"
    private val ACTION_REFRESH = "com.example.gabutapp.ACTION_REFRESH" // Action baru untuk refresh
    private val EXTRA_REPLY_TYPE = "reply_type"

    private val dailyQuestions = listOf(
        "udah makan siang hari ini?",
        "udah minum air putih yang cukup hari ini?",
        "skripsinya udah ada progress hari ini?",
        "tadi pagi sempet sarapan gih?",
        "ada tugas berat yang harus kelar hari ini?",
        "udah sempet olahraga atau stretching sebentar?",
        "udah tersenyum murni hari ini?",
        "gimana progress coding aplikasi kemarin?",
        "ada niat buat liburan atau jalan-jalan minggu ini?",
        "lagi dengerin musik yang menenangkan sekarang?",
        "hari ini udah bersyukur atas nafas gratis?",
        "bisa gak buat gak buka sosmed dulu berjam-jam?",
        "ada error kodingan yang bikin pusing kepala?",
        "merasa lelah dan pengen istirahat sekarang?",
        "hari ini udah sempet kabarin orang tua?",
        "udah nanya kabar teman dekatmu hari ini?",
        "udah kepikiran mau makan enak apa hari ini?",
        "kondisi kamar tidurmu sudah rapi dan bersih?",
        "apakah kamu ngerasa harimu menyenangkan?",
        "sudah siap buat taklukin tantangan hari ini?"
    )

    private fun getFunnyPunchline(index: Int, isPositive: Boolean): String {
        return if (isPositive) {
            when (index) {
                0 -> "Bagus sekali kamu tidak lupa kepada diri sendiri. Sayangi diri sendiri ya, fisikmu butuh energi! :)"
                1 -> "Hebat! Tubuhmu berterima kasih karena hidrasinya terjaga. Jaga kesehatan ginjalmu ya."
                2 -> "Keren banget! Langkah kecil setiap hari bakal bawa kamu ke toga wisuda. Semangat terus pejuang skripsi!"
                3 -> "Mantap, sarapan itu modal energi utama. Hari yang hebat dimulai dari lambung yang terisi baik."
                4 -> "Luar biasa tanggung jawabmu. Selesaikan pelan-pelan ya, kamu pasti bisa melewatinya dengan tenang."
                5 -> "Keren! Fisik yang aktif bikin pikiran jernih. Kesehatan itu aset paling berharga loh."
                6 -> "Nah, senyum itu ibadah paling mudah. Aura positifmu bikin dunia di sekitarmu jadi ikut cerah!"
                7 -> "Wih mantap, satu langkah lebih dekat jadi developer andal. Setiap baris error adalah proses belajar!"
                8 -> "Asik! Otakmu memang butuh *refreshing*. Nikmati liburanmu nanti tanpa mikirin beban kerjaan dulu ya."
                9 -> "Musik yang bagus bisa menyembuhkan lelahnya hati. Selamat menikmati ketenangan waktumu."
                10 -> "Alhamdulillah. Bersyukur bikin hati tenang dan hidup terasa berkali-kali lipat lebih lapang."
                11 -> "Hebat! *Digital detox* itu penting banget biar pikiran gak gampang cemas liat pencapaian orang lain."
                12 -> "Tenang, gak ada developer hebat tanpa melewati jutaan error. Istirahat bentar, nanti logika ketemu lagi."
                13 -> "Rebahanlah tanpa rasa bersalah. Tubuhmu bukan mesin, dia punya hak untuk tidur dan memulihkan energi."
                14 -> "Anak yang baik! Suara dan kabarmu adalah kebahagiaan serta ketenangan terbesar bagi orang tuamu."
                15 -> "Indahnya menjaga tali silaturahmi. Memiliki teman yang saling mendukung itu berkah luar biasa."
                16 -> "Selamat makan enak! Apresiasi dirimu atas segala kerja keras yang udah kamu lakukan akhir-akhir ini."
                17 -> "Kamar yang bersih mencerminkan pikiran yang rapi. Istirahat jadi jauh lebih tenang kalau sekitar bersih."
                18 -> "Ikut senang mendengarnya! Simpan energi bahagia ini baik-baik buat bekal hari esok ya."
                19 -> "Luar biasa energi nya! Awali dengan doa, jalani dengan usaha terbaik, biar hasilnya mengikut dengan indah."
                else -> "Langkahmu sudah sangat baik, pertahankan!"
            }
        } else {
            when (index) {
                0 -> "Aduh, buruan makan gih! Jangan siksa lambungmu demi tugas, kesehatanmu jauh lebih mahal dari apapun."
                1 -> "Yah, buruan ambil segelas air sekarang! Dehidrasi bisa bikin fokusmu hilang dan gampang pusing."
                2 -> "Gak apa-apa, kalau emang lagi buntu jangan dipaksa. Cari inspirasi dulu, besok dicoba cicil satu paragraf ya."
                3 -> "Pantesan lemas. Besok-besok sempatkan sarapan ya, walaupun cuma roti sepotong buat ganjal energi."
                4 -> "Alhamdulillah, nikmati hari yang santai ini dengan rileks. Gunakan waktu buat nge-charge energimu."
                5 -> "Yuk, bangun sebentar, gerakkan badan atau jalan kaki 5 menit biar ototmu gak kaku kelamaan duduk."
                6 -> "Kenapa nih? Coba tarik nafas dalam-dalam, senyum dikit yuk. Masalah pasti ada jalannya, kamu gak sendirian."
                7 -> "Gak apa-apa rehat dulu. Otak kalau dipaksa pas error malah makin ruwet. Besok pas segar pasti langsung beres."
                8 -> "Kalau budget atau waktu belum ada, jalan-jalan di sekitar rumah atau jalan santai sore juga udah cukup kok."
                9 -> "Cobalah putar satu lagu instrumental atau murattal yang adem, biar rileks pikiranmu dari kebisingan hari ini."
                10 -> "Yuk ingat lagi hal-hal kecil: detak jantung, mata melihat, kaki berjalan. Semua itu nikmat luar biasa."
                11 -> "Waduh, kurangi *doom scrolling* ya. Terlalu banyak konsumsi sosmed bisa bikin kesehatan mentalmu terganggu."
                12 -> "Syukurlah! Hidup tenang tanpa pusing mikirin kurung kurawal eror atau *NullPointerException*."
                13 -> "Berarti energimu masih full! Yuk manfaatkan buat produktif atau beresin hal-hal yang tertunda."
                14 -> "Yuk, sempatkan telepon atau chat sebentar sekarang. Jangan nunggu sukses baru mau nanya kabar mereka."
                15 -> "Coba sapa mereka duluan. Kadang mereka juga lagi nunggu disapa, saling nanya kabar itu menghangatkan hati."
                16 -> "Gak usah yang mahal, makan mie instan pake telur atau nasi hangat warteg pun nikmat asal dinikmati dengan ikhlas."
                17 -> "Coba luangkan waktu 5 menit buat rapihin kasur. Kamar rapi bikin mood dan semangatmu langsung naik otomatis."
                18 -> "Gak apa-apa, hari yang berat itu normal. Validasi rasa lelahmu, malam ini tidur cepat dan besok kita rakit hari baru."
                19 -> "Santai, kalau pagi ini rasanya masih berat, jalani aja pelan-pelan sekuatnya. Gak usah buru-buru, lu udah hebat."
                else -> "Jangan berkecil hati, jalani pelan-pelan ya!"
            }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray, widgetData: SharedPreferences) {
        for (appWidgetId in appWidgetIds) {
            updateWidgetContent(context, appWidgetManager, appWidgetId, widgetData)
        }
    }

    // Fungsi pembantu agar kode update bisa dipanggil dari onReceive juga
    private fun updateWidgetContent(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, widgetData: SharedPreferences) {
        val views = RemoteViews(context.packageName, R.layout.cloud_chat_widget_layout)

        views.setViewVisibility(R.id.layout_buttons, View.VISIBLE)

        val userName = widgetData.getString("user_name", "") ?: ""
        val sapaan = if (userName.trim().isNotEmpty()) "Hai $userName, " else "Hai, "

        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        
        if (currentHour >= 21 || currentHour < 5) {
            views.setTextViewText(R.id.cloud_question_text, "${sapaan}kamu belum tidur?")
            views.setTextViewText(R.id.btn_reply_positive, "BELUM")
            widgetData.edit().putInt("current_question_index", -1).apply()
        } else {
            val randomIndex = Random().nextInt(dailyQuestions.size)
            val todayQuestion = dailyQuestions[randomIndex]

            views.setTextViewText(R.id.cloud_question_text, "$sapaan$todayQuestion")
            views.setTextViewText(R.id.btn_reply_positive, "IYA")

            widgetData.edit().putInt("current_question_index", randomIndex).apply()
        }

        // Klik tombol jawaban
        views.setOnClickPendingIntent(R.id.btn_reply_positive, getPendingSelfIntent(context, ACTION_CLOUD_REPLY, "positive"))
        views.setOnClickPendingIntent(R.id.btn_reply_negative, getPendingSelfIntent(context, ACTION_CLOUD_REPLY, "negative"))
        
        // KLIK TOMBOL REFRESH
        views.setOnClickPendingIntent(R.id.btn_refresh, getPendingSelfIntent(context, ACTION_REFRESH, ""))

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun getPendingSelfIntent(context: Context, action: String, replyType: String): PendingIntent {
        val intent = Intent(context, javaClass).apply {
            this.action = action
            putExtra(EXTRA_REPLY_TYPE, replyType)
        }
        return PendingIntent.getBroadcast(
            context, 
            Random().nextInt(10000), 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        if (intent.action == ACTION_REFRESH) {
            // Logika Refresh: Paksa update pertanyaan baru
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, CloudChatWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            val widgetData = HomeWidgetPlugin.getData(context)
            
            for (appWidgetId in appWidgetIds) {
                updateWidgetContent(context, appWidgetManager, appWidgetId, widgetData)
            }
        }

        if (intent.action == ACTION_CLOUD_REPLY) {
            val replyType = intent.getStringExtra(EXTRA_REPLY_TYPE) ?: return
            val isPositive = replyType == "positive"
            
            val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val isNightTime = currentHour >= 21 || currentHour < 5

            val widgetData = HomeWidgetPlugin.getData(context)
            
            val savedIndex = widgetData.getInt("current_question_index", 0)
            val userName = widgetData.getString("user_name", "") ?: ""
            val sapaan = if (userName.trim().isNotEmpty()) "Hai $userName, " else "Hai, "

            val botResponse = if (isNightTime || savedIndex == -1) {
                val sapaanMalam = if (userName.trim().isNotEmpty()) "$userName, " else ""
                if (isPositive) {
                    "${sapaan}kamu belum tidur?\n\nJangan lupa istirahat ya!! Besok lanjut lagi...\n(Ngapain begadang mulu ${sapaanMalam}sayangi fisikmu, tidur yuk! :))"
                } else {
                    "${sapaan}kamu belum tidur?\n\nOke bagus! Selamat tidur...\n(Matikan HP-mu ${sapaanMalam}biar matamu rileks dan besok bangun dengan segar.)"
                }
            } else {
                val originalQuestion = dailyQuestions[savedIndex]
                val punchline = getFunnyPunchline(savedIndex, isPositive)
                "$sapaan$originalQuestion\n\n👉 $punchline"
            }

            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, CloudChatWidgetProvider::class.java)
            val views = RemoteViews(context.packageName, R.layout.cloud_chat_widget_layout)
            
            views.setTextViewText(R.id.cloud_question_text, botResponse)
            views.setViewVisibility(R.id.layout_buttons, View.GONE)
            
            // Tetap pasang intent refresh meski sedang menampilkan jawaban agar user bisa reset kapan saja
            views.setOnClickPendingIntent(R.id.btn_refresh, getPendingSelfIntent(context, ACTION_REFRESH, ""))
            
            appWidgetManager.updateAppWidget(thisWidget, views)
        }
    }
}