package com.pimluno.app.domain.sound

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ToneSynthTest {
    private val all = mapOf(
        "tap" to ToneSynth.TAP,
        "correct" to ToneSynth.CORRECT,
        "star" to ToneSynth.STAR,
        "journey" to ToneSynth.JOURNEY,
    )

    @Test fun volumeIsCappedSoft() {
        val cap = (ToneSynth.MAX_AMPLITUDE * Short.MAX_VALUE).toInt() + 1
        for ((name, notes) in all) {
            val peak = ToneSynth.render(notes).maxOf { abs(it.toInt()) }
            assertTrue("$name peak=$peak", peak in 1..cap)
        }
        assertTrue(ToneSynth.MAX_AMPLITUDE <= 0.30f)
    }

    @Test fun noClicks_soundStartsAndEndsAtSilence() {
        for ((name, notes) in all) {
            val pcm = ToneSynth.render(notes)
            assertTrue("$name inicio", abs(pcm.first().toInt()) < 300)
            assertTrue("$name final", abs(pcm.last().toInt()) < 300)
        }
    }

    @Test fun lengthMatchesDuration_andIsShort() {
        for ((name, notes) in all) {
            val pcm = ToneSynth.render(notes)
            val ms = ToneSynth.durationMs(notes)
            assertEquals(name, ms * ToneSynth.SAMPLE_RATE / 1000.0, pcm.size.toDouble(), notes.size.toDouble())
            assertTrue("$name no debe ser largo", ms <= 1000)
        }
    }

    @Test fun pitchesStayInAGentleRegister() {
        for (notes in all.values) for (n in notes) assertTrue(n.freq in 400f..1200f)
    }
}
