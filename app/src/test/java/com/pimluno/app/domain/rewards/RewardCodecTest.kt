package com.pimluno.app.domain.rewards

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RewardCodecTest {
    @Test fun roundTrip() {
        val s = RewardState(12, 3, 2, setOf("garden", "forest"), "hat", false)
        assertEquals(s, RewardCodec.decode(RewardCodec.encode(s)))
    }

    @Test fun defaults_whenMissingOrBlank() {
        assertEquals(RewardState(), RewardCodec.decode(null))
        assertEquals(RewardState(), RewardCodec.decode("   "))
    }

    @Test fun corruptData_isIgnored_andNegativesClamped() {
        val s = RewardCodec.decode("stars=-5;cat=x;rocket=2;worlds=garden,mars;junk;acc=hat")
        assertEquals(0, s.stars)
        assertEquals(0, s.caterpillarJourneys)
        assertEquals(2, s.rocketJourneys)
        assertEquals(setOf("garden"), s.celebratedWorlds)
    }

    @Test fun soundIsOnByDefault_andOffOnlyWhenExplicit() {
        assertTrue(RewardCodec.decode("stars=1").soundOn)
        assertFalse(RewardCodec.decode("sound=0").soundOn)
    }
}
