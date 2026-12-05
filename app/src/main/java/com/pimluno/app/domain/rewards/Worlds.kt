package com.pimluno.app.domain.rewards

enum class GameId { CATERPILLAR, ROCKET }

/**
 * Un mundo se ABRE al juntar estrellas y nunca se vuelve a cerrar. Los mundos solo desbloquean
 * extras (un juego, un accesorio para la mascota): el aprendizaje principal (trazos, letras,
 * numeros) esta siempre disponible.
 */
data class World(val id: String, val starsRequired: Int, val game: GameId?, val accessory: String?)

object Worlds {
    val all: List<World> = listOf(
        World("garden", 0, GameId.CATERPILLAR, null),
        World("forest", 6, null, "hat"),
        World("space", 15, GameId.ROCKET, "antenna"),
        World("ocean", 30, null, "goggles"),
    )

    fun unlocked(stars: Int): List<World> = all.filter { stars >= it.starsRequired }

    fun isUnlocked(id: String, stars: Int): Boolean =
        all.firstOrNull { it.id == id }?.let { stars >= it.starsRequired } ?: false

    fun worldFor(game: GameId): World = all.first { it.game == game }

    /** Proximo mundo por abrir, o null si ya estan todos. */
    fun next(stars: Int): World? = all.firstOrNull { stars < it.starsRequired }

    fun accessories(stars: Int): List<String> = unlocked(stars).mapNotNull { it.accessory }
}
