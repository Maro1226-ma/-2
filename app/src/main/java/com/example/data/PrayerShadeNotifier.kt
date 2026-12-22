package com.example.data

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar
import java.util.TimeZone

object PrayerShadeNotifier {
    const val CHANNEL_ID = "noor_prayer_shade_channel"
    const val NOTIFICATION_ID = 4301
    const val ACTION_REFRESH = "com.example.action.PRAYER_SHADE_REFRESH"
    const val ACTION_HIDE = "com.example.action.PRAYER_SHADE_HIDE"

    private const val REQ_OPEN = 4302
    private const val REQ_REFRESH = 4303
    private const val REQ_HIDE = 4304
    private const val REQ_ALARM = 4305
    private const val MAX_REFRESH_INTERVAL_MS = 15 * 60_000L

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "مواقيت الأذان والتاريخ (شريط الإشعارات)",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "إشعار دائم يعرض وقت الأذان القادم، العدّاد التنازلي المتبقي، والتاريخ الهجري والميلادي"
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setShowBadge(false)
                enableVibration(false)
                setSound(null, null)
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showOrUpdate(context: Context, scheduleNextTick: Boolean = true) {
        val appContext = context.applicationContext
        val bgPrefs = BackgroundAudioPrefs(appContext)
        if (!bgPrefs.prayerShadeEnabled) {
            cancel(appContext)
            return
        }
        if (!hasNotificationPermission(appContext)) return

        ensureChannel(appContext)
        val now = System.currentTimeMillis()
        val lat = bgPrefs.activeLat
        val lon = bgPrefs.activeLon
        val tzId = bgPrefs.activeTimeZoneId
        val method = bgPrefs.calculationMethod
        val locationLabel = bgPrefs.activeLocationName

        val schedule = PrayerTimeCalculator.calculateDaySchedule(
            nowMillis = now,
            latitude = lat,
            longitude = lon,
            timeZoneId = tzId,
            method = method,
            completedPrayers = emptySet()
        )

        val obligatoryEntries = schedule.entries.filter { it.type.isObligatory }
        val nextObligatoryToday = obligatoryEntries.firstOrNull { it.epochMillis > now }

        val nextAdhanType: PrayerType
        val nextAdhanMillis: Long
        val nextAdhanFormatted: String

        if (nextObligatoryToday != null) {
            nextAdhanType = nextObligatoryToday.type
            nextAdhanMillis = nextObligatoryToday.epochMillis
            nextAdhanFormatted = nextObligatoryToday.formattedTime
        } else {
            // Roll over to tomorrow's Fajr
            val tomorrowSchedule = PrayerTimeCalculator.calculateDaySchedule(
                nowMillis = now + 12 * 3_600_000L,
                latitude = lat,
                longitude = lon,
                timeZoneId = tzId,
                method = method,
                completedPrayers = emptySet()
            )
            val tomorrowFajr = tomorrowSchedule.entries.firstOrNull { it.type == PrayerType.FAJR }
            nextAdhanType = PrayerType.FAJR
            nextAdhanMillis = tomorrowFajr?.epochMillis ?: run {
                val cal = Calendar.getInstance(TimeZone.getTimeZone(tzId)).apply {
                    timeInMillis = obligatoryEntries.firstOrNull()?.epochMillis ?: (now + 3_600_000L)
                    add(Calendar.DAY_OF_MONTH, 1)
                }
                cal.timeInMillis
            }
            nextAdhanFormatted = tomorrowFajr?.formattedTime
                ?: obligatoryEntries.firstOrNull()?.formattedTime.orEmpty()
        }

        val remainingMs = (nextAdhanMillis - now).coerceAtLeast(0L)
        val remainingText = formatArabicRemaining(remainingMs)
        val title = "الأذان القادم: ${nextAdhanType.nameAr} — $nextAdhanFormatted"
        val collapsedText = "متبقي $remainingText • ${schedule.hijriDateAr}"

        val allPrayersSummary = obligatoryEntries.joinToString(" • ") { entry ->
            "${entry.type.nameAr} ${entry.formattedTime}"
        }
        val expandedText = buildString {
            appendLine("الأذان القادم: ${nextAdhanType.nameAr} الساعة $nextAdhanFormatted (متبقي $remainingText)")
            appendLine("الهجري: ${schedule.hijriDateAr}")
            appendLine("الميلادي: ${schedule.gregorianDateAr}")
            append("$locationLabel — $allPrayersSummary")
        }

        val openIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            appContext,
            REQ_OPEN,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val refreshIntent = Intent(appContext, PrayerShadeReceiver::class.java).apply {
            action = ACTION_REFRESH
        }
        val refreshPi = PendingIntent.getBroadcast(
            appContext,
            REQ_REFRESH,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val hideIntent = Intent(appContext, PrayerShadeReceiver::class.java).apply {
            action = ACTION_HIDE
        }
        val hidePi = PendingIntent.getBroadcast(
            appContext,
            REQ_HIDE,
            hideIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_noor)
            .setColor(0xFF0A4736.toInt())
            .setContentTitle(title)
            .setContentText(collapsedText)
            .setSubText(schedule.gregorianDateAr)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedText))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(true)
            .setWhen(nextAdhanMillis)
            .setUsesChronometer(true)
            .setContentIntent(openPi)
            .addAction(android.R.drawable.ic_popup_sync, "تحديث", refreshPi)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "إخفاء", hidePi)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            builder.setChronometerCountDown(true)
        }

        val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        runCatching { nm.notify(NOTIFICATION_ID, builder.build()) }

        if (scheduleNextTick) {
            val nextRefreshAt = minOf(nextAdhanMillis + 2_000L, now + MAX_REFRESH_INTERVAL_MS)
            scheduleRefreshAlarm(appContext, nextRefreshAt)
        }
    }

    private fun scheduleRefreshAlarm(context: Context, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, PrayerShadeReceiver::class.java).apply {
            action = ACTION_REFRESH
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val safeTrigger = maxOf(triggerAtMillis, System.currentTimeMillis() + 30_000L)
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        runCatching {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC, safeTrigger, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, safeTrigger, pi)
            }
        }.onFailure {
            runCatching { alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, safeTrigger, pi) }
        }
    }

    fun cancel(context: Context) {
        val appContext = context.applicationContext
        val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.cancel(NOTIFICATION_ID)
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(appContext, PrayerShadeReceiver::class.java).apply {
            action = ACTION_REFRESH
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            REQ_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }

    fun formatArabicRemaining(remainingMillis: Long): String {
        val totalMinutes = ((remainingMillis + 59_999L) / 60_000L).coerceAtLeast(0L)
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return when {
            hours == 0L && minutes <= 1L -> "أقل من دقيقة"
            hours == 0L -> "$minutes د"
            minutes == 0L -> "$hours س"
            else -> "$hours س و$minutes د"
        }
    }
}

class PrayerShadeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: PrayerShadeNotifier.ACTION_REFRESH
        val bgPrefs = BackgroundAudioPrefs(context)
        when (action) {
            PrayerShadeNotifier.ACTION_HIDE -> {
                bgPrefs.prayerShadeEnabled = false
                PrayerShadeNotifier.cancel(context)
                val pending = goAsync()
                val appCtx = context.applicationContext
                Thread {
                    try {
                        kotlinx.coroutines.runBlocking {
                            PreferencesRepository(appCtx).setPrayerShadeNotificationEnabled(false)
                        }
                    } catch (_: Exception) {
                        // Ignore gracefully
                    } finally {
                        pending.finish()
                    }
                }.start()
            }
            else -> {
                PrayerShadeNotifier.showOrUpdate(context, scheduleNextTick = true)
            }
        }
    }
}
