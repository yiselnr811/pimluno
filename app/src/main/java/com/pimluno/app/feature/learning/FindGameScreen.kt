package com.pimluno.app.feature.learning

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pimluno.app.R
import com.pimluno.app.core.audio.SpeechPlayer
import com.pimluno.app.core.audio.currentLanguage
import com.pimluno.app.domain.learning.LearningItem
import com.pimluno.app.domain.learning.PromptKind
import com.pimluno.app.domain.learning.Round
import com.pimluno.app.domain.learning.RoundGenerator
import kotlin.random.Random

private val CardPurple = Color(0xFF6C4BD1)
private val Mint = Color(0xFF3CCFA0)
private val Sun = Color(0xFFFFC23C)

/**
 * Juego de reconocimiento sin lectura: el nino oye un nombre, ve un objeto o ve una cantidad y
 * toca la letra/numero correcto. Equivocarse NUNCA resta nada: solo se atenua la tarjeta y se
 * anima a mirar otra vez. Las estrellas solo suben.
 */
@Composable
fun FindGameScreen(
    pool: List<LearningItem>,
    prompt: PromptKind,
    speech: SpeechPlayer,
    onBack: () -> Unit,
) {
    val generator = remember(pool, prompt) { RoundGenerator(pool, prompt, Random(System.nanoTime())) }
    if (!generator.canPlay) {
        Column(
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp),
        ) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
            Text(stringResource(R.string.coming_soon_body), style = MaterialTheme.typography.bodyLarge)
        }
    } else {
        FindGameContent(generator, prompt, speech, onBack)
    }
}

@Composable
private fun FindGameContent(
    generator: RoundGenerator,
    prompt: PromptKind,
    speech: SpeechPlayer,
    onBack: () -> Unit,
) {
    val lang = currentLanguage()
    var round by remember(generator) { mutableStateOf(generator.next()) }
    var solved by remember(round) { mutableStateOf(false) }
    var wrongKey by remember(round) { mutableStateOf<String?>(null) }
    var stars by remember(generator) { mutableIntStateOf(0) }

    LaunchedEffect(round, lang) {
        when (prompt) {
            PromptKind.HEAR_GLYPH -> speech.speak(round.target.speech.get(lang), lang)
            PromptKind.SEE_OBJECT -> round.target.words[lang]?.let { speech.speak(it.speech, lang) }
            PromptKind.SEE_QUANTITY -> Unit
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
            Spacer(Modifier.weight(1f))
            Text("★".repeat(stars.coerceAtMost(10)), color = Sun, style = MaterialTheme.typography.titleLarge)
        }

        PromptView(round, prompt, speech, lang)

        val message = when {
            solved -> R.string.find_correct
            wrongKey != null -> R.string.find_try_again
            else -> null
        }
        Text(
            text = if (message != null) stringResource(message) else "",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().height(48.dp).padding(top = 12.dp),
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (opt in round.options) {
                val container = when {
                    solved && opt.key == round.target.key -> Mint
                    wrongKey == opt.key -> CardPurple.copy(alpha = 0.3f)
                    else -> CardPurple
                }
                Card(
                    onClick = {
                        if (!solved) {
                            if (opt.key == round.target.key) {
                                solved = true
                                stars++
                                speech.speak(round.target.speech.get(lang), lang)
                            } else {
                                wrongKey = opt.key
                            }
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = container),
                    modifier = Modifier.weight(1f).aspectRatio(1f),
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(opt.glyph, fontSize = 56.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        if (solved) {
            Button(onClick = { round = generator.next() }) { Text(stringResource(R.string.btn_next)) }
        }
    }
}

@Composable
private fun PromptView(round: Round, prompt: PromptKind, speech: SpeechPlayer, lang: String) {
    val target = round.target
    Column(
        Modifier.fillMaxWidth().height(200.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (prompt) {
            PromptKind.HEAR_GLYPH -> {
                Button(onClick = { speech.speak(target.speech.get(lang), lang) }) {
                    Text(stringResource(R.string.btn_listen), style = MaterialTheme.typography.titleLarge)
                }
            }
            PromptKind.SEE_OBJECT -> {
                val card = target.words[lang]
                if (card != null) {
                    Card(onClick = { speech.speak(card.speech, lang) }, shape = RoundedCornerShape(24.dp)) {
                        Text(card.emoji, fontSize = 96.sp, modifier = Modifier.padding(24.dp))
                    }
                }
            }
            PromptKind.SEE_QUANTITY -> {
                val emoji = target.countObject?.emoji ?: "⭐"
                for (rowItems in (0 until (target.value ?: 0)).chunked(5)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(rowItems.size) { Text(emoji, fontSize = 36.sp) }
                    }
                }
            }
        }
    }
}
