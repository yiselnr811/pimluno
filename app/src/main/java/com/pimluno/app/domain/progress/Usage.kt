package com.pimluno.app.domain.progress

/** Dia local como numero de dias desde 1970 (sin java.time, que exige API 26). */
object DayClock {
    fun epochDay(millis: Long, tzOffsetMs: Int): Int =
        Math.floorDiv(millis + tzOffsetMs, 86_400_000L).toInt()

    /** 0 = domingo ... 6 = sabado (el 1-1-1970 fue jueves). */
    fun weekday(epochDay: Int): Int = ((epochDay + 4) % 7 + 7) % 7
}

object SessionClock {
    /** Un tramo en primer plano se limita a 30 min: evita contar una app olvidada abierta. */
    const val MAX_SEGMENT_SECONDS = 1800

    fun seconds(startMs: Long, endMs: Long): Int =
        ((endMs - startMs) / 1000L).coerceIn(0L, MAX_SEGMENT_SECONDS.toLong()).toInt()
}

/**
 * Segundos de uso por dia, SOLO de los ultimos 14 dias (minimizacion de datos): no se guardan
 * horas, ni sesiones individuales, ni que se hizo en cada momento.
 */
data class UsageLog(val seconds: Map<Int, Int> = emptyMap()) {
    fun add(epochDay: Int, secs: Int): UsageLog {
        if (secs <= 0) return this
        val m = seconds.toMutableMap()
        m[epochDay] = (m[epochDay] ?: 0) + secs
        val keepFrom = (m.keys.maxOrNull() ?: epochDay) - (KEEP_DAYS - 1)
        return UsageLog(m.filterKeys { it >= keepFrom })
    }

    fun minutes(epochDay: Int): Int = ((seconds[epochDay] ?: 0) + 30) / 60

    fun summary(today: Int): UsageSummary {
        val days = (today - 6..today)
        val last7 = days.map { minutes(it) }
        val activeSecs = days.map { seconds[it] ?: 0 }.filter { it > 0 }
        val avg = if (activeSecs.isEmpty()) 0 else (activeSecs.sum() / activeSecs.size + 30) / 60
        val todayMin = minutes(today)
        return UsageSummary(todayMin, avg, activeSecs.size, last7, todayMin >= BREAK_SUGGESTION_MINUTES)
    }

    companion object {
        const val KEEP_DAYS = 14
        const val BREAK_SUGGESTION_MINUTES = 30
    }
}

/** Duracion ORIENTATIVA. No es un limite ni se aplica ningun bloqueo: solo informa a los padres. */
data class UsageSummary(
    val todayMinutes: Int,
    val avgActiveMinutes: Int,
    val daysActive: Int,
    val last7Minutes: List<Int>,
    val suggestBreak: Boolean,
)

object UsageCodec {
    fun encode(log: UsageLog): String = log.seconds.entries.sortedBy { it.key }.joinToString(";") { "${it.key}=${it.value}" }

    fun decode(raw: String?): UsageLog {
        if (raw.isNullOrBlank()) return UsageLog()
        val out = mutableMapOf<Int, Int>()
        for (entry in raw.split(';')) {
            val kv = entry.split('=')
            if (kv.size != 2) continue
            val day = kv[0].toIntOrNull() ?: continue
            val secs = kv[1].toIntOrNull() ?: continue
            if (secs > 0) out[day] = secs
        }
        return UsageLog(out)
    }
}
