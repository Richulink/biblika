package com.example.biblikalearn.ui.study

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import java.util.Locale

class TTSHelper(
    private val context: Context,
    private val btnPlay: ImageButton,
    private val btnPause: ImageButton,
    private val contentView: TextView

) {

    private var tts: TextToSpeech? = null
    private var isSpeaking = false

    init {
        initTTS()
        setupButtons()
    }

    private fun initTTS() {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale("es", "AR"))
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e("TTS", "Idioma no soportado o faltan datos")
                } else {
                    Log.d("TTS", "Inicialización correcta")
                }
            } else {
                Log.e("TTS", "Error al inicializar TTS")
            }
        }

        // Listener para depuración
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                Log.d("TTS", "Comenzó a hablar: $utteranceId")
            }

            override fun onDone(utteranceId: String?) {
                Log.d("TTS", "Terminó de hablar: $utteranceId")
                isSpeaking = false
                updateButtons()
            }

            override fun onError(utteranceId: String?) {
                Log.e("TTS", "Error al reproducir: $utteranceId")
                isSpeaking = false
                updateButtons()
            }
        })
    }

    private fun setupButtons() {
        btnPlay.setOnClickListener {
            if (!isSpeaking) {
                val text = contentView.text.toString()
                Log.d("TTS", "Texto a reproducir: $text")
                speakChunks(text)
                isSpeaking = true
                updateButtons()
            }
        }

        btnPause.setOnClickListener {
            if (isSpeaking) {
                Log.d("TTS", "Se detuvo la reproducción")
                tts?.stop()
                isSpeaking = false
                updateButtons()
            }
        }
    }

    private fun updateButtons() {
        if (isSpeaking) {
            btnPlay.visibility = View.GONE
            btnPause.visibility = View.VISIBLE
        } else {
            btnPause.visibility = View.GONE
            btnPlay.visibility = View.VISIBLE
        }
    }

    // Divide textos largos en fragmentos para evitar errores
    private fun speakChunks(text: String) {
        if (text.isBlank()) {
            Log.e("TTS", "Texto vacío, no se reproduce")
            return
        }

        val chunks = text.chunked(4000) // límite aproximado
        for (chunk in chunks) {
            val utteranceId = System.currentTimeMillis().toString()
            Log.d("TTS", "Reproduciendo chunk: $chunk")
            tts?.speak(chunk, TextToSpeech.QUEUE_ADD, null, utteranceId)
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}