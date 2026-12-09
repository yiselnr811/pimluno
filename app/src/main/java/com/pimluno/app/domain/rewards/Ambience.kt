package com.pimluno.app.domain.rewards

/** Ambiente (color de fondo) y mascota companera de cada mundo. */
data class Ambience(val worldId: String, val sky: Long, val scene: String, val companion: String)

object Ambiences {
    val all = listOf(
        Ambience("garden", 0xFFF1F8E9, "🌷", "🐰"),
        Ambience("forest", 0xFFE0F2E9, "🌲", "🦊"),
        Ambience("space", 0xFFE8E6FA, "🚀", "👽"),
        Ambience("ocean", 0xFFE1F5FE, "🌊", "🐙"),
    )

    /** La eleccion guardada, si su mundo esta abierto; si no, el jardin. */
    fun effective(saved: String?, stars: Int): Ambience =
        all.firstOrNull { it.worldId == saved && Worlds.isUnlocked(it.worldId, stars) } ?: all.first()
}
