package com.pimluno.app.feature.learning

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pimluno.app.R
import com.pimluno.app.core.audio.SpeechPlayer
import com.pimluno.app.core.audio.currentLanguage
import com.pimluno.app.domain.learning.ContentLibrary
import com.pimluno.app.domain.learning.ItemKind
import com.pimluno.app.domain.learning.LearningItem
import com.pimluno.app.domain.learning.WordCard
import com.pimluno.app.domain.strokes.Difficulty
import com.pimluno.app.feature.strokes.labelRes

private val Mint = Color(0xFF3CCFA0)

/**
 * Pantalla de una letra o numero: la ves, la oyes, ves como se escribe (en orden), la asocias
 * con un objeto o una cantidad y la trazas con el motor de la Fase 2. No requiere leer.
 */
@Composable
fun LearnItemScreen(
    item: LearningItem,
    library: ContentLibrary,
    speech: SpeechPlayer,
    onBack: () -> Unit,
    onTrace: (Difficulty) -> Unit,
    onNext: (() -> Unit)?,
) {
    val lang = currentLanguage()
    LaunchedEffect(item.key, lang) { speech.speak(item.speech.get(lang), lang) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
            Spacer(Modifier.weight(1f))
            if (onNext != null) TextButton(onClick = onNext) { Text(stringResource(R.string.btn_next)) }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                item.glyph,
                fontSize = 110.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            StrokeDemo(item.paths, Modifier.size(160.dp))
        }
        Button(onClick = { speech.speak(item.speech.get(lang), lang) }) {
            Text(stringResource(R.string.btn_listen))
        }
        Spacer(Modifier.height(16.dp))

        if (item.kind == ItemKind.LETTER) {
            WordCardView(item.words[lang], speech, lang)
        } else {
            CountingView(item, library, speech, lang)
        }

        Spacer(Modifier.height(20.dp))
        Text(
            stringResource(R.string.btn_trace_it),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Difficulty.entries.forEach { d ->
                Button(onClick = { onTrace(d) }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(d.labelRes()))
                }
            }
        }
    }
}

@Composable
private fun WordCardView(card: WordCard?, speech: SpeechPlayer, lang: String) {
    if (card == null) return
    Card(onClick = { speech.speak(card.speech, lang) }, shape = RoundedCornerShape(24.dp)) {
        Column(
            Modifier.padding(horizontal = 32.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(card.emoji, fontSize = 72.sp)
            Text(card.word, style = MaterialTheme.typography.titleLarge)
        }
    }
}

/** Contar tocando: cada toque marca un objeto y dice el numero (correspondencia uno a uno). */
@Composable
private fun CountingView(item: LearningItem, library: ContentLibrary, speech: SpeechPlayer, lang: String) {
    val n = item.value ?: 0
    val emoji = item.countObject?.emoji ?: "⭐"
    var counted by remember(item.key) { mutableIntStateOf(0) }

    if (n == 0) {
        Text(
            stringResource(R.string.count_zero),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        val dash = Color(0xFF6C4BD1)
        Canvas(Modifier.size(88.dp)) {
            drawRoundRect(
                color = dash,
                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                style = Stroke(width = 3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f))),
            )
        }
    } else {
        Text(
            stringResource(if (counted >= n) R.string.count_done else R.string.count_tap_hint),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        for (rowItems in (0 until n).chunked(5)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in rowItems) {
                    Box(
                        Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (i < counted) Mint.copy(alpha = 0.55f) else Color.White)
                            .clickable {
                                counted = if (counted >= n) 1 else counted + 1
                                library.number(counted)?.let { speech.speak(it.speech.get(lang), lang) }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(emoji, fontSize = 32.sp)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
