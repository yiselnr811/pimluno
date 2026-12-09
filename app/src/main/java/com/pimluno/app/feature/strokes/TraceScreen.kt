package com.pimluno.app.feature.strokes

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pimluno.app.R
import com.pimluno.app.domain.strokes.ArrowMode
import com.pimluno.app.domain.strokes.Difficulty
import com.pimluno.app.domain.strokes.Feedback
import com.pimluno.app.domain.strokes.GuidePath
import com.pimluno.app.domain.strokes.SessionResult
import com.pimluno.app.domain.strokes.StrokeExercise
import com.pimluno.app.domain.strokes.StrokeTracker
import com.pimluno.app.domain.strokes.TraceSession
import kotlinx.coroutines.delay

private val Purple = Color(0xFF6C4BD1)
private val Mint = Color(0xFF3CCFA0)
private val Sun = Color(0xFFFFC23C)
private val InkColor = Color(0xFF2B2250)

@Composable
fun TraceScreen(
    exercise: StrokeExercise,
    difficulty: Difficulty,
    onFinished: (SessionResult) -> Unit,
    onBack: () -> Unit,
) {
    var attempt by remember { mutableIntStateOf(0) }
    val session = remember(attempt) { TraceSession(exercise.strokes, difficulty) }
    val inks = remember(attempt) { mutableListOf<InkStroke>() }
    var tick by remember(attempt) { mutableIntStateOf(0) }
    var idleHint by remember(attempt) { mutableStateOf(false) }
    var reported by remember(attempt) { mutableStateOf(false) }

    // Si el nino se detiene mucho rato, se ofrece ayuda (demostracion con la flecha). Nunca un error.
    LaunchedEffect(tick, attempt) {
        idleHint = false
        delay(6000)
        idleHint = true
    }
    LaunchedEffect(tick) {
        if (session.finished && !reported) {
            reported = true
            session.outcome?.let(onFinished)
        }
    }

    val observedTick = tick // suscribe la composicion a los cambios del motor
    val hintOn = !session.finished && (session.feedback == Feedback.HINT || idleHint)

    val infinite = rememberInfiniteTransition(label = "trace")
    val pulse by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
            Text(
                stringResource(exercise.titleRes),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(64.dp))
        }
        Text(
            text = stringResource(if (hintOn) Feedback.HINT.textRes() else session.feedback.textRes()),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().height(64.dp).padding(vertical = 8.dp),
        )

        Box(
            Modifier
                // Cuadrado que cabe en el alto libre: los botones no se salen de la pantalla.
                .weight(1f, fill = false)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .touchStrokes(
                    key = session,
                    onDown = { p ->
                        val s = InkStroke(InkColor.copy(alpha = 0.8f))
                        s.points.add(p)
                        inks.add(s)
                        session.down(p)
                        tick++
                    },
                    onMove = { p ->
                        inks.lastOrNull()?.points?.add(p)
                        session.move(p)
                        tick++
                    },
                    onUp = {
                        session.up()
                        tick++
                    },
                ),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width + observedTick * 0f
                val lastStroke = exercise.strokes.lastIndex

                exercise.strokes.forEachIndexed { i, g ->
                    val done = i < session.index || (session.finished && i == lastStroke)
                    val a = if (done) 0.5f else difficulty.guideAlpha
                    // Franja ancha = zona donde el trazo es valido (tolerancia visible).
                    drawPolyline(g.points, w, Purple.copy(alpha = 0.10f * a), difficulty.tolerance * 2f * w)
                    drawPolyline(g.points, w, Purple.copy(alpha = 0.35f * a), 3.dp.toPx(), dashed = true)
                    if (done) {
                        drawPolyline(g.points, w, Mint, 12.dp.toPx())
                    } else if (i == session.index) {
                        val t = session.tracker
                        for (k in 0 until StrokeTracker.SEGMENTS) {
                            if (t.isCovered(k)) {
                                val from = k / StrokeTracker.SEGMENTS.toFloat()
                                val to = (k + 1) / StrokeTracker.SEGMENTS.toFloat()
                                drawPolyline(g.slice(from, to), w, Mint, 12.dp.toPx())
                            }
                        }
                    }
                }

                if (!session.finished) {
                    val g = exercise.strokes[session.index]
                    val t = session.tracker
                    if (!t.started) {
                        val c = g.points.first()
                        val center = Offset(c.x * w, c.y * w)
                        drawCircle(Sun.copy(alpha = 0.35f), difficulty.startRadius * w * pulse * 1.25f, center)
                        drawCircle(Sun, difficulty.startRadius * w * 0.7f * pulse, center)
                        drawCircle(Color.White, difficulty.startRadius * w * 0.25f, center)
                    } else {
                        val c = g.pointAt(t.contiguous)
                        val center = Offset(c.x * w, c.y * w)
                        drawCircle(Sun.copy(alpha = 0.35f), 0.075f * w * pulse, center)
                        drawCircle(Sun, 0.05f * w * pulse, center)
                    }
                    val arrowVisible = when (difficulty.arrowMode) {
                        ArrowMode.ALWAYS -> true
                        ArrowMode.START_ONLY -> !t.started
                        ArrowMode.HINT_ONLY -> false
                    } || hintOn
                    if (arrowVisible) drawArrows(g, t.contiguous, phase, w, Purple)
                }

                for (ink in inks) {
                    val pts = ink.points
                    if (pts.size == 1) {
                        drawCircle(ink.color, 5.dp.toPx(), Offset(pts[0].x * w, pts[0].y * w))
                    } else {
                        drawPolyline(pts, w, ink.color, 10.dp.toPx())
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        val outcome = session.outcome
        if (session.finished && outcome != null) {
            Text(
                text = if (outcome.mastered) "★★★" else "★",
                fontSize = 44.sp,
                color = Sun,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { attempt++ }) { Text(stringResource(R.string.btn_again)) }
                OutlinedButton(onClick = onBack) { Text(stringResource(R.string.back)) }
            }
        }
    }
}

/** Tres flechas que se desplazan por el camino desde el punto de continuacion, mostrando la direccion. */
private fun DrawScope.drawArrows(g: GuidePath, from: Float, phase: Float, side: Float, color: Color) {
    val span = 0.28f
    for (k in 0..2) {
        val s = (from + phase * span - k * 0.07f).coerceIn(from.coerceAtMost(1f), 1f)
        val c = g.pointAt(s)
        val center = Offset(c.x * side, c.y * side)
        val r = 0.045f * side
        val tri = Path().apply {
            moveTo(center.x + r, center.y)
            lineTo(center.x - r * 0.7f, center.y - r * 0.8f)
            lineTo(center.x - r * 0.7f, center.y + r * 0.8f)
            close()
        }
        val degrees = Math.toDegrees(g.angleAt(s).toDouble()).toFloat()
        rotate(degrees = degrees, pivot = center) {
            drawPath(tri, color.copy(alpha = 1f - 0.3f * k))
        }
    }
}
