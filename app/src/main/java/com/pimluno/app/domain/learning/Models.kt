package com.pimluno.app.domain.learning

import com.pimluno.app.domain.strokes.GuidePath

enum class ItemKind { LETTER, NUMBER }

enum class GlyphForm { UPPER, LOWER, DIGIT }

data class LocalizedText(val es: String, val en: String) {
    fun get(lang: String): String = if (lang == "es") es else en
}

/** Objeto que se asocia a una letra en un idioma (p. ej. "A" -> avion / apple). */
data class WordCard(val emoji: String, val word: String, val speech: String)

/** Objeto que se cuenta para un numero. */
data class CountObject(val emoji: String, val name: LocalizedText)

data class StrokeDef(val direction: String, val path: GuidePath)

/**
 * Un elemento aprendible: una forma concreta (A mayuscula, a minuscula, digito 5...).
 * `key` es ASCII y unico: se usa en navegacion y para guardar progreso.
 */
data class LearningItem(
    val key: String,
    val packId: String,
    val kind: ItemKind,
    val form: GlyphForm,
    val glyph: String,
    val strokes: List<StrokeDef>,
    val speech: LocalizedText,
    val words: Map<String, WordCard>,
    val value: Int?,
    val countObject: CountObject?,
    val languages: Set<String> = setOf("es", "en"),
) {
    val paths: List<GuidePath>
        get() = strokes.map { it.path }
}
