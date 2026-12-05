package com.pimluno.app.domain.games

import com.pimluno.app.domain.learning.GlyphForm
import com.pimluno.app.domain.learning.ShippedContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GamePlannerTest {
    private val lib = ShippedContent.library()

    private fun plans(seed: Int) = GamePlanner(lib, Random(seed))

    private fun checkInvariants(rounds: List<GameRound>) {
        for (r in rounds) {
            assertEquals(3, r.options.size)
            assertEquals("la respuesta aparece exactamente una vez", 1, r.options.count { it.key == r.answer.key })
            assertEquals("opciones distintas", 3, r.options.map { it.key }.toSet().size)
        }
        for ((a, b) in rounds.zipWithNext()) assertNotEquals(a.answer.key, b.answer.key)
    }

    @Test fun caterpillar_hasSixValidRounds_withVariety() {
        for (seed in 1..100) {
            val rounds = plans(seed).caterpillar()
            assertEquals(6, rounds.size)
            checkInvariants(rounds)
            assertTrue("variedad de ejercicios", rounds.map { it::class }.toSet().size >= 2)
        }
    }

    @Test fun rocket_hasFiveValidRounds_withCaseMatching() {
        for (seed in 1..100) {
            val rounds = plans(seed).rocket()
            assertEquals(5, rounds.size)
            checkInvariants(rounds)
            assertTrue(rounds.count { it is GameRound.CaseMatch } >= 2)
        }
    }

    @Test fun nextNumber_isTheTrueSuccessor_andOptionsNeverRepeatShownNumbers() {
        var seen = 0
        for (seed in 1..200) for (r in plans(seed).caterpillar().filterIsInstance<GameRound.NextNumber>()) {
            seen++
            val a = r.shown[0].value!!
            val b = r.shown[1].value!!
            assertEquals(a + 1, b)
            assertEquals(b + 1, r.answer.value)
            assertTrue(r.options.none { it.value == a || it.value == b })
        }
        assertTrue("debe aparecer en las partidas", seen > 0)
    }

    @Test fun caseMatch_answerIsTheSameLetterInTheOtherCase() {
        var seen = 0
        for (seed in 1..200) for (r in plans(seed).rocket().filterIsInstance<GameRound.CaseMatch>()) {
            seen++
            assertEquals(r.target.glyph.lowercase(), r.answer.glyph.lowercase())
            assertNotEquals(r.target.form, r.answer.form)
            assertTrue(r.options.all { it.form == r.answer.form })
            assertEquals(1, r.options.count { it.glyph.lowercase() == r.target.glyph.lowercase() })
        }
        assertTrue(seen > 0)
    }

    @Test fun emptyContent_givesEmptyPlan_notACrash() {
        val empty = com.pimluno.app.domain.learning.ContentLibrary(emptyList())
        assertTrue(GamePlanner(empty, Random(1)).caterpillar().isEmpty())
        assertTrue(GamePlanner(empty, Random(1)).rocket().isEmpty())
    }

    @Test fun quantityRounds_neverAskForZero() {
        for (seed in 1..100) for (r in plans(seed).caterpillar().filterIsInstance<GameRound.Recognition>()) {
            if (r.answer.kind == com.pimluno.app.domain.learning.ItemKind.NUMBER &&
                r.round.prompt == com.pimluno.app.domain.learning.PromptKind.SEE_QUANTITY
            ) assertTrue((r.answer.value ?: 0) >= 1)
        }
        assertFalse(lib.byKind(com.pimluno.app.domain.learning.ItemKind.LETTER, GlyphForm.UPPER).isEmpty())
    }
}
