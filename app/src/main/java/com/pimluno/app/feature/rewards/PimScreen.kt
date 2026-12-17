package com.pimluno.app.feature.rewards

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pimluno.app.R
import com.pimluno.app.core.audio.SoundPlayer
import com.pimluno.app.core.audio.SpeechPlayer
import com.pimluno.app.core.audio.currentLanguage
import com.pimluno.app.domain.rewards.Ambience
import com.pimluno.app.domain.rewards.Ambiences
import com.pimluno.app.domain.rewards.RewardState
import com.pimluno.app.domain.rewards.Worlds
import com.pimluno.app.domain.sound.ToneSynth

private val Sun = Color(0xFFFFC23C)
private val EmptyStar = Color(0xFFCCC4E0)
private val CardInk = Color(0xFF2B2250)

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
    discoveries: Set<String>,
    onDiscover: (String) -> Unit,
) {
    val lang = currentLanguage()
    val petGreeting = stringResource(petGreetingRes(companion.worldId))
    var petMessage by remember(petGreeting) { mutableStateOf(petGreeting) }
    val lift = remember { Animatable(0f) }
    var bounce by remember { mutableIntStateOf(0) }
    LaunchedEffect(bounce) {
        if (bounce > 0) {
            lift.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 420f))
            lift.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 320f))
        }
    }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth()) {
            TextButton(onClick = onBack) { Text("←  " + stringResource(R.string.back)) }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.94f)),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.pim_hello), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(petMessage, modifier = Modifier.padding(top = 4.dp, bottom = 6.dp), style = MaterialTheme.typography.bodyLarge, color = CardInk, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
                Scene(
                    ambience = ambience,
                    companion = companion,
                    lift = lift.value,
                    onPet = {
                        bounce++
                        sound.play(ToneSynth.TAP)
                        petMessage = petGreeting
                        speech.speak(petGreeting, lang)
                    },
                )
                WorldAdventure(
                    worldId = ambience.worldId,
                    discoveries = discoveries,
                    onDiscover = { id ->
                        onDiscover(id)
                        sound.play(ToneSynth.TAP)
                    },
                    onSpeak = { phrase -> speech.speak(phrase, lang) },
                )
                Text("★ ${state.stars}", color = Sun, fontSize = 38.sp, fontWeight = FontWeight.ExtraBold)
                Text(stringResource(R.string.pim_stars_encouragement), color = CardInk, textAlign = TextAlign.Center)
            }
        }

        Spacer(Modifier.height(18.dp))
        WorldChoices(
            title = stringResource(R.string.pim_choose_world),
            stars = state.stars,
            selected = ambience.worldId,
            showPet = false,
            onPick = onAmbience,
        )
        Spacer(Modifier.height(14.dp))
        WorldChoices(
            title = stringResource(R.string.pim_choose_friend),
            stars = state.stars,
            selected = companion.worldId,
            showPet = true,
            onPick = onCompanion,
        )

        val accessories = Worlds.accessories(state.stars)
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.pim_outfit), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (id in listOf("") + accessories) {
                val label = stringResource(accessoryNameRes(id))
                if (state.accessory == id) {
                    Button(onClick = { onAccessory(id) }, modifier = Modifier.weight(1f)) {
                        Text(label, maxLines = 1)
                    }
                } else {
                    OutlinedButton(onClick = { onAccessory(id) }, modifier = Modifier.weight(1f)) {
                        Text(label, maxLines = 1)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.pim_stars_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        StarGrid(state.stars)

        Spacer(Modifier.height(14.dp))
        Text(stringResource(R.string.pim_worlds_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        val next = Worlds.next(state.stars)
        for (world in Worlds.all) {
            val open = state.stars >= world.starsRequired
            Card(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (open) Color.White else Color(0xFFF0EDF5),
                ),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(worldEmblemDrawableRes(world.id)),
                            contentDescription = null,
                            modifier = Modifier.size(42.dp),
                        )
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(stringResource(world.nameRes()), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                if (open) stringResource(R.string.world_open)
                                else stringResource(R.string.world_stars_needed, world.starsRequired - state.stars),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        Text(if (open) "✓" else "🔒", fontSize = 22.sp)
                    }
                    if (!open && world.id == next?.id) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (state.stars / world.starsRequired.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.pim_sound), style = MaterialTheme.typography.titleMedium)
            Switch(checked = state.soundOn, onCheckedChange = onSound)
        }
    }
}

@Composable
private fun WorldAdventure(
    worldId: String,
    discoveries: Set<String>,
    onDiscover: (String) -> Unit,
    onSpeak: (String) -> Unit,
) {
    val title = stringResource(R.string.adventure_title)
    val instruction = stringResource(R.string.adventure_instruction)
    val lesson = stringResource(
        when (worldId) {
            "garden" -> R.string.adventure_lesson_garden
            "forest" -> R.string.adventure_lesson_forest
            "space" -> R.string.adventure_lesson_space
            else -> R.string.adventure_lesson_ocean
        },
    )
    val items = when (worldId) {
        "garden" -> listOf(
            Triple("garden_flower", R.drawable.obj_flower, R.string.adventure_garden_flower),
            Triple("garden_bee", R.drawable.obj_bee, R.string.adventure_garden_bee),
            Triple("garden_butterfly", R.drawable.obj_butterfly, R.string.adventure_garden_butterfly),
        )
        "forest" -> listOf(
            Triple("forest_acorn", R.drawable.obj_acorn, R.string.adventure_forest_acorn),
            Triple("forest_leaf", R.drawable.obj_leaf, R.string.adventure_forest_leaf),
            Triple("forest_owl", R.drawable.obj_owl, R.string.adventure_forest_owl),
        )
        "space" -> listOf(
            Triple("space_star", R.drawable.obj_star, R.string.adventure_space_star),
            Triple("space_planet", R.drawable.obj_planet, R.string.adventure_space_planet),
            Triple("space_comet", R.drawable.obj_comet, R.string.adventure_space_comet),
        )
        else -> listOf(
            Triple("ocean_shell", R.drawable.obj_shell, R.string.adventure_ocean_shell),
            Triple("ocean_fish", R.drawable.obj_fish, R.string.adventure_ocean_fish),
            Triple("ocean_turtle", R.drawable.obj_turtle, R.string.adventure_ocean_turtle),
        )
    }
    Column(
        Modifier.fillMaxWidth().padding(top = 10.dp)
            .background(Color(0xFFFFF8E8), RoundedCornerShape(20.dp)).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = CardInk)
        Text(instruction, style = MaterialTheme.typography.bodySmall, color = CardInk, textAlign = TextAlign.Center)
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((id, illustrationRes, labelRes) in items) {
                val label = stringResource(labelRes)
                val found = id in discoveries
                Card(
                    onClick = {
                        onDiscover(id)
                        onSpeak("$label. $lesson")
                    },
                    modifier = Modifier.weight(1f).height(92.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (found) Color(0xFFDDF7E9) else Color.White),
                ) {
                    Column(
                        Modifier.fillMaxSize().padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Image(
                            painter = painterResource(illustrationRes),
                            contentDescription = label,
                            modifier = Modifier.size(42.dp),
                        )
                        Text(label, style = MaterialTheme.typography.labelSmall, color = CardInk, textAlign = TextAlign.Center, maxLines = 1)
                        Text(if (found) "✓" else "＋", color = if (found) Color(0xFF27845C) else CardInk, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Text(lesson, modifier = Modifier.padding(top = 7.dp), style = MaterialTheme.typography.bodyMedium, color = CardInk, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
        Text(stringResource(R.string.adventure_found, items.count { it.first in discoveries }, items.size), style = MaterialTheme.typography.labelMedium, color = CardInk)
    }
}

@Composable
private fun WorldChoices(
    title: String,
    stars: Int,
    selected: String,
    showPet: Boolean,
    onPick: (String) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        for (row in Ambiences.all.chunked(2)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (option in row) {
                    val open = Worlds.isUnlocked(option.worldId, stars)
                    val chosen = option.worldId == selected
                    val name = stringResource(Worlds.all.first { it.id == option.worldId }.nameRes())
                    val illustrationRes = if (showPet) companionDrawableRes(option.worldId) else worldEmblemDrawableRes(option.worldId)
                    val itemName = if (showPet) stringResource(companionNameRes(option.worldId)) else name
                    Card(
                        onClick = { if (open) onPick(option.worldId) },
                        enabled = open,
                        modifier = Modifier.weight(1f).height(112.dp)
                            .semantics { contentDescription = "$name, $itemName" },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                chosen -> Color(0xFFDDF7E9)
                                open -> Color.White
                                else -> Color(0xFFECEAF0)
                            },
                        ),
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            if (open) {
                                Image(
                                    painter = painterResource(illustrationRes),
                                    contentDescription = itemName,
                                    modifier = Modifier.size(48.dp),
                                )
                            } else {
                                Text("🔒", fontSize = 30.sp)
                            }
                            Text(
                                if (showPet) itemName else name,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = CardInk,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                            Text(
                                when {
                                    !open -> stringResource(R.string.world_stars_needed, (Worlds.all.first { it.id == option.worldId }.starsRequired - stars).coerceAtLeast(0))
                                    chosen -> stringResource(R.string.pim_selected)
                                    else -> stringResource(R.string.pim_tap_to_choose)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CardInk.copy(alpha = 0.75f),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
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
private fun Scene(
    ambience: Ambience,
    companion: Ambience,
    lift: Float,
    onPet: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val moving = remember { animationsEnabled(context) }
    val petAccessibility = stringResource(R.string.pet_tap_accessibility)
    val transition = rememberInfiniteTransition(label = "pet_idle")
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pet_bob",
    )
    val y = if (moving && companion.worldId == "garden") bob * -8f + lift * -14f else lift * -12f
    val sway = if (moving && companion.worldId == "forest") (bob - 0.5f) * 10f else 0f
    val turn = if (moving && companion.worldId == "space") (bob - 0.5f) * 18f else 0f
    val pulse = if (moving && companion.worldId == "ocean") 1f + bob * 0.055f else 1f
    val sky = Color(ambience.sky)
    val ground = when (ambience.worldId) {
        "garden" -> Color(0xFFDDF2C9)
        "forest" -> Color(0xFFC7E6D2)
        "space" -> Color(0xFF343B78)
        else -> Color(0xFFB7E6F2)
    }
    Box(
        Modifier.fillMaxWidth().height(178.dp)
            .background(sky, RoundedCornerShape(26.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(worldEmblemDrawableRes(ambience.worldId)),
            contentDescription = null,
            modifier = Modifier.align(Alignment.TopStart).padding(12.dp).size(54.dp),
        )
        Image(
            painter = painterResource(worldAccentDrawableRes(ambience.worldId)),
            contentDescription = null,
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).size(38.dp),
        )
        Box(Modifier.fillMaxWidth().height(42.dp).align(Alignment.BottomCenter).background(ground.copy(alpha = 0.72f)))
        Image(
            painter = painterResource(companionDrawableRes(companion.worldId)),
            contentDescription = petAccessibility,
            modifier = Modifier.size(94.dp).offset(x = sway.dp, y = y.dp).graphicsLayer {
                rotationZ = turn
                scaleX = pulse
                scaleY = pulse
            }.clickable(onClick = onPet)
                .semantics { contentDescription = petAccessibility },
        )
        Text(
            stringResource(companionNameRes(companion.worldId)) + "  ♥",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = CardInk,
        )
    }
}

private fun companionNameRes(worldId: String): Int = when (worldId) {
    "garden" -> R.string.pet_rabbit
    "forest" -> R.string.pet_fox
    "space" -> R.string.pet_alien
    else -> R.string.pet_octopus
}

private fun petGreetingRes(worldId: String): Int = when (worldId) {
    "garden" -> R.string.pet_greeting_rabbit
    "forest" -> R.string.pet_greeting_fox
    "space" -> R.string.pet_greeting_alien
    else -> R.string.pet_greeting_octopus
}

private fun companionDrawableRes(worldId: String): Int = when (worldId) {
    "garden" -> R.drawable.pet_rabbit
    "forest" -> R.drawable.pet_fox
    "space" -> R.drawable.pet_alien
    else -> R.drawable.pet_octopus
}

private fun worldEmblemDrawableRes(worldId: String): Int = when (worldId) {
    "garden" -> R.drawable.obj_flower
    "forest" -> R.drawable.obj_leaf
    "space" -> R.drawable.obj_planet
    else -> R.drawable.obj_shell
}

private fun worldAccentDrawableRes(worldId: String): Int = when (worldId) {
    "garden" -> R.drawable.obj_butterfly
    "forest" -> R.drawable.obj_owl
    "space" -> R.drawable.obj_comet
    else -> R.drawable.obj_fish
}
