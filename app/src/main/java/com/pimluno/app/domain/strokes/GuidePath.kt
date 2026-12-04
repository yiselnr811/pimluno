package com.pimluno.app.domain.strokes

import kotlin.math.atan2

/** Resultado de proyectar un punto sobre la guia: posicion `s` (0..1 por longitud de arco) y distancia. */
data class Projection(val s: Float, val dist: Float)

/** Camino guia como polilinea. `s` es la fraccion de longitud de arco (0 = inicio, 1 = final). */
class GuidePath(val points: List<Pt>) {
    init {
        require(points.size >= 2) { "Un camino necesita al menos 2 puntos" }
    }

    val length: Float = points.zipWithNext { a, b -> dist(a, b) }.sum()

    private val cum: FloatArray = FloatArray(points.size).also { c ->
        require(length > 0f) { "Camino de longitud cero" }
        var acc = 0f
        for (i in 1 until points.size) {
            acc += dist(points[i - 1], points[i])
            c[i] = acc / length
        }
    }

    private fun segmentIndex(s: Float): Int {
        var i = 0
        while (i < points.size - 2 && cum[i + 1] < s) i++
        return i
    }

    fun pointAt(s: Float): Pt {
        val ss = s.coerceIn(0f, 1f)
        val i = segmentIndex(ss)
        val a = cum[i]
        val b = cum[i + 1]
        val t = if (b > a) (ss - a) / (b - a) else 0f
        return lerp(points[i], points[i + 1], t)
    }

    /** Angulo (radianes, eje y hacia abajo) de la tangente en `s`. */
    fun angleAt(s: Float): Float {
        val i = segmentIndex(s.coerceIn(0f, 1f))
        val a = points[i]
        val b = points[i + 1]
        return atan2(b.y - a.y, b.x - a.x)
    }

    /** Puntos del tramo entre `from` y `to` (para dibujar segmentos recorridos). */
    fun slice(from: Float, to: Float): List<Pt> {
        val a = from.coerceIn(0f, 1f)
        val b = to.coerceIn(0f, 1f)
        if (b <= a) return emptyList()
        val out = mutableListOf(pointAt(a))
        for (i in 1 until points.size - 1) {
            if (cum[i] > a && cum[i] < b) out.add(points[i])
        }
        out.add(pointAt(b))
        return out
    }

    /**
     * Punto mas cercano de la guia RESTRINGIDO al rango de arco [lo, hi].
     * Restringir el rango evita ambiguedades en caminos cerrados (circulo) o que se cruzan.
     */
    fun project(p: Pt, lo: Float, hi: Float): Projection {
        val l = lo.coerceIn(0f, 1f)
        val h = hi.coerceIn(l, 1f)
        var best = Projection(l, Float.MAX_VALUE)
        for (i in 0 until points.size - 1) {
            val a0 = cum[i]
            val a1 = cum[i + 1]
            if (a1 < l || a0 > h) continue
            val len = a1 - a0
            if (len <= 0f) continue
            val tLo = ((l - a0) / len).coerceIn(0f, 1f)
            val tHi = ((h - a0) / len).coerceIn(0f, 1f)
            val a = points[i]
            val b = points[i + 1]
            val dx = b.x - a.x
            val dy = b.y - a.y
            val l2 = dx * dx + dy * dy
            val t = if (l2 > 0f) (((p.x - a.x) * dx + (p.y - a.y) * dy) / l2).coerceIn(tLo, tHi) else tLo
            val q = Pt(a.x + dx * t, a.y + dy * t)
            val d = dist(p, q)
            if (d < best.dist) best = Projection(a0 + len * t, d)
        }
        return best
    }
}
