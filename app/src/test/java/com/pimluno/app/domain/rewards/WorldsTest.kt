package com.pimluno.app.domain.rewards

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldsTest {
    @Test fun thresholds_areAscending_andFirstWorldIsFree() {
        val t = Worlds.all.map { it.starsRequired }
        assertEquals(t.sorted(), t)
        assertEquals(0, t.first())
        assertTrue(Worlds.isUnlocked("garden", 0))
    }

    @Test fun everyGame_hasExactlyOneWorld_andGardenOpensFromStart() {
        for (g in GameId.entries) assertEquals(1, Worlds.all.count { it.game == g })
        assertTrue(Worlds.isUnlocked(Worlds.worldFor(GameId.CATERPILLAR).id, 0))
        assertFalse(Worlds.isUnlocked(Worlds.worldFor(GameId.ROCKET).id, 0))
    }

    @Test fun nextWorld_andUnlockedAreConsistent() {
        assertEquals("forest", Worlds.next(0)!!.id)
        assertEquals("space", Worlds.next(6)!!.id)
        assertNull(Worlds.next(30))
        assertEquals(1, Worlds.unlocked(5).size)
        assertEquals(Worlds.all.size, Worlds.unlocked(1000).size)
    }

    @Test fun accessories_unlockWithTheirWorld() {
        assertTrue(Worlds.accessories(0).isEmpty())
        assertEquals(listOf("hat"), Worlds.accessories(6))
        assertEquals(listOf("hat", "antenna", "goggles"), Worlds.accessories(30))
    }

    @Test fun unknownWorld_isNeverUnlocked() = assertFalse(Worlds.isUnlocked("nope", 999))
}
