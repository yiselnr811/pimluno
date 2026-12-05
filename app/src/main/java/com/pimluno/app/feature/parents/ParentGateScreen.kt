package com.pimluno.app.feature.parents

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pimluno.app.R
import com.pimluno.app.domain.parents.GateResult
import com.pimluno.app.domain.parents.ParentalGate
import kotlin.random.Random

/** Puerta para adultos: calculo con llevada y teclado numerico. 3 fallos y se sale. */
@Composable
fun ParentGateScreen(onBack: () -> Unit, onSuccess: () -> Unit) {
    val gate = remember { ParentalGate(Random(System.nanoTime())) }
    var version by remember { mutableIntStateOf(0) }
    var input by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    val observed = version // recompone al cambiar la pregunta
    val c = gate.challenge

    fun submit() {
        when (gate.submit(input)) {
            GateResult.CORRECT -> onSuccess()
            GateResult.WRONG -> {
                wrong = true
                input = ""
                version++
            }
            GateResult.LOCKED -> onBack()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(R.string.gate_title), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.gate_prompt), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text("${c.a} + ${c.b} = ${input.ifEmpty { "?" }}", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            if (wrong && observed >= 0) stringResource(R.string.gate_wrong) else "",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.height(28.dp),
        )
        Spacer(Modifier.height(8.dp))

        for (row in listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (d in row) {
                    OutlinedButton(
                        onClick = { input = (input + d).take(3) },
                        modifier = Modifier.weight(1f).height(56.dp),
                    ) { Text(d, fontSize = 22.sp) }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { input = input.dropLast(1) }, modifier = Modifier.weight(1f).height(56.dp)) {
                Text("⌫", fontSize = 22.sp)
            }
            OutlinedButton(onClick = { input = (input + "0").take(3) }, modifier = Modifier.weight(1f).height(56.dp)) {
                Text("0", fontSize = 22.sp)
            }
            Button(onClick = { submit() }, modifier = Modifier.weight(1f).height(56.dp)) {
                Text(stringResource(R.string.gate_ok))
            }
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
    }
}
