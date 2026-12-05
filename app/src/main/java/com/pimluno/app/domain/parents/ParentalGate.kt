package com.pimluno.app.domain.parents

import kotlin.random.Random

data class GateChallenge(val a: Int, val b: Int) {
    val answer: Int get() = a + b
}

enum class GateResult { CORRECT, WRONG, LOCKED }

/**
 * Puerta para adultos: suma de dos numeros de dos cifras CON llevada (un nino de 3-6 anos no la
 * resuelve). No guarda ningun PIN ni dato: una pregunta nueva en cada intento. Tras 3 fallos
 * se bloquea y se sale de la puerta. Ademas, el acceso exige mantener pulsado 2 s (ver Home).
 */
class ParentalGate(private val random: Random, private val maxAttempts: Int = 3) {
    private var last: GateChallenge? = null

    var challenge: GateChallenge = newChallenge()
        private set
    var attempts: Int = 0
        private set

    fun submit(input: String): GateResult {
        if (attempts >= maxAttempts) return GateResult.LOCKED
        val n = input.trim().toIntOrNull()
        if (n != null && n == challenge.answer) return GateResult.CORRECT
        attempts++
        challenge = newChallenge()
        return if (attempts >= maxAttempts) GateResult.LOCKED else GateResult.WRONG
    }

    private fun newChallenge(): GateChallenge {
        while (true) {
            val a = random.nextInt(23, 79)
            val b = random.nextInt(23, 79)
            val candidate = GateChallenge(a, b)
            if (a % 10 + b % 10 >= 10 && candidate != last) {
                last = candidate
                return candidate
            }
        }
    }
}
