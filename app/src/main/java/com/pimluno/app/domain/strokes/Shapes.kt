package com.pimluno.app.domain.strokes

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Guias de pre-escritura. Convencion: se empieza arriba/izquierda; el circulo va en sentido antihorario. */
object Shapes {
    fun vertical(): List<GuidePath> = listOf(GuidePath(listOf(Pt(0.5f, 0.15f), Pt(0.5f, 0.85f))))

    fun horizontal(): List<GuidePath> = listOf(GuidePath(listOf(Pt(0.15f, 0.5f), Pt(0.85f, 0.5f))))

    fun slopeRight(): List<GuidePath> = listOf(GuidePath(listOf(Pt(0.2f, 0.2f), Pt(0.8f, 0.8f))))

    fun slopeLeft(): List<GuidePath> = listOf(GuidePath(listOf(Pt(0.8f, 0.2f), Pt(0.2f, 0.8f))))

    fun circle(): List<GuidePath> {
        val n = 48
        val pts = (0..n).map { k ->
            val a = -PI / 2 - 2 * PI * k / n
            Pt((0.5 + 0.33 * cos(a)).toFloat(), (0.5 + 0.33 * sin(a)).toFloat())
        }
        return listOf(GuidePath(pts))
    }

    fun zigzag(): List<GuidePath> = listOf(
        GuidePath(
            listOf(Pt(0.12f, 0.3f), Pt(0.32f, 0.7f), Pt(0.5f, 0.3f), Pt(0.68f, 0.7f), Pt(0.88f, 0.3f)),
        ),
    )

    fun wave(): List<GuidePath> {
        val n = 40
        val pts = (0..n).map { k ->
            val t = k / n.toDouble()
            Pt((0.1 + 0.8 * t).toFloat(), (0.5 + 0.12 * sin(2 * PI * 2 * t)).toFloat())
        }
        return listOf(GuidePath(pts))
    }

    fun cross(): List<GuidePath> = vertical() + horizontal()
}
