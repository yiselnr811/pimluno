package com.pimluno.app.domain.strokes

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Los trazos cortos (p. ej. el punto de la "i") exigen paso de densificacion adaptativo. */
class ShortStrokeTest {
    private val tick = GuidePath(listOf(Pt(0.5f, 0.13f), Pt(0.5f, 0.33f)))

    @Test fun shortStroke_perfectTrace_isMasteredOnAllDifficulties() {
        for (d in Difficulty.entries) {
            val t = StrokeTracker(tick, d)
            t.drag(perfectPoints(tick))
            assertTrue("completed $d", t.completed)
            assertTrue("mastered $d", t.result().mastered)
        }
    }

    @Test fun shortStroke_fastFinger_twoSamples_completes() {
        val t = StrokeTracker(tick, Difficulty.EASY)
        t.down(Pt(0.5f, 0.13f))
        t.move(Pt(0.5f, 0.33f))
        t.up()
        assertTrue(t.completed)
    }

    @Test fun shortStroke_reversed_doesNotComplete() {
        for (d in Difficulty.entries) {
            val t = StrokeTracker(tick, d)
            t.drag(perfectPoints(tick).reversed())
            assertFalse("reversed $d", t.completed)
        }
    }
}
