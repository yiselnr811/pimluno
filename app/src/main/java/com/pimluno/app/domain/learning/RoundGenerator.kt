package com.pimluno.app.domain.learning

import kotlin.random.Random

/** Que se le presenta al nino. Ninguna variante exige leer. */
enum class PromptKind {
    /** Escucha el nombre y elige la forma. */
    HEAR_GLYPH,

    /** Ve un objeto (se dice su nombre) y elige su letra. */
    SEE_OBJECT,

    /** Ve una cantidad de objetos y elige su numero. */
    SEE_QUANTITY,
}

data class Round(val prompt: PromptKind, val target: LearningItem, val options: List<LearningItem>)

/**
 * Genera rondas de reconocimiento. Garantias (probadas): el objetivo aparece exactamente una vez,
 * las opciones tienen formas visualmente distintas (no 'A' junto a 'a') y no se repite el
 * mismo objetivo dos veces seguidas.
 */
class RoundGenerator(
    private val pool: List<LearningItem>,
    private val prompt: PromptKind,
    private val random: Random,
    private val optionCount: Int = 3,
) {
    private val eligible: List<LearningItem> = pool.filter { isEligible(it) }
    private var lastKey: String? = null

    val canPlay: Boolean =
        eligible.isNotEmpty() && pool.distinctBy { it.glyph.lowercase() }.size >= 2

    private fun isEligible(item: LearningItem): Boolean = when (prompt) {
        PromptKind.HEAR_GLYPH -> true
        PromptKind.SEE_OBJECT -> item.kind == ItemKind.LETTER && item.words.isNotEmpty()
        PromptKind.SEE_QUANTITY ->
            item.kind == ItemKind.NUMBER && (item.value ?: 0) >= 1 && item.countObject != null
    }

    fun next(): Round {
        check(canPlay) { "No hay suficiente contenido para jugar" }
        val candidates = eligible.filter { it.key != lastKey }.ifEmpty { eligible }
        val target = candidates[random.nextInt(candidates.size)]
        val targetBase = target.glyph.lowercase()
        val distractors = pool
            .filter { it.glyph.lowercase() != targetBase }
            .distinctBy { it.glyph.lowercase() }
            .shuffled(random)
            .take(optionCount - 1)
        val options = (distractors + target).shuffled(random)
        lastKey = target.key
        return Round(prompt, target, options)
    }
}
