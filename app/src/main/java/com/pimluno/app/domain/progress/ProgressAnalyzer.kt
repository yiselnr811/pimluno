package com.pimluno.app.domain.progress

import com.pimluno.app.domain.learning.ContentLibrary
import com.pimluno.app.domain.learning.GlyphForm
import com.pimluno.app.domain.learning.ItemKind
import com.pimluno.app.domain.learning.LearningItem
import com.pimluno.app.domain.rewards.RewardState
import com.pimluno.app.domain.strokes.Difficulty
import com.pimluno.app.domain.strokes.ExerciseProgress
import com.pimluno.app.domain.strokes.StrokeCatalog

/**
 * Estado de practica de un elemento. NO es una nota ni un diagnostico: solo resume cuantas veces
 * se completo y si el movimiento ya salio fluido.
 */
enum class Mastery { NOT_STARTED, LEARNING, NEEDS_PRACTICE, CONSOLIDATED }

enum class ProgressGroup { LETTERS_UPPER, LETTERS_LOWER, NUMBERS }

data class ItemProgress(val item: LearningItem, val completions: Int, val masteredCount: Int, val status: Mastery)

data class GroupSummary(
    val total: Int,
    val notStarted: Int,
    val learning: Int,
    val needsPractice: Int,
    val consolidated: Int,
)

data class ProgressReport(
    val items: List<ItemProgress>,
    val groups: Map<ProgressGroup, GroupSummary>,
    val skills: Map<MotorSkill, Int>,
    val lineExercisesCompleted: Int,
    val glyphsCompleted: Int,
    val journeys: Int,
    val stars: Int,
    val needsPractice: List<ItemProgress>,
)

/**
 * Convierte los contadores locales en un informe orientativo para los padres.
 * Solo usa datos que ya se guardan (contadores por ejercicio y nivel): no se registra nada extra.
 *
 * Reglas (aggregando todos los niveles de un mismo elemento):
 *  - CONSOLIDADO: dominado de forma consolidada en algun nivel (3 veces).
 *  - SIN EMPEZAR: ninguna vez completado.
 *  - CONVIENE REPASAR: completado >= 2 veces pero nunca con movimiento fluido.
 *  - APRENDIENDO: el resto.
 */
object ProgressAnalyzer {
    const val REPEAT_AFTER_COMPLETIONS = 2

    fun statusOf(completions: Int, mastered: Int, consolidated: Boolean): Mastery = when {
        consolidated -> Mastery.CONSOLIDATED
        completions == 0 -> Mastery.NOT_STARTED
        mastered == 0 && completions >= REPEAT_AFTER_COMPLETIONS -> Mastery.NEEDS_PRACTICE
        else -> Mastery.LEARNING
    }

    fun groupOf(item: LearningItem): ProgressGroup = when {
        item.kind == ItemKind.NUMBER -> ProgressGroup.NUMBERS
        item.form == GlyphForm.LOWER -> ProgressGroup.LETTERS_LOWER
        else -> ProgressGroup.LETTERS_UPPER
    }

    fun analyze(
        library: ContentLibrary,
        progress: Map<String, ExerciseProgress>,
        rewards: RewardState,
    ): ProgressReport {
        // claves "id:NIVEL" -> id; se ignoran claves desconocidas o corruptas
        val byId = mutableMapOf<String, MutableList<ExerciseProgress>>()
        for ((k, v) in progress) {
            val i = k.lastIndexOf(':')
            if (i <= 0) continue
            val level = k.substring(i + 1)
            if (Difficulty.entries.none { it.name == level }) continue
            byId.getOrPut(k.substring(0, i)) { mutableListOf() }.add(v)
        }

        val items = library.items.map { item ->
            val list = byId[item.key].orEmpty()
            val completions = list.sumOf { it.completions }
            val mastered = list.sumOf { it.masteredCount }
            ItemProgress(item, completions, mastered, statusOf(completions, mastered, list.any { it.isMastered }))
        }

        val groups = ProgressGroup.entries.associateWith { g ->
            val sel = items.filter { groupOf(it.item) == g }
            GroupSummary(
                total = sel.size,
                notStarted = sel.count { it.status == Mastery.NOT_STARTED },
                learning = sel.count { it.status == Mastery.LEARNING },
                needsPractice = sel.count { it.status == Mastery.NEEDS_PRACTICE },
                consolidated = sel.count { it.status == Mastery.CONSOLIDATED },
            )
        }

        val skills = MotorSkill.entries.associateWith { 0 }.toMutableMap()
        for ((id, list) in byId) {
            val n = list.sumOf { it.completions }
            if (n <= 0) continue
            for (s in SkillMap.forKey(id, library)) skills[s] = skills.getValue(s) + n
        }

        val lines = byId.filterKeys { StrokeCatalog.find(it) != null }.values.sumOf { l -> l.sumOf { it.completions } }

        return ProgressReport(
            items = items,
            groups = groups,
            skills = skills,
            lineExercisesCompleted = lines,
            glyphsCompleted = items.sumOf { it.completions },
            journeys = rewards.caterpillarJourneys + rewards.rocketJourneys,
            stars = rewards.stars,
            needsPractice = items.filter { it.status == Mastery.NEEDS_PRACTICE },
        )
    }
}
