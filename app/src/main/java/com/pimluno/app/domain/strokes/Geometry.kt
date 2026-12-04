package com.pimluno.app.domain.strokes

import kotlin.math.sqrt

/** Punto en coordenadas normalizadas: el lienzo es un cuadrado de lado 1. */
data class Pt(val x: Float, val y: Float)

fun dist(a: Pt, b: Pt): Float {
    val dx = a.x - b.x
    val dy = a.y - b.y
    return sqrt(dx * dx + dy * dy)
}

fun lerp(a: Pt, b: Pt, t: Float): Pt = Pt(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
