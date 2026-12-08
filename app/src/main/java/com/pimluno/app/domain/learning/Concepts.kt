package com.pimluno.app.domain.learning

import kotlin.random.Random

/** Un color o una forma. `symbol` y `color` definen como se dibuja. */
data class Concept(val id: String, val name: LocalizedText, val symbol: String, val color: Long)

data class ConceptRound(val target: Concept, val options: List<Concept>)

object Concepts {
    private const val INK = 0xFF3B3B58
    private fun c(id: String, es: String, en: String, symbol: String, color: Long) =
        Concept(id, LocalizedText(es, en), symbol, color)

    val colors = listOf(
        c("red", "rojo", "red", "●", 0xFFD32F2F),
        c("blue", "azul", "blue", "●", 0xFF1976D2),
        c("yellow", "amarillo", "yellow", "●", 0xFFFBC02D),
        c("green", "verde", "green", "●", 0xFF388E3C),
        c("orange", "naranja", "orange", "●", 0xFFF57C00),
        c("purple", "morado", "purple", "●", 0xFF7B1FA2),
    )
    val shapes = listOf(
        c("circle", "círculo", "circle", "●", INK),
        c("square", "cuadrado", "square", "■", INK),
        c("triangle", "triángulo", "triangle", "▲", INK),
        c("star", "estrella", "star", "★", INK),
        c("heart", "corazón", "heart", "♥", INK),
        c("diamond", "rombo", "diamond", "◆", INK),
    )

    /** Tres opciones distintas; no repite el objetivo anterior. */
    fun round(pool: List<Concept>, previousId: String?, random: Random): ConceptRound {
        require(pool.size >= 3)
        val target = pool.filter { it.id != previousId }.random(random)
        val others = pool.filter { it.id != target.id }.shuffled(random).take(2)
        return ConceptRound(target, (others + target).shuffled(random))
    }
}
