package com.pimluno.app.domain.learning

import com.pimluno.app.domain.strokes.Difficulty
import com.pimluno.app.domain.strokes.StrokeTracker
import com.pimluno.app.domain.strokes.TraceSession
import com.pimluno.app.domain.strokes.drag
import com.pimluno.app.domain.strokes.perfectPoints
import com.pimluno.app.domain.strokes.wobblyPoints
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de direccionalidad: el contenido ensena el movimiento correcto, en el orden correcto,
 * y el motor RECHAZA hacerlo al reves o desordenado.
 */
class DirectionalityTest {

    private val lib = ShippedContent.library()

    /** Orden y direccion de cada trazo, fijados a proposito: cambiarlos exige cambiar esta tabla. */
    private val golden: Map<String, List<String>> = mapOf(
        "letter_b_upper" to listOf("down", "right", "right"),
        "letter_b_lower" to listOf("down", "up_right"),
        "letter_c_upper" to listOf("up_left"),
        "letter_c_lower" to listOf("up_left"),
        "letter_d_upper" to listOf("down", "right"),
        "letter_d_lower" to listOf("ccw", "up"),
        "letter_f_upper" to listOf("down", "right", "right"),
        "letter_f_lower" to listOf("down_left", "right", "right"),
        "letter_g_upper" to listOf("up_left", "right"),
        "letter_g_lower" to listOf("ccw", "down"),
        "letter_h_upper" to listOf("down", "down", "right"),
        "letter_h_lower" to listOf("down", "up_right"),
        "letter_j_upper" to listOf("right", "down"),
        "letter_j_lower" to listOf("down"),
        "letter_k_upper" to listOf("down", "up_right", "down_right"),
        "letter_k_lower" to listOf("down", "up_right", "down_right"),
        "letter_l_upper" to listOf("down", "right"),
        "letter_l_lower" to listOf("down"),
        "letter_m_upper" to listOf("down", "up_right", "down_right", "down"),
        "letter_m_lower" to listOf("down", "up_right", "up_right"),
        "letter_n_upper" to listOf("down", "up_right", "down"),
        "letter_n_lower" to listOf("down", "up_right"),
        "letter_a_upper" to listOf("down_left", "down_right", "right"),
        "letter_a_lower" to listOf("ccw", "down"),
        "letter_e_upper" to listOf("down", "right", "right", "right"),
        "letter_e_lower" to listOf("right"),
        "letter_i_upper" to listOf("down", "right", "right"),
        "letter_i_lower" to listOf("down", "down"),
        "letter_o_upper" to listOf("ccw"),
        "letter_o_lower" to listOf("ccw"),
        "letter_u_upper" to listOf("down"),
        "letter_u_lower" to listOf("down", "down"),
        "letter_p_upper" to listOf("down", "right"),
        "letter_p_lower" to listOf("down", "right"),
        "letter_q_upper" to listOf("up_right", "down"),
        "letter_q_lower" to listOf("up_right", "down"),
        "letter_r_upper" to listOf("down", "right", "down_right"),
        "letter_r_lower" to listOf("down", "up_right"),
        "letter_s_upper" to listOf("left"),
        "letter_s_lower" to listOf("left"),
        "letter_t_upper" to listOf("right", "down"),
        "letter_t_lower" to listOf("right", "down"),
        "letter_v_upper" to listOf("down_right", "up_right"),
        "letter_v_lower" to listOf("down_right", "up_right"),
        "letter_w_upper" to listOf("down_right", "up_right", "down_right", "up_right"),
        "letter_w_lower" to listOf("down_right", "up_right", "down_right", "up_right"),
        "letter_x_upper" to listOf("down_right", "up_right"),
        "letter_x_lower" to listOf("down_right", "up_right"),
        "letter_y_upper" to listOf("down_right", "down_left", "down"),
        "letter_y_lower" to listOf("down_right", "down_left", "down"),
        "letter_z_upper" to listOf("right", "down_left", "right"),
        "letter_z_lower" to listOf("right", "down_left", "right"),
        "letter_enye_upper" to listOf("down", "up_right", "right"),
        "letter_enye_lower" to listOf("down", "up_right", "right"),
        "num_0" to listOf("ccw"),
        "num_1" to listOf("up_right"),
        "num_2" to listOf("up"),
        "num_3" to listOf("up_right"),
        "num_4" to listOf("down_left", "down"),
        "num_5" to listOf("down", "right"),
        "num_6" to listOf("down_left"),
        "num_7" to listOf("right"),
        "num_8" to listOf("up_left"),
        "num_9" to listOf("up_left"),
    )

