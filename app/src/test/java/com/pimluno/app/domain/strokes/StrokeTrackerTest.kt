package com.pimluno.app.domain.strokes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import kotlin.random.Random
import org.junit.Test

class StrokeTrackerTest {

    private fun tracker(d: Difficulty) = StrokeTracker(verticalGuide, d)

    @Test fun perfectTrace_completesAndMasters_onEveryDifficulty() {
        for (d in Difficulty.entries) {
            val t = tracker(d)
            t.drag(line(Pt(0.5f, 0.15f), Pt(0.5f, 0.85f)))
            val r = t.result()
            assertTrue("completed $d", r.completed)
            assertTrue("mastered $d", r.mastered)
        }
    }

    @Test fun driftingFromLine_completesButIsNotMastered_onHard() {
        val t = tracker(Difficulty.HARD)
        t.drag(line(Pt(0.55f, 0.15f), Pt(0.55f, 0.85f))) // 0.05 fuera: dentro de la tolerancia, no del dominio
        val r = t.result()
        assertTrue(r.completed)
        assertFalse(r.mastered)
    }

    @Test fun sameDrift_isMastered_onEasy() {
        val t = tracker(Difficulty.EASY)
        t.drag(line(Pt(0.55f, 0.15f), Pt(0.55f, 0.85f)))
        assertTrue(t.result().mastered)
    }

    @Test fun reversedDirection_doesNotComplete() {
        val t = tracker(Difficulty.EASY)
        t.drag(line(Pt(0.5f, 0.85f), Pt(0.5f, 0.15f)))
        assertFalse(t.completed)
        assertTrue(t.coveredFraction <= 0.25f)
    }

    @Test fun scribbleAroundStart_doesNotComplete() {
        val t = tracker(Difficulty.EASY)
        val pts = mutableListOf<Pt>()
        repeat(20) {
            pts += line(Pt(0.45f, 0.15f), Pt(0.55f, 0.25f), 0.03f)
            pts += line(Pt(0.55f, 0.25f), Pt(0.45f, 0.15f), 0.03f)
        }
        t.drag(pts)
        assertFalse(t.completed)
        assertTrue(t.coveredFraction <= 0.25f)
    }

    @Test fun backAndForthAlongPath_finishesButIsNotMastered() {
        val t = tracker(Difficulty.EASY)
        val pts = line(Pt(0.5f, yAt(0f)), Pt(0.5f, yAt(0.5f))) +
            line(Pt(0.5f, yAt(0.5f)), Pt(0.5f, yAt(0.2f))) +
            line(Pt(0.5f, yAt(0.2f)), Pt(0.5f, yAt(0.7f))) +
            line(Pt(0.5f, yAt(0.7f)), Pt(0.5f, yAt(0.3f))) +
            line(Pt(0.5f, yAt(0.3f)), Pt(0.5f, yAt(1f)))
        t.drag(pts)
        val r = t.result()
        assertTrue(r.completed)
        assertFalse(r.mastered)
        assertTrue(r.direction < 0.8f)
        assertTrue(r.efficiency < 0.5f)
    }

    @Test fun crossingScribble_isNeverMastered() {
        val t = tracker(Difficulty.EASY)
        val pts = mutableListOf<Pt>()
        for (k in 0 until 14) {
            val y0 = 0.15f + 0.05f * k
            pts += Pt(0.25f, y0)
            pts += Pt(0.75f, y0 + 0.025f)
        }
        t.drag(pts)
        assertFalse(t.result().mastered)
    }

    @Test fun randomScribble_isNeverMastered() {
        val rnd = Random(7)
        val t = tracker(Difficulty.EASY)
        t.drag((0 until 300).map { Pt(rnd.nextFloat(), rnd.nextFloat()) })
        assertFalse(t.result().mastered)
    }

    @Test fun liftingFinger_keepsProgressAndAllowsContinuation() {
        val t = tracker(Difficulty.HARD)
        t.drag(line(Pt(0.5f, 0.15f), Pt(0.5f, 0.5f)))
        assertFalse(t.completed)
        assertTrue(t.coveredFraction >= 0.4f)
        assertTrue(t.contiguous >= 0.5f)

        t.drag(line(Pt(0.5f, 0.5f), Pt(0.5f, 0.85f)))
        val r = t.result()
        assertTrue(r.completed)
        assertEquals(2, r.gestures)
        assertTrue(r.mastered) // 2 gestos permitidos en el nivel dificil
    }

    @Test fun tooManyLifts_preventMasteryOnHard_butNotCompletion() {
        val t = tracker(Difficulty.HARD)
        t.drag(line(Pt(0.5f, 0.15f), Pt(0.5f, 0.4f)))
        t.drag(line(Pt(0.5f, 0.4f), Pt(0.5f, 0.7f)))
        t.drag(line(Pt(0.5f, 0.7f), Pt(0.5f, 0.85f)))
        val r = t.result()
        assertTrue(r.completed)
        assertFalse(r.mastered)
        assertEquals(3, r.gestures)
    }

    @Test fun wanderingOffPath_neverRemovesProgress() {
        val t = tracker(Difficulty.EASY)
        val pts = line(Pt(0.5f, 0.15f), Pt(0.5f, 0.5f)) +
            line(Pt(0.5f, 0.5f), Pt(0.9f, 0.5f)).drop(1) +
            line(Pt(0.9f, 0.5f), Pt(0.5f, 0.5f)).drop(1) +
            line(Pt(0.5f, 0.5f), Pt(0.5f, 0.85f)).drop(1)
        t.drag(pts)
        val r = t.result()
        assertTrue(r.completed)
        assertFalse(r.mastered) // salirse resta fluidez, no progreso
    }

    @Test fun fastFinger_twoSamplesOnly_stillWorks() {
        val t = tracker(Difficulty.EASY)
        t.down(Pt(0.5f, 0.15f))
        t.move(Pt(0.5f, 0.85f)) // un solo salto enorme: se densifica
        t.up()
        assertTrue(t.completed)
    }

    @Test fun movingAwayFromStart_triggersHintOnly() {
        val t = tracker(Difficulty.EASY)
        t.drag(line(Pt(0.9f, 0.9f), Pt(0.9f, 0.1f)))
        assertTrue(t.needsHint)
        assertFalse(t.started)
    }

    @Test fun difficulty_orderingIsProgressive() {
        assertTrue(Difficulty.EASY.tolerance > Difficulty.MEDIUM.tolerance)
        assertTrue(Difficulty.MEDIUM.tolerance > Difficulty.HARD.tolerance)
        assertTrue(Difficulty.EASY.startRadius > Difficulty.HARD.startRadius)
        assertEquals(Difficulty.EASY, Difficulty.fromName("nonsense"))
        assertEquals(Difficulty.HARD, Difficulty.fromName("HARD"))
    }
}
