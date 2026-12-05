package com.pimluno.app.feature.rewards

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pimluno.app.R
import com.pimluno.app.core.audio.SoundPlayer
import com.pimluno.app.domain.rewards.RewardOutcome
import com.pimluno.app.domain.sound.ToneSynth
import kotlinx.coroutines.delay

private val Sun = Color(0xFFFFC23C)

/**
 * Celebracion CALMADA: una tarjeta suave que sube y se desvanece en ~1,5 s. Sin destellos, sin
 * parpadeo, sin confeti ni sacudidas, y no bloquea los toques (el nino puede seguir jugando).
 * Si el sistema tiene las animaciones desactivadas, aparece quieta.
 */
@Composable
fun CelebrationOverlay(outcome: RewardOutcome, animate: Boolean, key: Int, onDone: () -> Unit) {
    val progress = remember(key) { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(key) {
        if (animate) progress.animateTo(1f, tween(1500, easing = FastOutSlowInEasing))
        delay(if (outcome.newWorlds.isNotEmpty()) 1800L else 500L)
        onDone()
    }
    val worldName = outcome.newWorlds.lastOrNull()?.let { stringResource(it.nameRes()) }
    val gained = outcome.starsAwarded

    Box(Modifier.fillMaxSize().padding(top = 96.dp), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .graphicsLayer {
                    val p = progress.value
                    translationY = -36.dp.toPx() * p
                    alpha = if (animate) (1f - 0.7f * p * p) else 1f
                }
                .background(Color.White.copy(alpha = 0.94f), RoundedCornerShape(28.dp))
                .padding(horizontal = 32.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (gained > 0) {
                Text("★".repeat(gained.coerceAtMost(6)), color = Sun, fontSize = 36.sp)
                Text(
                    stringResource(R.string.celebrate_great),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            } else {
                Text(
                    stringResource(R.string.celebrate_practice),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (worldName != null) {
                Text(
                    stringResource(R.string.world_unlocked, worldName),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/**
 * Envuelve una pantalla y le entrega `celebrate(outcome, big)`: reproduce un sonido suave y
 * muestra la celebracion encima, sin interrumpir la pantalla de debajo.
 */
@Composable
fun CelebrationHost(sound: SoundPlayer, content: @Composable (celebrate: (RewardOutcome, Boolean) -> Unit) -> Unit) {
    var current by remember { mutableStateOf<RewardOutcome?>(null) }
    var epoch by remember { mutableIntStateOf(0) }
    val ctx = LocalContext.current
    Box(Modifier.fillMaxSize()) {
        content { outcome, big ->
            sound.play(
                when {
                    big -> ToneSynth.JOURNEY
                    outcome.starsAwarded > 0 -> ToneSynth.STAR
                    else -> ToneSynth.CORRECT
                },
            )
            current = outcome
            epoch++
        }
        current?.let { o ->
            CelebrationOverlay(o, animate = animationsEnabled(ctx), key = epoch, onDone = { current = null })
        }
    }
}
