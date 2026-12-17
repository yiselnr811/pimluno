package com.pimluno.app.feature.parents

import com.pimluno.app.domain.learning.Concepts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.pimluno.app.R
import com.pimluno.app.domain.parents.ResetScope
import com.pimluno.app.domain.progress.DayClock
import com.pimluno.app.domain.progress.ItemProgress
import com.pimluno.app.domain.progress.Mastery
import com.pimluno.app.domain.progress.MotorSkill
import com.pimluno.app.domain.progress.ProgressGroup
import com.pimluno.app.domain.progress.ProgressReport
import com.pimluno.app.domain.progress.UsageSummary

private val Purple = Color(0xFF6C4BD1)
private val Mint = Color(0xFF3CCFA0)
private val Sun = Color(0xFFFFC23C)
private val Peach = Color(0xFFFFB27A)
private val Grey = Color(0xFFE6E1F0)

/**
 * Panel para adultos. Informacion ORIENTATIVA: no evalua ni diagnostica. Todo se calcula en el
 * telefono a partir de contadores locales; nada se envia a ningun sitio.
 */
@Composable
fun ParentPanelScreen(
    report: ProgressReport,
    usage: UsageSummary,
    today: Int,
    language: String,
    onBack: () -> Unit,
    onLanguage: (String) -> Unit,
    onPractice: (String) -> Unit,
    onReset: (ResetScope) -> Unit,
    concepts: Set<String> = emptySet(),
) {
    var pending by remember { mutableStateOf<ResetScope?>(null) }
    var done by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        }
        val colorCount = Concepts.colors.count { it.id in concepts }
        val shapeCount = Concepts.shapes.count { it.id in concepts }
        Text(
            stringResource(R.string.act_colors) + ": $colorCount/${Concepts.colors.size} · " +
                stringResource(R.string.act_shapes) + ": $shapeCount/${Concepts.shapes.size}",
        )
        Text(stringResource(R.string.parents_title), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            stringResource(R.string.parents_disclaimer),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        // ---- Resumen ----
        Section(R.string.parents_summary)
        Text(stringResource(R.string.sum_stars, report.stars))
        Text(stringResource(R.string.sum_lines, report.lineExercisesCompleted))
        Text(stringResource(R.string.sum_glyphs, report.glyphsCompleted))
        Text(stringResource(R.string.sum_journeys, report.journeys))

        // ---- Letras y numeros ----
        Section(R.string.parents_learning)
        Text(stringResource(R.string.legend_text), style = MaterialTheme.typography.bodySmall)
        GroupBlock(stringResource(R.string.form_upper), ProgressGroup.LETTERS_UPPER, report)
        GroupBlock(stringResource(R.string.form_lower), ProgressGroup.LETTERS_LOWER, report)
        GroupBlock(stringResource(R.string.act_numbers), ProgressGroup.NUMBERS, report)

        // ---- Habilidades motoras ----
        Section(R.string.parents_skills)
        val maxSkill = (report.skills.values.maxOrNull() ?: 0).coerceAtLeast(1)
        for (skill in MotorSkill.entries) {
            val n = report.skills[skill] ?: 0
            Text(stringResource(skillLabel(skill)) + " — " + stringResource(R.string.skill_count, n))
            LinearProgressIndicator(
                progress = { n / maxSkill.toFloat() },
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            )
        }

        // ---- Conviene repasar ----
        Section(R.string.parents_repeat)
        if (report.needsPractice.isEmpty()) {
            Text(stringResource(R.string.repeat_none))
        } else {
            Text(stringResource(R.string.repeat_body), style = MaterialTheme.typography.bodyMedium)
            for (ip in report.needsPractice) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(ip.item.glyph, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { onPractice(ip.item.key) }) { Text(stringResource(R.string.btn_practice)) }
                }
            }
        }

        // ---- Tiempo de juego ----
        Section(R.string.parents_time)
        Text(stringResource(R.string.time_today, usage.todayMinutes))
        Text(stringResource(R.string.time_avg, usage.avgActiveMinutes))
        UsageBars(usage, today)
        Text(stringResource(R.string.time_hint), style = MaterialTheme.typography.bodySmall)
        if (usage.suggestBreak) {
            Text(stringResource(R.string.time_break), style = MaterialTheme.typography.bodyMedium, color = Purple)
        }

        // ---- Idioma ----
        Section(R.string.parents_language)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LangButton(R.string.lang_system, language == "system", Modifier.weight(1f)) { onLanguage("system") }
            LangButton(R.string.lang_es, language == "es", Modifier.weight(1f)) { onLanguage("es") }
            LangButton(R.string.lang_en, language == "en", Modifier.weight(1f)) { onLanguage("en") }
        }

        // ---- Privacidad ----
        Section(R.string.parents_privacy)
        Text(stringResource(R.string.privacy_body), style = MaterialTheme.typography.bodyMedium)

        // ---- Reinicio controlado ----
        Section(R.string.parents_reset)
        ResetButton(R.string.reset_learning) { pending = ResetScope.LEARNING }
        ResetButton(R.string.reset_rewards) { pending = ResetScope.REWARDS }
        ResetButton(R.string.reset_usage) { pending = ResetScope.USAGE }
        ResetButton(R.string.reset_all) { pending = ResetScope.ALL }
        if (done) Text(stringResource(R.string.reset_done), color = Purple, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(24.dp))
    }

    val scope = pending
    if (scope != null) {
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.reset_confirm_title)) },
            text = { Text(stringResource(R.string.reset_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    onReset(scope)
                    pending = null
                    done = true
                }) { Text(stringResource(R.string.reset_confirm_yes)) }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) { Text(stringResource(R.string.reset_cancel)) }
            },
        )
    }
}

