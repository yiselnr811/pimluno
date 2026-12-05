package com.pimluno.app.core.navigation

object Routes {
    const val HOME = "home"
    const val ACTIVITIES = "activities"
    const val ACTIVITY = "activity/{id}"
    const val STROKES = "strokes"
    const val TRACE = "trace/{exerciseId}/{difficulty}"
    const val FREE = "free"

    const val LEARN = "learn/{kind}"
    const val LEARN_ITEM = "item/{key}"
    const val FIND = "find/{prompt}/{form}"
    const val GLYPH_TRACE = "glyph/{key}/{difficulty}"

    const val PIM = "pim"
    const val CATERPILLAR = "game/caterpillar"
    const val ROCKET = "game/rocket"

    // El panel parental solo es alcanzable desde la puerta: no existe un enlace directo.
    const val PARENT_GATE = "parents/gate"
    const val PARENTS = "parents/panel"

    fun activity(id: String) = "activity/$id"
    fun trace(exerciseId: String, difficulty: String) = "trace/$exerciseId/$difficulty"
    fun learn(kind: String) = "learn/$kind"
    fun learnItem(key: String) = "item/$key"
    fun find(prompt: String, form: String) = "find/$prompt/$form"
    fun glyphTrace(key: String, difficulty: String) = "glyph/$key/$difficulty"
}
