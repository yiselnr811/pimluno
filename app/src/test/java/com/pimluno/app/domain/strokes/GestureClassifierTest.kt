package com.pimluno.app.domain.strokes

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class GestureClassifierTest {
    private fun classify(p: List<Pt>) = GestureClassifier.classify(p)

    @Test fun tinyGesture_isDot() {
        assertEquals(GestureKind.DOT, classify(listOf(Pt(0.5f, 0.5f), Pt(0.505f, 0.5f))))
        assertEquals(GestureKind.DOT, classify(listOf(Pt(0.5f, 0.5f))))
    }

    @Test fun straightLines() {
        assertEquals(GestureKind.VERTICAL, classify(line(Pt(0.5f, 0.2f), Pt(0.5f, 0.8f))))
        assertEquals(GestureKind.HORIZONTAL, classify(line(Pt(0.2f, 0.5f), Pt(0.8f, 0.5f))))
        assertEquals(GestureKind.DIAGONAL, classify(line(Pt(0.2f, 0.2f), Pt(0.8f, 0.8f))))
    }

    @Test fun circle() {
        assertEquals(GestureKind.CIRCLE, classify(Shapes.circle()[0].points))
    }

    @Test fun zigzag() {
        assertEquals(GestureKind.ZIGZAG, classify(polyline(Shapes.zigzag()[0].points)))
    }

    @Test fun wave() {
        assertEquals(GestureKind.WAVE, classify(Shapes.wave()[0].points))
    }

    @Test fun denseScribble_isScribble() {
        val v = listOf(
            Pt(0.4f, 0.4f), Pt(0.6f, 0.45f), Pt(0.4f, 0.5f), Pt(0.6f, 0.55f), Pt(0.4f, 0.6f),
            Pt(0.6f, 0.62f), Pt(0.4f, 0.4f), Pt(0.6f, 0.5f), Pt(0.4f, 0.55f), Pt(0.6f, 0.4f),
        )
        assertEquals(GestureKind.SCRIBBLE, classify(polyline(v, 10)))
    }

    @Test fun singleArc_isCurve() {
        val arc = (0..40).map { i ->
            Pt(0.2f + 0.6f * i / 40f, 0.7f - 0.4f * sin(PI.toFloat() * i / 40f))
        }
        assertEquals(GestureKind.CURVE, classify(arc))
    }
}
