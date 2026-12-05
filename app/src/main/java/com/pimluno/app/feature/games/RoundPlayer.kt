package com.pimluno.app.feature.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pimluno.app.R
import com.pimluno.app.core.audio.SoundPlayer
import com.pimluno.app.core.audio.SpeechPlayer
import com.pimluno.app.core.audio.currentLanguage
import com.pimluno.app.domain.games.GameRound
import com.pimluno.app.domain.learning.PromptKind
import com.pimluno.app.domain.sound.ToneSynth
import kotlinx.coroutines.delay

private val CardPurple = Color(0xFF6C4BD1)
private val Mint = Color(0xFF3CCFA0)

/**
 * Una pregunta de un juego. Equivocarse solo atenua la tarjeta (sin sonido ni mensaje negativo);
 * acertar suena suave, dice el nombre y avanza solo tras un instante. No hay limite de tiempo
 * ni de intentos: el avance automatico es solo una transicion, no una cuenta atras.
 */
@Composable
fun RoundPlayer(round: GameRound, speech: SpeechPlayer, sound: SoundPlayer, onSolved: () -> Unit) {
    val lang = currentLanguage()
    var solved by remember { mutableStateOf(false) }
    var wrongKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(round, lang) {
        when (round) {
            is GameRound.Recognition -> when (round.round.prompt) {
                PromptKind.HEAR_GLYPH -> speech.speak(round.answer.speech.get(lang), lang)
                PromptKind.SEE_OBJECT -> round.answer.words[lang]?.let { speech.speak(it.speech, lang) }
                PromptKind.SEE_QUANTITY -> Unit
            }
            is GameRound.CaseMatch -> speech.speak(round.target.speech.get(lang), lang)
            is GameRound.NextNumber -> Unit
        }
    }
    LaunchedEffect(solved) {
        if (solved) {
            delay(1100L)
            onSolved()
        }
    }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            Modifier.fillMaxWidth().height(190.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            PromptArea(round, speech, lang)
        }
        val message = when {
            solved -> R.string.find_correct
            wrongKey != null -> R.string.find_try_again
            else -> null
        }
        Text(
            text = if (message != null) stringResource(message) else "",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().height(44.dp).padding(top = 10.dp),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (opt in round.options) {
                val container = when {
                    solved && opt.key == round.answer.key -> Mint
                    wrongKey == opt.key -> CardPurple.copy(alpha = 0.3f)
                    else -> CardPurple
                }
                Card(
                    onClick = {
                        if (!solved) {
                            if (opt.key == round.answer.key) {
                                solved = true
                                sound.play(ToneSynth.CORRECT)
                                speech.speak(round.answer.speech.get(lang), lang)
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
                        Text(opt.glyph, fontSize = 52.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun PromptArea(round: GameRound, speech: SpeechPlayer, lang: String) {
    when (round) {
        is GameRound.Recognition -> {
            val target = round.answer
            when (round.round.prompt) {
                PromptKind.HEAR_GLYPH -> Button(onClick = { speech.speak(target.speech.get(lang), lang) }) {
                    Text(stringResource(R.string.btn_listen), style = MaterialTheme.typography.titleLarge)
                }
                PromptKind.SEE_OBJECT -> {
                    val card = target.words[lang]
                    if (card != null) {
                        Card(onClick = { speech.speak(card.speech, lang) }, shape = RoundedCornerShape(24.dp)) {
                            Text(card.emoji, fontSize = 88.sp, modifier = Modifier.padding(20.dp))
                        }
                    }
                }
                PromptKind.SEE_QUANTITY -> {
                    val emoji = target.countObject?.emoji ?: "⭐"
                    for (rowItems in (0 until (target.value ?: 0)).chunked(5)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(rowItems.size) { Text(emoji, fontSize = 34.sp) }
                        }
                    }
                }
            }
        }
        is GameRound.NextNumber -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (n in round.shown) GlyphBox(n.glyph)
            GlyphBox("?")
        }
        is GameRound.CaseMatch -> {
            Text(
                round.target.glyph,
                fontSize = 96.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Button(onClick = { speech.speak(round.target.speech.get(lang), lang) }) {
                Text(stringResource(R.string.btn_listen))
            }
        }
    }
}

@Composable
private fun GlyphBox(text: String) {
    Box(
        Modifier.size(72.dp).clip(RoundedCornerShape(18.dp)).background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = CardPurple)
    }
}
