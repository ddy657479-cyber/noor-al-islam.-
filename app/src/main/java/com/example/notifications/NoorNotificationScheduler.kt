package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.content.PrayerCitiesData
import com.example.data.local.PreferencesManager
import com.example.util.PrayerTimeCalculator
import java.util.Calendar
import java.util.Locale

object NoorNotificationScheduler {
    const val CHANNEL_PRAYER = "prayer_times_channel"
    const val CHANNEL_ADHKAR = "adhkar_channel"

    const val EXTRA_TITLE = "notif_title"
    const val EXTRA_BODY = "notif_body"
    const val EXTRA_CHANNEL = "notif_channel"
    const val EXTRA_ID = "notif_id"

    private const val REQ_FAJR = 1001
    private const val REQ_DHUHR = 1002
    private const val REQ_ASR = 1003
    private const val REQ_MAGHRIB = 1004
    private const val REQ_ISHA = 1005
    private const val REQ_MORNING = 2001
    private const val REQ_EVENING = 2002

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val prayerChannel = NotificationChannel(
                CHANNEL_PRAYER,
                "مواقيت الصلاة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات محلية لدخول أوقات الصلوات الخمس"
            }
            val adhkarChannel = NotificationChannel(
                CHANNEL_ADHKAR,
                "أذكار الصباح والمساء",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "تذكير يومي بأذكار الصباح والمساء"
            }
            manager.createNotificationChannel(prayerChannel)
            manager.createNotificationChannel(adhkarChannel)
        }
    }

    fun rescheduleAll(context: Context) {
        ensureChannels(context)
        val prefs = PreferencesManager(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        // Cancel existing first
        listOf(REQ_FAJR, REQ_DHUHR, REQ_ASR, REQ_MAGHRIB, REQ_ISHA, REQ_MORNING, REQ_EVENING).forEach {
            cancelAlarm(context, alarmManager, it)
        }

        if (prefs.prayerNotificationsEnabled) {
            val city = PrayerCitiesData.findById(prefs.selectedCityId)
            val result = PrayerTimeCalculator.calculate(city, prefs.calculationMethodIndex)
            val prayers = listOf(
                Triple(REQ_FAJR, "حان الآن وقت صلاة الفجر", result.fajr),
                Triple(REQ_DHUHR, "حان الآن وقت صلاة الظهر", result.dhuhr),
                Triple(REQ_ASR, "حان الآن وقت صلاة العصر", result.asr),
                Triple(REQ_MAGHRIB, "حان الآن وقت صلاة المغرب", result.maghrib),
                Triple(REQ_ISHA, "حان الآن وقت صلاة العشاء", result.isha)
            )
            prayers.forEach { (reqCode, title, timeLabel) ->
                val (h, m) = parseArabic12Hour(timeLabel)
                scheduleDailyInexact(
                    context = context,
                    alarmManager = alarmManager,
                    requestCode = reqCode,
                    hour24 = h,
                    minute = m,
                    title = title,
                    body = "حسب توقيت ${city.nameArabic} (${timeLabel}) — أقم صلاتك يرحمك الله",
                    channelId = CHANNEL_PRAYER
                )
            }
        }

        if (prefs.morningAdhkarNotifEnabled) {
            scheduleDailyInexact(
                context = context,
                alarmManager = alarmManager,
                requestCode = REQ_MORNING,
                hour24 = prefs.morningNotifHour,
                minute = prefs.morningNotifMinute,
                title = "أذكار الصباح",
                body = "ابدأ يومك بذكر الله وطمأنينة القلب",
                channelId = CHANNEL_ADHKAR
            )
        }

        if (prefs.eveningAdhkarNotifEnabled) {
            scheduleDailyInexact(
                context = context,
                alarmManager = alarmManager,
                requestCode = REQ_EVENING,
                hour24 = prefs.eveningNotifHour,
                minute = prefs.eveningNotifMinute,
                title = "أذكار المساء",
                body = "لا تنسَ وردك اليومي من أذكار المساء لراحة القلب",
                channelId = CHANNEL_ADHKAR
            )
        }
    }

    private fun scheduleDailyInexact(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        hour24: Int,
        minute: Int,
        title: String,
        body: String,
        channelId: String
    ) {
        val trigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val intent = Intent(context, NoorNotificationReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_CHANNEL, channelId)
            putExtra(EXTRA_ID, requestCode)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            trigger.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pending
        )
    }

    private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int) {
        val intent = Intent(context, NoorNotificationReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
            pending.cancel()
        }
    }

    fun showNotification(
        context: Context,
        id: Int,
        channelId: String,
        title: String,
        body: String
    ) {
        ensureChannels(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            id,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(contentPending)
            .setAutoCancel(true)
            .setPriority(
                if (channelId == CHANNEL_PRAYER) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
        try {
            NotificationManagerCompat.from(context).notify(id, builder.build())
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted yet
        }
    }

    fun sendTestNotification(context: Context) {
        showNotification(
            context = context,
            id = 9999,
            channelId = CHANNEL_ADHKAR,
            title = "نور الإسلام — إشعار تجريبي",
            body = "الإشعارات المحلية مفعّلة وتعمل أوفلاين بدون إنترنت بإذن الله."
        )
    }

    private fun parseArabic12Hour(label: String): Pair<Int, Int> {
        return try {
            val isPm = label.contains("م")
            val digits = label.replace("ص", "").replace("م", "").trim()
            val parts = digits.split(":")
            var h = parts[0].trim().toInt()
            val m = parts[1].trim().toInt()
            if (isPm && h < 12) h += 12
            if (!isPm && h == 12) h = 0
            h to m
        } catch (_: Exception) {
            12 to 0
        }
    }

    fun formatTime24(hour: Int, minute: Int): String {
        val suffix = if (hour < 12) "ص" else "م"
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format(Locale.US, "%02d:%02d %s", h12, minute, suffix)
    }
}
