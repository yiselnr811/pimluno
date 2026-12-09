package com.pimluno.app.feature.rewards

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.pimluno.app.domain.rewards.Ambience
import com.pimluno.app.domain.rewards.Ambiences
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pimluno.app.R
import com.pimluno.app.core.audio.SoundPlayer
import com.pimluno.app.core.audio.SpeechPlayer
import com.pimluno.app.core.audio.currentLanguage
import com.pimluno.app.domain.rewards.RewardState
import com.pimluno.app.domain.rewards.Worlds
import com.pimluno.app.domain.sound.ToneSynth

private val Sun = Color(0xFFFFC23C)
private val EmptyStar = Color(0xFFCCC4E0)

/** Pim, la coleccion de estrellas, los mundos y los ajustes de sonido. Sin rankings ni comparaciones. */
@Composable
fun PimScreen(
    state: RewardState,
    speech: SpeechPlayer,
    sound: SoundPlayer,
    onBack: () -> Unit,
    onAccessory: (String) -> Unit,
    onSound: (Boolean) -> Unit,
    ambience: Ambience,
    companion: Ambience,
    onAmbience: (String) -> Unit,
    onCompanion: (String) -> Unit,
) {
    val lang = currentLanguage()
    val hello = stringResource(R.string.pim_hello)
    val lift = remember { Animatable(0f) }
    var bounce by remember { mutableIntStateOf(0) }
    LaunchedEffect(bounce) {
        if (bounce > 0) {
            lift.animateTo(1f, tween(220))
            lift.animateTo(0f, tween(260))
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth()) { TextButton(onClick = onBack) { Text(stringResource(R.string.back)) } }

        Mascot(
            stage = state.mascotStage,
            accessory = state.accessory,
            lift = lift.value,
            modifier = Modifier.size(220.dp).clickable {
                bounce++
                sound.play(ToneSynth.TAP)
                speech.speak(hello, lang)
            },
        )

        Scene(ambience, companion)

        Text(
            "★ ${state.stars}",
            color = Sun,
            fontSize = 40.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(8.dp))

        // ---- Ambientes y mascotas: se abren junto con su mundo ----
        WorldChoices(state.stars, ambience.worldId, { it.scene }, onAmbience)
        WorldChoices(state.stars, companion.worldId, { it.companion }, onCompanion)

        // ---- Look de Pim ----
        val accessories = Worlds.accessories(state.stars)
        if (accessories.isNotEmpty()) {
            Text(stringResource(R.string.pim_outfit), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (id in listOf("") + accessories) {
                    val label: @Composable () -> Unit = { Text(stringResource(accessoryNameRes(id)), maxLines = 1) }
                    if (state.accessory == id) {
                        Button(onClick = { onAccessory(id) }, modifier = Modifier.weight(1f)) { label() }
                    } else {
                        OutlinedButton(onClick = { onAccessory(id) }, modifier = Modifier.weight(1f)) { label() }
                    }
                }
            }
        }

        // ---- Coleccion de estrellas ----
        Text(stringResource(R.string.pim_stars_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        StarGrid(state.stars)
        Spacer(Modifier.height(12.dp))

        // ---- Mundos ----
        Text(stringResource(R.string.pim_worlds_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        val next = Worlds.next(state.stars)
        for (world in Worlds.all) {
            val open = state.stars >= world.starsRequired
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text(stringResource(world.nameRes()), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (open) {
                        Text("✓ " + stringResource(R.string.world_open))
                    } else {
                        Text(stringResource(R.string.world_stars_needed, world.starsRequired - state.stars))
                        if (world.id == next?.id) {
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (state.stars / world.starsRequired.toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }

        // ---- Sonido ----
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.pim_sound), style = MaterialTheme.typography.titleMedium)
            Switch(checked = state.soundOn, onCheckedChange = onSound)
        }
    }
}

@Composable
private fun StarGrid(stars: Int) {
    val slots = (maxOf(30, (stars / 10 + 1) * 10)).coerceAtMost(100)
    for (row in (0 until slots).chunked(10)) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            for (i in row) {
                Text(if (i < stars) "★" else "☆", color = if (i < stars) Sun else EmptyStar, fontSize = 24.sp)
            }
        }
    }
    if (stars > slots) Text("+${stars - slots} ★", color = Sun, fontSize = 20.sp)
}

@Composable
private fun WorldChoices(stars: Int, selected: String, icon: (Ambience) -> String, onPick: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (option in Ambiences.all) {
            val open = Worlds.isUnlocked(option.worldId, stars)
            val label = if (open) icon(option) else "🔒"
            val name = stringResource(Worlds.all.first { it.id == option.worldId }.nameRes())
            val described = Modifier.weight(1f).semantics { contentDescription = "$name $label" }
            if (option.worldId == selected) {
                Button(onClick = { onPick(option.worldId) }, modifier = described) { Text(label, fontSize = 24.sp) }
            } else {
                OutlinedButton(
                    onClick = { onPick(option.worldId) },
                    enabled = open,
                    modifier = described,
                ) { Text(label, fontSize = 24.sp) }
            }
        }
    }
}

/** Escenario dibujado del mundo; la mascota flota si las animaciones estan activadas. */
@Composable
private fun Scene(ambience: Ambience, companion: Ambience) {
    val context = LocalContext.current
    val moving = remember { animationsEnabled(context) }
    val float = remember { Animatable(0f) }
    LaunchedEffect(moving) {
        while (moving) {
            float.animateTo(-10f, tween(1200))
            float.animateTo(0f, tween(1200))
        }
    }
    Box(Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val ground = when (ambience.worldId) {
                "space" -> Color(0xFF9C91D9)
                "ocean" -> Color(0xFF4FB3E8)
                "forest" -> Color(0xFF5E9E6E)
                else -> Color(0xFF9CCC65)
            }
            for (i in 0..4) {
                drawCircle(ground, size.width * 0.18f, Offset(size.width * i / 4f, size.height + size.width * 0.08f))
            }
        }
        Text(ambience.scene, fontSize = 40.sp, modifier = Modifier.align(Alignment.TopStart))
        Text(companion.companion, fontSize = 64.sp, modifier = Modifier.offset(y = float.value.dp))
    }
}
