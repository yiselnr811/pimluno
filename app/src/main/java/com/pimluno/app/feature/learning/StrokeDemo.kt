package com.pimluno.app.feature.learning

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pimluno.app.domain.strokes.GuidePath
import com.pimluno.app.feature.strokes.drawPolyline

/** Un color por trazo: el orden se ve por el color y por la animacion, sin necesidad de leer. */
internal val StrokePalette = listOf(
    Color(0xFFFFC23C),
    Color(0xFFD94A5A),
    Color(0xFF3B6FD4),
    Color(0xFF2F8F83),
)

private val Faint = Color(0xFF6C4BD1)

/**
 * Animacion en bucle que dibuja la letra/numero trazo a trazo, en el orden y la direccion
 * correctos, y hace una pausa con la figura completa antes de repetir.
 */
@Composable
fun StrokeDemo(strokes: List<GuidePath>, modifier: Modifier = Modifier) {
    val n = strokes.size
    val transition = rememberInfiniteTransition(label = "demo")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = (n + 1).toFloat(),
        animationSpec = infiniteRepeatable(tween(1400 * (n + 1), easing = LinearEasing), RepeatMode.Restart),
        label = "t",
    )
    Canvas(
        modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White),
    ) {
        val w = size.width
        strokes.forEachIndexed { i, g ->
            val color = StrokePalette[i % StrokePalette.size]
            drawPolyline(g.points, w, Faint.copy(alpha = 0.12f), 12.dp.toPx())
            val p = (t - i).coerceIn(0f, 1f)
            if (p > 0f) drawPolyline(g.slice(0f, p), w, color, 12.dp.toPx())
            val s = g.points.first()
            drawCircle(color, 9.dp.toPx(), Offset(s.x * w, s.y * w))
            drawCircle(Color.White, 3.dp.toPx(), Offset(s.x * w, s.y * w))
            if (p > 0f && p < 1f) {
                val c = g.pointAt(p)
                drawCircle(Faint, 8.dp.toPx(), Offset(c.x * w, c.y * w))
            }
        }
    }
}
