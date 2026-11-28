package com.example.easylearn.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

class GermanSpeaker(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var pendingText: String? = null
    private var pendingRate: Float = 1.0f

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val res = engine.setLanguage(Locale.GERMANY)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.GERMAN)
                }
                isReady = true
                pendingText?.let { text ->
                    val rate = pendingRate
                    pendingText = null
                    speak(text, rate)
                }
            }
        }
    }

    fun speak(text: String, rate: Float = 1.0f) {
        val clean = text.trim()
        if (clean.isBlank()) return
        if (!isReady) {
            pendingText = clean
            pendingRate = rate
            return
        }
        tts?.setSpeechRate(rate)
        tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "easylearn_tts_${System.currentTimeMillis()}")
    }

    fun speakSlow(text: String) {
        speak(text, rate = 0.55f)
    }

    fun stop() {
        pendingText = null
        tts?.stop()
    }

    fun shutdown() {
        pendingText = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}

@Composable
fun rememberGermanSpeaker(): GermanSpeaker {
    val context = LocalContext.current
    val speaker = remember(context) { GermanSpeaker(context) }
    DisposableEffect(speaker) {
        onDispose { speaker.shutdown() }
    }
    return speaker
}