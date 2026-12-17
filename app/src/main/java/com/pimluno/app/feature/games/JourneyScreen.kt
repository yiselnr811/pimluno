package com.pimluno.app.feature.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pimluno.app.R
import com.pimluno.app.core.audio.SoundPlayer
import com.pimluno.app.core.audio.SpeechPlayer
import com.pimluno.app.domain.games.GamePlanner
import com.pimluno.app.domain.learning.ContentLibrary
import com.pimluno.app.domain.rewards.GameId
import com.pimluno.app.domain.rewards.World
import com.pimluno.app.feature.rewards.nameRes
import kotlin.random.Random

private val Ink = Color(0xFF2B2250)

/**
 * La Oruga Aventurera y El Cohete de las Letras comparten el mismo esqueleto: un viaje de pocas
 * preguntas variadas. Cada acierto hace avanzar la escena; al final se celebra con calma y se
 * otorgan estrellas. No hay vidas, puntuacion, tiempo ni forma de "perder".
 */
@Composable
fun JourneyScreen(
    game: GameId,
    library: ContentLibrary,
    language: String,
    speech: SpeechPlayer,
    sound: SoundPlayer,
    onJourneyDone: () -> Unit,
    onBack: () -> Unit,
) {
    var attempt by remember { mutableIntStateOf(0) }
    val plan = remember(attempt, library, language) {
        val planner = GamePlanner(library, Random(System.nanoTime()), language)
        if (game == GameId.CATERPILLAR) planner.caterpillar() else planner.rocket()
    }
    var index by remember(attempt) { mutableIntStateOf(0) }
    val finished = plan.isNotEmpty() && index >= plan.size

    LaunchedEffect(finished, attempt) { if (finished) onJourneyDone() }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth()) { TextButton(onClick = onBack) { Text(stringResource(R.string.back)) } }
        Text(
            stringResource(if (game == GameId.CATERPILLAR) R.string.act_caterpillar else R.string.act_rocket),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))

        if (plan.isEmpty()) {
            Text(stringResource(R.string.coming_soon_body), style = MaterialTheme.typography.bodyLarge)
        } else {
            if (game == GameId.CATERPILLAR) {
                CaterpillarScene(index, plan.size, finished)
            } else {
                RocketScene(index, plan.size, finished)
            }
            Spacer(Modifier.height(12.dp))
            if (!finished) {
                key(attempt, index) {
                    RoundPlayer(plan[index], speech, sound, onSolved = { index++ })
                }
            } else {
                Text(
                    stringResource(if (game == GameId.CATERPILLAR) R.string.journey_done_cat else R.string.journey_done_rocket),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { attempt++ }) { Text(stringResource(R.string.btn_again)) }
                    OutlinedButton(onClick = onBack) { Text(stringResource(R.string.back)) }
                }
            }
        }
    }
}

