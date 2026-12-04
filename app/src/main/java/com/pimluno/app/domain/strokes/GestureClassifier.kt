package com.pimluno.app.domain.strokes

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

enum class GestureKind { DOT, VERTICAL, HORIZONTAL, DIAGONAL, CIRCLE, ZIGZAG, WAVE, CURVE, SCRIBBLE, FREE }

/**
 * Reconoce de forma aproximada que dibujo el nino en modo libre.
 * Solo sirve para dar feedback positivo: NUNCA puntua ni decide dominio.
 * Los umbrales son heuristicas; si se equivoca, el mensaje sigue siendo amable.
 */
object GestureClassifier {
    private const val STEP = 0.025f
    private const val TURN_MIN = 0.3f
    private val PI_F = PI.toFloat()

    fun classify(raw: List<Pt>): GestureKind {
        if (raw.size < 2) return GestureKind.DOT
        val pts = resample(raw, STEP)
        if (pts.size < 3) return GestureKind.DOT

        val bw = pts.maxOf { it.x } - pts.minOf { it.x }
        val bh = pts.maxOf { it.y } - pts.minOf { it.y }
        if (hypot(bw, bh) < 0.06f) return GestureKind.DOT

        var len = 0f
        for (i in 1 until pts.size) len += dist(pts[i - 1], pts[i])
        if (len <= 0f) return GestureKind.DOT
        val chord = dist(pts.first(), pts.last())
        val straight = chord / len
        val span = maxOf(bw, bh)

        val heads = FloatArray(pts.size - 1) { i ->
            atan2(pts[i + 1].y - pts[i].y, pts[i + 1].x - pts[i].x)
        }
        val turns = FloatArray(heads.size - 1) { i -> wrap(heads[i + 1] - heads[i]) }
        val corners = countCorners(turns)
        val total = turns.sum()

        if (straight >= 0.9f && corners == 0) {
            val dx = abs(pts.last().x - pts.first().x)
            val dy = abs(pts.last().y - pts.first().y)
            val angle = Math.toDegrees(atan2(dy, dx).toDouble())
            return when {
                angle >= 70.0 -> GestureKind.VERTICAL
                angle <= 20.0 -> GestureKind.HORIZONTAL
                else -> GestureKind.DIAGONAL
            }
        }
        if (corners == 0 && abs(total) >= 1.7f * PI_F && abs(total) <= 2.7f * PI_F && chord <= 0.3f * len) {
            return GestureKind.CIRCLE
        }
        if (corners >= 2) {
            return if (corners <= 5 && span / len >= 0.3f) GestureKind.ZIGZAG else GestureKind.SCRIBBLE
        }
        if (corners == 0 && straight >= 0.5f && signChanges(turns) >= 1) return GestureKind.WAVE
        if (corners <= 1 && abs(total) >= 0.5f) return GestureKind.CURVE
        return GestureKind.FREE
    }

    private fun wrap(angle: Float): Float {
        var a = angle
        while (a > PI_F) a -= 2f * PI_F
        while (a < -PI_F) a += 2f * PI_F
        return a
    }

    /** Esquina = giro brusco concentrado en 1-3 muestras (una curva suave reparte el giro en muchas). */
    private fun countCorners(turns: FloatArray): Int {
        var corners = 0
        var i = 0
        while (i < turns.size) {
            if (abs(turns[i]) > TURN_MIN) {
                val positive = turns[i] > 0f
                var j = i
                var sum = 0f
                var peak = 0f
                while (j < turns.size && abs(turns[j]) > TURN_MIN && (turns[j] > 0f) == positive) {
                    sum += abs(turns[j])
                    peak = maxOf(peak, abs(turns[j]))
                    j++
                }
                if (j - i <= 3 && sum >= 1.0f && peak >= 0.8f) corners++
                i = j
            } else {
                i++
            }
        }
        return corners
    }

    /** Cambios de sentido de giro entre curvas significativas (ola = curvas alternadas). */
    private fun signChanges(turns: FloatArray): Int {
        val bends = mutableListOf<Int>()
        var curSign = 0
        var curSum = 0f
        for (t in turns) {
            if (abs(t) < 0.04f) continue
            val s = if (t > 0f) 1 else -1
            if (s == curSign) {
                curSum += abs(t)
            } else {
                if (curSign != 0 && curSum >= 0.5f) bends.add(curSign)
                curSign = s
                curSum = abs(t)
            }
        }
        if (curSign != 0 && curSum >= 0.5f) bends.add(curSign)
        var changes = 0
        for (i in 1 until bends.size) if (bends[i] != bends[i - 1]) changes++
        return changes
    }

    internal fun resample(src: List<Pt>, step: Float): List<Pt> {
        if (src.size < 2) return src
        val out = mutableListOf(src.first())
        var prev = src.first()
        var acc = 0f
        for (i in 1 until src.size) {
            var a = prev
            val b = src[i]
            var segLen = dist(a, b)
            while (acc + segLen >= step && segLen > 0f) {
                val q = lerp(a, b, (step - acc) / segLen)
                out.add(q)
                a = q
                segLen = dist(a, b)
                acc = 0f
            }
            acc += segLen
            prev = b
        }
        if (dist(out.last(), src.last()) > step * 0.5f) out.add(src.last())
        return out
    }
}
