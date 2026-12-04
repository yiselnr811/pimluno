package com.pimluno.app.feature.strokes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pimluno.app.R
import com.pimluno.app.domain.strokes.GestureClassifier
import com.pimluno.app.domain.strokes.GestureKind

private val Palette = listOf(
    Color(0xFF2B2250),
    Color(0xFFD94A5A),
    Color(0xFF2F8F83),
    Color(0xFFFFC23C),
    Color(0xFF6C4BD1),
)

/** Modo libre: sin evaluacion ni puntuacion. Solo feedback positivo segun lo que se reconoce. */
@Composable
fun FreeDrawScreen(onBack: () -> Unit) {
    val inks = remember { mutableListOf<InkStroke>() }
    var tick by remember { mutableIntStateOf(0) }
    var color by remember { mutableStateOf(Palette[1]) }
    var kind by remember { mutableStateOf<GestureKind?>(null) }
    val observedTick = tick

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
            Text(
                stringResource(R.string.free_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
        Text(
            text = stringResource(kind?.textRes() ?: R.string.free_hint),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(vertical = 8.dp),
        )

        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .touchStrokes(
                    key = Unit,
                    onDown = { p ->
                        val s = InkStroke(color)
                        s.points.add(p)
                        inks.add(s)
                        tick++
                    },
                    onMove = { p ->
                        inks.lastOrNull()?.points?.add(p)
                        tick++
                    },
                    onUp = {
                        inks.lastOrNull()?.let { kind = GestureClassifier.classify(it.points) }
                        tick++
                    },
                ),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width + observedTick * 0f
                for (ink in inks) {
                    val pts = ink.points
                    if (pts.size == 1) {
                        drawCircle(ink.color, 6.dp.toPx(), Offset(pts[0].x * w, pts[0].y * w))
                    } else {
                        drawPolyline(pts, w, ink.color, 10.dp.toPx())
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Palette.forEach { c ->
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(if (c == color) 4.dp else 1.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                        .clickable { color = c },
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            inks.clear()
            kind = null
            tick++
        }) {
            Text(stringResource(R.string.btn_clear))
        }
    }
}
