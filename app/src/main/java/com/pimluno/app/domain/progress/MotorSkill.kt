package com.pimluno.app.domain.progress

import com.pimluno.app.domain.learning.ContentLibrary
import com.pimluno.app.domain.learning.StrokeDef
import com.pimluno.app.domain.strokes.Pt
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2

/** Tipos de movimiento practicados. Son categorias de ACTIVIDAD, no una evaluacion de habilidad. */
enum class MotorSkill { VERTICAL, HORIZONTAL, DIAGONAL, CIRCULAR, SEQUENCING }

/**
 * Que movimientos trabaja cada ejercicio. Aproximado a proposito:
 *  - lineas/diagonales: por la direccion inicial declarada de cada trazo;
 *  - circular: si el trazo acumula giro SUAVE >= 120 grados (arcos; las esquinas no cuentan);
 *  - secuencia: letras/numeros con mas de un trazo (hay que seguir un orden).
 */
object SkillMap {
    private const val SMOOTH_MAX_TURN = 0.5f
    private const val CIRCULAR_MIN_TURNING = 2.1f

    private val catalog: Map<String, Set<MotorSkill>> = mapOf(
        "vertical" to setOf(MotorSkill.VERTICAL),
        "horizontal" to setOf(MotorSkill.HORIZONTAL),
        "slope_right" to setOf(MotorSkill.DIAGONAL),
        "slope_left" to setOf(MotorSkill.DIAGONAL),
        "circle" to setOf(MotorSkill.CIRCULAR),
        "cross" to setOf(MotorSkill.VERTICAL, MotorSkill.HORIZONTAL, MotorSkill.SEQUENCING),
        "zigzag" to setOf(MotorSkill.DIAGONAL),
        "wave" to setOf(MotorSkill.CIRCULAR),
    )

    fun forKey(exerciseKey: String, library: ContentLibrary): Set<MotorSkill> =
        catalog[exerciseKey] ?: library.find(exerciseKey)?.let { fromStrokes(it.strokes) } ?: emptySet()

    fun fromStrokes(strokes: List<StrokeDef>): Set<MotorSkill> {
        val out = mutableSetOf<MotorSkill>()
        for (s in strokes) {
            when (s.direction) {
                "down", "up" -> out += MotorSkill.VERTICAL
                "left", "right" -> out += MotorSkill.HORIZONTAL
                "ccw", "cw" -> out += MotorSkill.CIRCULAR
                else -> out += MotorSkill.DIAGONAL
            }
            if (smoothTurning(s.path.points) >= CIRCULAR_MIN_TURNING) out += MotorSkill.CIRCULAR
        }
        if (strokes.size > 1) out += MotorSkill.SEQUENCING
        return out
    }

    internal fun smoothTurning(pts: List<Pt>): Float {
        var total = 0f
        for (i in 2 until pts.size) {
            val a = atan2(pts[i - 1].y - pts[i - 2].y, pts[i - 1].x - pts[i - 2].x)
            val b = atan2(pts[i].y - pts[i - 1].y, pts[i].x - pts[i - 1].x)
            var d = b - a
            while (d > PI) d -= (2 * PI).toFloat()
            while (d < -PI) d += (2 * PI).toFloat()
            if (abs(d) < SMOOTH_MAX_TURN) total += abs(d)
        }
        return total
    }
}
