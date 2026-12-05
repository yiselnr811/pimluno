package com.pimluno.app.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pimluno.app.R
import com.pimluno.app.core.audio.currentLanguage
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val PARENT_HOLD_MS = 2000L

/** Se activa solo tras MANTENER pulsado `ms`: un toque o un arrastre accidental no hace nada. */
private fun Modifier.holdToActivate(ms: Long, onHeld: () -> Unit): Modifier = pointerInput(Unit) {
    detectTapGestures(
        onPress = {
            coroutineScope {
                val job = launch {
                    delay(ms)
                    onHeld()
                }
                tryAwaitRelease()
                job.cancel()
            }
        },
    )
}

@Composable
fun HomeScreen(onPlay: () -> Unit, onToggleLanguage: () -> Unit, onParents: () -> Unit) {
    val language = currentLanguage()
    val parentDescription = stringResource(R.string.parents_hold_accessibility)
    val parentActionLabel = stringResource(R.string.parents_accessibility_action)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = onToggleLanguage) {
                Text(stringResource(
                    if (language == "es") R.string.language_button_es
                    else R.string.language_button_en
                ))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.mipmap.ic_launcher),
                contentDescription = null,
                modifier = Modifier.size(160.dp).clip(RoundedCornerShape(36.dp)),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                stringResource(R.string.tagline),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(24.dp))
            Text(
                stringResource(R.string.no_mistakes),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                onClick = onPlay,
                modifier = Modifier.fillMaxWidth().height(72.dp),
            ) {
                Text(stringResource(R.string.play), style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(20.dp))
            // Acceso para adultos: discreto y protegido (mantener 2 s + puerta de calculo).
            Text(
                "⚙ " + stringResource(R.string.parents_hold_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .semantics {
                        role = Role.Button
                        contentDescription = parentDescription
                        onClick(label = parentActionLabel) {
                            onParents()
                            true
                        }
                    }
                    .holdToActivate(PARENT_HOLD_MS, onParents)
                    .padding(12.dp),
            )
        }
    }
}
