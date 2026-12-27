package com.example.core

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

enum class AssistantVoiceStyle(
    val label: String,
    val subtitle: String,
    val pitch: Float,
    val rateMultiplier: Float
) {
    WARM_EXECUTIVE("Warm Executive", "Balanced, composed & boardroom-ready", 1.00f, 1.00f),
    CRISP_BRIEFING("Crisp Briefing", "Fast, direct & high-clarity delivery", 1.05f, 1.15f),
    CALM_COMPANION("Calm Companion", "Gentle, thoughtful & unhurried pace", 0.94f, 0.90f),
    ENERGETIC_COACH("Energetic Coach", "Upbeat, motivating & high-tempo", 1.12f, 1.10f),
    DEEP_STUDIO("Deep Studio", "Rich, authoritative low-register narration", 0.84f, 0.94f)
}

class VoiceHelper(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var ready = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val res = tts?.setLanguage(Locale("en", "IN")); if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) { tts?.language = Locale.US }
            ready = true
        }
    }

    fun speak(
        text: String,
        rate: Float = 1.0f,
        voiceStyle: AssistantVoiceStyle = AssistantVoiceStyle.WARM_EXECUTIVE,
        agentNumber: Int = 9
    ) {
        // Use the chosen language when the phone has a voice for it.
        tts?.let {
            val wanted = Locale.forLanguageTag(AppLanguages.tag)
            if (it.isLanguageAvailable(wanted) >= TextToSpeech.LANG_AVAILABLE) it.language = wanted
        }
        if (!ready || text.isBlank()) return
        val effectivePitch = if (agentNumber == 9) {
            voiceStyle.pitch
        } else {
            when (agentNumber) {
                1 -> 0.90f // CEO Agent — authoritative
                2 -> 1.02f // Research Agent — analytical
                3 -> 0.96f // Math Agent — measured
                4 -> 1.04f // Coding Agent — crisp
                5 -> 1.06f // Exam Agent — clear tutor
                6 -> 0.95f // Analyst Agent — steady
                7 -> 1.10f // Creative Agent — expressive
                8 -> 0.88f // Security Agent — firm
                else -> voiceStyle.pitch
            }
        }
        val effectiveRate = (rate * if (agentNumber == 9) voiceStyle.rateMultiplier else 1.0f)
            .coerceIn(0.6f, 1.8f)

        tts?.setPitch(effectivePitch.coerceIn(0.7f, 1.4f))
        tts?.setSpeechRate(effectiveRate)
        val clean = text.replace(Regex("[*#`_]"), "").take(1200)
        tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "deepfind_tts")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
