package com.pimluno.app.domain.learning

import com.pimluno.app.domain.strokes.GuidePath
import com.pimluno.app.domain.strokes.Pt
import com.pimluno.app.domain.strokes.dist
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.hypot

/**
 * Comprueba que la direccion DECLARADA en el JSON coincide con la geometria real del trazo.
 * Evita que un contenido nuevo ensene el movimiento al reves por un error de orden de puntos.
 *
 *  - Trazo cerrado (ccw/cw): sentido de giro por area con signo.
 *  - Resto: direccion inicial (del 0 % al 8 % del recorrido) a menos de 35 grados de la etiqueta.
 */
object DirectionCheck {
    val labels: Set<String> = setOf(
        "down", "up", "right", "left",
        "down_right", "down_left", "up_right", "up_left",
        "ccw", "cw",
    )

    private val canonical: Map<String, Pair<Float, Float>> = mapOf(
        "down" to (0f to 1f),
        "up" to (0f to -1f),
        "right" to (1f to 0f),
        "left" to (-1f to 0f),
        "down_right" to (0.7071f to 0.7071f),
        "down_left" to (-0.7071f to 0.7071f),
        "up_right" to (0.7071f to -0.7071f),
        "up_left" to (-0.7071f to -0.7071f),
    )

    const val MAX_ANGLE_DEG = 35.0
    const val LOOKAHEAD = 0.08f

    /** Con el eje y hacia abajo: positivo = sentido horario en pantalla. */
    fun signedArea(pts: List<Pt>): Float {
        var a = 0f
        for (i in pts.indices) {
            val p = pts[i]
            val q = pts[(i + 1) % pts.size]
            a += p.x * q.y - q.x * p.y
        }
        return a / 2f
    }

    /** Devuelve null si es correcto, o un mensaje de error. */
    fun check(label: String, path: GuidePath): String? {
        if (label == "ccw" || label == "cw") {
            if (dist(path.points.first(), path.points.last()) > 0.35f * path.length) {
                return "'$label' requiere un trazo cerrado"
            }
            val area = signedArea(path.points)
            if (abs(area) < 0.02f) return "area demasiado pequena para determinar el giro"
            val clockwise = area > 0f
            return if (clockwise == (label == "cw")) {
                null
            } else {
                "el giro real es ${if (clockwise) "cw" else "ccw"}, no '$label'"
            }
        }
        val c = canonical[label] ?: return "etiqueta desconocida '$label'"
        val p0 = path.pointAt(0f)
        val p1 = path.pointAt(LOOKAHEAD)
        val vx = p1.x - p0.x
        val vy = p1.y - p0.y
        val n = hypot(vx, vy)
        if (n <= 0f) return "trazo degenerado"
        val cos = ((vx * c.first + vy * c.second) / n).coerceIn(-1f, 1f)
        val angle = Math.toDegrees(acos(cos).toDouble())
        return if (angle <= MAX_ANGLE_DEG) {
            null
        } else {
            "la direccion inicial real difiere de '$label' en ${angle.toInt()} grados"
        }
    }
}
