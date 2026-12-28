package com.example.data

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.AdhanAlarmActivity
import com.example.MainActivity
import com.example.R
import java.io.File
import java.io.FileInputStream
import java.util.Locale

class BackgroundAudioPrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var selectedMuezzinName: String
        get() = prefs.getString(KEY_MUEZZIN_NAME, AdhanData.starterMuezzins.first().nameAr)
            ?: AdhanData.starterMuezzins.first().nameAr
        set(value) = prefs.edit().putString(KEY_MUEZZIN_NAME, value).apply()

    var selectedMuezzinUrl: String
        get() = prefs.getString(KEY_MUEZZIN_URL, AdhanData.starterMuezzins.first().url)
            ?: AdhanData.starterMuezzins.first().url
        set(value) = prefs.edit().putString(KEY_MUEZZIN_URL, value).apply()

    var enabledAdhanPrayers: Set<String>
        get() = prefs.getStringSet(KEY_ENABLED_PRAYERS, DEFAULT_ALL_PRAYERS)?.toSet() ?: DEFAULT_ALL_PRAYERS
        set(value) = prefs.edit().putStringSet(KEY_ENABLED_PRAYERS, value.toSet()).apply()

    var activeLat: Double
        get() = Double.fromBits(prefs.getLong(KEY_LAT_BITS, 21.4225.toBits()))
        set(value) = prefs.edit().putLong(KEY_LAT_BITS, value.toBits()).apply()

    var activeLon: Double
        get() = Double.fromBits(prefs.getLong(KEY_LON_BITS, 39.8262.toBits()))
        set(value) = prefs.edit().putLong(KEY_LON_BITS, value.toBits()).apply()

    var activeTimeZoneId: String
        get() = prefs.getString(KEY_TZ_ID, "Asia/Riyadh") ?: "Asia/Riyadh"
        set(value) = prefs.edit().putString(KEY_TZ_ID, value).apply()

    var calculationMethod: CalculationMethod
        get() {
            val raw = prefs.getString(KEY_CALC_METHOD, CalculationMethod.UMM_AL_QURA.name)
            return CalculationMethod.entries.firstOrNull { it.name == raw }
                ?: CalculationMethod.UMM_AL_QURA
        }
        set(value) = prefs.edit().putString(KEY_CALC_METHOD, value.name).apply()

    var voiceEnabled: Boolean
        get() = prefs.getBoolean(KEY_VOICE_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_VOICE_ENABLED, value).apply()

    var voiceIntervalMinutes: Int
        get() = prefs.getInt(KEY_VOICE_INTERVAL, 10).coerceAtLeast(5)
        set(value) = prefs.edit().putInt(KEY_VOICE_INTERVAL, value.coerceAtLeast(5)).apply()

    var voiceRandomMode: Boolean
        get() = prefs.getBoolean(KEY_VOICE_RANDOM, true)
        set(value) = prefs.edit().putBoolean(KEY_VOICE_RANDOM, value).apply()

    var voiceRate: Float
        get() = prefs.getFloat(KEY_VOICE_RATE, 0.95f).coerceIn(0.65f, 1.35f)
        set(value) = prefs.edit().putFloat(KEY_VOICE_RATE, value.coerceIn(0.65f, 1.35f)).apply()

    var voicePhrases: List<String>
        get() {
            val raw = prefs.getString(KEY_VOICE_PHRASES, null)
            if (raw.isNullOrBlank()) return VoiceDhikrCatalog.phrases.map { it.spokenText }
            val split = raw.split(PHRASE_DELIMITER).map { it.trim() }.filter { it.isNotEmpty() }
            return split.ifEmpty { VoiceDhikrCatalog.phrases.map { it.spokenText } }
        }
        set(value) {
            val cleaned = value.map { it.trim() }.filter { it.isNotEmpty() }
            prefs.edit().putString(KEY_VOICE_PHRASES, cleaned.joinToString(PHRASE_DELIMITER)).apply()
        }

    var voiceBgPlayedCount: Int
        get() = prefs.getInt(KEY_VOICE_BG_PLAYED, 0)
        set(value) = prefs.edit().putInt(KEY_VOICE_BG_PLAYED, value).apply()

    var voiceLanguage: String
        get() = prefs.getString(KEY_VOICE_LANGUAGE, "ar")?.takeIf { it in setOf("ar", "fr", "en") } ?: "ar"
        set(value) = prefs.edit().putString(KEY_VOICE_LANGUAGE, value).apply()

    var voiceReciterId: String
        get() = prefs.getString(KEY_VOICE_RECITER_ID, "alafasy")?.takeIf { it.isNotBlank() } ?: "alafasy"
        set(value) = prefs.edit().putString(KEY_VOICE_RECITER_ID, value.ifBlank { "alafasy" }).apply()

    var preAdhanEnabled: Boolean
        get() = prefs.getBoolean(KEY_PRE_ADHAN_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_PRE_ADHAN_ENABLED, value).apply()

    var preAdhanMinutesBefore: Int
        get() = prefs.getInt(KEY_PRE_ADHAN_MINUTES, 10).coerceIn(5, 30)
        set(value) = prefs.edit().putInt(KEY_PRE_ADHAN_MINUTES, value.coerceIn(5, 30)).apply()

    var activeLocationName: String
        get() = prefs.getString(KEY_LOCATION_NAME, "مكة المكرمة") ?: "مكة المكرمة"
        set(value) = prefs.edit().putString(KEY_LOCATION_NAME, value).apply()

    var prayerShadeEnabled: Boolean
        get() = prefs.getBoolean(KEY_PRAYER_SHADE_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_PRAYER_SHADE_ENABLED, value).apply()

    fun syncFromAppState(
        prefsState: AppPreferences,
        muezzin: MuezzinInfo,
        lat: Double,
        lon: Double,
        tzId: String,
        locationName: String = "مكة المكرمة"
    ) {
        val activePhrases = VoiceDhikrCatalog.resolveActivePhrases(
            prefsState.voiceDhikrSelectedIds,
            prefsState.voiceDhikrCustomText,
            prefsState.voiceDhikrLanguage
        )
        prefs.edit()
            .putString(KEY_MUEZZIN_NAME, muezzin.nameAr)
            .putString(KEY_MUEZZIN_URL, muezzin.url)
            .putStringSet(KEY_ENABLED_PRAYERS, prefsState.enabledAdhanPrayers.toSet())
            .putLong(KEY_LAT_BITS, lat.toBits())
            .putLong(KEY_LON_BITS, lon.toBits())
            .putString(KEY_TZ_ID, tzId)
            .putString(KEY_LOCATION_NAME, locationName)
            .putString(KEY_CALC_METHOD, prefsState.calculationMethod.name)
            .putBoolean(KEY_VOICE_ENABLED, prefsState.voiceDhikrEnabled)
            .putInt(KEY_VOICE_INTERVAL, prefsState.voiceDhikrIntervalMinutes.coerceAtLeast(5))
            .putBoolean(KEY_VOICE_RANDOM, prefsState.voiceDhikrRandomMode)
            .putFloat(KEY_VOICE_RATE, prefsState.voiceDhikrSpeechRate.coerceIn(0.65f, 1.35f))
            .putString(KEY_VOICE_LANGUAGE, prefsState.voiceDhikrLanguage)
            .putString(KEY_VOICE_RECITER_ID, prefsState.voiceDhikrReciterId)
            .putString(KEY_VOICE_PHRASES, activePhrases.joinToString(PHRASE_DELIMITER))
            .putBoolean(KEY_PRE_ADHAN_ENABLED, prefsState.preAdhanAlertEnabled)
            .putInt(KEY_PRE_ADHAN_MINUTES, prefsState.preAdhanMinutesBefore.coerceIn(5, 30))
            .putBoolean(KEY_PRAYER_SHADE_ENABLED, prefsState.prayerShadeNotificationEnabled)
            .apply()
    }

    fun nextVoicePhrase(): String {
        val active = voicePhrases
        return if (voiceRandomMode) {
            active.random()
        } else {
            val idx = prefs.getInt(KEY_VOICE_CYCLE_IDX, 0)
            val chosen = active[idx % active.size]
            prefs.edit().putInt(KEY_VOICE_CYCLE_IDX, (idx + 1) % active.size).apply()
            chosen
        }
    }

    fun incrementBgVoicePlayed() {
        prefs.edit().putInt(KEY_VOICE_BG_PLAYED, voiceBgPlayedCount + 1).apply()
    }

    fun rescheduleAllFromPrefs(context: Context) {
        val appContext = context.applicationContext
        val schedule = PrayerTimeCalculator.calculateDaySchedule(
            nowMillis = System.currentTimeMillis(),
            latitude = activeLat,
            longitude = activeLon,
            timeZoneId = activeTimeZoneId,
            method = calculationMethod,
            completedPrayers = emptySet()
        )
        val enabled = enabledAdhanPrayers
        val muezzinName = selectedMuezzinName
        val muezzinUrl = selectedMuezzinUrl

        val preEnabled = preAdhanEnabled
        val preMinutes = preAdhanMinutesBefore
        schedule.entries.filter { it.type.isObligatory }.forEach { entry ->
            if (entry.type.name in enabled) {
                AdhanScheduler.schedulePrayerAdhan(
                    context = appContext,
                    prayerType = entry.type,
                    epochMillis = entry.epochMillis,
                    muezzinName = muezzinName,
                    muezzinUrl = muezzinUrl
                )
            } else {
                AdhanScheduler.cancelPrayerAdhan(appContext, entry.type)
            }
            if (preEnabled) {
                PreAdhanScheduler.schedulePreAdhan(
                    context = appContext,
                    prayerType = entry.type,
                    prayerEpochMillis = entry.epochMillis,
                    minutesBefore = preMinutes
                )
            } else {
                PreAdhanScheduler.cancelPreAdhan(appContext, entry.type)
            }
        }
        if (prayerShadeEnabled) {
            PrayerShadeNotifier.showOrUpdate(appContext, scheduleNextTick = true)
        } else {
            PrayerShadeNotifier.cancel(appContext)
        }
    }

    companion object {
        private const val PREFS_NAME = "noor_bg_audio"
        private const val KEY_MUEZZIN_NAME = "selected_muezzin_name"
        private const val KEY_MUEZZIN_URL = "selected_muezzin_url"
        private const val KEY_ENABLED_PRAYERS = "enabled_adhan_prayers"
        private const val KEY_LAT_BITS = "active_lat_bits"
        private const val KEY_LON_BITS = "active_lon_bits"
        private const val KEY_TZ_ID = "active_tz_id"
        private const val KEY_LOCATION_NAME = "active_location_name"
        private const val KEY_CALC_METHOD = "calc_method"
        private const val KEY_VOICE_ENABLED = "voice_enabled"
        private const val KEY_VOICE_INTERVAL = "voice_interval_min"
        private const val KEY_VOICE_RANDOM = "voice_random"
        private const val KEY_VOICE_RATE = "voice_rate"
        private const val KEY_VOICE_LANGUAGE = "voice_language"
        private const val KEY_VOICE_RECITER_ID = "voice_reciter_id"
        private const val KEY_VOICE_PHRASES = "voice_phrases_joined"
        private const val KEY_VOICE_CYCLE_IDX = "voice_cycle_idx"
        private const val KEY_VOICE_BG_PLAYED = "voice_bg_played_count"
        private const val KEY_PRE_ADHAN_ENABLED = "pre_adhan_enabled"
        private const val KEY_PRE_ADHAN_MINUTES = "pre_adhan_minutes"
        private const val KEY_PRAYER_SHADE_ENABLED = "prayer_shade_enabled"
        private const val PHRASE_DELIMITER = "|||"
        val DEFAULT_ALL_PRAYERS: Set<String> = setOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA")
    }
}

