package com.pimluno.app.domain.progress

import com.pimluno.app.domain.learning.ShippedContent
import com.pimluno.app.domain.rewards.RewardState
import com.pimluno.app.domain.strokes.Difficulty
import com.pimluno.app.domain.strokes.ExerciseProgress
import com.pimluno.app.domain.strokes.ProgressCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressAnalyzerTest {
    private val lib = ShippedContent.library()
    private val rewards = RewardState()

    private fun key(id: String, d: Difficulty = Difficulty.EASY) = ProgressCodec.key(id, d)
    private fun report(vararg e: Pair<String, ExerciseProgress>) =
        ProgressAnalyzer.analyze(lib, mapOf(*e), rewards)
    private fun status(r: ProgressReport, id: String) = r.items.first { it.item.key == id }.status

    @Test fun emptyProgress_everythingNotStarted() {
        val r = report()
        assertEquals(30, r.items.size)
        assertTrue(r.items.all { it.status == Mastery.NOT_STARTED })
        assertTrue(r.skills.values.all { it == 0 })
        assertTrue(r.needsPractice.isEmpty())
        assertEquals(10, r.groups.getValue(ProgressGroup.LETTERS_UPPER).total)
        assertEquals(10, r.groups.getValue(ProgressGroup.LETTERS_LOWER).total)
        assertEquals(10, r.groups.getValue(ProgressGroup.NUMBERS).total)
    }

    @Test fun statusRules() {
        assertEquals(Mastery.LEARNING, status(report(key("num_1") to ExerciseProgress(1, 0)), "num_1"))
        assertEquals(Mastery.NEEDS_PRACTICE, status(report(key("num_1") to ExerciseProgress(2, 0)), "num_1"))
        assertEquals(Mastery.LEARNING, status(report(key("num_1") to ExerciseProgress(4, 1)), "num_1"))
        assertEquals(Mastery.CONSOLIDATED, status(report(key("num_1") to ExerciseProgress(5, 3)), "num_1"))
    }

    @Test fun completionsAreAggregatedAcrossDifficulties() {
        val r = report(
            key("num_2", Difficulty.EASY) to ExerciseProgress(1, 0),
            key("num_2", Difficulty.MEDIUM) to ExerciseProgress(1, 0),
        )
        assertEquals(Mastery.NEEDS_PRACTICE, status(r, "num_2"))
    }

    @Test fun needsPracticeList_followsLibraryOrder_andExcludesConsolidated() {
        val r = report(
            key("num_3") to ExerciseProgress(2, 0),
            key("letter_a_upper") to ExerciseProgress(3, 0),
            key("letter_e_upper") to ExerciseProgress(6, 3),
        )
        assertEquals(listOf("letter_a_upper", "num_3"), r.needsPractice.map { it.item.key })
    }

    @Test fun skills_areCountedPerCompletion() {
        val r = report(
            key("letter_e_upper") to ExerciseProgress(2, 0),
            key("letter_o_upper") to ExerciseProgress(1, 0),
            key("vertical") to ExerciseProgress(3, 0),
            key("cross") to ExerciseProgress(1, 0),
        )
        assertEquals(2 + 3 + 1, r.skills.getValue(MotorSkill.VERTICAL))
        assertEquals(2 + 1, r.skills.getValue(MotorSkill.HORIZONTAL))
        assertEquals(1, r.skills.getValue(MotorSkill.CIRCULAR))
        assertEquals(2 + 1, r.skills.getValue(MotorSkill.SEQUENCING))
        assertEquals(0, r.skills.getValue(MotorSkill.DIAGONAL))
    }

    @Test fun skillMap_curvedGlyphsAreCircular_straightOnesAreNot() {
        for (id in listOf("letter_o_upper", "letter_u_upper", "num_2", "num_3", "num_5", "num_6", "num_8", "num_9", "num_0")) {
            assertTrue("$id", MotorSkill.CIRCULAR in SkillMap.forKey(id, lib))
        }
        for (id in listOf("letter_a_upper", "letter_e_upper", "letter_i_upper", "num_1", "num_4", "num_7")) {
            assertFalse("$id", MotorSkill.CIRCULAR in SkillMap.forKey(id, lib))
        }
        assertTrue(MotorSkill.SEQUENCING in SkillMap.forKey("letter_a_upper", lib))
        assertFalse(MotorSkill.SEQUENCING in SkillMap.forKey("num_7", lib))
    }

    @Test fun unknownOrCorruptKeys_areIgnored() {
        val r = ProgressAnalyzer.analyze(
            lib,
            mapOf(
                "ghost:EASY" to ExerciseProgress(9, 9),
                "no-level" to ExerciseProgress(5, 5),
                "num_1:BOGUS" to ExerciseProgress(5, 5),
                ":EASY" to ExerciseProgress(1, 1),
            ),
            rewards,
        )
        assertTrue(r.items.all { it.status == Mastery.NOT_STARTED })
        assertEquals(0, r.glyphsCompleted)
        assertEquals(0, r.lineExercisesCompleted)
        assertTrue(r.skills.values.all { it == 0 })
    }

    @Test fun totals_separateLinesGlyphsAndJourneys() {
        val r = ProgressAnalyzer.analyze(
            lib,
            mapOf(
                key("vertical") to ExerciseProgress(2, 0),
                key("circle", Difficulty.HARD) to ExerciseProgress(1, 0),
                key("num_4") to ExerciseProgress(3, 1),
            ),
            RewardState(stars = 9, caterpillarJourneys = 2, rocketJourneys = 1),
        )
        assertEquals(3, r.lineExercisesCompleted)
        assertEquals(3, r.glyphsCompleted)
        assertEquals(3, r.journeys)
        assertEquals(9, r.stars)
    }
}
