package com.pimluno.app.domain.sound

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Sonidos positivos generados en codigo (sin archivos de audio, 100% offline).
 * Diseno suave a proposito: volumen maximo 30 %, ataque y caida graduales (sin chasquidos),
 * notas de escala mayor en registro medio. No existe ningun sonido de error.
 */
object ToneSynth {
    const val SAMPLE_RATE = 22050
    const val MAX_AMPLITUDE = 0.30f

    data class Note(val freq: Float, val ms: Int)

    val TAP = listOf(Note(587.33f, 140))
    val CORRECT = listOf(Note(523.25f, 150), Note(659.25f, 220))
    val STAR = listOf(Note(783.99f, 300))
    val JOURNEY = listOf(Note(523.25f, 160), Note(659.25f, 160), Note(783.99f, 160), Note(1046.5f, 420))

    fun durationMs(notes: List<Note>): Int = notes.sumOf { it.ms }

    fun render(notes: List<Note>): ShortArray {
        val total = notes.sumOf { it.ms * SAMPLE_RATE / 1000 }
        val out = ShortArray(total)
        var pos = 0
        for (n in notes) {
            val count = n.ms * SAMPLE_RATE / 1000
            for (i in 0 until count) {
                val t = i / SAMPLE_RATE.toFloat()
                val attack = min(1f, i / (0.01f * SAMPLE_RATE))
                val release = min(1f, (count - i) / (0.03f * SAMPLE_RATE))
                val decay = exp(-3f * i / count)
                val envelope = attack * release * decay
                val v = sin(2.0 * PI * n.freq * t) + 0.25 * sin(4.0 * PI * n.freq * t)
                out[pos + i] = (v / 1.25 * envelope * MAX_AMPLITUDE * Short.MAX_VALUE).toInt().toShort()
            }
            pos += count
        }
        return out
    }
}
