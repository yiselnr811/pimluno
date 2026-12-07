package com.pimluno.app.domain.learning

/** Todo el contenido cargado. Las claves duplicadas entre paquetes se descartan (gana la primera). */
class ContentLibrary(all: List<LearningItem>) {
    val items: List<LearningItem> = all.distinctBy { it.key }.sortedWith(
        compareBy<LearningItem> { it.kind.ordinal }
            .thenBy { it.form.ordinal }
            .thenBy {
                if (it.kind == ItemKind.NUMBER) {
                    (it.value ?: Int.MAX_VALUE).toDouble()
                } else {
                    it.glyph.lowercase().firstOrNull()?.let { letter ->
                        if (letter == 'ñ') 'n'.code + 0.5
                        else letter.code.toDouble()
                    } ?: Double.MAX_VALUE
                }
            }
    )

    fun byKind(
        kind: ItemKind,
        form: GlyphForm? = null,
        language: String? = null,
    ): List<LearningItem> =
        items.filter {
            it.kind == kind &&
                (form == null || it.form == form) &&
                (language == null || it.supportsLanguage(language))
        }

    fun find(key: String?): LearningItem? = items.firstOrNull { it.key == key }

    fun number(value: Int): LearningItem? =
        items.firstOrNull { it.kind == ItemKind.NUMBER && it.value == value }

    /** Siguiente elemento de la misma clase y forma, o null si es el ultimo. */
    fun next(item: LearningItem, language: String? = null): LearningItem? {
        val list = byKind(item.kind, item.form, language)
        val i = list.indexOfFirst { it.key == item.key }
        return if (i in 0 until list.lastIndex) list[i + 1] else null
    }
}