@Composable
private fun Section(titleRes: Int) {
    Spacer(Modifier.height(20.dp))
    Text(stringResource(titleRes), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun GroupBlock(title: String, group: ProgressGroup, report: ProgressReport) {
    val s = report.groups[group] ?: return
    if (s.total == 0) return
    Spacer(Modifier.height(10.dp))
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text(
        stringResource(R.string.group_summary, s.consolidated, s.total, s.learning, s.needsPractice),
        style = MaterialTheme.typography.bodyMedium,
    )
    LinearProgressIndicator(
        progress = { s.consolidated / s.total.toFloat() },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    )
    val items = report.items.filter { com.pimluno.app.domain.progress.ProgressAnalyzer.groupOf(it.item) == group }
    for (row in items.chunked(5)) {
        Row(Modifier.padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (ip in row) StatusChip(ip)
        }
    }
}

@Composable
private fun StatusChip(ip: ItemProgress) {
    val (color, symbol, labelRes) = when (ip.status) {
        Mastery.CONSOLIDATED -> Triple(Mint.copy(alpha = 0.5f), "✓", R.string.status_consolidated)
        Mastery.LEARNING -> Triple(Sun.copy(alpha = 0.45f), "•", R.string.status_learning)
        Mastery.NEEDS_PRACTICE -> Triple(Peach.copy(alpha = 0.6f), "↻", R.string.status_needs_practice)
        Mastery.NOT_STARTED -> Triple(Grey, "–", R.string.status_not_started)
    }
    val description = stringResource(
        R.string.status_chip_description, ip.item.glyph, stringResource(labelRes)
    )
    Box(
        Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(color)
            .semantics(mergeDescendants = true) { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(ip.item.glyph, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(symbol, fontSize = 12.sp)
        }
    }
}

@Composable
private fun UsageBars(usage: UsageSummary, today: Int) {
    val initials = stringResource(R.string.weekday_initials)
    val maxMin = (usage.last7Minutes.maxOrNull() ?: 0).coerceAtLeast(1)
    Row(
        Modifier.fillMaxWidth().height(100.dp).padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom,
    ) {
        usage.last7Minutes.forEachIndexed { i, m ->
            val day = today - 6 + i
            val letter = initials.getOrNull(DayClock.weekday(day))?.toString() ?: ""
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .width(22.dp)
                        .height((m / maxMin.toFloat() * 60f).dp.coerceAtLeast(2.dp))
                        .background(Purple, RoundedCornerShape(4.dp)),
                )
                Text(letter, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun LangButton(labelRes: Int, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, modifier = modifier) { Text(stringResource(labelRes), maxLines = 1) }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier) { Text(stringResource(labelRes), maxLines = 1) }
    }
}

@Composable
private fun ResetButton(labelRes: Int, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(stringResource(labelRes))
    }
}

private fun skillLabel(skill: MotorSkill): Int = when (skill) {
    MotorSkill.VERTICAL -> R.string.skill_vertical
    MotorSkill.HORIZONTAL -> R.string.skill_horizontal
    MotorSkill.DIAGONAL -> R.string.skill_diagonal
    MotorSkill.CIRCULAR -> R.string.skill_circular
    MotorSkill.SEQUENCING -> R.string.skill_sequencing
}
