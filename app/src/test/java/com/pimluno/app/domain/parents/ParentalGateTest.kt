package com.pimluno.app.domain.parents

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ParentalGateTest {
    @Test fun challenges_areTwoDigitAdditionsWithCarry() {
        for (seed in 1..300) {
            val c = ParentalGate(Random(seed)).challenge
            assertTrue(c.a in 23..78 && c.b in 23..78)
            assertTrue("con llevada", c.a % 10 + c.b % 10 >= 10)
            assertTrue("no trivial para un nino", c.answer >= 46)
        }
    }

    @Test fun correctAnswer_opens() {
        val g = ParentalGate(Random(1))
        assertEquals(GateResult.CORRECT, g.submit(g.challenge.answer.toString()))
        assertEquals(0, g.attempts)
    }

    @Test fun whitespace_isTolerated() {
        val g = ParentalGate(Random(2))
        assertEquals(GateResult.CORRECT, g.submit("  ${g.challenge.answer} "))
    }

    @Test fun wrongAnswer_changesTheQuestion() {
        val g = ParentalGate(Random(3))
        val before = g.challenge
        assertEquals(GateResult.WRONG, g.submit("0"))
        assertNotEquals(before, g.challenge)
        assertEquals(1, g.attempts)
    }

    @Test fun nonNumericOrEmpty_countsAsWrong() {
        val g = ParentalGate(Random(4))
        assertEquals(GateResult.WRONG, g.submit(""))
        assertEquals(GateResult.WRONG, g.submit("abc"))
    }

    @Test fun threeWrongAnswers_lockTheGate_evenIfTheNextIsRight() {
        val g = ParentalGate(Random(5))
        assertEquals(GateResult.WRONG, g.submit("1"))
        assertEquals(GateResult.WRONG, g.submit("2"))
        assertEquals(GateResult.LOCKED, g.submit("3"))
        assertEquals(GateResult.LOCKED, g.submit(g.challenge.answer.toString()))
    }

    @Test fun guessingRandomly_rarelyWorks() {
        // un nino tecleando al azar 1-3 cifras acierta muy rara vez en 3 intentos
        var opened = 0
        for (seed in 1..500) {
            val g = ParentalGate(Random(seed))
            val rnd = Random(seed + 1000)
            repeat(3) { if (g.submit(rnd.nextInt(0, 200).toString()) == GateResult.CORRECT) opened++ }
        }
        assertTrue("abrio $opened veces", opened < 30)
    }
}
