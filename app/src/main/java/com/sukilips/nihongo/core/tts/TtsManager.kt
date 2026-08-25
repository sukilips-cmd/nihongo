package com.sukilips.nihongo.core.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class TtsManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var pendingRate = 0.85f

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val r = engine.setLanguage(Locale.JAPANESE)
                ready = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
                engine.setSpeechRate(pendingRate)
            }
        }
    }

    val isReady get() = ready

    fun setRate(rate: Float) {
        pendingRate = rate
        if (ready) tts?.setSpeechRate(rate)
    }

    fun speak(text: String) {
        if (!ready || text.isBlank()) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nihongo-${System.currentTimeMillis()}")
    }

    fun shutdown() { tts?.shutdown(); tts = null }
}
