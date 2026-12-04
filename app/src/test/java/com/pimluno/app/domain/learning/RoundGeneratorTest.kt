package com.pimluno.app.domain.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RoundGeneratorTest {
    private val lib = ShippedContent.library()
    private val upper = lib.byKind(ItemKind.LETTER, GlyphForm.UPPER)
    private val digits = lib.byKind(ItemKind.NUMBER, GlyphForm.DIGIT)

    @Test fun targetAppearsExactlyOnce_andOptionsAreVisuallyDistinct() {
        for (prompt in listOf(PromptKind.HEAR_GLYPH, PromptKind.SEE_OBJECT)) {
            val g = RoundGenerator(upper, prompt, Random(1))
            repeat(200) {
                val r = g.next()
                assertEquals(3, r.options.size)
                assertEquals(1, r.options.count { it.key == r.target.key })
                assertEquals(3, r.options.map { it.glyph.lowercase() }.toSet().size)
            }
        }
    }

    @Test fun mixedCasePool_neverOffersAAndaTogether() {
        val both = lib.byKind(ItemKind.LETTER)
        val g = RoundGenerator(both, PromptKind.HEAR_GLYPH, Random(5))
        repeat(200) {
            val r = g.next()
            assertEquals(r.options.size, r.options.map { it.glyph.lowercase() }.toSet().size)
        }
    }

    @Test fun quantityRounds_neverUseZero() {
        val g = RoundGenerator(digits, PromptKind.SEE_QUANTITY, Random(2))
        repeat(200) { assertTrue((g.next().target.value ?: 0) >= 1) }
    }

    @Test fun objectRounds_onlyTargetLettersWithPictures() {
        val g = RoundGenerator(upper, PromptKind.SEE_OBJECT, Random(3))
        repeat(100) {
            val t = g.next().target
            assertEquals(ItemKind.LETTER, t.kind)
            assertTrue(t.words.isNotEmpty())
        }
    }

    @Test fun sameTargetNeverTwiceInARow() {
        val g = RoundGenerator(upper, PromptKind.HEAR_GLYPH, Random(4))
        var last = g.next().target.key
        repeat(200) {
            val now = g.next().target.key
            assertNotEquals(last, now)
            last = now
        }
    }

    @Test fun tooSmallPool_cannotPlay() {
        val one = listOf(upper.first())
        assertFalse(RoundGenerator(one, PromptKind.HEAR_GLYPH, Random(0)).canPlay)
        assertFalse(RoundGenerator(emptyList(), PromptKind.HEAR_GLYPH, Random(0)).canPlay)
    }
}