class AdhanPlaybackService : Service() {
    private var mediaPlayer: MediaPlayer? = null
    private var toneGenerator: ToneGenerator? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var currentPrayerName: String = "الصلاة"
    private var currentMuezzinName: String = "الأذان"
    private var usingFallback = false
    private var activePlayToken = 0
    private var toneBeepRemaining = 0
    private val stopTimeoutRunnable = Runnable { stopPlaybackAndSelf() }
    private val prepareTimeoutRunnable = Runnable {
        if (!usingFallback) {
            Log.w(TAG, "Adhan MP3 prepare timed out; switching to alarm fallback tone")
            playFallbackAlarmTone()
        }
    }
    private val toneBeepRunnable = object : Runnable {
        override fun run() {
            if (toneBeepRemaining <= 0) {
                stopPlaybackAndSelf()
                return
            }
            toneBeepRemaining--
            runCatching {
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 650)
            }
            mainHandler.postDelayed(this, 1_400L)
        }
    }

    private fun requestAlarmAudioFocus() {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .build()
            audioFocusRequest = req
            runCatching { am.requestAudioFocus(req) }
        } else {
            @Suppress("DEPRECATION")
            runCatching {
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_ALARM,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        }
    }

    private fun abandonAlarmAudioFocus() {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { req -> runCatching { am.abandonAudioFocusRequest(req) } }
            audioFocusRequest = null
        } else {
            @Suppress("DEPRECATION")
            runCatching { am.abandonAudioFocus(null) }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_PLAY_ADHAN
        if (action == ACTION_STOP_ADHAN) {
            stopPlaybackAndSelf()
            return START_NOT_STICKY
        }

        val bgPrefs = BackgroundAudioPrefs(this)
        currentPrayerName = intent?.getStringExtra(AdhanScheduler.EXTRA_PRAYER_NAME)
            ?.takeIf { it.isNotBlank() } ?: "الصلاة"
        currentMuezzinName = intent?.getStringExtra(AdhanScheduler.EXTRA_MUEZZIN_NAME)
            ?.takeIf { it.isNotBlank() } ?: bgPrefs.selectedMuezzinName
        val muezzinUrl = intent?.getStringExtra(AdhanScheduler.EXTRA_MUEZZIN_URL)
            ?.takeIf { it.isNotBlank() } ?: bgPrefs.selectedMuezzinUrl

        ensureAlarmChannel(this)
        startAsForeground(currentPrayerName, currentMuezzinName)
        AdhanOverlayController.show(
            context = this,
            prayerName = currentPrayerName,
            muezzinName = currentMuezzinName,
            onStopClicked = { stopPlaybackAndSelf() }
        )
        acquireWakeLock()
        mainHandler.removeCallbacks(stopTimeoutRunnable)
        mainHandler.postDelayed(stopTimeoutRunnable, MAX_ADHAN_DURATION_MS)

        usingFallback = false
        playUrlOrFallback(muezzinUrl)
        return START_NOT_STICKY
    }

    private fun startAsForeground(prayerName: String, muezzinName: String) {
        val notification = buildAlarmNotification(prayerName, muezzinName)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildAlarmNotification(prayerName: String, muezzinName: String): Notification {
        val alarmIntent = Intent(this, AdhanAlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(AdhanScheduler.EXTRA_PRAYER_NAME, prayerName)
            putExtra(AdhanScheduler.EXTRA_MUEZZIN_NAME, muezzinName)
        }
        val alarmPi = PendingIntent.getActivity(
            this,
            REQ_OPEN,
            alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AdhanPlaybackService::class.java).apply {
            action = ACTION_STOP_ADHAN
        }
        val stopPi = PendingIntent.getService(
            this,
            REQ_STOP,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val text = "حان الآن موعد أذان $prayerName — $muezzinName"
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_noor)
            .setColor(0xFF0A4736.toInt())
            .setContentTitle("أذان $prayerName")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(alarmPi)
            .setFullScreenIntent(alarmPi, true)
            .addAction(android.R.drawable.ic_media_pause, "إيقاف الأذان", stopPi)
            .build()
    }

    private fun acquireWakeLock() {
        releaseWakeLock()
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "noor:AdhanPlaybackWakeLock").apply {
            setReferenceCounted(false)
            acquire(MAX_ADHAN_DURATION_MS)
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }
        wakeLock = null
    }

    private fun releaseMediaPlayer() {
        mainHandler.removeCallbacks(prepareTimeoutRunnable)
        mainHandler.removeCallbacks(toneBeepRunnable)
        toneBeepRemaining = 0
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }

    private fun alarmAudioAttributes(): AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private fun playUrlOrFallback(url: String) {
        releaseMediaPlayer()
        val token = ++activePlayToken
        if (url.isBlank() || !url.startsWith("https://")) {
            playFallbackAlarmTone()
            return
        }

        // Play immediately if already cached locally
        val cached = AdhanAudioCache.getCachedFileOrNull(this, url)
        if (cached != null) {
            playLocalFile(token, cached)
            return
        }

        // Start 8s timeout guard so the alarm is never silent on poor networks
        mainHandler.removeCallbacks(prepareTimeoutRunnable)
        mainHandler.postDelayed(prepareTimeoutRunnable, PREPARE_TIMEOUT_MS)

        Thread {
            val downloaded = AdhanAudioCache.downloadOrGetCached(applicationContext, url)
            mainHandler.post {
                if (token != activePlayToken || usingFallback) return@post
                if (downloaded != null) {
                    playLocalFile(token, downloaded)
                } else {
                    playRemoteUrl(token, url)
                }
            }
        }.start()
    }

    private fun playLocalFile(token: Int, file: File) {
        releaseMediaPlayer()
        mainHandler.postDelayed(prepareTimeoutRunnable, PREPARE_TIMEOUT_MS)
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(alarmAudioAttributes())
                FileInputStream(file).use { fis ->
                    setDataSource(fis.fd)
                }
                setOnPreparedListener { player ->
                    mainHandler.removeCallbacks(prepareTimeoutRunnable)
                    if (token != activePlayToken) {
                        runCatching { player.release() }
                        return@setOnPreparedListener
                    }
                    requestAlarmAudioFocus()
                    runCatching { player.start() }
                        .onFailure { playFallbackAlarmTone() }
                }
                setOnCompletionListener {
                    if (token == activePlayToken) stopPlaybackAndSelf()
                }
                setOnErrorListener { _, _, _ ->
                    if (token == activePlayToken) {
                        if (!usingFallback) playFallbackAlarmTone() else stopPlaybackAndSelf()
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            Log.w(TAG, "Cached Adhan file failed: ${e.message}")
            playFallbackAlarmTone()
        }
    }

    private fun playRemoteUrl(token: Int, url: String) {
        releaseMediaPlayer()
        mainHandler.postDelayed(prepareTimeoutRunnable, PREPARE_TIMEOUT_MS)
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(alarmAudioAttributes())
                setDataSource(url)
                setOnPreparedListener { player ->
                    mainHandler.removeCallbacks(prepareTimeoutRunnable)
                    if (token != activePlayToken) {
                        runCatching { player.release() }
                        return@setOnPreparedListener
                    }
                    requestAlarmAudioFocus()
                    runCatching { player.start() }
                        .onFailure { playFallbackAlarmTone() }
                }
                setOnCompletionListener {
                    if (token == activePlayToken) stopPlaybackAndSelf()
                }
                setOnErrorListener { _, _, _ ->
                    if (token == activePlayToken) {
                        if (!usingFallback) playFallbackAlarmTone() else stopPlaybackAndSelf()
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            Log.w(TAG, "Streaming Adhan failed, using alarm fallback: ${e.message}")
            playFallbackAlarmTone()
        }
    }

    private fun playFallbackAlarmTone() {
        if (usingFallback) {
            playToneGeneratorFallback()
            return
        }
        usingFallback = true
        activePlayToken++
        val fallbackToken = activePlayToken
        releaseMediaPlayer()
        val fallbackUri: Uri? = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        if (fallbackUri == null) {
            playToneGeneratorFallback()
            return
        }

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(alarmAudioAttributes())
                setDataSource(applicationContext, fallbackUri)
                isLooping = false
                setOnPreparedListener { player ->
                    if (fallbackToken != activePlayToken) {
                        runCatching { player.release() }
                        return@setOnPreparedListener
                    }
                    requestAlarmAudioFocus()
                    runCatching { player.start() }
                        .onFailure { playToneGeneratorFallback() }
                }
                setOnCompletionListener {
                    if (fallbackToken == activePlayToken) stopPlaybackAndSelf()
                }
                setOnErrorListener { _, _, _ ->
                    if (fallbackToken == activePlayToken) playToneGeneratorFallback()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
            mainHandler.removeCallbacks(stopTimeoutRunnable)
            mainHandler.postDelayed(stopTimeoutRunnable, FALLBACK_MAX_DURATION_MS)
        } catch (e: Exception) {
            Log.e(TAG, "Fallback alarm tone failed, using ToneGenerator: ${e.message}")
            playToneGeneratorFallback()
        }
    }

    private fun playToneGeneratorFallback() {
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
        mainHandler.removeCallbacks(toneBeepRunnable)
        runCatching { toneGenerator?.release() }
        try {
            requestAlarmAudioFocus()
            toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 90)
            toneBeepRemaining = 10
            mainHandler.post(toneBeepRunnable)
        } catch (e: Exception) {
            Log.e(TAG, "ToneGenerator fallback failed: ${e.message}")
            stopPlaybackAndSelf()
        }
    }

    private fun stopPlaybackAndSelf() {
        activePlayToken++
        mainHandler.removeCallbacks(stopTimeoutRunnable)
        AdhanOverlayController.dismiss()
        releaseMediaPlayer()
        abandonAlarmAudioFocus()
        releaseWakeLock()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        activePlayToken++
        mainHandler.removeCallbacks(stopTimeoutRunnable)
        AdhanOverlayController.dismiss()
        releaseMediaPlayer()
        abandonAlarmAudioFocus()
        releaseWakeLock()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "AdhanPlaybackService"
        const val CHANNEL_ID = "noor_adhan_alarm_channel"
        const val ACTION_PLAY_ADHAN = "com.example.action.PLAY_ADHAN"
        const val ACTION_STOP_ADHAN = "com.example.action.STOP_ADHAN"
        private const val NOTIFICATION_ID = 4101
        private const val REQ_OPEN = 4102
        private const val REQ_STOP = 4103
        private const val MAX_ADHAN_DURATION_MS = 4 * 60_000L
        private const val FALLBACK_MAX_DURATION_MS = 30_000L
        private const val PREPARE_TIMEOUT_MS = 8_000L

        fun ensureAlarmChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "منبّه الأذان (الشاشة مطفأة)",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "تشغيل صوت الأذان كاملاً كمنبّه حتى عند قفل الشاشة"
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                    enableVibration(true)
                    // Sound is controlled directly by AdhanPlaybackService MediaPlayer on USAGE_ALARM
                    setSound(null, null)
                }
                nm.createNotificationChannel(channel)
            }
        }
    }
}

