package com.pimluno.app.feature.learning

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pimluno.app.R
import com.pimluno.app.core.audio.SpeechPlayer
import com.pimluno.app.core.audio.currentLanguage
import com.pimluno.app.domain.learning.Concept
import com.pimluno.app.domain.learning.Concepts
import kotlin.random.Random

/** Colores y formas: escucha el nombre y toca la figura. Sin castigos. */
@Composable
fun ConceptGameScreen(pool: List<Concept>, speech: SpeechPlayer, onBack: () -> Unit, onLearned: (String) -> Unit) {
    val lang = currentLanguage()
    var round by remember(pool) { mutableStateOf(Concepts.round(pool, null, Random.Default)) }
    var picked by remember(round) { mutableStateOf<String?>(null) }
    val solved = picked == round.target.id
    val name = round.target.name.get(lang)

    // Dice la consigna sola: no hace falta saber leer.
    LaunchedEffect(round, lang) { speech.speak(name, lang) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Text(stringResource(R.string.back))
        }
        Button(onClick = { speech.speak(name, lang) }) { Text("🔊 $name", fontSize = 28.sp) }
        round.options.forEach { option ->
            OutlinedButton(
                onClick = {
                    picked = option.id
                    if (option.id == round.target.id) onLearned(option.id)
                    val praise = if (option.id != round.target.id) "" else if (lang == "es") "¡Muy bien! " else "Well done! "
                    speech.speak(praise + option.name.get(lang), lang)
                },
                enabled = !solved,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .semantics { contentDescription = option.name.get(lang) },
            ) {
                Text(option.symbol, fontSize = 64.sp, color = Color(option.color))
            }
        }
        if (picked != null) {
            val message = if (solved) {
                if (lang == "es") "¡Muy bien! ⭐" else "Well done! ⭐"
            } else {
                if (lang == "es") "Probemos otra vez" else "Let's try again"
            }
            Text(message, style = MaterialTheme.typography.headlineSmall)
        }
        if (solved) {
            Button(onClick = { round = Concepts.round(pool, round.target.id, Random.Default) }) {
                Text(stringResource(R.string.btn_next))
            }
        }
    }
}
