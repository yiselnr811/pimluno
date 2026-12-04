package com.pimluno.app.feature.strokes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.pimluno.app.R
import com.pimluno.app.domain.strokes.Difficulty
import com.pimluno.app.domain.strokes.ExerciseProgress
import com.pimluno.app.domain.strokes.ProgressCodec
import com.pimluno.app.domain.strokes.StrokeCatalog
import com.pimluno.app.domain.strokes.StrokeExercise

private val CardPurple = Color(0xFF6C4BD1)
private val Sun = Color(0xFFFFC23C)

@Composable
fun StrokesHomeScreen(
    progress: Map<String, ExerciseProgress>,
    onBack: () -> Unit,
    onOpenTrace: (String, Difficulty) -> Unit,
    onOpenFree: () -> Unit,
) {
    var difficulty by remember { mutableStateOf(Difficulty.EASY) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
    ) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Text(
            stringResource(R.string.strokes_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Difficulty.entries.forEach { d ->
                if (d == difficulty) {
                    Button(onClick = { difficulty = d }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(d.labelRes()))
                    }
                } else {
                    OutlinedButton(onClick = { difficulty = d }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(d.labelRes()))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onOpenFree,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onBackground,
            ),
        ) {
            Text(stringResource(R.string.mode_free))
        }
        Spacer(Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(StrokeCatalog.all, key = { it.id }) { exercise ->
                ExerciseCard(
                    exercise = exercise,
                    progress = progress[ProgressCodec.key(exercise.id, difficulty)],
                    onClick = { onOpenTrace(exercise.id, difficulty) },
                )
            }
        }
    }
}

@Composable
private fun ExerciseCard(exercise: StrokeExercise, progress: ExerciseProgress?, onClick: () -> Unit) {
    val done = (progress?.completions ?: 0) > 0
    val mastered = progress?.isMastered == true
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardPurple),
        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
    ) {
        Column(
            Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Canvas(Modifier.size(64.dp)) {
                exercise.strokes.forEach { g ->
                    com.pimluno.app.feature.strokes.run {
                        drawPolyline(g.points, size.width, Color.White, 6.dp.toPx())
                    }
                }
            }
            Text(
                stringResource(exercise.titleRes),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
            )
            Text(
                text = (if (done) "✓ " else "") + (if (mastered) "★" else ""),
                style = MaterialTheme.typography.titleMedium,
                color = Sun,
            )
        }
    }
}