class VoiceDhikrService : Service() {
    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var activePlayToken = 0
    private var isTtsReady = false
    private var triedGoogleEngineFallback = false
    private var pendingUtterance: String? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var audioFocusRequest: AudioFocusRequest? = null
    private val releaseWakeLockRunnable = Runnable { releaseWakeLock() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        initTts(enginePackage = null)
    }

    private fun speechAudioAttributes(): AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private fun requestSpeechFocus() {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(speechAudioAttributes())
                .build()
            audioFocusRequest = req
            runCatching { am.requestAudioFocus(req) }
        } else {
            @Suppress("DEPRECATION")
            runCatching {
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        }
    }

    private fun abandonSpeechFocus() {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { req -> runCatching { am.abandonAudioFocusRequest(req) } }
            audioFocusRequest = null
        } else {
            @Suppress("DEPRECATION")
            runCatching { am.abandonAudioFocus(null) }
        }
    }

    private fun initTts(enginePackage: String? = null) {
        val listener = TextToSpeech.OnInitListener { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@OnInitListener
                val bgPrefs = BackgroundAudioPrefs(this)
                runCatching {
                    engine.setAudioAttributes(speechAudioAttributes())
                    VoiceDhikrCatalog.applyBestLocaleWithFallback(engine, bgPrefs.voiceLanguage)
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            // Keep wake lock held while speaking
                        }

                        override fun onDone(utteranceId: String?) {
                            mainHandler.post {
                                abandonSpeechFocus()
                                releaseWakeLock()
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post {
                                abandonSpeechFocus()
                                releaseWakeLock()
                            }
                        }
                    })
                }
                isTtsReady = true
                val queued = pendingUtterance
                if (queued != null) {
                    pendingUtterance = null
                    speakInternal(queued)
                }
            } else if (!triedGoogleEngineFallback && enginePackage == null) {
                triedGoogleEngineFallback = true
                runCatching { tts?.shutdown() }
                tts = null
                initTts("com.google.android.tts")
            } else {
                Log.w(TAG, "TTS init failed with status $status")
                releaseWakeLock()
            }
        }
        tts = try {
            if (enginePackage != null) {
                TextToSpeech(applicationContext, listener, enginePackage)
            } else {
                TextToSpeech(applicationContext, listener)
            }
        } catch (_: Exception) {
            if (!triedGoogleEngineFallback && enginePackage == null) {
                triedGoogleEngineFallback = true
                runCatching { TextToSpeech(applicationContext, listener, "com.google.android.tts") }.getOrNull()
            } else {
                null
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_START_SERVICE
        val bgPrefs = BackgroundAudioPrefs(this)

        if (action == ACTION_STOP_SERVICE) {
            bgPrefs.voiceEnabled = false
            VoiceDhikrScheduler.cancel(this)
            stopSelfCleanly()
            return START_NOT_STICKY
        }

        ensureChannel(this)
        val interval = bgPrefs.voiceIntervalMinutes
        val speakNow = action == ACTION_SPEAK_NOW ||
            intent?.getBooleanExtra(EXTRA_SPEAK_ON_START, false) == true

        val phrase = if (speakNow) {
            intent?.getStringExtra(VoiceDhikrScheduler.EXTRA_PHRASE)
                ?.takeIf { it.isNotBlank() }
                ?: bgPrefs.nextVoicePhrase()
        } else {
            null
        }

        val notifText = phrase ?: "يعمل بالخلفية كل $interval دقائق حتى والشاشة مطفأة"
        startAsForeground(notifText)

        if (speakNow && phrase != null) {
            acquireWakeLock()
            speakInternal(phrase)
            bgPrefs.incrementBgVoicePlayed()
        }

        if (bgPrefs.voiceEnabled) {
            VoiceDhikrScheduler.scheduleNext(this, interval)
        }

        return START_STICKY
    }

    private fun startAsForeground(contentText: String) {
        val notification = buildNotification(contentText)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(contentText: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            REQ_OPEN,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val speakIntent = Intent(this, VoiceDhikrService::class.java).apply {
            action = ACTION_SPEAK_NOW
        }
        val speakPi = PendingIntent.getService(
            this,
            REQ_SPEAK_NOW,
            speakIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, VoiceDhikrService::class.java).apply {
            action = ACTION_STOP_SERVICE
        }
        val stopPi = PendingIntent.getService(
            this,
            REQ_STOP,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_noor)
            .setColor(0xFF0A4736.toInt())
            .setContentTitle("الذكر الصوتي التلقائي")
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openPi)
            .addAction(android.R.drawable.ic_btn_speak_now, "اذكر الآن", speakPi)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "إيقاف", stopPi)
            .build()
    }

    private fun releaseMediaPlayer() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private fun playMp3File(token: Int, file: File, rate: Float, onFailed: () -> Unit) {
        mainHandler.post {
            if (token != activePlayToken) return@post
            releaseMediaPlayer()
            runCatching { tts?.stop() }
            try {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(speechAudioAttributes())
                    FileInputStream(file).use { fis ->
                        setDataSource(fis.fd)
                    }
                    setOnPreparedListener { player ->
                        if (token != activePlayToken) {
                            runCatching { player.release() }
                            return@setOnPreparedListener
                        }
                        runCatching {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                player.playbackParams = PlaybackParams().setSpeed(rate.coerceIn(0.70f, 1.30f))
                            }
                        }
                        requestSpeechFocus()
                        runCatching { player.start() }
                            .onFailure { onFailed() }
                    }
                    setOnCompletionListener {
                        if (token == activePlayToken) {
                            releaseMediaPlayer()
                            abandonSpeechFocus()
                            releaseWakeLock()
                        }
                    }
                    setOnErrorListener { _, _, _ ->
                        if (token == activePlayToken) {
                            releaseMediaPlayer()
                            onFailed()
                        }
                        true
                    }
                    prepareAsync()
                }
                mediaPlayer = mp
            } catch (_: Exception) {
                onFailed()
            }
        }
    }

    private fun speakInternal(text: String) {
        val bgPrefs = BackgroundAudioPrefs(this)
        val lang = bgPrefs.voiceLanguage
        val rate = bgPrefs.voiceRate
        val reciterId = bgPrefs.voiceReciterId
        val token = ++activePlayToken
        releaseMediaPlayer()

        val matchedPhrase = VoiceDhikrCatalog.findPhraseByText(text)
        if (lang == "ar" && matchedPhrase != null && matchedPhrase.ayahFile.isNotBlank()) {
            val ayahFile = matchedPhrase.ayahFile
            val cached = VoiceDhikrAudioCache.getCachedFileOrNull(this, reciterId, ayahFile)
            if (cached != null) {
                playMp3File(token, cached, rate) {
                    speakViaStrictTts(token, text, rate, "ar")
                }
                return
            }
            Thread {
                val downloaded = VoiceDhikrAudioCache.downloadOrGetCached(applicationContext, reciterId, ayahFile)
                if (token != activePlayToken) return@Thread
                if (downloaded != null) {
                    playMp3File(token, downloaded, rate) {
                        mainHandler.post { speakViaStrictTts(token, text, rate, "ar") }
                    }
                } else {
                    mainHandler.post {
                        abandonSpeechFocus()
                        releaseWakeLock()
                    }
                }
            }.start()
            return
        }

        speakViaStrictTts(token, text, rate, lang)
    }

    private fun speakViaStrictTts(token: Int, text: String, rate: Float, lang: String) {
        if (token != activePlayToken) return
        val engine = tts
        if (engine == null) {
            if (lang != "ar") {
                pendingUtterance = text
                triedGoogleEngineFallback = false
                initTts(null)
            } else {
                abandonSpeechFocus()
                releaseWakeLock()
            }
            return
        }
        if (!isTtsReady) {
            if (lang != "ar") pendingUtterance = text
            else {
                abandonSpeechFocus()
                releaseWakeLock()
            }
            return
        }
        runCatching {
            val ok = VoiceDhikrCatalog.applyExactLocale(engine, lang)
            if (!ok && lang == "ar") {
                Log.w(TAG, "Arabic TTS unavailable; refusing English fallback")
                abandonSpeechFocus()
                releaseWakeLock()
                return
            }
            if (!ok) {
                VoiceDhikrCatalog.applyBestLocaleWithFallback(engine, lang)
            }
            requestSpeechFocus()
            engine.setSpeechRate(rate)
            val pitch = if (lang == "ar" && !VoiceDhikrCatalog.isMaleVoiceActive(engine)) 0.80f else 1.0f
            engine.setPitch(pitch)
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            val code = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, "bg_dhikr_${System.currentTimeMillis()}")
            if (code == TextToSpeech.ERROR) {
                abandonSpeechFocus()
                releaseWakeLock()
            }
        }.onFailure {
            Log.w(TAG, "TTS speak failed: ${it.message}")
            abandonSpeechFocus()
            releaseWakeLock()
        }
    }

    private fun acquireWakeLock() {
        releaseWakeLock()
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "noor:VoiceDhikrWakeLock").apply {
            setReferenceCounted(false)
            acquire(WAKE_LOCK_TIMEOUT_MS)
        }
        mainHandler.removeCallbacks(releaseWakeLockRunnable)
        mainHandler.postDelayed(releaseWakeLockRunnable, WAKE_LOCK_TIMEOUT_MS)
    }

    private fun releaseWakeLock() {
        mainHandler.removeCallbacks(releaseWakeLockRunnable)
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }
        wakeLock = null
    }

    private fun stopSelfCleanly() {
        activePlayToken++
        releaseMediaPlayer()
        abandonSpeechFocus()
        releaseWakeLock()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isTtsReady = false
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        activePlayToken++
        releaseMediaPlayer()
        abandonSpeechFocus()
        releaseWakeLock()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isTtsReady = false
        super.onDestroy()
    }

    companion object {
        private const val TAG = "VoiceDhikrService"
        const val CHANNEL_ID = "noor_voice_dhikr_fg_channel"
        const val ACTION_START_SERVICE = "com.example.action.VOICE_DHIKR_START"
        const val ACTION_SPEAK_NOW = "com.example.action.VOICE_DHIKR_SPEAK_NOW"
        const val ACTION_STOP_SERVICE = "com.example.action.VOICE_DHIKR_STOP"
        const val EXTRA_SPEAK_ON_START = "extra_speak_on_start"
        private const val NOTIFICATION_ID = 4201
        private const val REQ_OPEN = 4202
        private const val REQ_SPEAK_NOW = 4203
        private const val REQ_STOP = 4204
        private const val WAKE_LOCK_TIMEOUT_MS = 60_000L

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "خدمة الذكر الصوتي بالخلفية",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "تشغيل الأذكار الصوتية تلقائياً حتى عند قفل الشاشة"
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                    setShowBadge(false)
                }
                nm.createNotificationChannel(channel)
            }
        }
    }
}

class NoorBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val allowedActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED
        )
        if (action !in allowedActions) return

        runCatching {
            val bgPrefs = BackgroundAudioPrefs(context)
            bgPrefs.rescheduleAllFromPrefs(context)
            if (bgPrefs.voiceEnabled) {
                VoiceDhikrScheduler.scheduleNext(context, bgPrefs.voiceIntervalMinutes)
            }
        }.onFailure {
            Log.e("NoorBootReceiver", "Failed to reschedule background alarms: ${it.message}")
        }
    }
}
