package com.pimluno.app.domain.learning

import com.pimluno.app.domain.strokes.Pt
import com.pimluno.app.domain.strokes.dist
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Primitivas con las que el JSON describe un trazo.
 * Angulos en grados, eje y hacia abajo: 0 = derecha, 90 = abajo, 180 = izquierda, 270 (o -90) = arriba.
 * Un angulo que AUMENTA gira en sentido horario; uno que DISMINUYE, antihorario.
 */
sealed class Segment {
    data class Line(val points: List<Pt>) : Segment()
    data class Arc(
        val cx: Float,
        val cy: Float,
        val rx: Float,
        val ry: Float,
        val from: Float,
        val to: Float,
    ) : Segment()
}

object StrokeBuilder {
    private const val MERGE_DISTANCE = 0.002f
    private const val DEGREES_PER_STEP = 8f

    /** Concatena segmentos en una polilinea, fusionando puntos casi identicos en las uniones. */
    fun build(segments: List<Segment>): List<Pt> {
        val out = mutableListOf<Pt>()
        for (s in segments) {
            val pts = when (s) {
                is Segment.Line -> s.points
                is Segment.Arc -> arcPoints(s)
            }
            for (p in pts) {
                if (out.isEmpty() || dist(out.last(), p) >= MERGE_DISTANCE) out.add(p)
            }
        }
        return out
    }

    fun arcPoints(a: Segment.Arc): List<Pt> {
        val sweep = a.to - a.from
        val n = max(2, ceil(abs(sweep) / DEGREES_PER_STEP).toInt())
        return (0..n).map { k ->
            val angle = Math.toRadians((a.from + sweep * k / n).toDouble())
            Pt((a.cx + a.rx * cos(angle)).toFloat(), (a.cy + a.ry * sin(angle)).toFloat())
        }
    }
}
