package com.pimluno.app.domain.strokes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TraceSessionTest {

    @Test fun initialFeedback_isStart() {
        assertEquals(Feedback.START, TraceSession(Shapes.vertical(), Difficulty.EASY).feedback)
    }

    @Test fun multiStroke_advancesThenFinishes() {
        val cross = Shapes.cross()
        val s = TraceSession(cross, Difficulty.EASY)
        s.drag(perfectPoints(cross[0]))
        assertEquals(Feedback.STROKE_DONE, s.feedback)
        assertFalse(s.finished)
        assertEquals(1, s.index)

        s.drag(perfectPoints(cross[1]))
        assertTrue(s.finished)
        assertEquals(Feedback.DONE_MASTERED, s.feedback)
        assertEquals(SessionResult(completed = true, mastered = true), s.outcome)
    }

    @Test fun finishingWithoutMastery_isStillPositive() {
        val s = TraceSession(Shapes.vertical(), Difficulty.HARD)
        s.drag(line(Pt(0.55f, 0.15f), Pt(0.55f, 0.85f)))
        assertTrue(s.finished)
        assertEquals(Feedback.DONE_COMPLETED, s.feedback)
        assertEquals(SessionResult(completed = true, mastered = false), s.outcome)
    }

    @Test fun liftingMidStroke_suggestsContinuing() {
        val s = TraceSession(Shapes.vertical(), Difficulty.EASY)
        s.drag(line(Pt(0.5f, 0.15f), Pt(0.5f, 0.45f)))
        assertFalse(s.finished)
        assertEquals(Feedback.CONTINUE, s.feedback)
    }

    @Test fun duringStroke_feedbackProgressesToAlmost() {
        val s = TraceSession(Shapes.vertical(), Difficulty.HARD)
        s.down(Pt(0.5f, 0.15f))
        s.move(Pt(0.5f, 0.4f))
        assertEquals(Feedback.PROGRESS, s.feedback)
        s.move(Pt(0.5f, 0.75f))
        assertEquals(Feedback.ALMOST, s.feedback)
    }

    @Test fun touchingFarFromStart_offersHint_neverBlocks() {
        val s = TraceSession(Shapes.vertical(), Difficulty.EASY)
        s.drag(line(Pt(0.9f, 0.9f), Pt(0.9f, 0.1f)))
        assertEquals(Feedback.HINT, s.feedback)
        assertFalse(s.finished)
        // Despues de la ayuda el nino puede hacerlo bien y terminar.
        s.drag(line(Pt(0.5f, 0.15f), Pt(0.5f, 0.85f)))
        assertTrue(s.finished)
    }

    @Test fun finishedSession_ignoresFurtherInput() {
        val s = TraceSession(Shapes.vertical(), Difficulty.EASY)
        s.drag(perfectPoints(Shapes.vertical()[0]))
        val outcome = s.outcome
        assertNotNull(outcome)
        s.drag(line(Pt(0.1f, 0.1f), Pt(0.9f, 0.9f)))
        assertEquals(outcome, s.outcome)
    }
}
