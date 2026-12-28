package com.jarvis.mobile

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.app.NotificationCompat

/**
 * Beta wake-word loop. Uses Android's on-device recognizer when available.
 * It does not upload audio intentionally: the service refuses cloud-only
 * recognition so the wake phrase remains local.
 */
class WakeWordService : Service() {
    private var recognizer: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var active = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        startForeground(NOTIFICATION_ID, notification())
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            !SpeechRecognizer.isOnDeviceRecognitionAvailable(this)) {
            sendBroadcast(Intent(ACTION_STATUS).setPackage(packageName).putExtra(EXTRA_STATUS, "RECONHECIMENTO OFFLINE CONTÍNUO NÃO DISPONÍVEL NESTE ANDROID"))
            stopSelf()
            return START_NOT_STICKY
        }
        if (!active) {
            active = true
            startRecognizer()
        }
        return START_STICKY
    }

    private fun startRecognizer() {
        if (!active) return
        try {
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(this).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: android.os.Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
                    override fun onPartialResults(partialResults: android.os.Bundle?) {}
                    override fun onResults(results: android.os.Bundle?) {
                        val phrases = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                        val match = phrases.firstOrNull { WAKE_REGEX.containsMatchIn(it) }
                        if (match != null) {
                            val command = match.replace(WAKE_REGEX, "").trim(' ', ',', '.', '!', '?')
                            sendBroadcast(Intent(ACTION_WAKE).setPackage(packageName).putExtra(EXTRA_PHRASE, command))
                            stopSelf()
                        } else {
                            handler.postDelayed({ startRecognizer() }, 250)
                        }
                    }
                    override fun onError(error: Int) {
                        if (active) handler.postDelayed({ startRecognizer() }, 500)
                    }
                })
                val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "pt-BR")
                    putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 4)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                }
                startListening(speechIntent)
            }
        } catch (_: Exception) {
            handler.postDelayed({ if (active) startRecognizer() }, 1000)
        }
    }

    private fun notification(): Notification {
        val stopIntent = PendingIntent.getService(
            this, 41, Intent(this, WakeWordService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("JARVIS está escutando")
            .setContentText("Detecção local da palavra JARVIS ativada")
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "Desativar", stopIntent)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Ativação por voz", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        active = false
        handler.removeCallbacksAndMessages(null)
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
        super.onDestroy()
    }

    companion object {
        const val ACTION_WAKE = "com.jarvis.mobile.WAKE_DETECTED"
        const val ACTION_STATUS = "com.jarvis.mobile.WAKE_STATUS"
        const val EXTRA_PHRASE = "phrase"
        const val EXTRA_STATUS = "status"
        const val ACTION_STOP = "com.jarvis.mobile.STOP_WAKE"
        private const val CHANNEL_ID = "jarvis_wake_word"
        private const val NOTIFICATION_ID = 7401
        private val WAKE_REGEX = Regex("\\b(jarvis|jervis|járvis|gervis|jarves|geres)\\b", RegexOption.IGNORE_CASE)
    }
}
