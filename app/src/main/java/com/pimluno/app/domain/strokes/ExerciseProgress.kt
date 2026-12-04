package com.pimluno.app.domain.strokes

/**
 * Progreso por ejercicio y dificultad.
 * `completions` = veces terminado (actividad hecha). `masteredCount` = veces con movimiento dominado.
 * Solo se considera "dominado" tras varias demostraciones, no con una sola.
 * Los intentos sin terminar NO se registran: nada se penaliza.
 */
data class ExerciseProgress(val completions: Int = 0, val masteredCount: Int = 0) {
    val isMastered: Boolean
        get() = masteredCount >= MASTERY_REQUIRED

    companion object {
        const val MASTERY_REQUIRED = 3
    }
}

object ProgressCodec {
    fun key(exerciseId: String, difficulty: Difficulty): String = "$exerciseId:${difficulty.name}"

    fun encode(map: Map<String, ExerciseProgress>): String =
        map.entries.sortedBy { it.key }
            .joinToString(";") { "${it.key}=${it.value.completions},${it.value.masteredCount}" }

    /** Tolerante: ignora entradas corruptas en lugar de fallar. */
    fun decode(raw: String?): Map<String, ExerciseProgress> {
        if (raw.isNullOrBlank()) return emptyMap()
        val out = linkedMapOf<String, ExerciseProgress>()
        for (entry in raw.split(';')) {
            val kv = entry.split('=')
            if (kv.size != 2 || kv[0].isBlank()) continue
            val nums = kv[1].split(',')
            if (nums.size != 2) continue
            val c = nums[0].toIntOrNull() ?: continue
            val m = nums[1].toIntOrNull() ?: continue
            if (c < 0 || m < 0) continue
            out[kv[0]] = ExerciseProgress(c, m)
        }
        return out
    }

    fun record(
        map: Map<String, ExerciseProgress>,
        exerciseId: String,
        difficulty: Difficulty,
        completed: Boolean,
        mastered: Boolean,
    ): Map<String, ExerciseProgress> {
        if (!completed) return map
        val k = key(exerciseId, difficulty)
        val cur = map[k] ?: ExerciseProgress()
        val next = ExerciseProgress(cur.completions + 1, cur.masteredCount + if (mastered) 1 else 0)
        return map + (k to next)
    }
}
