package com.pimluno.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityCatalogTest {
    @Test fun ids_areUniqueAndNotBlank() {
        val ids = ActivityCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.all { it.isNotBlank() })
    }

    @Test fun catalog_isNotEmpty() {
        assertTrue(ActivityCatalog.all.isNotEmpty())
    }
}
