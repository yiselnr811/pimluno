package com.pimluno.app.domain.rewards

import com.pimluno.app.domain.strokes.ExerciseProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RewardEngineTest {
    private val empty = RewardState()

    @Test fun firstCompletionWithoutMastery_givesOneStar() {
        val o = RewardEngine.onTrace(empty, null, ExerciseProgress(1, 0))
        assertEquals(1, o.starsAwarded)
        assertEquals(1, o.state.stars)
    }

    @Test fun firstCompletionThatIsMastered_givesTwo() {
        assertEquals(2, RewardEngine.onTrace(empty, null, ExerciseProgress(1, 1)).starsAwarded)
    }

    @Test fun repeatingAKnownExercise_givesNoMoreStars_butDoesNotPunish() {
        val s = empty.copy(stars = 5)
        val o = RewardEngine.onTrace(s, ExerciseProgress(1, 0), ExerciseProgress(2, 0))
        assertEquals(0, o.starsAwarded)
        assertEquals(5, o.state.stars)
    }

    @Test fun firstMasteryAfterPlainCompletion_givesOne() {
        val o = RewardEngine.onTrace(empty, ExerciseProgress(2, 0), ExerciseProgress(3, 1))
        assertEquals(1, o.starsAwarded)
    }

    @Test fun consolidatedMastery_givesOneMoreStarOnce() {
        val o = RewardEngine.onTrace(empty, ExerciseProgress(5, 2), ExerciseProgress(6, 3))
        assertEquals(1, o.starsAwarded)
        val again = RewardEngine.onTrace(o.state, ExerciseProgress(6, 3), ExerciseProgress(7, 4))
        assertEquals(0, again.starsAwarded)
    }

    @Test fun unfinishedAttempt_changesNothing() {
        val p = ExerciseProgress(2, 1)
        val o = RewardEngine.onTrace(empty.copy(stars = 7), p, p)
        assertEquals(0, o.starsAwarded)
        assertEquals(empty.copy(stars = 7, celebratedWorlds = o.state.celebratedWorlds), o.state)
    }

    @Test fun journey_givesFixedStars_andCountsPerGame() {
        val a = RewardEngine.onJourney(empty, GameId.CATERPILLAR)
        assertEquals(RewardEngine.STARS_JOURNEY, a.starsAwarded)
        assertEquals(1, a.state.caterpillarJourneys)
        val b = RewardEngine.onJourney(a.state, GameId.ROCKET)
        assertEquals(1, b.state.rocketJourneys)
        assertEquals(2 * RewardEngine.STARS_JOURNEY, b.state.stars)
    }

    @Test fun rewards_areDeterministic() {
        val a = RewardEngine.onJourney(empty, GameId.ROCKET)
        val b = RewardEngine.onJourney(empty, GameId.ROCKET)
        assertEquals(a, b)
    }

    @Test fun starsNeverDecrease_overRandomHistories() {
        val rnd = Random(11)
        var s = empty
        var last = 0
        repeat(500) {
            val o = when (rnd.nextInt(3)) {
                0 -> RewardEngine.onJourney(s, GameId.entries[rnd.nextInt(2)])
                1 -> RewardEngine.onTrace(s, ExerciseProgress(rnd.nextInt(4), rnd.nextInt(4)), ExerciseProgress(rnd.nextInt(6), rnd.nextInt(6)))
                else -> RewardEngine.onTrace(s, null, ExerciseProgress(0, 0))
            }
            assertTrue(o.starsAwarded >= 0)
            assertTrue(o.state.stars >= last)
            last = o.state.stars
            s = o.state
        }
    }

    @Test fun crossingAThreshold_unlocksOnce_andIsCelebratedOnce() {
        var s = empty.copy(stars = 5)
        val o = RewardEngine.onTrace(s, null, ExerciseProgress(1, 0)) // 5 -> 6
        assertEquals(listOf("forest"), o.newWorlds.map { it.id })
        s = o.state
        val next = RewardEngine.onTrace(s, ExerciseProgress(1, 0), ExerciseProgress(2, 0))
        assertTrue(next.newWorlds.isEmpty())
    }

    @Test fun bigJump_unlocksSeveralWorldsAtOnce() {
        val o = RewardEngine.onJourney(empty.copy(stars = 14), GameId.CATERPILLAR) // 14 -> 16
        assertEquals(listOf("forest", "space"), o.newWorlds.map { it.id })
    }

    @Test fun accessory_requiresUnlockedWorld() {
        assertEquals("", RewardEngine.withAccessory(empty, "hat").accessory)
        assertEquals("hat", RewardEngine.withAccessory(empty.copy(stars = 6), "hat").accessory)
        assertEquals("", RewardEngine.withAccessory(empty.copy(stars = 6, accessory = "hat"), "").accessory)
        assertFalse(RewardEngine.withAccessory(empty.copy(stars = 6), "goggles").accessory == "goggles")
    }

    @Test fun mascotStage_growsWithStars_andNeverShrinks() {
        val stages = (0..60).map { RewardState(stars = it).mascotStage }
        assertEquals(stages.sorted(), stages)
        assertEquals(1, stages.first())
        assertEquals(3, stages.last())
    }
}
