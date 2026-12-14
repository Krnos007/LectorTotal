package com.lectortotal.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

/**
 * TTS manager that prefers VoxSherpa (com.codebysonu.voxsherpa) if installed
 * as a system TTS engine, otherwise falls back to the default Android TTS.
 * Everything runs fully offline.
 */
class TtsManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isReady = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _engineName = MutableStateFlow<String?>(null)
    val engineName: StateFlow<String?> = _engineName.asStateFlow()

    private var onComplete: (() -> Unit)? = null

    init {
        // Prefer VoxSherpa package if available
        val preferredEngine = "com.codebysonu.voxsherpa"
        val engines = TextToSpeech(context, null).engines.map { it.name }
        // Temporary instance just to list engines; we create the real one below

        val engineToUse = if (engines.any { it.contains("voxsherpa", ignoreCase = true) || it == preferredEngine }) {
            preferredEngine
        } else {
            null // system default
        }

        tts = if (engineToUse != null) {
            TextToSpeech(context, this, engineToUse)
        } else {
            TextToSpeech(context, this)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            tts?.language = Locale("es", "ES")
            _engineName.value = tts?.defaultEngine

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                    onComplete?.invoke()
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                }
            })
        }
    }

    fun speak(text: String, onDone: (() -> Unit)? = null) {
        if (!isReady || text.isBlank()) return
        onComplete = onDone
        val id = UUID.randomUUID().toString()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun setLanguage(locale: Locale) {
        tts?.language = locale
    }

    fun setSpeechRate(rate: Float) {
        tts?.setSpeechRate(rate.coerceIn(0.5f, 2.0f))
    }

    fun setPitch(pitch: Float) {
        tts?.setPitch(pitch.coerceIn(0.5f, 2.0f))
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
