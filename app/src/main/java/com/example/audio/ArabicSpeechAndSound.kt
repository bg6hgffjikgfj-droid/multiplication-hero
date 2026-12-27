package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class ArabicSpeechAndSound(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var arabicAvailable = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale("ar"))
                arabicAvailable = res != TextToSpeech.LANG_MISSING_DATA &&
                    res != TextToSpeech.LANG_NOT_SUPPORTED
                tts?.setSpeechRate(0.95f)
                ttsReady = true
            }
        }
    }

    fun speakArabic(text: String, enabled: Boolean) {
        if (!enabled) return
        if (ttsReady && arabicAvailable) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "math_hero_${System.currentTimeMillis()}")
        }
    }

    fun speakMultiplication(a: Int, b: Int, enabled: Boolean) {
        if (!enabled) return
        val phrase = arabicMultiplicationPhrase(a, b)
        speakArabic(phrase, true)
    }

    fun playCorrectChime(enabled: Boolean, isGolden: Boolean = false) {
        if (!enabled) return
        scope.launch {
            val notes = if (isGolden) {
                doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
            } else {
                doubleArrayOf(523.25, 659.25, 783.99)
            }
            playNotes(notes, durationMsPerNote = 85)
        }
    }

    fun playBalloonPop(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playNotes(doubleArrayOf(720.0, 980.0), durationMsPerNote = 60)
        }
    }

    fun playWrongTone(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playNotes(doubleArrayOf(310.0, 230.0), durationMsPerNote = 110)
        }
    }

    fun playVictoryFanfare(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playNotes(doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51), durationMsPerNote = 105)
        }
    }

    private fun playNotes(frequencies: DoubleArray, durationMsPerNote: Int) {
        try {
            val sampleRate = 22050
            val samplesPerNote = (sampleRate * durationMsPerNote) / 1000
            val totalSamples = samplesPerNote * frequencies.size
            val buffer = ShortArray(totalSamples)

            frequencies.forEachIndexed { noteIdx, freq ->
                val offset = noteIdx * samplesPerNote
                for (i in 0 until samplesPerNote) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-5.0 * i / samplesPerNote)
                    val sample = sin(2.0 * PI * freq * t) * env * 0.35
                    buffer[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep((durationMsPerNote * frequencies.size + 60).toLong())
            track.stop()
            track.release()
        } catch (_: Exception) {
            // AudioTrack may be unavailable in Robolectric or headless environments
        }
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
    }

    companion object {
        private val ones = mapOf(
            0 to "صفر",
            1 to "واحد",
            2 to "اثنان",
            3 to "ثلاثة",
            4 to "أربعة",
            5 to "خمسة",
            6 to "ستة",
            7 to "سبعة",
            8 to "ثمانية",
            9 to "تسعة",
            10 to "عشرة",
            11 to "أحد عشر",
            12 to "اثنا عشر",
            13 to "ثلاثة عشر",
            14 to "أربعة عشر",
            15 to "خمسة عشر",
            16 to "ستة عشر",
            17 to "سبعة عشر",
            18 to "ثمانية عشر",
            19 to "تسعة عشر"
        )

        private val tens = mapOf(
            20 to "عشرين",
            30 to "ثلاثين",
            40 to "أربعين",
            50 to "خمسين",
            60 to "ستين",
            70 to "سبعين",
            80 to "ثمانين",
            90 to "تسعين"
        )

        fun numberToArabicWords(n: Int): String {
            if (n in 0..19) return ones[n] ?: n.toString()
            if (n in 20..99) {
                val t = (n / 10) * 10
                val u = n % 10
                val tWord = tens[t] ?: ""
                return if (u == 0) tWord else "${ones[u]} و$tWord"
            }
            if (n == 100) return "مئة"
            if (n in 101..144) {
                val rem = n - 100
                return "مئة و${numberToArabicWords(rem)}"
            }
            return n.toString()
        }

        fun arabicMultiplicationPhrase(a: Int, b: Int): String {
            val product = a * b
            return "${numberToArabicWords(a)} في ${numberToArabicWords(b)} يساوي ${numberToArabicWords(product)}"
        }
    }
}
