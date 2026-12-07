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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.pimluno.app.R
import com.pimluno.app.domain.learning.ContentLibrary
import com.pimluno.app.domain.learning.GlyphForm
import com.pimluno.app.domain.learning.ItemKind
import com.pimluno.app.domain.learning.LearningItem
import com.pimluno.app.core.audio.currentLanguage
import com.pimluno.app.domain.learning.PromptKind
import com.pimluno.app.domain.strokes.Difficulty
import com.pimluno.app.domain.strokes.ExerciseProgress
import com.pimluno.app.domain.strokes.ProgressCodec

private val CardPurple = Color(0xFF6C4BD1)
private val Sun = Color(0xFFFFC23C)

@Composable
fun LearnMenuScreen(
    kind: ItemKind,
    library: ContentLibrary,
    progress: Map<String, ExerciseProgress>,
    onBack: () -> Unit,
    onOpenItem: (LearningItem) -> Unit,
    onPlay: (PromptKind, GlyphForm) -> Unit,
) {
    var form by remember { mutableStateOf(if (kind == ItemKind.LETTER) GlyphForm.UPPER else GlyphForm.DIGIT) }
    val list = library.byKind(kind, form, currentLanguage())

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
    ) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Text(
            stringResource(if (kind == ItemKind.LETTER) R.string.act_letters else R.string.act_numbers),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))

        if (kind == ItemKind.LETTER) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FormButton(R.string.form_upper, form == GlyphForm.UPPER, Modifier.weight(1f)) { form = GlyphForm.UPPER }
                FormButton(R.string.form_lower, form == GlyphForm.LOWER, Modifier.weight(1f)) { form = GlyphForm.LOWER }
            }
            Spacer(Modifier.height(8.dp))
        }

        if (list.isEmpty()) {
            Text(stringResource(R.string.coming_soon_body), style = MaterialTheme.typography.bodyLarge)
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlay(PromptKind.HEAR_GLYPH, form) }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.game_hear))
                }
                val second = if (kind == ItemKind.LETTER) PromptKind.SEE_OBJECT else PromptKind.SEE_QUANTITY
                val secondLabel = if (kind == ItemKind.LETTER) R.string.game_picture else R.string.game_count
                Button(onClick = { onPlay(second, form) }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(secondLabel))
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(list, key = { it.key }) { item ->
                    GlyphCard(item, badge(item, progress), stringResource(badgeDescription(item, progress))) { onOpenItem(item) }
                }
            }
        }
    }
}

@Composable
private fun FormButton(labelRes: Int, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, modifier = modifier) { Text(stringResource(labelRes)) }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier) { Text(stringResource(labelRes)) }
    }
}

@Composable
private fun GlyphCard(item: LearningItem, badge: String, progressDescription: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardPurple),
        modifier = Modifier.fillMaxWidth().aspectRatio(1f).semantics {
            contentDescription = "${item.glyph}. $progressDescription"
        },
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(item.glyph, fontSize = 52.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(
                badge,
                color = Sun,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp),
            )
        }
    }
}

/** Terminado en algun nivel = check; dominado en algun nivel = estrella. */
private fun badge(item: LearningItem, progress: Map<String, ExerciseProgress>): String {
    val all = Difficulty.entries.mapNotNull { progress[ProgressCodec.key(item.key, it)] }
    val done = all.any { it.completions > 0 }
    val mastered = all.any { it.isMastered }
    return (if (done) "✓" else "") + (if (mastered) "★" else "")
}


/** Descripcion textual del progreso para lectores de pantalla. */
private fun badgeDescription(item: LearningItem, progress: Map<String, ExerciseProgress>): Int {
    val all = Difficulty.entries.mapNotNull { progress[ProgressCodec.key(item.key, it)] }
    val done = all.any { it.completions > 0 }
    val mastered = all.any { it.isMastered }
    return when {
        mastered -> R.string.progress_badge_mastered
        done -> R.string.progress_badge_completed
        else -> R.string.progress_badge_not_started
    }
}
