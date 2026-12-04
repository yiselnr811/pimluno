package com.pimluno.app.domain.strokes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuidePathTest {
    @Test fun length_andPointAt() {
        assertEquals(0.7f, verticalGuide.length, 1e-5f)
        val mid = verticalGuide.pointAt(0.5f)
        assertEquals(0.5f, mid.x, 1e-5f)
        assertEquals(0.5f, mid.y, 1e-5f)
    }

    @Test fun project_onLine() {
        val r = verticalGuide.project(Pt(0.6f, 0.5f), 0f, 1f)
        assertEquals(0.5f, r.s, 1e-4f)
        assertEquals(0.1f, r.dist, 1e-4f)
    }

    @Test fun project_windowDisambiguatesClosedPath() {
        val circle = Shapes.circle()[0]
        val start = circle.points.first() // inicio y final coinciden en un circulo
        val early = circle.project(start, 0f, 0.1f)
        val late = circle.project(start, 0.9f, 1f)
        assertTrue(early.s < 0.05f)
        assertTrue(late.s > 0.95f)
    }

    @Test fun slice_returnsOrderedPoints() {
        val zig = Shapes.zigzag()[0]
        val part = zig.slice(0.2f, 0.8f)
        assertTrue(part.size >= 3)
        assertTrue(zig.slice(0.5f, 0.5f).isEmpty())
    }
}
