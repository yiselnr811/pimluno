package com.pimluno.app.domain.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import kotlin.random.Random

class ConceptsTest {
    @Test fun rounds_haveThreeDistinctOptions_andNeverRepeatTarget() {
        val random = Random(7)
        for (pool in listOf(Concepts.colors, Concepts.shapes)) {
            var previous: String? = null
            repeat(200) {
                val r = Concepts.round(pool, previous, random)
                assertEquals(3, r.options.map { it.id }.toSet().size)
                assertEquals(1, r.options.count { it.id == r.target.id })
                assertNotEquals(previous, r.target.id)
                previous = r.target.id
            }
        }
    }
}
