package com.pimluno.app.domain.strokes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseProgressTest {

    @Test fun encodeDecode_roundTrip() {
        val map = mapOf(
            ProgressCodec.key("vertical", Difficulty.EASY) to ExerciseProgress(3, 1),
            ProgressCodec.key("circle", Difficulty.HARD) to ExerciseProgress(1, 0),
        )
        assertEquals(map, ProgressCodec.decode(ProgressCodec.encode(map)))
    }

    @Test fun decode_ignoresCorruptEntries() {
        val out = ProgressCodec.decode("abc;;x=1;y=a,b;z=1,2;w=-1,0")
        assertEquals(mapOf("z" to ExerciseProgress(1, 2)), out)
        assertTrue(ProgressCodec.decode(null).isEmpty())
        assertTrue(ProgressCodec.decode("  ").isEmpty())
    }

    @Test fun record_ignoresUnfinishedAttempts() {
        val empty = emptyMap<String, ExerciseProgress>()
        assertEquals(empty, ProgressCodec.record(empty, "vertical", Difficulty.EASY, completed = false, mastered = false))
    }

    @Test fun record_countsCompletionsAndMasterySeparately() {
        var m = emptyMap<String, ExerciseProgress>()
        m = ProgressCodec.record(m, "vertical", Difficulty.EASY, completed = true, mastered = false)
        m = ProgressCodec.record(m, "vertical", Difficulty.EASY, completed = true, mastered = true)
        val p = m.getValue(ProgressCodec.key("vertical", Difficulty.EASY))
        assertEquals(2, p.completions)
        assertEquals(1, p.masteredCount)
        assertFalse(p.isMastered)
    }

    @Test fun mastery_requiresRepeatedDemonstration() {
        assertFalse(ExerciseProgress(5, 2).isMastered)
        assertTrue(ExerciseProgress(5, ExerciseProgress.MASTERY_REQUIRED).isMastered)
    }

    @Test fun progress_isTrackedPerDifficulty() {
        var m = emptyMap<String, ExerciseProgress>()
        m = ProgressCodec.record(m, "wave", Difficulty.EASY, completed = true, mastered = true)
        assertTrue(m.containsKey(ProgressCodec.key("wave", Difficulty.EASY)))
        assertFalse(m.containsKey(ProgressCodec.key("wave", Difficulty.HARD)))
    }
}
