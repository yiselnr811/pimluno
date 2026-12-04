package com.pimluno.app.domain.strokes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StrokeCatalogTest {

    @Test fun ids_areUnique_andStrokesInsideCanvas() {
        val ids = StrokeCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        for (ex in StrokeCatalog.all) {
            assertTrue(ex.strokes.isNotEmpty())
            for (g in ex.strokes) for (p in g.points) {
                assertTrue("${ex.id} x", p.x in 0f..1f)
                assertTrue("${ex.id} y", p.y in 0f..1f)
            }
        }
    }

    @Test fun find_works() {
        assertNotNull(StrokeCatalog.find("circle"))
        assertNull(StrokeCatalog.find("nope"))
        assertNull(StrokeCatalog.find(null))
    }

    /** Garantia clave: todo ejercicio es resoluble y dominable trazando la guia, en todos los niveles. */
    @Test fun everyExercise_isMasterableWithPerfectTrace() {
        for (ex in StrokeCatalog.all) for (d in Difficulty.entries) {
            val s = TraceSession(ex.strokes, d)
            for (g in ex.strokes) {
                if (s.finished) break
                s.drag(perfectPoints(g))
            }
            assertTrue("${ex.id}/$d should finish", s.finished)
            assertTrue("${ex.id}/$d should be mastered", s.outcome!!.mastered)
        }
    }

    /** Un trazo temblon (0.04 de desviacion) debe poder terminarse en Facil y Medio. */
    @Test fun everyExercise_isCompletableWithWobblyHand() {
        for (ex in StrokeCatalog.all) for (d in listOf(Difficulty.EASY, Difficulty.MEDIUM)) {
            val s = TraceSession(ex.strokes, d)
            for (g in ex.strokes) {
                if (s.finished) break
                s.drag(wobblyPoints(g, 0.04f))
            }
            assertTrue("${ex.id}/$d wobbly should finish", s.finished)
        }
    }
}
