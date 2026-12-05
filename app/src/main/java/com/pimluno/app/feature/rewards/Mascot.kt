package com.pimluno.app.feature.rewards

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext

private val Body = Color(0xFFFFC23C)
private val Ink = Color(0xFF2B2250)
private val Purple = Color(0xFF6C4BD1)
private val Mint = Color(0xFF3CCFA0)
private val Blue = Color(0xFF3B6FD4)

/**
 * Pim, la mascota: una lunita redonda y amable. No tiene hambre, sueno ni estados de "descuido":
 * nunca se pone triste por no jugar. Crece con las estrellas (stage 1..3) y se viste con los
 * accesorios de los mundos abiertos. `lift` (0..1) la hace saltar un poquito.
 */
@Composable
fun Mascot(stage: Int, accessory: String, lift: Float, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val allowMotion = remember { animationsEnabled(ctx) }
    val idle = if (allowMotion) {
        val transition = rememberInfiniteTransition(label = "pim")
        val bob by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "bob",
        )
        bob
    } else {
        0.5f
    }

    Canvas(modifier.aspectRatio(1f)) {
        val w = size.width
        val r = w * 0.30f
        val c = Offset(w / 2f, w * 0.58f - idle * w * 0.02f - lift * w * 0.08f)

        // cuerpo
        drawCircle(Body, r, c)
        if (stage >= 2) {
            drawCircle(Color(0xFFFF9E80).copy(alpha = 0.6f), r * 0.14f, Offset(c.x - r * 0.52f, c.y + r * 0.18f))
            drawCircle(Color(0xFFFF9E80).copy(alpha = 0.6f), r * 0.14f, Offset(c.x + r * 0.52f, c.y + r * 0.18f))
        }
        // ojos y sonrisa (siempre contenta)
        drawCircle(Ink, r * 0.09f, Offset(c.x - r * 0.33f, c.y - r * 0.1f))
        drawCircle(Ink, r * 0.09f, Offset(c.x + r * 0.33f, c.y - r * 0.1f))
        drawArc(
            color = Ink,
            startAngle = 25f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.3f, c.y - r * 0.05f),
            size = Size(r * 0.6f, r * 0.5f),
            style = Stroke(width = r * 0.07f, cap = StrokeCap.Round),
        )
        if (stage >= 3) drawCircle(Mint, r * 0.12f, Offset(c.x + r * 1.05f, c.y - r * 0.95f))

        when (accessory) {
            "hat" -> {
                val hat = Path().apply {
                    moveTo(c.x, c.y - r * 1.6f)
                    lineTo(c.x - r * 0.45f, c.y - r * 0.85f)
                    lineTo(c.x + r * 0.45f, c.y - r * 0.85f)
                    close()
                }
                drawPath(hat, Purple)
                drawCircle(Mint, r * 0.1f, Offset(c.x, c.y - r * 1.62f))
            }
            "antenna" -> {
                drawLine(Ink, Offset(c.x, c.y - r), Offset(c.x, c.y - r * 1.4f), strokeWidth = r * 0.06f, cap = StrokeCap.Round)
                drawCircle(Mint, r * 0.13f, Offset(c.x, c.y - r * 1.45f))
            }
            "goggles" -> {
                val ring = Stroke(width = r * 0.06f)
                drawCircle(Blue, r * 0.2f, Offset(c.x - r * 0.33f, c.y - r * 0.1f), style = ring)
                drawCircle(Blue, r * 0.2f, Offset(c.x + r * 0.33f, c.y - r * 0.1f), style = ring)
                drawLine(Blue, Offset(c.x - r * 0.13f, c.y - r * 0.1f), Offset(c.x + r * 0.13f, c.y - r * 0.1f), strokeWidth = r * 0.06f)
            }
        }
    }
}
