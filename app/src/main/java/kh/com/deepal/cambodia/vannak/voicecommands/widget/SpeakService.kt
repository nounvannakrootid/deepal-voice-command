package kh.com.deepal.cambodia.vannak.voicecommands.widget

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Minimal headless service that gives a short haptic tap, then speaks one
 * phrase and stops itself. Both the home-screen widget's cards and the
 * Quick Settings tile start this (each tap = one fire-and-forget
 * startService call) rather than hosting a TextToSpeech instance (or
 * calling Compose's haptic APIs, which aren't available outside a
 * composition) themselves.
 */
class SpeakService : Service() {

    private var tts: TextToSpeech? = null
    private val safetyHandler = Handler(Looper.getMainLooper())
    private val safetyStop = Runnable { stopSelf() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val text = intent?.getStringExtra(EXTRA_TEXT)
        if (text.isNullOrBlank()) {
            stopSelf()
            return START_NOT_STICKY
        }

        vibrateTap()

        // Safety net: never let this service linger (e.g. if the TTS engine
        // never calls back) for more than a few seconds.
        safetyHandler.postDelayed(safetyStop, 6000)

        tts = TextToSpeech(this) { status ->
            val engine = tts
            if (status == TextToSpeech.SUCCESS && engine != null) {
                engine.setLanguage(Locale.CHINESE)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        safetyHandler.removeCallbacks(safetyStop)
                        stopSelf()
                    }
                    @Deprecated("Deprecated in Java, still the only override available pre-API 21")
                    override fun onError(utteranceId: String?) {
                        safetyHandler.removeCallbacks(safetyStop)
                        stopSelf()
                    }
                })
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "DEEPAL_WIDGET_TTS")
            } else {
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    /** A short, real device vibration - the widget/tile equivalent of the app's Compose haptic feedback. */
    private fun vibrateTap() {
        val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(25)
        }
    }

    override fun onDestroy() {
        safetyHandler.removeCallbacks(safetyStop)
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_TEXT = "extra_text"
    }
}
