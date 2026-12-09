package com.pimluno.app.domain.rewards

import org.junit.Assert.assertEquals
import org.junit.Test

class AmbienceTest {
    @Test fun lockedOrUnknownChoice_fallsBackToGarden() {
        assertEquals("garden", Ambiences.effective("ocean", 0).worldId)
        assertEquals("garden", Ambiences.effective(null, 99).worldId)
        assertEquals("ocean", Ambiences.effective("ocean", 30).worldId)
    }

    @Test fun concept_givesStarOnlyFirstTime() {
        assertEquals(1, RewardEngine.onConcept(RewardState(), true).starsAwarded)
        assertEquals(0, RewardEngine.onConcept(RewardState(), false).starsAwarded)
    }

    @Test fun everyWorld_hasItsAmbience() {
        assertEquals(Worlds.all.map { it.id }, Ambiences.all.map { it.worldId })
    }
}
