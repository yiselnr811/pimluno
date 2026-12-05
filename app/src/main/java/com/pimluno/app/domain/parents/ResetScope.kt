package com.pimluno.app.domain.parents

/** Areas de datos locales. El idioma y los ajustes del dispositivo NO son datos del nino y no se borran. */
enum class DataArea { LEARNING, REWARDS, USAGE }

enum class ResetScope(val clears: Set<DataArea>) {
    LEARNING(setOf(DataArea.LEARNING)),
    REWARDS(setOf(DataArea.REWARDS)),
    USAGE(setOf(DataArea.USAGE)),
    ALL(setOf(DataArea.LEARNING, DataArea.REWARDS, DataArea.USAGE)),
}
