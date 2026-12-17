package com.pimluno.app.domain.learning

/** Todo el contenido cargado. Las claves duplicadas entre paquetes se descartan (gana la primera). */
class ContentLibrary(all: List<LearningItem>) {
    val items: List<LearningItem> = all.distinctBy { it.key }.sortedWith(
        compareBy<LearningItem> { it.kind.ordinal }
            .thenBy { it.form.ordinal }
            .thenBy {
                if (it.kind == ItemKind.NUMBER) {
                    it.value ?: Int.MAX_VALUE
                } else {
                    // La ñ va entre la n y la o.
                    val c = it.glyph.lowercase().first()
                    if (c == 'ñ') 'n'.code * 2 + 1 else c.code * 2
                }
            }
    )

    /** Solo los elementos que pertenecen al idioma indicado ("es" o "en"). */
    fun forLanguage(lang: String): ContentLibrary = ContentLibrary(items.filter { lang in it.languages })

    fun byKind(kind: ItemKind, form: GlyphForm? = null): List<LearningItem> =
        items.filter { it.kind == kind && (form == null || it.form == form) }

    fun find(key: String?): LearningItem? = items.firstOrNull { it.key == key }

    fun number(value: Int): LearningItem? =
        items.firstOrNull { it.kind == ItemKind.NUMBER && it.value == value }

    /** Siguiente elemento de la misma clase y forma, o null si es el ultimo. */
    fun next(item: LearningItem): LearningItem? {
        val list = byKind(item.kind, item.form)
        val i = list.indexOfFirst { it.key == item.key }
        return if (i in 0 until list.lastIndex) list[i + 1] else null
    }
}
