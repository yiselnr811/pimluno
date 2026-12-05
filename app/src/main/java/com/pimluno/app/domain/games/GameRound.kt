package com.pimluno.app.domain.games

import com.pimluno.app.domain.learning.LearningItem
import com.pimluno.app.domain.learning.Round

/** Una pregunta de un juego. Siempre tiene una respuesta correcta entre las opciones. */
sealed class GameRound {
    abstract val answer: LearningItem
    abstract val options: List<LearningItem>

    /** Oir una letra/numero, ver un objeto o ver una cantidad (reutiliza la Fase 3). */
    data class Recognition(val round: Round) : GameRound() {
        override val answer: LearningItem get() = round.target
        override val options: List<LearningItem> get() = round.options
    }

    /** "1, 2, ?" -> elegir el siguiente numero. */
    data class NextNumber(
        val shown: List<LearningItem>,
        override val answer: LearningItem,
        override val options: List<LearningItem>,
    ) : GameRound()

    /** Ver "A" y elegir "a" (o al reves). */
    data class CaseMatch(
        val target: LearningItem,
        override val answer: LearningItem,
        override val options: List<LearningItem>,
    ) : GameRound()
}
