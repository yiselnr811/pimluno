package com.pimluno.app.domain.rewards

data class RewardState(
    val stars: Int = 0,
    val caterpillarJourneys: Int = 0,
    val rocketJourneys: Int = 0,
    val celebratedWorlds: Set<String> = setOf("garden"),
    val accessory: String = "",
    val soundOn: Boolean = true,
) {
    /** La mascota "crece" con las estrellas (1..3). Nunca retrocede. */
    val mascotStage: Int
        get() = when {
            stars < 10 -> 1
            stars < 30 -> 2
            else -> 3
        }
}

data class RewardOutcome(val starsAwarded: Int, val newWorlds: List<World>, val state: RewardState)

/** Formato: stars=5;cat=1;rocket=0;worlds=garden,forest;acc=hat;sound=1 (tolerante a datos corruptos). */
object RewardCodec {
    fun encode(s: RewardState): String =
        "stars=${s.stars};cat=${s.caterpillarJourneys};rocket=${s.rocketJourneys};" +
            "worlds=${s.celebratedWorlds.sorted().joinToString(",")};" +
            "acc=${s.accessory};sound=${if (s.soundOn) 1 else 0}"

    fun decode(raw: String?): RewardState {
        if (raw.isNullOrBlank()) return RewardState()
        val map = raw.split(';').mapNotNull {
            val kv = it.split('=')
            if (kv.size == 2) kv[0] to kv[1] else null
        }.toMap()
        fun int(key: String) = (map[key]?.toIntOrNull() ?: 0).coerceAtLeast(0)
        val worlds = map["worlds"].orEmpty().split(',').filter { w -> Worlds.all.any { it.id == w } }.toSet()
        return RewardState(
            stars = int("stars"),
            caterpillarJourneys = int("cat"),
            rocketJourneys = int("rocket"),
            celebratedWorlds = worlds + "garden",
            accessory = map["acc"].orEmpty(),
            soundOn = map["sound"] != "0",
        )
    }
}
