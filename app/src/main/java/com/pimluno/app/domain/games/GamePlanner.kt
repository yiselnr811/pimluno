package com.pimluno.app.domain.games

import com.pimluno.app.domain.learning.ContentLibrary
import com.pimluno.app.domain.learning.GlyphForm
import com.pimluno.app.domain.learning.ItemKind
import com.pimluno.app.domain.learning.LearningItem
import com.pimluno.app.domain.learning.PromptKind
import com.pimluno.app.domain.learning.RoundGenerator
import kotlin.random.Random

/**
 * Arma el recorrido de un juego mezclando tipos de ejercicio. El azar solo elige QUE ejercicio
 * aparece (variedad); nunca influye en las recompensas. No se repite la misma respuesta dos
 * veces seguidas. Un viaje siempre tiene longitud fija y nunca termina en "perdiste".
 */
class GamePlanner(
    private val lib: ContentLibrary,
    private val random: Random,
    private val language: String = "es",
) {

    fun caterpillar(length: Int = 6): List<GameRound> = plan(
        length,
        listOf(this::hearLetter, this::seeQuantity, this::seeObject, this::nextNumber, this::hearNumber, this::seeObject),
    )

    fun rocket(length: Int = 5): List<GameRound> = plan(
        length,
        listOf(this::caseMatch, this::hearLetter, this::caseMatch, this::seeObject, this::caseMatch),
    )

    private fun plan(length: Int, makers: List<() -> GameRound?>): List<GameRound> {
        val out = mutableListOf<GameRound>()
        var i = 0
        var guard = 0
        while (out.size < length && guard < length * 10) {
            val maker = makers[i % makers.size]
            i++
            guard++
            var picked: GameRound? = null
            repeat(5) {
                if (picked == null) {
                    val candidate = maker()
                    if (candidate != null && candidate.answer.key != out.lastOrNull()?.answer?.key) picked = candidate
                }
            }
            picked?.let { out += it }
        }
        return out
    }

    private fun letterPool(): List<LearningItem> =
        lib.byKind(ItemKind.LETTER, if (random.nextBoolean()) GlyphForm.UPPER else GlyphForm.LOWER, language)

    private fun digits(): List<LearningItem> = lib.byKind(ItemKind.NUMBER, GlyphForm.DIGIT)

    private fun recognition(prompt: PromptKind, pool: List<LearningItem>): GameRound? {
        val g = RoundGenerator(pool, prompt, random)
        return if (g.canPlay) GameRound.Recognition(g.next()) else null
    }

    private fun hearLetter() = recognition(PromptKind.HEAR_GLYPH, letterPool())
    private fun hearNumber() = recognition(PromptKind.HEAR_GLYPH, digits())
    private fun seeObject() = recognition(PromptKind.SEE_OBJECT, letterPool())
    private fun seeQuantity() = recognition(PromptKind.SEE_QUANTITY, digits())

    private fun nextNumber(): GameRound? {
        val nums = digits().filter { it.value != null }
        val byValue = nums.associateBy { it.value!! }
        val starts = byValue.keys.filter { byValue.containsKey(it + 1) && byValue.containsKey(it + 2) }
        if (starts.isEmpty()) return null
        val s = starts[random.nextInt(starts.size)]
        val shown = listOf(byValue.getValue(s), byValue.getValue(s + 1))
        val answer = byValue.getValue(s + 2)
        val others = nums.filter { it.value !in listOf(s, s + 1, s + 2) }
        if (others.size < 2) return null
        val options = (others.shuffled(random).take(2) + answer).shuffled(random)
        return GameRound.NextNumber(shown, answer, options)
    }

    private fun baseId(item: LearningItem): String =
        item.key.removePrefix("letter_").removeSuffix("_upper").removeSuffix("_lower")

    private fun caseMatch(): GameRound? {
        val fromUpper = random.nextBoolean()
        val sources = lib.byKind(ItemKind.LETTER, if (fromUpper) GlyphForm.UPPER else GlyphForm.LOWER, language)
        val counterparts = lib.byKind(ItemKind.LETTER, if (fromUpper) GlyphForm.LOWER else GlyphForm.UPPER, language)
        if (sources.isEmpty() || counterparts.size < 3) return null
        val target = sources[random.nextInt(sources.size)]
        val answer = counterparts.firstOrNull { baseId(it) == baseId(target) } ?: return null
        val distractors = counterparts.filter { baseId(it) != baseId(target) }.shuffled(random).take(2)
        if (distractors.size < 2) return null
        return GameRound.CaseMatch(target, answer, (distractors + answer).shuffled(random))
    }
}
