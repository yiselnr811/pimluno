package com.pimluno.app.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.pimluno.app.feature.rewards.Mascot
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val PARENT_HOLD_MS = 2000L
private val HomeInk = Color(0xFF2B2250)
private val HomeCream = Color(0xFFFFF8EC)
private val HomeMint = Color(0xFF3CCFA0)

/** Se activa solo tras MANTENER pulsado 2 s: un toque o un arrastre accidental no hace nada. */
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
            .background(HomeCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onToggleLanguage) {
                Text(
                    stringResource(
                        if (language == "es") R.string.language_button_es
                        else R.string.language_button_en
                    ),
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(R.mipmap.ic_launcher),
                    contentDescription = null,
                    modifier = Modifier.size(88.dp).clip(RoundedCornerShape(24.dp)),
                )
                Mascot(
                    stage = 1,
                    accessory = "",
                    lift = 0f,
                    modifier = Modifier.size(116.dp),
                )
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    stringResource(R.string.tagline),
                    style = MaterialTheme.typography.titleMedium,
                    color = HomeInk.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text("🌈  ⭐  🚀  🐛", style = MaterialTheme.typography.headlineMedium)
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE9A8)),
        ) {
            Text(
                stringResource(R.string.no_mistakes),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                style = MaterialTheme.typography.titleMedium,
                color = HomeInk,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = onPlay,
            modifier = Modifier.fillMaxWidth().height(76.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
            ),
        ) {
            Text("▶  " + stringResource(R.string.play), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(10.dp))
        Text(
            "✨ " + stringResource(R.string.activities_title) + " ✨",
            style = MaterialTheme.typography.titleMedium,
            color = HomeInk.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))

        Text(
            "⚙  " + stringResource(R.string.parents_hold_hint),
            style = MaterialTheme.typography.labelSmall,
            color = HomeInk.copy(alpha = 0.48f),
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
            textAlign = TextAlign.Center,
        )
    }
}