@Composable
private fun CaterpillarScene(index: Int, total: Int, done: Boolean) {
    val pos by animateFloatAsState(
        targetValue = if (done) 1f else index / total.toFloat(),
        animationSpec = tween(700),
        label = "cat",
    )
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFE6F6D8)),
    ) {
        val w = size.width
        val h = size.height
        val pad = 40.dp.toPx()
        fun xAt(f: Float) = pad + f * (w - 2 * pad)
        for (i in 0..total) {
            val f = i / total.toFloat()
            drawCircle(
                if (f <= pos + 0.001f) Color(0xFF7BC74D) else Color(0xFFB9E3A0),
                14.dp.toPx(),
                Offset(xAt(f), h * 0.82f),
            )
        }
        if (!done) {
            val hx = xAt(pos)
            val y = h * 0.55f
            for (s in 5 downTo 1) drawCircle(Color(0xFF3CCFA0), 16.dp.toPx(), Offset(hx - s * 22.dp.toPx(), y))
            drawCircle(Color(0xFF2F8F83), 20.dp.toPx(), Offset(hx, y))
            drawCircle(Color.White, 6.dp.toPx(), Offset(hx + 6.dp.toPx(), y - 6.dp.toPx()))
            drawCircle(Ink, 3.dp.toPx(), Offset(hx + 7.dp.toPx(), y - 6.dp.toPx()))
        } else {
            val cx = w / 2f
            val cy = h * 0.5f
            drawOval(Color(0xFFFFC23C), Offset(cx - 70.dp.toPx(), cy - 44.dp.toPx()), Size(66.dp.toPx(), 72.dp.toPx()))
            drawOval(Color(0xFFFFC23C), Offset(cx + 4.dp.toPx(), cy - 44.dp.toPx()), Size(66.dp.toPx(), 72.dp.toPx()))
            drawOval(Color(0xFFD94A5A), Offset(cx - 52.dp.toPx(), cy + 2.dp.toPx()), Size(48.dp.toPx(), 44.dp.toPx()))
            drawOval(Color(0xFFD94A5A), Offset(cx + 4.dp.toPx(), cy + 2.dp.toPx()), Size(48.dp.toPx(), 44.dp.toPx()))
            drawOval(Ink, Offset(cx - 4.dp.toPx(), cy - 30.dp.toPx()), Size(8.dp.toPx(), 70.dp.toPx()))
        }
    }
}

@Composable
private fun RocketScene(index: Int, total: Int, done: Boolean) {
    val pos by animateFloatAsState(
        targetValue = if (done) 1f else index / total.toFloat(),
        animationSpec = tween(800),
        label = "rocket",
    )
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF1E2A5E)),
    ) {
        val w = size.width
        val h = size.height
        for (i in 0 until 18) {
            val x = ((i * 53) % 100) / 100f * w
            val y = ((i * 37 + 11) % 100) / 100f * h
            drawCircle(Color.White.copy(alpha = 0.6f), (1.5f + (i % 3) * 0.5f).dp.toPx(), Offset(x, y))
        }
        drawCircle(Color(0xFF8E6CF0), 26.dp.toPx(), Offset(w * 0.8f, h * 0.2f))

        val cx = w * 0.4f
        val bottom = h * 0.80f
        val top = h * 0.32f
        val cy = bottom + (top - bottom) * pos
        val u = 1.dp.toPx()
        drawOval(Color.White, Offset(cx - 14 * u, cy - 34 * u), Size(28 * u, 68 * u))
        val nose = Path().apply {
            moveTo(cx, cy - 54 * u); lineTo(cx - 14 * u, cy - 28 * u); lineTo(cx + 14 * u, cy - 28 * u); close()
        }
        drawPath(nose, Color(0xFFD94A5A))
        val finL = Path().apply {
            moveTo(cx - 14 * u, cy + 8 * u); lineTo(cx - 26 * u, cy + 38 * u); lineTo(cx - 14 * u, cy + 30 * u); close()
        }
        val finR = Path().apply {
            moveTo(cx + 14 * u, cy + 8 * u); lineTo(cx + 26 * u, cy + 38 * u); lineTo(cx + 14 * u, cy + 30 * u); close()
        }
        drawPath(finL, Color(0xFFD94A5A))
        drawPath(finR, Color(0xFFD94A5A))
        drawCircle(Color(0xFF3B6FD4), 7 * u, Offset(cx, cy - 8 * u))
        val flame = Path().apply {
            moveTo(cx - 8 * u, cy + 34 * u); lineTo(cx + 8 * u, cy + 34 * u); lineTo(cx, cy + 52 * u); close()
        }
        drawPath(flame, Color(0xFFFFB347))
    }
}

/** Mundo todavia cerrado: invitacion amable, sin presion ni tiempo. */
@Composable
fun LockedWorldScreen(world: World, stars: Int, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(world.nameRes()), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.world_locked_title), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            stringResource(R.string.world_locked_body),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp),
        )
        Text(stringResource(R.string.world_stars_needed, (world.starsRequired - stars).coerceAtLeast(0)))
        Spacer(Modifier.height(16.dp))
        Button(onClick = onBack) { Text(stringResource(R.string.back)) }
    }
}