    @Test fun declaredStrokeOrderAndDirection_matchGolden() {
        for ((key, expected) in golden) {
            val item = lib.find(key)
            assertNotNull("falta $key", item)
            assertEquals(key, expected, item!!.strokes.map { it.direction })
        }
        assertEquals("el contenido y la tabla golden deben coincidir", golden.keys, lib.items.map { it.key }.toSet())
    }

    @Test fun closedShapes_areCounterClockwise() {
        val ccw = lib.items.filter { item -> item.strokes.any { it.direction == "ccw" } }
        assertTrue(ccw.isNotEmpty())
        for (item in ccw) {
            for (s in item.strokes.filter { it.direction == "ccw" }) {
                // area con signo negativa = antihorario en pantalla (eje y hacia abajo)
                assertTrue("${item.key} debe ser antihorario", DirectionCheck.signedArea(s.path.points) < 0f)
            }
        }
    }

    @Test fun vowelA_leftDiagonalFirst_thenRight_thenCrossbar() {
        val a = lib.find("letter_a_upper")!!.paths
        // ambas diagonales parten del vertice superior; la barra va de izquierda a derecha al final
        assertEquals(a[0].points.first().x, a[1].points.first().x, 0.01f)
        assertTrue(a[0].points.last().x < a[1].points.last().x)
        assertTrue(a[2].points.first().x < a[2].points.last().x)
    }

    @Test fun vowelE_barsDrawnTopToBottom_leftToRight() {
        val e = lib.find("letter_e_upper")!!.paths
        assertTrue(e[0].points.first().y < e[0].points.last().y) // baja
        val barStarts = e.drop(1).map { it.points.first() }
        assertTrue(barStarts.zipWithNext().all { (p, q) -> p.y < q.y }) // de arriba hacia abajo
        assertTrue(e.drop(1).all { it.points.first().x < it.points.last().x }) // de izquierda a derecha
    }

    @Test fun initialMovement_agreesWithDeclaredDirection() {
        for (item in lib.items) for (s in item.strokes) {
            val a = s.path.pointAt(0f)
            val b = s.path.pointAt(DirectionCheck.LOOKAHEAD)
            val tag = "${item.key} ${s.direction}"
            when (s.direction) {
                "down" -> assertTrue(tag, b.y > a.y)
                "up" -> assertTrue(tag, b.y < a.y)
                "right" -> assertTrue(tag, b.x > a.x)
                "left" -> assertTrue(tag, b.x < a.x)
                "down_left" -> assertTrue(tag, b.y > a.y && b.x < a.x)
                "down_right" -> assertTrue(tag, b.y > a.y && b.x > a.x)
                "up_left" -> assertTrue(tag, b.y < a.y && b.x < a.x)
                "up_right" -> assertTrue(tag, b.y < a.y && b.x > a.x)
            }
        }
    }

    @Test fun perfectTraceInDeclaredOrder_isMasteredEverywhere() {
        for (item in lib.items) for (d in Difficulty.entries) {
            val s = TraceSession(item.paths, d)
            for (p in item.paths) {
                if (s.finished) break
                s.drag(perfectPoints(p))
            }
            assertTrue("${item.key}/$d debe terminarse", s.finished)
            assertTrue("${item.key}/$d debe dominarse", s.outcome!!.mastered)
        }
    }

    @Test fun reversedStroke_neverCompletes() {
        for (item in lib.items) for ((i, stroke) in item.paths.withIndex()) for (d in Difficulty.entries) {
            val t = StrokeTracker(stroke, d)
            t.drag(perfectPoints(stroke).reversed())
            assertFalse("${item.key} trazo ${i + 1} al reves en $d no debe completarse", t.completed)
        }
    }

    @Test fun strokesDrawnOutOfOrder_doNotAdvanceTheSession() {
        for (item in lib.items.filter { it.paths.size > 1 }) for (d in Difficulty.entries) {
            val s = TraceSession(item.paths, d)
            s.drag(perfectPoints(item.paths[1])) // se dibuja el 2.o trazo antes que el 1.o
            assertEquals("${item.key}/$d", 0, s.index)
            assertFalse("${item.key}/$d", s.tracker.completed)
            assertFalse(s.finished)
        }
    }

    @Test fun wobblyChildHand_canStillFinishEasyAndMedium() {
        for (item in lib.items) for (d in listOf(Difficulty.EASY, Difficulty.MEDIUM)) {
            val s = TraceSession(item.paths, d)
            for (p in item.paths) {
                if (s.finished) break
                s.drag(wobblyPoints(p, 0.04f))
            }
            assertTrue("${item.key}/$d con mano temblorosa", s.finished)
        }
    }
}
