package com.pimluno.app.domain.strokes

import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

/** Linea de puntos separados como maximo `step` (simula un dedo que se mueve). */
internal fun line(a: Pt, b: Pt, step: Float = 0.02f): List<Pt> {
    val n = maxOf(1, ceil(dist(a, b) / step).toInt())
    return (0..n).map { lerp(a, b, it / n.toFloat()) }
}

internal fun polyline(v: List<Pt>, per: Int = 20): List<Pt> {
    val out = mutableListOf<Pt>()
    for (i in 0 until v.size - 1) for (k in 0 until per) out.add(lerp(v[i], v[i + 1], k / per.toFloat()))
    out.add(v.last())
    return out
}

internal fun StrokeTracker.drag(points: List<Pt>) {
    down(points.first())
    points.drop(1).forEach { move(it) }
    up()
}

internal fun TraceSession.drag(points: List<Pt>) {
    down(points.first())
    points.drop(1).forEach { move(it) }
    up()
}

internal fun perfectPoints(g: GuidePath, n: Int = 300): List<Pt> =
    (0..n).map { g.pointAt(it / n.toFloat()) }

/** Traza con un temblor lateral sinusoidal de amplitud `amp` (simula una mano infantil). */
internal fun wobblyPoints(g: GuidePath, amp: Float, n: Int = 300): List<Pt> = (0..n).map { i ->
    val s = i / n.toFloat()
    val p = g.pointAt(s)
    val a = g.angleAt(s)
    val o = amp * sin(s * 2f * PI.toFloat() * 6f)
    Pt(p.x - sin(a) * o, p.y + cos(a) * o)
}

internal val verticalGuide = GuidePath(listOf(Pt(0.5f, 0.15f), Pt(0.5f, 0.85f)))

/** Posicion y (en el lienzo) para la fraccion de arco `s` de la guia vertical. */
internal fun yAt(s: Float): Float = 0.15f + 0.7f * s
