package com.pimluno.app.feature.strokes

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.pimluno.app.domain.strokes.Pt

/** Tinta del nino: puntos normalizados (lienzo cuadrado de lado 1). */
class InkStroke(val color: Color) {
    val points = mutableListOf<Pt>()
}

/**
 * Captura un gesto tactil completo (con muestras historicas para no perder detalle)
 * y lo entrega en coordenadas normalizadas. El lienzo debe ser cuadrado.
 */
@OptIn(ExperimentalComposeUiApi::class)
fun Modifier.touchStrokes(
    key: Any?,
    onDown: (Pt) -> Unit,
    onMove: (Pt) -> Unit,
    onUp: () -> Unit,
): Modifier = pointerInput(key) {
    awaitEachGesture {
        val side = size.width.toFloat().coerceAtLeast(1f)
        val down = awaitFirstDown(requireUnconsumed = false)
        down.consume()
        onDown(Pt(down.position.x / side, down.position.y / side))
        do {
            val event = awaitPointerEvent()
            // Solo cuenta el primer dedo: apoyar la palma u otro dedo no altera el trazo.
            for (change in event.changes) {
                if (change.id != down.id || !change.pressed) continue
                for (h in change.historical) onMove(Pt(h.position.x / side, h.position.y / side))
                onMove(Pt(change.position.x / side, change.position.y / side))
                change.consume()
            }
        } while (event.changes.any { it.id == down.id && it.pressed })
        onUp()
    }
}

fun DrawScope.drawPolyline(
    points: List<Pt>,
    side: Float,
    color: Color,
    width: Float,
    dashed: Boolean = false,
) {
    if (points.size < 2) return
    val path = Path()
    points.forEachIndexed { i, p ->
        val x = p.x * side
        val y = p.y * side
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = width,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(18f, 16f)) else null,
        ),
    )
}
