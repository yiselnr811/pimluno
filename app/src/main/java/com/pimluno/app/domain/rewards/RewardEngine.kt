package com.pimluno.app.domain.rewards

import com.pimluno.app.domain.strokes.ExerciseProgress

/**
 * Reglas de recompensa. Principios (verificados por pruebas):
 *  - Las estrellas SOLO suben. No hay perdidas, vidas, rachas, caducidades ni cuenta atras.
 *  - Sin azar: la misma accion da siempre la misma recompensa (nada de cajas sorpresa).
 *  - Se premia LO NUEVO (primer terminado, primer dominio, dominio consolidado) y completar un
 *    viaje de juego. Repetir un trazo ya conocido se celebra con calma, pero no da mas estrellas:
 *    asi la satisfaccion viene de aprender, no de acumular.
 *  - Un intento sin terminar no cambia nada (ni premio ni castigo).
 *  - Equivocarse en un juego no afecta a la recompensa.
 */
object RewardEngine {
    const val STARS_FIRST_COMPLETION = 1
    const val STARS_FIRST_MASTERY = 1
    const val STARS_CONSOLIDATED = 1
    const val STARS_JOURNEY = 2

    fun onTrace(state: RewardState, prev: ExerciseProgress?, next: ExerciseProgress): RewardOutcome {
        val p = prev ?: ExerciseProgress()
        var gained = 0
        if (p.completions == 0 && next.completions > 0) gained += STARS_FIRST_COMPLETION
        if (p.masteredCount == 0 && next.masteredCount > 0) gained += STARS_FIRST_MASTERY
        if (!p.isMastered && next.isMastered) gained += STARS_CONSOLIDATED
        return apply(state, gained)
    }

    fun onJourney(state: RewardState, game: GameId): RewardOutcome {
        val counted = when (game) {
            GameId.CATERPILLAR -> state.copy(caterpillarJourneys = state.caterpillarJourneys + 1)
            GameId.ROCKET -> state.copy(rocketJourneys = state.rocketJourneys + 1)
        }
        return apply(counted, STARS_JOURNEY)
    }

    /** Una estrella la primera vez que se acierta cada color o forma. */
    fun onConcept(state: RewardState, firstTime: Boolean): RewardOutcome = apply(state, if (firstTime) 1 else 0)

    /** Solo se puede elegir un accesorio ya desbloqueado (o ninguno). */
    fun withAccessory(state: RewardState, id: String): RewardState =
        if (id.isEmpty() || id in Worlds.accessories(state.stars)) state.copy(accessory = id) else state

    private fun apply(state: RewardState, gained: Int): RewardOutcome {
        val add = gained.coerceAtLeast(0)
        val stars = state.stars + add
        val open = Worlds.unlocked(stars)
        val newWorlds = open.filter { it.id !in state.celebratedWorlds }
        val next = state.copy(stars = stars, celebratedWorlds = state.celebratedWorlds + open.map { it.id })
        return RewardOutcome(add, newWorlds, next)
    }
}
